package io.github.ChanesCMD.trailcraft.client.gui;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.init.ModCreativeTabs;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Гайдбук TrailCraft. Двухстраничная книга с вертикальными вкладками слева:
 * на левой странице список статей выбранной главы, на правой — открытая статья.
 * Последняя вкладка — указатель всех предметов мода с поиском (печатайте название).
 * Содержимое глав и статей — в assets/trailcraft/guidebook/<язык>.json (scripts/gen_guidebook.py).
 *
 * <p>Кнопка открытия — в левом верхнем углу инвентаря (CornerButtons). Экран устроен как
 * справочник TFC Field Guide: вкладки-главы, список тем, статья с иконкой предмета и
 * прокруткой. Колесо мыши листает список/текст, Esc закрывает.</p>
 */
public class GuideBookScreen extends Screen {
    private static final int TAB_W = 24, SPINE_W = 12, PAGE_PAD = 8;
    private static final int ROW_H = 19, LINE_H = 10, SCROLL_W = 6, SEARCH_H = 14;
    private static final int TEXT = 0xFF352618, MUTED = 0xFF8A7255, ACCENT = 0xFF7B3F1E;
    private static final int PAGE = 0xFFF4E8CC, PAGE_EDGE = 0xFFD9C59D;
    private static final int ROW_SELECTED = 0xFFE2D0AB, ROW_HOVER = 0x24A9783C;
    private static final int SEPARATOR = 0xFFB08A55, SCROLL_TRACK = 0x409A7A4E, SCROLL_THUMB = 0xFF9A7A4E;

    private final List<GuideBook.Chapter> chapters;
    private final ItemStack indexIcon = new ItemStack(Items.BOOK);

    private int tab;
    private int selected;
    private int listScroll;
    private int textScroll;
    private String query = "";

    // === Указатель предметов (строится при первом открытии вкладки) ===
    private boolean indexBuilt;
    private List<IndexEntry> index = List.of();
    private List<IndexEntry> filtered = List.of();

    // === Текущая статья после переноса строк ===
    private List<FormattedCharSequence> textLines = List.of();
    private int wrappedWidth = -1;
    private int wrappedTab = -1;
    private int wrappedSelected = -1;
    private String wrappedText = "";

    // === Геометрия (пересчитывается каждый кадр: экран могут растянуть) ===
    private int tabX, bookX, bookY, bookW, bookH, pageSizeW;

    /** Строка указателя: иконка, полное имя, короткое имя для списка и описание из подсказки. */
    private record IndexEntry(String title, String rowTitle, ItemStack stack, String description, String search) {}

    public GuideBookScreen() {
        super(Component.translatable("gui.trailcraft.guidebook"));
        this.chapters = GuideBook.get().chapters();
    }

    /** Номер вкладки указателя (последняя). */
    private int indexTab() {
        return chapters.size();
    }

    private int tabCount() {
        return chapters.size() + 1;
    }

    private String tabTitle(int tabIndex) {
        if (tabIndex == indexTab()) {
            return Component.translatable("gui.trailcraft.guidebook.index").getString();
        }
        return chapters.get(tabIndex).title();
    }

    private ItemStack tabIcon(int tabIndex) {
        return tabIndex == indexTab() ? indexIcon : chapters.get(tabIndex).icon();
    }

    // === Геометрия ===

    private void layout() {
        int maxBookW = Math.min(430, width - TAB_W - 28);
        pageSizeW = Math.max(82, (maxBookW - SPINE_W) / 2);
        bookW = pageSizeW * 2 + SPINE_W;
        int totalW = TAB_W + bookW;
        int left = Math.max(0, (width - totalW) / 2);
        tabX = left;
        bookX = left + TAB_W;
        bookH = Math.min(238, height - 12);
        bookY = Math.max(0, (height - bookH) / 2);
    }

    private int leftX() {
        return bookX;
    }

    private int rightX() {
        return bookX + pageSizeW + SPINE_W;
    }

    private int pageTop() {
        return bookY + PAGE_PAD;
    }

    private int listTop() {
        return tab == indexTab() ? pageTop() + 37 : pageTop() + 20;
    }

    private int listBottom() {
        return bookY + bookH - 18;
    }

    private int rowWidth() {
        return pageSizeW - PAGE_PAD * 2 - SCROLL_W;
    }

    private int visibleRows() {
        return Math.max(1, (listBottom() - listTop()) / ROW_H);
    }

    private int searchY() {
        return pageTop() + 17;
    }

    private int wrapWidth() {
        return Math.max(20, pageSizeW - PAGE_PAD * 2 - SCROLL_W);
    }

    private int tabHeight() {
        return Math.max(14, Math.min(22, (bookH - 8) / Math.max(1, tabCount()) - 2));
    }

    private int tabY(int index) {
        int step = tabHeight() + 2;
        int total = tabCount() * tabHeight() + (tabCount() - 1) * 2;
        int top = bookY + Math.max(4, (bookH - total) / 2);
        return top + index * step;
    }

    private int tabAt(double mouseX, double mouseY) {
        if (mouseX < tabX || mouseX >= tabX + TAB_W) {
            return -1;
        }
        for (int i = 0; i < tabCount(); i++) {
            int y = tabY(i);
            if (mouseY >= y && mouseY < y + tabHeight()) {
                return i;
            }
        }
        return -1;
    }

    private boolean isOverClose(double mouseX, double mouseY) {
        return mouseX >= bookX + bookW - 15 && mouseX < bookX + bookW - 5
                && mouseY >= bookY + 3 && mouseY < bookY + 13;
    }

    private boolean isOverLeftPage(double mouseX, double mouseY) {
        return mouseX >= leftX() && mouseX < leftX() + pageSizeW && mouseY >= bookY && mouseY < bookY + bookH;
    }

    private boolean isOverRightPage(double mouseX, double mouseY) {
        return mouseX >= rightX() && mouseX < rightX() + pageSizeW && mouseY >= bookY && mouseY < bookY + bookH;
    }

    // === Вкладки и записи ===

    private void selectTab(int newTab) {
        if (newTab < 0 || newTab >= tabCount() || newTab == tab) {
            return;
        }
        tab = newTab;
        selected = 0;
        listScroll = 0;
        textScroll = 0;
        if (tab == indexTab()) {
            ensureIndex();
            refreshFilter(true);
        }
        turnPage();
    }

    private void openEntry(int index) {
        int count = entryCount();
        if (count <= 0) {
            return;
        }
        selected = Mth.clamp(index, 0, count - 1);
        textScroll = 0;
        turnPage();
    }

    private void moveSelection(int delta) {
        int count = entryCount();
        if (count <= 0) {
            return;
        }
        int next = Mth.clamp(selected + delta, 0, count - 1);
        if (next != selected) {
            selected = next;
            textScroll = 0;
            ensureSelectedVisible();
            turnPage();
        }
    }

    private void ensureSelectedVisible() {
        int visible = visibleRows();
        if (selected < listScroll) {
            listScroll = selected;
        } else if (selected >= listScroll + visible) {
            listScroll = selected - visible + 1;
        }
        listScroll = Mth.clamp(listScroll, 0, Math.max(0, entryCount() - visible));
    }

    private void turnPage() {
        if (minecraft != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0f));
        }
    }

    private void changeQuery() {
        refreshFilter(true);
        textScroll = 0;
    }

    // === Указатель ===

    private void ensureIndex() {
        if (indexBuilt) {
            return;
        }
        indexBuilt = true;
        LinkedHashMap<String, IndexEntry> unique = new LinkedHashMap<>();
        Item.TooltipContext context = Item.TooltipContext.of(minecraft == null ? null : minecraft.level);
        for (CreativeModeTab creativeTab : List.of(
                ModCreativeTabs.TRAILCRAFT_TAB.get(),
                ModCreativeTabs.TRAILCRAFT_WOOD_TAB.get(),
                ModCreativeTabs.TRAILCRAFT_ORES_TAB.get(),
                ModCreativeTabs.TOOLS_TAB.get(),
                ModCreativeTabs.MOLDS_TAB.get(),
                ModCreativeTabs.EQUIPMENT_TAB.get(),
                ModCreativeTabs.PLANT_FOOD_TAB.get(),
                ModCreativeTabs.ANIMAL_FOOD_TAB.get(),
                ModCreativeTabs.SPAWN_EGGS_TAB.get())) {
            for (ItemStack stack : creativeTab.getDisplayItems()) {
                addToIndex(unique, stack, context);
            }
        }
        // Предметы, которых нет в творческих вкладках (могила и т. п.), тоже попадают в указатель.
        for (Item item : BuiltInRegistries.ITEM) {
            if (TrailCraft.MODID.equals(BuiltInRegistries.ITEM.getKey(item).getNamespace())) {
                addToIndex(unique, item.getDefaultInstance(), context);
            }
        }
        List<IndexEntry> withSubtitle = new ArrayList<>();
        Map<String, Integer> titleCounts = new HashMap<>();
        for (IndexEntry entry : unique.values()) {
            titleCounts.merge(entry.title(), 1, Integer::sum);
        }
        for (IndexEntry entry : unique.values()) {
            String rowTitle = entry.title();
            if (titleCounts.getOrDefault(entry.title(), 0) > 1) {
                String suffix = firstLine(entry.description());
                if (suffix.isEmpty()) {
                    suffix = BuiltInRegistries.ITEM.getKey(entry.stack().getItem()).getPath();
                }
                rowTitle = entry.title() + " — " + suffix;
            }
            withSubtitle.add(new IndexEntry(entry.title(), rowTitle, entry.stack(), entry.description(), entry.search()));
        }
        withSubtitle.sort(Comparator.comparing(IndexEntry::rowTitle, String.CASE_INSENSITIVE_ORDER));
        index = List.copyOf(withSubtitle);
        refreshFilter(false);
    }

    private void addToIndex(Map<String, IndexEntry> unique, ItemStack stack, Item.TooltipContext context) {
        if (stack.isEmpty() || minecraft == null) {
            return;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!TrailCraft.MODID.equals(id.getNamespace())) {
            return;
        }
        String title = stack.getHoverName().getString();
        List<Component> tooltip = stack.getTooltipLines(context, minecraft.player, TooltipFlag.Default.NORMAL);
        StringBuilder description = new StringBuilder();
        for (int i = 1; i < tooltip.size(); i++) {
            String line = tooltip.get(i).getString();
            if (line.isBlank()) {
                continue;
            }
            if (description.length() > 0) {
                description.append('\n');
            }
            description.append(line);
        }
        String text = description.toString();
        String key = id + "|" + title + "|" + text;
        if (unique.containsKey(key)) {
            return;
        }
        String search = (title + "\n" + text).toLowerCase(Locale.ROOT);
        unique.put(key, new IndexEntry(title, title, stack.copy(), text, search));
    }

    private static String firstLine(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        int newline = text.indexOf('\n');
        return newline < 0 ? text : text.substring(0, newline);
    }

    private void refreshFilter(boolean resetSelection) {
        if (!indexBuilt) {
            filtered = List.of();
            return;
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        filtered = needle.isEmpty() ? index : index.stream().filter(entry -> entry.search().contains(needle)).toList();
        if (resetSelection) {
            selected = 0;
            listScroll = 0;
            textScroll = 0;
        }
        if (filtered.isEmpty()) {
            selected = 0;
        } else {
            selected = Mth.clamp(selected, 0, filtered.size() - 1);
        }
        listScroll = 0;
    }

    // === Текущая запись ===

    private int entryCount() {
        if (tab == indexTab()) {
            return filtered.size();
        }
        return tab < chapters.size() ? chapters.get(tab).entries().size() : 0;
    }

    private String entryTitle(int index) {
        if (tab == indexTab()) {
            return filtered.isEmpty() ? "" : filtered.get(Mth.clamp(index, 0, filtered.size() - 1)).rowTitle();
        }
        GuideBook.Chapter chapter = chapters.get(tab);
        if (chapter.entries().isEmpty()) {
            return "";
        }
        return chapter.entries().get(Mth.clamp(index, 0, chapter.entries().size() - 1)).title();
    }

    private ItemStack entryIcon(int index) {
        if (tab == indexTab()) {
            return filtered.isEmpty() ? ItemStack.EMPTY : filtered.get(Mth.clamp(index, 0, filtered.size() - 1)).stack();
        }
        GuideBook.Chapter chapter = chapters.get(tab);
        if (chapter.entries().isEmpty()) {
            return ItemStack.EMPTY;
        }
        return chapter.entries().get(Mth.clamp(index, 0, chapter.entries().size() - 1)).icon();
    }

    /** Заголовок и текст открытой записи для правой страницы. */
    private String[] currentArticle() {
        if (tab == indexTab()) {
            if (filtered.isEmpty()) {
                return new String[]{"", ""};
            }
            IndexEntry entry = filtered.get(Mth.clamp(selected, 0, filtered.size() - 1));
            String text = entry.description().isEmpty()
                    ? Component.translatable("gui.trailcraft.guidebook.no_description").getString()
                    : entry.description();
            return new String[]{entry.title(), text};
        }
        GuideBook.Chapter chapter = chapters.get(tab);
        if (chapter.entries().isEmpty()) {
            return new String[]{"", ""};
        }
        GuideBook.Entry entry = chapter.entries().get(Mth.clamp(selected, 0, chapter.entries().size() - 1));
        return new String[]{entry.title(), String.join("\n", entry.paragraphs())};
    }

    private void updateWrappedText(boolean force) {
        String[] article = currentArticle();
        int width = wrapWidth();
        if (!force && wrappedWidth == width && wrappedTab == tab && wrappedSelected == selected
                && wrappedText.equals(article[1])) {
            return;
        }
        wrappedWidth = width;
        wrappedTab = tab;
        wrappedSelected = selected;
        wrappedText = article[1];
        List<FormattedCharSequence> lines = new ArrayList<>();
        boolean gap = tab != indexTab(); // в статьях абзацы разделяем пустой строкой, в подсказке — нет
        for (String paragraph : article[1].split("\n", -1)) {
            if (paragraph.isBlank()) {
                if (!lines.isEmpty()) {
                    lines.add(FormattedCharSequence.EMPTY);
                }
                continue;
            }
            if (gap && !lines.isEmpty()) {
                lines.add(FormattedCharSequence.EMPTY);
            }
            lines.addAll(font.split(Component.literal(paragraph), width));
        }
        textLines = lines;
    }

    // === Отрисовка ===

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (minecraft == null || minecraft.player == null) {
            return;
        }
        layout();
        if (tab == indexTab()) {
            ensureIndex();
        }
        // Фон: затемнение с лёгким тёплым оттенком, как у книги.
        g.fillGradient(0, 0, width, height, 0xE0140E08, 0xF5030201);
        drawBook(g);
        drawTabs(g, mouseX, mouseY);
        drawLeftPage(g, mouseX, mouseY);
        drawRightPage(g, mouseX, mouseY);
        drawClose(g, mouseX, mouseY);
        drawTooltips(g, mouseX, mouseY);
    }

    private void drawBook(GuiGraphics g) {
        int cx = bookX - 5, cy = bookY - 5, cw = bookW + 10, ch = bookH + 10;
        g.fill(cx + 3, cy + 3, cx + cw + 3, cy + ch + 3, 0x80000000);
        g.fill(cx, cy, cx + cw, cy + ch, 0xFF120C07);
        g.fill(cx + 1, cy + 1, cx + cw - 1, cy + ch - 1, 0xFF5B3A1E);
        g.fill(cx + 3, cy + 3, cx + cw - 3, cy + ch - 3, 0xFF4A2E17);
        // Уголки обложки
        int corner = 0xFFB08A3E;
        g.fill(cx + 1, cy + 1, cx + 8, cy + 3, corner);
        g.fill(cx + 1, cy + 1, cx + 3, cy + 8, corner);
        g.fill(cx + cw - 8, cy + 1, cx + cw - 1, cy + 3, corner);
        g.fill(cx + cw - 3, cy + 1, cx + cw - 1, cy + 8, corner);
        g.fill(cx + 1, cy + ch - 3, cx + 8, cy + ch - 1, corner);
        g.fill(cx + 1, cy + ch - 8, cx + 3, cy + ch - 1, corner);
        g.fill(cx + cw - 8, cy + ch - 3, cx + cw - 1, cy + ch - 1, corner);
        g.fill(cx + cw - 3, cy + ch - 8, cx + cw - 1, cy + ch - 1, corner);

        drawPage(g, leftX(), bookY, pageSizeW, bookH);
        drawPage(g, rightX(), bookY, pageSizeW, bookH);

        // Корешок и тень от него на страницах
        g.fill(bookX + pageSizeW, bookY + 1, bookX + pageSizeW + SPINE_W, bookY + bookH - 1, 0xFF1E130B);
        g.fill(bookX + pageSizeW + 2, bookY + 2, bookX + pageSizeW + 4, bookY + bookH - 2, 0xFF4A2E17);
        g.fill(bookX + pageSizeW + SPINE_W - 4, bookY + 2, bookX + pageSizeW + SPINE_W - 2, bookY + bookH - 2, 0xFF4A2E17);
        for (int i = 0; i < 6; i++) {
            int alpha = 28 - i * 4;
            g.fill(leftX() + pageSizeW - 1 - i, bookY + 3, leftX() + pageSizeW - i, bookY + bookH - 3, alpha << 24);
            g.fill(rightX() + i, bookY + 3, rightX() + i + 1, bookY + bookH - 3, alpha << 24);
        }
    }

    private void drawPage(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0x80000000);
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF2C1B0E);
        g.fill(x, y, x + w, y + h, PAGE_EDGE);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, PAGE);
        g.fill(x + 2, y + 2, x + w - 2, y + 3, 0x40FFFFFF);
    }

    private void drawTabs(GuiGraphics g, int mouseX, int mouseY) {
        int hovered = tabAt(mouseX, mouseY);
        for (int i = 0; i < tabCount(); i++) {
            int x = tabX, y = tabY(i), h = tabHeight();
            boolean current = i == tab;
            boolean hover = i == hovered;
            g.fill(x + 1, y + 1, x + TAB_W + 1, y + h + 1, 0x60000000);
            g.fill(x, y, x + TAB_W, y + h, 0xFF140D08);
            g.fill(x + 1, y + 1, x + TAB_W - 1, y + h - 1,
                    current ? 0xFF7B4F26 : hover ? 0xFF6B4321 : 0xFF3D2714);
            if (current) {
                g.fill(x + 1, y + 1, x + 3, y + h - 1, 0xFFD6A84A);
            }
            ItemStack icon = tabIcon(i);
            if (!icon.isEmpty()) {
                int iconY = y + (h - 16) / 2;
                g.renderItem(icon, x + 4, iconY);
            }
        }
    }

    private void drawLeftPage(GuiGraphics g, int mouseX, int mouseY) {
        int x = leftX() + PAGE_PAD;
        int top = pageTop();
        int w = pageSizeW - PAGE_PAD * 2;
        g.drawString(font, tabTitle(tab), x, top, ACCENT, false);
        g.fill(x, top + 12, x + w, top + 13, SEPARATOR);

        if (tab == indexTab()) {
            ensureIndex();
            drawSearch(g, x, searchY(), w);
        }

        int count = entryCount();
        if (count == 0) {
            String empty = tab == indexTab()
                    ? Component.translatable("gui.trailcraft.guidebook.empty").getString()
                    : Component.translatable("gui.trailcraft.guidebook.no_items").getString();
            g.drawString(font, empty, x, listTop() + 4, MUTED, false);
        } else {
            int visible = visibleRows();
            listScroll = Mth.clamp(listScroll, 0, Math.max(0, count - visible));
            int rowW = rowWidth();
            for (int row = 0; row < visible; row++) {
                int index = listScroll + row;
                if (index >= count) {
                    break;
                }
                int rowY = listTop() + row * ROW_H;
                boolean hovered = mouseX >= x && mouseX < x + rowW && mouseY >= rowY && mouseY < rowY + ROW_H;
                boolean isSelected = index == selected;
                if (isSelected) {
                    g.fill(x - 1, rowY, x + rowW + 1, rowY + ROW_H, ROW_SELECTED);
                    g.fill(x - 1, rowY, x, rowY + ROW_H, ACCENT);
                } else if (hovered) {
                    g.fill(x - 1, rowY, x + rowW + 1, rowY + ROW_H, ROW_HOVER);
                }
                ItemStack icon = entryIcon(index);
                if (!icon.isEmpty()) {
                    g.renderItem(icon, x + 1, rowY + 1);
                }
                String label = font.plainSubstrByWidth(entryTitle(index), Math.max(10, rowW - 23));
                g.drawString(font, label, x + 21, rowY + 5, TEXT, false);
            }
            drawScrollbar(g, x + w - 3, listTop(), visible * ROW_H, count, visible, listScroll);
        }

        // Нижняя строка: для указателя — сколько найдено, по центру — номер страницы.
        if (tab == indexTab()) {
            String found = Component.translatable("gui.trailcraft.guidebook.found", count).getString();
            g.drawString(font, found, x, bookY + bookH - 14, MUTED, false);
        }
        String pageNumber = String.valueOf(tab * 2 + 1);
        g.drawString(font, pageNumber, leftX() + pageSizeW - PAGE_PAD - font.width(pageNumber),
                bookY + bookH - 14, MUTED, false);
    }

    private void drawSearch(GuiGraphics g, int x, int y, int w) {
        g.fill(x - 1, y - 1, x + w + 1, y + SEARCH_H + 1, 0xFF7A5E3A);
        g.fill(x, y, x + w, y + SEARCH_H, 0xFFEADCB8);
        String shown;
        int color;
        if (query.isEmpty()) {
            shown = Component.translatable("gui.trailcraft.guidebook.search").getString();
            color = 0xFF9A8260;
        } else {
            shown = font.plainSubstrByWidth(query, Math.max(8, w - 12), true);
            color = TEXT;
        }
        g.drawString(font, shown, x + 4, y + 3, color, false);
        // Курсор мигает, пока вкладка указателя открыта: поиск всегда активен.
        if ((Util.getMillis() / 500) % 2 == 0) {
            int cursorX = x + 4 + (query.isEmpty() ? 0 : font.width(shown));
            g.fill(cursorX, y + 2, cursorX + 1, y + SEARCH_H - 2, 0xFF5B3A1E);
        }
    }

    private void drawRightPage(GuiGraphics g, int mouseX, int mouseY) {
        int x = rightX() + PAGE_PAD;
        int top = pageTop();
        int w = pageSizeW - PAGE_PAD * 2;
        String[] article = currentArticle();
        if (article[0].isEmpty()) {
            return;
        }
        updateWrappedText(false);
        ItemStack icon = tab == indexTab()
                ? (filtered.isEmpty() ? ItemStack.EMPTY : filtered.get(Mth.clamp(selected, 0, filtered.size() - 1)).stack())
                : (chapters.get(tab).entries().isEmpty() ? ItemStack.EMPTY
                : chapters.get(tab).entries().get(Mth.clamp(selected, 0, chapters.get(tab).entries().size() - 1)).icon());
        if (!icon.isEmpty()) {
            g.renderItem(icon, x, top);
        }
        String title = font.plainSubstrByWidth(article[0], Math.max(20, w - 22));
        g.drawString(font, title, x + 22, top + 4, ACCENT, false);
        g.fill(x, top + 21, x + w, top + 22, SEPARATOR);

        int bodyTop = top + 29;
        int bodyBottom = bookY + bookH - 18;
        int maxLines = Math.max(1, (bodyBottom - bodyTop) / LINE_H);
        int maxScroll = Math.max(0, textLines.size() - maxLines);
        textScroll = Mth.clamp(textScroll, 0, maxScroll);
        int y = bodyTop;
        int lineIndex = 0;
        for (int i = textScroll; i < textLines.size() && lineIndex < maxLines; i++, lineIndex++, y += LINE_H) {
            FormattedCharSequence line = textLines.get(i);
            if (line != FormattedCharSequence.EMPTY) {
                g.drawString(font, line, x, y, TEXT, false);
            }
        }
        drawScrollbar(g, x + w - 3, bodyTop, maxLines * LINE_H, textLines.size(), maxLines, textScroll);

        String pageNumber = String.valueOf(tab * 2 + 2);
        g.drawString(font, pageNumber, rightX() + pageSizeW - PAGE_PAD - font.width(pageNumber),
                bookY + bookH - 14, MUTED, false);
    }

    private void drawScrollbar(GuiGraphics g, int x, int top, int height, int total, int visible, int scroll) {
        if (total <= visible || height <= 0) {
            return;
        }
        g.fill(x, top, x + 3, top + height, SCROLL_TRACK);
        int thumb = Math.max(10, height * visible / total);
        int maxScroll = Math.max(1, total - visible);
        int thumbY = top + (height - thumb) * scroll / maxScroll;
        g.fill(x, thumbY, x + 3, thumbY + thumb, SCROLL_THUMB);
    }

    private void drawClose(GuiGraphics g, int mouseX, int mouseY) {
        boolean hover = isOverClose(mouseX, mouseY);
        int color = hover ? 0xFFC8784A : 0xFF7A5B3A;
        int x = bookX + bookW - 15, y = bookY + 3;
        for (int i = 0; i < 8; i++) {
            g.fill(x + i, y + i, x + i + 1, y + i + 1, color);
            g.fill(x + 7 - i, y + i, x + 8 - i, y + i + 1, color);
        }
    }

    private void drawTooltips(GuiGraphics g, int mouseX, int mouseY) {
        int hoveredTab = tabAt(mouseX, mouseY);
        if (hoveredTab >= 0) {
            g.renderTooltip(font, Component.literal(tabTitle(hoveredTab)), mouseX, mouseY);
        } else if (isOverClose(mouseX, mouseY)) {
            g.renderTooltip(font, Component.translatable("gui.trailcraft.guidebook.close"), mouseX, mouseY);
        }
    }

    // === Ввод ===

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (isOverClose(mouseX, mouseY)) {
                onClose();
                return true;
            }
            int tabIndex = tabAt(mouseX, mouseY);
            if (tabIndex >= 0) {
                selectTab(tabIndex);
                return true;
            }
            int row = rowAt(mouseX, mouseY);
            if (row >= 0) {
                openEntry(row);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** Строка списка под курсором (номер в текущем списке) или -1. */
    private int rowAt(double mouseX, double mouseY) {
        if (!isOverLeftPage(mouseX, mouseY)) {
            return -1;
        }
        int x = leftX() + PAGE_PAD;
        if (mouseX < x || mouseX >= x + rowWidth()) {
            return -1;
        }
        int row = (int) ((mouseY - listTop()) / ROW_H);
        if (row < 0 || row >= visibleRows()) {
            return -1;
        }
        int index = listScroll + row;
        return index < entryCount() ? index : -1;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY == 0) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        int step = (int) Math.signum(scrollY);
        if (isOverLeftPage(mouseX, mouseY)) {
            int max = Math.max(0, entryCount() - visibleRows());
            listScroll = Mth.clamp(listScroll - step, 0, max);
            return true;
        }
        if (isOverRightPage(mouseX, mouseY)) {
            updateWrappedText(false);
            int maxLines = Math.max(1, (bookY + bookH - 18 - (pageTop() + 29)) / LINE_H);
            int max = Math.max(0, textLines.size() - maxLines);
            textScroll = Mth.clamp(textScroll - step, 0, max);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        if (keyCode == 264) {
            moveSelection(1);
            return true;
        }
        if (keyCode == 265) {
            moveSelection(-1);
            return true;
        }
        if (tab == indexTab() && keyCode == 259) {
            if (!query.isEmpty()) {
                query = query.substring(0, query.offsetByCodePoints(query.length(), -1));
                changeQuery();
            }
            return true;
        }
        if (keyCode == 266) {
            listScroll = Math.max(0, listScroll - visibleRows());
            return true;
        }
        if (keyCode == 267) {
            listScroll = Math.min(Math.max(0, entryCount() - visibleRows()), listScroll + visibleRows());
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (tab == indexTab() && !Character.isISOControl(codePoint) && query.length() < 64) {
            query += codePoint;
            changeQuery();
            return true;
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
