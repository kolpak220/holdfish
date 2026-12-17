package holdfish.modid.client;

import holdfish.modid.client.config.HoldFishConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public final class HoldFishModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return HoldFishConfigScreen::create;
    }
}
