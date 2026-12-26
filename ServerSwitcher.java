package com.fee.serverswitcher;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

public class ServerSwitcher implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            // showsPauseMenu() is false for the F3+Esc blank pause screen
            if (screen instanceof PauseScreen pause && pause.showsPauseMenu()) {
                // Sit just right of "Back to Game"; top-left if another mod removed it
                int x = 8, y = 8;
                Component back = Component.translatable("menu.returnToGame");
                for (AbstractWidget w : Screens.getButtons(screen)) {
                    if (w.getMessage().equals(back)) {
                        x = w.getX() + w.getWidth() + 4;
                        y = w.getY();
                    }
                }
                Screens.getButtons(screen).add(Button.builder(
                        Component.literal("\u21c4"),
                        btn -> client.setScreen(new ServerSwitchScreen(screen)))
                    .tooltip(Tooltip.create(Component.literal("Switch Server")))
                    .bounds(x, y, 20, 20)
                    .build());
            }
        });
    }
}
