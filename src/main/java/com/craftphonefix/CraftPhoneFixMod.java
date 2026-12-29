package com.craftphone;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class CraftPhoneMod implements ModInitializer, ClientModInitializer {
    public static final String MOD_ID = "craftphone";
    private static KeyBinding openPhoneKey;

    @Override
    public void onInitialize() {
        System.out.println("[CraftPhone] Initialized for Minecraft Java 1.21.1!");
    }

    @Override
    public void onInitializeClient() {
        openPhoneKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.craftphone.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                "category.craftphone.main"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPhoneKey.wasPressed()) {
                if (client.player != null) {
                    client.setScreen(new PhoneScreen());
                }
            }
        });
    }

    public static class PhoneScreen extends Screen {
        private enum AppTab { HOME, FACETIME, CRAFTGRAM, MESSAGES, VOICEMAIL }
        private AppTab currentTab = AppTab.HOME;

        private final List<String> messages = new ArrayList<>(List.of(
                "Alex: Hey! Hop on 1.21.1 Trial Chambers?",
                "CreeperKing: Nice wooden door at spawn..."
        ));
        private final List<String> craftGramPosts = new ArrayList<>(List.of(
                "[Steve_Builds] Sunset over the Cherry Grove (F2 Screenshot)",
                "[Alex] Heavy Core secured from the Ominous Vault!"
        ));
        private final List<String> voicemails = new ArrayList<>(List.of(
                "[0:14] Alex: Left 16 diamonds in your barrel at spawn!",
                "[0:08] Steve: Check out my new CraftGram post."
        ));

        private TextFieldWidget messageInput;

        protected PhoneScreen() {
            super(Text.literal("CraftPhone OS 1.21.1"));
        }

        @Override
        protected void init() {
            this.clearChildren();
            int phoneW = 200;
            int phoneH = 260;
            int startX = (this.width - phoneW) / 2;
            int startY = (this.height - phoneH) / 2;

            this.addDrawableChild(ButtonWidget.builder(Text.literal("Home"), btn -> {
                currentTab = AppTab.HOME;
                this.init();
            }).dimensions(startX + 65, startY + phoneH - 28, 70, 20).build());

            if (currentTab == AppTab.HOME) {
                this.addDrawableChild(ButtonWidget.builder(Text.literal("FaceTime"), btn -> {
                    currentTab = AppTab.FACETIME;
                    this.init();
                }).dimensions(startX + 18, startY + 55, 75, 40).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("CraftGram"), btn -> {
                    currentTab = AppTab.CRAFTGRAM;
                    this.init();
                }).dimensions(startX + 107, startY + 55, 75, 40).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("Messages"), btn -> {
                    currentTab = AppTab.MESSAGES;
                    this.init();
                }).dimensions(startX + 18, startY + 110, 75, 40).build());

                this.addDrawableChild(ButtonWidget.builder(Text.literal("Voicemail"), btn -> {
                    currentTab = AppTab.VOICEMAIL;
                    this.init();
                }).dimensions(startX + 107, startY + 110, 75, 40).build());
            } else if (currentTab == AppTab.MESSAGES) {
                messageInput = new TextFieldWidget(this.textRenderer, startX + 12, startY + 190, 125, 20, Text.literal("Msg"));
                messageInput.setMaxLength(100);
                this.addDrawableChild(messageInput);

                this.addDrawableChild(ButtonWidget.builder(Text.literal("Send"), btn -> {
                    String txt = messageInput.getText().trim();
                    if (!txt.isEmpty() && client != null && client.player != null) {
                        messages.add(client.player.getName().getString() + ": " + txt);
                        messageInput.setText("");
                    }
                }).dimensions(startX + 142, startY + 190, 46, 20).build());
            } else if (currentTab == AppTab.CRAFTGRAM) {
                this.addDrawableChild(ButtonWidget.builder(Text.literal("Post F2 Screenshot"), btn -> {
                    if (client != null && client.player != null) {
                        craftGramPosts.add(0, "[" + client.player.getName().getString() + "] New Screenshot shared!");
                    }
                }).dimensions(startX + 25, startY + 190, 150, 20).build());
            }
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            this.renderBackground(context, mouseX, mouseY, delta);

            int phoneW = 200;
            int phoneH = 260;
            int startX = (this.width - phoneW) / 2;
            int startY = (this.height - phoneH) / 2;

            context.fill(startX - 4, startY - 4, startX + phoneW + 4, startY + phoneH + 4, 0xFF1E293B);
            context.fill(startX, startY, startX + phoneW, startY + phoneH, 0xFF0F172A);

            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("CraftPhone 1.21.1"), startX + phoneW / 2, startY + 10, 0xFF34D399);
            context.fill(startX + 10, startY + 24, startX + phoneW - 10, startY + 25, 0xFF334155);

            switch (currentTab) {
                case HOME -> {
                    context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Tap an app or press P"), startX + phoneW / 2, startY + 175, 0xFF94A3B8);
                }
                case FACETIME -> {
                    context.drawTextWithShadow(this.textRenderer, Text.literal("FaceTime (Online Skins):"), startX + 14, startY + 34, 0xFF34D399);
                    MinecraftClient mc = MinecraftClient.getInstance();
                    int y = startY + 52;
                    if (mc.getNetworkHandler() != null) {
                        for (PlayerListEntry entry : mc.getNetworkHandler().getPlayerList()) {
                            if (y > startY + 205) break;
                            Identifier skin = entry.getSkinTextures().texture();
                            context.drawTexture(skin, startX + 14, y, 20, 20, 8, 8, 8, 8, 64, 64);
                            context.drawTextWithShadow(this.textRenderer, entry.getProfile().getName(), startX + 40, y + 6, 0xFFFFFFFF);
                            y += 26;
                        }
                    }
                }
                case CRAFTGRAM -> {
                    context.drawTextWithShadow(this.textRenderer, Text.literal("CraftGram Feed:"), startX + 14, startY + 34, 0xFFF472B6);
                    int y = startY + 52;
                    for (String post : craftGramPosts) {
                        if (y > startY + 175) break;
                        context.drawTextWithShadow(this.textRenderer, this.textRenderer.trimToWidth(post, phoneW - 24), startX + 14, y, 0xFFE2E8F0);
                        y += 22;
                    }
                }
                case MESSAGES -> {
                    context.drawTextWithShadow(this.textRenderer, Text.literal("Messages:"), startX + 14, startY + 34, 0xFF38BDF8);
                    int y = startY + 52;
                    int startIdx = Math.max(0, messages.size() - 6);
                    for (int i = startIdx; i < messages.size(); i++) {
                        context.drawTextWithShadow(this.textRenderer, this.textRenderer.trimToWidth(messages.get(i), phoneW - 24), startX + 14, y, 0xFFE2E8F0);
                        y += 20;
                    }
                }
                case VOICEMAIL -> {
                    context.drawTextWithShadow(this.textRenderer, Text.literal("Voicemail Inbox:"), startX + 14, startY + 34, 0xFFFBBF24);
                    int y = startY + 52;
                    for (String vm : voicemails) {
                        context.drawTextWithShadow(this.textRenderer, this.textRenderer.trimToWidth(vm, phoneW - 24), startX + 14, y, 0xFFE2E8F0);
                        y += 26;
                    }
                }
            }

            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}
