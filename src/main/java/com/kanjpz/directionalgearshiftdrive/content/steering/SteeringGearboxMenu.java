package com.kanjpz.directionalgearshiftdrive.content.steering;

import com.kanjpz.directionalgearshiftdrive.registry.ModMenuTypes;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler.Frequency;
import com.simibubi.create.foundation.gui.menu.GhostItemMenu;

import net.createmod.catnip.data.Couple;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * Ghost slots: channel c (see {@link DriveChannel}) uses slots 2c (first frequency) and 2c+1 (second).
 * Slot indices 0-35 are the player inventory, ghost slots start at 36 (GhostItemMenu convention).
 */
public class SteeringGearboxMenu extends GhostItemMenu<SteeringGearboxBlockEntity> {

	// Layout shared with the screen (relative to the window's top-left)
	public static final int WIDTH = 184;
	public static final int PANEL_W = 84;
	public static final int PANEL_H = 32;
	public static final int[] PANEL_X = { 6, 94 };
	public static final int[] PANEL_Y = { 18, 52 };
	public static final int BUTTON_Y = 87;
	public static final int SLOT_OFFSET_X = 6;
	public static final int SLOT_OFFSET_Y = 13;
	public static final int SLOT_SPACING = 20;
	public static final int PLAYER_INV_Y = 132;
	public static final int PLAYER_INV_X = (WIDTH - 176) / 2;

	public static final int BUTTON_INVERT_DRIVE = 0;
	public static final int BUTTON_INVERT_STEERING = 1;

	public SteeringGearboxMenu(MenuType<?> type, int id, Inventory inv, RegistryFriendlyByteBuf extraData) {
		super(type, id, inv, extraData);
	}

	public SteeringGearboxMenu(MenuType<?> type, int id, Inventory inv, SteeringGearboxBlockEntity be) {
		super(type, id, inv, be);
	}

	public static SteeringGearboxMenu create(int id, Inventory inv, SteeringGearboxBlockEntity be) {
		return new SteeringGearboxMenu(ModMenuTypes.STEERING_GEARBOX.get(), id, inv, be);
	}

	/** Panel grid: Forward | Backward, Left | Right; the two toggle buttons sit in a row below. */
	public static int panelX(DriveChannel c) {
		return PANEL_X[c.ordinal() % 2];
	}

	public static int panelY(DriveChannel c) {
		return PANEL_Y[c.ordinal() / 2];
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	protected SteeringGearboxBlockEntity createOnClient(RegistryFriendlyByteBuf extraData) {
		BlockEntity be = Minecraft.getInstance().level.getBlockEntity(extraData.readBlockPos());
		return be instanceof SteeringGearboxBlockEntity sgbe ? sgbe : null;
	}

	@Override
	protected ItemStackHandler createGhostInventory() {
		ItemStackHandler inv = new ItemStackHandler(DriveChannel.values().length * 2);
		if (contentHolder == null)
			return inv;
		for (DriveChannel c : DriveChannel.values()) {
			Couple<Frequency> key = contentHolder.getLink(c).getNetworkKey();
			inv.setStackInSlot(c.ordinal() * 2, key.getFirst().getStack().copy());
			inv.setStackInSlot(c.ordinal() * 2 + 1, key.getSecond().getStack().copy());
		}
		return inv;
	}

	@Override
	protected void addSlots() {
		addPlayerSlots(PLAYER_INV_X + 8, PLAYER_INV_Y + 18);
		for (DriveChannel c : DriveChannel.values()) {
			int x = panelX(c) + SLOT_OFFSET_X + 1;
			int y = panelY(c) + SLOT_OFFSET_Y + 1;
			addSlot(new SlotItemHandler(ghostInventory, c.ordinal() * 2, x, y));
			addSlot(new SlotItemHandler(ghostInventory, c.ordinal() * 2 + 1, x + SLOT_SPACING, y));
		}
	}

	@Override
	protected boolean allowRepeats() {
		return true;
	}

	/** Apply ghost-slot changes to the link behaviours right away (server side). */
	@Override
	public void clicked(int slotId, int dragType, ClickType clickType, Player player) {
		super.clicked(slotId, dragType, clickType, player);
		if (slotId >= 36)
			saveData(contentHolder);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack result = super.quickMoveStack(player, index);
		saveData(contentHolder);
		return result;
	}

	/** Toggle buttons, sent by vanilla's container-button packet. */
	@Override
	public boolean clickMenuButton(Player player, int id) {
		if (contentHolder == null || player.level().isClientSide)
			return false;
		switch (id) {
			case BUTTON_INVERT_DRIVE -> contentHolder.toggleInvertDrive();
			case BUTTON_INVERT_STEERING -> contentHolder.toggleInvertSteering();
			default -> {
				return false;
			}
		}
		return true;
	}

	@Override
	protected void saveData(SteeringGearboxBlockEntity be) {
		if (be == null || be.getLevel() == null || be.getLevel().isClientSide || be.isRemoved())
			return;
		for (DriveChannel c : DriveChannel.values()) {
			ChannelLinkBehaviour link = be.getLink(c);
			link.setFrequency(true, ghostInventory.getStackInSlot(c.ordinal() * 2));
			link.setFrequency(false, ghostInventory.getStackInSlot(c.ordinal() * 2 + 1));
		}
		be.setChanged();
	}

	/**
	 * No distance check on purpose: on an Aeronautics/Sable vehicle the block lives in a sub-level
	 * whose coordinates are far from the player, so a plain distance test would close the GUI at once.
	 */
	@Override
	public boolean stillValid(Player player) {
		return contentHolder != null && !contentHolder.isRemoved();
	}
}
