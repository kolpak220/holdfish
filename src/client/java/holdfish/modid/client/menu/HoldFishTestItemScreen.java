package holdfish.modid.client.menu;

import holdfish.modid.client.input.HoldFishKeyBindings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.concurrent.ThreadLocalRandom;

/** Creates a CustomFishing-style test item through the server's normal /give command. */
public final class HoldFishTestItemScreen extends Screen {
    private final Screen parent;
    private EditBox fishId;
    private EditBox size;
    private EditBox price;
    private EditBox quality;

    public HoldFishTestItemScreen(Screen parent) {
        super(Component.translatable("holdfish.screen.test_generator"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 120;
        int y = Math.max(42, this.height / 2 - 85);

        fishId = new EditBox(this.font, x, y, 240, 20, Component.translatable("holdfish.test.fish_id"));
        fishId.setValue("pink_jellyfish_golden_star");
        fishId.setHint(Component.translatable("holdfish.test.fish_id_hint"));
        addRenderableWidget(fishId);

        size = new EditBox(this.font, x, y + 30, 115, 20, Component.translatable("holdfish.test.size"));
        size.setValue("7.0");
        size.setHint(Component.translatable("holdfish.test.size_hint"));
        addRenderableWidget(size);

        price = new EditBox(this.font, x + 125, y + 30, 115, 20, Component.translatable("holdfish.test.price"));
        price.setValue("6.0");
        price.setHint(Component.translatable("holdfish.test.price_hint"));
        addRenderableWidget(price);

        quality = new EditBox(this.font, x, y + 60, 240, 20, Component.translatable("holdfish.test.quality"));
        quality.setValue("Превосходного качества");
        quality.setHint(Component.translatable("holdfish.test.quality_hint"));
        addRenderableWidget(quality);

        addRenderableWidget(Button.builder(Component.translatable("holdfish.test.randomize"), b -> randomize())
                .bounds(x, y + 94, 240, 20).build());
        Button giveButton = addRenderableWidget(Button.builder(
                Component.translatable("holdfish.test.give"), b -> giveTestFish())
                .bounds(x, y + 120, 240, 20).build());
        giveButton.active = this.minecraft.player != null && this.minecraft.player.connection != null
                && this.minecraft.player.connection.getCommands().getRoot().getChild("give") != null;
        addRenderableWidget(Button.builder(Component.translatable("holdfish.menu.back"), b -> onClose())
                .bounds(x, y + 150, 240, 20).build());
    }

    private void randomize() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        String[] ids = {
                "pink_jellyfish_golden_star",
                "sardine_fish",
        };
        String[] qualities = {
                "Обычного качества",
                "Необычного качества",
                "Редкого качества",
                "Эпического качества",
                "Превосходного качества"
        };
        fishId.setValue(ids[random.nextInt(ids.length)]);
        size.setValue(String.format(java.util.Locale.ROOT, "%.1f", random.nextDouble(1.0, 15.1)));
        price.setValue(String.format(java.util.Locale.ROOT, "%.1f", random.nextDouble(1.0, 100.1)));
        quality.setValue(qualities[random.nextInt(qualities.length)]);
    }

    private void giveTestFish() {
        if (this.minecraft.player == null || this.minecraft.player.connection == null) {
            HoldFishKeyBindings.feedback(this.minecraft, Component.translatable("holdfish.message.join_world"));
            return;
        }
        if (this.minecraft.player.connection.getCommands().getRoot().getChild("give") == null) {
            HoldFishKeyBindings.feedback(this.minecraft, Component.translatable("holdfish.message.give_unavailable"));
            return;
        }

        String id = fishId.getValue().trim();
        if (!id.matches("[a-zA-Z0-9_.:-]{1,128}")) {
            HoldFishKeyBindings.feedback(this.minecraft, Component.translatable("holdfish.message.invalid_fish_id"));
            return;
        }

        Double sizeValue = parsePositive(size.getValue());
        Double priceValue = parsePositive(price.getValue());
        if (sizeValue == null || priceValue == null) {
            HoldFishKeyBindings.feedback(this.minecraft, Component.translatable("holdfish.message.invalid_size_price"));
            return;
        }

        String qualityValue = quality.getValue().trim().replace("\\", "").replace("\"", "").replace("'", "");
        if (qualityValue.length() > 64) qualityValue = qualityValue.substring(0, 64);
        String displayName = id + (qualityValue.isBlank() ? "" : " (" + qualityValue + ")");
        String escapedName = displayName.replace("\\", "\\\\").replace("\"", "\\\"");
        String command = "give @s minecraft:cod[minecraft:custom_data={CustomFishing:{id:\"" + id
                + "\",size:" + sizeValue + "f},Price:" + priceValue
                + "d},minecraft:custom_name='{\"text\":\"" + escapedName + "\"}'] 1";

        this.minecraft.player.connection.sendCommand(command);
        HoldFishKeyBindings.feedback(this.minecraft, Component.translatable("holdfish.message.test_item_sent"));
    }

    private static Double parsePositive(String value) {
        try {
            double parsed = Double.parseDouble(value.trim());
            return Double.isFinite(parsed) && parsed > 0.0 && parsed <= 100000.0 ? parsed : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        graphics.centeredText(this.font, Component.translatable("holdfish.test.permission_note"),
                this.width / 2, this.height / 2 + 105, 0xB0B0B0);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
