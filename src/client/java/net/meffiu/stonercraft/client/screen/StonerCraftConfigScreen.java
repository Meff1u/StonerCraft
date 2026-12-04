package net.meffiu.stonercraft.client.screen;

import net.meffiu.stonercraft.client.config.ClientConfig;
import net.meffiu.stonercraft.client.config.SyncedServerConfig;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.network.ModNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** StonerCraft settings, opened from Mod Menu. Tabs like the Create World screen. */
public class StonerCraftConfigScreen extends Screen {
    public static final String TITLE_KEY = "config.stonercraft.title";
    public static final String CLIENT_TAB_KEY = "config.stonercraft.tab.client";
    public static final String SERVER_TAB_KEY = "config.stonercraft.tab.server";
    public static final String SET_BY_SERVER_KEY = "config.stonercraft.server.set_by_server";
    private static final int BUTTON_WIDTH = 210;
    private static final int SERVER_BUTTON_WIDTH = 150;

    private final Screen parent;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    // Kept across init(), so resizing the window does not lose changes that are not saved yet
    private final ClientTab clientTab = new ClientTab();
    private final ServerTab serverTab = new ServerTab(font, isServerConfigEditable());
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

    /** Label key of a server option; its tooltip key adds {@code .tooltip}. */
    public static String serverOptionKey(String option) {
        return "config.stonercraft.server." + option;
    }

    // The server config file is ours to change in the main menu and when this client runs the server
    private boolean isServerConfigEditable() {
        return minecraft.level == null || minecraft.getSingleplayerServer() != null;
    }

    @Override
    protected void init() {
        // A new manager each time: the old one still thinks its tab is shown and would not add it again
        tabManager = new TabManager(widget -> addRenderableWidget(widget), widget -> removeWidget(widget));
        tabBar = MenuTabBar.builder(tabManager, width).addTabs(clientTab, serverTab).build();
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
        if (serverTab.editable) {
            ServerConfig.set(serverTab.toConfig());
            IntegratedServer server = minecraft.getSingleplayerServer();
            if (server != null) {
                // LAN guests see the new values too
                server.execute(() -> ModNetworking.sendServerConfig(server));
            }
        }
        minecraft.gui.setScreen(parent);
    }

    private static CycleButton<Boolean> toggle(String key, boolean value) {
        return toggle(key, value, BUTTON_WIDTH);
    }

    private static CycleButton<Boolean> toggle(String key, boolean value, int width) {
        Component tooltip = Component.translatable(key + ".tooltip");
        return CycleButton.onOffBuilder(value)
                .withTooltip(state -> Tooltip.create(tooltip))
                .create(0, 0, width, 20, Component.translatable(key));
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

    private static class ServerTab extends GridLayoutTab {
        private final boolean editable;
        private final CycleButton<Boolean> badTrips;
        private final CycleButton<Boolean> dryMouth;
        private final CycleButton<Boolean> nirvana;
        private final CycleButton<Boolean> coughing;
        private final CycleButton<Boolean> wanderingTraderSeeds;
        private final CycleButton<Boolean> chestLoot;
        private final CycleButton<Boolean> farmerTrades;
        private final CycleButton<Boolean> wildHempWorldgen;

        ServerTab(Font font, boolean editable) {
            super(Component.translatable(SERVER_TAB_KEY));
            this.editable = editable;
            // On someone else's server: the values it sent, shown but not editable
            ServerConfig config = editable ? ServerConfig.get() : SyncedServerConfig.get();
            GridLayout.RowHelper rows = layout.columnSpacing(10).rowSpacing(8).createRowHelper(2);
            if (!editable) {
                rows.addChild(new StringWidget(Component.translatable(SET_BY_SERVER_KEY).withStyle(ChatFormatting.GRAY), font),
                        2, rows.newCellSettings().alignHorizontallyCenter());
            }
            badTrips = rows.addChild(serverToggle("badTrips", config.badTrips()));
            dryMouth = rows.addChild(serverToggle("dryMouth", config.dryMouth()));
            nirvana = rows.addChild(serverToggle("nirvana", config.nirvana()));
            coughing = rows.addChild(serverToggle("coughing", config.coughing()));
            wanderingTraderSeeds = rows.addChild(serverToggle("wanderingTraderSeeds", config.wanderingTraderSeeds()));
            chestLoot = rows.addChild(serverToggle("chestLoot", config.chestLoot()));
            farmerTrades = rows.addChild(serverToggle("farmerTrades", config.farmerTrades()));
            wildHempWorldgen = rows.addChild(serverToggle("wildHempWorldgen", config.wildHempWorldgen()));
        }

        private CycleButton<Boolean> serverToggle(String option, boolean value) {
            CycleButton<Boolean> button = toggle(serverOptionKey(option), value, SERVER_BUTTON_WIDTH);
            button.active = editable;
            return button;
        }

        ServerConfig toConfig() {
            return new ServerConfig(badTrips.getValue(), dryMouth.getValue(), nirvana.getValue(), coughing.getValue(),
                    wanderingTraderSeeds.getValue(), chestLoot.getValue(), farmerTrades.getValue(),
                    wildHempWorldgen.getValue());
        }
    }
}
