package com.kanjpz.directionalgearshiftdrive;

import com.kanjpz.directionalgearshiftdrive.content.steering.SteeringGearboxRenderer;
import com.kanjpz.directionalgearshiftdrive.content.steering.SteeringGearboxScreen;
import com.kanjpz.directionalgearshiftdrive.registry.ModBlockEntityTypes;
import com.kanjpz.directionalgearshiftdrive.registry.ModMenuTypes;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Client-only entry point: screens, renderers, config screen. */
@Mod(value = DirectionalGearshiftDrive.MODID, dist = Dist.CLIENT)
public class DirectionalGearshiftDriveClient {
	public DirectionalGearshiftDriveClient(IEventBus modEventBus, ModContainer container) {
		container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
		modEventBus.addListener(DirectionalGearshiftDriveClient::registerScreens);
		modEventBus.addListener(DirectionalGearshiftDriveClient::registerRenderers);
	}

	private static void registerScreens(RegisterMenuScreensEvent event) {
		event.register(ModMenuTypes.STEERING_GEARBOX.get(), SteeringGearboxScreen::new);
	}

	private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(ModBlockEntityTypes.STEERING_GEARBOX.get(), SteeringGearboxRenderer::new);
	}
}
