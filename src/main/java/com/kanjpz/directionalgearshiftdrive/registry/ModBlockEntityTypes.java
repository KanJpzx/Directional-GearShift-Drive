package com.kanjpz.directionalgearshiftdrive.registry;

import com.kanjpz.directionalgearshiftdrive.DirectionalGearshiftDrive;
import com.kanjpz.directionalgearshiftdrive.content.steering.SteeringGearboxBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntityTypes {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
		DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DirectionalGearshiftDrive.MODID);

	@SuppressWarnings("DataFlowIssue") // null datafixer type is standard for mods
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteeringGearboxBlockEntity>> STEERING_GEARBOX =
		BLOCK_ENTITY_TYPES.register("steering_gearbox", () -> BlockEntityType.Builder.of(
			(pos, state) -> new SteeringGearboxBlockEntity(ModBlockEntityTypes.STEERING_GEARBOX.get(), pos, state),
			ModBlocks.STEERING_GEARBOX.get()).build(null));

	public static void register(IEventBus modEventBus) {
		BLOCK_ENTITY_TYPES.register(modEventBus);
	}
}
