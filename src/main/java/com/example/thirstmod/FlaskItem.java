package com.example.thirstmod;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;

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
    public boolean doesSneakBypassUse(ItemStack stack, IWorldReader world, BlockPos pos, PlayerEntity player) {
        return true;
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
        DrinkType cur = LiquidUtil.getDrink(stack);
        int sips = cur == null ? 0 : LiquidUtil.getSips(stack);

        BlockRayTraceResult hit = getPlayerPOVHitResult(world, player, RayTraceContext.FluidMode.SOURCE_ONLY);
        if (hit.getType() == RayTraceResult.Type.BLOCK
                && world.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)
                && sips < capacity
                && (cur == null || sips == 0 || cur == DrinkType.DIRTY_WATER)) {
            if (!world.isClientSide) {
                LiquidUtil.setContent(stack, DrinkType.DIRTY_WATER, capacity);
                world.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundCategory.PLAYERS, 1.0F, 1.0F);
            }
            return ActionResult.sidedSuccess(stack, world.isClientSide);
        }
        if (cur != null && sips > 0) {
            player.startUsingItem(hand);
            return ActionResult.consume(stack);
        }
        return ActionResult.pass(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, World world, LivingEntity entity) {
        DrinkType d = LiquidUtil.getDrink(stack);
        int sips = LiquidUtil.getSips(stack);
        if (d != null && sips > 0 && entity instanceof ServerPlayerEntity) {
            d.applyTo((ServerPlayerEntity) entity);
            LiquidUtil.setSips(stack, sips - 1);
        }
        return stack;
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return LiquidUtil.getDrink(stack) != null && LiquidUtil.getSips(stack) > 0;
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        return 1.0D - (double) LiquidUtil.getSips(stack) / (double) capacity;
    }

    @Override
    public int getRGBDurabilityForDisplay(ItemStack stack) {
        DrinkType d = LiquidUtil.getDrink(stack);
        return d == null ? 0xFFFFFF : d.color;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        DrinkType d = LiquidUtil.getDrink(stack);
        int sips = LiquidUtil.getSips(stack);
        if (d != null && sips > 0) {
            tooltip.add(new TranslationTextComponent("tooltip.thirstmod.flask",
                    new TranslationTextComponent(d.translationKey()), sips, capacity).withStyle(TextFormatting.GRAY));
        } else {
            tooltip.add(new TranslationTextComponent("tooltip.thirstmod.flask_empty").withStyle(TextFormatting.GRAY));
        }
    }
}
