package com.example.vapemod;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** Флакон с жижей. Заправляет устройство или картридж прямо в руке, без разборки. */
public class VialItem extends Item {
    public enum Result { REFILLED, FULL, MIX, NONE }

    public VialItem(Properties props) {
        super(props);
    }

    @Override
    public ItemStack getContainerItem(ItemStack stack) {
        return new ItemStack(Items.GLASS_BOTTLE);
    }

    /**
     * Переливает жижу из флакона (в руке vialHand) в устройство или картридж (в руке targetHand).
     * Работает с любым устройством, даже если в нём уже есть жижа того же вкуса.
     */
    public static Result tryRefill(PlayerEntity player, Hand vialHand, Hand targetHand) {
        ItemStack vial = player.getItemInHand(vialHand);
        ItemStack target = player.getItemInHand(targetHand);
        if (!(vial.getItem() instanceof VialItem)) return Result.NONE;
        if (!(target.getItem() instanceof VapeItem) && !(target.getItem() instanceof CartridgeItem)) return Result.NONE;

        Flavor vf = VapeData.flavor(vial);
        int vp = VapeData.puffs(vial);
        if (vf == null || vp <= 0) return Result.NONE;

        Flavor tf = VapeData.flavor(target);
        int tp = VapeData.puffs(target);
        int cap = target.getItem() instanceof CartridgeItem ? ((CartridgeItem) target.getItem()).capacity()
                : VapeData.capacity(target);
        if (tp > 0 && tf != vf) return Result.MIX;
        int moved = Math.min(cap - tp, vp);
        if (moved <= 0) return Result.FULL;

        if (!player.level.isClientSide) {
            VapeData.setLiquid(target, vf, tp + moved);
            player.level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundCategory.PLAYERS, 0.8F, 1.3F);

            int left = vp - moved;
            ItemStack rest;
            if (left <= 0) {
                rest = new ItemStack(Items.GLASS_BOTTLE);
            } else {
                rest = vial.copy();
                rest.setCount(1);
                VapeData.setLiquid(rest, vf, left);
            }
            if (vial.getCount() == 1) {
                player.setItemInHand(vialHand, rest);
            } else {
                vial.shrink(1);
                if (!player.inventory.add(rest)) player.drop(rest, false);
            }
        }
        return Result.REFILLED;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        Hand other = hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
        Result r = tryRefill(player, hand, other);
        ItemStack now = player.getItemInHand(hand);
        switch (r) {
            case REFILLED:
                return ActionResult.sidedSuccess(now, world.isClientSide);
            case MIX:
                if (!world.isClientSide) player.displayClientMessage(new TranslationTextComponent("message.vapemod.no_mix"), true);
                return ActionResult.fail(now);
            case FULL:
                if (!world.isClientSide) player.displayClientMessage(new TranslationTextComponent("message.vapemod.full"), true);
                return ActionResult.fail(now);
            default:
                return ActionResult.pass(now);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        Flavor f = VapeData.flavor(stack);
        if (f != null) {
            tooltip.add(new TranslationTextComponent("tooltip.vapemod.flavor", new TranslationTextComponent(f.translationKey()))
                    .withStyle(TextFormatting.GRAY));
            tooltip.add(new TranslationTextComponent("tooltip.vapemod.puffs", VapeData.puffs(stack), VapeData.VIAL_CAPACITY)
                    .withStyle(TextFormatting.GRAY));
            tooltip.add(new TranslationTextComponent("tooltip.vapemod.vial_hint").withStyle(TextFormatting.DARK_GRAY));
        }
    }
}
