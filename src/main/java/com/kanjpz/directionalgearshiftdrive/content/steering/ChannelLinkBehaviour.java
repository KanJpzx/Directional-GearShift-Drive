package com.kanjpz.directionalgearshiftdrive.content.steering;

import java.util.function.IntConsumer;

import org.apache.commons.lang3.tuple.Pair;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * One redstone-link receiver channel (two frequency items). Several can live on the same block entity:
 * Create's LinkBehaviour has a single static TYPE, so each channel gets its own type, and its NBT is nested
 * so the channels do not overwrite each other's "FrequencyFirst/Last" keys.
 * <p>
 * Because the type is not {@link LinkBehaviour#TYPE}, Create's LinkHandler (right-click) and LinkRenderer
 * ignore it - frequencies are set through the gearbox GUI instead.
 */
public class ChannelLinkBehaviour extends LinkBehaviour {

	private static final BehaviourType<?>[] TYPES = new BehaviourType<?>[DriveChannel.values().length];
	static {
		for (DriveChannel c : DriveChannel.values())
			TYPES[c.ordinal()] = new BehaviourType<ChannelLinkBehaviour>("steering_link_" + c.langKey());
	}

	private static final Pair<ValueBoxTransform, ValueBoxTransform> NO_SLOTS =
		ValueBoxTransform.Dual.makeSlots(HiddenSlot::new);

	private final DriveChannel channel;
	private final IntConsumer callback;

	public ChannelLinkBehaviour(SmartBlockEntity be, DriveChannel channel, IntConsumer callback) {
		super(be, NO_SLOTS);
		this.channel = channel;
		this.callback = callback;
	}

	public DriveChannel getChannel() {
		return channel;
	}

	@Override
	public BehaviourType<?> getType() {
		return TYPES[channel.ordinal()];
	}

	@Override
	public boolean isListening() {
		return true;
	}

	@Override
	public void setReceivedStrength(int networkPower) {
		if (!newPosition)
			return;
		callback.accept(networkPower);
	}

	@Override
	public void write(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
		CompoundTag sub = new CompoundTag();
		super.write(sub, registries, clientPacket);
		nbt.put(channel.nbtKey + "Link", sub);
	}

	@Override
	public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
		super.read(nbt.getCompound(channel.nbtKey + "Link"), registries, clientPacket);
	}

	/** Separate clipboard keys so copying one channel does not overwrite another. */
	@Override
	public String getClipboardKey() {
		return channel.nbtKey + "Frequencies";
	}

	/** LinkBehaviour requires slot transforms; ours are never shown or clicked. */
	private static class HiddenSlot extends ValueBoxTransform.Dual {
		HiddenSlot(boolean first) {
			super(first);
		}

		@Override
		public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
			return new Vec3(.5, .5, .5);
		}

		@Override
		public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {}
	}
}
