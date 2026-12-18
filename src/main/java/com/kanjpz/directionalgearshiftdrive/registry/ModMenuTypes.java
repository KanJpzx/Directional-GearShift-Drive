package com.kanjpz.directionalgearshiftdrive.registry;

import com.kanjpz.directionalgearshiftdrive.DirectionalGearshiftDrive;
import com.kanjpz.directionalgearshiftdrive.content.steering.SteeringGearboxMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenuTypes {
	public static final DeferredRegister<MenuType<?>> MENU_TYPES =
		DeferredRegister.create(Registries.MENU, DirectionalGearshiftDrive.MODID);

	public static final DeferredHolder<MenuType<?>, MenuType<SteeringGearboxMenu>> STEERING_GEARBOX =
		MENU_TYPES.register("steering_gearbox", () -> IMenuTypeExtension.create(
			(id, inv, buf) -> new SteeringGearboxMenu(ModMenuTypes.STEERING_GEARBOX.get(), id, inv, buf)));

	public static void register(IEventBus modEventBus) {
		MENU_TYPES.register(modEventBus);
	}
}
