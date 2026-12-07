package com.example.thirstmod;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import javax.annotation.Nullable;
import java.util.List;

/** Фляга с несколькими глотками. */
public class FlaskItem extends Item {
    private final int capacity;

    public FlaskItem(Properties props, int capacity) {
        super(props);
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }

    /** Чтобы Shift+ПКМ по большой бутыли работал (переливание). */
    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return true;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 24;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        DrinkType cur = LiquidUtil.getDrink(stack);
        int sips = cur == null ? 0 : LiquidUtil.getSips(stack);

        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() == HitResult.Type.BLOCK
                && level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)
                && sips < capacity
                && (cur == null || sips == 0 || cur == DrinkType.DIRTY_WATER)) {
            if (!level.isClientSide) {
                LiquidUtil.setContent(stack, DrinkType.DIRTY_WATER, capacity);
                level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (cur != null && sips > 0) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        DrinkType d = LiquidUtil.getDrink(stack);
        int sips = LiquidUtil.getSips(stack);
        if (d != null && sips > 0 && entity instanceof ServerPlayer sp) {
            d.applyTo(sp);
            LiquidUtil.setSips(stack, sips - 1);
        }
        return stack;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return LiquidUtil.getDrink(stack) != null && LiquidUtil.getSips(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * LiquidUtil.getSips(stack) / (float) capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        DrinkType d = LiquidUtil.getDrink(stack);
        return d == null ? 0xFFFFFF : d.color;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        DrinkType d = LiquidUtil.getDrink(stack);
        int sips = LiquidUtil.getSips(stack);
        if (d != null && sips > 0) {
            tooltip.add(Component.translatable("tooltip.thirstmod.flask",
                    Component.translatable(d.translationKey()), sips, capacity).withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.thirstmod.flask_empty").withStyle(ChatFormatting.GRAY));
        }
    }
}
