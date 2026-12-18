package com.kanjpz.directionalgearshiftdrive.content.steering;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws the three half shafts (back, left, right), scaling each output's angle by the
 * block entity's speed modifier - same approach as Create's SplitShaftRenderer.
 * There is no Flywheel visual for this block, so this renderer must NOT bail out when
 * visualization is supported (Flywheel falls back to the BER for unvisualized block entities).
 */
public class SteeringGearboxRenderer extends KineticBlockEntityRenderer<SteeringGearboxBlockEntity> {

	public SteeringGearboxRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected void renderSafe(SteeringGearboxBlockEntity be, float partialTicks, PoseStack ms,
		MultiBufferSource buffer, int light, int overlay) {
		BlockState state = be.getBlockState();
		BlockPos pos = be.getBlockPos();
		float time = AnimationTickHolder.getRenderTime(be.getLevel());

		for (Direction direction : new Direction[] {
			SteeringGearboxBlock.back(state), SteeringGearboxBlock.left(state), SteeringGearboxBlock.right(state) }) {
			Axis axis = direction.getAxis();
			float angle = (time * be.getSpeed() * 3f / 10) % 360;
			angle *= be.getRotationSpeedModifier(direction);
			angle += getRotationOffsetForPosition(be, pos, axis);
			angle = angle / 180f * (float) Math.PI;

			SuperByteBuffer shaft = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, direction);
			kineticRotationTransform(shaft, be, axis, angle, light);
			shaft.renderInto(ms, buffer.getBuffer(RenderType.solid()));
		}
	}
}
