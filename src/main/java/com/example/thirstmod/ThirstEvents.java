package com.example.thirstmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;

public class ThirstEvents {

    /** Каждые 4.0 "истощения" = минус 1 единица жажды (как у голода). */
    private static final float EXHAUSTION_LIMIT = 4.0F;
    private static final float BASE_RATE = 0.003F; // за тик в покое (~67 сек на единицу)

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (player.isCreative() || player.isSpectator() || !player.isAlive()) return;

        Intoxication.tick(player);

        Difficulty difficulty = player.level().getDifficulty();

        // 1) Накопление истощения
        float rate = BASE_RATE;
        if (player.isSprinting()) rate *= 4F;
        else if (player.isSwimming()) rate *= 2F;
        rate *= BiomeThirst.multiplier(player);
        MobEffectInstance thirstFx = player.getEffect(ModEffects.THIRST.get());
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
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, false, true));
        }

        if (thirst <= 0 && ThirstConfig.DAMAGE_ENABLED.get()) {
            int t = ThirstData.getDamageTimer(player) + 1;
            if (t >= 60) {
                t = 0;
                float hp = player.getHealth();
                if (difficulty != Difficulty.PEACEFUL
                        && (hp > 10.0F || difficulty == Difficulty.HARD || (difficulty == Difficulty.NORMAL && hp > 1.0F))) {
                    player.hurt(ModDamage.thirst(player.level()), ThirstConfig.THIRST_DAMAGE.get().floatValue());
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
        if (event.getEntity() instanceof ServerPlayer player) {
            ThirstData.addExhaustion(player, (float) (0.1F * ThirstConfig.DRAIN_MULTIPLIER.get()));
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player) {
            ThirstData.addExhaustion(player, (float) (0.025F * ThirstConfig.DRAIN_MULTIPLIER.get()));
        }
    }

    // ---- Питьё ванильных предметов ----

    @SubscribeEvent
    public void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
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

    /** ПКМ пустой рукой по блоку (например, по дну водоёма) - пытаемся попить. */
    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND) return;
        Player p = event.getEntity();
        if (!(p instanceof ServerPlayer sp)) return;
        if (!p.getMainHandItem().isEmpty() || !p.getOffhandItem().isEmpty()) return;
        tryDrinkFromWater(sp);
    }

    public static void tryDrinkFromWater(ServerPlayer player) {
        long now = player.level().getGameTime();
        if (now - ThirstData.getLastDrink(player) < 8) return;
        if (ThirstData.get(player) >= ThirstData.MAX) return;

        Vec3 start = player.getEyePosition(1.0F);
        Vec3 end = start.add(player.getViewVector(1.0F).scale(4.5D));
        BlockHitResult hit = player.level().clip(new ClipContext(
                start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, player));

        if (hit.getType() != HitResult.Type.BLOCK) return;
        if (!player.level().getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) return;

        ThirstData.setLastDrink(player, now);
        ThirstData.add(player, ThirstConfig.WATER_SOURCE_RESTORE.get());
        DrinkType.rollDirtyWater(player);
        player.level().playSound(null, player.blockPosition(), SoundEvents.GENERIC_DRINK,
                SoundSource.PLAYERS, 0.8F, 1.0F);
        player.swing(InteractionHand.MAIN_HAND, true);
    }

    // ---- Синхронизация / респавн ----

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ThirstData.sync(player);
        }
    }

    @SubscribeEvent
    public void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ThirstData.sync(player);
        }
    }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (event.isEndConquered()) {
            ThirstData.sync(player);
        } else {
            ThirstData.reset(player);
        }
    }
}
