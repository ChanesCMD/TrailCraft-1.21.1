package io.github.ChanesCMD.trailcraft.client.gui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.ChanesCMD.trailcraft.TrailCraft;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Содержимое гайдбука, загруженное из {@code assets/trailcraft/guidebook/<язык>.json}.
 * Текст статьи разбит на абзацы (в JSON — строки через {@code \n}), иконки — id предметов.
 * Если файла выбранного языка нет, берётся английский; если нет и его — книга остаётся
 * с одной вводной статьёй, чтобы экран не падал.
 */
public final class GuideBook {
    /** Статья: заголовок, иконка и абзацы текста. */
    public record Entry(String id, String title, ItemStack icon, List<String> paragraphs) {}

    /** Глава-вкладка. */
    public record Chapter(String id, String title, ItemStack icon, List<Entry> entries) {}

    private static final String PATH = "/assets/trailcraft/guidebook/";

    private static GuideBook cached;
    private static String cachedLanguage;

    private final List<Chapter> chapters;

    private GuideBook(List<Chapter> chapters) {
        this.chapters = List.copyOf(chapters);
    }

    public List<Chapter> chapters() {
        return chapters;
    }

    /** Книга для текущего языка интерфейса (кэшируется до смены языка). */
    public static GuideBook get() {
        Minecraft mc = Minecraft.getInstance();
        String language = mc.getLanguageManager().getSelected();
        if (cached == null || !language.equals(cachedLanguage)) {
            GuideBook book = read(language);
            if (book == null) {
                book = read("en_us");
            }
            if (book == null) {
                book = fallback();
            }
            cached = book;
            cachedLanguage = language;
        }
        return cached;
    }

    /** Сбрасывает кэш (например, после перезагрузки ресурсов). */
    public static void clearCache() {
        cached = null;
        cachedLanguage = null;
    }

    private static GuideBook read(String language) {
        InputStream stream = GuideBook.class.getResourceAsStream(PATH + language + ".json");
        if (stream == null) {
            return null;
        }
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray chapterArray = root.getAsJsonArray("chapters");
            List<Chapter> chapters = new ArrayList<>();
            for (JsonElement chapterElement : chapterArray) {
                JsonObject chapterObject = chapterElement.getAsJsonObject();
                List<Entry> entries = new ArrayList<>();
                if (chapterObject.has("entries")) {
                    for (JsonElement entryElement : chapterObject.getAsJsonArray("entries")) {
                        JsonObject entryObject = entryElement.getAsJsonObject();
                        entries.add(new Entry(
                                string(entryObject, "id"),
                                string(entryObject, "title"),
                                icon(string(entryObject, "icon")),
                                paragraphs(entryObject.get("text"))));
                    }
                }
                chapters.add(new Chapter(
                        string(chapterObject, "id"),
                        string(chapterObject, "title"),
                        icon(string(chapterObject, "icon")),
                        entries));
            }
            return new GuideBook(chapters);
        } catch (Exception e) {
            TrailCraft.LOGGER.error("Не удалось прочитать гайдбук {}", language, e);
            return null;
        }
    }

    private static List<String> paragraphs(JsonElement element) {
        List<String> result = new ArrayList<>();
        if (element == null || element.isJsonNull()) {
            return result;
        }
        if (element.isJsonArray()) {
            for (JsonElement line : element.getAsJsonArray()) {
                if (line.isJsonPrimitive()) {
                    result.add(line.getAsString());
                }
            }
        } else if (element.isJsonPrimitive()) {
            result.add(element.getAsString());
        }
        return result;
    }

    private static String string(JsonObject object, String key) {
        return object.has(key) && !object.get(key).isJsonNull() ? object.get(key).getAsString() : "";
    }

    /**
     * Иконка по id предмета. Для отсутствующего id возвращается книга: гайдбук остаётся
     * читаемым, даже если вещь переименовали или удалили.
     */
    public static ItemStack icon(String id) {
        if (id != null && !id.isBlank()) {
            ResourceLocation location = ResourceLocation.tryParse(id.toLowerCase(Locale.ROOT));
            if (location != null) {
                Item item = BuiltInRegistries.ITEM.get(location);
                if (item != Items.AIR) {
                    return new ItemStack(item);
                }
            }
        }
        return new ItemStack(Items.BOOK);
    }

    private static GuideBook fallback() {
        Entry entry = new Entry("intro", "TrailCraft", new ItemStack(Items.BOOK),
                List.of("Guidebook content could not be loaded."));
        return new GuideBook(List.of(new Chapter("start", "Guidebook", new ItemStack(Items.BOOK), List.of(entry))));
    }
}
