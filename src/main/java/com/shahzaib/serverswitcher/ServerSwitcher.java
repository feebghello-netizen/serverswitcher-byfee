package com.shahzaib.serverswitcher;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

public class ServerSwitcher implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            // showsPauseMenu() is false for the F3+Esc blank pause screen
            if (screen instanceof PauseScreen pause && pause.showsPauseMenu()) {
                // Top-left corner, so it does not cover vanilla or other mods' buttons
                Screens.getButtons(screen).add(Button.builder(
                        Component.literal("Switch Server"),
                        b -> client.setScreen(new ServerSwitchScreen(screen)))
                    .bounds(8, 8, 100, 20)
                    .build());
            }
        });
    }
}
