package com.kanjpz.directionalgearshiftdrive.registry;

import com.kanjpz.directionalgearshiftdrive.DirectionalGearshiftDrive;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
	private static final DeferredRegister<CreativeModeTab> TABS =
		DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DirectionalGearshiftDrive.MODID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
		() -> CreativeModeTab.builder()
			.title(Component.translatable("itemGroup." + DirectionalGearshiftDrive.MODID + ".main"))
			.icon(() -> ModItems.STEERING_GEARBOX.get().getDefaultInstance())
			// every item registered by this mod goes in the tab, except assembly intermediates
			.displayItems((params, output) -> ModItems.ITEMS.getEntries().stream()
				.filter(entry -> entry != ModItems.INCOMPLETE_STEERING_GEARBOX)
				.forEach(entry -> output.accept(entry.get())))
			.build());

	public static void register(IEventBus modEventBus) {
		TABS.register(modEventBus);
	}
}
