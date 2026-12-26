package com.shahzaib.serverswitcher;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

public class ServerSwitchScreen extends Screen {
    private final Screen parent;
    private ServerList servers;
    private int page = 0;

    public ServerSwitchScreen(Screen parent) {
        super(Component.literal("Switch Server"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        servers = new ServerList(minecraft);
        servers.load();

        int perPage = Math.max(1, (height - 90) / 24);
        int pages = Math.max(1, (servers.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);

        int x = width / 2 - 120;
        int y = 36;
        for (int i = page * perPage; i < Math.min(servers.size(), (page + 1) * perPage); i++) {
            ServerData server = servers.get(i);
            addRenderableWidget(Button.builder(
                    Component.literal(server.name + "  (" + server.ip + ")"),
                    b -> join(server))
                .bounds(x, y, 240, 20)
                .build());
            y += 24;
        }

        Button prev = addRenderableWidget(Button.builder(Component.literal("<"),
                b -> { page--; rebuildWidgets(); })
            .bounds(x, height - 28, 30, 20).build());
        prev.active = page > 0;

        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
            .bounds(width / 2 - 50, height - 28, 100, 20).build());

        Button next = addRenderableWidget(Button.builder(Component.literal(">"),
                b -> { page++; rebuildWidgets(); })
            .bounds(x + 210, height - 28, 30, 20).build());
        next.active = page < pages - 1;
    }

    private void join(ServerData server) {
        // Leave the current world or server first (singleplayer is saved)
        if (minecraft.level != null) {
            minecraft.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
            minecraft.disconnectWithProgressScreen();
        }
        ConnectScreen.startConnecting(
            new JoinMultiplayerScreen(new TitleScreen()),
            minecraft,
            ServerAddress.parseString(server.ip),
            server,
            false,
            null);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, 16, 0xFFFFFFFF);
        if (servers.size() == 0) {
            graphics.drawCenteredString(font, "No servers saved. Add one in Multiplayer first.",
                width / 2, height / 2, 0xFFAAAAAA);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
