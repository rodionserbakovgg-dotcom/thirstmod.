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

/** Флакон с жижей. Правый клик, пока в другой руке заправляемое устройство или картридж, - заправляет его. */
public class VialItem extends Item {
    public VialItem(Properties props) {
        super(props);
    }

    @Override
    public ItemStack getContainerItem(ItemStack stack) {
        return new ItemStack(Items.GLASS_BOTTLE);
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack vial = player.getItemInHand(hand);
        ItemStack other = player.getItemInHand(hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND);
        boolean target = (other.getItem() instanceof VapeItem && ((VapeItem) other.getItem()).getType().refillable)
                || other.getItem() instanceof CartridgeItem;
        if (!target) return ActionResult.pass(vial);
        if (world.isClientSide) return ActionResult.sidedSuccess(vial, true);

        Flavor vf = VapeData.flavor(vial);
        int vp = VapeData.puffs(vial);
        if (vf == null || vp <= 0) return ActionResult.pass(vial);

        Flavor tf = VapeData.flavor(other);
        int tp = VapeData.puffs(other);
        int cap = other.getItem() instanceof CartridgeItem ? ((CartridgeItem) other.getItem()).capacity() : VapeData.capacity(other);
        if (tp > 0 && tf != vf) {
            player.displayClientMessage(new TranslationTextComponent("message.vapemod.no_mix"), true);
            return ActionResult.fail(vial);
        }
        int moved = Math.min(cap - tp, vp);
        if (moved <= 0) {
            player.displayClientMessage(new TranslationTextComponent("message.vapemod.full"), true);
            return ActionResult.fail(vial);
        }
        VapeData.setLiquid(other, vf, tp + moved);
        world.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundCategory.PLAYERS, 0.8F, 1.3F);
        if (vp - moved <= 0) {
            ItemStack empty = new ItemStack(Items.GLASS_BOTTLE);
            if (vial.getCount() == 1) {
                return ActionResult.success(empty);
            }
            vial.shrink(1);
            if (!player.inventory.add(empty)) player.drop(empty, false);
            return ActionResult.success(vial);
        }
        ItemStack rest = vial.copy();
        rest.setCount(1);
        VapeData.setLiquid(rest, vf, vp - moved);
        if (vial.getCount() == 1) return ActionResult.success(rest);
        vial.shrink(1);
        if (!player.inventory.add(rest)) player.drop(rest, false);
        return ActionResult.success(vial);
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
