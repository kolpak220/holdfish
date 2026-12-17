package holdfish.modid.client.menu;

import holdfish.modid.client.config.HoldFishConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Searchable registry browser for the animation item allow-list. */
public final class HoldFishItemPoolScreen extends Screen {
    private static final int PAGE_SIZE = 8;
    private final Screen parent;
    private final List<String> registryIds = BuiltInRegistries.ITEM.keySet().stream()
            .map(Object::toString).sorted().toList();
    private final List<Button> rows = new ArrayList<>();
    private EditBox search;
    private int page;
    private Button previous;
    private Button next;

    public HoldFishItemPoolScreen(Screen parent) {
        super(Component.literal("Animation item pool"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        search = new EditBox(this.font, center - 145, 42, 290, 20, Component.literal("Search item IDs"));
        search.setHint(Component.literal("Search item IDs, e.g. minecraft:cod"));
        search.setResponder(value -> {
            page = 0;
            refreshRows();
        });
        addRenderableWidget(search);

        for (int i = 0; i < PAGE_SIZE; i++) {
            final int row = i;
            Button button = Button.builder(Component.literal(""), pressed -> toggleRow(row))
                    .bounds(center - 145, 70 + i * 22, 290, 20).build();
            rows.add(addRenderableWidget(button));
        }

        previous = addRenderableWidget(Button.builder(Component.literal("Previous"), b -> {
            page = Math.max(0, page - 1);
            refreshRows();
        }).bounds(center - 145, 70 + PAGE_SIZE * 22, 90, 20).build());
        next = addRenderableWidget(Button.builder(Component.literal("Next"), b -> {
            page++;
            refreshRows();
        }).bounds(center + 55, 70 + PAGE_SIZE * 22, 90, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Reset pool: all fish"), b -> {
            HoldFishConfig.get().animationItemPool = "*";
            HoldFishConfig.get().animationItemPoolCustomized = false;
            HoldFishConfig.save();
            refreshRows();
        }).bounds(center - 145, 70 + PAGE_SIZE * 22 + 26, 140, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
                .bounds(center + 5, 70 + PAGE_SIZE * 22 + 26, 140, 20).build());
        refreshRows();
    }

    private List<String> filteredIds() {
        String query = search == null ? "" : search.getValue().trim().toLowerCase(java.util.Locale.ROOT);
        if (query.isEmpty()) return registryIds;
        return registryIds.stream().filter(id -> id.toLowerCase(java.util.Locale.ROOT).contains(query)).toList();
    }

    private void refreshRows() {
        List<String> filtered = filteredIds();
        int maxPage = Math.max(0, (filtered.size() - 1) / PAGE_SIZE);
        page = Math.min(page, maxPage);
        Set<String> selected = selectedIds();
        boolean allFish = HoldFishConfig.get().animationItemPool.equals("*");
        for (int i = 0; i < rows.size(); i++) {
            int index = page * PAGE_SIZE + i;
            Button button = rows.get(i);
            if (index >= filtered.size()) {
                button.setMessage(Component.literal("—"));
                button.active = false;
            } else {
                String id = filtered.get(index);
                button.setMessage(Component.literal((allFish ? "Set pool: " : (selected.contains(id) ? "−  " : "+  ")) + id));
                button.active = true;
            }
        }
        if (previous != null) previous.active = page > 0;
        if (next != null) next.active = (page + 1) * PAGE_SIZE < filtered.size();
    }

    private Set<String> selectedIds() {
        String value = HoldFishConfig.get().animationItemPool;
        Set<String> ids = new LinkedHashSet<>();
        if (value == null || value.equals("*")) return ids;
        for (String id : value.split("[,\\r\\n]+")) {
            if (!id.isBlank()) ids.add(id.trim());
        }
        return ids;
    }

    private void toggleRow(int row) {
        List<String> filtered = filteredIds();
        int index = page * PAGE_SIZE + row;
        if (index >= filtered.size()) return;
        String id = filtered.get(index);
        Set<String> selected = selectedIds();
        if (selected.contains(id)) selected.remove(id);
        else selected.add(id);
        HoldFishConfig.get().animationItemPool = String.join(",", selected);
        HoldFishConfig.get().animationItemPoolCustomized = true;
        HoldFishConfig.save();
        refreshRows();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        String pool = HoldFishConfig.get().animationItemPool;
        graphics.centeredText(this.font,
                Component.literal(pool.equals("*") ? "Current pool: all recognized fish" : "Current pool: " + selectedIds().size() + " item IDs"),
                this.width / 2, 30, 0xB0B0B0);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
