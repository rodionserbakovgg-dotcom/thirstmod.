package com.example.thirstmod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Difficulty;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;

public class ThirstEvents {

    /** Каждые 4.0 "истощения" = минус 1 единица жажды (как у голода). */
    private static final float EXHAUSTION_LIMIT = 4.0F;
    private static final float BASE_RATE = 0.003F; // за тик в покое (~67 сек на единицу)

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;
        if (!(event.player instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        if (player.isCreative() || player.isSpectator() || !player.isAlive()) return;

        Intoxication.tick(player);

        Difficulty difficulty = player.level.getDifficulty();

        // 1) Накопление истощения
        float rate = BASE_RATE;
        if (player.isSprinting()) rate *= 4F;
        else if (player.isSwimming()) rate *= 2F;
        rate *= BiomeThirst.multiplier(player);
        EffectInstance thirstFx = player.getEffect(ModEffects.THIRST.get());
        if (thirstFx != null) rate *= 3F + thirstFx.getAmplifier();
        ThirstData.addExhaustion(player, (float) (rate * ThirstConfig.DRAIN_MULTIPLIER.get()));

        float exh = ThirstData.getExhaustion(player);
        if (exh >= EXHAUSTION_LIMIT) {
            ThirstData.setExhaustion(player, exh - EXHAUSTION_LIMIT);
            ThirstData.add(player, -1);
        }

        int thirst = ThirstData.get(player);

        // 2) Последствия
        if (thirst <= 6 && player.isSprinting()) {
            player.setSprinting(false);
        }
        if (thirst <= 3 && player.tickCount % 20 == 0) {
            player.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 0, false, false, true));
        }

        if (thirst <= 0 && ThirstConfig.DAMAGE_ENABLED.get()) {
            int t = ThirstData.getDamageTimer(player) + 1;
            if (t >= 60) {
                t = 0;
                float hp = player.getHealth();
                if (difficulty != Difficulty.PEACEFUL
                        && (hp > 10.0F || difficulty == Difficulty.HARD || (difficulty == Difficulty.NORMAL && hp > 1.0F))) {
                    player.hurt(ThirstDamageSource.INSTANCE, ThirstConfig.THIRST_DAMAGE.get().floatValue());
                }
            }
            ThirstData.setDamageTimer(player, t);
        } else if (ThirstData.getDamageTimer(player) != 0) {
            ThirstData.setDamageTimer(player, 0);
        }
    }

    // ---- Доп. истощение от действий ----

    @SubscribeEvent
    public void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntityLiving() instanceof ServerPlayerEntity) {
            ThirstData.addExhaustion((PlayerEntity) event.getEntityLiving(),
                    (float) (0.1F * ThirstConfig.DRAIN_MULTIPLIER.get()));
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            ThirstData.addExhaustion(event.getPlayer(),
                    (float) (0.025F * ThirstConfig.DRAIN_MULTIPLIER.get()));
        }
    }

    // ---- Питьё ----

    @SubscribeEvent
    public void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        ItemStack stack = event.getItem();
        Item item = stack.getItem();
        int restore = 0;

        if (item == Items.POTION) {
            if (PotionUtils.getPotion(stack) == Potions.WATER) {
                restore = ThirstConfig.WATER_BOTTLE_RESTORE.get();
                DrinkType.rollDirtyWater(player);
            } else {
                restore = 3;
            }
        } else if (item == Items.MILK_BUCKET) {
            restore = 4;
        } else if (item == Items.HONEY_BOTTLE) {
            restore = 3;
        } else if (item == Items.MELON_SLICE) {
            restore = 2;
        } else if (item == Items.SWEET_BERRIES || item == Items.APPLE) {
            restore = 1;
        }

        if (restore > 0) {
            ThirstData.add(player, restore);
        }
    }

    /** ПКМ пустой рукой по блоку (например, по дну водоёма) — пытаемся попить. */
    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getWorld().isClientSide || event.getHand() != Hand.MAIN_HAND) return;
        PlayerEntity p = event.getPlayer();
        if (!(p instanceof ServerPlayerEntity)) return;
        if (!p.getMainHandItem().isEmpty() || !p.getOffhandItem().isEmpty()) return;
        tryDrinkFromWater((ServerPlayerEntity) p);
    }

    public static void tryDrinkFromWater(ServerPlayerEntity player) {
        long now = player.level.getGameTime();
        if (now - ThirstData.getLastDrink(player) < 8) return;
        if (ThirstData.get(player) >= ThirstData.MAX) return;

        Vector3d start = player.getEyePosition(1.0F);
        Vector3d end = start.add(player.getViewVector(1.0F).scale(4.5D));
        BlockRayTraceResult hit = player.level.clip(new RayTraceContext(
                start, end, RayTraceContext.BlockMode.OUTLINE, RayTraceContext.FluidMode.SOURCE_ONLY, player));

        if (hit.getType() != RayTraceResult.Type.BLOCK) return;
        if (!player.level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) return;

        ThirstData.setLastDrink(player, now);
        ThirstData.add(player, ThirstConfig.WATER_SOURCE_RESTORE.get());
        DrinkType.rollDirtyWater(player);
        player.level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_DRINK,
                SoundCategory.PLAYERS, 0.8F, 1.0F);
        player.swing(Hand.MAIN_HAND, true);
    }

    // ---- Синхронизация / респавн ----

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            ThirstData.sync((ServerPlayerEntity) event.getPlayer());
        }
    }

    @SubscribeEvent
    public void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) {
            ThirstData.sync((ServerPlayerEntity) event.getPlayer());
        }
    }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        if (event.isEndConquered()) {
            ThirstData.sync(player);
        } else {
            ThirstData.reset(player);
        }
    }
}
