package dev.blanc;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Screen that reads the left mouse button directly from GLFW (no mouse event overrides needed). */
public abstract class PollScreen extends Screen {
    protected boolean down, pressed, released, prevDown;

    protected PollScreen(Component title) {
        super(title);
    }

    private static boolean leftDown() {
        long window = GLFW.glfwGetCurrentContext();
        return window != 0L && GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
    }

    @Override
    protected void init() {
        prevDown = leftDown();
    }

    protected void poll() {
        down = leftDown();
        pressed = down && !prevDown;
        released = !down && prevDown;
        prevDown = down;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
