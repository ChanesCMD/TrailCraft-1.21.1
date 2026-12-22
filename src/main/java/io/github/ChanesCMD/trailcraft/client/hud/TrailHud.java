package io.github.ChanesCMD.trailcraft.client.hud;

import io.github.ChanesCMD.trailcraft.climate.ClimateEvents;
import io.github.ChanesCMD.trailcraft.ServerConfig;
import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.calendar.Calendar;
import io.github.ChanesCMD.trailcraft.client.ClientConfig;
import io.github.ChanesCMD.trailcraft.client.ClientGear;
import io.github.ChanesCMD.trailcraft.client.Coords;
import io.github.ChanesCMD.trailcraft.client.map.Minimap;
import io.github.ChanesCMD.trailcraft.client.gui.TrailInventoryScreen;
import io.github.ChanesCMD.trailcraft.client.voice.VoiceClient;
import io.github.ChanesCMD.trailcraft.client.voice.VoiceHeads;
import io.github.ChanesCMD.trailcraft.health.BodyHealth;
import io.github.ChanesCMD.trailcraft.init.ModEffects;
import io.github.ChanesCMD.trailcraft.health.BodyHealth.Part;
import io.github.ChanesCMD.trailcraft.stamina.Stamina;
import io.github.ChanesCMD.trailcraft.stamina.StaminaEvents;
import io.github.ChanesCMD.trailcraft.water.WaterEvents;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.ArrayList;
import java.util.List;

/**
 * HUD по ТЗ (раздел 4): вместо сердечек — еда (морковки), над ней вместо брони — выносливость, вместо еды — вода,
 * над ней — кислород; слева от хотбара — модульное HP. Значки 9×9 с шагом 8, как в ванилле.
 * Уровень брони не выводится: его показывает подсказка каждого предмета брони.
 */
@EventBusSubscriber(modid = TrailCraft.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class TrailHud {
    /** Цели температуры в HUD: внешняя (без одежды) и с одеждой; сглаженные значения. */
    private static int temperatureTick = -1;
    private static float temperatureTarget, temperatureTargetInner, shownTemperature = Float.NaN, shownInner = Float.NaN;
    /** Внешняя температура без одежды — на неё смотрит иконка. */
    private static float felt;
    private static int feltTick = -1;
    private static float shownFelt = Float.NaN;
    /** За сколько тиков сглаживание догоняет цель (примерно 2 с). */
    private static final float SMOOTH_TICKS = 40f;
    private static final float SNOW_LIMIT = -15f, MILD_COLD = 10f, MILD_HEAT = 25f, FIRE_LIMIT = 35f;
    private static final ResourceLocation TEMP_SNOW = ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "textures/gui/temperature_snowflake.png");
    private static final ResourceLocation TEMP_SNOW_SMALL = ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "textures/gui/temperature_snowflake_small.png");
    private static final ResourceLocation TEMP_FIRE = ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "textures/gui/temperature_fire_anim.png");
    private static final ResourceLocation TEMP_FIRE_SMALL = ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "textures/gui/temperature_fire_small.png");
    private static final int FIRE_FRAMES = 8, FIRE_BIG_FRAME_MS = 200;
    private static final int ROW = 10, STEP = 8;
    /** Цвета частей тела по состоянию (ТЗ, 4.1) и контур. */
    private static final int OUTLINE = 0xFF1A1A1A, DESTROYED_OUTLINE = 0xFF6A6A6A;

    @SubscribeEvent
    public static void onRegisterLayers(RegisterGuiLayersEvent event) {
        event.replaceLayer(VanillaGuiLayers.PLAYER_HEALTH, TrailHud::renderFoodAndBody);
        event.replaceLayer(VanillaGuiLayers.ARMOR_LEVEL, TrailHud::renderStamina);
        event.replaceLayer(VanillaGuiLayers.FOOD_LEVEL, TrailHud::renderWater);
        event.replaceLayer(VanillaGuiLayers.AIR_LEVEL, TrailHud::renderAir);
        event.registerBelow(VanillaGuiLayers.CHAT, ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "voice_heads"), TrailHud::renderVoiceHeads);
        event.registerBelow(VanillaGuiLayers.CHAT, ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "map_and_date"), TrailHud::renderMapAndDate);
    }

    /**
     * replaceLayer заменяет слой целиком вместе с условиями ванильных групп (NeoForge их разворачивает),
     * поэтому проверяем их сами: интерфейс не скрыт и игрок может получать урон (не креатив и не наблюдатель).
     */
    private static boolean visible(Minecraft mc) {
        return !mc.options.hideGui && mc.gameMode != null && mc.gameMode.canHurtPlayer();
    }

    /**
     * Головы голосового чата у левого края (x=6, y=20+20·i), когда в нём хотя бы двое; если миникарта или дата стоят
     * в левом верхнем углу — правее них. Пока открыт инвентарь, головы нарисованы там (слева от панели), а здесь их нет.
     */
    private static void renderVoiceHeads(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.hideGui && !(mc.screen instanceof TrailInventoryScreen) && VoiceClient.showHeads()) {
            int x = 6;
            if (ClientConfig.minimapCorner() == ClientConfig.Corner.TOP_LEFT) {
                boolean map = ClientGear.hasAtlas() && ClientConfig.minimapEnabled();
                x += Math.max(map ? Minimap.size() : 0, ClientGear.hasCalendar() || ClientGear.hasAtlas()
                        || ClientGear.hasChronometer() || ClientGear.hasGps() ? 110 : 0) + 6;
            }
            VoiceHeads.column(g, x, 20, VoiceClient.heads());
        }
    }

    /**
     * Миникарта (если в рюкзаке атлас и она включена) в выбранном углу экрана (отступ 6); рядом с ней строки:
     * биом и координаты (с атласом, если включены), дата «Год N · Сезон, день» и время (с календарём). В верхних
     * углах строки под картой, в нижних над ней; в правых углах прижаты к правому краю.
     */
    private static void renderMapAndDate(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) {
            return;
        }
        ClientConfig.Corner corner = ClientConfig.minimapCorner();
        boolean atlas = ClientGear.hasAtlas(), showMap = atlas && ClientConfig.minimapEnabled();
        int size = Minimap.size();
        List<Component> lines = new ArrayList<>();
        if (atlas && ClientConfig.minimapBiome()) {
            lines.add(player.level().getBiome(player.blockPosition()).unwrapKey()
                    .map(key -> (Component) Component.translatable(Util.makeDescriptionId("biome", key.location())))
                    .orElse(Component.empty()));
        }
        // Координаты видны и без атласа; точность — по приборам на поясе (Coords)
        if (ClientConfig.minimapCoords()) {
            lines.add(Component.literal(Coords.of(player.getBlockX(), player.getBlockY(), player.getBlockZ())));
        }
        ClientConfig.DateMode dateMode = ClientConfig.dateMode();
        boolean nether = player.level().dimension() == net.minecraft.world.level.Level.NETHER;
        // дата — с календарём в рюкзаке, время — с хронометром (или GPS) на поясе;
        // в аду время не показываем, но координаты остаются точными, как на поверхности
        boolean clock = (ClientGear.hasChronometer() || ClientGear.hasGps()) && !nether;
        if (!nether && (ClientGear.hasCalendar() || clock) && dateMode != ClientConfig.DateMode.OFF) {
            Calendar date = Calendar.of(player.level().getDayTime(), ServerConfig.daysPerSeason());
            if (dateMode.showDate() && ClientGear.hasCalendar()) {
                Component season = Component.translatable(date.season().translationKey())
                        .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(seasonTextColor(date.season()))));
                lines.add(Component.translatable("gui.trailcraft.hud.date", date.year(), season, date.dayOfSeason()));
            }
            if (dateMode.showTime() && clock) {
                lines.add(Component.literal(date.time()));
            }
        }
        // внешняя температура (без одежды) и в одежде — раз в секунду; переход плавный
        if (temperatureTick < 0 || Math.abs(player.tickCount - temperatureTick) >= 20) {
            temperatureTick = player.tickCount;
            temperatureTarget = ClimateEvents.outer(player);
            temperatureTargetInner = ClimateEvents.inner(player);
            if (Float.isNaN(shownTemperature)) {
                shownTemperature = temperatureTarget;
                shownInner = temperatureTargetInner;
            }
        }
        shownTemperature = smooth(shownTemperature, temperatureTarget, delta);
        shownInner = smooth(shownInner, temperatureTargetInner, delta);
        lines.add(Component.translatable("gui.trailcraft.hud.temperature",
                Math.round(shownTemperature), Math.round(shownInner)));
        int textH = lines.size() * 10, gap = showMap && textH > 0 ? 3 : 0;
        int blockH = (showMap ? size : 0) + gap + textH;
        int top = corner.bottom() ? g.guiHeight() - 6 - blockH : 6;
        int mapY = corner.bottom() ? top + textH + gap : top;
        int textY = corner.bottom() ? top : top + (showMap ? size : 0) + gap;
        int right = g.guiWidth() - 6;
        if (showMap) {
            Minimap.render(g, corner.left() ? 6 : right - size, mapY, player, delta.getGameTimeDeltaPartialTick(true));
        }
        for (int i = 0; i < lines.size(); i++) {
            Component line = lines.get(i);
            g.drawString(mc.font, line, corner.left() ? 6 : right - mc.font.width(line), textY + i * 10, 0xFFFFFFFF, true);
        }
    }

    /** Цвет названия сезона в дате HUD: зима — светло-голубой, весна — пастельно-розовый, лето — светло-зелёный, осень — золотисто-жёлтый. */
    private static int seasonTextColor(Calendar.Season season) {
        return switch (season) {
            case SPRING -> 0xFFB7C5;
            case SUMMER -> 0xA8E6A1;
            case AUTUMN -> 0xFFC94D;
            case WINTER -> 0xA7D8F0;
        };
    }

    /** 10 морковок слева над хотбаром; фигурка HP слева от хотбара, если здоровье не полное. */
    private static void renderFoodAndBody(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !visible(mc)) {
            return;
        }
        int[] colors = player.hasEffect(MobEffects.HUNGER) ? HudIcons.HUNGER_COLORS : HudIcons.FOOD_COLORS;
        // Ряд еды с насыщением, истощением и тем, что даст еда в руке (FoodOverlay, как AppleSkin)
        FoodOverlay.render(g, player, g.guiWidth() / 2 - 91, g.guiHeight() - mc.gui.leftHeight, STEP, colors);
        mc.gui.leftHeight += ROW;
        if (!BodyHealth.isFull(player)) {
            // От верха ряда еды до низа хотбара — 39 px, фигурка 35; при предмете в левой руке отступаем от слота.
            int bodyX = g.guiWidth() / 2 - 91 - 6 - 18;
            if (!player.getOffhandItem().isEmpty()) {
                bodyX -= 20;
            }
            renderBody(g, bodyX, g.guiHeight() - 37, player);
        }
    }

    /** Выносливость над едой, только пока она не полная; потраченные деления видны. */
    private static void renderStamina(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !visible(mc)) {
            return;
        }
        float stamina = StaminaEvents.get(player);
        if (stamina >= Stamina.MAX) {
            return;
        }
        drawLeftRow(g, mc, HudIcons.BOLT, HudIcons.STAMINA, Mth.ceil(stamina / Stamina.MAX * 20));
    }

    /** 10 капель справа над хотбаром, заполняются справа налево. Верхом на животном — его здоровье, как в ванилле. */
    private static void renderWater(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !visible(mc) || player.getVehicle() instanceof LivingEntity vehicle && vehicle.showVehicleHealth()) {
            return;
        }
        FoodOverlay.renderThirst(g, g.guiWidth() / 2 + 91, g.guiHeight() - mc.gui.rightHeight, STEP);
        int rowY = g.guiHeight() - mc.gui.rightHeight;
        int[] colors = player.hasEffect(ModEffects.SALT_THIRST) ? HudIcons.SALT_WATER : HudIcons.WATER;
        drawRightRow(g, mc, HudIcons.DROP, colors, WaterEvents.get(player));
        renderTemperature(g, player, rowY, delta);
    }

    /** Иконка температуры между рядами еды и воды (16×16, по центру промежутка). */
    private static void renderTemperature(GuiGraphics g, Player player, int rowY, DeltaTracker delta) {
        if (feltTick < 0 || Math.abs(player.tickCount - feltTick) >= 10) {
            feltTick = player.tickCount;
            felt = ClimateEvents.outer(player);
        }
        if (Float.isNaN(shownFelt)) {
            shownFelt = felt;
        }
        shownFelt = smooth(shownFelt, felt, delta);
        boolean bigCold = shownFelt <= SNOW_LIMIT;
        boolean cold = shownFelt < MILD_COLD;
        boolean hot = shownFelt > MILD_HEAT;
        boolean bigHeat = shownFelt > FIRE_LIMIT;
        if (!cold && !hot) {
            // третья фаза (норма) — пусто
            return;
        }
        ResourceLocation texture;
        int drawSize, frameSize, texHeight, frameMs = 0;
        if (cold) {
            texture = bigCold ? TEMP_SNOW : TEMP_SNOW_SMALL;
            drawSize = 16;
            frameSize = 16;
            texHeight = 16;
        } else {
            texture = bigHeat ? TEMP_FIRE : TEMP_FIRE_SMALL;
            drawSize = bigHeat ? 16 : 8;
            frameSize = bigHeat ? 16 : 8;
            texHeight = bigHeat ? 16 * FIRE_FRAMES : 8;
            frameMs = bigHeat ? FIRE_BIG_FRAME_MS : 0;
        }
        int sx = 0, sy = 0;
        if (cold) {
            // большая снежинка трясётся всегда, маленькая — изредка
            if (bigCold || player.tickCount % 80 < 12) {
                sx = player.tickCount % 3 - 1;
                sy = (player.tickCount / 2) % 3 - 1;
            }
        } else if (hot) {
            // жарко — плывёт, как мираж
            double t = (player.tickCount + delta.getGameTimeDeltaPartialTick(true)) * 0.55;
            sx = (int) Math.round(Math.sin(t) * 1.5);
            sy = (int) Math.round(Math.cos(t * 0.7));
        }
        int center = g.guiWidth() / 2;
        int gapLeft = center - 10;
        int gapRight = center + 10;
        int gap = gapRight - gapLeft;
        int slotSize = (gap & 1) == 1 ? 15 : (gap >= 16 ? 16 : 14);
        int slotX = gapLeft + (gap - slotSize) / 2;
        int slotY = rowY + (9 - slotSize) / 2;
        int x = slotX + (slotSize - drawSize) / 2 + sx;
        int y = slotY + (slotSize - drawSize) / 2 + sy;
        // снежинки поднимаем на 2 пикселя, огни — на 4
        y -= hot ? 4 : 2;
        int frame = 0;
        if (hot && bigHeat) {
            long ms = (long) player.tickCount * 50L
                    + (long) (delta.getGameTimeDeltaPartialTick(true) * 50.0);
            frame = (int) ((ms / frameMs) % FIRE_FRAMES);
        }
        g.blit(texture, x, y, 0, frame * frameSize, drawSize, drawSize, frameSize, texHeight);
    }

    /** Плавно догоняет цель: при смене биома температура не прыгает, а едет за ~2 с. */
    private static float smooth(float current, float target, DeltaTracker delta) {
        float ticks = Math.min(2f, delta.getGameTimeDeltaTicks());
        if (ticks <= 0f) {
            return current;
        }
        float blend = 1f - (float) Math.exp(-ticks / SMOOTH_TICKS);
        return current + (target - current) * blend;
    }

    /** Кислород над водой, только пока он тратится; пустые пузыри не рисуются, как в ванилле. */
    private static void renderAir(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !visible(mc)) {
            return;
        }
        int air = Math.max(0, player.getAirSupply()), max = player.getMaxAirSupply();
        if (air >= max) {
            return;
        }
        int right = g.guiWidth() / 2 + 91, y = g.guiHeight() - mc.gui.rightHeight;
        int bubbles = Mth.ceil(air * 10.0 / max);
        for (int i = 0; i < bubbles; i++) {
            HudIcons.draw(g, right - i * STEP - 9, y, HudIcons.BUBBLE, HudIcons.AIR, 2);
        }
        mc.gui.rightHeight += ROW;
    }

    /** Ряд из 10 значков слева над хотбаром, заполняется слева направо; halves — 0..20. */
    private static void drawLeftRow(GuiGraphics g, Minecraft mc, String[] icon, int[] colors, int halves) {
        int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - mc.gui.leftHeight;
        for (int i = 0; i < 10; i++) {
            HudIcons.draw(g, x + i * STEP, y, icon, colors, Mth.clamp(halves - 2 * i, 0, 2));
        }
        mc.gui.leftHeight += ROW;
    }

    /** Ряд из 10 значков справа над хотбаром, заполняется справа налево; halves — 0..20. */
    private static void drawRightRow(GuiGraphics g, Minecraft mc, String[] icon, int[] colors, int halves) {
        int right = g.guiWidth() / 2 + 91, y = g.guiHeight() - mc.gui.rightHeight;
        for (int i = 0; i < 10; i++) {
            HudIcons.draw(g, right - i * STEP - 9, y, icon, colors, Mth.clamp(halves - 2 * i, 0, 2), true);
        }
        mc.gui.rightHeight += ROW;
    }

    /** Фигурка 18×35: голова 8×8, туловище 8×12, руки 4×12, ноги 4×13, зазоры 1 px. */
    private static void renderBody(GuiGraphics g, int x, int y, Player player) {
        part(g, x + 5, y, 8, 8, BodyHealth.state(player, Part.HEAD), BodyHealth.fraction(player, Part.HEAD),
                BodyHealth.cooldown(player, Part.HEAD), BodyHealth.bandaged(player, Part.HEAD));
        part(g, x + 5, y + 9, 8, 12, BodyHealth.state(player, Part.TORSO), BodyHealth.fraction(player, Part.TORSO),
                BodyHealth.cooldown(player, Part.TORSO), false);
        part(g, x, y + 9, 4, 12, BodyHealth.state(player, Part.RIGHT_ARM), BodyHealth.fraction(player, Part.RIGHT_ARM),
                BodyHealth.cooldown(player, Part.RIGHT_ARM), BodyHealth.bandaged(player, Part.RIGHT_ARM));
        part(g, x + 14, y + 9, 4, 12, BodyHealth.state(player, Part.LEFT_ARM), BodyHealth.fraction(player, Part.LEFT_ARM),
                BodyHealth.cooldown(player, Part.LEFT_ARM), BodyHealth.bandaged(player, Part.LEFT_ARM));
        part(g, x + 5, y + 22, 4, 13, BodyHealth.state(player, Part.RIGHT_LEG), BodyHealth.fraction(player, Part.RIGHT_LEG),
                BodyHealth.cooldown(player, Part.RIGHT_LEG), BodyHealth.bandaged(player, Part.RIGHT_LEG));
        part(g, x + 9, y + 22, 4, 13, BodyHealth.state(player, Part.LEFT_LEG), BodyHealth.fraction(player, Part.LEFT_LEG),
                BodyHealth.cooldown(player, Part.LEFT_LEG), BodyHealth.bandaged(player, Part.LEFT_LEG));
    }

    /**
     * Часть тела как вертикальная полоска HP: цветная (серая/жёлтая/красная) растёт снизу вверх,
     * сверху остаётся чёрная незаполненная часть. У уничтоженной части обводка светлая и по мере
     * 90-секундного КД заменяется тёмными пикселями.
     */
    private static void part(GuiGraphics g, int x, int y, int w, int h, BodyHealth.State state, float fraction,
                             float cooldown, boolean bandaged) {
        int color = switch (state) {
            case INTACT -> 0xFF9A9A9A;
            case DAMAGED -> 0xFFE8C33A;
            case CRITICAL -> 0xFFD83A3A;
            case DESTROYED -> 0xFF111111;
            case PROSTHESIS -> 0xFF3F76E4;
        };
        boolean destroyed = state == BodyHealth.State.DESTROYED;
        outline(g, x, y, w, h, destroyed, cooldown);
        int top = y + 1, bottom = y + h - 1;
        g.fill(x + 1, top, x + w - 1, bottom, 0xFF111111);
        if (!destroyed) {
            int fill = Math.round((bottom - top) * fraction);
            if (fill > 0) {
                g.fill(x + 1, bottom - fill, x + w - 1, bottom, color);
            }
        }
        if (bandaged) {
            // Полоска бинта посередине конечности: 3 экранных пикселя на GUI scale 4 = 3/4 пикселя,
            // на чётной высоте сдвигаем вниз, чтобы она стояла ровно по центру.
            int stripY = y + (h - 3) / 2 + ((h & 1) == 0 ? 1 : 0);
            g.fill(x, stripY, x + w, stripY + 3, 0xFFC9A55A);
        }
    }

    /** Обводка: у уничтоженной части КД идёт сверху вниз по обеим боковым сторонам (светлое → тёмное). */
    private static void outline(GuiGraphics g, int x, int y, int w, int h, boolean destroyed, float cooldown) {
        int darkRows = destroyed ? Math.round(h * (1f - cooldown)) : h;
        for (int row = 0; row < h; row++) {
            int color = row < darkRows ? OUTLINE : DESTROYED_OUTLINE;
            g.fill(x, y + row, x + 1, y + row + 1, color);
            g.fill(x + w - 1, y + row, x + w, y + row + 1, color);
        }
        int topEdge = destroyed && darkRows == 0 ? DESTROYED_OUTLINE : OUTLINE;
        int bottomEdge = destroyed && cooldown > 0f ? DESTROYED_OUTLINE : OUTLINE;
        g.fill(x + 1, y, x + w - 1, y + 1, topEdge);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, bottomEdge);
    }
}
