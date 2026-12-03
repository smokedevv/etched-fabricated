# PORTING_REPORT.md — Звіт портування Etched (NeoForge 1.21.1 → Fabric 1.21.1)

## Поточний статус
- **Поточна фаза:** Фаза 3a — Ядро (компоненти, звуки, блоки, предмети, creative tab, `EtchedConfig` Gson 1:1) — завершено, подано на чекпоінт 3a.
- **Джерело:** `https://github.com/jacksonhardaway/etched`, гілка `1.21.x`, коміт `9cecd79`, версія мода `5.1.0`, Minecraft `1.21.1`, Java `21`.
- **Ліцензія:** Ресурси (`assets/`, `data/`) — All Rights Reserved © 2021 Moonflower Studio; код — `GPL-3.0-only` (визначено за вихідниками та `LICENSE`: жоден `.java`-файл не містить застереження «or any later version», а `gradle.properties` і `LICENSE` вказують саме GPL Version 3). Файл [LICENSE](file:///e:/theetched/LICENSE) скопійовано байт-в-байт з оригіналу та включено в зібраний jar (`LICENSE_etched`). У [fabric.mod.json](file:///e:/theetched/src/main/resources/fabric.mod.json) зафіксовано `"license": "GPL-3.0-only"` та `"custom": {"etched:resource_license": "All Rights Reserved (c) 2021 Moonflower Studio (assets/ and data/)"}` — підтверджено по логу `runServer`, що попереджень Fabric Loader про `fabric.mod.json` немає.

---

## Зафіксовані версії інструментарію (Фаза 1, перевірено по офіційних API)
| Компонент | Версія | Джерело перевірки |
|---|---|---|
| JDK | OpenJDK 21 (`C:\Program Files\Java\jdk-21.0.11`) | Локальний JDK 21 + `JavaLanguageVersion.of(21)` |
| Gradle | `9.9.3` | Підтверджено по `https://services.gradle.org/versions/current` (`gradle-9.9.3-bin.zip`, `buildTime=20261127140414+0000`) |
| Fabric Loom | `1.14.10` | `maven.fabricmc.net` `.module` (остання стабільна гілка під JVM 21; `1.19.7` вимагає JVM 25) |
| Minecraft | `1.21.1` | Незмінно |
| Mappings | Mojang Official + Parchment `1.21.1 / 2024.11.17` | `maven.parchmentmc.org` |
| Fabric Loader | `0.20.1` | `meta.fabricmc.net/v2/versions/loader/1.21.1` |
| Fabric API | `0.116.18+1.21.1` | Modrinth API (`P7dR8mSH`) |
| JLayer (MP3) | `com.github.umjammer:jlayer:1.0.3` | JitPack, запаковано через `include` у `META-INF/jars/jlayer-1.0.3.jar` |

---

## Аудит усіх 16 оригінальних Mixin-ів під Loom (Mojang + Parchment 1.21.1)

Перевірено через `javap -p` по реальному `minecraft-merged-...-1.21.1-loom.mappings.1_21_1.layered...jar`. У [etched.mixins.json](file:///e:/theetched/src/main/resources/etched.mixins.json) встановлено `"injectors": {"defaultRequire": 1}`. Прогін `-Dmixin.debug.verify=true` / `MixinEnvironment.getCurrentEnvironment().audit()` буде виконано на клієнті та сервері після переносу mixin-ів (до Воріт 3 для common mixin-ів і до Воріт 4 для client mixin-ів).

| # | Mixin оригіналу | Цільовий клас MC 1.21.1 | Статус на Fabric 1.21.1 | Застосовується (dev audit) | Деталі / Необхідні правки |
|---|---|---|---|---|---|
| 1 | `NoteBlockMixin` | `net.minecraft.world.level.block.NoteBlock` | **працює** | не перевірено (Фаза 3) | Перевизначає `isPathfindable(BlockState, PathComputationType)` з `BlockBehaviour`. Без змін. |
| 2 | `StructureTemplatePoolAccessor` | `StructureTemplatePool` | **працює** | не перевірено (Фаза 3) | Поле `ObjectArrayList<StructurePoolElement> templates` підтверджено через `javap`. |
| 3 | `VillagerGoalPackagesMixin` | `VillagerGoalPackages` | **працює** | не перевірено (Фаза 3) | `getWorkPackage(VillagerProfession, float)` та `getMinimalLookBehavior()` підтверджені; замінити `EtchedVillagers.BARD.get()` на пряме поле `EtchedVillagers.BARD`. |
| 4 | `component.JukeboxSongMixin` | `JukeboxSong` | **працює** | не перевірено (Фаза 3) | Поля `description` і `soundEvent` підтверджені. Без змін. |
| 5 | `jukebox.JukeboxBlockEntityMixin` | `JukeboxBlockEntity` | **переписано** | не перевірено (Фаза 3/4) | `setTheItem`, `getComparatorOutput`, `canPlaceItem`, `jukeboxSongPlayer`, `onSongChanged`, `item` підтверджені; замінити `PacketDistributor.sendToPlayersNear` на `PlayerLookup.around` + `ServerPlayNetworking.send`. |
| 6 | `jukebox.JukeboxPlayableMixin` | `JukeboxPlayable` | **працює** | не перевірено (Фаза 3) | `tryInsertIntoJukebox(Level, BlockPos, ItemStack, Player)` підтверджено. Без змін. |
| 7 | `jukebox.JukeboxSongPlayerAccessor` | `JukeboxSongPlayer` | **працює** | не перевірено (Фаза 3) | Поле `long ticksSinceSongStarted` підтверджено. Без змін. |
| 8 | `client.entity.ClientLivingEntityMixin` | `LivingEntity` | **працює** | не перевірено (Фаза 4) | `public void tick()` підтверджено. Без змін. |
| 9 | `client.entity.ParrotMixin` | `Parrot` | **працює** | не перевірено (Фаза 4) | `jukebox`, `partyParrot`, `aiStep()` підтверджені. Без змін. |
| 10 | `client.gui.ForgeIngameGuiMixin` | `Gui` | **працює** | не перевірено (Фаза 4) | `renderOverlayMessage(GuiGraphics, DeltaTracker)` підтверджено. Без змін. |
| 11 | `client.gui.GuiAccessor` | `Gui` | **працює** | не перевірено (Фаза 4) | Поля `overlayMessageString`, `overlayMessageTime` підтверджені. Без змін. |
| 12 | `client.gui.GuiMixin` | `Gui` | **працює** | не перевірено (Фаза 4) | `setNowPlaying(Component)` підтверджено. Без змін. |
| 13 | `client.render.HumanoidModelMixin` | `HumanoidModel` | **працює** | не перевірено (Фаза 4) | `leftArm`, `rightArm`, `poseRightArm`, `poseLeftArm`, `setupAttackAnimation` підтверджені. MixinExtras `0.5.5` у Fabric Loader. |
| 14 | `client.render.LevelRendererAccessor` | `LevelRenderer` | **працює** | не перевірено (Фаза 4) | Поле `Map<BlockPos, SoundInstance> playingJukeboxSongs` підтверджено. |
| 15 | `client.render.LevelRendererMixin` | `LevelRenderer` | **переписано** | не перевірено (Фаза 4) | `playJukeboxSong(Holder<JukeboxSong>, BlockPos)` та `notifyNearbyEntities` підтверджені. **КРИТИЧНО:** прибрати `remap = false` у рядках 46 і 51. |
| 16 | `client.render.ParrotModelMixin` | `ParrotModel` | **працює** | не перевірено (Фаза 4) | `head`, `body`, `leftWing`, `rightWing`, `tail`, `getState`, `setupAnim(Parrot, FFFFF)` підтверджені. |
| 17 | `client.sound.ChannelMixin` | `com.mojang.blaze3d.audio.Channel` | **працює** | не перевірено (Фаза 4) | `stop`, `play`, `stopped`, `attachStaticBuffer`, `attachBufferStream` підтверджені. |
| 18 | `client.sound.SoundEngineMixin` | `SoundEngine` | **переписано** | не перевірено (Фаза 4) | `tickNonPaused()` і `play(SoundInstance)` підтверджені. Додати перехоплення `SoundBufferLibrary#getStream` у `play()` для `AbstractOnlineSoundInstance` / `StopListeningSound`. |
| — | `client.ItemStackMixin` *(закоментовано)* | `ItemStack` | **замінено API** | не застосовується | В оригіналі весь файл закоментовано (`// FIXME`), не входив у `etched.mixins.json` (замінено на `ItemTooltipCallback`). |

### Нові Fabric-специфічні Mixin-и (замість NeoForge Event/Extension хуків)
1. `GrindstoneMenuMixin` (common, Фаза 3) — замінює `GrindstoneEvent.OnPlaceItem` + `AlbumCoverItem#canGrindstoneRepair`.
2. `EntityMixin` (common, Фаза 3) — замінює `EntityTravelToDimensionEvent` (`Entity#changeDimension(DimensionTransition)` підтверджено через `javap`).
3. `ItemEntityMixin` (client, Фаза 4) — замінює `BoomboxItem#onEntityItemUpdate`.
4. `SeparateTransformsBakedModel` / `ItemRendererMixin` (client, Фаза 4) — замінює `"loader": "neoforge:separate_transforms"` для бумбокса.

---

## Фаза 2: Ресурси та дані — аудит шляхів і вмісту (SHA-256)

- Скопійовано **158 файлів** (`assets/**`, `data/**`, `etched.logo.png`) з `upstream-etched/src/main/resources` та `upstream-etched/src/generated/resources` (без `.cache/`).
- Перевірка SHA-256: **`158/158` ідентичні байт-в-байт (`0` розбіжностей, `0` пропусків)**.
- Каталогів `data/neoforge/`, `data/forge/`, умов `"neoforge:..."` / `"forge:..."` у рецептах і лут-таблицях **не виявлено** (усі `"conditions"` у `advancement/` та `loot_table/` — суто ванільні `minecraft:*`).

### Таблиця loader-залежних файлів та метаданих

| Файл / шлях | Чому loader-залежний | Рішення |
|---|---|---|
| `META-INF/accesstransformer.cfg` | Формат NeoForge Access Transformer | Не копіюється; перенесено 1:1 у [etched.accesswidener](file:///e:/theetched/src/main/resources/etched.accesswidener) (Фаза 1). |
| `src/main/templates/META-INF/neoforge.mods.toml` | Метадані NeoForge | Не копіюється; перенесено 1:1 у [fabric.mod.json](file:///e:/theetched/src/main/resources/fabric.mod.json) (Фаза 1). |
| `pack.mcmeta` | Містить NeoForge template placeholder `"${mod_id} mod resources"` (`pack_format: 9`) | Не копіюється; Fabric Loader автоматично генерує віртуальний `pack.mcmeta` для моду з `fabric.mod.json`. |
| `data/c/tags/block/villager_job_sites.json` | Тег простору `c:` | Скопійовано байт-в-байт; підтверджено збіг із `ConventionalBlockTags.VILLAGER_JOB_SITES` у `fabric-convention-tags-v2` (`javap`). |
| `data/c/tags/entity_type/minecarts.json` | Тег простору `c:` | Скопійовано байт-в-байт; підтверджено збіг із `ConventionalEntityTypeTags.MINECARTS` у `fabric-convention-tags-v2` (`javap`). |
| `data/c/tags/item/music_discs.json` | Тег простору `c:` | Скопійовано байт-в-байт; підтверджено збіг із `ConventionalItemTags.MUSIC_DISCS` у `fabric-convention-tags-v2` (`javap`). |
| `data/c/tags/item/paper.json` | Тег простору `c:` | Скопійовано байт-в-байт; стандартний крос-лоадерний тег `#c:paper`, використовується в рецептах `music_label.json` та `album_cover.json`. |
| `assets/etched/pinwheel/{animations,geometry}/villager.json` | Залишкові файли від Pollinated/Pinwheel з попередніх версій MC (не використовуються в 1.21.x, але є в `upstream-etched`) | Скопійовано байт-в-байт для 100% паритету ресурсів. |
| `assets/etched/models/item/boombox.json` | Містить `"loader": "neoforge:separate_transforms"` (перемикає 3D-модель `boombox_in_hand` та 2D-модель `boombox_gui` залежно від `ItemDisplayContext`) | **У Фазі 2 скопійовано байт-в-байт без змін. Відкрита задача для CLIENT-PORTER (Фаза 4)** — див. технічний план нижче. |
| `assets/etched/models/item/boombox_playing.json` | Містить `"loader": "neoforge:separate_transforms"` (`boombox_in_hand_playing` vs `boombox_gui`) | **У Фазі 2 скопійовано байт-в-байт без змін. Відкрита задача для CLIENT-PORTER (Фаза 4)** — див. технічний план нижче. |

### Підготовлений підхід для `boombox.json` / `boombox_playing.json` (Фаза 4, CLIENT-PORTER)
- **Перевірений API (`fabric-model-loading-api-v1` `2.1.0+b4d813fc19`, перевірено через `javap`):**
  - `ModelLoadingPlugin.register(ModelLoadingPlugin.Context)` (`net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin`)
  - `Context#addModels(ResourceLocation...)` — додає `etched:item/boombox_gui`, `etched:item/boombox_in_hand`, `etched:item/boombox_in_hand_playing`.
  - `Context#modifyModelAfterBake()` (`ModelModifier.AfterBake`) або `Context#resolveModel()` (`ModelResolver`) — перехоплює `etched:item/boombox` та `etched:item/boombox_playing` і повертає кастомний `SeparateTransformsBakedModel implements BakedModel`, що зберігає `base` (`boombox_in_hand` / `boombox_in_hand_playing`), `guiModel` (`boombox_gui` для перспектив `GUI`, `GROUND`, `FIXED`), та `ItemOverrides` (`etched:playing`).
  - Під час рендеру предмету (`ItemRenderer#render`) перспектива `ItemDisplayContext` визначає, яку `BakedModel` відрендерити (`guiModel` для `GUI`/`GROUND`/`FIXED`, `base` для всіх інших), зберігаючи 100% візуальний паритет з NeoForge без злиття моделей.
  - Джерела: `fabric-model-loading-api-v1` (`ModelLoadingPlugin.Context`, `ModelModifier.AfterBake`, `ModelResolver`) у `fabric-api 0.116.18+1.21.1` та [Fabric Model Loading API docs](https://docs.fabricmc.net/).

---

## Loader-залежні зміни (загальний журнал)
1. **Формат конфігів (`toml → json`):** Замість `ModConfigSpec` (NeoForge TOML) у Фазі 3 буде реалізовано власну легковагову JSON-конфігурацію на вбудованому `Gson` (`config/etched-client.json`, `config/etched-server.json`) зі збереженням 1:1 усіх 4 ключів та дефолтних значень (`forceStereo=false`, `smoothParrotAnimation=true`, `useBoomboxMenu=false`, `useAlbumCoverMenu=false`).

---

## ⛔ BLOCKER #1: Опціональна інтеграція Sophisticated Core
- **Рішення користувача (Ворота 0):**
  - **Фази 1–5:** **Варіант А** — без Sophisticated Core, чистий запуск лише з Fabric API.
  - **Після Воріт 5:** Окрема обмежена перевірка **Варіанту Б** — перевірити сумісність API неофіційного Fabric-порту (`salandora`) з `IDiscHandler` / `DiscHandlerRegistry` / `StorageSoundHandler`.

---

## Історія воріт
- **Ворота 0:** ✅ ПРОЙДЕНО (коміт `42e2011`).
- **Ворота 1:** ✅ ПРОЙДЕНО з умовами (коміт `1d39efd`; умови 2 і 3 виконано, умова 1 `defaultRequire: 1` вже в `etched.mixins.json`, аудит-прогін буде виконано після переносу mixin-ів у Фазах 3–4).
- **Ворота 2:** ✅ ПРОЙДЕНО з умовами (умови по `fabric.mod.json` / `GPL-3.0-only`, відсутність попереджень Loader та пункт перехресного завантаження світу в `MECHANICS_CHECKLIST.md` виконано в 3a).
- **Фаза 3a:** ⏳ Очікує підтвердження чекпоінту (компоненти, звуки, блоки, предмети, creative tab, `EtchedConfig` Gson 1:1).
