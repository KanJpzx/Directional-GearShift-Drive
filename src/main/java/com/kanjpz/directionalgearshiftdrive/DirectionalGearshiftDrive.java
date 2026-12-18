package com.kanjpz.directionalgearshiftdrive;

import com.kanjpz.directionalgearshiftdrive.registry.ModBlockEntityTypes;
import com.kanjpz.directionalgearshiftdrive.registry.ModBlocks;
import com.kanjpz.directionalgearshiftdrive.registry.ModCreativeTabs;
import com.kanjpz.directionalgearshiftdrive.registry.ModItems;
import com.kanjpz.directionalgearshiftdrive.registry.ModMenuTypes;
import com.mojang.logging.LogUtils;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Directional GearShift Drive - a Create addon for tank-style driving.
 * Author: KanJpz
 */
@Mod(DirectionalGearshiftDrive.MODID)
public class DirectionalGearshiftDrive {
	public static final String MODID = "directionalgearshiftdrive";
	public static final Logger LOGGER = LogUtils.getLogger();

	public DirectionalGearshiftDrive(IEventBus modEventBus, ModContainer modContainer) {
		ModBlocks.register(modEventBus);
		ModItems.register(modEventBus);
		ModBlockEntityTypes.register(modEventBus);
		ModMenuTypes.register(modEventBus);
		ModCreativeTabs.register(modEventBus);

		modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
	}

	public static ResourceLocation asResource(String path) {
		return ResourceLocation.fromNamespaceAndPath(MODID, path);
	}
}
