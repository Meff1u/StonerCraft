package net.meffiu.stonercraft.client.screen;

import net.meffiu.stonercraft.client.config.ClientConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** StonerCraft settings, opened from Mod Menu. Tabs like the Create World screen. */
public class StonerCraftConfigScreen extends Screen {
    public static final String TITLE_KEY = "config.stonercraft.title";
    public static final String CLIENT_TAB_KEY = "config.stonercraft.tab.client";
    private static final int BUTTON_WIDTH = 210;

    private final Screen parent;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    // Kept across init(), so resizing the window does not lose changes that are not saved yet
    private final ClientTab clientTab = new ClientTab();
    private @Nullable TabManager tabManager;
    private @Nullable MenuTabBar tabBar;

    public StonerCraftConfigScreen(Screen parent) {
        super(Component.translatable(TITLE_KEY));
        this.parent = parent;
    }

    /** Label key of a client option; its tooltip key adds {@code .tooltip}. */
    public static String clientOptionKey(String option) {
        return "config.stonercraft.client." + option;
    }

    @Override
    protected void init() {
        // A new manager each time: the old one still thinks its tab is shown and would not add it again
        tabManager = new TabManager(widget -> addRenderableWidget(widget), widget -> removeWidget(widget));
        tabBar = MenuTabBar.builder(tabManager, width).addTabs(clientTab).build();
        addRenderableWidget(tabBar);
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(200).build());
        layout.visitWidgets(widget -> {
            widget.setTabOrderGroup(1);
            addRenderableWidget(widget);
        });
        tabBar.selectTab(0, false);
        repositionElements();
    }

    @Override
    public void repositionElements() {
        if (tabBar == null || tabManager == null) {
            return;
        }
        tabBar.arrangeElements(width);
        int tabAreaTop = tabBar.getRectangle().bottom();
        ScreenRectangle tabArea = new ScreenRectangle(0, tabAreaTop, width, height - layout.getFooterHeight() - tabAreaTop);
        tabManager.setTabArea(tabArea);
        layout.setHeaderHeight(tabAreaTop);
        layout.arrangeElements();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED,
                minecraft.level == null ? Screen.FOOTER_SEPARATOR : Screen.INWORLD_FOOTER_SEPARATOR,
                0, height - layout.getFooterHeight() - 2, 0.0f, 0.0f, width, 2, 32, 2);
    }

    @Override
    public void onClose() {
        ClientConfig.set(clientTab.toConfig());
        minecraft.gui.setScreen(parent);
    }

    private static CycleButton<Boolean> toggle(String key, boolean value) {
        Component tooltip = Component.translatable(key + ".tooltip");
        return CycleButton.onOffBuilder(value)
                .withTooltip(state -> Tooltip.create(tooltip))
                .create(0, 0, BUTTON_WIDTH, 20, Component.translatable(key));
    }

    private static class ClientTab extends GridLayoutTab {
        private final CycleButton<Boolean> badTripGuy;
        private final CycleButton<Boolean> badTripSounds;
        private final CycleButton<Boolean> coughCameraShake;
        private final CycleButton<Boolean> nirvanaSound;
        private final CycleButton<Boolean> reduceFlashing;

        ClientTab() {
            super(Component.translatable(CLIENT_TAB_KEY));
            ClientConfig config = ClientConfig.get();
            GridLayout.RowHelper rows = layout.rowSpacing(8).createRowHelper(1);
            badTripGuy = rows.addChild(toggle(clientOptionKey("badTripGuy"), config.badTripGuy()));
            badTripSounds = rows.addChild(toggle(clientOptionKey("badTripSounds"), config.badTripSounds()));
            coughCameraShake = rows.addChild(toggle(clientOptionKey("coughCameraShake"), config.coughCameraShake()));
            nirvanaSound = rows.addChild(toggle(clientOptionKey("nirvanaSound"), config.nirvanaSound()));
            reduceFlashing = rows.addChild(toggle(clientOptionKey("reduceFlashing"), config.reduceFlashing()));
        }

        ClientConfig toConfig() {
            return new ClientConfig(badTripGuy.getValue(), badTripSounds.getValue(), coughCameraShake.getValue(),
                    nirvanaSound.getValue(), reduceFlashing.getValue());
        }
    }
}
