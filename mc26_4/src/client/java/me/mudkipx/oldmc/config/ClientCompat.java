package me.mudkipx.oldmc.config;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Screen;

public final class ClientCompat {
    private ClientCompat() {}

    public static void setVisible(AbstractWidget widget, boolean visible) {
        widget.setVisible(visible);
    }

    public static boolean isVisible(AbstractWidget widget) {
        return widget.isVisible();
    }

    public static void openSettings(Screen settings) {
        Minecraft.getInstance().gui.setScreen(settings);
    }

    public static void dismissReload(Minecraft client, LoadingOverlay reload) {
        if (client.gui.overlay() == reload) client.gui.setOverlay(null);
    }

    static void refreshTerrain(Minecraft client) {
        if (client.level != null) client.levelExtractor.allChanged();
    }
}
