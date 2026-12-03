# PORTING_REPORT.md — Звіт портування Etched (NeoForge 1.21.1 → Fabric 1.21.1)

## Поточний статус
- **Поточна фаза:** Фаза 1 — Каркас (завершено, подано на Ворота 1).
- **Джерело:** `https://github.com/jacksonhardaway/etched`, гілка `1.21.x`, коміт `9cecd79`, версія мода `5.1.0`, Minecraft `1.21.1`, Java `21`.
- **Ліцензія:** Ресурси (`assets/`, `data/`) — All Rights Reserved © 2021 Moonflower Studio; код — GPLv3. Файл [LICENSE](file:///e:/theetched/LICENSE) скопійовано байт-в-байт з оригіналу та включено в зібраний jar (`LICENSE_etched`). Автори (`Ocelot, Jackson, Farcr (Art), AstraZoey (Sound Design)`) збережені у `fabric.mod.json`.

---

## Зафіксовані версії інструментарію (Фаза 1, перевірено по офіційних API)
| Компонент | Версія | Джерело перевірки |
|---|---|---|
| JDK | OpenJDK 21 (`C:\Program Files\Java\jdk-21.0.11`) | Локальний JDK 21 + `JavaLanguageVersion.of(21)` |
| Gradle | `9.9.3` | `services.gradle.org/versions/current` |
| Fabric Loom | `1.14.10` | `maven.fabricmc.net` `.module` (остання стабільна гілка під JVM 21; `1.19.7` вимагає JVM 25) |
| Minecraft | `1.21.1` | Незмінно |
| Mappings | Mojang Official + Parchment `1.21.1 / 2024.11.17` | `maven.parchmentmc.org` |
| Fabric Loader | `0.20.1` | `meta.fabricmc.net/v2/versions/loader/1.21.1` |
| Fabric API | `0.116.18+1.21.1` | Modrinth API (`P7dR8mSH`) |
| JLayer (MP3) | `com.github.umjammer:jlayer:1.0.3` | JitPack, запаковано через `include` у `META-INF/jars/jlayer-1.0.3.jar` |

---

## Аудит усіх 16 оригінальних Mixin-ів під Loom (Mojang + Parchment 1.21.1)

Перевірено через `javap -p` по реальному `minecraft-merged-...-1.21.1-loom.mappings.1_21_1.layered...jar`:

| # | Mixin оригіналу | Цільовий клас MC 1.21.1 | Статус на Fabric 1.21.1 | Деталі / Необхідні правки |
|---|---|---|---|---|
| 1 | `NoteBlockMixin` | `net.minecraft.world.level.block.NoteBlock` | **працює** | Перевизначає `isPathfindable(BlockState, PathComputationType)` з `BlockBehaviour`. Без змін. |
| 2 | `StructureTemplatePoolAccessor` | `StructureTemplatePool` | **працює** | Поле `ObjectArrayList<StructurePoolElement> templates` підтверджено через `javap`. |
| 3 | `VillagerGoalPackagesMixin` | `VillagerGoalPackages` | **працює** | `getWorkPackage(VillagerProfession, float)` та `getMinimalLookBehavior()` підтверджені; замінити `EtchedVillagers.BARD.get()` на пряме поле `EtchedVillagers.BARD`. |
| 4 | `component.JukeboxSongMixin` | `JukeboxSong` | **працює** | Поля `description` і `soundEvent` підтверджені. Без змін. |
| 5 | `jukebox.JukeboxBlockEntityMixin` | `JukeboxBlockEntity` | **переписано** | `setTheItem`, `getComparatorOutput`, `canPlaceItem`, `jukeboxSongPlayer`, `onSongChanged`, `item` підтверджені; замінити `PacketDistributor.sendToPlayersNear` на `PlayerLookup.around` + `ServerPlayNetworking.send`. |
| 6 | `jukebox.JukeboxPlayableMixin` | `JukeboxPlayable` | **працює** | `tryInsertIntoJukebox(Level, BlockPos, ItemStack, Player)` підтверджено. Без змін. |
| 7 | `jukebox.JukeboxSongPlayerAccessor` | `JukeboxSongPlayer` | **працює** | Поле `long ticksSinceSongStarted` підтверджено. Без змін. |
| 8 | `client.entity.ClientLivingEntityMixin` | `LivingEntity` | **працює** | `public void tick()` підтверджено. Без змін. |
| 9 | `client.entity.ParrotMixin` | `Parrot` | **працює** | `jukebox`, `partyParrot`, `aiStep()` підтверджені. Без змін. |
| 10 | `client.gui.ForgeIngameGuiMixin` | `Gui` | **працює** | `renderOverlayMessage(GuiGraphics, DeltaTracker)` підтверджено. Без змін (рекомендується зберегти логіку 1:1). |
| 11 | `client.gui.GuiAccessor` | `Gui` | **працює** | Поля `overlayMessageString`, `overlayMessageTime` підтверджені. Без змін. |
| 12 | `client.gui.GuiMixin` | `Gui` | **працює** | `setNowPlaying(Component)` підтверджено. Без змін. |
| 13 | `client.render.HumanoidModelMixin` | `HumanoidModel` | **працює** | `leftArm`, `rightArm`, `poseRightArm`, `poseLeftArm`, `setupAttackAnimation` підтверджені. MixinExtras `0.5.5` вже у Fabric Loader. |
| 14 | `client.render.LevelRendererAccessor` | `LevelRenderer` | **працює** | Поле `Map<BlockPos, SoundInstance> playingJukeboxSongs` підтверджено. |
| 15 | `client.render.LevelRendererMixin` | `LevelRenderer` | **переписано** | `playJukeboxSong(Holder<JukeboxSong>, BlockPos)` та `notifyNearbyEntities` підтверджені. **КРИТИЧНО:** прибрати `remap = false` у рядках 46 і 51, інакше зламається в production jar на Intermediary. |
| 16 | `client.render.ParrotModelMixin` | `ParrotModel` | **працює** | `head`, `body`, `leftWing`, `rightWing`, `tail`, `getState`, `setupAnim(Parrot, FFFFF)` підтверджені. |
| 17 | `client.sound.ChannelMixin` | `com.mojang.blaze3d.audio.Channel` | **працює** | `stop`, `play`, `stopped`, `attachStaticBuffer`, `attachBufferStream` підтверджені. |
| 18 | `client.sound.SoundEngineMixin` | `SoundEngine` | **переписано** | `tickNonPaused()` і `play(SoundInstance)` підтверджені. Додати перехоплення `SoundBufferLibrary#getStream` у `play()` для `AbstractOnlineSoundInstance` / `StopListeningSound` (замість NeoForge-патчу `SoundInstance#getStream`). |
| — | `client.ItemStackMixin` *(закоментовано в оригіналі)* | `ItemStack` | **замінено API** | В оригіналі весь файл закоментовано (`// FIXME`), не входив у `etched.mixins.json` (замінено на `ItemTooltipCallback`). Не переносимо. |

### Нові Fabric-специфічні Mixin-и (замість NeoForge Event/Extension хуків)
1. `GrindstoneMenuMixin` (common) — замінює `GrindstoneEvent.OnPlaceItem` + `AlbumCoverItem#canGrindstoneRepair`.
2. `EntityMixin` (common) — замінює `EntityTravelToDimensionEvent` (`Entity#changeDimension(DimensionTransition)` підтверджено через `javap`).
3. `ItemEntityMixin` (client) — замінює `BoomboxItem#onEntityItemUpdate`.
4. `ItemRendererMixin` (client) — замінює `"loader": "neoforge:separate_transforms"` для 3D/2D моделей бумбокса.

---

## Loader-залежні зміни (документовані)
1. **Формат конфігів (`toml → json`):** Замість `ModConfigSpec` (NeoForge TOML) використовується власна легковагова JSON-реалізація на вбудованому `Gson` (`config/etched-client.json`, `config/etched-server.json`) зі збереженням 1:1 усіх 4 ключів та дефолтних значень (`forceStereo=false`, `smoothParrotAnimation=true`, `useBoomboxMenu=false`, `useAlbumCoverMenu=false`).
2. **Boombox моделі (`boombox.json`, `boombox_playing.json`):** Буде задокументовано у Фазі 2 після переносу ресурсів.

---

## ⛔ BLOCKER #1: Опціональна інтеграція Sophisticated Core
- **Рішення користувача (Ворота 0):**
  - **Фази 1–5:** **Варіант А** — без Sophisticated Core, чистий запуск лише з Fabric API.
  - **Після Воріт 5:** Окрема обмежена перевірка **Варіанту Б** — перевірити сумісність API неофіційного Fabric-порту (`salandora`) з `IDiscHandler` / `DiscHandlerRegistry` / `StorageSoundHandler`. Якщо сумісне — підключити `modCompileOnly` і перевірити в грі; якщо ні — залишити Варіант А і записати у відомі обмеження.

---

## Історія воріт
- **Ворота 0:** ✅ ПРОЙДЕНО (коміт `42e2011`).
- **Ворота 1:** ⏳ Очікує підтвердження користувача.
