# PORTING_REPORT.md — Звіт портування Etched (NeoForge 1.21.1 → Fabric 1.21.1)

## Поточний статус
- **Поточна фаза:** Фаза 0 — Розвідка (завершено аудит, очікує проходження Воріт 0 та рішення щодо BLOCKER #1).
- **Джерело:** `https://github.com/jacksonhardaway/etched`, гілка `1.21.x`, коміт `9cecd79`, версія мода `5.1.0`, Minecraft `1.21.1`, Java `21`.
- **Ліцензія:** Ресурси (`assets/`, `data/`) — All Rights Reserved © 2021 Moonflower Studio; код — GPLv3. Файл `LICENSE` та автори (`Ocelot, Jackson, Farcr (Art), AstraZoey (Sound Design)`) зберігаються без змін.

---

## Результати Фази 0 (Аудит)
Проаналізовано весь вихідний код (`125` Java-файлів, `16` mixin-ів, `2` записи Access Transformer, усі ресурси та згенеровані дані).

### Ключові технічні знахідки
1. **Приховані NeoForge-патчі (без імпорту `net.neoforged.*`):**
   - `AbstractOnlineSoundInstance#getStream` / `StopListeningSound#getStream` (NeoForge-патч `SoundInstance`) → потребує інтерфейсу + `SoundEngineMixin` на Fabric.
   - `BoomboxItem#onEntityItemUpdate` (`IItemExtension`) → потребує клієнтського `ItemEntityMixin`.
   - `AlbumCoverItem#canGrindstoneRepair` + `GrindstoneEvent.OnPlaceItem` → потребує `GrindstoneMenuMixin`.
   - `RadioBlock#getCloneItemStack` (NeoForge-сигнатура `IBlockExtension`) → ванільна сигнатура `getCloneItemStack(LevelReader, BlockPos, BlockState)`.
   - `MinecartJukeboxItem` використовує `BaseRailBlock#getRailDirection` (NeoForge-метод) → ванільний `blockstate.getValue(railBlock.getShapeProperty())`.
   - `MusicDiscCloningRecipe` використовує `ItemStack#hasCraftingRemainingItem/getCraftingRemainingItem` → Fabric `getRecipeRemainder()` / ванільний `Item#getCraftingRemainingItem()`.
   - `AlbumCoverItemRenderer` використовує NeoForge `ModelData.EMPTY` та `BakedModel#applyTransform` → ванільні `model.getQuads(null, dir, random)` та `model.getTransforms().getTransform(...).apply(...)`.
   - `LevelRendererMixin` має `remap = false` на `playJukeboxSong` — обов'язково прибрати для роботи на Fabric Intermediary у production jar.

2. **Loader-залежні ресурси (лише 2 файли з усіх ресурсів):**
   - `assets/etched/models/item/boombox.json` та `assets/etched/models/item/boombox_playing.json` використовують `"loader": "neoforge:separate_transforms"`.
   - **Рішення:** у Fabric замінимо ці 2 JSON на стандартні моделі (або `boombox_in_hand` з `overrides`), а підміну на `boombox_gui` у перспективах `gui`/`ground`/`fixed` реалізуємо через `ModelLoadingPlugin` + клієнтський `ItemRendererMixin` (100% візуальний паритет). Усі інші текстури, моделі, звуки, lang, рецепти, лут-таблиці, теги (`c:` вже сумісні!) та структури будуть скопійовані байт-в-байт.

3. **Стороння бібліотека:**
   - `com.github.umjammer:jlayer:1.0.3` (з JitPack) — декодер MP3. У Fabric Loom буде запаковано через `include(...)` (jar-in-jar).

4. **Конфіги:**
   - Обрано власну легковагову JSON-реалізацію на базі вбудованого в MC `Gson` (`config/etched-client.json`, `config/etched-server.json`), щоб `etched.jar` запускався на чистому профілі лише з Fabric API без додаткових залежностей (вимога Фази 6).

5. **Середовище збірки:**
   - У системі за замовчуванням `java -version` = OpenJDK 17 (`17.0.21.1`). У Фазі 1 перевіримо наявність JDK 21 або дозволимо Gradle Foojay Toolchain Resolver автоматично завантажити JDK 21.

---

## ⛔ BLOCKER #1: Опціональна інтеграція Sophisticated Core

- **Суть:** Оригінальний NeoForge-мод має опціональну залежність `sophisticatedcore` (`1.4.2.1467`), яка дозволяє програвати платівки Etched у Jukebox Upgrade модів Sophisticated Backpacks / Sophisticated Storage (`SophisticatedCoreCompat.java`, `EtchedDiscHandler.java`, 2 рядки в `SoundTracker.java`).
- **Проблема:** Офіційного Fabric-порту `Sophisticated Core` для 1.21.1 від P3pp3rF1y **не існує**. Є лише неофіційний порт спільноти (`Sophisticated Core (Unofficial Fabric Port)` від `salandora`).
- **Перевірені альтернативи:**
  - **Варіант А (Рекомендовано для чистого старту):** Відкласти або вимкнути інтеграцію Sophisticated Core на Fabric (задокументувати як відоме обмеження), оскільки офіційного Fabric-моду немає, а сама інтеграція є `optional` і не впливає на жодну основну механіку Etched.
  - **Варіант Б:** Підключити неофіційний Fabric-порт (`maven.modrinth:sophisticated-core-unofficial-fabric-port:...`) як `modCompileOnly` (опціональна інтеграція при наявності мода), якщо його API містить `IDiscHandler` / `DiscHandlerRegistry` / `StorageSoundHandler`.
- **Потрібне рішення людини:** Оберіть **Варіант А** або **Варіант Б** перед Фазою 3/4.

---

## Журнал змін ресурсів (loader-залежних)
*(Буде заповнено у Фазі 2)*

## Історія воріт
- **Ворота 0:** Очікує підтвердження користувача (та рішення щодо BLOCKER #1).
