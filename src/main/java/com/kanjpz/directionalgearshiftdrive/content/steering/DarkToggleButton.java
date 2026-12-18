package com.kanjpz.directionalgearshiftdrive.content.steering;

import java.util.function.BooleanSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/** Textured dark button (84x15) with a label on the left and a brass on/off switch on the right. */
public class DarkToggleButton extends AbstractButton {

	private final BooleanSupplier state;
	private final Runnable onPress;

	public DarkToggleButton(int x, int y, Component label, BooleanSupplier state, Runnable onPress) {
		super(x, y, DarkGui.BUTTON_W, DarkGui.BUTTON_H, label);
		this.state = state;
		this.onPress = onPress;
	}

	@Override
	public void onPress() {
		onPress.run();
	}

	@Override
	protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		int x = getX();
		int y = getY();
		boolean on = state.getAsBoolean();

		DarkGui.sprite(g, x, y, 0, isHoveredOrFocused() ? DarkGui.BUTTON_HOVER_V : DarkGui.BUTTON_V,
			DarkGui.BUTTON_W, DarkGui.BUTTON_H);
		g.drawString(Minecraft.getInstance().font, getMessage(), x + 5, y + 4, DarkGui.TEXT, false);
		DarkGui.sprite(g, x + width - 20, y + 4, on ? DarkGui.SWITCH_ON_U : DarkGui.SWITCH_OFF_U, DarkGui.SWITCH_V,
			DarkGui.SWITCH_W, DarkGui.SWITCH_H);
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		defaultButtonNarrationText(output);
	}
}
