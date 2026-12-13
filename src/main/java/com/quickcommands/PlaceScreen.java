package com.quickcommands;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class PlaceScreen extends Screen {
    private final Screen parent;
    private final Entry original;
    private final Entry draft;

    public PlaceScreen(Screen parent, Entry original, Entry draft) {
        super(Text.literal("Клацни, де має бути кнопка (Esc — назад)"));
        this.parent = parent;
        this.original = original;
        this.draft = draft;
    }

    private int buttonX(double mouseX) {
        return Math.max(0, Math.min((int) mouseX - CommandButton.WIDTH / 2, width - CommandButton.WIDTH));
    }

    private int buttonY(double mouseY) {
        return Math.max(0, Math.min((int) mouseY - CommandButton.HEIGHT / 2, height - CommandButton.HEIGHT));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        for (Entry entry : Config.ENTRIES) {
            if (entry != original) CommandButton.draw(context, entry, entry.x, entry.y, false);
        }
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFF55);
        CommandButton.draw(context, draft, buttonX(mouseX), buttonY(mouseY), true);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;
        draft.x = buttonX(mouseX);
        draft.y = buttonY(mouseY);
        int index = original == null ? -1 : Config.ENTRIES.indexOf(original);
        if (index >= 0) Config.ENTRIES.set(index, draft);
        else Config.ENTRIES.add(draft);
        Config.save();
        client.setScreen(new ChatScreen(""));
        return true;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
