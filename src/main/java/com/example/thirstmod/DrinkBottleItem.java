package com.example.thirstmod;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** Бутылка с напитком: у каждого напитка своя текстура. После питья остаётся стеклянная бутылка. */
public class DrinkBottleItem extends Item {
    private final DrinkType type;

    public DrinkBottleItem(Properties props, DrinkType type) {
        super(props);
        this.type = type;
    }

    public DrinkType getType() {
        return type;
    }

    @Override
    public ITextComponent getName(ItemStack stack) {
        return new TranslationTextComponent("item.thirstmod.bottle_of", new TranslationTextComponent(type.translationKey()));
    }

    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return UseAction.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        player.startUsingItem(hand);
        return ActionResult.consume(player.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, World world, LivingEntity entity) {
        if (entity instanceof ServerPlayerEntity) {
            type.applyTo((ServerPlayerEntity) entity);
        }
        return LiquidUtil.returnEmpty(stack, entity, new ItemStack(Items.GLASS_BOTTLE));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        if (type.alcohol) {
            tooltip.add(new TranslationTextComponent("tooltip.thirstmod.alcohol").withStyle(TextFormatting.GRAY));
        }
    }
}
