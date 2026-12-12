package com.kwamix.vantage.gui;

import com.kwamix.vantage.VantageClient;
import com.kwamix.vantage.module.Module;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * First version of the Vantage menu: one toggle button per module.
 * A styled click GUI with categories and HUD dragging comes next.
 */
public final class VantageMenuScreen extends Screen {
    private static final int BUTTON_WIDTH = 160;
    private static final int BUTTON_HEIGHT = 20;
    private static final int GAP = 4;

    public VantageMenuScreen() {
        super(Component.literal("Vantage Client"));
    }

    @Override
    protected void init() {
        List<Module> modules = VantageClient.modules().all();
        int columns = 2;
        int rows = (modules.size() + columns - 1) / columns;
        int totalWidth = columns * BUTTON_WIDTH + (columns - 1) * GAP;
        int totalHeight = rows * (BUTTON_HEIGHT + GAP);
        int left = (width - totalWidth) / 2;
        int top = (height - totalHeight) / 2;

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int x = left + (i % columns) * (BUTTON_WIDTH + GAP);
            int y = top + (i / columns) * (BUTTON_HEIGHT + GAP);
            addRenderableWidget(Button.builder(label(module), button -> {
                        module.toggle();
                        button.setMessage(label(module));
                    })
                    .bounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT)
                    .build());
        }

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds((width - BUTTON_WIDTH) / 2, top + totalHeight + 12, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());
    }

    private static Component label(Module module) {
        return Component.literal(module.name() + ": " + (module.isEnabled() ? "ON" : "OFF"));
    }

    @Override
    public void removed() {
        VantageClient.config().save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
