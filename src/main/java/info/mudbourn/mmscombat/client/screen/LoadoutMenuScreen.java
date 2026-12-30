package info.mudbourn.mmscombat.client.screen;

import info.mudbourn.mmscombat.loadout.ItemKind;
import info.mudbourn.mmscombat.loadout.Kit;
import info.mudbourn.mmscombat.loadout.SlotRule;
import info.mudbourn.mmscombat.loadout.SlotRules;
import info.mudbourn.mmscombat.net.LoadoutActionPayload;
import info.mudbourn.mmscombat.net.LoadoutActionPayload.Action;
import info.mudbourn.mmscombat.net.LoadoutMenuPayload;
import info.mudbourn.mmscombat.net.SlotRulePayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class LoadoutMenuScreen extends Screen {

    private static final int WIDTH = 290;
    private static final int HEIGHT = 226;
    private static final int CELL = 18;
    private static final int COLUMNS = 9;
    private static final int LIST_WIDTH = 118;
    private static final int LIST_ROW = 10;
    private static final int PREVIEW_ROWS = 5;
    private static final int KIND_COLUMNS = 8;
    private static final int NO_SLOT = -1;

    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFFA0A0A0;
    private static final int YELLOW = 0xFFFFFF55;
    private static final int PANEL = 0x80000000;
    private static final int HOVER = 0x40FFFFFF;
    private static final int LOCKED = 0x60FF5555;

    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
    private static final Identifier LOCK_SPRITE = Identifier.withDefaultNamespace("container/cartography_table/locked");

    private List<Kit> kits;
    private Component message = CommonComponents.EMPTY;
    private boolean showSlots;
    private String kitName = "";
    private boolean deleteArmed;
    private int slot = NO_SLOT;

    private Button save;
    private Button wear;
    private Button delete;
    private Button lock;
    private Button thisItem;
    private Button clear;

    private LoadoutMenuScreen(List<Kit> kits) {
        super(Component.translatable("mms_combat.loadout.title"));

        this.kits = kits;
    }

    public static void receive(Minecraft client, LoadoutMenuPayload payload) {
        if (payload.open()) {
            client.gui.setScreen(new LoadoutMenuScreen(payload.kits()));
            return;
        }

        if (client.gui.screen() instanceof LoadoutMenuScreen screen) {
            screen.kits = payload.kits();
            screen.message = payload.message().orElse(CommonComponents.EMPTY);
            screen.deleteArmed = false;
            screen.refresh();
        }
    }

    @Override
    protected void init() {
        Button kitsTab = addButton(
            "tab.kits",
            0,
            14,
            142,
            () -> show(false)
        );

        Button slotsTab = addButton(
            "tab.slots",
            148,
            14,
            142,
            () -> show(true)
        );

        kitsTab.active = showSlots;
        slotsTab.active = !showSlots;

        if (showSlots) {
            initSlots();
        } else {
            initKits();
        }

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
            .bounds(
                left(),
                top() + 206,
                290,
                20
            )
            .build());

        refresh();
    }

    private void initKits() {
        EditBox name = addRenderableWidget(new EditBox(
            font,
            left(),
            top() + 166,
            LIST_WIDTH,
            20,
            text("kit.name")
        ));

        name.setMaxLength(Kit.MAX_NAME);
        name.setHint(text("kit.name"));
        name.setValue(kitName);

        name.setResponder(value -> {
            kitName = value;
            deleteArmed = false;
            refresh();
        });

        save = addButton(
            "kit.save",
            128,
            166,
            52,
            () -> send(Action.SAVE)
        );

        save.setTooltip(Tooltip.create(text("kit.save.tooltip")));

        wear = addButton(
            "kit.wear",
            183,
            166,
            52,
            () -> send(Action.WEAR)
        );

        delete = addButton(
            "kit.delete",
            238,
            166,
            52,
            this::pressDelete
        );
    }

    private void initSlots() {
        lock = addButton(
            "slot.unlocked",
            0,
            166,
            94,
            () -> change(rule().withLocked(!rule().locked()))
        );

        lock.setTooltip(Tooltip.create(text("slot.lock.tooltip")));

        thisItem = addButton(
            "slot.this_item",
            98,
            166,
            94,
            () -> change(rule().withItem(BuiltInRegistries.ITEM.getKey(minecraft.player.getInventory().getItem(slot).getItem())))
        );

        thisItem.setTooltip(Tooltip.create(text("slot.this_item.tooltip")));

        clear = addButton(
            "slot.clear",
            196,
            166,
            94,
            () -> change(SlotRule.NONE)
        );
    }

    private Button addButton(String key, int x, int y, int buttonWidth, Runnable action) {
        return addRenderableWidget(Button.builder(text(key), button -> action.run())
            .bounds(
                left() + x,
                top() + y,
                buttonWidth,
                20
            )
            .build());
    }

    @Override
    public void tick() {
        super.tick();
        refresh();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.centeredText(
            font,
            title,
            width / 2,
            top(),
            WHITE
        );

        if (showSlots) {
            drawSlots(
                graphics,
                mouseX,
                mouseY
            );
        } else {
            drawKits(
                graphics,
                mouseX,
                mouseY
            );
        }

        drawMessage(
            graphics,
            mouseX,
            mouseY
        );
    }

    private void drawMessage(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        String full = message.getString();
        int y = top() + 192;

        if (font.width(full) <= WIDTH) {
            graphics.centeredText(
                font,
                message,
                width / 2,
                y,
                YELLOW
            );

            return;
        }

        graphics.text(
            font,
            font.plainSubstrByWidth(full, WIDTH - font.width("...")) + "...",
            left(),
            y,
            YELLOW
        );

        if (inside(mouseX, mouseY, left(), y, WIDTH, font.lineHeight)) {
            graphics.setTooltipForNextFrame(
                font,
                font.split(message, WIDTH),
                mouseX,
                mouseY
            );
        }
    }

    private void drawKits(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int listTop = top() + 40;

        graphics.fill(
            left(),
            listTop,
            left() + LIST_WIDTH,
            listTop + 122,
            PANEL
        );

        if (kits.isEmpty()) {
            graphics.text(
                font,
                text("kit.empty"),
                left() + 4,
                listTop + 2,
                GRAY
            );
        }

        for (int index = 0; index < kits.size(); index++) {
            String name = kits.get(index).name();
            int y = listTop + 1 + index * LIST_ROW;

            if (name.equals(kitName.strip()) || kitAt(mouseX, mouseY) == index) {
                graphics.fill(
                    left(),
                    y,
                    left() + LIST_WIDTH,
                    y + LIST_ROW,
                    HOVER
                );
            }

            graphics.text(
                font,
                font.plainSubstrByWidth(name, LIST_WIDTH - 8),
                left() + 4,
                y + 1,
                name.equals(kitName.strip()) ? YELLOW : WHITE
            );
        }

        selectedKit().ifPresent(kit -> drawPreview(
            graphics,
            kit,
            mouseX,
            mouseY
        ));
    }

    private void drawPreview(GuiGraphicsExtractor graphics, Kit kit, int mouseX, int mouseY) {
        int shown = Math.min(
            kit.entries().size(),
            PREVIEW_ROWS * COLUMNS
        );

        for (int index = 0; index < shown; index++) {
            ItemStack stack = kit.entries().get(index).stack();
            int x = left() + 128 + index % COLUMNS * CELL;
            int y = top() + 40 + index / COLUMNS * CELL;

            drawCell(
                graphics,
                stack,
                x,
                y
            );

            if (inside(mouseX, mouseY, x, y, CELL, CELL)) {
                graphics.setTooltipForNextFrame(
                    font,
                    stack,
                    mouseX,
                    mouseY
                );
            }
        }
    }

    private void drawSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        SlotRules rules = SlotRules.of(minecraft.player);

        for (int index = 0; index <= SlotRules.OFFHAND; index++) {
            if (SlotRules.isRuleSlot(index)) {
                drawRuleSlot(
                    graphics,
                    index,
                    rules.at(index),
                    mouseX,
                    mouseY
                );
            }
        }

        if (slot == NO_SLOT) {
            graphics.centeredText(
                font,
                text("slot.hint"),
                width / 2,
                top() + 142,
                GRAY
            );

            return;
        }

        for (ItemKind kind : ItemKind.values()) {
            int x = kindX(kind);
            int y = kindY(kind);

            drawCell(
                graphics,
                new ItemStack(kind.icon()),
                x,
                y
            );

            if (rule().kind().filter(kind::equals).isPresent()) {
                graphics.outline(
                    x,
                    y,
                    CELL,
                    CELL,
                    YELLOW
                );
            }

            if (inside(mouseX, mouseY, x, y, CELL, CELL)) {
                graphics.setTooltipForNextFrame(
                    Component.translatable(
                        "mms_combat.loadout.kind.pick",
                        kind.label()
                    ),
                    mouseX,
                    mouseY
                );
            }
        }
    }

    private void drawRuleSlot(GuiGraphicsExtractor graphics, int index, SlotRule rule, int mouseX, int mouseY) {
        ItemStack carried = minecraft.player.getInventory().getItem(index);
        ItemStack icon = icon(rule);
        int x = slotX(index);
        int y = slotY(index);

        drawCell(
            graphics,
            icon.isEmpty() ? carried : icon,
            x,
            y
        );

        if (rule.locked()) {
            graphics.fill(
                x + 1,
                y + 1,
                x + CELL - 1,
                y + CELL - 1,
                LOCKED
            );

            graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                LOCK_SPRITE,
                x + CELL - 7,
                y + 1,
                6,
                8
            );
        }

        if (index == slot || !icon.isEmpty()) {
            graphics.outline(
                x,
                y,
                CELL,
                CELL,
                index == slot ? WHITE : YELLOW
            );
        }

        if (inside(mouseX, mouseY, x, y, CELL, CELL)) {
            graphics.setComponentTooltipForNextFrame(
                font,
                describe(
                    rule,
                    carried
                ),
                mouseX,
                mouseY
            );
        }
    }

    private void drawCell(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        graphics.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            SLOT_SPRITE,
            x,
            y,
            CELL,
            CELL
        );

        graphics.item(
            stack,
            x + 1,
            y + 1
        );
    }

    private static List<Component> describe(SlotRule rule, ItemStack carried) {
        List<Component> lines = new ArrayList<>();

        if (!carried.isEmpty()) {
            lines.add(carried.getHoverName());
        }

        if (rule.item().isPresent()) {
            lines.add(Component.translatable(
                "mms_combat.loadout.slot.takes",
                icon(rule).getHoverName()
            ));
        } else if (rule.kind().isPresent()) {
            lines.add(Component.translatable(
                "mms_combat.loadout.slot.takes",
                rule.kind().get().label()
            ));
        } else if (!rule.locked()) {
            lines.add(text("slot.any"));
        }

        if (rule.locked()) {
            lines.add(text("slot.is_locked"));
        }

        return lines;
    }

    private static ItemStack icon(SlotRule rule) {
        if (rule.item().isPresent()) {
            return new ItemStack(BuiltInRegistries.ITEM.getValue(rule.item().get()));
        }

        return rule.kind()
            .map(kind -> new ItemStack(kind.icon()))
            .orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }

        return showSlots ? clickSlots(event) : clickKits(event);
    }

    private boolean clickKits(MouseButtonEvent event) {
        int index = kitAt(
            event.x(),
            event.y()
        );

        if (index == -1) {
            return false;
        }

        kitName = kits.get(index).name();
        deleteArmed = false;

        rebuildWidgets();

        return true;
    }

    private boolean clickSlots(MouseButtonEvent event) {
        for (int index = 0; index <= SlotRules.OFFHAND; index++) {
            if (SlotRules.isRuleSlot(index) && inside(event.x(), event.y(), slotX(index), slotY(index), CELL, CELL)) {
                slot = index;

                refresh();

                return true;
            }
        }

        if (slot == NO_SLOT) {
            return false;
        }

        for (ItemKind kind : ItemKind.values()) {
            if (inside(event.x(), event.y(), kindX(kind), kindY(kind), CELL, CELL)) {
                boolean chosen = rule().kind().filter(kind::equals).isPresent();

                change(rule().withKind(chosen ? Optional.empty() : Optional.of(kind)));

                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void show(boolean slots) {
        showSlots = slots;
        message = CommonComponents.EMPTY;
        deleteArmed = false;

        rebuildWidgets();
    }

    private void refresh() {
        if (showSlots) {
            boolean picked = slot != NO_SLOT;

            lock.active = picked && slot != SlotRules.OFFHAND;
            thisItem.active = picked && !minecraft.player.getInventory().getItem(slot).isEmpty();
            clear.active = picked && !rule().equals(SlotRule.NONE);

            lock.setMessage(text(rule().locked() ? "slot.locked" : "slot.unlocked"));

            return;
        }

        boolean known = selectedKit().isPresent();

        save.active = !kitName.isBlank();
        wear.active = known;
        delete.active = known;

        save.setMessage(text(known ? "kit.replace" : "kit.save"));
        delete.setMessage(text(deleteArmed ? "kit.delete.confirm" : "kit.delete"));
    }

    private void pressDelete() {
        if (deleteArmed) {
            send(Action.DELETE);
            return;
        }

        deleteArmed = true;

        refresh();
    }

    private void send(Action action) {
        ClientPlayNetworking.send(new LoadoutActionPayload(
            action,
            kitName.strip()
        ));
    }

    private void change(SlotRule rule) {
        ClientPlayNetworking.send(new SlotRulePayload(
            slot,
            rule
        ));
    }

    private SlotRule rule() {
        return SlotRules.of(minecraft.player).at(slot);
    }

    private Optional<Kit> selectedKit() {
        return kits.stream()
            .filter(kit -> kit.name().equals(kitName.strip()))
            .findFirst();
    }

    private int kitAt(double x, double y) {
        for (int index = 0; index < kits.size(); index++) {
            if (inside(x, y, left(), top() + 41 + index * LIST_ROW, LIST_WIDTH, LIST_ROW)) {
                return index;
            }
        }

        return -1;
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private int slotX(int index) {
        int gridLeft = left() + (WIDTH - COLUMNS * CELL) / 2;

        return index == SlotRules.OFFHAND ? gridLeft - CELL - 6 : gridLeft + index % COLUMNS * CELL;
    }

    private int slotY(int index) {
        boolean bottomRow = index < COLUMNS || index == SlotRules.OFFHAND;

        return top() + 40 + (bottomRow ? 3 * CELL + 4 : (index / COLUMNS - 1) * CELL);
    }

    private int kindX(ItemKind kind) {
        return left() + (WIDTH - KIND_COLUMNS * CELL) / 2 + kind.ordinal() % KIND_COLUMNS * CELL;
    }

    private int kindY(ItemKind kind) {
        return top() + 125 + kind.ordinal() / KIND_COLUMNS * CELL;
    }

    private static boolean inside(double x, double y, int left, int top, int width, int height) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }

    private static Component text(String key) {
        return Component.translatable("mms_combat.loadout." + key);
    }
}
