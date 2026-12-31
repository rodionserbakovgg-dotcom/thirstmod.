package com.example.vapemod;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.List;

/** Вейп-устройство. Затяжка лечит здоровье в зависимости от вкуса жижи, но голод не утоляет. */
public class VapeItem extends Item {
    private final VapeType type;

    public VapeItem(Properties props, VapeType type) {
        super(props);
        this.type = type;
    }

    public VapeType getType() {
        return type;
    }

    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return UseAction.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 24;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // флакон в другой руке: сначала заправляем устройство (без разборки), и только потом затягиваемся
        Hand other = hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
        VialItem.Result refill = VialItem.tryRefill(player, other, hand);
        if (refill == VialItem.Result.REFILLED) return ActionResult.sidedSuccess(stack, world.isClientSide);
        if (refill == VialItem.Result.MIX) {
            if (!world.isClientSide) player.displayClientMessage(new TranslationTextComponent("message.vapemod.no_mix"), true);
            return ActionResult.fail(stack);
        }
        if (player.getCooldowns().isOnCooldown(this)) return ActionResult.fail(stack);
        if (VapeData.flavor(stack) == null || VapeData.puffs(stack) <= 0) {
            if (!world.isClientSide) player.displayClientMessage(new TranslationTextComponent("message.vapemod.empty"), true);
            return ActionResult.fail(stack);
        }
        if (VapeData.energy(stack) < VapeConfig.ENERGY_PER_PUFF.get()) {
            if (!world.isClientSide) player.displayClientMessage(new TranslationTextComponent("message.vapemod.discharged"), true);
            return ActionResult.fail(stack);
        }
        if (!world.isClientSide) ModeState.set(player.getUUID(), false);
        player.startUsingItem(hand);
        return ActionResult.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, World world, LivingEntity entity) {
        if (world.isClientSide || !(entity instanceof ServerPlayerEntity)) return stack;
        ServerPlayerEntity player = (ServerPlayerEntity) entity;
        Flavor flavor = VapeData.flavor(stack);
        int puffs = VapeData.puffs(stack);
        int cost = VapeConfig.ENERGY_PER_PUFF.get();
        if (flavor == null || puffs <= 0 || VapeData.energy(stack) < cost) return stack;

        VapeData.setLiquid(stack, flavor, puffs - 1);
        VapeData.setEnergy(stack, VapeData.energy(stack) - cost);

        // лечение: вкус x тип устройства x койл. Голод не трогаем.
        float heal = flavor.heal * type.healMult * CoilItem.MULT[VapeData.coilTier(stack)];
        heal = Math.min(heal, VapeConfig.MAX_HEAL.get().floatValue());
        player.heal(heal);
        flavor.applyExtra(player);

        // объёмный пар: обычный, колечки (Shift) или дым вниз (Ctrl)
        VaporEffects.Mode mode = VaporEffects.modeOf(player);
        VaporEffects.spawn((ServerWorld) world, player, mode);
        world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_EXTINGUISH,
                SoundCategory.PLAYERS, 0.25F, mode == VaporEffects.Mode.RINGS ? 2.0F : 1.7F);
        ModeState.set(player.getUUID(), false);

        player.getCooldowns().addCooldown(this, VapeConfig.PUFF_COOLDOWN.get());

        // слишком частые затяжки - кашель
        if (VapeConfig.COUGH.get()) {
            CompoundNBT data = player.getPersistentData();
            long now = world.getGameTime();
            int count = (now - data.getLong("vapemod_last") < 600L) ? data.getInt("vapemod_count") + 1 : 1;
            data.putLong("vapemod_last", now);
            if (count >= 8) {
                count = 0;
                player.addEffect(new EffectInstance(Effects.CONFUSION, 120, 0));
                player.displayClientMessage(new TranslationTextComponent("message.vapemod.cough"), true);
            }
            data.putInt("vapemod_count", count);
        }
        return stack;
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return VapeData.energy(stack) < VapeData.maxEnergy(stack);
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        return 1.0D - (double) VapeData.energy(stack) / Math.max(1, VapeData.maxEnergy(stack));
    }

    @Override
    public int getRGBDurabilityForDisplay(ItemStack stack) {
        return 0x3FD0FF;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        Flavor f = VapeData.flavor(stack);
        int coil = VapeData.coilTier(stack);
        if (f != null && VapeData.puffs(stack) > 0) {
            tooltip.add(new TranslationTextComponent("tooltip.vapemod.flavor", new TranslationTextComponent(f.translationKey()))
                    .withStyle(TextFormatting.GRAY));
            float heal = Math.min(f.heal * type.healMult * CoilItem.MULT[coil], VapeConfig.MAX_HEAL.get().floatValue());
            tooltip.add(new TranslationTextComponent("tooltip.vapemod.heal", String.format("%.1f", heal))
                    .withStyle(TextFormatting.RED));
            tooltip.add(new TranslationTextComponent("tooltip.vapemod.puffs", VapeData.puffs(stack), VapeData.capacity(stack))
                    .withStyle(TextFormatting.GRAY));
        } else {
            tooltip.add(new TranslationTextComponent("tooltip.vapemod.no_liquid").withStyle(TextFormatting.GRAY));
        }
        tooltip.add(new TranslationTextComponent("tooltip.vapemod.charge", VapeData.energy(stack), VapeData.maxEnergy(stack))
                .withStyle(TextFormatting.AQUA));
        tooltip.add(new TranslationTextComponent("tooltip.vapemod.coil_power", CoilItem.MULT[coil]).withStyle(TextFormatting.DARK_GRAY));
        tooltip.add(new TranslationTextComponent(type.refillable ? "tooltip.vapemod.refillable" : "tooltip.vapemod.disposable")
                .withStyle(TextFormatting.DARK_GRAY));
        tooltip.add(new TranslationTextComponent("tooltip.vapemod.modes").withStyle(TextFormatting.DARK_GRAY));
        Print p = Print.byIndex(VapeData.print(stack));
        if (p != null) {
            tooltip.add(new TranslationTextComponent("tooltip.vapemod.print", new TranslationTextComponent(p.translationKey()))
                    .withStyle(TextFormatting.DARK_GRAY));
        }
    }
}
