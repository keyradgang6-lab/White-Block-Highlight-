package com.novautils.lang;

import com.novautils.config.ConfigManager;

import java.util.HashMap;
import java.util.Map;

/**
 * Tiny static translation table. Every piece of text NovaUtils draws in its
 * own screens/HUD goes through {@link #t(String)} so the whole UI flips
 * between English and Persian with the single language-toggle button.
 * <p>
 * This intentionally does NOT use Minecraft's .lang/.json resource system,
 * because that only localizes the mod's *name/description* in the mod menu -
 * it has no live-toggle mechanism for in-game screens, which is what the
 * "RightShift corner button" feature needs.
 */
public final class I18n {

    private static final Map<String, String[]> TABLE = new HashMap<>();
    // index 0 = English, index 1 = Persian (Farsi)

    private I18n() {}

    private static void put(String key, String en, String fa) {
        TABLE.put(key, new String[]{en, fa});
    }

    static {
        // --- General / ClickGUI chrome ---
        put("gui.title", "NovaUtils", "NovaUtils");
        put("gui.search", "Search modules...", "جستجوی ماژول...");
        put("gui.lang_toggle_tooltip", "Switch language (EN / FA)", "تغییر زبان (EN / FA)");
        put("gui.no_results", "No modules found", "ماژولی پیدا نشد");
        put("gui.settings", "Settings", "تنظیمات");
        put("gui.close_hint", "Right Shift to close", "برای بستن Right Shift را بزنید");

        // --- Categories ---
        put("category.movement", "Movement", "حرکتی");
        put("category.render", "Render", "رندر");
        put("category.player", "Player", "بازیکن");
        put("category.world", "World", "دنیا");
        put("category.misc", "Misc", "متفرقه");
        put("category.ai", "AI", "هوش مصنوعی");

        // --- AI screen ---
        put("ai.title", "NovaUtils AI Assistant", "دستیار هوش مصنوعی NovaUtils");
        put("ai.mode.chat", "Chat AI", "چت هوشمند");
        put("ai.mode.finder", "Block / Ore Finder", "یابنده بلاک / سنگ معدن");
        put("ai.mode.agent", "Simple Agent", "ایجنت ساده");
        put("ai.close_hint", "Minus (-) to close", "برای بستن کلید Minus (-) را بزنید");

        put("ai.chat.placeholder", "Ask me anything...", "هر سوالی داری بپرس...");
        put("ai.chat.send", "Send", "ارسال");
        put("ai.chat.no_endpoint",
                "No AI endpoint configured. Open config/novautils.json and set ai.endpointUrl + ai.apiKey (any OpenAI-compatible chat/completions API works), then reload.",
                "هیچ آدرس هوش مصنوعی تنظیم نشده. فایل config/novautils.json را باز کن و ai.endpointUrl و ai.apiKey را پر کن (هر API سازگار با OpenAI چت/کامپلیشن کار می‌کند)، سپس دوباره بارگذاری کن.");
        put("ai.chat.thinking", "Thinking...", "در حال فکر کردن...");
        put("ai.chat.error", "Request failed - check your endpoint/API key in the config.",
                "درخواست ناموفق بود - آدرس/کلید API را در فایل تنظیمات بررسی کن.");

        put("ai.finder.placeholder", "Block id, e.g. minecraft:diamond_ore", "آی‌دی بلاک، مثلا minecraft:diamond_ore");
        put("ai.finder.start", "Start Highlighting", "شروع هایلایت");
        put("ai.finder.stop", "Stop", "توقف");
        put("ai.finder.radius", "Scan radius", "شعاع اسکن");
        put("ai.finder.found", "Found", "پیدا شد");
        put("ai.finder.none_yet", "Nothing found yet in range - keep exploring.",
                "هنوز چیزی در محدوده پیدا نشده - به کاوش ادامه بده.");
        put("ai.finder.guidance_prefix", "Nearest match is", "نزدیک‌ترین مورد");
        put("ai.finder.blocks_away", "blocks away", "بلاک فاصله");

        put("ai.agent.task_placeholder", "e.g. 'chop wood' / 'stop'", "مثلا «برو چوب بزن» یا «وایسا»");
        put("ai.agent.start", "Run Task", "اجرای وظیفه");
        put("ai.agent.stop", "Stop Task", "توقف وظیفه");
        put("ai.agent.unknown", "I only understand simple tasks for now (e.g. chopping nearby wood). Type 'stop' to cancel.",
                "فعلاً فقط وظایف ساده را می‌فهمم (مثلاً بریدن چوب اطراف). برای لغو «stop» یا «وایسا» را بنویس.");
        put("ai.agent.started_wood", "Starting: walking to and chopping the nearest tree.",
                "شروع شد: رفتن به سمت نزدیک‌ترین درخت و بریدن آن.");
        put("ai.agent.stopped", "Task stopped.", "وظیفه متوقف شد.");
        put("ai.agent.no_target", "No tree found nearby.", "درختی در اطراف پیدا نشد.");
        put("ai.agent.singleplayer_only",
                "The agent only runs in singleplayer worlds, to avoid any appearance of automating a multiplayer server.",
                "ایجنت فقط در دنیای تک‌نفره اجرا می‌شود تا شبهه خودکارسازی روی سرور چندنفره پیش نیاید.");

        // --- Notifications ---
        put("notif.ore_found", "Ore ESP: target spotted nearby", "ESP سنگ‌معدن: هدف نزدیک شناسایی شد");
        put("notif.finder_found", "Finder: match located", "یابنده: مورد مطابق پیدا شد");
        put("notif.waypoint_added", "Waypoint added", "نقطه راهنما اضافه شد");

        // --- Module display names & descriptions ---
        put("module.freecam.name", "Freecam", "دوربین آزاد");
        put("module.freecam.desc", "Detach the camera and fly around freely while your body stays put.",
                "دوربین را از بدن جدا کن و آزادانه پرواز کن در حالی که بدن ثابت می‌ماند.");

        put("module.nofall.name", "NoFall", "بدون آسیب سقوط");
        put("module.nofall.desc", "Removes fall damage - only active in Creative or singleplayer worlds.",
                "آسیب سقوط را حذف می‌کند - فقط در حالت خلاقانه یا دنیای تک‌نفره فعال است.");

        put("module.autosprint.name", "AutoSprint", "دویدن خودکار");
        put("module.autosprint.desc", "Automatically sprints while you move forward.",
                "هنگام حرکت رو به جلو به‌طور خودکار می‌دود.");

        put("module.zoom.name", "Zoom", "زوم");
        put("module.zoom.desc", "Hold the zoom key to temporarily narrow your FOV like a spyglass.",
                "کلید زوم را نگه دار تا میدان دید موقتاً باریک شود.");

        put("module.autojump.name", "AutoJump", "پرش خودکار");
        put("module.autojump.desc", "Automatically hops over single-block obstacles while walking.",
                "هنگام راه رفتن به‌طور خودکار از موانع یک‌بلاکی می‌پرد.");

        put("module.fullbright.name", "Fullbright", "روشنایی کامل");
        put("module.fullbright.desc", "Maxes out gamma so dark areas are clearly visible.",
                "گاما را به حداکثر می‌رساند تا مناطق تاریک کاملاً دیده شوند.");

        put("module.coordhud.name", "Coordinates HUD", "نمایشگر مختصات");
        put("module.coordhud.desc", "Shows your XYZ position, facing direction and biome.",
                "موقعیت XYZ، جهت رو به رو و بیوم را نمایش می‌دهد.");

        put("module.fps.name", "FPS Display", "نمایشگر FPS");
        put("module.fps.desc", "Shows your current frames-per-second in a corner overlay.",
                "فریم بر ثانیه فعلی را در گوشه صفحه نمایش می‌دهد.");

        put("module.oreesp.name", "Ore ESP", "ESP سنگ‌معدن");
        put("module.oreesp.desc",
                "Outlines valuable ores already loaded in nearby chunks (Overworld + Nether). Does not request extra data from the server - purely a visualization of blocks your client already has.",
                "سنگ‌معدن‌های ارزشمندی که در چانک‌های اطراف بارگذاری شده‌اند را مشخص می‌کند (اورورلد و نتر). هیچ داده اضافه‌ای از سرور درخواست نمی‌کند - فقط بلاک‌هایی که کلاینت از قبل دارد را نمایش می‌دهد.");

        put("module.waypoints.name", "Waypoints", "نقاط راهنما");
        put("module.waypoints.desc", "Save and display personal location markers in the world.",
                "نقاط مکانی شخصی را در دنیا ذخیره و نمایش بده.");

        put("module.tracers.name", "Entity Tracers", "خطوط موجودیت");
        put("module.tracers.desc", "Draws a line from your crosshair to nearby mobs/animals.",
                "یک خط از نقطه دید تو به موجودات اطراف می‌کشد.");

        put("module.storageesp.name", "Storage ESP", "ESP انبار");
        put("module.storageesp.desc", "Outlines chests, furnaces, ender chests and barrels through walls near you.",
                "صندوق‌ها، کوره‌ها، صندوق‌های اندر و بشکه‌های اطراف را از پشت دیوار مشخص می‌کند.");

        put("module.watermark.name", "Watermark", "واترمارک");
        put("module.watermark.desc", "Draws the mod name/version in the corner of your screen.",
                "نام/نسخه ماد را در گوشه صفحه نمایش می‌دهد.");

        put("module.armorhud.name", "Armor HUD", "نمایشگر زره");
        put("module.armorhud.desc", "Shows the durability of each worn armor piece.",
                "دوام هر قطعه زره پوشیده‌شده را نشان می‌دهد.");

        put("module.potionhud.name", "Potion HUD", "نمایشگر افکت");
        put("module.potionhud.desc", "Compact list of your active potion effects and remaining time.",
                "لیست فشرده افکت‌های فعال و زمان باقی‌مانده آن‌ها.");

        put("module.hungeralert.name", "Hunger Alert", "هشدار گرسنگی");
        put("module.hungeralert.desc", "Flashes a warning when your hunger bar gets low.",
                "هنگام کم شدن نوار گرسنگی هشدار نمایش می‌دهد.");

        put("module.healthalert.name", "Health Alert", "هشدار سلامتی");
        put("module.healthalert.desc", "Flashes a warning when your health gets low.",
                "هنگام کم شدن سلامتی هشدار نمایش می‌دهد.");

        put("module.autorespawn.name", "AutoRespawn", "ریسپاون خودکار");
        put("module.autorespawn.desc", "Automatically clicks \"Respawn\" on the death screen.",
                "به‌طور خودکار دکمه «ریسپاون» در صفحه مرگ را می‌زند.");

        put("module.chattimestamp.name", "Chat Timestamps", "زمان در چت");
        put("module.chattimestamp.desc", "Prefixes incoming chat messages with the local time.",
                "پیام‌های دریافتی چت را با زمان محلی علامت‌گذاری می‌کند.");

        put("module.nameprotect.name", "NameProtect", "محافظت از نام");
        put("module.nameprotect.desc", "Replaces your own name with \"Player\" in chat/tab rendering for clean screenshots.",
                "نام خودت را در چت/تب با «Player» جایگزین می‌کند تا اسکرین‌شات تمیز بگیری.");

        put("module.chunkborders.name", "Chunk Borders", "مرز چانک");
        put("module.chunkborders.desc", "Draws lines along the edges of the chunk you're standing in.",
                "خطوطی در امتداد مرز چانکی که در آن ایستاده‌ای می‌کشد.");

        put("module.clientweather.name", "Clear Weather (client)", "آب‌و‌هوای شفاف (کلاینت)");
        put("module.clientweather.desc", "Hides rain/snow rendering locally - purely visual, the server's weather is unchanged.",
                "رندر باران/برف را فقط به‌صورت محلی مخفی می‌کند - کاملاً بصری، آب‌و‌هوای سرور تغییر نمی‌کند.");

        put("module.togglesneak.name", "Toggle Sneak", "خزیدن کلیکی");
        put("module.togglesneak.desc", "Press sneak once to toggle it instead of having to hold the key.",
                "یک بار کلید خزیدن را بزن تا به‌جای نگه‌داشتن، فعال/غیرفعال شود.");

        put("module.aichatgate.name", "AI Chat Enable", "فعال‌سازی چت هوشمند");
        put("module.aichatgate.desc", "Enables the Chat tab of the AI panel (Minus key).",
                "تب چت پنل هوش مصنوعی را فعال می‌کند (کلید Minus).");

        put("module.aifindergate.name", "AI Finder Enable", "فعال‌سازی یابنده");
        put("module.aifindergate.desc", "Enables the Finder tab of the AI panel (Minus key).",
                "تب یابنده پنل هوش مصنوعی را فعال می‌کند (کلید Minus).");

        put("module.aiagentgate.name", "AI Agent Enable", "فعال‌سازی ایجنت");
        put("module.aiagentgate.desc", "Enables the simple Agent tab of the AI panel (Minus key).",
                "تب ایجنت ساده پنل هوش مصنوعی را فعال می‌کند (کلید Minus).");

        put("module.autotool.name", "Auto Tool", "ابزار خودکار");
        put("module.autotool.desc",
                "While you manually hold the mine key, swaps in the best tool for the block you're looking at and switches away before it breaks. Never mines or moves for you.",
                "وقتی خودت کلید کندن را نگه داشته‌ای، بهترین ابزار برای بلاکی که نگاهش می‌کنی را جایگزین می‌کند و قبل از شکستنش ابزار بعدی را انتخاب می‌کند. هیچ‌وقت خودش نمی‌کند یا حرکت نمی‌کند.");

        // --- Generic setting labels (shown in ClickGUI settings panel) ---
        put("setting.radius", "Radius", "شعاع");
        put("setting.targets", "Target block IDs", "آی‌دی بلاک‌های هدف");
        put("setting.hostile", "Show hostile", "نمایش موجودات خطرناک");
        put("setting.passive", "Show passive", "نمایش موجودات آرام");
        put("setting.radius_chunks", "Radius (chunks)", "شعاع (چانک)");
        put("setting.threshold", "Threshold", "آستانه");
        put("setting.durability_reserve", "Switch below durability", "تعویض زیر این دوام");
        put("setting.pull_from_inventory", "Pull from inventory", "آوردن از اینونتوری");
    }

    public static String t(String key) {
        String[] pair = TABLE.get(key);
        if (pair == null) return key;
        Lang lang = ConfigManager.get().language;
        return lang == Lang.PERSIAN ? pair[1] : pair[0];
    }
}
