package com.kanjpz.directionalgearshiftdrive.content.steering;

import java.util.List;

import com.kanjpz.directionalgearshiftdrive.Config;
import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * World-of-Tanks style tank drive. Engine power enters at the back; the left/right faces drive the tracks.
 * <ul>
 * <li>W / S: both tracks forward / backward.</li>
 * <li>W or S + A / D: inner track slows (arc turn while moving).</li>
 * <li>A / D alone: tracks run opposite ways (turn on the spot).</li>
 * <li>No input: tracks stop.</li>
 * </ul>
 * Running the gearbox puts a flat stress load on the network (default 1028 SU), whatever the RPM.
 * Signals are analog (0-15): a Linked Controller (always 15) gives full input.
 */
public class SteeringGearboxBlockEntity extends SplitShaftBlockEntity implements MenuProvider {

	// NOTE: no field initializers here! Create calls addBehaviours() from the SmartBlockEntity
	// constructor, i.e. BEFORE this class's initializers run. The arrays are created in
	// addBehaviours(); an initializer would run afterwards and wipe them.
	private int[] signals;
	private ChannelLinkBehaviour[] links;
	private boolean invertDrive;
	private boolean invertSteering;

	public SteeringGearboxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		super.addBehaviours(behaviours);
		signals = new int[DriveChannel.values().length];
		links = new ChannelLinkBehaviour[DriveChannel.values().length];
		for (DriveChannel c : DriveChannel.values()) {
			links[c.ordinal()] = new ChannelLinkBehaviour(this, c, s -> onSignal(c, s));
			behaviours.add(links[c.ordinal()]);
		}
	}

	public ChannelLinkBehaviour getLink(DriveChannel channel) {
		return links[channel.ordinal()];
	}

	public int getSignal(DriveChannel channel) {
		return signals[channel.ordinal()];
	}

	private void onSignal(DriveChannel channel, int strength) {
		if (level == null || level.isClientSide)
			return;
		if (signals[channel.ordinal()] == strength)
			return;
		signals[channel.ordinal()] = strength;
		reconnect();
	}

	// --- toggles (from GUI buttons) ---

	public boolean isInvertDrive() {
		return invertDrive;
	}

	public boolean isInvertSteering() {
		return invertSteering;
	}

	public void toggleInvertDrive() {
		invertDrive = !invertDrive;
		reconnect();
	}

	public void toggleInvertSteering() {
		invertSteering = !invertSteering;
		reconnect();
	}

	/** Sync and re-propagate rotation so the new track speeds take effect (Gearshift trick). */
	private void reconnect() {
		setChanged();
		sendData();
		if (getBlockState().getBlock() instanceof SteeringGearboxBlock block)
			block.detachKinetics(level, worldPosition);
	}

	// --- stress ---

	/**
	 * Create's network stress = impact x |RPM|. To charge a flat amount of SU whenever the gearbox
	 * runs (any input, any RPM), the impact is set to stress / |RPM|.
	 */
	@Override
	public float calculateStressApplied() {
		float impact = super.calculateStressApplied();
		float rpm = Math.abs(getTheoreticalSpeed());
		if (rpm > 0)
			impact += Config.STRESS.get().floatValue() / rpm;
		lastStressApplied = impact;
		return impact;
	}

	/** Impact depends on RPM, so refresh it in the network whenever the input speed changes. */
	@Override
	public void onSpeedChanged(float previousSpeed) {
		super.onSpeedChanged(previousSpeed);
		if (level != null && !level.isClientSide && hasNetwork())
			getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
	}

	// --- drive logic ---

	/** Track speed multipliers {left, right}, each -1..1, relative to the input. 0 = that track stopped. */
	public float[] getTrackFactors() {
		float throttle = (getSignal(DriveChannel.FORWARD) - getSignal(DriveChannel.BACKWARD)) / 15f;
		float steer = (getSignal(DriveChannel.RIGHT) - getSignal(DriveChannel.LEFT)) / 15f; // + = right
		if (invertSteering)
			steer = -steer;

		float left;
		float right;
		if (throttle != 0) {
			// Moving: slow the inner track. slowdown = how much the inner track loses at full steering.
			float slowdown = 1f - Config.MOVING_TURN_INNER_TRACK.get().floatValue();
			left = throttle * (steer < 0 ? 1f + steer * slowdown : 1f);
			right = throttle * (steer > 0 ? 1f - steer * slowdown : 1f);
		} else {
			// Stationary: pivot. Turning right = left track forward, right track back.
			float pivot = Config.PIVOT_SPEED.get().floatValue();
			left = steer * pivot;
			right = -steer * pivot;
		}

		if (invertDrive) {
			left = -left;
			right = -right;
		}
		return new float[] { left, right };
	}

	@Override
	public float getRotationSpeedModifier(Direction face) {
		if (!hasSource())
			return 1;
		BlockState state = getBlockState();
		// Only drive when power enters from the back; from a side it behaves like a plain gearbox.
		if (getSourceFacing() != SteeringGearboxBlock.back(state))
			return 1;
		if (face == SteeringGearboxBlock.left(state))
			return getTrackFactors()[0];
		if (face == SteeringGearboxBlock.right(state))
			return getTrackFactors()[1];
		return 1;
	}

	@Override
	protected boolean isNoisy() {
		return false;
	}

	// --- NBT ---

	@Override
	public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
		compound.putIntArray("Signals", signals);
		compound.putBoolean("InvertDrive", invertDrive);
		compound.putBoolean("InvertSteering", invertSteering);
		super.write(compound, registries, clientPacket);
	}

	@Override
	protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
		int[] saved = compound.getIntArray("Signals");
		for (int i = 0; i < signals.length; i++)
			signals[i] = i < saved.length ? saved[i] : 0;
		invertDrive = compound.getBoolean("InvertDrive");
		invertSteering = compound.getBoolean("InvertSteering");
		super.read(compound, registries, clientPacket);
	}

	// --- MenuProvider ---

	@Override
	public Component getDisplayName() {
		return getBlockState().getBlock().getName();
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
		return SteeringGearboxMenu.create(id, inv, this);
	}
}
