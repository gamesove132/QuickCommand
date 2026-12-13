package com.quickcommands;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

public class CommandButton extends ClickableWidget {
    public static final int WIDTH = 90;
    public static final int HEIGHT = 24;
    private final Entry entry;

    public CommandButton(Entry entry, int screenWidth, int screenHeight) {
        super(Math.max(0, Math.min(entry.x, screenWidth - WIDTH)),
              Math.max(0, Math.min(entry.y, screenHeight - HEIGHT)),
              WIDTH, HEIGHT, Text.literal(entry.name));
        this.entry = entry;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        draw(context, entry, getX(), getY(), isHovered());
    }

    public static void draw(DrawContext context, Entry entry, int x, int y, boolean hovered) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        context.fill(x, y, x + WIDTH, y + HEIGHT, hovered ? 0xE0555555 : 0xC0000000);
        context.drawBorder(x, y, WIDTH, HEIGHT, hovered ? 0xFFFFFFFF : 0xFF888888);

        String name = font.trimToWidth(entry.name, WIDTH - 6);
        int nameY = entry.showCommand ? y + 4 : y + 8;
        context.drawCenteredTextWithShadow(font, name, x + WIDTH / 2, nameY, 0xFFFFFF);

        if (entry.showCommand) {
            float scale = 0.6f;
            String command = font.trimToWidth(entry.command, (int) ((WIDTH - 6) / scale));
            context.getMatrices().push();
            context.getMatrices().translate(x + WIDTH / 2f, y + 15, 0);
            context.getMatrices().scale(scale, scale, 1);
            context.drawText(font, command, -font.getWidth(command) / 2, 0, 0xAAAAAA, false);
            context.getMatrices().pop();
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!clicked(mouseX, mouseY) || (button != 0 && button != 1)) return false;
        MinecraftClient client = MinecraftClient.getInstance();
        playDownSound(client.getSoundManager());
        if (button == 1) {
            client.setScreen(new EditScreen(entry));
        } else if (client.player != null) {
            String text = entry.command.trim();
            client.setScreen(null);
            if (text.startsWith("/")) client.player.networkHandler.sendChatCommand(text.substring(1));
            else client.player.networkHandler.sendChatMessage(text);
        }
        return true;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
