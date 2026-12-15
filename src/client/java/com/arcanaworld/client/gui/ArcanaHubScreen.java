package com.arcanaworld.client.gui;

import com.arcanaworld.client.ArcanaClientState;
import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.MagicSchool;
import com.arcanaworld.skill.MagicSchoolRegistry;
import com.arcanaworld.skill.SkillLoadout;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.skill.SkillTuning;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Unified Arcana Hub Screen redesigned to follow the visual design system in
 * assets/ref/library.png ("ARCANA WORLD — SKILL LIBRARY") while providing a
 * complete, server-synchronized Cultivation interface in Tab 1.
 */
public class ArcanaHubScreen extends Screen {
    public enum Tab {
        CULTIVATION,
        SKILLS
    }

    private static final int PANEL_TOP = 10;
    private static final int PANEL_BOTTOM_MARGIN = 12;
    private static final int HEADER_HEIGHT = 28;
    private static final int FOOTER_HEIGHT = 20;
    private static final int COLUMN_GAP = 6;
    private static final int SCHOOL_ROW_HEIGHT = 26;
    private static final int SKILL_ROW_HEIGHT = 26;
    private static final int HORIZONTAL_SLOT_SIZE = 28;
    private static final int HORIZONTAL_SLOT_GAP = 6;

    private static final String[] REALMS = {
            "Foundation", "Qi Condensation", "Core Formation", "Nascent Soul",
            "Soul Transformation", "Void Refinement", "Tribulation", "Ascendant"
    };

    private static final String[] REALM_SUBTITLES = {
            "Mortal Vessel Awakening",
            "Refining Ambient Spiritual Qi",
            "Condensing the Golden Arcane Core",
            "Birthing the Immortal Nascent Aspect",
            "Harmonizing Spirit with Primordial Law",
            "Stepping Across the Spatial Void",
            "Withstanding Heavenly Flame Tribulation",
            "Supreme Arcana Sovereign"
    };

    // Preserved UI state across tab switches and screen reopenings
    private static MagicSchool lastSelectedSchool = MagicSchoolRegistry.FIRE;
    private static ArcanaSkill lastSelectedSkill = SkillRegistry.FIRE_BOLT;
    private static int lastSelectedSlot = 0;
    private static String lastSearchQuery = "";
    private static String lastRarityFilter = "all";
    private static String lastCategoryFilter = "all";

    private Tab activeTab;
    private MagicSchool selectedSchool = lastSelectedSchool;
    private ArcanaSkill selectedSkill = lastSelectedSkill;
    private int selectedSlot = lastSelectedSlot;
    private int schoolScroll;
    private int skillScroll;
    private String searchQuery = lastSearchQuery;
    private String rarityFilter = lastRarityFilter;
    private String categoryFilter = lastCategoryFilter;
    private TextFieldWidget searchField;
    private ButtonWidget meditateBtn;
    private ButtonWidget breakthroughBtn;
    private Text status = Text.translatable("screen.arcanaworld.instruction");

    public ArcanaHubScreen(Tab initialTab) {
        super(Text.translatable(initialTab == Tab.CULTIVATION
                ? "screen.arcanaworld.cultivation"
                : "screen.arcanaworld.skills"));
        this.activeTab = initialTab != null ? initialTab : Tab.SKILLS;
    }

    public Tab activeTab() {
        return activeTab;
    }

    public void switchTab(Tab newTab) {
        if (newTab == null || this.activeTab == newTab) {
            return;
        }
        saveTransientUiState();
        this.activeTab = newTab;
        this.clearAndInit();
    }

    private void saveTransientUiState() {
        lastSelectedSchool = selectedSchool;
        lastSelectedSkill = selectedSkill;
        lastSelectedSlot = selectedSlot;
        lastSearchQuery = searchQuery;
        lastRarityFilter = rarityFilter;
        lastCategoryFilter = categoryFilter;
    }

    @Override
    protected void init() {
        int panelWidth = panelWidth();
        int left = panelLeft(panelWidth);
        int headerY = PANEL_TOP + 5;

        // Top Navigation Tabs positioned in the right-center of the header bar
        int tabWidth = 78;
        int tabsRightEdge = left + panelWidth - 28;
        int skillsTabX = tabsRightEdge - tabWidth;
        int cultTabX = skillsTabX - tabWidth - 4;

        ButtonWidget cultTabBtn = ButtonWidget.builder(
                Text.translatable("screen.arcanaworld.tab_cultivation"),
                button -> switchTab(Tab.CULTIVATION)
        ).dimensions(cultTabX, headerY, tabWidth, 18).build();
        cultTabBtn.active = activeTab != Tab.CULTIVATION;
        this.addDrawableChild(cultTabBtn);

        ButtonWidget skillsTabBtn = ButtonWidget.builder(
                Text.translatable("screen.arcanaworld.tab_skills"),
                button -> switchTab(Tab.SKILLS)
        ).dimensions(skillsTabX, headerY, tabWidth, 18).build();
        skillsTabBtn.active = activeTab != Tab.SKILLS;
        this.addDrawableChild(skillsTabBtn);

        // Square [X] close button in top-right header matching ref/library.png
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("X"),
                button -> this.close()
        ).dimensions(left + panelWidth - 22, headerY, 18, 18).build());

        if (activeTab == Tab.CULTIVATION) {
            initCultivationTab(left, panelWidth);
        } else {
            initSkillsTab(left, panelWidth);
        }
    }

    private void initCultivationTab(int left, int panelWidth) {
        int top = contentTop();
        int rightColX = left + 168;
        int btnY = top + 102;

        meditateBtn = ButtonWidget.builder(
                Text.translatable("screen.arcanaworld.meditate"),
                button -> {
                    ArcanaClientState.get().requestMeditate();
                    status = Text.translatable("message.arcanaworld.meditate_success");
                }
        ).dimensions(rightColX, btnY, 128, 20).build();
        this.addDrawableChild(meditateBtn);

        breakthroughBtn = ButtonWidget.builder(
                Text.translatable("screen.arcanaworld.breakthrough"),
                button -> {
                    ArcanaClientState.get().requestBreakthrough();
                    status = Text.translatable("message.arcanaworld.breakthrough_attempt");
                }
        ).dimensions(rightColX + 134, btnY, 128, 20).build();
        this.addDrawableChild(breakthroughBtn);
    }

    private void initSkillsTab(int left, int panelWidth) {
        int schoolW = schoolColumnWidth(panelWidth);
        int detailW = detailColumnWidth(panelWidth);
        int skillX = left + 6 + schoolW + COLUMN_GAP;
        int skillW = skillColumnWidth(panelWidth);
        int controlsTop = contentTop() + 20;

        searchField = new TextFieldWidget(
                this.textRenderer,
                skillX + 5,
                controlsTop,
                Math.max(60, skillW - 10),
                16,
                Text.translatable("screen.arcanaworld.search")
        );
        searchField.setMaxLength(64);
        searchField.setPlaceholder(Text.translatable("screen.arcanaworld.search"));
        searchField.setText(searchQuery);
        searchField.setChangedListener(value -> {
            searchQuery = value;
            lastSearchQuery = value;
            skillScroll = 0;
        });
        this.addDrawableChild(searchField);

        int filterWidth = Math.max(36, (skillW - 14) / 2);
        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("screen.arcanaworld.filter_rarity", filterLabel(rarityFilter)),
                button -> cycleRarityFilter()
        ).dimensions(skillX + 5, controlsTop + 19, filterWidth, 16).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("screen.arcanaworld.filter_category", filterLabel(categoryFilter)),
                button -> cycleCategoryFilter()
        ).dimensions(skillX + 5 + filterWidth + 4, controlsTop + 19, filterWidth, 16).build());

        int detailX = left + panelWidth - 6 - detailW;
        int loadoutCardBottom = contentBottom();
        int btnY = loadoutCardBottom - 24;
        int btnW = (detailW - 14) / 2;

        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("screen.arcanaworld.assign"),
                button -> assignSelected()
        ).dimensions(detailX + 5, btnY, btnW, 18).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("screen.arcanaworld.clear"),
                button -> clearSelected()
        ).dimensions(detailX + 5 + btnW + 4, btnY, btnW, 18).build());
    }

    private int panelWidth() {
        return Math.min(720, Math.max(416, this.width - 12));
    }

    private int panelLeft(int panelWidth) {
        return (this.width - panelWidth) / 2;
    }

    private int panelBottom() {
        return this.height - PANEL_BOTTOM_MARGIN;
    }

    private int footerTop() {
        return panelBottom() - FOOTER_HEIGHT;
    }

    private int contentTop() {
        return PANEL_TOP + HEADER_HEIGHT + 4;
    }

    private int contentBottom() {
        return footerTop() - 3;
    }

    private int schoolColumnWidth(int panelWidth) {
        return Math.max(114, Math.min(148, Math.round(panelWidth * 0.23f)));
    }

    private int detailColumnWidth(int panelWidth) {
        return Math.max(176, Math.min(220, Math.round(panelWidth * 0.34f)));
    }

    private int skillColumnWidth(int panelWidth) {
        return panelWidth - 12 - schoolColumnWidth(panelWidth) - detailColumnWidth(panelWidth) - COLUMN_GAP * 2;
    }

    private int loadoutSectionHeight() {
        return 88;
    }

    private int loadoutSectionTop() {
        return contentBottom() - loadoutSectionHeight();
    }

    private int horizontalSlotsY() {
        return loadoutSectionTop() + 30;
    }

    private int horizontalSlotX(int detailX, int detailW, int slotIndex) {
        int totalSlotsW = SkillLoadout.SLOT_COUNT * HORIZONTAL_SLOT_SIZE + (SkillLoadout.SLOT_COUNT - 1) * HORIZONTAL_SLOT_GAP;
        int startX = detailX + (detailW - totalSlotsW) / 2;
        return startX + slotIndex * (HORIZONTAL_SLOT_SIZE + HORIZONTAL_SLOT_GAP);
    }

    private List<MagicSchool> schools() {
        return MagicSchoolRegistry.all();
    }

    private List<ArcanaSkill> filteredSkills() {
        String query = searchQuery.trim().toLowerCase(Locale.ROOT);
        List<ArcanaSkill> result = new ArrayList<>();
        for (ArcanaSkill skill : SkillRegistry.all()) {
            if (!skill.schoolId().equals(selectedSchool.id())) {
                continue;
            }
            if (!query.isEmpty()
                    && !skill.name().getString().toLowerCase(Locale.ROOT).contains(query)
                    && !skill.id().getPath().toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            if (!rarityFilter.equals("all") && !skill.rarity().equals(rarityFilter)) {
                continue;
            }
            if (!categoryFilter.equals("all") && !skill.category().equals(categoryFilter)) {
                continue;
            }
            result.add(skill);
        }
        return result;
    }

    private void cycleRarityFilter() {
        rarityFilter = switch (rarityFilter) {
            case "all" -> "common";
            case "common" -> "uncommon";
            case "uncommon" -> "rare";
            case "rare" -> "very_rare";
            case "very_rare" -> "ultra_rare";
            case "ultra_rare" -> "special";
            default -> "all";
        };
        lastRarityFilter = rarityFilter;
        skillScroll = 0;
        clearAndInit();
    }

    private void cycleCategoryFilter() {
        List<String> categories = new ArrayList<>();
        categories.add("all");
        for (ArcanaSkill skill : SkillRegistry.all()) {
            if (!categories.contains(skill.category())) {
                categories.add(skill.category());
            }
        }
        int index = categories.indexOf(categoryFilter);
        categoryFilter = categories.get((index + 1) % categories.size());
        lastCategoryFilter = categoryFilter;
        skillScroll = 0;
        clearAndInit();
    }

    private Text filterLabel(String filter) {
        if (filter.equals("all")) {
            return Text.translatable("screen.arcanaworld.filter_all");
        }
        if (filter.equals("special")) {
            return Text.translatable("arcanaworld.rarity.special");
        }
        if (filter.equals("common") || filter.equals("uncommon") || filter.equals("rare")
                || filter.equals("very_rare") || filter.equals("ultra_rare")) {
            return Text.translatable("arcanaworld.rarity." + filter);
        }
        return Text.literal(filter);
    }

    private void assignSelected() {
        if (selectedSkill == null || selectedSlot < 0 || selectedSlot >= SkillLoadout.UNLOCKED_SLOT_COUNT) {
            status = Text.translatable("screen.arcanaworld.status_select");
            return;
        }
        boolean assigned = ArcanaClientState.get().assignAndSync(selectedSlot, selectedSkill);
        status = Text.translatable(assigned
                ? "screen.arcanaworld.status_assigned"
                : "screen.arcanaworld.status_duplicate");
        saveTransientUiState();
        if (assigned) {
            this.clearAndInit();
        }
    }

    private void clearSelected() {
        if (selectedSlot < 0 || selectedSlot >= SkillLoadout.UNLOCKED_SLOT_COUNT) {
            status = Text.translatable("screen.arcanaworld.status_select");
            return;
        }
        ArcanaClientState.get().clearSlotAndSync(selectedSlot);
        status = Text.translatable("screen.arcanaworld.status_assigned");
        saveTransientUiState();
        this.clearAndInit();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderInGameBackground(context);
        MinecraftClient client = this.client;
        if (client == null) {
            return;
        }

        ArcanaClientState state = ArcanaClientState.get();
        if (activeTab == Tab.CULTIVATION) {
            if (meditateBtn != null) {
                meditateBtn.active = state.cultivationProgress() < 1.0f && state.mana() >= 20;
            }
            if (breakthroughBtn != null) {
                breakthroughBtn.active = state.canBreakthrough();
            }
        }

        int panelWidth = panelWidth();
        int left = panelLeft(panelWidth);
        int bottom = panelBottom();

        // Main outer RPG window frame matching assets/ref/library.png
        ArcanaUiTheme.drawWindowFrame(context, left, PANEL_TOP, panelWidth, bottom - PANEL_TOP);

        // Top Header Bar
        context.fill(left + 2, PANEL_TOP + 2, left + panelWidth - 2, PANEL_TOP + HEADER_HEIGHT, ArcanaUiTheme.BG_HEADER);
        context.fill(left + 2, PANEL_TOP + HEADER_HEIGHT, left + panelWidth - 2, PANEL_TOP + HEADER_HEIGHT + 1, ArcanaUiTheme.BORDER_OUTER);

        // Header Book Icon + "ARCANA WORLD — SKILL LIBRARY / CULTIVATION"
        ArcanaUiTheme.drawStatIcon(context, left + 8, PANEL_TOP + 8, ArcanaUiTheme.ICON_BOOK);
        String brandTitle = "ARCANA WORLD";
        context.drawText(client.textRenderer, brandTitle, left + 24, PANEL_TOP + 10, ArcanaUiTheme.TEXT_GOLD, true);
        int brandW = client.textRenderer.getWidth(brandTitle);
        String subHeader = activeTab == Tab.SKILLS ? " — SKILL LIBRARY" : " — CULTIVATION SANCTUM";
        context.drawText(client.textRenderer, subHeader, left + 24 + brandW, PANEL_TOP + 10, ArcanaUiTheme.TEXT_WHITE, true);

        // Active Tab underline highlight
        int tabWidth = 78;
        int tabsRightEdge = left + panelWidth - 28;
        int skillsTabX = tabsRightEdge - tabWidth;
        int cultTabX = skillsTabX - tabWidth - 4;
        int activeTabX = activeTab == Tab.CULTIVATION ? cultTabX : skillsTabX;
        context.fill(activeTabX, PANEL_TOP + 24, activeTabX + tabWidth, PANEL_TOP + 26, ArcanaUiTheme.BORDER_CYAN);

        if (activeTab == Tab.CULTIVATION) {
            renderCultivationTab(context, client, state, left, panelWidth, mouseX, mouseY);
        } else {
            renderSkillsTab(context, client, state, left, panelWidth, mouseX, mouseY);
        }

        // Footer bar with status & resource readout
        int footerY = footerTop();
        context.fill(left + 2, footerY, left + panelWidth - 2, bottom - 2, ArcanaUiTheme.BG_HEADER);
        context.fill(left + 2, footerY, left + panelWidth - 2, footerY + 1, ArcanaUiTheme.BORDER_OUTER);
        String footerText = client.textRenderer.trimToWidth(status.getString(), panelWidth - 150);
        context.drawText(client.textRenderer, footerText, left + 8, footerY + 6, ArcanaUiTheme.TEXT_SILVER, false);

        String resourceInfo = "Mana " + state.mana() + "/" + state.maxMana() + "  |  Heat " + state.heat() + "/100";
        int resW = client.textRenderer.getWidth(resourceInfo);
        context.drawText(client.textRenderer, resourceInfo, left + panelWidth - resW - 8, footerY + 6, ArcanaUiTheme.TEXT_CYAN, false);

        super.render(context, mouseX, mouseY, delta);
    }

    private void renderCultivationTab(DrawContext context, MinecraftClient client, ArcanaClientState state,
                                      int left, int panelWidth, int mouseX, int mouseY) {
        int top = contentTop();
        int bottom = contentBottom();
        int totalH = bottom - top;

        // Left Dantian Orb Sanctum Panel
        int orbPanelW = 152;
        ArcanaUiTheme.drawSectionPanel(context, client.textRenderer, left + 6, top, orbPanelW, totalH,
                Text.literal("Spiritual Core"));

        int orbSize = 96;
        int orbX = left + 6 + (orbPanelW - orbSize) / 2;
        int orbY = top + 24;
        context.drawTexture(ArcanaUiTheme.CULTIVATION_ORB_TEXTURE, orbX, orbY, orbSize, orbSize,
                0.0f, 0.0f, 96, 96, 96, 96);

        // Current Realm Crest Badge below the Orb
        int realmIdx = Math.max(0, Math.min(REALMS.length - 1, state.realmIndex()));
        ArcanaUiTheme.drawRealmBadge(context, left + 6 + (orbPanelW - 24) / 2, orbY + orbSize + 6, 24, realmIdx);

        String stageChip = "Stage " + (realmIdx + 1) + " / " + REALMS.length;
        int chipW = client.textRenderer.getWidth(stageChip);
        context.drawText(client.textRenderer, stageChip, left + 6 + (orbPanelW - chipW) / 2, orbY + orbSize + 34,
                ArcanaUiTheme.TEXT_GOLD, true);

        // Right Realm Progression & Attributes Panel
        int rightX = left + 6 + orbPanelW + COLUMN_GAP;
        int rightW = panelWidth - 12 - orbPanelW - COLUMN_GAP;
        ArcanaUiTheme.drawSectionPanel(context, client.textRenderer, rightX, top, rightW, totalH,
                Text.translatable("screen.arcanaworld.realm"));

        int rx = rightX + 10;
        int ry = top + 24;

        ArcanaUiTheme.drawRealmBadge(context, rx, ry, 24, realmIdx);
        String realmName = REALMS[realmIdx];
        context.drawText(client.textRenderer, realmName, rx + 30, ry + 2, ArcanaUiTheme.TEXT_GOLD, true);
        context.drawText(client.textRenderer, REALM_SUBTITLES[realmIdx], rx + 30, ry + 13, ArcanaUiTheme.TEXT_SILVER, false);

        // Spiritual Qi Progress Bar
        int pct = Math.round(state.cultivationProgress() * 100.0f);
        String progLabel = Text.translatable("screen.arcanaworld.cultivation_progress", pct).getString();
        context.drawText(client.textRenderer, progLabel, rx, ry + 32, ArcanaUiTheme.TEXT_WHITE, false);

        String reqText = state.canBreakthrough() ? "Ready for Breakthrough!" : "Cast Fire spells or Meditate (+15% Qi)";
        int reqW = client.textRenderer.getWidth(reqText);
        if (rx + rightW - 20 - reqW > rx + 130) {
            context.drawText(client.textRenderer, reqText, rightX + rightW - 10 - reqW, ry + 32,
                    state.canBreakthrough() ? ArcanaUiTheme.TEXT_AVAILABLE : ArcanaUiTheme.TEXT_MUTED, false);
        }

        int barW = rightW - 20;
        int barY = ry + 44;
        context.fill(rx, barY, rx + barW, barY + 12, 0xFF091220);
        int fillW = Math.round((barW - 2) * Math.max(0.0f, Math.min(1.0f, state.cultivationProgress())));
        if (fillW > 0) {
            context.fill(rx + 1, barY + 1, rx + 1 + fillW, barY + 4, 0xFFB8F8FF);
            context.fill(rx + 1, barY + 4, rx + 1 + fillW, barY + 11, 0xFF28B8F0);
        }
        context.drawBorder(rx, barY, barW, 12, state.canBreakthrough() ? ArcanaUiTheme.STUD_GOLD : ArcanaUiTheme.BORDER_CYAN);

        // Realm Attributes Box (placed right below the Meditate/Breakthrough buttons)
        int statsBoxY = top + 128;
        int statsBoxH = 36;
        if (statsBoxY + statsBoxH < bottom - 48) {
            context.fill(rx, statsBoxY, rx + barW, statsBoxY + statsBoxH, ArcanaUiTheme.BG_STAT_BOX);
            context.drawBorder(rx, statsBoxY, barW, statsBoxH, ArcanaUiTheme.BORDER_OUTER);

            String col1 = "Max Mana Capacity: " + state.maxMana();
            String col2 = "Next Realm Bonus: +25 Max Mana";
            String buffs = state.activeBuffIds().isEmpty() ? "Active Mantles: None" : "Active Mantles: " + state.activeBuffIds().size();
            context.drawText(client.textRenderer, col1, rx + 8, statsBoxY + 6, ArcanaUiTheme.TEXT_CYAN, false);
            context.drawText(client.textRenderer, col2, rx + barW / 2, statsBoxY + 6, ArcanaUiTheme.TEXT_GOLD, false);
            context.drawText(client.textRenderer, buffs, rx + 8, statsBoxY + 20, ArcanaUiTheme.TEXT_SILVER, false);
        }

        // 8-Realm Timeline at bottom of Right Panel
        int timelineTop = bottom - 44;
        if (timelineTop > top + 126) {
            context.drawText(client.textRenderer, "Eight Great Cultivation Realms", rx, timelineTop - 11, ArcanaUiTheme.TEXT_SILVER, false);
            int segW = (barW - (REALMS.length - 1) * 3) / REALMS.length;
            for (int i = 0; i < REALMS.length; i++) {
                int sx = rx + i * (segW + 3);
                boolean reached = i <= realmIdx;
                boolean current = i == realmIdx;
                int bg = current ? ArcanaUiTheme.BG_CARD_SELECTED : (reached ? 0xFF162B46 : 0xFF0C1422);
                int border = current ? ArcanaUiTheme.STUD_GOLD : (reached ? ArcanaUiTheme.BORDER_CYAN : ArcanaUiTheme.BORDER_INNER);
                context.fill(sx, timelineTop, sx + segW, timelineTop + 34, bg);
                context.drawBorder(sx, timelineTop, segW, 34, border);
                ArcanaUiTheme.drawRealmBadge(context, sx + (segW - 16) / 2, timelineTop + 3, 16, i);
                String shortLabel = client.textRenderer.trimToWidth((i + 1) + "." + REALMS[i].split(" ")[0], segW - 4);
                int lw = client.textRenderer.getWidth(shortLabel);
                context.drawText(client.textRenderer, shortLabel, sx + (segW - lw) / 2, timelineTop + 22,
                        reached ? ArcanaUiTheme.TEXT_WHITE : ArcanaUiTheme.TEXT_MUTED, false);
            }
        }
    }

    private void renderSkillsTab(DrawContext context, MinecraftClient client, ArcanaClientState state,
                                 int left, int panelWidth, int mouseX, int mouseY) {
        int top = contentTop();
        int bottom = contentBottom();
        int colH = bottom - top;

        int schoolX = left + 6;
        int schoolW = schoolColumnWidth(panelWidth);
        int skillX = schoolX + schoolW + COLUMN_GAP;
        int skillW = skillColumnWidth(panelWidth);
        int detailX = skillX + skillW + COLUMN_GAP;
        int detailW = detailColumnWidth(panelWidth);

        // 1. Left Column: Schools
        ArcanaUiTheme.drawSectionPanel(context, client.textRenderer, schoolX, top, schoolW, colH,
                Text.translatable("screen.arcanaworld.school"));
        renderSchoolsColumn(context, client, schoolX, top + 20, schoolW, bottom - 4, mouseX, mouseY);

        // 2. Center Column: Available Skills
        ArcanaUiTheme.drawSectionPanel(context, client.textRenderer, skillX, top, skillW, colH,
                Text.translatable("screen.arcanaworld.available"));
        renderSkillsColumn(context, client, skillX, top + 58, skillW, bottom - 4, mouseX, mouseY);

        // 3. Right Column: Top = Skill Details, Bottom = Horizontal 5-Slot Skill Loadout
        int loadoutTop = loadoutSectionTop();
        int detailsH = loadoutTop - top - 4;
        ArcanaUiTheme.drawSectionPanel(context, client.textRenderer, detailX, top, detailW, detailsH,
                Text.translatable("screen.arcanaworld.details"));
        renderSkillDetailsCard(context, client, detailX, top + 20, detailW, loadoutTop - 6);

        ArcanaUiTheme.drawSectionPanel(context, client.textRenderer, detailX, loadoutTop, detailW, bottom - loadoutTop,
                Text.translatable("screen.arcanaworld.loadout"));
        renderHorizontalLoadoutCard(context, client, state, detailX, detailW, mouseX, mouseY);
    }

    private void renderSchoolsColumn(DrawContext context, MinecraftClient client,
                                     int colX, int listTop, int colW, int listBottom,
                                     int mouseX, int mouseY) {
        List<MagicSchool> schools = schools();
        int listH = Math.max(1, listBottom - listTop);
        int rows = Math.max(1, listH / SCHOOL_ROW_HEIGHT);
        int maxScroll = Math.max(0, schools.size() - rows);
        schoolScroll = clamp(schoolScroll, 0, maxScroll);

        int cardW = colW - 14;
        context.enableScissor(colX + 2, listTop, colX + colW - 8, listBottom);
        for (int row = 0; row < rows && row + schoolScroll < schools.size(); row++) {
            MagicSchool school = schools.get(row + schoolScroll);
            int y = listTop + row * SCHOOL_ROW_HEIGHT;
            int cardX = colX + 4;
            int cardH = SCHOOL_ROW_HEIGHT - 2;
            boolean selected = school.equals(selectedSchool);
            boolean hovered = mouseX >= cardX && mouseX < cardX + cardW && mouseY >= y && mouseY < y + cardH;

            ArcanaUiTheme.drawSelectableCard(context, cardX, y, cardW, cardH, selected, hovered);
            ArcanaUiTheme.drawSchoolIcon(context, school, cardX + 4, y + 4, 16, selected);

            String schoolName = client.textRenderer.trimToWidth(school.name().getString(), cardW - 34);
            context.drawText(client.textRenderer, schoolName, cardX + 24, y + 3,
                    selected ? ArcanaUiTheme.TEXT_WHITE : ArcanaUiTheme.TEXT_SILVER, selected);

            String summary = schoolSkillSummary(school);
            String trimmedSummary = client.textRenderer.trimToWidth(summary, cardW - 30);
            context.drawText(client.textRenderer, trimmedSummary, cardX + 24, y + 13,
                    ArcanaUiTheme.rarityColor(school.rarity()), false);

            if (selected) {
                context.drawText(client.textRenderer, "▸", cardX + cardW - 9, y + 8, ArcanaUiTheme.BORDER_CYAN, false);
            }
        }
        context.disableScissor();

        ArcanaUiTheme.drawScrollbar(context, colX + colW - 7, listTop, listH, schoolScroll, rows, schools.size());
    }

    private String schoolSkillSummary(MagicSchool school) {
        int count = 0;
        for (ArcanaSkill skill : SkillRegistry.all()) {
            if (skill.schoolId().equals(school.id())) {
                count++;
            }
        }
        if (count > 0) {
            return count + " Skills | " + school.rarityText().getString();
        }
        return school.rarityText().getString();
    }

    private void renderSkillsColumn(DrawContext context, MinecraftClient client,
                                    int colX, int listTop, int colW, int listBottom,
                                    int mouseX, int mouseY) {
        List<ArcanaSkill> skills = filteredSkills();
        int listH = Math.max(1, listBottom - listTop);
        int rows = Math.max(1, listH / SKILL_ROW_HEIGHT);
        int maxScroll = Math.max(0, skills.size() - rows);
        skillScroll = clamp(skillScroll, 0, maxScroll);

        int cardW = colW - 14;
        context.enableScissor(colX + 2, listTop, colX + colW - 8, listBottom);
        if (skills.isEmpty()) {
            context.drawText(client.textRenderer, Text.translatable("screen.arcanaworld.no_skills"),
                    colX + 8, listTop + 8, ArcanaUiTheme.TEXT_MUTED, false);
            context.disableScissor();
            ArcanaUiTheme.drawScrollbar(context, colX + colW - 7, listTop, listH, 0, rows, 0);
            return;
        }

        for (int row = 0; row < rows && row + skillScroll < skills.size(); row++) {
            ArcanaSkill skill = skills.get(row + skillScroll);
            int y = listTop + row * SKILL_ROW_HEIGHT;
            int cardX = colX + 4;
            int cardH = SKILL_ROW_HEIGHT - 2;
            boolean selected = skill.equals(selectedSkill);
            boolean hovered = mouseX >= cardX && mouseX < cardX + cardW && mouseY >= y && mouseY < y + cardH;

            ArcanaUiTheme.drawSelectableCard(context, cardX, y, cardW, cardH, selected, hovered);
            ArcanaUiTheme.drawSkillIcon(context, skill, cardX + 4, y + 4, 16, selected);

            boolean equipped = isEquipped(skill);
            Text stateText = Text.translatable(equipped
                    ? "screen.arcanaworld.status_equipped"
                    : skill.unlocked() ? "screen.arcanaworld.status_available" : "screen.arcanaworld.status_locked");
            int stateW = client.textRenderer.getWidth(stateText);
            int stateColor = equipped ? ArcanaUiTheme.TEXT_EQUIPPED
                    : (skill.unlocked() ? ArcanaUiTheme.TEXT_AVAILABLE : ArcanaUiTheme.TEXT_LOCKED);

            int maxNameW = Math.max(40, cardW - 32 - stateW);
            String skillName = client.textRenderer.trimToWidth(skill.name().getString(), maxNameW);
            context.drawText(client.textRenderer, skillName, cardX + 24, y + 3,
                    skill.unlocked() ? ArcanaUiTheme.TEXT_WHITE : ArcanaUiTheme.TEXT_LOCKED, selected);

            Text meta = Text.translatable("screen.arcanaworld.skill_meta", skill.manaCost(), (skill.cooldownTicks() + 19) / 20);
            context.drawText(client.textRenderer, meta, cardX + 24, y + 13, ArcanaUiTheme.TEXT_SILVER, false);

            context.drawText(client.textRenderer, stateText, cardX + cardW - stateW - 5, y + 8, stateColor, false);
        }
        context.disableScissor();

        ArcanaUiTheme.drawScrollbar(context, colX + colW - 7, listTop, listH, skillScroll, rows, skills.size());
    }

    private void renderSkillDetailsCard(DrawContext context, MinecraftClient client,
                                        int detailX, int topY, int detailW, int bottomY) {
        int padX = detailX + 6;
        context.enableScissor(detailX + 2, topY, detailX + detailW - 2, bottomY);
        if (selectedSkill == null) {
            context.drawText(client.textRenderer, Text.translatable("screen.arcanaworld.select_skill"),
                    padX, topY + 8, ArcanaUiTheme.TEXT_MUTED, false);
            context.disableScissor();
            return;
        }

        // Large 28x28 framed skill icon on top-left matching ref/library.png
        ArcanaUiTheme.drawSkillIcon(context, selectedSkill, padX + 1, topY + 2, 28, true);

        // Gold Skill Name + School & Rarity Pill Badges
        int titleX = padX + 34;
        String title = client.textRenderer.trimToWidth(selectedSkill.name().getString(), detailW - 44);
        context.drawText(client.textRenderer, title, titleX, topY + 2, ArcanaUiTheme.TEXT_GOLD, true);

        MagicSchool school = MagicSchoolRegistry.get(selectedSkill.schoolId());
        String schoolTag = school != null ? school.name().getString() : selectedSkill.schoolId().getPath();
        int pill1W = ArcanaUiTheme.drawBadgePill(context, client.textRenderer, titleX, topY + 14,
                schoolTag, 0xFFB85C2E, 0xAA3A1A0E, 0xFFFFB870);

        String rarityLabel = filterLabel(selectedSkill.rarity()).getString();
        int rColor = ArcanaUiTheme.rarityColor(selectedSkill.rarity());
        ArcanaUiTheme.drawBadgePill(context, client.textRenderer, titleX + pill1W + 4, topY + 14,
                rarityLabel, rColor, 0xAA162234, rColor);

        // Wrapped Skill Description
        int descY = topY + 34;
        int statBoxH = 42;
        int statBoxY = Math.max(descY + 18, bottomY - statBoxH - 2);
        for (var line : client.textRenderer.wrapLines(selectedSkill.description(), detailW - 12)) {
            if (descY + 9 > statBoxY - 2) {
                break;
            }
            context.drawText(client.textRenderer, line, padX, descY, ArcanaUiTheme.TEXT_SILVER, false);
            descY += 10;
        }

        // Framed Stat Box with pixel-art stat icons (Mana Cost, Cast Time, Cooldown)
        if (statBoxY + statBoxH <= bottomY) {
            int boxW = detailW - 12;
            context.fill(padX, statBoxY, padX + boxW, statBoxY + statBoxH, ArcanaUiTheme.BG_STAT_BOX);
            context.drawBorder(padX, statBoxY, boxW, statBoxH, ArcanaUiTheme.BORDER_OUTER);

            // Row 1: Mana Cost
            ArcanaUiTheme.drawStatIcon(context, padX + 4, statBoxY + 3, ArcanaUiTheme.ICON_MANA);
            context.drawText(client.textRenderer, "Mana Cost:", padX + 19, statBoxY + 5, ArcanaUiTheme.TEXT_SILVER, false);
            String manaVal = Integer.toString(selectedSkill.manaCost());
            context.drawText(client.textRenderer, manaVal, padX + boxW - client.textRenderer.getWidth(manaVal) - 6,
                    statBoxY + 5, ArcanaUiTheme.TEXT_CYAN, true);

            // Row 2: Cast Time
            ArcanaUiTheme.drawStatIcon(context, padX + 4, statBoxY + 15, ArcanaUiTheme.ICON_CAST);
            context.drawText(client.textRenderer, "Cast Time:", padX + 19, statBoxY + 17, ArcanaUiTheme.TEXT_SILVER, false);
            String castVal = formatSeconds(selectedSkill.castTimeTicks()) + " s";
            context.drawText(client.textRenderer, castVal, padX + boxW - client.textRenderer.getWidth(castVal) - 6,
                    statBoxY + 17, ArcanaUiTheme.TEXT_WHITE, false);

            // Row 3: Cooldown & Area
            ArcanaUiTheme.drawStatIcon(context, padX + 4, statBoxY + 27, ArcanaUiTheme.ICON_COOLDOWN);
            SkillTuning tuning = SkillRegistry.tuning(selectedSkill);
            String cdLabel = tuning.hasArea()
                    ? "CD / Area:"
                    : "Cooldown:";
            context.drawText(client.textRenderer, cdLabel, padX + 19, statBoxY + 29, ArcanaUiTheme.TEXT_SILVER, false);
            String cdVal = ((selectedSkill.cooldownTicks() + 19) / 20) + " s"
                    + (tuning.hasArea() ? (" | " + formatNumber(Math.max(tuning.radius(), tuning.width())) + "m") : "");
            context.drawText(client.textRenderer, cdVal, padX + boxW - client.textRenderer.getWidth(cdVal) - 6,
                    statBoxY + 29, ArcanaUiTheme.TEXT_GOLD, false);
        }

        context.disableScissor();
    }

    /**
     * Renders the 5 horizontal square Skill Loadout slots (1..5) with numbers above,
     * padlock icons on slots 4 & 5, and cyan selection highlight, matching assets/ref/library.png.
     */
    private void renderHorizontalLoadoutCard(DrawContext context, MinecraftClient client, ArcanaClientState state,
                                             int detailX, int detailW, int mouseX, int mouseY) {
        int slotsY = horizontalSlotsY();
        for (int slot = 0; slot < SkillLoadout.SLOT_COUNT; slot++) {
            int sx = horizontalSlotX(detailX, detailW, slot);
            boolean unlocked = slot < SkillLoadout.UNLOCKED_SLOT_COUNT;
            boolean selected = slot == selectedSlot && unlocked;

            // Slot number centered above the square slot
            String numStr = Integer.toString(slot + 1);
            int numW = client.textRenderer.getWidth(numStr);
            context.drawText(client.textRenderer, numStr,
                    sx + (HORIZONTAL_SLOT_SIZE - numW) / 2, slotsY - 10,
                    selected ? ArcanaUiTheme.TEXT_GOLD : (unlocked ? ArcanaUiTheme.TEXT_SILVER : ArcanaUiTheme.TEXT_MUTED),
                    selected);

            int stateIdx = !unlocked
                    ? ArcanaUiTheme.SLOT_STATE_LOCKED
                    : (selected ? ArcanaUiTheme.SLOT_STATE_SELECTED : ArcanaUiTheme.SLOT_STATE_NORMAL);
            ArcanaUiTheme.drawSlotAtlasFrame(context, sx, slotsY, HORIZONTAL_SLOT_SIZE, stateIdx);

            ArcanaSkill equipped = state.loadout().get(slot);
            if (equipped != null && unlocked) {
                ArcanaUiTheme.drawSkillIcon(context, equipped, sx + 5, slotsY + 5, 18, selected);
            }
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String formatNumber(float value) {
        return value == Math.round(value) ? Integer.toString(Math.round(value)) : String.format(Locale.ROOT, "%.1f", value);
    }

    private static String formatSeconds(int ticks) {
        return String.format(Locale.ROOT, "%.1f", ticks / 20.0f);
    }

    private static boolean isEquipped(ArcanaSkill skill) {
        for (ArcanaSkill equipped : ArcanaClientState.get().loadout().snapshot()) {
            if (skill.equals(equipped)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void applyBlur(float delta) {
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (activeTab != Tab.SKILLS || button != 0) {
            return false;
        }

        int panelWidth = panelWidth();
        int left = panelLeft(panelWidth);
        int top = contentTop();
        int bottom = contentBottom();
        if (mouseY < top || mouseY >= bottom) {
            return false;
        }

        int schoolX = left + 6;
        int schoolW = schoolColumnWidth(panelWidth);
        int skillX = schoolX + schoolW + COLUMN_GAP;
        int skillW = skillColumnWidth(panelWidth);
        int detailX = skillX + skillW + COLUMN_GAP;
        int detailW = detailColumnWidth(panelWidth);

        // Click on Left Column (Schools)
        int schoolListTop = top + 20;
        if (mouseX >= schoolX && mouseX < schoolX + schoolW && mouseY >= schoolListTop && mouseY < bottom - 4) {
            int row = (int) ((mouseY - schoolListTop) / SCHOOL_ROW_HEIGHT);
            int index = schoolScroll + row;
            if (row >= 0 && index < schools().size()) {
                selectedSchool = schools().get(index);
                List<ArcanaSkill> newSkills = filteredSkills();
                selectedSkill = newSkills.isEmpty() ? null : newSkills.get(0);
                skillScroll = 0;
                saveTransientUiState();
                status = Text.translatable("screen.arcanaworld.selected_school", selectedSchool.name());
                return true;
            }
        }

        // Click on Center Column (Skills List)
        int skillListTop = top + 58;
        if (mouseX >= skillX && mouseX < skillX + skillW && mouseY >= skillListTop && mouseY < bottom - 4) {
            List<ArcanaSkill> skills = filteredSkills();
            int row = (int) ((mouseY - skillListTop) / SKILL_ROW_HEIGHT);
            int index = skillScroll + row;
            if (row >= 0 && index < skills.size()) {
                selectedSkill = skills.get(index);
                saveTransientUiState();
                status = Text.translatable("screen.arcanaworld.selected_skill", selectedSkill.name());
                return true;
            }
        }

        // Click on Horizontal 5-Slot Skill Loadout
        int slotsY = horizontalSlotsY();
        if (mouseY >= slotsY - 10 && mouseY <= slotsY + HORIZONTAL_SLOT_SIZE) {
            for (int slot = 0; slot < SkillLoadout.SLOT_COUNT; slot++) {
                int sx = horizontalSlotX(detailX, detailW, slot);
                if (mouseX >= sx && mouseX <= sx + HORIZONTAL_SLOT_SIZE) {
                    if (slot < SkillLoadout.UNLOCKED_SLOT_COUNT) {
                        selectedSlot = slot;
                        saveTransientUiState();
                        status = Text.translatable("screen.arcanaworld.selected_slot", slot + 1);
                    } else {
                        status = Text.translatable("screen.arcanaworld.slot_locked", slot + 1);
                    }
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (activeTab == Tab.SKILLS) {
            int panelWidth = panelWidth();
            int left = panelLeft(panelWidth);
            int top = contentTop();
            int bottom = contentBottom();
            int schoolX = left + 6;
            int schoolW = schoolColumnWidth(panelWidth);
            int skillX = schoolX + schoolW + COLUMN_GAP;
            int skillW = skillColumnWidth(panelWidth);
            int direction = verticalAmount > 0 ? -1 : 1;

            int schoolListTop = top + 20;
            if (mouseY >= schoolListTop && mouseY < bottom - 4 && mouseX >= schoolX && mouseX < schoolX + schoolW) {
                int rows = Math.max(1, (bottom - 4 - schoolListTop) / SCHOOL_ROW_HEIGHT);
                schoolScroll = clamp(schoolScroll + direction, 0, Math.max(0, schools().size() - rows));
                return true;
            }

            int skillListTop = top + 58;
            if (mouseY >= skillListTop && mouseY < bottom - 4 && mouseX >= skillX && mouseX < skillX + skillW) {
                int rows = Math.max(1, (bottom - 4 - skillListTop) / SKILL_ROW_HEIGHT);
                skillScroll = clamp(skillScroll + direction, 0, Math.max(0, filteredSkills().size() - rows));
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
