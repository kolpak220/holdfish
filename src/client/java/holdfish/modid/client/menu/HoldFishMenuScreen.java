package holdfish.modid.client.menu;

import holdfish.modid.client.config.HoldFishConfig;
import holdfish.modid.client.config.HoldFishConfigScreen;
import holdfish.modid.client.input.HoldFishKeyBindings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Central utility menu opened with K. */
public final class HoldFishMenuScreen extends Screen {
    private final Screen parent;

    public HoldFishMenuScreen(Screen parent) {
        super(Component.literal("HoldFish"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 105;
        int y = Math.max(34, this.height / 2 - 100);
        int row = 24;
        addRenderableWidget(Button.builder(Component.literal("Settings"), button ->
                this.minecraft.gui.setScreen(HoldFishConfigScreen.create(this)))
                .bounds(x, y, 210, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Animation item pool"), button ->
                this.minecraft.gui.setScreen(new HoldFishItemPoolScreen(this)))
                .bounds(x, y + row, 210, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Testing fish generator"), button ->
                this.minecraft.gui.setScreen(new HoldFishTestItemScreen(this)))
                .bounds(x, y + row * 2, 210, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Export configuration"), button -> {
            boolean ok = HoldFishConfig.exportAll();
            HoldFishKeyBindings.feedback(this.minecraft, ok
                    ? "Configuration exported to config/holdfish-export.json."
                    : "Configuration export failed; check the log.");
        }).bounds(x, y + row * 3, 210, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Import configuration"), button -> {
            boolean ok = HoldFishConfig.importAll();
            HoldFishKeyBindings.feedback(this.minecraft, ok
                    ? "Configuration imported."
                    : "Import failed; check config/holdfish-export.json.");
        }).bounds(x, y + row * 4, 210, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Copy held item components"), button ->
                HoldFishKeyBindings.exportHeldItem(this.minecraft))
                .bounds(x, y + row * 5, 210, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Print held item components"), button ->
                HoldFishKeyBindings.printHeldItem(this.minecraft))
                .bounds(x, y + row * 6, 210, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), button -> onClose())
                .bounds(x, y + row * 7, 210, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 18, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
