package dev.cosmic.fthelper.screen;

import dev.cosmic.fthelper.config.ModuleConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CosmicScreen extends Screen {
    private static final int BG = 0xF0080714;
    private static final int PANEL = 0xF0151028;
    private static final int CARD = 0xE91E1735;
    private static final int CARD_HOVER = 0xF02B2048;
    private static final int TEXT = 0xFFF5F0FF;
    private static final int MUTED = 0xFFB9AECF;
    private static final int GREEN = 0xFF75E6B1;
    private static final int RED = 0xFFFF829D;

    private enum Page {
        HOME("HOME"), HUD("HUD"), PLAYER("PLAYER"), NETWORK("NETWORK"), STYLE("APPEARANCE"), ABOUT("ABOUT");
        final String label;
        Page(String label) { this.label = label; }
    }

    private Page activePage = Page.HOME;

    public CosmicScreen() {
        super(Component.literal("FT Helper Cosmic"));
    }

    @Override
    protected void init() {
        // The GUI is drawn manually so its layout stays consistent on narrow screens.
    }

    private int panelLeft() { return 12; }
    private int panelRight() { return width - 12; }
    private int panelTop() { return 18; }
    private int panelBottom() { return height - 18; }
    private int sidebarWidth() { return Math.min(104, Math.max(76, width / 4)); }
    private int contentLeft() { return panelLeft() + sidebarWidth() + 18; }
    private int contentWidth() { return Math.max(80, panelRight() - contentLeft() - 14); }
    private int contentTop() { return 76; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, BG);

        // Subtle star field.
        for (int i = 0; i < 34; i++) {
            int x = Math.floorMod(i * 97 + 31, Math.max(1, width));
            int y = Math.floorMod(i * 53 + 17, Math.max(1, height));
            g.fill(x, y, x + 1, y + 1, 0x557D6CBA);
        }

        g.fill(panelLeft(), panelTop(), panelRight(), panelBottom(), PANEL);
        g.fill(panelLeft(), panelTop(), panelRight(), panelTop() + 3, ModuleConfig.accentColor());
        g.fill(panelLeft(), panelTop() + 3, panelLeft() + 2, panelBottom(), 0xFF6C55B8);

        g.drawString(font, "COSMIC", panelLeft() + 14, 30, TEXT);
        g.drawString(font, "VISUAL CONTROL", panelLeft() + 14, 43, MUTED);
        g.drawString(font, "FT HELPER  •  0.4.0", panelRight() - 112, 34, MUTED);

        drawSidebar(g, mouseX, mouseY);
        drawContent(g, mouseX, mouseY);

        g.drawString(font, "J  •  MENU", panelLeft() + 14, panelBottom() - 13, MUTED);
        g.drawString(font, "SETTINGS AUTO-SAVE", panelRight() - 126, panelBottom() - 13, MUTED);
    }

    private void drawSidebar(GuiGraphics g, int mouseX, int mouseY) {
        int x = panelLeft() + 8;
        int y = 68;
        int w = sidebarWidth() - 12;
        int h = 25;
        for (Page page : Page.values()) {
            boolean selected = page == activePage;
            boolean hovered = inside(mouseX, mouseY, x, y, w, h);
            int color = selected ? 0xFF39285B : hovered ? CARD_HOVER : 0x99251D38;
            g.fill(x, y, x + w, y + h, color);
            if (selected) g.fill(x, y, x + 3, y + h, ModuleConfig.accentColor());
            g.drawString(font, page.label, x + 9, y + 9, selected ? TEXT : MUTED);
            y += 31;
        }
    }

    private void drawContent(GuiGraphics g, int mouseX, int mouseY) {
        int x = contentLeft();
        int y = contentTop();
        g.drawString(font, pageTitle(), x, 58, TEXT);
        g.drawString(font, pageSubtitle(), x, 68, MUTED);

        switch (activePage) {
            case HOME -> drawHome(g, x, y);
            case HUD, PLAYER, NETWORK -> drawModules(g, x, y, mouseX, mouseY);
            case STYLE -> drawAppearance(g, x, y, mouseX, mouseY);
            case ABOUT -> drawAbout(g, x, y);
        }
    }

    private String pageTitle() {
        return switch (activePage) {
            case HOME -> "WELCOME TO COSMIC";
            case HUD -> "HUD MODULES";
            case PLAYER -> "PLAYER INFO";
            case NETWORK -> "NETWORK";
            case STYLE -> "APPEARANCE";
            case ABOUT -> "ABOUT THE MOD";
        };
    }

    private String pageSubtitle() {
        return switch (activePage) {
            case HOME -> "Your visual workspace";
            case HUD -> "Choose which overlays are visible";
            case PLAYER -> "Useful player status indicators";
            case NETWORK -> "Connection information";
            case STYLE -> "Customize the Cosmic look";
            case ABOUT -> "Project information";
        };
    }

    private void drawHome(GuiGraphics g, int x, int y) {
        int w = contentWidth();
        drawInfoCard(g, x, y, w, 54, "COSMIC VISUAL 2.0", "A cleaner sidebar, compact cards and quick settings.");
        int enabled = enabledCount();
        drawInfoCard(g, x, y + 64, w, 48, "MODULES ENABLED", enabled + " / 7 visual modules are currently active.");
        drawInfoCard(g, x, y + 122, w, 48, "QUICK TIP", "Select HUD, PLAYER or NETWORK on the left.");
    }

    private void drawModules(GuiGraphics g, int x, int y, int mouseX, int mouseY) {
        int count = moduleCount();
        int gap = 8;
        int columns = contentWidth() >= 250 ? 2 : 1;
        int cardW = (contentWidth() - gap * (columns - 1)) / columns;
        for (int i = 0; i < count; i++) {
            int col = i % columns;
            int row = i / columns;
            int cx = x + col * (cardW + gap);
            int cy = y + row * 54;
            boolean hovered = inside(mouseX, mouseY, cx, cy, cardW, 46);
            boolean enabled = moduleEnabled(i);
            g.fill(cx, cy, cx + cardW, cy + 46, hovered ? CARD_HOVER : CARD);
            g.fill(cx, cy, cx + 3, cy + 46, enabled ? ModuleConfig.accentColor() : 0xFF51465F);
            g.drawString(font, moduleName(i), cx + 10, cy + 8, TEXT);
            g.drawString(font, enabled ? "ON" : "OFF", cx + 10, cy + 25, enabled ? GREEN : RED);
            String hint = moduleHint(i);
            int hintX = cx + Math.max(42, cardW - font.width(hint) - 9);
            g.drawString(font, hint, hintX, cy + 25, MUTED);
        }
        g.drawString(font, "Tap a card to toggle it", x, y + ((count + columns - 1) / columns) * 54 + 2, MUTED);
    }

    private void drawAppearance(GuiGraphics g, int x, int y, int mouseX, int mouseY) {
        int w = contentWidth();
        drawActionCard(g, x, y, w, 42, "COLOR THEME", ModuleConfig.themeName(), mouseX, mouseY);
        drawActionCard(g, x, y + 51, w, 42, "HUD POSITION", "Y offset: " + ModuleConfig.hudYOffset + " px", mouseX, mouseY);
        drawActionCard(g, x, y + 102, w, 42, "RESET HUD POSITION", "Back to default", mouseX, mouseY);
        drawActionCard(g, x, y + 153, w, 42, "SAVE SETTINGS", "Save now", mouseX, mouseY);
        g.drawString(font, "Tap a row to change its value", x, y + 205, MUTED);
    }

    private void drawAbout(GuiGraphics g, int x, int y) {
        int w = contentWidth();
        drawInfoCard(g, x, y, w, 48, "FT HELPER COSMIC", "Version 0.4.0");
        drawInfoCard(g, x, y + 58, w, 48, "GAME VERSION", "Minecraft Java 1.21.11");
        drawInfoCard(g, x, y + 116, w, 48, "PLATFORM", "Fabric • Java 21");
        drawInfoCard(g, x, y + 174, w, 48, "FOCUS", "Visual and informational features");
    }

    private void drawInfoCard(GuiGraphics g, int x, int y, int w, int h, String title, String subtitle) {
        g.fill(x, y, x + w, y + h, CARD);
        g.fill(x, y, x + 3, y + h, ModuleConfig.accentColor());
        g.drawString(font, title, x + 11, y + 9, TEXT);
        g.drawString(font, subtitle, x + 11, y + 25, MUTED);
    }

    private void drawActionCard(GuiGraphics g, int x, int y, int w, int h, String title, String value, int mouseX, int mouseY) {
        boolean hovered = inside(mouseX, mouseY, x, y, w, h);
        g.fill(x, y, x + w, y + h, hovered ? CARD_HOVER : CARD);
        g.fill(x, y, x + 3, y + h, ModuleConfig.accentColor());
        g.drawString(font, title, x + 10, y + 7, TEXT);
        g.drawString(font, value, x + 10, y + 23, MUTED);
    }

    private int moduleCount() {
        return switch (activePage) {
            case HUD -> 3;
            case PLAYER -> 3;
            case NETWORK -> 1;
            default -> 0;
        };
    }

    private String moduleName(int i) {
        return switch (activePage) {
            case HUD -> switch (i) { case 0 -> "Cosmic HUD"; case 1 -> "Armor Status"; default -> "Potion Timer"; };
            case PLAYER -> switch (i) { case 0 -> "Totem Counter"; case 1 -> "Pearl Cooldown"; default -> "Coordinates"; };
            case NETWORK -> "Ping Display";
            default -> "";
        };
    }

    private String moduleHint(int i) {
        return switch (activePage) {
            case HUD -> switch (i) { case 0 -> "Overlay"; case 1 -> "Durability"; default -> "Effects"; };
            case PLAYER -> switch (i) { case 0 -> "Inventory"; case 1 -> "Cooldown"; default -> "Position"; };
            case NETWORK -> "Latency";
            default -> "";
        };
    }

    private boolean moduleEnabled(int i) {
        return switch (activePage) {
            case HUD -> switch (i) { case 0 -> ModuleConfig.hud; case 1 -> ModuleConfig.armor; default -> ModuleConfig.effects; };
            case PLAYER -> switch (i) { case 0 -> ModuleConfig.totems; case 1 -> ModuleConfig.pearl; default -> ModuleConfig.coordinates; };
            case NETWORK -> ModuleConfig.ping;
            default -> false;
        };
    }

    private void toggleModule(int i) {
        switch (activePage) {
            case HUD -> {
                if (i == 0) ModuleConfig.hud = !ModuleConfig.hud;
                else if (i == 1) ModuleConfig.armor = !ModuleConfig.armor;
                else ModuleConfig.effects = !ModuleConfig.effects;
            }
            case PLAYER -> {
                if (i == 0) ModuleConfig.totems = !ModuleConfig.totems;
                else if (i == 1) ModuleConfig.pearl = !ModuleConfig.pearl;
                else ModuleConfig.coordinates = !ModuleConfig.coordinates;
            }
            case NETWORK -> ModuleConfig.ping = !ModuleConfig.ping;
            default -> { }
        }
        ModuleConfig.save();
    }

    private int enabledCount() {
        int total = 0;
        for (Page page : new Page[]{Page.HUD, Page.PLAYER, Page.NETWORK}) {
            Page old = activePage;
            activePage = page;
            for (int i = 0; i < moduleCount(); i++) if (moduleEnabled(i)) total++;
            activePage = old;
        }
        return total;
    }

    private void drawStringDummy() { }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        int navX = panelLeft() + 8;
        int navY = 68;
        int navW = sidebarWidth() - 12;
        int navH = 25;
        Page[] pages = Page.values();
        for (int i = 0; i < pages.length; i++) {
            if (inside(mouseX, mouseY, navX, navY + i * 31, navW, navH)) {
                activePage = pages[i];
                return true;
            }
        }

        int x = contentLeft();
        int y = contentTop();
        int w = contentWidth();

        if (activePage == Page.HUD || activePage == Page.PLAYER || activePage == Page.NETWORK) {
            int count = moduleCount();
            int gap = 8;
            int columns = w >= 250 ? 2 : 1;
            int cardW = (w - gap * (columns - 1)) / columns;
            for (int i = 0; i < count; i++) {
                int cx = x + (i % columns) * (cardW + gap);
                int cy = y + (i / columns) * 54;
                if (inside(mouseX, mouseY, cx, cy, cardW, 46)) {
                    toggleModule(i);
                    return true;
                }
            }
        }

        if (activePage == Page.STYLE) {
            if (inside(mouseX, mouseY, x, y, w, 42)) {
                ModuleConfig.nextTheme();
                ModuleConfig.save();
                return true;
            }
            if (inside(mouseX, mouseY, x, y + 51, w, 42)) {
                ModuleConfig.hudYOffset = ModuleConfig.hudYOffset >= 40 ? 0 : ModuleConfig.hudYOffset + 5;
                ModuleConfig.save();
                return true;
            }
            if (inside(mouseX, mouseY, x, y + 102, w, 42)) {
                ModuleConfig.hudYOffset = 0;
                ModuleConfig.save();
                return true;
            }
            if (inside(mouseX, mouseY, x, y + 153, w, 42)) {
                ModuleConfig.save();
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        ModuleConfig.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
