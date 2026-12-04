package com.example.thirstmod;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.INamedContainerProvider;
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
import net.minecraftforge.fml.network.NetworkHooks;

import javax.annotation.Nullable;

/** Большая бутыль: ставится на землю, ПКМ открывает меню. */
public class LargeBottleBlock extends Block {
    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, 2);
    private static final VoxelShape SHAPE = VoxelShapes.or(
            Block.box(1, 0, 1, 15, 12, 15),
            Block.box(2, 12, 2, 14, 13, 14),
            Block.box(4, 13, 4, 12, 16, 12));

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
    public void onRemove(BlockState state, World world, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock())) {
            TileEntity te = world.getBlockEntity(pos);
            if (te instanceof TankTileBase) ((TankTileBase) te).dropContents();
        }
        super.onRemove(state, world, pos, newState, moving);
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.isEmpty() && !LiquidUtil.isContainerItem(held)) return ActionResultType.PASS;
        if (world.isClientSide) return ActionResultType.SUCCESS;
        TileEntity te = world.getBlockEntity(pos);
        if (!(te instanceof LargeBottleTile)) return ActionResultType.PASS;
        LargeBottleTile tile = (LargeBottleTile) te;
        if (LiquidUtil.interactHand(tile, player, hand)) return ActionResultType.SUCCESS;
        player.displayClientMessage(tile.statusMessage(), true);
        return ActionResultType.SUCCESS;
    }
}
