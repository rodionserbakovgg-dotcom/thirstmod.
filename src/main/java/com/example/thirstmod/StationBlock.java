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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Котёл для напитков (barrel=false) и бочка для брожения (barrel=true). */
public class StationBlock extends HorizontalBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    private static final VoxelShape KETTLE_SHAPE = Block.box(2, 0, 2, 14, 13, 14);
    private static final VoxelShape BARREL_SHAPE = Block.box(1.75, 0, 2.75, 14.25, 14, 13.25);

    private final boolean barrel;

    public StationBlock(AbstractBlock.Properties props, boolean barrel) {
        super(props);
        this.barrel = barrel;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ACTIVE, false));
    }

    public boolean isBarrel() {
        return barrel;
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
        return barrel ? BARREL_SHAPE : KETTLE_SHAPE;
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new StationTile();
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean ingredient = StationTile.recipeFor(held, barrel) != null;
        if (!held.isEmpty() && !ingredient && !LiquidUtil.isContainerItem(held)) return ActionResultType.PASS;
        if (world.isClientSide) return ActionResultType.SUCCESS;
        TileEntity te = world.getBlockEntity(pos);
        if (!(te instanceof StationTile)) return ActionResultType.PASS;
        StationTile tile = (StationTile) te;

        if (ingredient) {
            boolean honey = held.getItem() == Items.HONEY_BOTTLE;
            if (tile.startRecipe(held) != null) {
                if (honey) player.setItemInHand(hand, LiquidUtil.exchange(held, player, new ItemStack(Items.GLASS_BOTTLE)));
                else held.shrink(1);
                return ActionResultType.SUCCESS;
            }
        } else if (!held.isEmpty() && LiquidUtil.interactTank(tile, player, hand)) {
            return ActionResultType.SUCCESS;
        }
        player.displayClientMessage(tile.statusMessage(), true);
        return ActionResultType.SUCCESS;
    }
}
