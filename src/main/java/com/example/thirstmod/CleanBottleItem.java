package com.example.thirstmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Бутылка очищенной (или слабо очищенной) воды. Внешний вид - ванильная бутылка с другим цветом жидкости. */
public class CleanBottleItem extends Item {
    private final DrinkType type;

    public CleanBottleItem(Properties props, DrinkType type) {
        super(props);
        this.type = type;
    }

    public DrinkType getType() {
        return type;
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
}
