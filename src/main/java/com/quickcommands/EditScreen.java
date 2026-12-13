package com.quickcommands;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class EditScreen extends Screen {
    private final Entry original;
    private String name;
    private String command;
    private boolean showCommand;
    private TextFieldWidget nameField;
    private TextFieldWidget commandField;

    public EditScreen(Entry original) {
        super(Text.literal(original == null ? "Нова кнопка" : "Редагування кнопки"));
        this.original = original;
        this.name = original == null ? "" : original.name;
        this.command = original == null ? "" : original.command;
        this.showCommand = original == null || original.showCommand;
    }

    @Override
    protected void init() {
        int left = width / 2 - 100;
        int top = height / 2 - 70;

        nameField = new TextFieldWidget(textRenderer, left, top, 200, 20, Text.literal("Назва"));
        nameField.setMaxLength(32);
        nameField.setText(name);
        nameField.setChangedListener(s -> name = s);
        addDrawableChild(nameField);

        commandField = new TextFieldWidget(textRenderer, left, top + 36, 200, 20, Text.literal("Команда"));
        commandField.setMaxLength(256);
        commandField.setText(command);
        commandField.setChangedListener(s -> command = s);
        addDrawableChild(commandField);

        addDrawableChild(ButtonWidget.builder(toggleText(), b -> {
            showCommand = !showCommand;
            b.setMessage(toggleText());
        }).dimensions(left, top + 62, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Розмістити"), b -> place())
                .dimensions(left, top + 86, 200, 20).build());

        if (original != null) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Видалити"), b -> {
                Config.ENTRIES.remove(original);
                Config.save();
                back();
            }).dimensions(left, top + 110, 98, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Скасувати"), b -> back())
                .dimensions(original == null ? left : left + 102, top + 110, original == null ? 200 : 98, 20).build());

        setInitialFocus(nameField);
    }

    private Text toggleText() {
        return Text.literal("Команда на кнопці: " + (showCommand ? "видно" : "схована"));
    }

    private void place() {
        if (name.isBlank() || command.isBlank()) return;
        Entry draft = new Entry();
        draft.name = name.trim();
        draft.command = command.trim();
        draft.showCommand = showCommand;
        client.setScreen(new PlaceScreen(this, original, draft));
    }

    private void back() {
        client.setScreen(new ChatScreen(""));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int left = width / 2 - 100;
        int top = height / 2 - 70;
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, top - 30, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, "Назва", left, top - 11, 0xAAAAAA);
        context.drawTextWithShadow(textRenderer, "Команда (напр. /mv tp world)", left, top + 25, 0xAAAAAA);
    }

    @Override
    public void close() {
        back();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
