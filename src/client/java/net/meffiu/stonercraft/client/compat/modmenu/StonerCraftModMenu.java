package net.meffiu.stonercraft.client.compat.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.meffiu.stonercraft.client.screen.StonerCraftConfigScreen;

/** Adds the config button to our entry in Mod Menu; loaded only when Mod Menu is installed. */
public class StonerCraftModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return StonerCraftConfigScreen::create;
    }
}
