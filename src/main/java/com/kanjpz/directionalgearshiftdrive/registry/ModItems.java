package com.kanjpz.directionalgearshiftdrive.registry;

import com.kanjpz.directionalgearshiftdrive.DirectionalGearshiftDrive;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DirectionalGearshiftDrive.MODID);

	public static final DeferredItem<BlockItem> STEERING_GEARBOX = ITEMS.registerSimpleBlockItem(ModBlocks.STEERING_GEARBOX);

	/** Transitional item of the steering gearbox sequenced assembly (shows the progress bar). */
	public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_STEERING_GEARBOX = ITEMS.register(
		"incomplete_steering_gearbox", () -> new SequencedAssemblyItem(new Item.Properties()));

	public static void register(IEventBus modEventBus) {
		ITEMS.register(modEventBus);
	}
}
