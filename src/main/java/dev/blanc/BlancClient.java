package dev.blanc;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class BlancClient implements ClientModInitializer {
    public static KeyMapping zoomKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("blanc", "main"));
        KeyMapping openKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.blanc.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        KeyMapping editKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.blanc.hudeditor", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_CONTROL, category));

        zoomKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.blanc.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new BlancScreen(null));
            }
            while (editKey.consumeClick()) {
                if (mc.screen == null && mc.level != null) mc.setScreen(new HudEditorScreen(null));
            }
            ModuleManager.tick(mc);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("blanc", "hud"),
                (graphics, tickCounter) -> Hud.render(graphics));

        // Replace the vanilla title screen with the Blanc one
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof TitleScreen) {
                client.execute(() -> {
                    if (client.screen instanceof TitleScreen) client.setScreen(new BlancTitleScreen());
                });
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> ModuleManager.shutdown());
    }
}
