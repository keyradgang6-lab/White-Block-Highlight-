# NovaUtils

A clean, modular **client-side utility mod** for Fabric / Minecraft **1.20.1**.
A Wurst-style dark ClickGUI (`Right Shift`), ~25 real QoL/utility modules,
a built-in AI assistant panel (`Minus`), ore/entity/storage ESP, waypoints,
and a live English/Persian language toggle - no server-side install needed.

> **Scope note:** this project deliberately leaves out anything whose main
> purpose is to automate gameplay unattended or give an unfair edge over
> other players on a server (no kill-aura, no always-on resource bot, no
> anti-anti-cheat tooling). Everything here is the kind of thing you'd
> find in any normal "client utility" mod: HUD overlays, visual aids for
> content you've already loaded, and convenience toggles.

---

## 1. What's in the box

```
NovaUtils/
├── .github/workflows/build.yml   <- GitHub Actions: builds the .jar for you automatically
├── build.gradle, settings.gradle, gradle.properties
├── src/main/java/com/novautils/
│   ├── NovaUtilsClient.java      <- entry point
│   ├── module/                   <- module framework + every module (impl/<category>/*)
│   ├── mixin/                    <- the 5 small mixins (freecam, fall damage, fov zoom, weather)
│   ├── gui/                      <- ClickGUI (Right Shift)
│   ├── ai/                       <- AI panel (Minus): chat / finder / simple agent
│   ├── render/                   <- shared ESP box/line renderer + corner notifications
│   ├── command/                  <- /novautils ... text commands (waypoints, lang, gui, ai)
│   ├── config/, lang/, keybind/, event/
└── src/main/resources/            <- fabric.mod.json, mixins.json, icon, lang files
```

### Modules (toggle from the ClickGUI, `Right Shift`)

| Category | Modules |
|---|---|
| Movement | Freecam, NoFall (Creative/singleplayer-hosted only), AutoSprint, Zoom (hold `C`), AutoJump |
| Render | Fullbright, Coordinates HUD, FPS Display, Ore ESP, Waypoints, Entity Tracers, Storage ESP, Watermark, Armor HUD, Potion HUD |
| Player | Hunger Alert, Health Alert, AutoRespawn, Chat Timestamps, NameProtect |
| World | Chunk Borders, Clear Weather (client-only) |
| Misc | Toggle Sneak (`N`), **Auto Tool** |
| AI | 3 gate toggles for the Minus-key panel's tabs (on by default) |

**Auto Tool** is the one "smart" convenience module: while *you* hold the
mine key, it swaps in the best matching tool already in your
hotbar/inventory for the block you're looking at, and swaps away *before*
that tool's durability runs out. It never moves, aims or mines for you.

### The AI panel (`Minus`)

Three tabs (each can be individually disabled from the ClickGUI's **AI**
category):

1. **Chat AI** - plug in any OpenAI-compatible `/chat/completions`
   endpoint via `config/novautils.json` (`ai.endpointUrl`, `ai.apiKey`,
   `ai.model`). Nothing is hardcoded to a specific provider, and nothing
   is sent anywhere until you fill this in.
2. **Block / Ore Finder** - type a block id (e.g. `minecraft:diamond_ore`)
   and it's outlined in bright red wherever it's already loaded near you,
   with a top-right corner notification and a rough distance readout.
3. **Simple Agent** - understands exactly two things: "chop wood" /
   "برو چوب بزن" (walks to and chops the nearest log, swapping axes
   before one breaks) and "stop" / "وایسا". It only runs in singleplayer
   worlds, on purpose - see the javadoc on `AgentController` for why.

---

## 2. Building the `.jar`

### Option A - GitHub Actions (recommended, zero local setup)

1. Create a new **empty** repository on GitHub.
2. Unzip this project and push its contents to that repo:
   ```bash
   cd NovaUtils
   git init
   git add .
   git commit -m "Initial import"
   git branch -M main
   git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git
   git push -u origin main
   ```
3. Go to the **Actions** tab on GitHub - the `Build` workflow runs
   automatically. When it finishes (green check), open the run and
   download the **`NovaUtils-jar`** artifact - that zip contains your
   compiled `.jar`.
4. (Optional) push a tag like `v1.0.0` to also get a GitHub **Release**
   with the `.jar` attached directly.

### Option B - Build locally

Requires JDK 17+ and an internet connection (Gradle needs to download
Minecraft/Fabric the first time).

```bash
cd NovaUtils
gradle build          # if you have Gradle 8.8+ installed, OR:
# or let Gradle bootstrap itself:
gradle wrapper --gradle-version 8.8
./gradlew build
```

The finished jar appears at `build/libs/novautils-1.0.0.jar`.

### Installing it

1. Install **Fabric Loader 0.15.x+** for **Minecraft 1.20.1** (via the
   official Fabric installer).
2. Download **Fabric API** for 1.20.1 and drop it in `mods/` too - NovaUtils
   depends on it.
3. Copy `novautils-1.0.0.jar` into your `.minecraft/mods/` folder.
4. Launch the `fabric-loader-1.20.1` profile.

---

## 3. Honesty note on "zero bugs"

I wrote every file in this project carefully against the Fabric/Yarn
1.20.1 API as I know it, but **I was not able to actually compile this
project myself** before handing it to you - the sandbox I built it in has
no network access to Mojang's or Fabric's servers, which a real build
needs. GitHub Actions *will* have that access and will give you a real
compile result.

If the build fails, it is almost certainly one of these specific,
well-isolated spots (each has a comment in the code pointing back here):

| File | What to check if it errors |
|---|---|
| `mixin/WeatherRenderMixin.java` | Exact name/signature of `WorldRenderer#renderWeather` |
| `ai/agent/AgentController.java` | `ClientPlayerInteractionManager#attackBlock` / `#updateBlockBreakingProgress` signatures |
| `mixin/GameRendererMixin.java` | `GameRenderer#getFov` signature |
| `module/impl/render/EntityTracersModule.java` | `Entity#getLerpedPos` (fallback: use `entity.getPos()`) |
| `module/impl/misc/AutoToolModule.java` | `PlayerInventory#swapSlotWithHotbar` |
| `module/impl/player/AutoRespawnModule.java` | `ClientPlayerEntity#requestRespawn` |

Run `gradle genSources` locally (or let the Actions log show the exact
error) to see the real decompiled method name if one of these has
drifted, and adjust the one line - the rest of the architecture doesn't
depend on these.

---

## 4. Config

`config/novautils.json` is created on first launch. It stores: which
modules are enabled, their settings, your language choice, saved
waypoints, and the AI chat endpoint settings. Edit it directly (while
the game is closed) for anything the ClickGUI doesn't expose a control
for, like Ore ESP's target block list.

---

## 5. License

MIT - see `LICENSE`. Do whatever you like with it.
