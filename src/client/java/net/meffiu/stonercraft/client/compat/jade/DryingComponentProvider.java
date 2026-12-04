package net.meffiu.stonercraft.client.compat.jade;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.meffiu.stonercraft.block.entity.AbstractDryingBlockEntity;
import net.meffiu.stonercraft.block.entity.AbstractElectricDryingBlockEntity;
import net.meffiu.stonercraft.block.entity.ClimateCabinetBlockEntity;
import net.meffiu.stonercraft.compat.jade.DryingDataProvider;
import net.meffiu.stonercraft.compat.jade.StonerCraftJadePlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.JadeUI;

/**
 * A summary of a drying rack or cabinet, or each flower with its progress while Jade's details key is
 * held. Uses the exact progress from the server when Jade is installed there, otherwise the stepped copy
 * the client already has.
 */
public enum DryingComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final String DRYING_KEY = "jade.stonercraft.drying";
    public static final String DRIED_KEY = "jade.stonercraft.dried";
    public static final String RAIN_KEY = "jade.stonercraft.drying_paused";
    public static final String NO_POWER_KEY = "jade.stonercraft.drying_no_power";
    public static final String CURING_KEY = "jade.stonercraft.cabinet_curing";
    public static final String CURED_KEY = "jade.stonercraft.cabinet_cured";
    public static final String CURING_NO_POWER_KEY = "jade.stonercraft.cabinet_no_power";
    public static final String DRYING_COUNT_KEY = "jade.stonercraft.drying_count";
    public static final String DRIED_COUNT_KEY = "jade.stonercraft.dried_count";
    public static final String CURING_COUNT_KEY = "jade.stonercraft.cabinet_curing_count";
    public static final String CURED_COUNT_KEY = "jade.stonercraft.cabinet_cured_count";

    // Above this many slots, identical flowers share a line
    private static final int GROUPED_FROM = 9;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof AbstractDryingBlockEntity dryer)) {
            return;
        }
        // The dryer is a container, so Jade would list its items a second time
        tooltip.remove(JadeIds.UNIVERSAL_ITEM_STORAGE);
        IThemeHelper theme = IThemeHelper.get();
        Optional<DryingDataProvider.Data> data = DryingDataProvider.INSTANCE.decodeFromData(accessor);
        boolean cures = dryer instanceof ClimateCabinetBlockEntity;
        boolean grouped = dryer.getItems().size() >= GROUPED_FROM;

        List<Entry> entries = new ArrayList<>();
        boolean anyDrying = false;
        for (int slot = 0; slot < dryer.getItems().size(); slot++) {
            ItemStack stack = dryer.getItems().get(slot);
            if (stack.isEmpty()) {
                continue;
            }

            int percent = -1;
            if (dryer.canProcess(stack)) {
                anyDrying = true;
                int index = slot;
                int progress = data.map(d -> d.progress().get(index)).orElseGet(() -> dryer.getDryingProgress(index));
                percent = Math.min(100, progress * 100 / dryer.processingTime(stack));
            }
            add(entries, new Entry(stack, 1, percent), grouped);
        }

        if (accessor.showDetails()) {
            appendList(tooltip, dryer, entries, cures);
        } else if (!entries.isEmpty()) {
            tooltip.add(summary(entries, cures));
        }

        if (anyDrying && data.map(DryingDataProvider.Data::paused).orElseGet(dryer::isDryingPaused)) {
            String key = RAIN_KEY;
            if (dryer instanceof AbstractElectricDryingBlockEntity) {
                key = cures ? CURING_NO_POWER_KEY : NO_POWER_KEY;
            }
            tooltip.add(theme.warning(Component.translatable(key)));
        }
    }

    // How many are finished, how many are not, and how far the furthest of those is
    private static Component summary(List<Entry> entries, boolean cures) {
        IThemeHelper theme = IThemeHelper.get();
        int finished = 0;
        int working = 0;
        int best = 0;
        for (Entry entry : entries) {
            if (entry.percent() < 0) {
                finished += entry.count();
            } else {
                working += entry.count();
                best = Math.max(best, entry.percent());
            }
        }

        MutableComponent line = Component.empty();
        if (finished > 0) {
            line.append(theme.success(Component.translatable(cures ? CURED_COUNT_KEY : DRIED_COUNT_KEY, finished)));
        }
        if (working > 0) {
            if (finished > 0) {
                line.append(", ");
            }
            line.append(Component.translatable(cures ? CURING_COUNT_KEY : DRYING_COUNT_KEY, working, theme.info(best + "%")));
        }
        return line;
    }

    private static void appendList(ITooltip tooltip, AbstractDryingBlockEntity dryer, List<Entry> entries, boolean cures) {
        IThemeHelper theme = IThemeHelper.get();
        // Two entries per line when there are many, so the tooltip stays short
        int perLine = dryer.getItems().size() > 4 ? 2 : 1;
        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            Component status = entry.percent() < 0
                    ? theme.success(Component.translatable(cures ? CURED_KEY : DRIED_KEY))
                    : Component.translatable(cures ? CURING_KEY : DRYING_KEY, theme.info(entry.percent() + "%"));
            if (i % perLine == 0) {
                tooltip.add(JadeUI.smallItem(entry.stack()));
            } else {
                tooltip.append(JadeUI.smallItem(entry.stack()));
            }
            if (entry.count() > 1) {
                tooltip.append(JadeUI.text(Component.literal("\u00d7" + entry.count() + " ")));
            }
            tooltip.append(JadeUI.text(status));
        }
    }

    // A group shows its count and the progress of the flower closest to being done
    private static void add(List<Entry> entries, Entry added, boolean grouped) {
        for (int i = 0; grouped && i < entries.size(); i++) {
            Entry entry = entries.get(i);
            if (ItemStack.isSameItemSameComponents(entry.stack(), added.stack())) {
                entries.set(i, new Entry(entry.stack(), entry.count() + 1, Math.max(entry.percent(), added.percent())));
                return;
            }
        }
        entries.add(added);
    }

    private record Entry(ItemStack stack, int count, int percent) {
    }

    @Override
    public Identifier getUid() {
        return StonerCraftJadePlugin.DRYING;
    }

    @Override
    public int getDefaultPriority() {
        return StonerCraftJadeClientPlugin.PRIORITY;
    }
}
