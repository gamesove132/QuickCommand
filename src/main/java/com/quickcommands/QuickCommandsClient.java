package com.quickcommands;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class QuickCommandsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof ChatScreen)) return;
            for (Entry entry : Config.ENTRIES) {
                Screens.getButtons(screen).add(new CommandButton(entry, width, height));
            }
            Screens.getButtons(screen).add(ButtonWidget
                    .builder(Text.literal("+"), b -> client.setScreen(new EditScreen(null)))
                    .dimensions(width - 22, height - 36, 20, 20)
                    .build());
        });
    }
}
