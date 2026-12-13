package dev.cosmic.fthelper.screen;

import dev.cosmic.fthelper.config.ModuleConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CosmicScreen extends Screen {
    private static final int MUTED = 0xFFBEB5D9;
    private static final int PANEL = 0xF0141028;
    private static final int CYAN = 0xFF65DDF2;

    private enum Tab { HOME, MODULES, HUD, ABOUT }
    private Tab activeTab = Tab.HOME;

    public CosmicScreen() {
        super(Component.literal("FT Helper Cosmic"));
    }

    @Override
    protected void init() {
        clearWidgets();
        int center = width / 2;
        int top = Math.min(92, Math.max(76, height - 148));
        int tabWidth = Math.max(42, Math.min(66, (width - 24) / 4));
        int tabsWidth = tabWidth * 4;
        int tabStart = center - tabsWidth / 2;

        addTab(tabStart, top - 20, tabWidth, "HOME", Tab.HOME);
        addTab(tabStart + tabWidth, top - 20, tabWidth, "MODULES", Tab.MODULES);
        addTab(tabStart + tabWidth * 2, top - 20, tabWidth, "HUD", Tab.HUD);
        addTab(tabStart + tabWidth * 3, top - 20, tabWidth, "ABOUT", Tab.ABOUT);

        switch (activeTab) {
            case HOME -> buildHome(center, top);
            case MODULES -> buildModules(center, top);
            case HUD -> buildHud(center, top);
            case ABOUT -> buildAbout(center, top);
        }

        int footerY = height - 48;
        int footerWidth = Math.min(90, Math.max(72, (width - 40) / 2));
        addRenderableWidget(Button.builder(Component.literal("SAVE"), button -> {
            ModuleConfig.save();
            button.setMessage(Component.literal("SAVED ✓"));
        }).bounds(center - footerWidth - 8, footerY, footerWidth, 22).build());

        addRenderableWidget(Button.builder(Component.literal("CLOSE"), button -> onClose())
                .bounds(center + 8, footerY, footerWidth, 22).build());
    }

    private void addTab(int x, int y, int tabWidth, String label, Tab tab) {
        String shown = activeTab == tab ? "◆ " + label : label;
        addRenderableWidget(Button.builder(Component.literal(shown), button -> {
            activeTab = tab;
            init();
        }).bounds(x, y, tabWidth, 20).build());
    }

    private void buildHome(int center, int top) {
        int w = contentWidth();
        addTextButton(center - w / 2, top, w, "OPEN MODULES", () -> {
            activeTab = Tab.MODULES;
            init();
        });
        addTextButton(center - w / 2, top + 32, w, "HUD SETTINGS", () -> {
            activeTab = Tab.HUD;
            init();
        });
        addRenderableWidget(Button.builder(Component.literal(ModuleConfig.anyModuleEnabled() ? "DISABLE ALL MODULES" : "ENABLE ALL MODULES"), button -> {
            ModuleConfig.setAll(!ModuleConfig.anyModuleEnabled());
            init();
        }).bounds(center - w / 2, top + 64, w, 22).build());
        addRenderableWidget(Button.builder(Component.literal("RESET SETTINGS"), button -> {
            ModuleConfig.reset();
            ModuleConfig.save();
            init();
        }).bounds(center - w / 2, top + 96, w, 22).build());
    }

    private void buildModules(int center, int top) {
        int totalWidth = contentWidth();
        int gapX = 8;
        int colWidth = (totalWidth - gapX) / 2;
        int rowGap = 23;
        int left = center - totalWidth / 2;
        addToggleAt(left, top, colWidth, "Cosmic HUD", () -> ModuleConfig.hud, v -> ModuleConfig.hud = v);
        addToggleAt(left + colWidth + gapX, top, colWidth, "Armor", () -> ModuleConfig.armor, v -> ModuleConfig.armor = v);
        addToggleAt(left, top + rowGap, colWidth, "Totems", () -> ModuleConfig.totems, v -> ModuleConfig.totems = v);
        addToggleAt(left + colWidth + gapX, top + rowGap, colWidth, "Pearl", () -> ModuleConfig.pearl, v -> ModuleConfig.pearl = v);
        addToggleAt(left, top + rowGap * 2, colWidth, "Coordinates", () -> ModuleConfig.coordinates, v -> ModuleConfig.coordinates = v);
        addToggleAt(left + colWidth + gapX, top + rowGap * 2, colWidth, "Ping", () -> ModuleConfig.ping, v -> ModuleConfig.ping = v);
        addToggleAt(left, top + rowGap * 3, colWidth, "Potion Timer", () -> ModuleConfig.effects, v -> ModuleConfig.effects = v);
    }

    private void buildHud(int center, int top) {
        int totalWidth = contentWidth();
        int gapX = 8;
        int colWidth = (totalWidth - gapX) / 2;
        int left = center - totalWidth / 2;
        int rowGap = 28;
        addToggleAt(left, top, colWidth, "Main HUD", () -> ModuleConfig.hud, v -> ModuleConfig.hud = v);
        addToggleAt(left + colWidth + gapX, top, colWidth, "Ping", () -> ModuleConfig.ping, v -> ModuleConfig.ping = v);
        addActionAt(left, top + rowGap, colWidth, "Y OFFSET +2", () -> {
            ModuleConfig.hudYOffset = Math.min(80, ModuleConfig.hudYOffset + 2);
            init();
        });
        addActionAt(left + colWidth + gapX, top + rowGap, colWidth, "Y OFFSET -2", () -> {
            ModuleConfig.hudYOffset = Math.max(0, ModuleConfig.hudYOffset - 2);
            init();
        });
        addActionAt(left, top + rowGap * 2, colWidth, "COLOR: " + ModuleConfig.themeName(), () -> {
            ModuleConfig.nextTheme();
            init();
        });
        addActionAt(left + colWidth + gapX, top + rowGap * 2, colWidth, "RESET POSITION", () -> {
            ModuleConfig.hudYOffset = 0;
            init();
        });
        addCenteredLabel(center, top + rowGap * 3, "Current offset: " + ModuleConfig.hudYOffset + " px");
    }

    private void buildAbout(int center, int top) {
        addCenteredLabel(center, top, "FT HELPER COSMIC");
        addCenteredLabel(center, top + 28, "Build 0.3.3");
        addCenteredLabel(center, top + 56, "Minecraft Java 1.21.11");
        addCenteredLabel(center, top + 84, "Fabric client-side helper");
        addCenteredLabel(center, top + 126, "Informational & cosmetic features only");
        addCenteredLabel(center, top + 154, "No combat automation or anti-cheat bypass");
    }

    private void addCenteredLabel(int center, int y, String text) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> {})
                .bounds(center - Math.min(135, width / 2 - 8), y, Math.min(270, width - 16), 20).build());
    }

    private void addTextButton(int x, int y, int w, String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, w, 22).build());
    }

    private int contentWidth() {
        return Math.max(1, Math.min(230, width - 32));
    }

    private void addToggle(int x, int y, String name,
                           java.util.function.BooleanSupplier getter,
                           java.util.function.Consumer<Boolean> setter) {
        addToggleAt(x, y, contentWidth(), name, getter, setter);
    }

    private void addToggleAt(int x, int y, int w, String name,
                             java.util.function.BooleanSupplier getter,
                             java.util.function.Consumer<Boolean> setter) {
        boolean enabled = getter.getAsBoolean();
        addRenderableWidget(Button.builder(toggleLabel(name, enabled), button -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            button.setMessage(toggleLabel(name, next));
        }).bounds(x, y, w, 22).build());
    }

    private void addActionAt(int x, int y, int w, String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), button -> action.run())
                .bounds(x, y, w, 22).build());
    }

    private Component toggleLabel(String name, boolean enabled) {
        return Component.literal(name + "   [" + (enabled ? "ON" : "OFF") + "]");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0xE9080715);
        int panelHalfWidth = Math.min(155, Math.max(100, (width - 12) / 2));
        int panelLeft = width / 2 - panelHalfWidth;
        int panelRight = width / 2 + panelHalfWidth;
        graphics.fill(panelLeft, 30, panelRight, height - 24, PANEL);
        graphics.fill(panelLeft, 30, panelRight, 33, ModuleConfig.accentColor());
        graphics.fill(panelLeft, 33, panelLeft + 3, height - 24, CYAN);
        graphics.drawCenteredString(font, "FT HELPER COSMIC", width / 2, 43, 0xFFF2ECFF);
        graphics.drawCenteredString(font, "COSMIC CONTROL CENTER", width / 2, 57, MUTED);
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, "J: open  •  Settings save locally", width / 2, height - 14, MUTED);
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
