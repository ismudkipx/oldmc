package me.mudkipx.oldmc.config;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;

public final class ClientCompat {
    private ClientCompat() {}

    public static void setVisible(AbstractWidget widget, boolean visible) {
        widget.visible = visible;
    }

    public static boolean isVisible(AbstractWidget widget) {
        return widget.visible;
    }

    public static void openSettings(Screen settings) {
        Minecraft client = Minecraft.getInstance();
        if (!OldMCOptions.IS_26_2_OR_LATER) {
            client.setScreen(settings);
            return;
        }

        // Gui gained setScreen in 26.2. The shared 26.x JAR compiles against 26.1.
        try {
            Gui.class.getMethod("setScreen", Screen.class).invoke(client.gui, settings);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not open OldMC settings", e);
        }
    }

    public static void dismissReload(Minecraft client, LoadingOverlay reload) {
        if (!OldMCOptions.IS_26_2_OR_LATER) {
            if (client.getOverlay() == reload) client.setOverlay(null);
            return;
        }

        // 26.2 moved overlay access to Gui. Recovery may already have installed a new overlay.
        try {
            if (Gui.class.getMethod("overlay").invoke(client.gui) == reload) {
                Gui.class.getMethod("setOverlay", Overlay.class).invoke(client.gui, (Object) null);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not dismiss the resource reload overlay", e);
        }
    }

    static void refreshTerrain(Minecraft client) {
        if (client.level == null) return;
        if (!OldMCOptions.IS_26_2_OR_LATER) {
            client.levelRenderer.allChanged();
            return;
        }
        // 26.2 moved the vanilla chunk reload to LevelExtractor. The 26.x JAR also runs on 26.1.
        try {
            var extractor = Minecraft.class.getField("levelExtractor").get(client);
            extractor.getClass().getMethod("allChanged").invoke(extractor);
        } catch (ReflectiveOperationException e) {
            org.slf4j.LoggerFactory.getLogger("OldMC").warn("[OldMC] Could not refresh the terrain after changing ground cover visibility.", e);
        }
    }
}
