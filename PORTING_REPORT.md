# PORTING_REPORT.md — Звіт портування Etched (NeoForge 1.21.1 → Fabric 1.21.1)

## Поточний статус
- **Поточна фаза:** Фаза 3c — Ядро завершено (джерела завантаження, `EtchingMenu` URL-валідація, усі 10 common mixin-ів пройшли `MixinEnvironment.audit()` + `-Dmixin.debug.verify=true`, дослівний diff з NeoForge `0` розбіжностей), подано на **Ворота 3**.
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

| # | Mixin оригіналу | Цільовий клас MC 1.21.1 | Статус на Fabric 1.21.1 | Застосовується (сервер / клієнт) | Деталі / Необхідні правки |
|---|---|---|---|---|---|
| 1 | `NoteBlockMixin` | `net.minecraft.world.level.block.NoteBlock` | **працює** | **сервер: ✅ audit OK** / клієнт: Фаза 4 | Перевизначає `isPathfindable(BlockState, PathComputationType)` з `BlockBehaviour`. Без змін. |
| 2 | `StructureTemplatePoolAccessor` | `StructureTemplatePool` | **працює** | **сервер: ✅ audit OK** / клієнт: Фаза 4 | Поле `ObjectArrayList<StructurePoolElement> templates` підтверджено через `javap`. |
| 3 | `VillagerGoalPackagesMixin` | `VillagerGoalPackages` | **працює** | **сервер: ✅ audit OK** / клієнт: Фаза 4 | `getWorkPackage(VillagerProfession, float)` та `getMinimalLookBehavior()` підтверджені; замінити `EtchedVillagers.BARD.get()` на пряме поле `EtchedVillagers.BARD`. |
| 4 | `component.JukeboxSongMixin` | `JukeboxSong` | **працює** | **сервер: ✅ audit OK** / клієнт: Фаза 4 | Поля `description` і `soundEvent` підтверджені. Без змін. |
| 5 | `jukebox.JukeboxBlockEntityMixin` | `JukeboxBlockEntity` | **переписано** | **сервер: ✅ audit OK** / клієнт: Фаза 4 | `setTheItem`, `getComparatorOutput`, `canPlaceItem` підтверджені; `ClientboundPlayBlockMusicPacket` broadcast буде підключено у Фазі 4. |
| 6 | `jukebox.JukeboxPlayableMixin` | `JukeboxPlayable` | **працює** | **сервер: ✅ audit OK** / клієнт: Фаза 4 | `tryInsertIntoJukebox(Level, BlockPos, ItemStack, Player)` підтверджено. Без змін. |
| 7 | `jukebox.JukeboxSongPlayerAccessor` | `JukeboxSongPlayer` | **працює** | **сервер: ✅ audit OK** / клієнт: Фаза 4 | Поле `long ticksSinceSongStarted` підтверджено. Без змін. |
| 8 | `client.entity.ClientLivingEntityMixin` | `LivingEntity` | **працює** | сервер: N/A (client) / клієнт: не перевірено (Фаза 4) | `public void tick()` підтверджено. Без змін. |
| 9 | `client.entity.ParrotMixin` | `Parrot` | **працює** | сервер: N/A (client) / клієнт: не перевірено (Фаза 4) | `jukebox`, `partyParrot`, `aiStep()` підтверджені. Без змін. |
| 10 | `client.gui.ForgeIngameGuiMixin` | `Gui` | **працює** | сервер: N/A (client) / клієнт: не перевірено (Фаза 4) | `renderOverlayMessage(GuiGraphics, DeltaTracker)` підтверджено. Без змін. |
| 11 | `client.gui.GuiAccessor` | `Gui` | **працює** | сервер: N/A (client) / клієнт: не перевірено (Фаза 4) | Поля `overlayMessageString`, `overlayMessageTime` підтверджені. Без змін. |
| 12 | `client.gui.GuiMixin` | `Gui` | **працює** | сервер: N/A (client) / клієнт: не перевірено (Фаза 4) | `setNowPlaying(Component)` підтверджено. Без змін. |
| 13 | `client.render.HumanoidModelMixin` | `HumanoidModel` | **працює** | сервер: N/A (client) / клієнт: не перевірено (Фаза 4) | `leftArm`, `rightArm`, `poseRightArm`, `poseLeftArm`, `setupAttackAnimation` підтверджені. |
| 14 | `client.render.LevelRendererAccessor` | `LevelRenderer` | **працює** | сервер: N/A (client) / клієнт: не перевірено (Фаза 4) | Поле `Map<BlockPos, SoundInstance> playingJukeboxSongs` підтверджено. |
| 15 | `client.render.LevelRendererMixin` | `LevelRenderer` | **переписано** | сервер: N/A (client) / клієнт: не перевірено (Фаза 4) | `playJukeboxSong` та `notifyNearbyEntities` підтверджені. **КРИТИЧНО:** прибрати `remap = false`. |
| 16 | `client.render.ParrotModelMixin` | `ParrotModel` | **працює** | сервер: N/A (client) / клієнт: не перевірено (Фаза 4) | `head`, `body`, `leftWing`, `rightWing`, `tail`, `getState`, `setupAnim` підтверджені. |
| 17 | `client.sound.ChannelMixin` | `com.mojang.blaze3d.audio.Channel` | **працює** | сервер: N/A (client) / клієнт: не перевірено (Фаза 4) | `stop`, `play`, `stopped`, `attachStaticBuffer`, `attachBufferStream` підтверджені. |
| 18 | `client.sound.SoundEngineMixin` | `SoundEngine` | **переписано** | сервер: N/A (client) / клієнт: не перевірено (Фаза 4) | `tickNonPaused()` і `play(SoundInstance)` підтверджені. Перехоплення `SoundBufferLibrary#getStream` у Фазі 4. |
| — | `client.ItemStackMixin` *(закоментовано)* | `ItemStack` | **замінено API** | не застосовується | В оригіналі весь файл закоментовано (`// FIXME`), не входив у `etched.mixins.json` (замінено на `ItemTooltipCallback`). |

### Нові Fabric-специфічні Mixin-и (замість NeoForge Event/Extension хуків)
1. `GrindstoneMenuMixin` + `GrindstoneInputSlotMixin` (common, Фаза 3c) — **сервер: ✅ audit OK** / клієнт: Фаза 4. Замінює `GrindstoneEvent.OnPlaceItem` + `AlbumCoverItem#canGrindstoneRepair` (цілі `GrindstoneMenu#computeResult` і `GrindstoneMenu$2`/`$3#mayPlace`, перевірено по `javap`).
2. `EntityMixin` (common, Фаза 3c) — **сервер: ✅ audit OK** / клієнт: Фаза 4. Замінює `EntityTravelToDimensionEvent` (`Entity#changeDimension(DimensionTransition)` `@At("HEAD")`, перевірено по `javap`).
3. `ItemEntityMixin` (client, Фаза 4) — сервер: N/A / клієнт: Фаза 4. Перевірено реальний NeoForge-патч `neoforge-21.1.77-sources.jar` (`ItemEntity.java:132`: `if (getItem().onEntityItemUpdate(this)) return;` на самому початку `tick()`).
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
1. **Формат конфігів (`toml → json`):** Замість `ModConfigSpec` (NeoForge TOML) реалізовано власну легковагову JSON-конфігурацію на вбудованому `Gson` (`config/etched-client.json`, `config/etched-server.json`) зі збереженням 1:1 усіх 4 ключів та дефолтних значень (`forceStereo=false`, `smoothParrotAnimation=true`, `useBoomboxMenu=false`, `useAlbumCoverMenu=false`).

### Аналіз читання конфігів та синхронізації (умова 1 чекпоінту 3a)
| Конфіг / ключ | Де читається в оригіналі | Сторона виконання | Потрібна S2C-синхронізація? |
|---|---|---|---|
| `CLIENT_CONFIG.forceStereo` (`Game Feel / Force Stereo`) | `AbstractOnlineSoundInstance.java:59` | Лише клієнт | Ні |
| `CLIENT_CONFIG.smoothParrotAnimation` (`Game Feel / Smooth Parrot Animation`) | `ParrotModelMixin.java:46` | Лише клієнт | Ні |
| `SERVER_CONFIG.useBoomboxMenu` (`Boombox / Use boombox menu`) | `BoomboxItem.java:107, 120, 148` (`use`, `overrideStackedOnOther`, `overrideOtherStackedOnMe`) | **Клієнт і сервер** | **Так** — додати `ClientboundSyncConfigPacket` у Фазі 4 (відправка на `ServerPlayConnectionEvents.JOIN`, скидання на `ClientPlayConnectionEvents.DISCONNECT`) |
| `SERVER_CONFIG.useAlbumCoverMenu` (`Album Cover / Use album cover menu`) | `AlbumCoverItem.java:37, 59, 94` (`use`, `overrideStackedOnOther`, `overrideOtherStackedOnMe`) | **Клієнт і сервер** | **Так** — у тому самому `ClientboundSyncConfigPacket` |

### Верифікація `ExtendedScreenHandlerType` і всіх 5 меню (умова 5 чекпоінту 3a)
Перевірено через `javap` по `fabric-screen-handler-api-v1-1.3.91+b559734419.jar`:
- `ExtendedScreenHandlerType<T, D>(ExtendedFactory<T, D>, StreamCodec<? super RegistryFriendlyByteBuf, D>)`
- `ExtendedScreenHandlerFactory<D> extends MenuProvider` (`D getScreenOpeningData(ServerPlayer)`)

| Меню ID | Дані NeoForge при відкритті | Реалізація Fabric 1.21.1 | Статус GUI |
|---|---|---|---|
| `etched:etching_table` | Немає | Ванільний `MenuType<EtchingMenu>` | серверна частина готова; екран **працює лише в Фазі 4** |
| `etched:album_jukebox` | `buf.writeBlockPos(pos)` | `ExtendedScreenHandlerType<AlbumJukeboxMenu, BlockPos>(AlbumJukeboxMenu::new, BlockPos.STREAM_CODEC)` + `AlbumJukeboxBlockEntity implements ExtendedScreenHandlerFactory<BlockPos>` | серверна частина готова; екран **працює лише в Фазі 4** |
| `etched:boombox` | Немає | Ванільний `MenuType<BoomboxMenu>` | серверна частина готова; екран **працює лише в Фазі 4** |
| `etched:album_cover` | Немає | Ванільний `MenuType<AlbumCoverMenu>` | серверна частина готова; екран **працює лише в Фазі 4** |
| `etched:radio` | `buf.writeUtf(url != null ? url : "")` | `ExtendedScreenHandlerType<RadioMenu, String>((id, inv, url) -> new RadioMenu(id, url), ByteBufCodecs.STRING_UTF8)` + `RadioBlock` `ExtendedScreenHandlerFactory<String>` | серверна частина готова; екран **працює лише в Фазі 4** |

### Точний список 6 помилок логу `runServer` у 3a → 0 помилок у 3b (умова 3)
1. `Couldn't load tag minecraft:acquirable_job_site as it is missing following references: etched:bard (from etched)` → **зникла в 3b** (`EtchedVillagers.BARD_POI`).
2. `Couldn't load tag c:minecarts as it is missing following references: etched:jukebox_minecart (from etched)` → **зникла в 3b** (`EtchedEntities.JUKEBOX_MINECART`).
3. `Couldn't load tag minecraft:village as it is missing following references: #minecraft:acquirable_job_site (from vanilla)` → каскад від #1, **зникла в 3b**.
4. `Parsing error loading recipe etched:music_disc_cloning (Unknown registry key ... etched:music_disc_cloning)` → **зникла в 3b** (`EtchedRecipes.CLONE_MUSIC_DISC`).
5. `Parsing error loading recipe etched:dye_music_label (Unknown registry key ... etched:dye_music_label)` → **зникла в 3b** (`EtchedRecipes.DYE_MUSIC_LABEL`).
6. `Parsing error loading recipe etched:merge_music_label (Unknown registry key ... etched:merge_music_label)` → **зникла в 3b** (`EtchedRecipes.COMPLEX_MUSIC_LABEL`).

### Паритет реєстрів (умова 2 — `[RegistryAudit]` у 3b проти upstream NeoForge 1.21.x)
| Реєстр / ID | upstream (NeoForge 1.21.x) | fabric (Fabric 1.21.1 `[RegistryAudit]`) | Збіг |
|---|---|---|---|
| `block` (3) | `etched:album_jukebox`, `etched:etching_table`, `etched:radio` | `etched:album_jukebox`, `etched:etching_table`, `etched:radio` | ✅ 100% |
| `item` (10) | `etched:album_cover`, `etched:album_jukebox`, `etched:blank_music_disc`, `etched:boombox`, `etched:etched_music_disc`, `etched:etching_table`, `etched:jukebox_minecart`, `etched:music_label`, `etched:portal_radio`, `etched:radio` | `etched:album_cover`, `etched:album_jukebox`, `etched:blank_music_disc`, `etched:boombox`, `etched:etched_music_disc`, `etched:etching_table`, `etched:jukebox_minecart`, `etched:music_label`, `etched:portal_radio`, `etched:radio` | ✅ 100% |
| `block_entity_type` (2) | `etched:album_jukebox`, `etched:radio` | `etched:album_jukebox`, `etched:radio` | ✅ 100% |
| `entity_type` (1) | `etched:jukebox_minecart` | `etched:jukebox_minecart` | ✅ 100% |
| `menu` (5) | `etched:album_cover`, `etched:album_jukebox`, `etched:boombox`, `etched:etching_table`, `etched:radio` | `etched:album_cover`, `etched:album_jukebox`, `etched:boombox`, `etched:etching_table`, `etched:radio` | ✅ 100% |
| `recipe_serializer` (3) | `etched:dye_music_label`, `etched:merge_music_label`, `etched:music_disc_cloning` | `etched:dye_music_label`, `etched:merge_music_label`, `etched:music_disc_cloning` | ✅ 100% |
| `sound_event` (1) | `etched:ui.etching_table.take_result` | `etched:ui.etching_table.take_result` | ✅ 100% |
| `data_component_type` (7) | `etched:album`, `etched:album_cover`, `etched:disc_appearance`, `etched:music`, `etched:music_label`, `etched:paused`, `etched:playing_record` | `etched:album`, `etched:album_cover`, `etched:disc_appearance`, `etched:music`, `etched:music_label`, `etched:paused`, `etched:playing_record` | ✅ 100% |
| `point_of_interest_type` (1) | `etched:bard` | `etched:bard` | ✅ 100% |
| `villager_profession` (1) | `etched:bard` | `etched:bard` | ✅ 100% |
| **Разом** | **34 ID** | **34 ID** | **✅ 34/34 (0 розбіжностей)** |

### Creative Tabs (`runClient`, умова 4)
Оригінал не створює власної вкладки, а додає предмети у 3 ванільні вкладки в точному порядку (`EtchedClient.java:84-98`) — відтворено 1:1 в `Etched.java#registerItemGroups()`:
- `TOOLS_AND_UTILITIES`: `music_label`, `blank_music_disc`, `boombox`, `album_cover`
- `REDSTONE_BLOCKS`: `jukebox_minecart`
- `FUNCTIONAL_BLOCKS`: `etching_table`, `album_jukebox`, `radio`
Лог `runClient`: **0** missing model / missing texture / missing lang попереджень для `etched`; `config/etched-client.json` згенеровано 1:1.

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
- **Фаза 3a:** ✅ ПРОЙДЕНО з умовами (коміт `5a10499`; усі 5 умов виконано в 3b).
### Результати серверних тестів 3b/3c та дослівного порівняння з NeoForge `upstream-etched` (умови 1–3, 6–7)
| Перевірка | NeoForge 1.21.1 (`upstream-etched` `runServer`) | Fabric 1.21.1 (`runServer` `-Detched.runSelfTest=true`) | Статус |
|---|---|---|---|
| Дослівний diff `[RegistryAudit]` (10 реєстрів, 34 ID) | 10 рядків, 34 ID | 10 рядків, 34 ID (`Compare-Object`: **0 differences**) | ✅ 100% паритет |
| Тег `#c:music_discs` | `count=20` | `count=20` (`hasVanilla13=true`, `hasEtchedDisc=true`) | ✅ 100% паритет |
| Клонування vanilla & etched диска + `getRecipeRemainder` | Підтримує всі 20 дисків, оригінал лишається | `CloneVanilla`: `matches=true`, `result=music_disc_13`, `rem0=music_disc_13`, `rem1=empty`; `CloneEtched`: `matches=true`, `result=etched_music_disc`, `rem0=etched_music_disc`, `rem1=empty` | ✅ 100% паритет |
| `MinecartJukebox` summon + drop + destroy | `dropItem=etched:jukebox_minecart` | `summoned id=1`, `dropItem=etched:jukebox_minecart`, `destroyed removed=true` | ✅ OK |
| Селянин `Bard` торги (рівні 1–5) | 6 / 2 / 7 / 2 / 14 (2 + 12 `#creeper_drop_music_discs`) | 6 / 2 / 7 / 2 / 14 (2 + 12 `#creeper_drop_music_discs`) | ✅ 100% паритет |
| Структури 5 village Bard houses (`data/etched/structures/...`) | `loaded=false` (у MC 1.21.1 ванільний каталог — `structure/`, а не `structures/` — **баг в upstream**) | `loaded=false` (усі 5 — ідентично upstream; не «покращувалось» за Золотим правилом 3) | ✅ 1:1 з upstream *(зафіксовано як відома особливість upstream)* |
| `AlbumJukeboxBlockEntity` NBT + перезапуск сервера | `{Items:[{Slot:0b,count:1,id:"minecraft:music_disc_13"}],id:"etched:album_jukebox",x:0,y:100,z:0}` | SAVED та RELOADED після рестарту: `{Items:[{Slot:0b,count:1,id:"minecraft:music_disc_13"}],id:"etched:album_jukebox",x:0,y:100,z:0}` | ✅ 100% посимвольний збіг |
| `RadioBlockEntity` NBT + перезапуск сервера | `{Url:"https://example.com/test.ogg",id:"etched:radio",x:1,y:100,z:0}` | SAVED та RELOADED після рестарту: `{Url:"https://example.com/test.ogg",id:"etched:radio",x:1,y:100,z:0}` | ✅ 100% посимвольний збіг |
| Невалідний URL у `SoundSourceManager.resolveTracks` | Завершує `CompletableFuture` з помилкою без крашу | `Invalid URL handled gracefully: ExecutionException` (без крашу) | ✅ 100% паритет |
| Запуски `runServer` після кожного підкроку 3c (умова 7) | — | 3c-1 (`task-416`): OK; 3c-2 pass 1 (`task-436`, +mixin audit): OK; 3c-2 pass 2 (`task-442`, reload): OK — 0 `NoClassDefFoundError` | ✅ OK |

- **Фаза 3b:** ✅ ПРОЙДЕНО з умовами (коміт `0cd7ac7`; усі 8 умов виконано в 3c).
- **Фаза 3c / Ворота 3:** ⏳ Очікує підтвердження користувача.
