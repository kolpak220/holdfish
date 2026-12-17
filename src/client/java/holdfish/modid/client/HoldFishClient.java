package holdfish.modid.client;

import holdfish.modid.client.config.HoldFishConfig;
import holdfish.modid.client.input.HoldFishKeyBindings;
import holdfish.modid.client.hud.InventoryFishCounterHud;
import holdfish.modid.client.render.HeldItemDisplayLayer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.EntityTypes;

public class HoldFishClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HoldFishConfig.load();
        HoldFishKeyBindings.register();
        InventoryFishCounterHud.register();
        LivingEntityRenderLayerRegistrationCallback.EVENT.register(
                (entityType, entityRenderer, registrationHelper, context) -> {
                    if (entityType == EntityTypes.PLAYER && entityRenderer instanceof AvatarRenderer<?> avatarRenderer) {
                        registrationHelper.register(new HeldItemDisplayLayer(avatarRenderer));
                    }
                }
        );
    }
}