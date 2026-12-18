package com.kanjpz.directionalgearshiftdrive;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
	private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

	public static final ModConfigSpec.DoubleValue MOVING_TURN_INNER_TRACK = BUILDER
		.comment("Speed of the inner track when steering while driving (W/S held), as a fraction of the outer track.",
			" 1.0 = no turning",
			" 0.5 = gentle arc (default)",
			" 0.0 = inner track stops (tight turn)",
			"-1.0 = inner track runs backwards (spin while driving)")
		.defineInRange("movingTurnInnerTrack", 0.5, -1.0, 1.0);

	public static final ModConfigSpec.DoubleValue PIVOT_SPEED = BUILDER
		.comment("Track speed when turning on the spot (A/D without W/S), as a fraction of the input speed.")
		.defineInRange("pivotSpeed", 1.0, 0.05, 1.0);

	public static final ModConfigSpec.DoubleValue STRESS = BUILDER
		.comment("Stress (SU) the Steering Gearbox puts on the network while it is powered, regardless of RPM",
			"or which keys are pressed. If the engine can't supply it, the whole network overstresses and stops.")
		.defineInRange("stress", 1028.0, 0.0, 65536.0);

	static final ModConfigSpec SPEC = BUILDER.build();
}
