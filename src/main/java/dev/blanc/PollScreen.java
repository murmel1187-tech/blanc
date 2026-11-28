package dev.blanc;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Screen that reads the left mouse button by polling (no mouse event overrides needed). */
public abstract class PollScreen extends Screen {
    protected boolean down, pressed, released, prevDown;

    protected PollScreen(Component title) {
        super(title);
    }

    @Override
    protected void init() {
        prevDown = minecraft.mouseHandler.isLeftPressed();
    }

    protected void poll() {
        down = minecraft.mouseHandler.isLeftPressed();
        pressed = down && !prevDown;
        released = !down && prevDown;
        prevDown = down;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
