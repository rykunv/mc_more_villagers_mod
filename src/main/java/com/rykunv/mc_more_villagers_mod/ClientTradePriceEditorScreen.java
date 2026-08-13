package com.rykunv.mc_more_villagers_mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Client-only editor for the whole-number item lots used by future villager trades. */
public final class ClientTradePriceEditorScreen extends Screen {
    private final Screen parent;
    private final Map<ResourceLocation, McTradePrice> workingPrices = new LinkedHashMap<>();
    private PriceList list;
    private EditBox search;

    public ClientTradePriceEditorScreen(Screen parent) {
        super(Component.translatable("screen.mc_more_villagers_mod.trade_prices.title"));
        this.parent = parent;
        this.workingPrices.putAll(McTradePriceEditor.prices());
    }

    @Override
    protected void init() {
        search = addRenderableWidget(new EditBox(font, width / 2 - 155, 30, 310, 18,
                Component.translatable("screen.mc_more_villagers_mod.trade_prices.search")));
        search.setBordered(true);
        search.setHint(Component.translatable("screen.mc_more_villagers_mod.trade_prices.search"));
        list = addRenderableWidget(new PriceList());
        search.setResponder(list::setFilter);
        addRenderableWidget(Button.builder(Component.translatable("screen.mc_more_villagers_mod.trade_prices.save"), button -> saveAndClose())
                .bounds(width / 2 - 154, height - 28, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.mc_more_villagers_mod.trade_prices.cancel"), button -> onClose())
                .bounds(width / 2 + 4, height - 28, 150, 20).build());
    }

    private void saveAndClose() {
        list.commit();
        McTradePriceEditor.save(workingPrices);
        onClose();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderDirtBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 8, 0xFFFFFF);
        int listWidth = Math.min(620, width - 18);
        int listLeft = (width - listWidth) / 2;
        graphics.drawString(font, Component.translatable("screen.mc_more_villagers_mod.trade_prices.bundle"), listLeft + listWidth - 174, 52, 0xA0A0A0);
        graphics.drawString(font, Component.translatable("screen.mc_more_villagers_mod.trade_prices.price"), listLeft + listWidth - 104, 52, 0xA0A0A0);
        renderSearchIcon(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderSearchIcon(GuiGraphics graphics) {
        int x = search.getX() - 18;
        int y = search.getY();
        graphics.fill(x, y, x + 16, y + 18, 0xFF3A3A3A);
        graphics.fill(x + 1, y + 1, x + 15, y + 17, 0xFF101010);
        graphics.fill(x + 4, y + 4, x + 10, y + 10, 0xFFE0E0E0);
        graphics.fill(x + 5, y + 5, x + 9, y + 9, 0xFF101010);
        graphics.fill(x + 10, y + 10, x + 14, y + 12, 0xFFE0E0E0);
        graphics.fill(x + 12, y + 12, x + 14, y + 15, 0xFFE0E0E0);
    }

    private final class PriceList extends ContainerObjectSelectionList<PriceEntry> {
        PriceList() {
            super(Minecraft.getInstance(), ClientTradePriceEditorScreen.this.width, ClientTradePriceEditorScreen.this.height, 66, ClientTradePriceEditorScreen.this.height - 38, 26);
            setFilter("");
        }

        void setFilter(String query) {
            commit();
            List<PriceEntry> entries = workingPrices.entrySet().stream()
                    .sorted(Comparator.comparing(entry -> entry.getKey().toString()))
                    .filter(entry -> McTradePriceSearch.matches(entry.getKey(), net.minecraft.core.registries.BuiltInRegistries.ITEM.get(entry.getKey()).getDescription().getString(), query))
                    .map(entry -> new PriceEntry(entry.getKey(), entry.getValue()))
                    .toList();
            replaceEntries(entries);
            setScrollAmount(0);
        }

        void commit() {
            children().forEach(PriceEntry::commit);
        }

        @Override
        public int getRowWidth() {
            return Math.min(620, ClientTradePriceEditorScreen.this.width - 18);
        }

        @Override
        protected int getScrollbarPosition() {
            return getRowLeft() + getRowWidth() - 10;
        }
    }

    private final class PriceEntry extends ContainerObjectSelectionList.Entry<PriceEntry> {
        private final ResourceLocation itemId;
        private final Item item;
        private final EditBox bundle;
        private final EditBox emeralds;

        PriceEntry(ResourceLocation itemId, McTradePrice price) {
            this.itemId = itemId;
            this.item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(itemId);
            bundle = numberBox(price.bundleSize());
            emeralds = numberBox(price.emeraldPrice());
        }

        private EditBox numberBox(int value) {
            EditBox box = new EditBox(font, 0, 0, 62, 18, Component.empty());
            box.setValue(Integer.toString(value));
            box.setFilter(text -> text.isEmpty() || text.chars().allMatch(Character::isDigit));
            return box;
        }

        void commit() {
            McTradePrice current = workingPrices.get(itemId);
            int bundleValue = parse(bundle.getValue(), current.bundleSize());
            int priceValue = parse(emeralds.getValue(), current.emeraldPrice());
            bundleValue = Mth.clamp(bundleValue, 1, item.getMaxStackSize());
            priceValue = Math.max(1, priceValue);
            bundle.setValue(Integer.toString(bundleValue));
            emeralds.setValue(Integer.toString(priceValue));
            workingPrices.put(itemId, new McTradePrice(bundleValue, priceValue));
        }

        private int parse(String value, int fallback) {
            try { return Integer.parseInt(value); } catch (NumberFormatException ignored) { return fallback; }
        }

        @Override
        public List<? extends net.minecraft.client.gui.components.events.GuiEventListener> children() {
            return List.of(bundle, emeralds);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of(bundle, emeralds);
        }

        @Override
        public void render(GuiGraphics graphics, int index, int top, int left, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float partialTick) {
            McTradePrice storedPrice = workingPrices.get(itemId);
            int currentBundle = Mth.clamp(parse(bundle.getValue(), storedPrice.bundleSize()), 1, item.getMaxStackSize());
            int currentPrice = Math.max(1, parse(emeralds.getValue(), storedPrice.emeraldPrice()));
            int bundleX = left + entryWidth - 174;
            int emeraldX = left + entryWidth - 104;
            bundle.setX(bundleX); bundle.setY(top + 3);
            emeralds.setX(emeraldX); emeralds.setY(top + 3);
            graphics.renderItem(item.getDefaultInstance(), left + 4, top + 3);
            graphics.drawString(font, item.getDescription(), left + 28, top + 4, 0xFFFFFF);
            graphics.drawString(font, Component.literal(String.format("%.2f ", (double) currentPrice / currentBundle))
                    .append(Component.translatable("screen.mc_more_villagers_mod.trade_prices.each")), left + 28, top + 15, 0xA0A0A0);
            bundle.render(graphics, mouseX, mouseY, partialTick);
            emeralds.render(graphics, mouseX, mouseY, partialTick);
        }
    }
}
