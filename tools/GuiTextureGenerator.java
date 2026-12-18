import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

import javax.imageio.ImageIO;

/**
 * Generates the Steering Gearbox GUI textures (dark theme, brass accents).
 *
 * Run from the project root with JDK 21:
 *   java tools/GuiTextureGenerator.java
 *
 * Writes:
 *   src/main/resources/assets/directionalgearshiftdrive/textures/gui/steering_gearbox.png          (256x256 background)
 *   src/main/resources/assets/directionalgearshiftdrive/textures/gui/steering_gearbox_widgets.png  (128x64 sprites)
 *
 * Layout numbers MUST match SteeringGearboxMenu / SteeringGearboxScreen.
 * You can also just edit the PNGs by hand afterwards.
 */
public class GuiTextureGenerator {

	// ---- layout (keep in sync with SteeringGearboxMenu) ----
	static final int WIDTH = 184, WINDOW_H = 230;
	static final int PANEL_W = 84, PANEL_H = 32;
	static final int[] PANEL_X = { 6, 94 };
	static final int[] PANEL_Y = { 18, 52 };
	static final int BUTTON_Y = 87;
	static final int SLOT_OFFSET_X = 6, SLOT_OFFSET_Y = 13, SLOT_SPACING = 20;
	static final int PLAYER_INV_Y = 132, PLAYER_INV_X = (WIDTH - 176) / 2;
	static final int TRACKS_Y = 106;
	static final int BAR_X = 16, BAR_W = 132;
	// channels in grid order: W, S, A, D
	static final int[] KEY_PLATE_W = { 12, 12, 12, 12 };

	// ---- palette ----
	static final int EDGE = 0x0B0C0E, BEVEL_LIGHT = 0x3B3E45, BEVEL_DARK = 0x111214;
	static final int WINDOW = 0x1E1F22, HEADER = 0x17181B;
	static final int PANEL_TOP = 0x2A2C31, PANEL_BOTTOM = 0x222428;
	static final int SLOT = 0x141518, SLOT_DARK = 0x09090A, SLOT_LIGHT = 0x3D4047;
	static final int BRASS_HI = 0xF2CC78, BRASS = 0xD9A441, BRASS_LO = 0xA87A2A, BRASS_EDGE = 0x5C4317;

	static final Random NOISE = new Random(1337);

	public static void main(String[] args) throws Exception {
		File dir = new File("src/main/resources/assets/directionalgearshiftdrive/textures/gui");
		dir.mkdirs();
		ImageIO.write(background(), "png", new File(dir, "steering_gearbox.png"));
		ImageIO.write(widgets(), "png", new File(dir, "steering_gearbox_widgets.png"));
		System.out.println("Wrote textures to " + dir.getPath());
	}

	// ======================================================================
	static BufferedImage background() {
		BufferedImage img = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);

		// window body with subtle noise
		for (int y = 0; y < WINDOW_H; y++)
			for (int x = 0; x < WIDTH; x++)
				set(img, x, y, noise(WINDOW, 3));
		// header band
		for (int y = 2; y < 15; y++)
			for (int x = 2; x < WIDTH - 2; x++)
				set(img, x, y, noise(mix(HEADER, WINDOW, (y - 2) / 13f), 2));
		// brass trim under header
		hline(img, 3, WIDTH - 3, 15, BRASS_LO);
		hline(img, 3, WIDTH - 3, 16, BRASS_EDGE);

		// outer frame: black edge + bevel
		rect(img, 0, 0, WIDTH, WINDOW_H, EDGE);
		hline(img, 1, WIDTH - 1, 1, BEVEL_LIGHT);
		vline(img, 1, 1, WINDOW_H - 1, BEVEL_LIGHT);
		hline(img, 1, WIDTH - 1, WINDOW_H - 2, BEVEL_DARK);
		vline(img, WIDTH - 2, 1, WINDOW_H - 1, BEVEL_DARK);

		// corner rivets
		rivet(img, 3, WINDOW_H - 6);
		rivet(img, WIDTH - 6, WINDOW_H - 6);

		// channel panels
		for (int i = 0; i < KEY_PLATE_W.length; i++) {
			int px = PANEL_X[i % 2], py = PANEL_Y[i / 2];
			panel(img, px, py, PANEL_W, PANEL_H);
			keyPlate(img, px + 3, py + 2, KEY_PLATE_W[i]);
			slot(img, px + SLOT_OFFSET_X, py + SLOT_OFFSET_Y);
			slot(img, px + SLOT_OFFSET_X + SLOT_SPACING, py + SLOT_OFFSET_Y);
			socket(img, px + 50, py + SLOT_OFFSET_Y + 4);
		}
		// recessed strip behind the two toggle buttons
		inset(img, PANEL_X[0] - 1, BUTTON_Y - 1, PANEL_X[1] + PANEL_W - PANEL_X[0] + 2, 17, 0x18191C);

		// track bar troughs
		for (int r = 0; r < 2; r++) {
			int y = TRACKS_Y + r * 11 + 2;
			inset(img, BAR_X - 1, y - 1, BAR_W + 2, 8, SLOT);
			int mid = BAR_X + BAR_W / 2;
			vline(img, mid, y - 1, y + 7, 0x5A5E66);
			for (int t = 1; t <= 3; t++) { // quarter ticks
				int off = Math.round(t * BAR_W / 8f);
				set(img, mid + off, y + 5, 0x2E3035);
				set(img, mid - off, y + 5, 0x2E3035);
			}
		}

		// groove above the inventory
		hline(img, 6, WIDTH - 6, PLAYER_INV_Y - 3, BEVEL_DARK);
		hline(img, 6, WIDTH - 6, PLAYER_INV_Y - 2, BEVEL_LIGHT);

		// player inventory slots
		for (int row = 0; row < 3; row++)
			for (int col = 0; col < 9; col++)
				slot(img, PLAYER_INV_X + 7 + col * 18, PLAYER_INV_Y + 17 + row * 18);
		for (int col = 0; col < 9; col++)
			slot(img, PLAYER_INV_X + 7 + col * 18, PLAYER_INV_Y + 75);

		return img;
	}

	// ======================================================================
	static BufferedImage widgets() {
		BufferedImage img = new BufferedImage(128, 64, BufferedImage.TYPE_INT_ARGB);

		// (0,0) lamp off 7x7, (8,0) lamp on 7x7
		lamp(img, 0, 0, 0x4A1F21, 0x2C1213, 0x5E2A2C);
		lamp(img, 8, 0, 0xFF4B4B, 0xB81E1E, 0xFFD0D0);

		// (0,8) switch off 16x8, (16,8) switch on 16x8
		toggle(img, 0, 8, false);
		toggle(img, 16, 8, true);

		// (0,16) button 84x15, (0,32) button hovered 84x15
		button(img, 0, 16, false);
		button(img, 0, 32, true);

		// (0,48) forward fill 66x6, (0,56) reverse fill 66x6 (reverse is drawn from its right end)
		for (int x = 0; x < 66; x++)
			for (int y = 0; y < 6; y++) {
				float shade = y == 0 ? 1.25f : y == 5 ? 0.7f : 1f;
				set(img, x, 48 + y, scale(mix(0x2F8F55, 0x58D68D, x / 65f), shade));
				set(img, x, 56 + y, scale(mix(0xF5A04A, 0xC0601E, x / 65f), shade));
			}
		return img;
	}

	// ---- shapes ----

	static void panel(BufferedImage img, int x, int y, int w, int h) {
		for (int j = 0; j < h; j++)
			for (int i = 0; i < w; i++)
				set(img, x + i, y + j, noise(mix(PANEL_TOP, PANEL_BOTTOM, j / (float) h), 2));
		rect(img, x, y, w, h, 0x0F1012);
		hline(img, x + 1, x + w - 1, y + 1, 0x3A3D44); // top highlight
		vline(img, x + 1, y + 1, y + h - 1, 0x34373D);
		hline(img, x + 1, x + w - 1, y + h - 2, 0x1A1B1E);
		vline(img, x + w - 2, y + 1, y + h - 1, 0x1A1B1E);
	}

	static void inset(BufferedImage img, int x, int y, int w, int h, int fill) {
		for (int j = 0; j < h; j++)
			for (int i = 0; i < w; i++)
				set(img, x + i, y + j, fill);
		hline(img, x, x + w, y, SLOT_DARK);
		vline(img, x, y, y + h, SLOT_DARK);
		hline(img, x, x + w, y + h - 1, 0x35383E);
		vline(img, x + w - 1, y, y + h, 0x35383E);
	}

	static void slot(BufferedImage img, int x, int y) {
		for (int j = 0; j < 18; j++)
			for (int i = 0; i < 18; i++)
				set(img, x + i, y + j, mix(SLOT, 0x1A1B1F, j / 17f));
		hline(img, x, x + 17, y, SLOT_DARK);
		vline(img, x, y, y + 17, SLOT_DARK);
		hline(img, x + 1, x + 18, y + 17, SLOT_LIGHT);
		vline(img, x + 17, y + 1, y + 18, SLOT_LIGHT);
	}

	static void socket(BufferedImage img, int x, int y) {
		// 9x9 dark socket ring around a 7x7 lamp
		for (int j = 0; j < 9; j++)
			for (int i = 0; i < 9; i++)
				set(img, x + i, y + j, SLOT_DARK);
		hline(img, x + 1, x + 9, y + 8, 0x34373D);
		vline(img, x + 8, y + 1, y + 9, 0x34373D);
	}

	static void keyPlate(BufferedImage img, int x, int y, int w) {
		int h = 11;
		for (int j = 0; j < h; j++)
			for (int i = 0; i < w; i++)
				set(img, x + i, y + j, mix(BRASS_HI, BRASS_LO, j / (float) (h - 1)));
		rect(img, x, y, w, h, BRASS_EDGE);
		hline(img, x + 1, x + w - 1, y + 1, 0xFFE3A3);
		// screw dots on wide plates
		if (w > 20) {
			set(img, x + 2, y + 5, BRASS_EDGE);
			set(img, x + w - 3, y + 5, BRASS_EDGE);
		}
	}

	static void rivet(BufferedImage img, int x, int y) {
		int[][] px = { { 0, 1, 1, 0 }, { 1, 2, 2, 1 }, { 1, 2, 3, 1 }, { 0, 1, 1, 0 } };
		int[] col = { 0, BRASS_LO, BRASS, BRASS_HI };
		for (int j = 0; j < 4; j++)
			for (int i = 0; i < 4; i++)
				if (px[j][i] != 0)
					set(img, x + i, y + j, px[j][i] == 3 ? BRASS_EDGE : col[px[j][i]]);
	}

	static void lamp(BufferedImage img, int x, int y, int core, int rim, int highlight) {
		for (int j = 0; j < 7; j++)
			for (int i = 0; i < 7; i++) {
				double d = Math.hypot(i - 3, j - 3);
				if (d > 3.6)
					continue;
				set(img, x + i, y + j, d > 2.6 ? rim : mix(core, rim, (float) (d / 3.0)));
			}
		set(img, x + 2, y + 2, highlight);
	}

	static void toggle(BufferedImage img, int x, int y, boolean on) {
		int track = on ? BRASS : 0x3A3D43, trackDark = on ? BRASS_LO : 0x26282C;
		for (int j = 0; j < 8; j++)
			for (int i = 0; i < 16; i++) {
				boolean corner = (i == 0 || i == 15) && (j == 0 || j == 7);
				if (!corner)
					set(img, x + i, y + j, mix(track, trackDark, j / 7f));
			}
		int kx = on ? x + 9 : x + 1;
		int knob = on ? 0xF4F1EA : 0x9AA0A8;
		for (int j = 1; j < 7; j++)
			for (int i = 0; i < 6; i++)
				set(img, kx + i, y + j, scale(knob, j == 1 ? 1.08f : j == 6 ? 0.8f : 1f));
	}

	static void button(BufferedImage img, int x, int y, boolean hover) {
		int w = 84, h = 15;
		for (int j = 0; j < h; j++)
			for (int i = 0; i < w; i++)
				set(img, x + i, y + j, mix(hover ? 0x33363C : 0x2A2C31, hover ? 0x26282C : 0x1F2124, j / (float) (h - 1)));
		rect(img, x, y, w, h, hover ? BRASS : 0x0F1012);
		hline(img, x + 1, x + w - 1, y + 1, hover ? 0x4A4D55 : 0x3A3D44);
	}

	// ---- pixel helpers ----

	static void set(BufferedImage img, int x, int y, int rgb) {
		if (x >= 0 && y >= 0 && x < img.getWidth() && y < img.getHeight())
			img.setRGB(x, y, 0xFF000000 | (rgb & 0xFFFFFF));
	}

	static void hline(BufferedImage img, int x1, int x2, int y, int rgb) {
		for (int x = x1; x < x2; x++)
			set(img, x, y, rgb);
	}

	static void vline(BufferedImage img, int x, int y1, int y2, int rgb) {
		for (int y = y1; y < y2; y++)
			set(img, x, y, rgb);
	}

	static void rect(BufferedImage img, int x, int y, int w, int h, int rgb) {
		hline(img, x, x + w, y, rgb);
		hline(img, x, x + w, y + h - 1, rgb);
		vline(img, x, y, y + h, rgb);
		vline(img, x + w - 1, y, y + h, rgb);
	}

	static int mix(int a, int b, float t) {
		int r = Math.round(((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
		int g = Math.round(((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
		int bl = Math.round((a & 255) * (1 - t) + (b & 255) * t);
		return (r << 16) | (g << 8) | bl;
	}

	static int scale(int c, float f) {
		int r = Math.min(255, Math.round(((c >> 16) & 255) * f));
		int g = Math.min(255, Math.round(((c >> 8) & 255) * f));
		int b = Math.min(255, Math.round((c & 255) * f));
		return (r << 16) | (g << 8) | b;
	}

	static int noise(int c, int amount) {
		int n = NOISE.nextInt(amount * 2 + 1) - amount;
		return scale(c, 1f + n / 100f * 3f);
	}
}
