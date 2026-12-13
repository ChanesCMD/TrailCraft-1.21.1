package io.github.ChanesCMD.trailcraft.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Разделы вкладки Create Simulated (мод Simulated из Create Aeronautics). В ванильном креативе эта вкладка
 * показывает группы «Simulated», «Aeronautics» и «Offroad»: над каждой — баннер с названием, а между
 * группами пустой ряд. Миксины Simulated патчат ванильное окно, а у TrailCraft своё, поэтому здесь те же
 * разделы читаются из Simulated через отражение (без жёсткой зависимости — без мода просто ничего не делаем)
 * и раскладываются под нашу сетку: баннер на всю ширину, предметы группы — по 20 в ряд.
 */
final class SimulatedTabSections {
    /** Один баннер раздела: ряд в списке предметов (0 — верхний) и всё, что нужно для отрисовки. */
    record Banner(int row, ResourceLocation sprite, Component title, int background, int dark, int light, boolean animate) {}

    private static final String REGISTRATE = "dev.simulated_team.simulated.registrate.SimulatedRegistrate";
    private static final String RESOURCE_MANAGERS = "dev.simulated_team.simulated.index.SimResourceManagers";
    private static final String RESOURCE_MANAGER = "dev.simulated_team.simulated.api.SimpleResourceManager";
    private static final String SERVICE = "dev.simulated_team.simulated.service.SimTabService";
    private static final String TAB = "dev.simulated_team.simulated.registrate.simulated_tab.SimulatedCreativeTab";
    private static final String SECTION = "dev.simulated_team.simulated.client.sections.SimulatedSection";
    private static final String TITLE = "dev.simulated_team.simulated.client.sections.SimulatedSection$Title";
    private static final String COLOR = "foundry.veil.api.client.color.Colorc";

    private static boolean available;
    private static Object service, sectionRegistry;
    private static Method getTab, sectionOf, getSection, drawAura, setPlaying;
    private static Method sprite, animate, sectionTitle, titleText, titleColor, titleSecondary, titleBackground, argb;

    static {
        try {
            Class<?> registrate = Class.forName(REGISTRATE);
            Class<?> managers = Class.forName(RESOURCE_MANAGERS);
            Class<?> manager = Class.forName(RESOURCE_MANAGER);
            Class<?> serviceClass = Class.forName(SERVICE);
            Class<?> tabClass = Class.forName(TAB);
            Class<?> section = Class.forName(SECTION);
            Class<?> title = Class.forName(TITLE);
            Class<?> color = Class.forName(COLOR);
            service = serviceClass.getField("INSTANCE").get(null);
            sectionRegistry = managers.getField("SIMULATED_SECTION").get(null);
            getTab = serviceClass.getMethod("getCreativeTab");
            sectionOf = registrate.getMethod("sectionOf", Item.class);
            getSection = manager.getMethod("get", ResourceLocation.class);
            drawAura = tabClass.getMethod("drawAuraText", GuiGraphics.class, Component.class,
                    int.class, int.class, int.class, int.class);
            setPlaying = tabClass.getMethod("setPlaying", ResourceLocation.class, boolean.class);
            sprite = section.getMethod("sprite");
            animate = section.getMethod("animateOnHover");
            sectionTitle = section.getMethod("title");
            titleText = title.getMethod("text");
            titleColor = title.getMethod("color");
            titleSecondary = title.getMethod("secondaryColor");
            titleBackground = title.getMethod("background");
            argb = color.getMethod("argb");
            available = true;
        } catch (Throwable ignored) {
            available = false;
        }
    }

    private SimulatedTabSections() {}

    /**
     * Если это вкладка Simulated — разложить её предметы по разделам: пустой ряд под баннер, затем предметы
     * группы по {@code columns} в ряд. Список заменяется на месте; возвращаются баннеры для отрисовки.
     * Если вкладка другая (или мода нет) — список не трогаем.
     */
    static List<Banner> decorate(CreativeModeTab tab, List<ItemStack> items, int columns) {
        if (!available || items.isEmpty() || !isSimulated(tab)) {
            return List.of();
        }
        List<ItemStack> laidOut = new ArrayList<>(items.size() + columns * 4);
        List<Banner> banners = new ArrayList<>(4);
        int index = 0;
        while (index < items.size()) {
            ResourceLocation id = section(items.get(index));
            Object section = section(id);
            if (id == null || section == null) {
                return List.of();
            }
            int end = index + 1;
            while (end < items.size() && id.equals(section(items.get(end)))) {
                end++;
            }
            // Добить ряд прошлой группы, чтобы баннер лёг на пустой ряд, а не поверх предметов.
            empty(laidOut, (columns - laidOut.size() % columns) % columns);
            int row = laidOut.size() / columns;
            empty(laidOut, columns);
            Banner banner = banner(section, row);
            if (banner != null) {
                banners.add(banner);
            }
            laidOut.addAll(items.subList(index, end));
            index = end;
        }
        items.clear();
        items.addAll(laidOut);
        return banners;
    }

    /** Отрисовать видимые баннеры поверх сетки: спрайт на всю ширину ряда, плашка и название с подсветкой. */
    static void render(GuiGraphics g, Font font, List<Banner> banners, int left, int top, int gridX, int gridY,
                       int columns, int rows, int firstRow, int mouseX, int mouseY) {
        if (!available || banners.isEmpty()) {
            return;
        }
        int width = columns * 18;
        for (Banner banner : banners) {
            int row = banner.row() - firstRow;
            if (row < 0 || row >= rows) {
                continue;
            }
            int x = left + gridX, y = top + gridY + row * 18;
            boolean hover = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + 18;
            if (banner.animate()) {
                play(banner.sprite(), hover);
            }
            g.blitSprite(banner.sprite(), x, y, width, 18);
            int textWidth = font.width(banner.title());
            g.fill(x + 2, y + 2, x + textWidth + 8, y + 16, banner.background());
            if (!aura(g, banner, x + 5, y + 5)) {
                g.drawString(font, banner.title(), x + 5, y + 5, banner.light(), false);
            }
        }
    }

    private static boolean isSimulated(CreativeModeTab tab) {
        try {
            return getTab != null && getTab.invoke(service) == tab;
        } catch (Throwable e) {
            return false;
        }
    }

    @Nullable
    private static ResourceLocation section(ItemStack stack) {
        try {
            return (ResourceLocation) sectionOf.invoke(null, stack.getItem());
        } catch (Throwable e) {
            return null;
        }
    }

    @Nullable
    private static Object section(@Nullable ResourceLocation id) {
        if (id == null) {
            return null;
        }
        try {
            return getSection.invoke(sectionRegistry, id);
        } catch (Throwable e) {
            return null;
        }
    }

    @Nullable
    private static Banner banner(Object section, int row) {
        try {
            Object title = sectionTitle.invoke(section);
            Component text = (Component) titleText.invoke(title);
            int light = (int) argb.invoke(titleColor.invoke(title));
            Object secondary = titleSecondary.invoke(title);
            int dark = secondary instanceof Optional<?> optional && optional.isPresent()
                    ? (int) argb.invoke(optional.get()) : darken(light);
            int background = (int) argb.invoke(titleBackground.invoke(title));
            boolean playOnHover = (boolean) animate.invoke(section);
            ResourceLocation texture = (ResourceLocation) sprite.invoke(section);
            return new Banner(row, texture, text, background, dark, light, playOnHover);
        } catch (Throwable e) {
            return null;
        }
    }

    private static boolean aura(GuiGraphics g, Banner banner, int x, int y) {
        try {
            drawAura.invoke(null, g, banner.title(), banner.dark(), banner.light(), x, y);
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    private static void play(ResourceLocation sprite, boolean playing) {
        try {
            setPlaying.invoke(null, sprite, playing);
        } catch (Throwable ignored) {
        }
    }

    /** Затемнение цвета для нижней части надписи (у Simulated светлый верх и тёмный низ). */
    private static int darken(int argb) {
        int a = argb >>> 24, r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        return a << 24 | (int) (r * 0.8f) << 16 | (int) (g * 0.8f) << 8 | (int) (b * 0.8f);
    }

    private static void empty(List<ItemStack> items, int count) {
        for (int i = 0; i < count; i++) {
            items.add(ItemStack.EMPTY);
        }
    }
}
