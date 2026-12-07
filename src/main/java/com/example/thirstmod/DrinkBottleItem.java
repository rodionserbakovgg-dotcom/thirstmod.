package com.example.thirstmod;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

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
    public Component getName(ItemStack stack) {
        return Component.translatable("item.thirstmod.bottle_of", Component.translatable(type.translationKey()));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer sp) {
            type.applyTo(sp);
        }
        return LiquidUtil.returnEmpty(stack, entity, new ItemStack(Items.GLASS_BOTTLE));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (type.alcohol) {
            tooltip.add(Component.translatable("tooltip.thirstmod.alcohol").withStyle(ChatFormatting.GRAY));
        }
    }
}
