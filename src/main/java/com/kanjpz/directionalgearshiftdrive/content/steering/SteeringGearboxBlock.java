package com.kanjpz.directionalgearshiftdrive.content.steering;

import com.kanjpz.directionalgearshiftdrive.registry.ModBlockEntityTypes;
import com.simibubi.create.content.kinetics.RotationPropagator;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.ticks.TickPriority;

/**
 * FACING = the direction the vehicle drives (front). Power comes in from the BACK,
 * and the LEFT and RIGHT faces are the two outputs (track sprockets).
 */
public class SteeringGearboxBlock extends KineticBlock implements IBE<SteeringGearboxBlockEntity> {

	public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

	public SteeringGearboxBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
		builder.add(FACING);
		super.createBlockStateDefinition(builder);
	}

	/** Front faces away from the player, so the back (input) is towards them. */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rot) {
		return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	/** Create's wrench only knows 6-way FACING; turn ours clockwise around Y. */
	@Override
	public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
		return originalState.setValue(FACING, originalState.getValue(FACING).getClockWise());
	}

	public static Direction back(BlockState state) {
		return state.getValue(FACING).getOpposite();
	}

	public static Direction left(BlockState state) {
		return state.getValue(FACING).getCounterClockWise();
	}

	public static Direction right(BlockState state) {
		return state.getValue(FACING).getClockWise();
	}

	// --- GUI ---

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
		BlockHitResult hit) {
		if (player.isShiftKeyDown())
			return InteractionResult.PASS;
		if (level.isClientSide)
			return InteractionResult.SUCCESS;
		withBlockEntityDo(level, pos, be -> {
			if (player instanceof ServerPlayer sp)
				sp.openMenu(be, buf -> buf.writeBlockPos(pos));
		});
		return InteractionResult.SUCCESS;
	}

	// --- IRotate ---

	@Override
	public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
		return face == back(state) || face == left(state) || face == right(state);
	}

	/** Like a horizontal Create gearbox: all shafts are horizontal, so the "box" axis is Y. */
	@Override
	public Axis getRotationAxis(BlockState state) {
		return Axis.Y;
	}

	/** The axis never changes, so also compare FACING - otherwise turning the block would not re-link shafts. */
	@Override
	protected boolean areStatesKineticallyEquivalent(BlockState oldState, BlockState newState) {
		return super.areStatesKineticallyEquivalent(oldState, newState)
			&& oldState.getValue(FACING) == newState.getValue(FACING);
	}

	// --- Re-propagate after a signal change (same trick as Create's Gearshift) ---

	public void detachKinetics(Level level, BlockPos pos) {
		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof KineticBlockEntity kbe))
			return;
		RotationPropagator.handleRemoved(level, pos, kbe);
		level.scheduleTick(pos, this, 1, TickPriority.EXTREMELY_HIGH);
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		BlockEntity be = level.getBlockEntity(pos);
		if (be instanceof KineticBlockEntity kbe)
			RotationPropagator.handleAdded(level, pos, kbe);
	}

	// --- IBE ---

	@Override
	public Class<SteeringGearboxBlockEntity> getBlockEntityClass() {
		return SteeringGearboxBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends SteeringGearboxBlockEntity> getBlockEntityType() {
		return ModBlockEntityTypes.STEERING_GEARBOX.get();
	}
}
