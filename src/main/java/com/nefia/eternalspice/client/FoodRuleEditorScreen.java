package com.nefia.eternalspice.client;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.config.FoodRule;
import com.nefia.eternalspice.config.Rules;
import com.nefia.eternalspice.core.Nutrient;
import com.nefia.eternalspice.network.ClientState;
import com.nefia.eternalspice.network.EditFoodRulePayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Host-only editor for the real foods.toml rules. It searches configured item/tag/regex rules,
 * edits all eight levels, or appends a new item/tag rule. No main-hand item is needed.
 */
public final class FoodRuleEditorScreen extends Screen {
    private static final int WIDTH = 400;
    private static final int HEIGHT = 220;
    private static final int PAGE_SIZE = 6;
    private static final int INK = 0xFF2B2419;
    private static final int ACCENT = 0xFF6F2D1F;
    private static final int MUTED = 0xFF66533C;
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(
            EternalSpiceOfNefia.MOD_ID, "textures/gui/guide/book_background.png");

    private final Screen parent;
    private boolean editing;
    private FoodRule.Kind editKind;
    private String editExpression = "";
    private boolean editIsNew;
    private final int[] editLevels = new int[Nutrient.COUNT];
    private String query = "";
    private int page;
    private List<FoodRule> results = List.of();
    private EditBox searchBox;

    public FoodRuleEditorScreen(Screen parent) {
        super(Component.translatable("guide.eternal_spice_of_nefia.editor.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        rebuildList();
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private void rebuildList() {
        clearWidgets();
        editing = false;
        int left = left();
        int top = top();
        searchBox = new EditBox(font, left + 20, top + 38, 258, 18,
                Component.translatable("guide.eternal_spice_of_nefia.editor.search"));
        searchBox.setMaxLength(256);
        searchBox.setValue(query);
        searchBox.setHint(Component.translatable("guide.eternal_spice_of_nefia.editor.search_hint"));
        addRenderableWidget(searchBox);
        addRenderableWidget(new BookButton(left + 282, top + 37, 98, 20,
                Component.translatable("guide.eternal_spice_of_nefia.editor.search_button"), b -> applySearch()));
        addRenderableWidget(new BookButton(left + WIDTH - 72, top + 9, 56, 17,
                Component.translatable("guide.eternal_spice_of_nefia.editor.back"), b -> onClose()));
        refreshResults();
        int shown = Math.min(PAGE_SIZE, Math.max(0, results.size() - page * PAGE_SIZE));
        for (int i = 0; i < shown; i++) {
            FoodRule rule = results.get(page * PAGE_SIZE + i);
            addRenderableWidget(new BookButton(left + 20, top + 66 + i * 16, 360, 15,
                    Component.literal(ruleLabel(rule)), b -> openEdit(rule), true));
        }
        int totalPages = pageCount();
        if (results.size() > PAGE_SIZE) {
            BookButton previous = new BookButton(left + 20, top + 170, 24, 20,
                    Component.literal("←"), b -> {
                        if (page > 0) {
                            page--;
                            rebuildList();
                        }
                    });
            previous.active = page > 0;
            addRenderableWidget(previous);
            BookButton next = new BookButton(left + 47, top + 170, 24, 20,
                    Component.literal("→"), b -> {
                        if (page + 1 < pageCount()) {
                            page++;
                            rebuildList();
                        }
                    });
            next.active = page + 1 < totalPages;
            addRenderableWidget(next);
        }
        BookButton addItem = new BookButton(left + 150, top + 170, 106, 20,
                Component.translatable("guide.eternal_spice_of_nefia.editor.add_item"), b -> startNew(false));
        addItem.active = validItemQuery();
        addRenderableWidget(addItem);
        BookButton addTag = new BookButton(left + 260, top + 170, 106, 20,
                Component.translatable("guide.eternal_spice_of_nefia.editor.add_tag"), b -> startNew(true));
        addTag.active = validTagQuery();
        addRenderableWidget(addTag);
        setInitialFocus(searchBox);
    }

    private void applySearch() {
        query = searchBox == null ? "" : searchBox.getValue().trim();
        page = 0;
        rebuildList();
    }

    private void refreshResults() {
        Rules rules = ClientState.rulesOrNull();
        List<FoodRule> found = new ArrayList<>();
        if (rules != null) {
            String normalized = query.toLowerCase(Locale.ROOT);
            ItemStack filterStack = null;
            if (!query.isEmpty() && !query.startsWith("#") && query.contains(":")) {
                ResourceLocation id = ResourceLocation.tryParse(query);
                if (id != null) {
                    Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
                    if (item != null) filterStack = new ItemStack(item);
                }
            }
            for (FoodRule rule : rules.foodRules) {
                boolean matches;
                if (query.isEmpty()) {
                    matches = true;
                } else if (filterStack != null) {
                    matches = rule.matches(filterStack);
                } else {
                    String expression = (rule.kind() == FoodRule.Kind.TAG ? "#" : "") + rule.expression();
                    matches = expression.toLowerCase(Locale.ROOT).contains(normalized)
                            || rule.kind().name().toLowerCase(Locale.ROOT).contains(normalized);
                }
                if (matches) found.add(rule);
            }
        }
        results = found;
        page = Math.max(0, Math.min(page, pageCount() - 1));
    }

    private int pageCount() {
        return Math.max(1, (results.size() + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    private String ruleLabel(FoodRule rule) {
        String kind = kindName(rule.kind());
        String prefix = rule.kind() == FoodRule.Kind.TAG ? "#" : "";
        return "[" + kind + "] " + prefix + shortExpression(rule.expression());
    }

    private String kindName(FoodRule.Kind kind) {
        return Component.translatable("guide.eternal_spice_of_nefia.editor.kind." + kind.name().toLowerCase(Locale.ROOT))
                .getString();
    }

    private static String shortExpression(String expression) {
        return expression.startsWith(EternalSpiceOfNefia.MOD_ID + ":")
                ? expression.substring(EternalSpiceOfNefia.MOD_ID.length() + 1) : expression;
    }

    private boolean validItemQuery() {
        if (query.isEmpty() || query.startsWith("#") || !query.contains(":")) return false;
        ResourceLocation id = ResourceLocation.tryParse(query);
        return id != null && BuiltInRegistries.ITEM.getOptional(id).isPresent();
    }

    private boolean validTagQuery() {
        return query.startsWith("#") && ResourceLocation.tryParse(query.substring(1)) != null;
    }

    private void startNew(boolean tag) {
        String expression = tag ? query.substring(1) : query;
        if (ResourceLocation.tryParse(expression) == null) return;
        FoodRule.Kind kind = tag ? FoodRule.Kind.TAG : FoodRule.Kind.ITEM;
        Rules rules = ClientState.rulesOrNull();
        if (rules != null) {
            for (FoodRule rule : rules.foodRules) {
                if (rule.kind() == kind && rule.expression().equals(expression)) {
                    openEdit(rule);
                    return;
                }
            }
        }
        editing = true;
        editKind = kind;
        editExpression = expression;
        editIsNew = true;
        java.util.Arrays.fill(editLevels, 0);
        rebuildEdit();
    }

    private void openEdit(FoodRule rule) {
        editing = true;
        editKind = rule.kind();
        editExpression = rule.expression();
        editIsNew = false;
        for (Nutrient nutrient : Nutrient.ALL) {
            editLevels[nutrient.ordinal()] = rule.levels().get(nutrient);
        }
        rebuildEdit();
    }

    private void rebuildEdit() {
        clearWidgets();
        int left = left();
        int top = top();
        Rules rules = ClientState.rulesOrNull();
        int cap = rules == null ? 15 : rules.foodLevelCap;
        addRenderableWidget(new BookButton(left + WIDTH - 72, top + 9, 56, 17,
                Component.translatable("guide.eternal_spice_of_nefia.editor.list_back"), b -> {
                    editing = false;
                    rebuildList();
                }));
        for (Nutrient nutrient : Nutrient.ALL) {
            int index = nutrient.ordinal();
            int y = top + 52 + index * 16;
            BookButton minus = new BookButton(left + 206, y - 4, 20, 16, Component.literal("-"), b -> {
                editLevels[index] = Math.max(-cap, editLevels[index] - 1);
                rebuildEdit();
            });
            minus.active = editLevels[index] > -cap;
            addRenderableWidget(minus);
            BookButton plus = new BookButton(left + 232, y - 4, 20, 16, Component.literal("+"), b -> {
                editLevels[index] = Math.min(cap, editLevels[index] + 1);
                rebuildEdit();
            });
            plus.active = editLevels[index] < cap;
            addRenderableWidget(plus);
        }
        BookButton save = new BookButton(left + WIDTH - 100, top + 180, 84, 18,
                Component.translatable("guide.eternal_spice_of_nefia.editor.save"), b -> saveRule());
        save.active = Minecraft.getInstance().getSingleplayerServer() != null && rules != null;
        addRenderableWidget(save);
    }

    private void saveRule() {
        if (Minecraft.getInstance().getSingleplayerServer() == null || ClientState.rulesOrNull() == null) return;
        PacketDistributor.sendToServer(new EditFoodRulePayload(editKind.name(), editExpression,
                EditFoodRulePayload.encodeLevels(editLevels), true));
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        renderBackground(gg, mouseX, mouseY, partialTick);
        int left = left();
        int top = top();
        gg.blit(BACKGROUND, left, top, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
        gg.drawString(font, this.title, left + 20, top + 15, ACCENT, false);
        Rules rules = ClientState.rulesOrNull();
        if (!editing) {
                gg.drawString(font, Component.translatable("guide.eternal_spice_of_nefia.editor.hint"),
                    left + 20, top + 26, MUTED, false);
            if (rules == null) {
                gg.drawString(font, Component.translatable("guide.eternal_spice_of_nefia.waiting_for_server"),
                        left + 24, top + 72, ACCENT, false);
            } else if (results.isEmpty()) {
                gg.drawCenteredString(font, Component.translatable("guide.eternal_spice_of_nefia.editor.no_results"),
                        left + WIDTH / 2, top + 95, ACCENT);
            } else {
                Component info = Component.translatable("guide.eternal_spice_of_nefia.editor.page_info",
                        page + 1, pageCount());
                gg.drawString(font, info, left + 80, top + 176, MUTED, false);
            }
        } else {
            String expression = (editKind == FoodRule.Kind.TAG ? "#" : "") + editExpression;
            Component subtitle = Component.translatable("guide.eternal_spice_of_nefia.editor.editing",
                    kindName(editKind), expression, editIsNew
                            ? Component.translatable("guide.eternal_spice_of_nefia.editor.new_tag")
                            : Component.empty());
            gg.drawString(font, subtitle, left + 20, top + 31, INK, false);
            for (Nutrient nutrient : Nutrient.ALL) {
                int i = nutrient.ordinal();
                int y = top + 52 + i * 16;
                gg.drawString(font, Component.translatable(nutrient.translationKey())
                        .withStyle(ChatFormatting.BOLD), left + 30, y, ACCENT, false);
                gg.drawString(font, Component.literal("Lv" + editLevels[i]), left + 156, y, INK, false);
            }
            int cap = rules == null ? 15 : rules.foodLevelCap;
            gg.drawString(font, Component.translatable("guide.eternal_spice_of_nefia.editor.range", cap),
                    left + 20, top + 184, MUTED, false);
        }
        for (var renderable : this.renderables) {
            renderable.render(gg, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!editing && searchBox != null && searchBox.isFocused()
                && (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)) {
            applySearch();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final class BookButton extends Button {
        private final boolean leftAligned;

        private BookButton(int x, int y, int width, int height, Component message, OnPress onPress) {
            this(x, y, width, height, message, onPress, false);
        }

        private BookButton(int x, int y, int width, int height, Component message, OnPress onPress,
                           boolean leftAligned) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
            this.leftAligned = leftAligned;
        }

        @Override
        protected void renderWidget(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
            int background = !active ? 0xFF675845
                    : isHoveredOrFocused() ? 0xFF8B5A30 : 0xFF6A4025;
            gg.fill(getX(), getY(), getX() + width, getY() + height, background);
            gg.renderOutline(getX(), getY(), width, height, active ? 0xFFD9AE62 : 0xFF9A8870);
            int color = active ? 0xFFFFE8B5 : 0xFFC8B9A3;
            var font = Minecraft.getInstance().font;
            if (leftAligned) {
                int y = getY() + (height - 8) / 2;
                gg.drawString(font, getMessage().getString(), getX() + 4, y, color, false);
            } else {
                gg.drawCenteredString(font, getMessage(), getX() + width / 2,
                        getY() + (height - 8) / 2, color);
            }
        }
    }
}
