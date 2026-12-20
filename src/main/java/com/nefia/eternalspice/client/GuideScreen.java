package com.nefia.eternalspice.client;

import com.nefia.eternalspice.EternalSpiceOfNefia;
import com.nefia.eternalspice.config.Growth;
import com.nefia.eternalspice.config.Rules;
import com.nefia.eternalspice.core.FoodData;
import com.nefia.eternalspice.core.Nutrient;
import com.nefia.eternalspice.network.EditConfigPayload;
import com.nefia.eternalspice.network.ClientState;
import com.nefia.eternalspice.player.GourmetProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Server-data-driven medieval recipe book with a clickable contents page. */
public final class GuideScreen extends Screen {
    private static final int WIDTH = 400;
    private static final int HEIGHT = 220;
    private static final int PAGES = 7;
    private static final int INK = 0xFF2B2419;
    private static final int ACCENT = 0xFF6F2D1F;
    private static final int MUTED = 0xFF66533C;
    private static final int HOVER = 0xFF8B3A12;
    private static final ResourceLocation BACKGROUND = texture("book_background.png");
    private static final ResourceLocation ARROW_LEFT = texture("arrow_left.png");
    private static final ResourceLocation ARROW_RIGHT = texture("arrow_right.png");
    private static final ResourceLocation HOME = texture("home_curved.png");
    private static final ResourceLocation WAX_CLOSE = texture("wax_close.png");
    private static final ResourceLocation FEATHER = ResourceLocation.withDefaultNamespace("textures/item/feather.png");

    private int page;
    private GuideIconButton previous;
    private GuideIconButton next;
    private GuideIconButton home;
    private GuideIconButton close;
    private GuideTextButton elinButton;
    private GuideTextButton intuitiveButton;
    private GuideTextButton gourmetButton;
    private GuideIconButton capDown;
    private GuideIconButton capUp;
    private GuideTextButton foodEditorButton;
    private int forcedHoverEntry = -1;
    private final List<DirectoryEntry> directoryEntries = new ArrayList<>();
    private final List<DirectoryGroup> directoryGroups = new ArrayList<>();

    public GuideScreen() {
        super(Component.translatable("item.eternal_spice_of_nefia.eternal_spice"));
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(EternalSpiceOfNefia.MOD_ID, "textures/gui/guide/" + name);
    }

    @Override
    protected void init() {
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        previous = new GuideIconButton(left + 16, top + HEIGHT - 26, 20, 20, ARROW_LEFT,
                Component.translatable("guide.eternal_spice_of_nefia.previous"), b -> setPage(page - 1));
        next = new GuideIconButton(left + WIDTH - 36, top + HEIGHT - 26, 20, 20, ARROW_RIGHT,
                Component.translatable("guide.eternal_spice_of_nefia.next"), b -> setPage(page + 1));
        home = new GuideIconButton(left + 8, top + 8, 20, 20, HOME,
                Component.translatable("guide.eternal_spice_of_nefia.home"), b -> setPage(0));
        close = new GuideIconButton(left + WIDTH - 32, top + 5, 24, 24, WAX_CLOSE,
                Component.translatable("guide.eternal_spice_of_nefia.close"), b -> onClose());
        addRenderableWidget(home);
        addRenderableWidget(close);
        addRenderableWidget(previous);
        addRenderableWidget(next);
        int buttonX = left + 248;
        elinButton = new GuideTextButton(buttonX, top + 57, 124, 18, Component.empty(), b -> changeSetting(0));
        intuitiveButton = new GuideTextButton(buttonX, top + 79, 124, 18, Component.empty(), b -> changeSetting(1));
        gourmetButton = new GuideTextButton(buttonX, top + 101, 124, 18, Component.empty(), b -> changeSetting(2));
        capDown = new GuideIconButton(left + 282, top + 125, 20, 20, ARROW_LEFT,
                Component.translatable("guide.eternal_spice_of_nefia.settings.cap_down"), b -> changeCap(-1));
        capUp = new GuideIconButton(left + 316, top + 125, 20, 20, ARROW_RIGHT,
                Component.translatable("guide.eternal_spice_of_nefia.settings.cap_up"), b -> changeCap(1));
        addRenderableWidget(elinButton);
        addRenderableWidget(intuitiveButton);
        addRenderableWidget(gourmetButton);
        addRenderableWidget(capDown);
        addRenderableWidget(capUp);
        foodEditorButton = new GuideTextButton(left + 248, top + 171, 124, 18,
                Component.translatable("guide.eternal_spice_of_nefia.settings.edit_foods"),
                b -> Minecraft.getInstance().setScreen(new FoodRuleEditorScreen(this)));
        addRenderableWidget(foodEditorButton);
        layoutDirectory(left, top);
        refreshButtons();
    }

    private void layoutDirectory(int left, int top) {
        directoryGroups.clear();
        directoryEntries.clear();
        int entryX = left + 46;
        int y = top + 55;

        directoryGroups.add(new DirectoryGroup(Component.translatable("guide.eternal_spice_of_nefia.directory.group.nurture"),
                left + 28, y));
        y += 14;
        directoryEntries.add(new DirectoryEntry(Component.translatable("guide.eternal_spice_of_nefia.page.progress"),
                1, entryX, y));
        y += 13;
        directoryEntries.add(new DirectoryEntry(Component.translatable("guide.eternal_spice_of_nefia.page.values"),
                2, entryX, y));
        y += 13;
        directoryEntries.add(new DirectoryEntry(Component.translatable("guide.eternal_spice_of_nefia.page.growth_first"),
                3, entryX, y));
        y += 13;
        directoryEntries.add(new DirectoryEntry(Component.translatable("guide.eternal_spice_of_nefia.page.growth_second"),
                4, entryX, y));
        y += 16;

        directoryGroups.add(new DirectoryGroup(Component.translatable("guide.eternal_spice_of_nefia.directory.group.growth"),
                left + 28, y));
        y += 14;
        directoryEntries.add(new DirectoryEntry(Component.translatable("guide.eternal_spice_of_nefia.page.gourmet"),
                5, entryX, y));
        y += 16;
        directoryGroups.add(new DirectoryGroup(Component.translatable("guide.eternal_spice_of_nefia.directory.group.other"),
                left + 28, y));
        y += 14;
        directoryEntries.add(new DirectoryEntry(Component.translatable("guide.eternal_spice_of_nefia.page.settings"),
                6, entryX, y));
    }

    private void setPage(int target) {
        page = Math.max(0, Math.min(PAGES - 1, target));
        refreshButtons();
    }

    private void refreshButtons() {
        if (previous != null) previous.active = page > 0;
        if (next != null) next.active = page < PAGES - 1;
        if (home != null) home.active = page != 0;
        Rules rules = ClientState.rulesOrNull();
        boolean settingsVisible = page == 6 && rules != null;
        boolean canEdit = settingsVisible && isLocalHost();
        if (elinButton != null) {
            elinButton.visible = settingsVisible;
            intuitiveButton.visible = settingsVisible;
            gourmetButton.visible = settingsVisible;
            capDown.visible = settingsVisible;
            capUp.visible = settingsVisible;
            foodEditorButton.visible = settingsVisible;
            elinButton.active = canEdit;
            intuitiveButton.active = canEdit;
            gourmetButton.active = canEdit;
            capDown.active = canEdit && rules != null && rules.foodLevelCap > 1;
            capUp.active = canEdit && rules != null && rules.foodLevelCap < FoodData.MAX_LEVEL;
            foodEditorButton.active = canEdit;
            if (rules != null) {
                elinButton.setMessage(Component.translatable(rules.elinDescription
                        ? "guide.eternal_spice_of_nefia.settings.on" : "guide.eternal_spice_of_nefia.settings.off"));
                intuitiveButton.setMessage(Component.translatable(rules.showIntuitiveDescription
                        ? "guide.eternal_spice_of_nefia.settings.on" : "guide.eternal_spice_of_nefia.settings.off"));
                gourmetButton.setMessage(Component.translatable(rules.gourmetSystem
                        ? "guide.eternal_spice_of_nefia.settings.on" : "guide.eternal_spice_of_nefia.settings.off"));
            }
        }
    }

    private static boolean isLocalHost() {
        return Minecraft.getInstance().getSingleplayerServer() != null;
    }

    private void changeSetting(int which) {
        Rules rules = ClientState.rulesOrNull();
        if (rules == null || !isLocalHost()) return;
        boolean elin = rules.elinDescription;
        boolean intuitive = rules.showIntuitiveDescription;
        boolean gourmet = rules.gourmetSystem;
        switch (which) {
            case 0 -> elin = !elin;
            case 1 -> intuitive = !intuitive;
            case 2 -> gourmet = !gourmet;
            default -> {
            }
        }
        PacketDistributor.sendToServer(EditConfigPayload.of(rules.foodLevelCap, elin, intuitive, gourmet));
    }

    private void changeCap(int delta) {
        Rules rules = ClientState.rulesOrNull();
        if (rules == null || !isLocalHost()) return;
        int cap = Math.max(1, Math.min(FoodData.MAX_LEVEL, rules.foodLevelCap + delta));
        if (cap == rules.foodLevelCap) return;
        PacketDistributor.sendToServer(EditConfigPayload.of(cap, rules.elinDescription,
                rules.showIntuitiveDescription, rules.gourmetSystem));
    }

    /** Only used by the opt-in client UI self-check; has no effect during normal play. */
    public void setPageForSelfCheck(int page) {
        setPage(page);
    }

    /** Pins one directory row in its hover state so screenshots can verify the feather affordance. */
    public void setForcedHoverEntryForSelfCheck(int index) {
        this.forcedHoverEntry = index;
    }

    /** Opt-in UI check hook: send one real host-only settings edit through the server. */
    public void toggleIntuitiveForSelfCheck() {
        changeSetting(1);
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        renderBackground(gg, mouseX, mouseY, partialTick);
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        gg.blit(BACKGROUND, left, top, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);

        Component title = switch (page) {
            case 0 -> Component.translatable("guide.eternal_spice_of_nefia.page.directory");
            case 1 -> Component.translatable("guide.eternal_spice_of_nefia.page.progress");
            case 2 -> Component.translatable("guide.eternal_spice_of_nefia.page.values");
            case 3 -> Component.translatable("guide.eternal_spice_of_nefia.page.growth_first");
            case 4 -> Component.translatable("guide.eternal_spice_of_nefia.page.growth_second");
            case 5 -> Component.translatable("guide.eternal_spice_of_nefia.page.gourmet");
            default -> Component.translatable("guide.eternal_spice_of_nefia.page.settings");
        };
        gg.drawString(font, this.title, left + 32, top + 16, ACCENT, false);
        gg.drawString(font, title, left + WIDTH - 34 - font.width(title), top + 20, INK, false);

        int x = left + 18;
        int y = top + 36;
        int width = WIDTH - 36;
        Rules rules = ClientState.rulesOrNull();
        refreshButtons();
        if (page == 0) {
            renderDirectory(gg, mouseX, mouseY, left, top);
        } else if (rules == null) {
            drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.waiting_for_server"), x, y, width, ACCENT);
        } else {
            switch (page) {
                case 1 -> renderProgress(gg, rules, x, y, width);
                case 2 -> renderValues(gg, rules, x, y, width);
                case 3 -> renderGrowth(gg, rules, x, y, width, 0, 4);
                case 4 -> renderGrowth(gg, rules, x, y, width, 4, 8);
                case 5 -> renderGourmet(gg, rules, x, y, width);
                case 6 -> renderSettings(gg, rules, x, y, width, left);
                default -> {
                }
            }
        }

        Component indicator = Component.translatable("guide.eternal_spice_of_nefia.page_indicator", page + 1, PAGES);
        gg.drawCenteredString(font, indicator, left + WIDTH / 2, top + HEIGHT - 25, MUTED);

        // Screen.render would call renderBackground a second time, and the menu blur would
        // blur the guide text drawn above. Draw the widget buttons directly after our text.
        for (var renderable : this.renderables) {
            renderable.render(gg, mouseX, mouseY, partialTick);
        }
    }

    private void renderDirectory(GuiGraphics gg, int mouseX, int mouseY, int left, int top) {
        Component hint = Component.translatable("guide.eternal_spice_of_nefia.directory.hint");
        gg.drawString(font, hint, left + 28, top + 37, MUTED, false);
        for (DirectoryGroup group : directoryGroups) {
            Component heading = group.label().copy().withStyle(ChatFormatting.BOLD);
            gg.drawString(font, heading, group.x(), group.y(), ACCENT, false);
            gg.fill(group.x() + font.width(group.label()) + 5, group.y() + 4,
                    left + WIDTH - 28, group.y() + 5, 0x6676542E);
        }
        for (int i = 0; i < directoryEntries.size(); i++) {
            DirectoryEntry entry = directoryEntries.get(i);
            boolean hovered = i == forcedHoverEntry || isDirectoryEntryHovered(entry, mouseX, mouseY);
            if (hovered) {
                gg.blit(FEATHER, entry.x() - 17, entry.y() - 3, 0, 0, 12, 12, 16, 16);
            }
            gg.drawString(font, entry.label(), entry.x(), entry.y(), hovered ? HOVER : INK, false);
        }
    }

    private boolean isDirectoryEntryHovered(DirectoryEntry entry, double mouseX, double mouseY) {
        return mouseX >= entry.x() - 18 && mouseX <= entry.x() + font.width(entry.label()) + 4
                && mouseY >= entry.y() - 3 && mouseY <= entry.y() + 11;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (page == 0 && button == 0) {
            for (DirectoryEntry entry : directoryEntries) {
                if (isDirectoryEntryHovered(entry, mouseX, mouseY)) {
                    setPage(entry.target());
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_LEFT && page > 0) {
            setPage(page - 1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT && page < PAGES - 1) {
            setPage(page + 1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void renderProgress(GuiGraphics gg, Rules rules, int x, int y, int width) {
        long[] points = ClientState.points();
        int nameWidth = 0;
        int levelWidth = 0;
        int fractionWidth = 0;
        for (Nutrient nutrient : Nutrient.ALL) {
            Growth growth = rules.growth(nutrient);
            nameWidth = Math.max(nameWidth, font.width(Component.translatable(nutrient.translationKey())));
            levelWidth = Math.max(levelWidth, font.width(Component.translatable(
                    "guide.eternal_spice_of_nefia.level_progress", growth.maxLevel, growth.maxLevel)));
            fractionWidth = Math.max(fractionWidth,
                    font.width(Component.literal(growth.pointsPerLevel + " / " + growth.pointsPerLevel)));
            fractionWidth = Math.max(fractionWidth,
                    font.width(Component.translatable("guide.eternal_spice_of_nefia.maxed_short")));
        }
        int nameCol = x;
        int levelCol = nameCol + nameWidth + 8;
        int progressLabelCol = levelCol + levelWidth + 16;
        int progressLabelWidth = font.width(Component.translatable("guide.eternal_spice_of_nefia.progress_label"));
        int progressValueCol = progressLabelCol + progressLabelWidth + 4;
        int totalLabelCol = progressValueCol + fractionWidth + 14;
        int totalLabelWidth = font.width(Component.translatable("guide.eternal_spice_of_nefia.total_label"));
        int totalValueCol = totalLabelCol + totalLabelWidth + 4;

        for (Nutrient nutrient : Nutrient.ALL) {
            Growth growth = rules.growth(nutrient);
            long total = points[nutrient.ordinal()];
            int level = growth.levelFor(total);
            Component name = Component.translatable(nutrient.translationKey()).withStyle(ChatFormatting.BOLD);
            gg.drawString(font, name, nameCol, y, ACCENT, false);
            Component levelText = Component.translatable("guide.eternal_spice_of_nefia.level_progress",
                    level, growth.maxLevel);
            gg.drawString(font, levelText, levelCol, y, INK, false);
            gg.drawString(font, Component.translatable("guide.eternal_spice_of_nefia.progress_label"),
                    progressLabelCol, y, MUTED, false);
            Component progressText;
            int progressColor;
            if (level >= growth.maxLevel) {
                progressText = Component.translatable("guide.eternal_spice_of_nefia.maxed_short");
                progressColor = progressColor(1.0D);
            } else {
                long current = growth.pointsIntoLevel(total);
                progressText = Component.literal(current + " / " + growth.pointsPerLevel);
                progressColor = progressColor((double) current / Math.max(1, growth.pointsPerLevel));
            }
            gg.drawString(font, progressText, progressValueCol, y, progressColor, false);
            gg.drawString(font, Component.translatable("guide.eternal_spice_of_nefia.total_label"),
                    totalLabelCol, y, MUTED, false);
            gg.drawString(font, Component.literal(Long.toString(total)), totalValueCol, y, INK, false);
            y += 16;
        }
        drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.progress_note"),
                x, y + 7, width, MUTED);
    }

    private void renderValues(GuiGraphics gg, Rules rules, int x, int y, int width) {
        y = drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.values.simple_level"),
                x, y, width, ACCENT);
        y += 4;
        y = drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.values.simple_hunger"),
                x, y, width, INK);
        y += 4;
        drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.values.simple_combine"),
                x, y, width, MUTED);
    }

    private void renderGrowth(GuiGraphics gg, Rules rules, int x, int y, int width, int from, int to) {
        for (int i = from; i < to; i++) {
            Nutrient nutrient = Nutrient.ALL[i];
            Growth growth = rules.growth(nutrient);
            gg.drawString(font, Component.translatable(nutrient.translationKey()).withStyle(ChatFormatting.BOLD),
                    x, y, ACCENT, false);
            MutableComponent bonuses = Component.empty();
            boolean first = true;
            for (Map.Entry<String, Double> entry : growth.bonuses.entrySet()) {
                if (!first) bonuses.append(Component.literal("；"));
                bonuses.append(bonusComponent(entry.getKey(), entry.getValue()));
                first = false;
            }
            if (first) bonuses.append(Component.translatable("guide.eternal_spice_of_nefia.no_bonus"));
            y = drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.growth_summary",
                    growth.maxLevel, growth.pointsPerLevel, bonuses), x + 12, y + 11, width - 12, INK);
            y += 8;
        }
    }

    private static Component bonusComponent(String key, double value) {
        String number = Rules.format(value);
        String translation = "bonus.eternal_spice_of_nefia." + key;
        return Component.translatableWithFallback(translation, key + " " + number, number);
    }

    private void renderGourmet(GuiGraphics gg, Rules rules, int x, int y, int width) {
        int eaten = ClientState.gourmetCount();
        y = drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.gourmet.rank",
                Component.translatable(GourmetProgress.rankKey(eaten))), x, y, width, ACCENT);
        y += 2;
        y = drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.gourmet.count", eaten),
                x, y, width, INK);
        int next = GourmetProgress.nextThreshold(eaten);
        if (next < 0) {
            y = drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.gourmet.max"),
                    x, y, width, INK);
        } else {
            y = drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.gourmet.next", next),
                    x, y, width, INK);
        }
        if (rules.gourmetSystem) {
            int visible = GourmetProgress.visibleTraits(eaten);
            if (visible >= Nutrient.COUNT) {
                y = drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.gourmet.all"),
                        x, y, width, INK);
            } else {
                y = drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.gourmet.visible", visible),
                        x, y, width, INK);
            }
        } else {
            y = drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.gourmet.all"),
                    x, y, width, INK);
        }
        y += 10;
        drawWrapped(gg, Component.translatable(rules.gourmetSystem
                        ? "guide.eternal_spice_of_nefia.gourmet.enabled_hint"
                        : "guide.eternal_spice_of_nefia.gourmet.disabled"),
                x, y, width, rules.gourmetSystem ? MUTED : ACCENT);
    }

    private void renderSettings(GuiGraphics gg, Rules rules, int x, int y, int width, int left) {
        boolean host = isLocalHost();
        int firstRow = y + 26;
        y = drawWrapped(gg, Component.translatable(host
                        ? "guide.eternal_spice_of_nefia.settings.host_note"
                        : "guide.eternal_spice_of_nefia.settings.remote_note"),
                x, y, width, host ? MUTED : ACCENT);
        int labelX = x + 12;
        gg.drawString(font, Component.translatable("guide.eternal_spice_of_nefia.settings.elin"),
                labelX, firstRow, INK, false);
        gg.drawString(font, Component.translatable("guide.eternal_spice_of_nefia.settings.intuitive"),
                labelX, firstRow + 22, INK, false);
        gg.drawString(font, Component.translatable("guide.eternal_spice_of_nefia.settings.gourmet"),
                labelX, firstRow + 44, INK, false);
        int capY = firstRow + 70;
        gg.drawString(font, Component.translatable("guide.eternal_spice_of_nefia.settings.cap"),
                labelX, capY, INK, false);
        gg.drawString(font, Component.literal("Lv" + rules.foodLevelCap), x + 232, capY, INK, false);
        drawWrapped(gg, Component.translatable("guide.eternal_spice_of_nefia.settings.footer"),
                labelX, capY + 26, width - 12, MUTED);
    }

    private static int progressColor(double progress) {
        double t = Math.max(0.0D, Math.min(1.0D, progress));
        int start = 0xB23A2E;
        int middle = 0xB58A24;
        int end = 0x2E7D32;
        int from;
        int to;
        double local;
        if (t < 0.5D) {
            from = start;
            to = middle;
            local = t / 0.5D;
        } else {
            from = middle;
            to = end;
            local = (t - 0.5D) / 0.5D;
        }
        int red = (int) Math.round(((from >> 16) & 0xFF) * (1.0D - local) + ((to >> 16) & 0xFF) * local);
        int green = (int) Math.round(((from >> 8) & 0xFF) * (1.0D - local) + ((to >> 8) & 0xFF) * local);
        int blue = (int) Math.round((from & 0xFF) * (1.0D - local) + (to & 0xFF) * local);
        return 0xFF000000 | (red << 16) | (green << 8) | blue;
    }

    private int drawWrapped(GuiGraphics gg, Component text, int x, int y, int width, int color) {
        List<FormattedCharSequence> lines = font.split(text, width);
        for (FormattedCharSequence line : lines) {
            gg.drawString(font, line, x, y, color, false);
            y += 10;
        }
        return y;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record DirectoryGroup(Component label, int x, int y) {
    }

    private record DirectoryEntry(Component label, int target, int x, int y) {
    }

    private static final class GuideIconButton extends Button {
        private final ResourceLocation texture;

        private GuideIconButton(int x, int y, int width, int height, ResourceLocation texture,
                                Component narration, OnPress onPress) {
            super(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
            this.texture = texture;
        }

        @Override
        protected void renderWidget(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
            gg.blit(texture, getX(), getY(), 0, 0, width, height, width, height);
            if (isHoveredOrFocused() && active) {
                gg.renderOutline(getX(), getY(), width, height, 0xFFFFE2A1);
            }
            if (!active) {
                gg.fill(getX(), getY(), getX() + width, getY() + height, 0x880E0906);
            }
        }
    }

    private static final class GuideTextButton extends Button {
        private GuideTextButton(int x, int y, int width, int height, Component narration, OnPress onPress) {
            super(x, y, width, height, narration, onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
            int background = !active ? 0xFF675845
                    : isHoveredOrFocused() ? 0xFF8B5A30 : 0xFF6A4025;
            gg.fill(getX(), getY(), getX() + width, getY() + height, background);
            gg.renderOutline(getX(), getY(), width, height, active ? 0xFFD9AE62 : 0xFF9A8870);
            gg.drawCenteredString(Minecraft.getInstance().font, getMessage(),
                    getX() + width / 2, getY() + (height - 8) / 2, active ? 0xFFFFE8B5 : 0xFFC8B9A3);
        }
    }
}
