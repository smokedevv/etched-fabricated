# PORTING_REPORT.md — Звіт портування Etched (NeoForge 1.21.1 → Fabric 1.21.1)

## Поточний статус
- **Поточна фаза:** Фаза 4 — Мережа (`CustomPacketPayload`, `ClientboundSyncConfigPacket`), клієнтський аудіо-рушій, усі 6 екранів, рендерери (`AlbumCoverItemRenderer`, `JukeboxMinecartRenderer`, `SeparateTransformsBakedModel` для бумбокса) та всі 13 client mixin-ів перенесено; `MixinEnvironment.audit()` + `-Dmixin.debug.verify=true` пройдено на сервері (9/9 common) та клієнті (22/22: 9 common + 13 client); подано на **Ворота 4**.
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

## Аудит усіх Mixin-ів під Loom (Mojang + Parchment 1.21.1)

Усі 22 активні mixin-и (9 common + 13 client) перевірено через `javap -p` по `minecraft-merged-...-1.21.1-loom.mappings.1_21_1.layered...jar`, зібрано з `"injectors": {"defaultRequire": 1}` у [etched.mixins.json](file:///e:/theetched/src/main/resources/etched.mixins.json) та прогнано з `-Dmixin.debug.verify=true` + `MixinEnvironment.getCurrentEnvironment().audit()` на **`runServer` (9/9 common PASSED)** і **`runClient` (22/22 PASSED, 0 помилок)**.

| # | Mixin | Цільовий клас MC 1.21.1 | Статус на Fabric 1.21.1 | Застосовується (сервер / клієнт) | Деталі / Правки |
|---|---|---|---|---|---|
| 1 | `NoteBlockMixin` | `net.minecraft.world.level.block.NoteBlock` | **працює** | **сервер: ✅ audit OK / клієнт: ✅ audit OK** | Перевизначає `isPathfindable(BlockState, PathComputationType)` з `BlockBehaviour`. Без змін. |
| 2 | `StructureTemplatePoolAccessor` | `StructureTemplatePool` | **ВИДАЛЕНО** | **видалено за рішенням людини** | Видалено разом із 5 неробочими структурами village Bard houses (рішення людини на Воротах 3; більше ніде не використовувався). |
| 3 | `VillagerGoalPackagesMixin` | `VillagerGoalPackages` | **працює** | **сервер: ✅ audit OK / клієнт: ✅ audit OK** | `getWorkPackage(VillagerProfession, float)` та `getMinimalLookBehavior()`; замінено `EtchedVillagers.BARD.get()` на `EtchedVillagers.BARD`. |
| 4 | `component.JukeboxSongMixin` | `JukeboxSong` | **працює** | **сервер: ✅ audit OK / клієнт: ✅ audit OK** | Поля `description` і `soundEvent`. Без змін. |
| 5 | `jukebox.JukeboxBlockEntityMixin` | `JukeboxBlockEntity` | **переписано** | **сервер: ✅ audit OK / клієнт: ✅ audit OK** | `setTheItem`, `getComparatorOutput`, `canPlaceItem`; у Фазі 4 підключено broadcast `ClientboundPlayBlockMusicPacket` через `EtchedMessages.sendToTracking(...)`. |
| 6 | `jukebox.JukeboxPlayableMixin` | `JukeboxPlayable` | **працює** | **сервер: ✅ audit OK / клієнт: ✅ audit OK** | `tryInsertIntoJukebox(Level, BlockPos, ItemStack, Player)`. Без змін. |
| 7 | `jukebox.JukeboxSongPlayerAccessor` | `JukeboxSongPlayer` | **працює** | **сервер: ✅ audit OK / клієнт: ✅ audit OK** | Поле `long ticksSinceSongStarted`. Без змін. |
| 8 | `client.entity.ClientLivingEntityMixin` | `LivingEntity` | **працює** | **сервер: N/A / клієнт: ✅ audit OK** | `public void tick()`. Без змін. |
| 9 | `client.entity.ParrotMixin` | `Parrot` | **працює** | **сервер: N/A / клієнт: ✅ audit OK** | `jukebox`, `partyParrot`, `aiStep()`. Без змін. |
| 10 | `client.gui.ForgeIngameGuiMixin` | `Gui` | **працює** | **сервер: N/A / клієнт: ✅ audit OK** | `renderOverlayMessage(GuiGraphics, DeltaTracker)`. Без змін. |
| 11 | `client.gui.GuiAccessor` | `Gui` | **працює** | **сервер: N/A / клієнт: ✅ audit OK** | Поля `overlayMessageString`, `overlayMessageTime`. Без змін. |
| 12 | `client.gui.GuiMixin` | `Gui` | **працює** | **сервер: N/A / клієнт: ✅ audit OK** | `setNowPlaying(Component)`. Без змін. |
| 13 | `client.render.HumanoidModelMixin` | `HumanoidModel` | **працює** | **сервер: N/A / клієнт: ✅ audit OK** | `leftArm`, `rightArm`, `poseRightArm`, `poseLeftArm`, `setupAttackAnimation`. |
| 14 | `client.render.LevelRendererAccessor` | `LevelRenderer` | **працює** | **сервер: N/A / клієнт: ✅ audit OK** | Поле `Map<BlockPos, SoundInstance> playingJukeboxSongs`. |
| 15 | `client.render.LevelRendererMixin` | `LevelRenderer` | **переписано** | **сервер: N/A / клієнт: ✅ audit OK** | `playJukeboxSong` та `notifyNearbyEntities`. Прибрано `remap = false` для сумісності з Intermediary. |
| 16 | `client.render.ParrotModelMixin` | `ParrotModel` | **працює** | **сервер: N/A / клієнт: ✅ audit OK** | `head`, `body`, `leftWing`, `rightWing`, `tail`, `getState`, `setupAnim`. |
| 17 | `client.sound.ChannelMixin` | `com.mojang.blaze3d.audio.Channel` | **працює** | **сервер: N/A / клієнт: ✅ audit OK** | `stop`, `play`, `stopped`, `attachStaticBuffer`, `attachBufferStream`. |
| 18 | `client.sound.SoundEngineMixin` | `SoundEngine` | **переписано** | **сервер: N/A / клієнт: ✅ audit OK** | `tickNonPaused()`, `play(SoundInstance)` + `@WrapOperation` на `SoundBufferLibrary#getStream` для маршрутизації `OnlineAudioStreamProvider#getStream` (заміна NeoForge-патчу `SoundInstance#getStream`). |
| — | `client.ItemStackMixin` *(закоментовано)* | `ItemStack` | **замінено API** | не застосовується | В оригіналі весь файл закоментовано (`// FIXME`), не входив у `etched.mixins.json` (замінено на `ItemTooltipCallback`). |

### Нові Fabric-специфічні Mixin-и (замість NeoForge Event/Extension хуків)
1. `GrindstoneMenuMixin` + `GrindstoneInputSlotMixin` (common) — **сервер: ✅ audit OK / клієнт: ✅ audit OK**. Замінює `GrindstoneEvent.OnPlaceItem` + `AlbumCoverItem#canGrindstoneRepair` (`GrindstoneMenu#computeResult` і `GrindstoneMenu$2`/`$3#mayPlace`).
2. `EntityMixin` (common) — **сервер: ✅ audit OK / клієнт: ✅ audit OK**. Замінює `EntityTravelToDimensionEvent` (`Entity#changeDimension(DimensionTransition)` `@At("HEAD")`).
3. `client.entity.ItemEntityMixin` (client) — **сервер: N/A / клієнт: ✅ audit OK**. Відтворює 1:1 NeoForge-патч `neoforge-21.1.77-sources.jar` (`ItemEntity.java:132`): `@Inject(method = "tick", at = @At("HEAD"), cancellable = true)` — викликає `BoomboxItem#onEntityItemUpdate(ItemStack, ItemEntity)` і скасовує `tick()` якщо повертає `true` (у `BoomboxItem` повертає `false`, але контракт збережено 1:1).
4. `client.render.ItemRendererMixin` (client) — **сервер: N/A / клієнт: ✅ audit OK**. У `ItemRenderer#render` підміняє `BakedModel` через `SeparateTransformsBakedModel#getModelForContext(ItemDisplayContext)` для бумбокса (`GUI`/`GROUND`/`FIXED` → `boombox_gui`, решта → `base`).

### Підтвердження експорту всіх 22 Mixin-ів (`-Dmixin.debug.export=true`, умова 3 Воріт 4)
Перевірено наявність трансформованих `.class`-файлів у `run/server/.mixin.out/class/` та `run/.mixin.out/class/` і підтверджено через `javap -p` присутність згенерованих `handler$*$etched$*` / `wrapOperation$*$etched$*` методів:

| # | Mixin | Цільовий клас у `.mixin.out/class/` | Експортовано (сервер) | Експортовано (клієнт) | Сторона |
|---|---|---|---|---|---|
| 1 | `EntityMixin` | `net/minecraft/world/entity/Entity.class` | ✅ `True` | ✅ `True` (`handler$...$etched$warpRadioToPortalRadio`) | common |
| 2 | `GrindstoneInputSlotMixin` | `net/minecraft/world/inventory/GrindstoneMenu$2.class` та `$3.class` | ✅ `True` (обидва) | ✅ `True` (`handler$...$etched$allowAlbumCover`) | common |
| 3 | `GrindstoneMenuMixin` | `net/minecraft/world/inventory/GrindstoneMenu.class` | ✅ `True` | ✅ `True` (`handler$...$etched$computeAlbumCoverResult`) | common |
| 4 | `NoteBlockMixin` | `net/minecraft/world/level/block/NoteBlock.class` | ✅ `True` | ✅ `True` | common |
| 5 | `VillagerGoalPackagesMixin` | `net/minecraft/world/entity/ai/behavior/VillagerGoalPackages.class` | ✅ `True` | ✅ `True` | common |
| 6 | `component.JukeboxSongMixin` | `net/minecraft/world/item/JukeboxSong.class` | ✅ `True` | ✅ `True` | common |
| 7 | `jukebox.JukeboxBlockEntityMixin` | `net/minecraft/world/level/block/entity/JukeboxBlockEntity.class` | ✅ `True` | ✅ `True` | common |
| 8 | `jukebox.JukeboxPlayableMixin` | `net/minecraft/world/item/JukeboxPlayable.class` | ✅ `True` | ✅ `True` | common |
| 9 | `jukebox.JukeboxSongPlayerAccessor` | `net/minecraft/world/item/JukeboxSongPlayer.class` | ✅ `True` | ✅ `True` | common |
| 10 | `client.entity.ClientLivingEntityMixin` | `net/minecraft/world/entity/LivingEntity.class` | N/A (client) | ✅ `True` | client |
| 11 | `client.entity.ItemEntityMixin` | `net/minecraft/world/entity/item/ItemEntity.class` | N/A (client) | ✅ `True` (`handler$...$etched$onEntityItemUpdate`) | client |
| 12 | `client.entity.ParrotMixin` | `net/minecraft/world/entity/animal/Parrot.class` | N/A (client) | ✅ `True` | client |
| 13 | `client.gui.ForgeIngameGuiMixin` | `net/minecraft/client/gui/Gui.class` | N/A (client) | ✅ `True` | client |
| 14 | `client.gui.GuiAccessor` | `net/minecraft/client/gui/Gui.class` | N/A (client) | ✅ `True` | client |
| 15 | `client.gui.GuiMixin` | `net/minecraft/client/gui/Gui.class` | N/A (client) | ✅ `True` | client |
| 16 | `client.render.HumanoidModelMixin` | `net/minecraft/client/model/HumanoidModel.class` | N/A (client) | ✅ `True` | client |
| 17 | `client.render.ItemRendererMixin` | `net/minecraft/client/renderer/entity/ItemRenderer.class` | N/A (client) | ✅ `True` (`localvar$...$etched$applySeparateTransforms`) | client |
| 18 | `client.render.LevelRendererAccessor` | `net/minecraft/client/renderer/LevelRenderer.class` | N/A (client) | ✅ `True` | client |
| 19 | `client.render.LevelRendererMixin` | `net/minecraft/client/renderer/LevelRenderer.class` | N/A (client) | ✅ `True` | client |
| 20 | `client.render.ParrotModelMixin` | `net/minecraft/client/model/ParrotModel.class` | N/A (client) | ✅ `True` | client |
| 21 | `client.sound.ChannelMixin` | `com/mojang/blaze3d/audio/Channel.class` | N/A (client) | ✅ `True` | client |
| 22 | `client.sound.SoundEngineMixin` | `net/minecraft/client/sounds/SoundEngine.class` | N/A (client) | ✅ `True` (`wrapOperation$...$etched$getCustomAudioStream`) | client |

---

## Фаза 2: Ресурси та дані — аудит шляхів і вмісту (SHA-256)

- Початково скопійовано **158 файлів** (`assets/**`, `data/**`, `etched.logo.png`) з `upstream-etched/src/main/resources` та `upstream-etched/src/generated/resources` (без `.cache/`).
- Після виконання рішення людини на Воротах 3 (видалення 5 неробочих `.nbt`-структур village Bard houses) залишилось **153 файли**.
- Повторна перевірка SHA-256 (Фаза 4): **`SHA256_MATCHED=153 MISMATCHES=0 DELETED_COUNT=5`** (усі 5 видалених — виключно `data/etched/structures/village/*/houses/*_bard_house_1.nbt`; усі інші 153 ресурси ідентичні байт-в-байт).
- Каталогів `data/neoforge/`, `data/forge/`, умов `"neoforge:..."` / `"forge:..."` у рецептах і лут-таблицях **не виявлено**.

### Свідома відмінність від upstream (рішення людини на Воротах 3)
- **Що видалено:**
  1. Усі 5 файлів `src/main/resources/data/etched/structures/village/{desert,plains,savanna,snowy,taiga}/houses/*_bard_house_1.nbt` (інших `worldgen/` чи jigsaw JSON-файлів у моді немає).
  2. `SERVER_STARTING`-ін'єкція village houses у [EtchedVillagers.java](file:///e:/theetched/src/main/java/gg/moonflower/etched/core/registry/EtchedVillagers.java).
  3. `StructureTemplatePoolAccessor.java` та його запис у [etched.mixins.json](file:///e:/theetched/src/main/resources/etched.mixins.json) (більше ніде не використовувався).
  4. Невикористовуваний запис `ProcessorLists.EMPTY` у [etched.accesswidener](file:///e:/theetched/src/main/resources/etched.accesswidener).
- **Причина:** В upstream 1.21.1 структури лежали у застарілому каталозі `structures/` замість `structure/`, тому не завантажувались навіть у самій NeoForge-збірці (`loaded=false`). Реальна ігрова поведінка порівняно з оригіналом не змінюється. Це **єдиний** виняток зі SHA-256 контролю ресурсів.
- **Що НЕ змінено:** Селянин `Bard`, POI `etched:bard`, `WorkAtNoteBlock`, усі 5 рівнів торгів (`6 / 2 / 7 / 2 / 14`) та тег `#creeper_drop_music_discs` на 5-му рівні працюють 1:1 з оригіналом.

### Таблиця loader-залежних файлів та метаданих

| Файл / шлях | Чому loader-залежний | Рішення |
|---|---|---|
| `META-INF/accesstransformer.cfg` | Формат NeoForge Access Transformer | Не копіюється; перенесено 1:1 у [etched.accesswidener](file:///e:/theetched/src/main/resources/etched.accesswidener). |
| `src/main/templates/META-INF/neoforge.mods.toml` | Метадані NeoForge | Не копіюється; перенесено 1:1 у [fabric.mod.json](file:///e:/theetched/src/main/resources/fabric.mod.json). |
| `pack.mcmeta` | Містить NeoForge template placeholder `"${mod_id} mod resources"` (`pack_format: 9`) | Не копіюється; Fabric Loader автоматично генерує віртуальний `pack.mcmeta`. |
| `data/c/tags/block/villager_job_sites.json` | Тег простору `c:` | Скопійовано байт-в-байт (`ConventionalBlockTags.VILLAGER_JOB_SITES`). |
| `data/c/tags/entity_type/minecarts.json` | Тег простору `c:` | Скопійовано байт-в-байт (`ConventionalEntityTypeTags.MINECARTS`). |
| `data/c/tags/item/music_discs.json` | Тег простору `c:` | Скопійовано байт-в-байт (`ConventionalItemTags.MUSIC_DISCS`). |
| `data/c/tags/item/paper.json` | Тег простору `c:` | Скопійовано байт-в-байт. |
| `assets/etched/pinwheel/{animations,geometry}/villager.json` | Залишкові файли від Pollinated/Pinwheel | Скопійовано байт-в-байт для 100% паритету ресурсів. |
| `assets/etched/models/item/boombox.json` | Містить `"loader": "neoforge:separate_transforms"` | **Реалізовано у Фазі 4** через `ModelLoadingPlugin` (`ModelModifier.AfterBake`) + [SeparateTransformsBakedModel.java](file:///e:/theetched/src/main/java/gg/moonflower/etched/client/render/model/SeparateTransformsBakedModel.java) + [ItemRendererMixin.java](file:///e:/theetched/src/main/java/gg/moonflower/etched/core/mixin/client/render/ItemRendererMixin.java). JSON-файл залишено байт-в-байт без змін. |
| `assets/etched/models/item/boombox_playing.json` | Містить `"loader": "neoforge:separate_transforms"` (`boombox_in_hand_playing` vs `boombox_gui`) | **Реалізовано у Фазі 4** тим самим механізмом (`etched:playing` override делегується коректно). JSON-файл залишено байт-в-байт без змін. |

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
2. **Синхронізація серверного конфігу (`ClientboundSyncConfigPacket`):** Додано пакет `etched:sync_config`, що передає `useBoomboxMenu` і `useAlbumCoverMenu` при підключенні гравця (`ServerPlayConnectionEvents.JOIN` → `EtchedConfig.Server#applySynced`) і скидає синхронізовані значення при відключенні (`ClientPlayConnectionEvents.DISCONNECT` → `EtchedConfig.Server#resetSynced`). *Примітка:* мод завантажує конфіг на старті й не має команди/події runtime reload.
3. **Виправлення багу upstream у `ClientboundPlayEntityMusicPacket:36`:** В оригіналі декодер читав `action != Action.STOP && buf.readBoolean() && Etched.SOPHSTICATED_CORE_LOADED` (читав 1 байт із буфера навіть коли `SOPHSTICATED_CORE_LOADED == false`, хоча енкодер нічого не записував). Порядок виправлено на `action != Action.STOP && Etched.SOPHSTICATED_CORE_LOADED && buf.readBoolean()`.
4. **Аудіо-стрімінг (`SoundInstance#getStream` → `OnlineAudioStreamProvider`):** Оскільки `SoundInstance#getStream` є патчем NeoForge, створено інтерфейс [OnlineAudioStreamProvider.java](file:///e:/theetched/src/main/java/gg/moonflower/etched/api/sound/OnlineAudioStreamProvider.java) та `@WrapOperation` у [SoundEngineMixin.java](file:///e:/theetched/src/main/java/gg/moonflower/etched/core/mixin/client/sound/SoundEngineMixin.java) на `SoundBufferLibrary#getStream`.

### Аналіз читання конфігів та синхронізації (умова 1 чекпоінту 3a — виконано в Фазі 4)
| Конфіг / ключ | Де читається в оригіналі | Сторона виконання | S2C-синхронізація |
|---|---|---|---|
| `CLIENT_CONFIG.forceStereo` (`Game Feel / Force Stereo`) | `AbstractOnlineSoundInstance.java:59` | Лише клієнт | Не потрібна |
| `CLIENT_CONFIG.smoothParrotAnimation` (`Game Feel / Smooth Parrot Animation`) | `ParrotModelMixin.java:46` | Лише клієнт | Не потрібна |
| `SERVER_CONFIG.useBoomboxMenu` (`Boombox / Use boombox menu`) | `BoomboxItem.java:107, 120, 148` | **Клієнт і сервер** | **✅ Реалізовано** (`ClientboundSyncConfigPacket`, `JOIN` / `DISCONNECT`) |
| `SERVER_CONFIG.useAlbumCoverMenu` (`Album Cover / Use album cover menu`) | `AlbumCoverItem.java:37, 59, 94` | **Клієнт і сервер** | **✅ Реалізовано** (`ClientboundSyncConfigPacket`, `JOIN` / `DISCONNECT`) |

### Верифікація `ExtendedScreenHandlerType` і всіх 5 меню + 6 екранів (Фаза 4)
| Меню / Екран | Дані при відкритті | Реалізація Fabric 1.21.1 | Статус |
|---|---|---|---|
| `etched:etching_table` → `EtchingScreen` | Немає | `MenuType<EtchingMenu>` + `MenuScreens.register` | Зареєстровано, клієнт стартує без помилок *(інтерактивна перевірка GUI — Фаза 5)* |
| `etched:album_jukebox` → `AlbumJukeboxScreen` | `BlockPos` (`BlockPos.STREAM_CODEC`) | `ExtendedScreenHandlerType<AlbumJukeboxMenu, BlockPos>` + `MenuScreens.register` | Зареєстровано, клієнт стартує без помилок *(інтерактивна перевірка GUI — Фаза 5)* |
| `etched:boombox` → `BoomboxScreen` | Немає | `MenuType<BoomboxMenu>` + `MenuScreens.register` | Зареєстровано, клієнт стартує без помилок *(інтерактивна перевірка GUI — Фаза 5)* |
| `etched:album_cover` → `AlbumCoverScreen` | Немає | `MenuType<AlbumCoverMenu>` + `MenuScreens.register` | Зареєстровано, клієнт стартує без помилок *(інтерактивна перевірка GUI — Фаза 5)* |
| `etched:radio` → `RadioScreen` | `String` (`ByteBufCodecs.STRING_UTF8`) | `ExtendedScreenHandlerType<RadioMenu, String>` + `MenuScreens.register` | Зареєстровано, клієнт стартує без помилок *(інтерактивна перевірка GUI — Фаза 5)* |
| `EditMusicLabelScreen` (клієнтський екран без `MenuType`) | `Player`, `InteractionHand`, `ItemStack` | Відкривається з `MusicLabelItem#use` через `EtchedClient#openEditMusicLabelScreen` | Підключено, клієнт стартує без помилок *(інтерактивна перевірка GUI — Фаза 5)* |

### Верифікація усіх 10 предметів та 3 блоків (умова Gate 3 (в) — `EtchedServerSelfTest`)
| Предмет / блок | Результат `runServer` (`-Detched.runSelfTest=true`) |
|---|---|
| `etched:album_cover` | `empty=false`, `maxStack=1` ✅ |
| `etched:album_jukebox` | `empty=false`, `maxStack=64`, блок поставлено + BE NBT збережено/перезавантажено ✅ |
| `etched:blank_music_disc` | `empty=false`, `maxStack=64` ✅ |
| `etched:boombox` | `empty=false`, `maxStack=1` ✅ |
| `etched:etched_music_disc` | `empty=false`, `maxStack=1` ✅ |
| `etched:etching_table` | `empty=false`, `maxStack=64`, блок поставлено (`Block{etched:etching_table}[facing=north]`) ✅ |
| `etched:jukebox_minecart` | `empty=false`, `maxStack=1`, ентіті заспавнено й знищено з дропом `etched:jukebox_minecart` ✅ |
| `etched:music_label` | `empty=false`, `maxStack=64` ✅ |
| `etched:portal_radio` | `empty=false`, `maxStack=64` ✅ |
| `etched:radio` | `empty=false`, `maxStack=64`, блок поставлено + BE NBT збережено/перезавантажено ✅ |

### Точний список 6 помилок логу `runServer` у 3a → 0 помилок у 3b–4 (умова 3)
1. `Couldn't load tag minecraft:acquirable_job_site as it is missing following references: etched:bard (from etched)` → **зникла в 3b** (`EtchedVillagers.BARD_POI`).
2. `Couldn't load tag c:minecarts as it is missing following references: etched:jukebox_minecart (from etched)` → **зникла в 3b** (`EtchedEntities.JUKEBOX_MINECART`).
3. `Couldn't load tag minecraft:village as it is missing following references: #minecraft:acquirable_job_site (from vanilla)` → каскад від #1, **зникла в 3b**.
4. `Parsing error loading recipe etched:music_disc_cloning (Unknown registry key ... etched:music_disc_cloning)` → **зникла в 3b** (`EtchedRecipes.CLONE_MUSIC_DISC`).
5. `Parsing error loading recipe etched:dye_music_label (Unknown registry key ... etched:dye_music_label)` → **зникла в 3b** (`EtchedRecipes.DYE_MUSIC_LABEL`).
6. `Parsing error loading recipe etched:merge_music_label (Unknown registry key ... etched:merge_music_label)` → **зникла в 3b** (`EtchedRecipes.COMPLEX_MUSIC_LABEL`).

### Паритет реєстрів (умова 2 — `[RegistryAudit]` проти запущеного NeoForge `upstream-etched`)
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

### Creative Tabs & Клієнтський запуск (`runClient` Фаза 4)
Оригінал додає предмети у 3 ванільні вкладки в точному порядку (`EtchedClient.java:84-98`) — відтворено 1:1 в `Etched.java#registerItemGroups()`:
- `TOOLS_AND_UTILITIES`: `music_label`, `blank_music_disc`, `boombox`, `album_cover`
- `REDSTONE_BLOCKS`: `jukebox_minecart`
- `FUNCTIONAL_BLOCKS`: `etching_table`, `album_jukebox`, `radio`
Лог `runClient "-Detched.auditMixins=true"` у Фазі 4:
- **`[SelfTest] Mixin audit PASSED on CLIENT!`** (усі 22 mixin-и: 9 common + 13 client з `-Dmixin.debug.verify=true`).
- `Sound engine started`, усі атласи та моделі запечено, **0** missing model / missing texture / missing sound / missing lang попереджень для `etched`.
- **Не перевірено в автоматичному прогоні (потребує інтерактивної сесії у Фазі 5):** інтерактивне відкриття та взаємодія з усіма 6 екранами в singleplayer та multiplayer на виділеному сервері, а також візуальне порівняння скріншотів бумбокса (в руці / GUI / на землі / у рамці) з NeoForge-збіркою.

---

## ⛔ BLOCKER #1: Опціональна інтеграція Sophisticated Core
- **Рішення користувача (Ворота 0):**
  - **Фази 1–5:** **Варіант А** — без Sophisticated Core, чистий запуск лише з Fabric API (`SOPHSTICATED_CORE_LOADED = false`).
  - **Після Воріт 5:** Окрема обмежена перевірка **Варіанту Б** — перевірити сумісність API неофіційного Fabric-порту (`salandora`) з `IDiscHandler` / `DiscHandlerRegistry` / `StorageSoundHandler`.

---

## Історія воріт
- **Ворота 0:** ✅ ПРОЙДЕНО (коміт `42e2011`).
- **Ворота 1:** ✅ ПРОЙДЕНО з умовами (коміт `1d39efd`; усі умови виконано).
- **Ворота 2:** ✅ ПРОЙДЕНО з умовами (усі умови виконано).
- **Фаза 3a:** ✅ ПРОЙДЕНО з умовами (коміт `5a10499`; усі 5 умов виконано).
- **Фаза 3b:** ✅ ПРОЙДЕНО з умовами (коміт `0cd7ac7`; усі 8 умов виконано).
- **Фаза 3c / Ворота 3:** ✅ ПРОЙДЕНО з умовами (коміт `570bf59`; рішення людини щодо видалення 5 village Bard houses, перевірка 10 предметів `GiveItem`, та підключення клієнтського/мережевого шару виконано у Фазі 4).
- **Фаза 4 / Ворота 4:** ✅ ПРОЙДЕНО з умовами (коміт `7698aa6`; умови 1–6 виконуються у Фазі 5 перед фінальним закриттям Фази 5).
- **Фаза 5 (QA / інтерактивна перевірка):** ✅ Усі 14 пунктів Блоку 1 (6 екранів, бумбокс у всіх 4 перспективах + пауза + звук на землі, SoundCloud повний трек + Bandcamp + OGG/MP3, райдужний Now Playing, Portal Radio, Jukebox Minecart, Bard + торги 1–5, танець папуги, невалідний URL) підтверджено людиною в живій грі (`MECHANICS_CHECKLIST.md`: 36 ✅).
- **Фаза 6 (Фінальна чистка та підготовка до GitHub):** ✅ Завершено — додано `smokedev1 (Unofficial Fabric Port)` у `fabric.mod.json` / `gradle.properties`, оновлено посилання на `https://github.com/smokedevv/etched-fabricated` та `.../issues`, створено `README.md`, видалено dev-хуки (`EtchedServerSelfTest`, `writeQaLauncher`, `[RegistryAudit]`), виконано `clean build`.

---

## DEVIATIONS (Повний реєстр відхилень від upstream `1.21.x` @ `9cecd79`)

| # | Відхилення від upstream | Причина | Джерело рішення | Ризик |
|---|---|---|---|---|
| 1 | Видалено 5 структур `data/etched/structures/village/*/houses/*_bard_house_1.nbt`, `StructureTemplatePoolAccessor` та ін'єкцію `SERVER_STARTING` у [EtchedVillagers.java](file:///e:/theetched/src/main/java/gg/moonflower/etched/core/registry/EtchedVillagers.java) | В upstream 1.21.1 файли лежали у застарілому шляху `structures/` замість `structure/` і не завантажувались (`loaded=false`) навіть у NeoForge-збірці | Рішення людини на Воротах 3 | **Нульовий** (реальна поведінка гри ідентична upstream; Bard, POI, `WorkAtNoteBlock` та торги 1–5 не змінено) |
| 2 | Конфігурація на `Gson` (`config/etched-client.json`, `config/etched-server.json`) + пакет [ClientboundSyncConfigPacket.java](file:///e:/theetched/src/main/java/gg/moonflower/etched/common/network/play/ClientboundSyncConfigPacket.java) (`etched:sync_config`) замість NeoForge `ModConfigSpec` (`.toml`) | У Fabric немає вбудованого `ModConfigSpec` та автосинхронізації `SERVER`-конфігу без зовнішніх модів | Узгоджено на Воротах 0 (умова 2) та чекпоінті 3a (умова 1) | **Низький** (усі 4 ключі, секції та дефолти 1:1; `JOIN`/`DISCONNECT` синхронізують і скидають значення; файли `.toml` не читаються напряму) |
| 3 | Порядок умов у декодері [ClientboundPlayEntityMusicPacket.java](file:///e:/theetched/src/main/java/gg/moonflower/etched/common/network/play/ClientboundPlayEntityMusicPacket.java#L36): `action != Action.STOP && Etched.SOPHSTICATED_CORE_LOADED && buf.readBoolean()` замість `action != Action.STOP && buf.readBoolean() && Etched.SOPHSTICATED_CORE_LOADED` | В upstream енкодер пише boolean лише за `action != STOP && SOPHSTICATED_CORE_LOADED`, тоді як декодер читав `buf.readBoolean()` ДО перевірки `SOPHSTICATED_CORE_LOADED`, що за `SOPHSTICATED_CORE_LOADED == false` викликає `IndexOutOfBoundsException` на кожному `START`/`RESTART` | Виправлення асиметрії кодека (доказ симетрії в таблиці нижче) | **Нульовий** (за `SOPHSTICATED_CORE_LOADED == true` формат на дроті побайтово ідентичний upstream; за `false` усуває краш декодера, `remaining=0B`) |
| 4 | Прибрано `remap = false` на `@Inject(method = "playJukeboxSong")` у [LevelRendererMixin.java](file:///e:/theetched/src/main/java/gg/moonflower/etched/core/mixin/client/render/LevelRendererMixin.java) | NeoForge працює у Mojang mappings в рантаймі, а Fabric production працює в Intermediary, де `remap = false` ламає пошук ванільного методу | Вимога Fabric Loom / Mixin remapper (Ворота 0) | **Нульовий** (перевірено `:remapJar` та `MixinEnvironment.audit()`) |
| 5 | Заміна NeoForge-патчів і подій на цільові Fabric Mixin-и / API (`OnlineAudioStreamProvider` + `SoundEngineMixin`, `ItemEntityMixin`, `GrindstoneMenuMixin` + `GrindstoneInputSlotMixin`, `EntityMixin`, `SeparateTransformsBakedModel` + `ItemRendererMixin`) | Відповідні методи/події/model-loader існують лише як патчі NeoForge поверх ванільних класів | Архітектурна заміна loader-glue (Ворота 0–4) | **Низький** (перевірено `-Dmixin.debug.verify=true`, `-Dmixin.debug.export=true` та self-test; JSON-моделі бумбокса не змінювались) |
| 6 | Інтеграція `Sophisticated Core` вимкнена у Фазах 1–5 (`SOPHSTICATED_CORE_LOADED = false`, Варіант А) | Офіційного порту Sophisticated Core на Fabric немає; сумісність неофіційного порту (`salandora`) перевіряється окремою задачею після Воріт 5 | Рішення людини на Воротах 0 (BLOCKER #1) | Тимчасова відсутність програвання дисків у рюкзаках/скринях Sophisticated Storage до перевірки Варіанту Б |

### Доказ повної симетрії `ClientboundPlayEntityMusicPacket.CODEC` (умова 2 Воріт 4)
| Стан `(action, SOPHSTICATED_CORE_LOADED, storageId)` | Байти `encode(buf, pkt)` | Байти `decode(buf)` (наш код) | Залишок `buf.readableBytes()` | Поведінка upstream-декодера |
|---|---|---|---|---|
| `(STOP, false, null)` | `[enum(STOP), varint(entityId)]` | `[enum(STOP), varint(entityId)]` | **`0 B`** ✅ | `0 B` |
| `(STOP, true, null)` | `[enum(STOP), varint(entityId)]` | `[enum(STOP), varint(entityId)]` | **`0 B`** ✅ | `0 B` |
| `(START/RESTART, false, null)` | `[enum, ItemStack, varint(entityId)]` | `[enum, ItemStack, varint(entityId)]` | **`0 B`** ✅ | ❌ **`IndexOutOfBoundsException`** (читає зайвий `boolean`) |
| `(START/RESTART, true, null)` | `[enum, ItemStack, varint(entityId), bool(false)]` | `[enum, ItemStack, varint(entityId), bool(false)]` | **`0 B`** ✅ | `0 B` |
| `(START/RESTART, true, UUID)` | `[enum, ItemStack, varint(entityId), bool(true), UUID(16B)]` | `[enum, ItemStack, varint(entityId), bool(true), UUID(16B)]` | **`0 B`** ✅ | `0 B` |

---

## Чекліст кадрів для парного порівняння скріншотів Boombox (умова 6 Воріт 4)
У NeoForge (`upstream-etched`) та Fabric (`e:\theetched`) використовується однаковий плоский світ (`y = -60`, `dayTime = 6000`, `FOV = 70`, `GUI Scale = Auto/3`) на позиції `(0.5, -60.0, 6.5)`:
1. **Кадр 1 — GUI (інвентар + хотбар):** відкрити інвентар (`E`), порівняти 2D-іконку `etched:boombox` (`boombox_gui`) у слоті хотбара #1 (пауза / програвання — не змінює GUI-іконку).
2. **Кадр 2 — У правій руці від 1-ї особи (вимкнений / на паузі):** взяти бумбокс у слот #1, перевірити 3D-модель `boombox_in_hand` та позицію/нахил у руці.
3. **Кадр 3 — У правій руці від 1-ї особи (під час програвання платівки):** вставити платівку в бумбокс — перевірити перемикання текстури на `boombox_in_hand_playing` (`etched:playing = 1`).
4. **Кадр 4 — Від 3-ї особи спереду (`F5` двічі, на плечі):** перевірити позу тримання бумбокса на правому/лівому плечі (`HumanoidModelMixin`).
5. **Кадр 5 — На землі (`ItemEntity`, `Q`):** кинути бумбокс перед собою — перевірити, що рендериться плоска 2D-модель `boombox_gui` (`GROUND`), обертається і продовжує грати трек (`ItemEntityMixin`).
6. **Кадр 6 — У рамці (`ItemFrame`, `FIXED`):** подивитися на рамку на кам'яному стовпчику `(-3, -59, -1)` — перевірити 2D-модель `boombox_gui` у перспективі `FIXED`.

### Результати серверних тестів 3b/3c/4 та дослівного порівняння з NeoForge `upstream-etched`
| Перевірка | NeoForge 1.21.1 (`upstream-etched` `runServer`) | Fabric 1.21.1 (`runServer` `-Detched.runSelfTest=true`) | Статус |
|---|---|---|---|
| Дослівний diff `[RegistryAudit]` (10 реєстрів, 34 ID) | 10 рядків, 34 ID | 10 рядків, 34 ID (`Compare-Object`: **0 differences**) | ✅ 100% паритет |
| Тег `#c:music_discs` | `count=20` | `count=20` (`hasVanilla13=true`, `hasEtchedDisc=true`) | ✅ 100% паритет |
| Клонування vanilla & etched диска + `getRecipeRemainder` | Підтримує всі 20 дисків, оригінал лишається | `CloneVanilla`: `matches=true`, `result=music_disc_13`, `rem0=music_disc_13`, `rem1=empty`; `CloneEtched`: `matches=true`, `result=etched_music_disc`, `rem0=etched_music_disc`, `rem1=empty` | ✅ 100% паритет |
| `MinecartJukebox` summon + drop + destroy | `dropItem=etched:jukebox_minecart` | `summoned id=1`, `dropItem=etched:jukebox_minecart`, `destroyed removed=true` | ✅ OK |
| Селянин `Bard` торги (рівні 1–5) | 6 / 2 / 7 / 2 / 14 (2 + 12 `#creeper_drop_music_discs`) | 6 / 2 / 7 / 2 / 14 (2 + 12 `#creeper_drop_music_discs`) | ✅ 100% паритет |
| Структури 5 village Bard houses | `loaded=false` (баг upstream `structures/` замість `structure/`) | **ВИДАЛЕНО за рішенням людини** (усі 5 `.nbt`, `StructureTemplatePoolAccessor`, ін'єкція в `EtchedVillagers`) | ✅ Виконано |
| `AlbumJukeboxBlockEntity` NBT + перезапуск сервера | `{Items:[{Slot:0b,count:1,id:"minecraft:music_disc_13"}],id:"etched:album_jukebox",x:0,y:100,z:0}` | SAVED та RELOADED після рестарту: `{Items:[{Slot:0b,count:1,id:"minecraft:music_disc_13"}],id:"etched:album_jukebox",x:0,y:100,z:0}` | ✅ 100% посимвольний збіг |
| `RadioBlockEntity` NBT + перезапуск сервера | `{Url:"https://example.com/test.ogg",id:"etched:radio",x:1,y:100,z:0}` | SAVED та RELOADED після рестарту: `{Url:"https://example.com/test.ogg",id:"etched:radio",x:1,y:100,z:0}` | ✅ 100% посимвольний збіг |
| Невалідний URL у `SoundSourceManager.resolveTracks` | Завершує `CompletableFuture` з помилкою без крашу | `Invalid URL handled gracefully: ExecutionException` (без крашу) | ✅ 100% паритет |
| Mixin Audit (`-Dmixin.debug.verify=true` + `MixinEnvironment.audit()`) | — | Сервер: **9/9 common PASSED**; Клієнт: **22/22 (9 common + 13 client) PASSED** | ✅ 100% OK |
| Dedicated Server + Dev-Client (`localhost:25565`, умова 1 Воріт 4) | Автосинхронізація `ModConfig.Type.SERVER` | Клієнт підключився без помилок декодування/десинхронізації, отримав `ClientboundSyncConfigPacket` (`useBoomboxMenu=true, useAlbumCoverMenu=true`) | ✅ 100% OK |

### Лог підключення Dev-Client до Dedicated Server (`localhost:25565`, умова 1 Воріт 4)
На сервері (`run/server/config/etched-server.json`) виставлено не-дефолтні `useBoomboxMenu=true`, `useAlbumCoverMenu=true`:
- **Сервер (`run/server/logs/latest.log`):**
  ```text
  [18:03:53] [Server thread/INFO] (Minecraft) Starting Minecraft server on *:25565
  [18:03:55] [Server thread/INFO] (Minecraft) Done (0.830s)! For help, type "help"
  [18:07:15] [Server thread/INFO] (Minecraft) Player4[/127.0.0.1:49678] logged in with entity id 2 at (-8.5, -60.0, 10.5)
  [18:07:15] [Server thread/INFO] (Etched) [QA] Populated flat creative QA scene around (0, -60, 0) for Player4
  [18:07:15] [Server thread/INFO] (Minecraft) Player4 joined the game
  ```
- **Клієнт (`run/logs/latest.log`):**
  ```text
  [18:07:13] [Render thread/INFO] (Minecraft) Connecting to localhost, 25565
  [18:07:15] [Render thread/INFO] (Minecraft) Loaded 2 advancements
  [18:07:15] [Render thread/INFO] (Minecraft) Loaded 5 advancements
  [18:07:15] [Render thread/INFO] (Etched) [SyncConfig] Received server config: useBoomboxMenu=true, useAlbumCoverMenu=true (effective: boombox=true, albumCover=true)
  ```
