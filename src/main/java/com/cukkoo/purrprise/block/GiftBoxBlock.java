package com.cukkoo.purrprise.block;

import com.cukkoo.purrprise.PurrpriseMod;
import com.cukkoo.purrprise.block.entity.GiftBoxBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class GiftBoxBlock extends BlockWithEntity {
    public static final MapCodec<GiftBoxBlock> CODEC = createCodec(GiftBoxBlock::new);
    public static final BooleanProperty OPEN = Properties.OPEN;
    public static final BooleanProperty POWERED = Properties.POWERED;
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final EnumProperty<BoxColor> COLOR = EnumProperty.of("color", BoxColor.class);

    private static final VoxelShape CLOSED_SHAPE = Block.createCuboidShape(1.5, 0.0, 1.5, 14.5, 12.5, 14.5);
    private static final VoxelShape OPEN_SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 10.0, 14.0);

    public GiftBoxBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState()
                .with(OPEN, false)
                .with(POWERED, false)
                .with(FACING, Direction.NORTH)
                .with(COLOR, BoxColor.RED));
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(OPEN, POWERED, FACING, COLOR);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState()
                .with(FACING, ctx.getHorizontalPlayerFacing().getOpposite())
                .with(OPEN, false)
                .with(POWERED, ctx.getWorld().isReceivingRedstonePower(ctx.getBlockPos()))
                .with(COLOR, BoxColor.RED);
    }

    @Override
    protected BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(OPEN) ? OPEN_SHAPE : CLOSED_SHAPE;
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Nullable
    private static BoxColor getColorFromDye(Item item) {
        if (item == Items.RED_DYE) return BoxColor.RED;
        if (item == Items.PINK_DYE || item == Items.MAGENTA_DYE) return BoxColor.PINK;
        if (item == Items.BLUE_DYE || item == Items.LIGHT_BLUE_DYE || item == Items.CYAN_DYE) return BoxColor.BLUE;
        if (item == Items.BLACK_DYE || item == Items.GRAY_DYE) return BoxColor.BLACK;
        return null;
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
                                             PlayerEntity player, Hand hand, BlockHitResult hit) {
        BoxColor newColor = getColorFromDye(stack.getItem());
        if (newColor != null && state.get(COLOR) != newColor) {
            if (!world.isClient) {
                world.setBlockState(pos, state.with(COLOR, newColor), Block.NOTIFY_ALL);
                if (!player.isCreative()) {
                    stack.decrement(1);
                }
                world.playSound(null, pos, SoundEvents.ITEM_DYE_USE, SoundCategory.BLOCKS, 0.9f, 1.15f);
                if (world instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(
                            PurrpriseMod.CONFETTI_PARTICLE,
                            pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5,
                            12, 0.25, 0.15, 0.25, 0.0
                    );
                }
            }
            return ItemActionResult.success(world.isClient);
        }
        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (state.get(OPEN)) {
            return ActionResult.PASS;
        }

        if (!world.isClient) {
            openBox(state, world, pos);
        }

        return ActionResult.success(world.isClient);
    }

    @Override
    protected void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        if (!world.isClient) {
            boolean poweredNow = world.isReceivingRedstonePower(pos);
            boolean wasPowered = state.get(POWERED);
            if (poweredNow != wasPowered) {
                BlockState updated = state.with(POWERED, poweredNow);
                world.setBlockState(pos, updated, Block.NOTIFY_ALL);
                if (poweredNow && !updated.get(OPEN)) {
                    openBox(updated, world, pos);
                }
            }
        }
    }

    private static void openBox(BlockState state, World world, BlockPos pos) {
        world.setBlockState(pos, state.with(OPEN, true), Block.NOTIFY_ALL);

        if (world.getBlockEntity(pos) instanceof GiftBoxBlockEntity giftBoxEntity) {
            giftBoxEntity.startShow();
        }

        // Ozel "Pop!" partili acilis sesi
        world.playSound(null, pos, PurrpriseMod.BOX_POP_EVENT, SoundCategory.BLOCKS, 0.95f, 1.0f);

        if (world instanceof ServerWorld serverWorld) {
            // Renkli havaya firlayip suzulen kagit konfetiler
            serverWorld.spawnParticles(
                    PurrpriseMod.CONFETTI_PARTICLE,
                    pos.getX() + 0.5, pos.getY() + 0.72, pos.getZ() + 0.5,
                    36, 0.16, 0.08, 0.16, 0.0
            );
            serverWorld.spawnParticles(
                    ParticleTypes.NOTE,
                    pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
                    6, 0.25, 0.15, 0.25, 0.5
            );
            serverWorld.spawnParticles(
                    ParticleTypes.HEART,
                    pos.getX() + 0.5, pos.getY() + 0.95, pos.getZ() + 0.5,
                    4, 0.22, 0.15, 0.22, 0.05
            );
        }
    }

    @Override
    protected boolean hasComparatorOutput(BlockState state) {
        return true;
    }

    @Override
    protected int getComparatorOutput(BlockState state, World world, BlockPos pos) {
        return state.get(OPEN) ? 15 : 0;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new GiftBoxBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return validateTicker(type, PurrpriseMod.GIFT_BOX_BLOCK_ENTITY, GiftBoxBlockEntity::tick);
    }
}