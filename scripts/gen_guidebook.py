"""Тексты гайдбука TrailCraft.

Пишет assets/trailcraft/guidebook/ru_ru.json и en_us.json. Экран гайдбука
(client/gui/GuideBookScreen) читает эти файлы при открытии книги, поэтому
текст можно править здесь и перезапускать скрипт.

Запуск из корня проекта: python scripts/gen_guidebook.py
"""
import json
import os

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "trailcraft", "guidebook")


def entry(entry_id, icon, ru_title, en_title, ru_text, en_text):
    return {
        "id": entry_id,
        "icon": icon,
        "title": {"ru_ru": ru_title, "en_us": en_title},
        "text": {"ru_ru": ru_text, "en_us": en_text},
    }


def chapter(chapter_id, icon, ru_title, en_title, entries):
    return {
        "id": chapter_id,
        "icon": icon,
        "title": {"ru_ru": ru_title, "en_us": en_title},
        "entries": entries,
    }


CHAPTERS = [
    chapter("start", "trailcraft:flint", "Начало", "Getting Started", [
        entry(
            "intro", "trailcraft:atlas",
            "Как читать гайдбук", "How to Use This Book",
            "Кнопка этой книги — в левом верхнем углу инвентаря. Слева расположены вкладки-главы и список тем, справа открывается сама статья. Колесо мыши листает список или текст, Esc закрывает книгу.\n"
            "Последняя вкладка «Указатель» — поиск по всем вещам TrailCraft: начните печатать название или назначение, и список отфильтруется.",
            "The book button sits in the top-left corner of your inventory. Chapter tabs and the topic list are on the left, and the selected article opens on the right. Use the mouse wheel to scroll the list or the text; Esc closes the book.\n"
            "The last tab, Index, searches every TrailCraft item: just start typing a name or a use and the list is filtered.",
        ),
        entry(
            "first_steps", "trailcraft:stick_processed",
            "Первые шаги", "First Steps",
            "Соберите ветки и камешки. ПКМ веткой по породе 15 раз превращает её в обработанную палку; из обработанной палки и твёрдого камешка делается каменный молоток.\n"
            "ПКМ кремнём по породе открывает оббивку: выберите головку инструмента, затем наденьте её на ветку или обработанную палку. Огниво делается из ветки и обработанной палки. Сложите 1–4 выброшенных тонких бревна и четыре ветки, зажмите ПКМ с огнивом — получится костёр.",
            "Gather branches and pebbles. Right-click a rock 15 times with a branch to turn it into a processed stick; a processed stick and a hard pebble make a stone hammer.\n"
            "Right-clicking a rock with flint opens knapping: pick a tool head, then attach it to a branch or a processed stick. A firestarter is made from a branch and a processed stick. Drop 1–4 thin logs and four branches, then hold right-click with the firestarter to make a campfire.",
        ),
        entry(
            "food_water", "trailcraft:flask",
            "Еда и вода", "Food and Water",
            "У еды есть срок годности: свежесть, «залежалая» и «испорченная» стадии видны в подсказке. Залежалая еда даёт меньше питательности, испорченная может отравить.\n"
            "Вода — отдельная шкала: пейте пустой рукой по воде или из фляги. Урожай растёт только в подходящем диапазоне температур, он указан в подсказке семян и саженцев.",
            "Food has a shelf life: fresh, stale and spoiled stages are shown in its tooltip. Stale food restores less nutrition, and spoiled food can poison you.\n"
            "Water is a separate bar: drink by right-clicking water with an empty hand or from a flask. Crops grow only within their temperature range, shown in the tooltip of seeds and saplings.",
        ),
        entry(
            "temperature", "trailcraft:thermometer",
            "Холод и жара", "Cold and Heat",
            "У тела четыре зоны: голова, торс с руками, ноги и ступни. Температура каждой зоны считается отдельно; в HUD видна внешняя температура и в скобках самая холодная или горячая зона.\n"
            "Тёплая одежда в слотах «Тепло» греет свою зону на +15 °C, лёгкая защищает от жары, а лапти — ступни от раскалённой земли. Ниже 0 °C зона мёрзнет, выше 40 °C — перегревается.",
            "The body has four zones: head, torso with arms, legs and feet. Each zone has its own temperature; the HUD shows the outer temperature and, in brackets, the coldest or hottest zone.\n"
            "Warm clothing in the Warmth slots adds +15 °C to its zone, light clothing protects from heat, and bast shoes protect the feet from scorching ground. Below 0 °C a zone freezes; above 40 °C it overheats.",
        ),
    ]),
    chapter("world", "trailcraft:granite", "Мир", "The World", [
        entry(
            "rocks", "trailcraft:granite",
            "Породы и почвы", "Rocks and Soils",
            "Мир сложен из своих пород: гранит, серый гранит, диорит, андезит, габбро, доломит, известняк, мел, мрамор, сланец, песчаник и базальт. У каждой есть булыжник, плита, гравий и камешек; породы залегают слоями, а на бедроке лежит малый слой сланца.\n"
            "Почвы — жёлтозём, бурозём, чернозём, суглинок, четыре глины и торф; у каждой своя трава, а под лесом — своя подстилка.",
            "The world is built from its own rocks: granite, gray granite, diorite, andesite, gabbro, dolomite, limestone, chalk, marble, shale, sandstone and basalt. Each has cobblestone, slabs, gravel and pebbles; rocks form layers, with a thin shale layer on bedrock.\n"
            "Soils are zheltozem, burozem, chernozem, loam, four clays and peat; each has its own grass, and forests have their own ground cover.",
        ),
        entry(
            "seasons", "trailcraft:calendar",
            "Сезоны и календарь", "Seasons and Calendar",
            "Год делится на весну, лето, осень и зиму — по 12 или 24 дня, это настраивается на сервере. Осенью листва желтеет, а дожди идут чаще; зимой холодно, снег ложится везде, где есть осадки, вода замерзает; весной снег и лёд тают.\n"
            "Последние дни сезона — плавный переход, а не мгновенная смена. Календарь с заметками открывается кнопкой в инвентаре, его можно положить в служебный слот рюкзака.",
            "The year is split into spring, summer, autumn and winter, 12 or 24 days each (configured on the server). Leaves turn yellow and rain comes more often in autumn; winter brings cold, snow wherever precipitation falls and frozen water; snow and ice melt in spring.\n"
            "The last days of a season are a smooth transition, not an instant switch. The calendar with notes opens from an inventory button and can be stored in a backpack utility slot.",
        ),
        entry(
            "water", "trailcraft:sea_water_bucket",
            "Морская и пресная вода", "Sea Water and Fresh Water",
            "Море и его берега залиты отдельной морской водой. Она прозрачная, чуть светлее пресной; плавание, лодки и лёд работают как с обычной водой, но пить её можно только с расплатой «Солёной жаждой».\n"
            "Пресная вода — в реках, озёрах и на суше. На стыке морская и пресная вода одного цвета и без стенки. Ведро морской воды можно набрать и использовать в хозяйстве.",
            "The sea and its shores are filled with a separate sea water. It is clear and a little lighter than fresh water; swimming, boats and ice work as with ordinary water, but drinking it costs you Salt Thirst.\n"
            "Fresh water fills rivers, lakes and the land. At their border sea and fresh water share one colour and have no wall between them. Sea water can be bucketed and used on the farm or in barrels.",
        ),
        entry(
            "trees", "trailcraft:oak_sapling",
            "Деревья и леса", "Trees and Forests",
            "В моде десятки своих пород — от дуба, берёзы и ели до сакуры, эвкалипта, амадзу и красного клёна. У каждой свои брёвна, доски, сундуки, бочки и верстаки. Листва плотная, сквозь неё можно идти; с сакуры падают лепестки, с ивы — листья.\n"
            "Фруктовые деревья растут на амадзу: яблоня, груша, слива, вишня и абрикос. Природная листва сама завязывает под собой плод, если достаточно тепло.",
            "The mod adds dozens of tree species, from oak, birch and spruce to sakura, eucalyptus, amadzu and red maple. Each has its own logs, planks, chests, barrels and crafting tables. Leaves are dense but passable; sakura sheds petals and willow sheds leaves.\n"
            "Fruit trees grow on amadzu wood: apple, pear, plum, cherry and apricot. Natural leaves set fruit below them when it is warm enough.",
        ),
        entry(
            "animals", "trailcraft:feather",
            "Животные и птицы", "Animals and Birds",
            "Куры, гуси, утки, индюки, глухари и попугаи сбрасывают своё перо со временем, а при ранении — ещё и раньше. С животных собирают шерсть, сырые шкуры, жир, жилы, кости и мясо; всё это идёт в ремёсла и еду.\n"
            "В лесах, горах, степях и у воды встречаются свои виды; ареал и условия обитания видны в подсказках к яйцам призыва.",
            "Chickens, geese, ducks, turkeys, capercaillies and parrots shed their own feathers over time, and earlier when hurt. Animals provide wool, raw hides, fat, sinew, bones and meat for crafts and food.\n"
            "Forests, mountains, steppes and waters each have their own species; their range and habitat are shown in spawn egg tooltips.",
        ),
        entry(
            "ores", "trailcraft:malachite_ore",
            "Руды, самородки и обвалы", "Ores, Nuggets and Cave-Ins",
            "Руды лежат только в своих породах: медные — в известняке, доломите, базальте, габбро, андезите и граните, железные — в песчанике, сланце, диорите, мраморе, известняке и меле и так далее.\n"
            "У некоторых руд над жилами лежат самородки — их можно подобрать и раздробить молотком в шихту. Порода над пустотой может обвалиться: ставьте опоры, а молоток штейгера покажет опасные места.",
            "Ores appear only in their own rocks: copper in limestone, dolomite, basalt, gabbro, andesite and granite; iron in sandstone, shale, diorite, marble, limestone and chalk, and so on.\n"
            "Some ores have surface nuggets above their veins; pick them up and crush them into mix with a hammer. Rock over empty space can collapse: place supports, and the mine foreman's hammer will mark dangerous spots.",
        ),
    ]),
    chapter("craft", "trailcraft:stone_anvil", "Ремёсла", "Crafting", [
        entry(
            "flint", "trailcraft:flint",
            "Кремень и каменные орудия", "Flint and Stone Tools",
            "Кремень оббивается на любой породе: ПКМ с кремнём в руке открывает окно головок. Неудачный удар ломает кремень, плохая головка даёт инструмент хуже. Головка надевается на ветку или обработанную палку.\n"
            "Кремнёвая кирка берёт только гравий и первые руды; породу она не копает. Каменный молоток из твёрдого камешка и палки дробит самородки в шихту.",
            "Flint is knapped on any rock: right-click with flint in hand to open the head menu. A missed strike breaks the flint, and a poor head makes a worse tool. A head is fitted to a branch or a processed stick.\n"
            "A flint pickaxe mines only gravel and early ores; it cannot dig rock. A stone hammer made from a hard pebble and a stick crushes nuggets into mix.",
        ),
        entry(
            "clay", "trailcraft:clay_ball_red",
            "Глина, формы и литьё", "Clay, Molds and Casting",
            "Красная, белая, голубая и серая глина дают кирпичи, слепок и формы. Слепите форму или кувшин, обожгите их на костре, затем залейте жидким металлом в окне кувшина.\n"
            "Горячие формы и отливки берите только щипцами. После отливки форма обычно ломается; шанс уцелеть — 10 %.",
            "Red, white, blue and gray clay give bricks, clay lumps and molds. Shape a mold or a jug, fire it on a campfire, then cast molten metal in the jug's window.\n"
            "Handle hot molds and castings only with tongs. A mold usually breaks after casting; it survives with a 10% chance.",
        ),
        entry(
            "metal", "trailcraft:small_bloomery",
            "Металлы и сыродутные печи", "Metals and Bloomeries",
            "Молоток дробит кусок руды в чистую шихту; три самородка с камнем тоже дают шихту. Кувшин с шихтой ставят в малую сыродутную печь: в окне видно нагрев и что выплавится.\n"
            "Медь, олово, цинк, висмут, свинец и золото плавятся по отдельности; сплавы — по долям, например 3 меди и 1 олова дают бронзу. Железо, никель, литий и алюминий малая печь не плавит. Жидкий металл разливают по формам, из головок собирают инструменты.",
            "A hammer crushes an ore chunk into clean mix; three nuggets with a stone make mix too. A jug of mix goes into a small bloomery: its window shows heat and what will be smelted.\n"
            "Copper, tin, zinc, bismuth, lead and gold melt separately; alloys melt in ratios, for example 3 copper and 1 tin give bronze. Iron, nickel, lithium and aluminium do not melt in a small bloomery. Molten metal is poured into molds, and heads are assembled into tools.",
        ),
        entry(
            "hide", "trailcraft:leather",
            "Кожа, шерсть и дубление", "Hides, Wool and Tanning",
            "Сырую шкуру скоблят ножом: положите нож в левую руку и ПКМ шкурой. Получится выскобленная шкура, а за чистую работу — ещё и жир.\n"
            "В бочке с танином от 4000 mB выскобленные шкуры дубятся в кожу: бочку запечатывают в её окне, процесс занимает 12000 тиков (полдня). С шерстяных животных ножницами или ножом срезают шерсть.",
            "Scrape a raw hide with a knife: put the knife in your off hand and right-click the hide. This gives a scraped hide, and clean work yields fat too.\n"
            "In a barrel with at least 4000 mB of tannin, scraped hides tan into leather: seal the barrel in its window; the process takes 12000 ticks (half a day). Wool is sheared from woolly animals with shears or a knife.",
        ),
        entry(
            "wood_storage", "trailcraft:oak_planks",
            "Дерево, доски и хранение", "Wood, Planks and Storage",
            "Бревно распиливается пилой на 4 доски — пила остаётся в сетке и теряет прочность. Из досок делают малую доску, верстак, сундук, бочку, двери и заборы по породам.\n"
            "Верстак в инвентаре открывает сетку 3×3; без него доступна только 2×2. Сундуки хранят вещи, бочки — жидкости: пресную и морскую воду или танин, до 8000 mB. Виды не смешиваются; открытая бочка набирает дождевую воду.",
            "A saw cuts a log into 4 planks; the saw stays in the grid and loses durability. Planks make small boards, crafting tables, chests, barrels, doors and fences for every wood species.\n"
            "A crafting table in the inventory opens the 3×3 grid; without one only 2×2 is available. Chests store items and barrels store fluids: fresh or sea water, or tannin, up to 8000 mB. Fluid types do not mix; an open barrel collects rainwater.",
        ),
        entry(
            "support", "trailcraft:wooden_support",
            "Опоры и обвалы", "Supports and Cave-Ins",
            "Порода и руда над пустотой обваливаются, когда игрок ломает рядом блок. Поставьте деревянные или железные опоры: стойка ставится столбом до 3 блоков, перекладина подхватывает породу в раме.\n"
            "В раме дерево держит 9×5×9, железо — 13×7×13; одиночная опора — 3×5×3 и 5×7×5 соответственно. Молоток штейгера подсвечивает опасные места, а поставленные игроком блоки не обваливаются.",
            "Rock and ore over open space collapse when a player breaks a nearby block. Place wooden or iron supports: a post stacks up to 3 blocks, and a beam holds rock when framed.\n"
            "Framed wood supports 9×5×9 and iron 13×7×13; a lone support gives 3×5×3 and 5×7×5 respectively. The mine foreman's hammer highlights danger, and player-placed blocks never collapse.",
        ),
    ]),
    chapter("farm", "trailcraft:wheat", "Земледелие", "Farming", [
        entry(
            "soils", "trailcraft:burozem_farmland",
            "Почвы и грядки", "Soils and Garden Beds",
            "Тяпка превращает жёлтозём, бурозём и чернозём в грядки; вспахивается любая мотыга. Жёлтозём растит вдвое медленнее обычной грядки, бурозём — как обычная, чернозём — в полтора раза быстрее.\n"
            "Сухая грядка не даёт роста: она должна быть у воды, под дождём или полита. Культуры растут только в своём диапазоне температуры.",
            "A hoe turns zheltozem, burozem and chernozem into garden beds; any hoe can till them. Zheltozem grows crops half as fast as a normal bed, burozem as normal, chernozem 1.5 times faster.\n"
            "A dry bed stops growth: it must be near water, in rain or watered. Crops grow only within their temperature range.",
        ),
        entry(
            "water", "trailcraft:wooden_watering_can",
            "Лейки и полив", "Watering Cans",
            "Лейка наполняется ПКМ по пресной воде и поливает квадрат 3×3 вокруг грядки; влага держится 2 игровых дня. Деревянная лейка вмещает 8 поливов, бронзовая — 16, цинковая — 32.\n"
            "Дождь и вода в 4 блоках тоже увлажняют грядку. Пустая лейка по грядке не льёт.",
            "Right-click fresh water to fill a watering can; it waters a 3×3 square around the clicked bed and keeps it moist for 2 in-game days. A wooden can holds 8 waterings, a bronze one 16, a zinc one 32.\n"
            "Rain and water within 4 blocks also keep a bed moist. An empty can cannot water.",
        ),
        entry(
            "crops", "trailcraft:wheat_seeds",
            "Культуры и климат", "Crops and Climate",
            "Пшеница, сахарная свёкла, картофель, морковь, джут и другие культуры растут только в подходящем диапазоне средней температуры — он написан в подсказке семян.\n"
            "Чернозём ускоряет рост, жёлтозём замедляет. На сухой грядке рост останавливается; проверяйте влажность перед посадкой.",
            "Wheat, sugar beet, potatoes, carrots, jute and other crops grow only within a suitable average temperature range, shown in their seed tooltips.\n"
            "Chernozem speeds growth and zheltozem slows it. A dry bed stops growth; check moisture before planting.",
        ),
        entry(
            "orchard", "trailcraft:apple_sapling",
            "Плодовые деревья", "Fruit Trees",
            "Фруктовые деревья — яблоня, груша, слива, вишня и абрикос — растут на древесине амадзу. Деревья вырастают без плодов, а природная листва сама завязывает под собой плод, если достаточно тепло.\n"
            "Плод проходит стадии цветок → завязь → полуспелый → спелый. Спелый собирают ПКМ: падает 1–2 плода, вишня — гроздь; без листвы сверху плод падает сам.",
            "Fruit trees — apple, pear, plum, cherry and apricot — grow on amadzu wood. Trees grow without fruit, and natural leaves set a fruit below when it is warm enough.\n"
            "The fruit goes through flower → ovary → half-ripe → ripe. Pick a ripe fruit with right-click: it drops 1–2 fruits, two for a cherry; without leaves above, the fruit falls by itself.",
        ),
        entry(
            "jute", "trailcraft:rope",
            "Джут, ткань и верёвка", "Jute, Cloth and Rope",
            "Дикий и посевной джут дают волокно. 3 волокна — верёвка, из одного джута — 2 нити. Верёвка нужна для ножниц, ремней, кошелька и креплений.\n"
            "3 джута и палка — тканевая заготовка; зажмите ПКМ с палкой в другой руке, чтобы получить полотно. 2 полотна — бинт, остальное идёт в тканевые вещи.",
            "Wild and farmed jute give fibre. 3 fibres make rope, and one jute gives 2 threads. Rope is needed for shears, belts, a wallet and bindings.\n"
            "3 jute and a stick make a cloth blank; hold right-click with a stick in the other hand to turn it into cloth. 2 cloth make a bandage; the rest goes into cloth items.",
        ),
        entry(
            "bees", "trailcraft:apiary",
            "Пчёлы и пасека", "Bees and Apiaries",
            "Пять диких видов пчёл живут в своих ульях по биомам; ещё пять выводятся в пасеке скрещиванием. Улей и пасека дают соты, из которых на костре получается воск, а также мёд и другие продукты.\n"
            "В пасеке две пчелы; при скрещивании с шансом появляется новый вид или пчела одного из родителей. Подсказка пчелы показывает её ареал и соты.",
            "Five wild bee species live in their own hives across biomes; five more are bred in an apiary. Hives and apiaries produce combs, which give wax on a campfire, as well as honey and other products.\n"
            "An apiary holds two bees; breeding may produce a new species or a bee of one parent's species. A bee's tooltip shows its range and comb type.",
        ),
    ]),
    chapter("tools", "trailcraft:iron_axe", "Инструменты и бой", "Tools and Combat", [
        entry(
            "materials", "trailcraft:iron_pickaxe",
            "Материалы и баланс", "Materials and Balance",
            "Материалы по возрастанию: кремень, кость, аметист, медь, бронза, железо, сталь. Кремень, кость и аметист добывают как камень, медь — между камнем и железом, бронза и железо — железный уровень, сталь — почти алмазный.\n"
            "У каждого своя прочность, скорость добычи и бонус урона; цифры видны в подсказке предмета. Кремнёвая кирка берёт только гравий и первые руды.",
            "Materials in order: flint, bone, amethyst, copper, bronze, iron, steel. Flint, bone and amethyst mine like stone, copper sits between stone and iron, bronze and iron mine like iron, steel is close to diamond.\n"
            "Each has its own durability, mining speed and damage bonus, shown in the item tooltip. A flint pickaxe mines only gravel and the earliest ores.",
        ),
        entry(
            "tools", "trailcraft:iron_axe",
            "Кирки, топоры, лопаты и мотыги", "Pickaxes, Axes, Shovels and Hoes",
            "Кирка берёт породу и руды, топор — брёвна и дерево, лопата — землю и песок, тяпка — грядки. Полные брёвна рубят только топоры лучше кремнёвого, тонкие — любым топором.\n"
            "Мотыга вспахивает жёлтозём, бурозём и чернозём в грядки. Инструменты не лучше оружия: у них свой урон и скорость, зато они делают работу.",
            "A pickaxe mines rock and ores, an axe cuts logs and wood, a shovel digs soil and sand, and a hoe makes garden beds. Only axes better than flint cut full logs; thin logs can be cut by any axe.\n"
            "A hoe tills zheltozem, burozem and chernozem into garden beds. Tools are not better than weapons: they have their own damage and speed, but they do the work.",
        ),
        entry(
            "utility", "trailcraft:iron_knife",
            "Ножи, серпы, косы и пилы", "Knives, Sickles, Scythes and Saws",
            "Нож — быстрое и лёгкое оружие; им скоблят шкуры, срезают шерсть, солому и добивают. Серп и коса жнут траву и солому; коса медленнее, но тяжелее бьёт.\n"
            "Пила распиливает брёвна на доски, но мала для боя. Кусачки и зубило — тонкие инструменты для ремесла. Пила, нож, зубило и кусачки тратят прочность за каждый удар.",
            "A knife is a fast, light weapon; it scrapes hides, cuts wool and straw and finishes off prey. A sickle and a scythe harvest grass and straw; the scythe is slower but hits harder.\n"
            "A saw cuts logs into planks but is poor in a fight. Cutters and a chisel are fine craft tools. A saw, knife, chisel and cutters all lose durability with every hit.",
        ),
        entry(
            "spears", "trailcraft:iron_spear",
            "Копья", "Spears",
            "ЛКМ — укол: бьёт всех на линии взгляда в 2–4,5 блока, если зарядка удара полная, и не ломает блоки.\n"
            "Зажмите ПКМ — разгон: после задержки копьё бьёт цели перед собой уроном от скорости сближения. Первая стадия сбрасывает с седла, вторая отбрасывает, третья только ранит, потом копьё опускается. Зачарование «Выпад» толкает вперёд при уколе.",
            "Left-click is a jab: it hits every target along your line of sight within 2–4.5 blocks, provided the attack is fully charged, and never breaks blocks.\n"
            "Hold right-click to charge: after a delay the spear hits targets in front for damage based on closing speed. Stage one dismounts, stage two knocks back, stage three only wounds, then the spear lowers. The Lunge enchantment pushes you forward on a jab.",
        ),
        entry(
            "throwing", "trailcraft:iron_throwing_spear",
            "Метательные копья", "Throwing Spears",
            "Копьё с тремя перьями. Зажмите ПКМ не меньше чем на полсекунды и отпустите — бросок, как трезубцем. Урон — 6 плюс прибавка материала; бросок тратит 1 прочности. Летящее копьё втыкается, его можно подобрать, оно не исчезает.\n"
            "В рукопашной метательное копьё почти бесполезно: удар наносит 1 урона и очень медленный. Это оружие одного броска.",
            "A spear with three feathers. Hold right-click for at least half a second and release to throw it like a trident. Damage is 6 plus the material bonus; a throw costs 1 durability. The spear sticks, can be picked up and does not despawn.\n"
            "In melee a throwing spear is nearly useless: it deals 1 damage and swings very slowly. It is a one-throw weapon.",
        ),
        entry(
            "hammers", "trailcraft:geological_hammer",
            "Молотки и геология", "Hammers and Geology",
            "Каменный молоток дробит самородки в шихту. Медный, бронзовый, железный и стальной молотки дробят куски руды в чистую шихту, оставаясь в сетке крафта и теряя прочность.\n"
            "Геологический молоток ищет руду вокруг: медный — самую частую в радиусе 12 блоков, железный — все руды в радиусе 14 с направлением, стальной — то же с метками на блоках. Молоток штейгера показывает, что держит опора.",
            "A stone hammer crushes nuggets into mix. Copper, bronze, iron and steel hammers crush ore chunks into clean mix, staying in the crafting grid while losing durability.\n"
            "The geological hammer surveys ore around you: copper finds the most common ore within 12 blocks, iron lists all ores within 14 blocks with directions, steel does the same and marks ore blocks. The mine foreman's hammer shows what a support holds.",
        ),
    ]),
    chapter("gear", "trailcraft:leather_backpack", "Снаряжение", "Equipment", [
        entry(
            "backpack", "trailcraft:leather_backpack",
            "Рюкзак и карманы", "Backpacks and Pockets",
            "Рюкзак — каркас, слоты открывают вставленные карманы. У армейского вещмешка 3 гнезда под карманы, у кожаного — 6, у тактического — 9. Малый карман даёт 2 слота, средний — 4, большой — 6; 9 больших в тактическом открывают все 54 слота.\n"
            "Служебные слоты — под аккумулятор, атлас, календарь и другое. Брошенный рюкзак ставится блоком, надетый виден на спине.",
            "A backpack is a frame; its slots come from inserted pockets. The army duffel has 3 pocket sockets, the leather backpack 6 and the tactical one 9. A small pocket adds 2 slots, a medium 4 and a large 6; 9 large pockets in a tactical backpack open all 54 slots.\n"
            "Utility slots hold a battery, atlas, calendar and more. A dropped backpack is placed as a block, and a worn one is visible on your back.",
        ),
        entry(
            "belt", "trailcraft:belt",
            "Пояс, фляга и кошелёк", "Belt, Flask and Wallet",
            "На пояс вешаются фляга и три прибора: высотомер, секстант и хронометр. Фляга вмещает 10 глотков, наполняется пресной или морской водой и не смешивает их; в окне пояса есть «Выпить» и «Вылить».\n"
            "GPS в любом слоте приборов заменяет все три и даёт ванильные координаты. Кошелёк хранит монеты восьми видов (10 к 1) и сам разменивает их; он занимает свой слот.",
            "The belt holds a flask and three instruments: altimeter, sextant and chronometer. A flask holds 10 sips, can be filled with fresh or sea water and never mixes them; its window has Drink and Pour buttons.\n"
            "A GPS in any instrument slot replaces all three and gives vanilla coordinates. A wallet holds eight coin tiers (10 to 1) and exchanges them automatically; it occupies its own slot.",
        ),
        entry(
            "clothing", "trailcraft:fur_hat",
            "Одежда, тепло и жара", "Clothing, Warmth and Heat",
            "Тёплая одежда — меховая шапка, тулуп, ватные штаны, валенки — носится в четырёх слотах «Тепло» и даёт +15 °C своей зоне.\n"
            "Лёгкая одежда (лиственный плащ, соломенная панамка) занимает тот же слот, но защищает от жары: плащ — голову на 2 °C и остальное на 6, панамка — наоборот; работает при воздухе выше +24 °C. Лапти защищают ступни от раскалённой земли.",
            "Warm clothing — fur hat, sheepskin coat, quilted trousers and felt boots — goes into four Warmth slots and adds +15 °C to its zone.\n"
            "Light clothing (leaf cloak, straw hat) uses the same slots but protects from heat: the cloak cools the head by 2 °C and the rest by 6, the hat the other way around; it works above +24 °C. Bast shoes protect the feet from scorching ground.",
        ),
        entry(
            "instruments", "trailcraft:sextant",
            "Приборы и координаты", "Instruments and Coordinates",
            "Без приборов HUD показывает номер сектора 9×9 чанков (HX/HZ). Секстант уточняет X до номера чанка (MX), хронометр — Z (MZ), высотомер — высоту полосой по 8 блоков.\n"
            "GPS на поясе даёт точные X/Y/Z и возвращает ванильный F3. Приборы работают из хотбара и с пояса; GPS — только на поясе.",
            "Without instruments the HUD shows a 9×9-chunk sector number (HX/HZ). A sextant refines X to a chunk number (MX), a chronometer does Z (MZ), and an altimeter shows height in 8-block bands.\n"
            "A GPS on the belt gives exact X/Y/Z and restores vanilla F3. Instruments work from the hotbar and from the belt; the GPS only from the belt.",
        ),
        entry(
            "map_calendar", "trailcraft:atlas",
            "Атлас, карта и календарь", "Atlas, Map and Calendar",
            "Атлас в рюкзаке или хотбаре включает миникарту и полноэкранную карту по M (Ь). Карта запоминает увиденную местность; колесо меняет масштаб, перетаскивание сдвигает, кнопка сверху возвращает к игроку.\n"
            "Календарь показывает дату и сезон, листается по сезонам и хранит заметки к дням; его можно положить в служебный слот рюкзака. Атлас и календарь работают и из хотбара.",
            "An atlas in the backpack or hotbar enables the minimap and the fullscreen map on M. The map remembers terrain you have seen; the wheel zooms, dragging pans, and the top button returns to the player.\n"
            "The calendar shows the date and season, turns by season and keeps daily notes; it can be stored in a backpack utility slot. Atlas and calendar also work from the hotbar.",
        ),
    ]),
    chapter("health", "trailcraft:jute_bandage", "Здоровье", "Health", [
        entry(
            "body", "trailcraft:jute_bandage",
            "Тело и конечности", "Body and Limbs",
            "У игрока четыре зоны: голова (10 HP), торс (ванильные 20 HP), руки и ноги (по 8 HP). Удар приходится на конкретную часть; потеря головы быстро убивает, разрушенная конечность медленно отнимает HP тела.\n"
            "Разрушенная нога замедляет, две не дают нормально прыгать и заставляют ползти. Части восстанавливаются при полном здоровье и сытости; состояние видно на фигурке в HUD.",
            "The player has four zones: head (10 HP), torso (vanilla 20 HP), arms and legs (8 HP each). Hits land on a specific part; losing the head kills quickly, and a destroyed limb slowly drains body HP.\n"
            "One destroyed leg slows you, two prevent normal jumping and force you to crawl. Parts recover at full health and saturation; their state is shown by the HUD figure.",
        ),
        entry(
            "stamina", "minecraft:bread",
            "Выносливость", "Stamina",
            "Бег тратит выносливость: полной хватает примерно на 20 секунд. Прыжок стоит 2 единицы, после 1,5 секунды покоя выносливость восстанавливается примерно за 10 секунд.\n"
            "Если воды больше 7 из 10, бег тратит вдвое меньше. На нуле бег сбрасывается. Полоска выносливости видна в HUD под бронёй.",
            "Sprinting drains stamina: a full bar lasts about 20 seconds. A jump costs 2, and after 1.5 seconds of rest stamina recovers in about 10 seconds.\n"
            "With more than 7 of 10 water, sprinting costs half as much. At zero, sprinting is cancelled. The stamina bar appears in the HUD below the armour row.",
        ),
        entry(
            "thirst", "trailcraft:flask",
            "Жажда", "Thirst",
            "Шкала воды — 10 капель. Она медленно тает сама и быстрее при беге; прыжки воду не тратят. Пить можно пустой рукой по воде или из фляги; глоток даёт 4 единицы.\n"
            "При нуле вода каждые 4 секунды отнимает 1 HP. Морская вода добавляет «Солёную жажду» на 30 секунд, и расход воды растёт.",
            "The water bar holds 10 drops. It drains slowly by itself and faster while sprinting; jumping costs no water. Drink with an empty hand from water or from a flask; a sip restores 4 units.\n"
            "At zero, thirst deals 1 damage every 4 seconds. Sea water adds Salt Thirst for 30 seconds and makes water drain faster.",
        ),
        entry(
            "bleeding", "trailcraft:plantain_leaf",
            "Кровотечение и перевязка", "Bleeding and Bandages",
            "Разрушенная рука или нога кровоточит: каждые 2 секунды тело теряет 2 HP, пока рана открыта. Джутовый бинт останавливает кровь на 10 секунд, лист подорожника — на 3.\n"
            "Бинт выбирает случайную кровоточащую конечность, после окончания повязки кровь возвращается. Разрушенная голова отнимает по 10 HP в тик — это почти мгновенная смерть.",
            "A destroyed arm or leg bleeds: the body loses 2 HP every 2 seconds while the wound is open. A jute bandage stops bleeding for 10 seconds, a plantain leaf for 3.\n"
            "The bandage picks a random bleeding limb; bleeding returns when the dressing ends. A destroyed head drains 10 HP per tick — almost instant death.",
        ),
        entry(
            "death", "minecraft:skeleton_skull",
            "Смерть, могила и журнал", "Death, Graves and Journal",
            "При смерти вещи складываются в могилу на месте смерти: её можно открыть и забрать всё, включая рюкзак и кошелёк. Первые 2 часа могила личная, потом открывается всем; таймер виден в окне.\n"
            "Журнал смертей в инвентаре хранит дату, место и статус рюкзака. Если могилу поставить негде, вещи падают как обычно.",
            "On death your items go into a grave at the place of death: open it to take everything, including the backpack and wallet. The grave is private for the first 2 hours, then opens to everyone; the timer is shown in its window.\n"
            "The death journal in the inventory stores the date, place and backpack status. If a grave cannot be placed, items drop normally.",
        ),
    ]),
    chapter("land", "trailcraft:atlas", "Карта и земли", "Map and Land", [
        entry(
            "map", "trailcraft:atlas",
            "Карта и путевые точки", "Map and Waypoints",
            "Атлас открывает полноэкранную карту по M (Ь). ПКМ по карте — контекстное меню: добавить путевую точку, изменить или удалить существующую.\n"
            "Точки хранятся в файле мира; администратор с правами 2 может из меню телепортироваться на точку. Кнопка «к игроку» возвращает карту к вам.",
            "An atlas opens the fullscreen map on M. Right-clicking the map brings up a context menu to add a waypoint or edit and delete an existing one.\n"
            "Waypoints are saved in the world files; an administrator with permission level 2 can teleport to a waypoint from the menu. The button at the top returns the map to you.",
        ),
        entry(
            "cities", "trailcraft:claim_wand",
            "Города", "Cities",
            "Мэр и заместители расширяют город, приватывая чанк впритык к городу в пределах своего государства; максимум 36 чанков. В ПКМ-меню карты есть «Заприватить город (чанк)».\n"
            "Отозвать чанк может мэр или заместитель, кроме последнего. Город — часть государства, его границы видны на карте.",
            "A mayor and deputies expand a city by claiming a chunk adjacent to it within their state, up to 36 chunks. The map's right-click menu has Claim City Chunk.\n"
            "The mayor or a deputy can unclaim a chunk except the last one. A city belongs to a state, and its borders are visible on the map.",
        ),
        entry(
            "states", "trailcraft:claim_wand",
            "Государства", "States",
            "Государство занимает клетки 9×9 чанков. Государь и заместители расширяют его клеткой впритык; если клетка не касается государства, создаётся анклав — до 5 штук и не дальше 4 клеток.\n"
            "В ПКМ-меню карты есть «Заприватить государство (сетка)» и отзыв клетки, кроме столицы и последней. Внутри государства города приватизируют свои чанки.",
            "A state is made of 9×9-chunk cells. The ruler and deputies expand it with an adjacent cell; a cell that does not touch the state creates an enclave — up to 5, no farther than 4 cells away.\n"
            "The map's right-click menu has Claim State Cell and unclaiming, except for the capital and the last cell. Cities inside the state claim their own chunks.",
        ),
        entry(
            "flags_commands", "trailcraft:claim_wand",
            "Приваты, комнаты и команды", "Claims, Rooms and Commands",
            "Окно «Земли» открывается флажком слева сверху или командой /land gui claim. В нём видны вкладки «Приват» и «Комната»; списки государств и городов — в подменю флажка.\n"
            "Флаги государства меняются командой /land flag <флаг> <true|false>. Запасные команды: /land city claim, /land state claim, /land state enclave.",
            "The Lands window opens from the flag button at the top left or with /land gui claim. It shows the Claim and Room tabs; state and city lists are in the flag submenu.\n"
            "State flags are changed with /land flag <flag> <true|false>. Backup commands: /land city claim, /land state claim and /land state enclave.",
        ),
    ]),
]


def language(code):
    return {
        "chapters": [
            {
                "id": chapter_data["id"],
                "icon": chapter_data["icon"],
                "title": chapter_data["title"][code],
                "entries": [
                    {
                        "id": item["id"],
                        "icon": item["icon"],
                        "title": item["title"][code],
                        "text": item["text"][code],
                    }
                    for item in chapter_data["entries"]
                ],
            }
            for chapter_data in CHAPTERS
        ]
    }


def main():
    os.makedirs(OUT, exist_ok=True)
    for code in ("ru_ru", "en_us"):
        path = os.path.join(OUT, f"{code}.json")
        with open(path, "w", encoding="utf-8", newline="\n") as file:
            json.dump(language(code), file, ensure_ascii=False, indent=2)
            file.write("\n")
    print("ok")


if __name__ == "__main__":
    main()
