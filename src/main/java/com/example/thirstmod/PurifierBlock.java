package com.example.thirstmod;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class PurifierBlock extends HorizontalBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);

    public PurifierBlock(AbstractBlock.Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVE);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockItemUseContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        return SHAPE;
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new PurifierTile();
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean charcoal = held.getItem() == Items.CHARCOAL;
        if (!held.isEmpty() && !charcoal && !LiquidUtil.isContainerItem(held)) return ActionResultType.PASS;
        if (world.isClientSide) return ActionResultType.SUCCESS;
        TileEntity te = world.getBlockEntity(pos);
        if (!(te instanceof PurifierTile)) return ActionResultType.PASS;
        PurifierTile tile = (PurifierTile) te;

        if (charcoal) {
            if (tile.addFilter()) {
                held.shrink(1);
                world.playSound(null, pos, SoundEvents.GRAVEL_PLACE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                player.displayClientMessage(new TranslationTextComponent("message.thirstmod.filter_added",
                        tile.getFilter(), PurifierTile.MAX_FILTER), true);
            } else {
                player.displayClientMessage(new TranslationTextComponent("message.thirstmod.filter_full"), true);
            }
            return ActionResultType.SUCCESS;
        }
        if (!held.isEmpty() && LiquidUtil.interactTank(tile, player, hand)) return ActionResultType.SUCCESS;
        player.displayClientMessage(tile.statusMessage(), true);
        return ActionResultType.SUCCESS;
    }
}
