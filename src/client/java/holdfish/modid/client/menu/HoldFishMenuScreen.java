package holdfish.modid.client.menu;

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
        super(Component.translatable("holdfish.screen.menu"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 105;
        int y = Math.max(34, this.height / 2 - 60);
        int row = 24;
        addRenderableWidget(Button.builder(Component.translatable("holdfish.menu.settings"), button ->
                this.minecraft.gui.setScreen(HoldFishConfigScreen.create(this)))
                .bounds(x, y, 210, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("holdfish.menu.test_generator"), button ->
                this.minecraft.gui.setScreen(new HoldFishTestItemScreen(this)))
                .bounds(x, y + row, 210, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("holdfish.menu.copy_components"), button ->
                HoldFishKeyBindings.exportHeldItem(this.minecraft))
                .bounds(x, y + row * 2, 210, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("holdfish.menu.print_components"), button ->
                HoldFishKeyBindings.printHeldItem(this.minecraft))
                .bounds(x, y + row * 3, 210, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("holdfish.menu.close"), button -> onClose())
                .bounds(x, y + row * 4, 210, 20).build());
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
