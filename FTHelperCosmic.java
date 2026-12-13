package dev.cosmic.fthelper;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cosmic.fthelper.config.ModuleConfig;
import dev.cosmic.fthelper.hud.CosmicHud;
import dev.cosmic.fthelper.screen.CosmicScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FTHelperCosmic implements ClientModInitializer {
    public static final String MOD_ID = "ft_helper_cosmic";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        ModuleConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.ft_helper_cosmic.open_menu",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_J,
                category
        ));

        CosmicHud.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.player != null && client.screen == null) {
                    client.setScreen(new CosmicScreen());
                }
            }
        });

        LOGGER.info("FT Helper Cosmic initialized.");
    }

    public static void toggleMenu() {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            client.setScreen(client.screen instanceof CosmicScreen ? null : new CosmicScreen());
        }
    }

    public static void notify(String message) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal("[Cosmic] " + message), true);
        }
    }
}
