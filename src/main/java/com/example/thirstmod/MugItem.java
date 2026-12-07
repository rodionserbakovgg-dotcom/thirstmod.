package com.example.thirstmod;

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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import javax.annotation.Nullable;
import java.util.List;

/** Кружка: пустая стакается по 16, налитая - по одной. Хранит напиток в NBT "Drink". */
public class MugItem extends Item {
    public MugItem(Properties props) {
        super(props);
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return LiquidUtil.getDrink(stack) != null ? 1 : 16;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return LiquidUtil.getDrink(stack) != null ? UseAnim.DRINK : UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public Component getName(ItemStack stack) {
        DrinkType d = LiquidUtil.getDrink(stack);
        if (d == null) return super.getName(stack);
        return Component.translatable("item.thirstmod.mug_filled", Component.translatable(d.translationKey()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        DrinkType d = LiquidUtil.getDrink(stack);
        if (d != null) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        // пустая кружка - набрать воды из водоёма
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() == HitResult.Type.BLOCK && level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) {
            if (!level.isClientSide) {
                level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
            ItemStack result = LiquidUtil.exchange(stack, player, LiquidUtil.filledMug(DrinkType.DIRTY_WATER));
            return InteractionResultHolder.sidedSuccess(result, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        DrinkType d = LiquidUtil.getDrink(stack);
        if (d != null && entity instanceof ServerPlayer sp) {
            d.applyTo(sp);
        }
        if (d == null) return stack;
        return LiquidUtil.returnEmpty(stack, entity, new ItemStack(this));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        DrinkType d = LiquidUtil.getDrink(stack);
        if (d != null && d.alcohol) {
            tooltip.add(Component.translatable("tooltip.thirstmod.alcohol"));
        }
    }
}
