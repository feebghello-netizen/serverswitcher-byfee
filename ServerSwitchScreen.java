package com.fee.serverswitcher;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

public class ServerSwitchScreen extends Screen {
    private final Screen parent;
    private final List<FaviconTexture> icons = new ArrayList<>();
    private Rows rows;
    private Button joinButton;

    public ServerSwitchScreen(Screen parent) {
        super(Component.literal("Switch Server"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        releaseIcons();
        ServerList servers = new ServerList(minecraft);
        servers.load();

        rows = addRenderableWidget(new Rows());
        for (int i = 0; i < servers.size(); i++) {
            rows.add(new Row(servers.get(i)));
        }

        joinButton = addRenderableWidget(Button.builder(Component.literal("Join Server"), b -> {
                if (rows.getSelected() != null) join(rows.getSelected().server);
            }).bounds(width / 2 - 154, height - 42, 100, 20).build());
        joinButton.active = false;
        addRenderableWidget(Button.builder(Component.literal("Refresh"), b -> rebuildWidgets())
            .bounds(width / 2 - 50, height - 42, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
            .bounds(width / 2 + 54, height - 42, 100, 20).build());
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

    // Light see-through tint and no blur, so it stays cheap to draw
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        releaseIcons();
    }

    private void releaseIcons() {
        icons.forEach(FaviconTexture::close);
        icons.clear();
    }

    private class Rows extends ObjectSelectionList<Row> {
        Rows() {
            super(ServerSwitchScreen.this.minecraft, ServerSwitchScreen.this.width,
                ServerSwitchScreen.this.height - 96, 32, 36);
        }

        void add(Row row) {
            addEntry(row);
        }

        @Override
        public int getRowWidth() {
            return 305;
        }
    }

    private class Row extends ObjectSelectionList.Entry<Row> {
        private final ServerData server;
        private FaviconTexture icon;

        Row(ServerData server) {
            this.server = server;
            byte[] bytes = server.getIconBytes();
            if (bytes == null) return;
            FaviconTexture texture = FaviconTexture.forServer(minecraft.getTextureManager(), server.ip);
            icons.add(texture);
            try {
                texture.upload(NativeImage.read(bytes));
                icon = texture;
            } catch (Exception e) {
                // Broken icon: show the row without it
            }
        }

        @Override
        public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            int x = getContentX();
            int y = getContentY();
            if (icon != null) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, icon.textureLocation(), x, y, 0, 0, 32, 32, 32, 32);
            } else {
                graphics.fill(x, y, x + 32, y + 32, 0x80000000);
            }
            graphics.drawString(font, server.name, x + 36, y + 4, 0xFFFFFFFF);
            graphics.drawString(font, server.ip, x + 36, y + 18, 0xFFAAAAAA);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            rows.setSelected(this);
            joinButton.active = true;
            if (doubleClick) join(server);
            return true;
        }

        @Override
        public Component getNarration() {
            return Component.literal(server.name);
        }
    }
}
