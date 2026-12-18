package com.kanjpz.directionalgearshiftdrive.content.steering;

/** The tank inputs. Bind them to a Linked Controller's W / S / A / D frequencies. */
public enum DriveChannel {
	FORWARD("Forward", "W"),
	BACKWARD("Backward", "S"),
	LEFT("Left", "A"),
	RIGHT("Right", "D");

	public final String nbtKey;
	public final String key;

	DriveChannel(String nbtKey, String key) {
		this.nbtKey = nbtKey;
		this.key = key;
	}

	public String langKey() {
		return name().toLowerCase(java.util.Locale.ROOT);
	}
}
