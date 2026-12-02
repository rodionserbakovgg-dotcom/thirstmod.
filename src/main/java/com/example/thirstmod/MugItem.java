package com.example.thirstmod;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** Кружка: пустая стакается по 16, налитая - по одной. Хранит напиток в NBT "Drink". */
public class MugItem extends Item {
    public MugItem(Properties props) {
        super(props);
    }

    @Override
    public int getItemStackLimit(ItemStack stack) {
        return LiquidUtil.getDrink(stack) != null ? 1 : 16;
    }

    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return LiquidUtil.getDrink(stack) != null ? UseAction.DRINK : UseAction.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public ITextComponent getName(ItemStack stack) {
        DrinkType d = LiquidUtil.getDrink(stack);
        if (d == null) return super.getName(stack);
        return new TranslationTextComponent("item.thirstmod.mug_filled", new TranslationTextComponent(d.translationKey()));
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        DrinkType d = LiquidUtil.getDrink(stack);
        if (d != null) {
            player.startUsingItem(hand);
            return ActionResult.consume(stack);
        }
        // пустая кружка - набрать воды из водоёма
        BlockRayTraceResult hit = getPlayerPOVHitResult(world, player, RayTraceContext.FluidMode.SOURCE_ONLY);
        if (hit.getType() == RayTraceResult.Type.BLOCK && world.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) {
            if (!world.isClientSide) {
                world.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundCategory.PLAYERS, 1.0F, 1.0F);
            }
            ItemStack result = LiquidUtil.exchange(stack, player, LiquidUtil.filledMug(DrinkType.DIRTY_WATER));
            return ActionResult.sidedSuccess(result, world.isClientSide);
        }
        return ActionResult.pass(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, World world, LivingEntity entity) {
        DrinkType d = LiquidUtil.getDrink(stack);
        if (d != null && entity instanceof ServerPlayerEntity) {
            d.applyTo((ServerPlayerEntity) entity);
        }
        if (d == null) return stack;
        return LiquidUtil.returnEmpty(stack, entity, new ItemStack(this));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        DrinkType d = LiquidUtil.getDrink(stack);
        if (d != null && d.alcohol) {
            tooltip.add(new TranslationTextComponent("tooltip.thirstmod.alcohol"));
        }
    }
}
