package net.meffiu.stonercraft.client.screen;

import java.util.function.Predicate;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.gui.entries.BooleanListEntry;
import net.meffiu.stonercraft.client.config.ClientConfig;
import net.meffiu.stonercraft.client.config.SyncedServerConfig;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.network.ModNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** StonerCraft settings, built with Cloth Config and opened from Mod Menu: a Client and a Server tab. */
public final class StonerCraftConfigScreen {
    public static final String TITLE_KEY = "config.stonercraft.title";
    public static final String CLIENT_TAB_KEY = "config.stonercraft.tab.client";
    public static final String SERVER_TAB_KEY = "config.stonercraft.tab.server";
    public static final String SET_BY_SERVER_KEY = "config.stonercraft.server.set_by_server";

    private StonerCraftConfigScreen() {
    }

    /** Label key of a client option; its tooltip key adds {@code .tooltip}. */
    public static String clientOptionKey(String option) {
        return "config.stonercraft.client." + option;
    }

    /** Label key of a server option; its tooltip key adds {@code .tooltip}. */
    public static String serverOptionKey(String option) {
        return "config.stonercraft.server." + option;
    }

    public static Screen create(Screen parent) {
        Minecraft minecraft = Minecraft.getInstance();
        // The server config file is ours to change in the main menu and when this client runs the server
        boolean serverEditable = minecraft.level == null || minecraft.getSingleplayerServer() != null;

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable(TITLE_KEY));
        ConfigEntryBuilder entries = builder.entryBuilder();

        Tab<ClientConfig> clientTab = new Tab<>(builder.getOrCreateCategory(Component.translatable(CLIENT_TAB_KEY)),
                entries, ClientConfig.get(), ClientConfig.DEFAULTS, true);
        BooleanListEntry badTripGuy = clientTab.toggle(clientOptionKey("badTripGuy"), ClientConfig::badTripGuy);
        BooleanListEntry badTripSounds = clientTab.toggle(clientOptionKey("badTripSounds"), ClientConfig::badTripSounds);
        BooleanListEntry coughCameraShake = clientTab.toggle(clientOptionKey("coughCameraShake"), ClientConfig::coughCameraShake);
        BooleanListEntry nirvanaSound = clientTab.toggle(clientOptionKey("nirvanaSound"), ClientConfig::nirvanaSound);
        BooleanListEntry reduceFlashing = clientTab.toggle(clientOptionKey("reduceFlashing"), ClientConfig::reduceFlashing);

        ConfigCategory serverCategory = builder.getOrCreateCategory(Component.translatable(SERVER_TAB_KEY));
        if (!serverEditable) {
            serverCategory.addEntry(entries.startTextDescription(
                    Component.translatable(SET_BY_SERVER_KEY).withStyle(ChatFormatting.GRAY)).build());
        }
        // On someone else's server: the values it sent, shown but not editable
        Tab<ServerConfig> serverTab = new Tab<>(serverCategory, entries,
                serverEditable ? ServerConfig.get() : SyncedServerConfig.get(), ServerConfig.DEFAULTS, serverEditable);
        BooleanListEntry badTrips = serverTab.toggle(serverOptionKey("badTrips"), ServerConfig::badTrips);
        BooleanListEntry dryMouth = serverTab.toggle(serverOptionKey("dryMouth"), ServerConfig::dryMouth);
        BooleanListEntry nirvana = serverTab.toggle(serverOptionKey("nirvana"), ServerConfig::nirvana);
        BooleanListEntry coughing = serverTab.toggle(serverOptionKey("coughing"), ServerConfig::coughing);
        BooleanListEntry wanderingTraderSeeds = serverTab.toggle(serverOptionKey("wanderingTraderSeeds"), ServerConfig::wanderingTraderSeeds);
        BooleanListEntry chestLoot = serverTab.toggle(serverOptionKey("chestLoot"), ServerConfig::chestLoot);
        BooleanListEntry farmerTrades = serverTab.toggle(serverOptionKey("farmerTrades"), ServerConfig::farmerTrades);
        BooleanListEntry wildHempWorldgen = serverTab.toggle(serverOptionKey("wildHempWorldgen"), ServerConfig::wildHempWorldgen);

        builder.setSavingRunnable(() -> {
            ClientConfig.set(new ClientConfig(badTripGuy.getValue(), badTripSounds.getValue(),
                    coughCameraShake.getValue(), nirvanaSound.getValue(), reduceFlashing.getValue()));
            if (!serverEditable) {
                return;
            }
            ServerConfig.set(new ServerConfig(badTrips.getValue(), dryMouth.getValue(), nirvana.getValue(),
                    coughing.getValue(), wanderingTraderSeeds.getValue(), chestLoot.getValue(),
                    farmerTrades.getValue(), wildHempWorldgen.getValue()));
            IntegratedServer server = minecraft.getSingleplayerServer();
            if (server != null) {
                // LAN guests see the new values too
                server.execute(() -> ModNetworking.sendServerConfig(server));
            }
        });
        return builder.build();
    }

    /** One tab: its entries start at the current values and reset to the defaults. */
    private record Tab<C>(ConfigCategory category, ConfigEntryBuilder entries, C current, C defaults, boolean editable) {
        BooleanListEntry toggle(String key, Predicate<C> value) {
            BooleanListEntry entry = entries.startBooleanToggle(Component.translatable(key), value.test(current))
                    .setDefaultValue(value.test(defaults))
                    .setTooltip(Component.translatable(key + ".tooltip"))
                    .setYesNoTextSupplier(CommonComponents::optionStatus)
                    .build();
            entry.setEditable(editable);
            category.addEntry(entry);
            return entry;
        }
    }
}
