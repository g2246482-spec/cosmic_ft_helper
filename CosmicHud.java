package dev.cosmic.fthelper.hud;

import dev.cosmic.fthelper.config.ModuleConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

import java.util.Locale;

public final class CosmicHud {
    private static final int PANEL = 0xD9101028;
    private static final int BORDER = 0xFF7657E8;
    private static final int WHITE = 0xFFF1EEFF;
    private static final int MUTED = 0xFFB9B0D8;
    private static final int CYAN = 0xFF65DDF2;

    private CosmicHud() {}

    public static void register() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("ft_helper_cosmic", "cosmic_hud"),
                CosmicHud::render
        );
    }

    private static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker tickCounter) {
        if (!ModuleConfig.hud) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        int width = mc.getWindow().getGuiScaledWidth();
        int x = Math.max(4, (width - 246) / 2);
        int y = 7 + ModuleConfig.hudYOffset;

        graphics.fill(x, y, x + 246, y + 25, PANEL);
        graphics.fill(x, y, x + 246, y + 2, ModuleConfig.accentColor());
        graphics.fill(x, y + 2, x + 3, y + 25, ModuleConfig.accentColor());

        String playerName = mc.player.getName().getString();
        String serverName = mc.getCurrentServer() == null
                ? (mc.hasSingleplayerServer() ? "Singleplayer" : "Local")
                : mc.getCurrentServer().ip;

        graphics.drawString(mc.font, "FT", x + 10, y + 7, CYAN, false);
        graphics.drawString(mc.font, "HELPER", x + 26, y + 7, WHITE, false);
        graphics.drawString(mc.font, "FPS " + mc.getFps(), x + 91, y + 7, MUTED, false);
        graphics.drawString(mc.font, playerName, x + 145, y + 7, WHITE, false);

        String shortServer = serverName.length() > 18 ? serverName.substring(0, 18) : serverName;
        graphics.drawString(mc.font, shortServer, x + 10, y + 16, MUTED, false);

        int rightX = x + 236;
        if (ModuleConfig.ping && mc.player.connection != null) {
            var info = mc.player.connection.getPlayerInfo(mc.player.getUUID());
            if (info != null) {
                String pingText = info.getLatency() + " ms";
                graphics.drawString(mc.font, pingText,
                        rightX - mc.font.width(pingText), y + 16, CYAN, false);
            }
        }

        int lineY = y + 31;
        if (ModuleConfig.coordinates) {
            String coords = String.format(Locale.ROOT, "XYZ  %.1f / %.1f / %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            drawChip(graphics, x, lineY, coords);
            lineY += 19;
        }
        if (ModuleConfig.armor) {
            String armor = "ARMOR  " + mc.player.getArmorValue();
            drawChip(graphics, x, lineY, armor);
            lineY += 19;
        }
        if (ModuleConfig.totems) {
            int count = mc.player.getInventory().countItem(Items.TOTEM_OF_UNDYING);
            drawChip(graphics, x, lineY, "TOTEMS  " + count);
            lineY += 19;
        }
        if (ModuleConfig.pearl) {
            float cooldown = mc.player.getCooldowns().getCooldownPercent(Items.ENDER_PEARL, 0.0F);
            int percent = Math.round(cooldown * 100.0F);
            drawChip(graphics, x, lineY, "PEARL  " + (percent == 0 ? "READY" : percent + "%"));
            lineY += 19;
        }
        if (ModuleConfig.effects && !mc.player.getActiveEffects().isEmpty()) {
            var first = mc.player.getActiveEffects().iterator().next();
            int seconds = Math.max(0, first.getDuration() / 20);
            drawChip(graphics, x, lineY, "EFFECTS  " + mc.player.getActiveEffects().size()
                    + "  |  " + seconds + "s left");
        }
    }

    private static void drawChip(GuiGraphics graphics, int x, int y, String text) {
        int chipWidth = Math.min(190, Minecraft.getInstance().font.width(text) + 14);
        graphics.fill(x, y, x + chipWidth, y + 15, PANEL);
        graphics.fill(x, y, x + 2, y + 15, ModuleConfig.accentColor());
        graphics.drawString(Minecraft.getInstance().font, text, x + 7, y + 4, WHITE, false);
    }
}
