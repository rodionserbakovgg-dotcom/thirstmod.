package com.example.thirstmod;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Большая бутыль: ставится на землю, из неё можно набирать напитки и воду. */
public class LargeBottleBlock extends Block {
    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, 2);
    private static final VoxelShape SHAPE = VoxelShapes.or(
            Block.box(2, 0, 2, 14, 2, 14),
            Block.box(3, 2, 3, 13, 10, 13),
            Block.box(5, 10, 5, 11, 12, 11),
            Block.box(6, 12, 6, 10, 16, 10));

    public LargeBottleBlock(AbstractBlock.Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FILL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FILL);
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
        return new LargeBottleTile();
    }

    @Override
    public void setPlacedBy(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        TileEntity te = world.getBlockEntity(pos);
        if (te instanceof LargeBottleTile) ((LargeBottleTile) te).changed();
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.isEmpty() && !LiquidUtil.isContainerItem(held)) return ActionResultType.PASS;
        if (world.isClientSide) return ActionResultType.SUCCESS;
        TileEntity te = world.getBlockEntity(pos);
        if (!(te instanceof LargeBottleTile)) return ActionResultType.PASS;
        LargeBottleTile tile = (LargeBottleTile) te;
        if (!held.isEmpty() && LiquidUtil.interactTank(tile, player, hand)) return ActionResultType.SUCCESS;
        player.displayClientMessage(tile.statusMessage(), true);
        return ActionResultType.SUCCESS;
    }
}
