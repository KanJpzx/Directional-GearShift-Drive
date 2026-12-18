package com.kanjpz.directionalgearshiftdrive.content.steering;

import static com.kanjpz.directionalgearshiftdrive.content.steering.SteeringGearboxMenu.*;

import com.kanjpz.directionalgearshiftdrive.Config;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Textured dark steering GUI. Static parts (frame, panels, key plates, slots, sockets, bar troughs)
 * come from the background texture; lamps, switches and bar fills are sprites; text is drawn on top.
 * Layout numbers must match tools/GuiTextureGenerator.java.
 */
public class SteeringGearboxScreen extends AbstractSimiContainerScreen<SteeringGearboxMenu> {

	private static final String LANG = "gui.directionalgearshiftdrive.steering_gearbox.";
	private static final int WINDOW_H = 230;
	private static final int TRACKS_Y = 106;
	private static final int BAR_X = 16, BAR_W = 132;

	public SteeringGearboxScreen(SteeringGearboxMenu menu, Inventory inv, Component title) {
		super(menu, inv, title);
	}

	@Override
	protected void init() {
		setWindowSize(WIDTH, WINDOW_H);
		super.init();
		int by = topPos + BUTTON_Y;
		addRenderableWidget(new DarkToggleButton(leftPos + PANEL_X[0], by, Component.translatable(LANG + "invert_drive"),
			() -> menu.contentHolder != null && menu.contentHolder.isInvertDrive(),
			() -> press(BUTTON_INVERT_DRIVE)));
		addRenderableWidget(new DarkToggleButton(leftPos + PANEL_X[1], by, Component.translatable(LANG + "invert_steering"),
			() -> menu.contentHolder != null && menu.contentHolder.isInvertSteering(),
			() -> press(BUTTON_INVERT_STEERING)));
	}

	private void press(int id) {
		minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
	}

	@Override
	protected void renderBg(GuiGraphics g, float partialTicks, int mouseX, int mouseY) {
		int x = leftPos;
		int y = topPos;
		SteeringGearboxBlockEntity be = menu.contentHolder;

		g.blit(DarkGui.BACKGROUND, x, y, 0, 0, WIDTH, WINDOW_H);

		// header: title + stress cost tag
		g.drawString(font, title, x + 8, y + 5, DarkGui.TEXT, false);
		DarkGui.tag(g, font, Component.translatable(LANG + "stress", Math.round(Config.STRESS.get())).getString(),
			x + WIDTH - 6, y + 3, DarkGui.TAG_BG, DarkGui.TAG_EDGE, DarkGui.TEXT_DIM);

		for (DriveChannel c : DriveChannel.values())
			renderChannel(g, c, be == null ? 0 : be.getSignal(c));

		float[] tracks = be == null ? new float[] { 0, 0 } : be.getTrackFactors();
		renderTrackBar(g, y + TRACKS_Y, "L", tracks[0]);
		renderTrackBar(g, y + TRACKS_Y + 11, "R", tracks[1]);

		g.drawString(font, playerInventoryTitle, x + PLAYER_INV_X + 8, y + PLAYER_INV_Y + 6, DarkGui.TEXT_DIM, false);
	}

	private void renderChannel(GuiGraphics g, DriveChannel c, int signal) {
		int px = leftPos + panelX(c);
		int py = topPos + panelY(c);

		// key letter on the brass plate (plate width = text width + 6, baked into the texture)
		int plateW = font.width(c.key) + 6;
		g.drawString(font, c.key, px + 6, py + 4, DarkGui.KEY_TEXT, false);
		g.drawString(font, Component.translatable(LANG + c.langKey()), px + 3 + plateW + 4, py + 4, DarkGui.TEXT, false);

		// lamp in its socket + signal strength
		int lx = px + 51;
		int ly = py + SLOT_OFFSET_Y + 5;
		DarkGui.sprite(g, lx, ly, signal > 0 ? DarkGui.LAMP_ON_U : DarkGui.LAMP_OFF_U, DarkGui.LAMP_V,
			DarkGui.LAMP_SIZE, DarkGui.LAMP_SIZE);
		g.drawString(font, String.valueOf(signal), lx + 12, ly, signal > 0 ? DarkGui.TEXT : DarkGui.TEXT_DIM, false);
	}

	/** Centre-zero bar: green to the right for forward, orange to the left for reverse. */
	private void renderTrackBar(GuiGraphics g, int y, String label, float value) {
		int x = leftPos;
		g.drawString(font, label, x + 7, y + 1, DarkGui.TEXT_DIM, false);
		String pct = Math.round(value * 100) + "%";
		g.drawString(font, pct, x + WIDTH - 7 - font.width(pct), y + 1, DarkGui.TEXT, false);

		int mid = x + BAR_X + BAR_W / 2;
		int len = Math.min(DarkGui.BAR_FILL_W, Math.round(Math.abs(value) * (BAR_W / 2f)));
		if (value > 0)
			DarkGui.sprite(g, mid, y + 2, 0, DarkGui.BAR_FORWARD_V, len, DarkGui.BAR_FILL_H);
		else if (value < 0)
			DarkGui.sprite(g, mid - len, y + 2, DarkGui.BAR_FILL_W - len, DarkGui.BAR_REVERSE_V, len, DarkGui.BAR_FILL_H);
		g.fill(mid, y + 1, mid + 1, y + 9, 0xFF5A5E66); // zero mark stays visible over the fill
	}
}
