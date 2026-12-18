package com.kanjpz.directionalgearshiftdrive.registry;

import com.kanjpz.directionalgearshiftdrive.DirectionalGearshiftDrive;
import com.kanjpz.directionalgearshiftdrive.content.steering.SteeringGearboxBlock;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DirectionalGearshiftDrive.MODID);

	/** Same base properties as Create's gearbox (andesite, no occlusion, podzol map colour). */
	public static final DeferredBlock<SteeringGearboxBlock> STEERING_GEARBOX = BLOCKS.register("steering_gearbox",
		() -> new SteeringGearboxBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE)
			.noOcclusion()
			.mapColor(MapColor.PODZOL)));

	public static void register(IEventBus modEventBus) {
		BLOCKS.register(modEventBus);
	}
}
