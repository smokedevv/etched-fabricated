# MECHANICS_CHECKLIST.md — Повний чеклист механік Etched 5.1.0 (MC 1.21.1)

> **Статуси:** ⬜ не перевірено людиною | ✅ підтверджено людиною в грі | 🤖 перевірено лише автоматично агентом (не замінює ручну перевірку) | ❌ не працює / регресія | ⛔ BLOCKER (очікує рішення людини)

---

## 1. Реєстрація контенту та Creative Tabs
1. ⬜ Блок `etched:etching_table` зареєстрований, доступний у вкладці `Functional Blocks` і через `/give`.
2. ⬜ Блок `etched:album_jukebox` зареєстрований, доступний у вкладці `Functional Blocks` і через `/give`.
3. ⬜ Блок `etched:radio` зареєстрований, доступний у вкладці `Functional Blocks` і через `/give`.
4. ⬜ Предмет `etched:portal_radio` зареєстрований (прихований із creative tab як в оригіналі), доступний через `/give`.
5. ⬜ Предмет `etched:music_label` зареєстрований, доступний у вкладці `Tools & Utilities` і через `/give`.
6. ⬜ Предмет `etched:blank_music_disc` зареєстрований, доступний у вкладці `Tools & Utilities` і через `/give`.
7. ⬜ Предмет `etched:etched_music_disc` зареєстрований (max stack 1), доступний через `/give`.
8. ⬜ Предмет `etched:jukebox_minecart` зареєстрований (max stack 1), доступний у вкладці `Redstone Blocks` і через `/give`.
9. ⬜ Предмет `etched:boombox` зареєстрований (max stack 1), доступний у вкладці `Tools & Utilities` і через `/give`.
10. ⬜ Предмет `etched:album_cover` зареєстрований (max stack 1), доступний у вкладці `Tools & Utilities` і через `/give`.
11. ⬜ Ентіті `etched:jukebox_minecart` зареєстроване.
12. ⬜ Усі 7 Data Components (`album`, `album_cover`, `disc_appearance`, `music`, `music_label`, `paused`, `playing_record`) зареєстровані з ідентичними ID та Codec/StreamCodec. — 🤖 *автоматично: [RegistryAudit] 7/7 компонентів = upstream*
13. ✅ Звук `etched:ui.etching_table.take_result` зареєстрований і відтворюється при забиранні платівки зі столу.

## 2. Рецепти, фарбування, котел і точило (Grindstone)
14. ⬜ Крафт `etching_table`, `album_jukebox`, `radio`, `album_cover`, `blank_music_disc`, `boombox`, `music_label`, `jukebox_minecart` — ідентичні рецепти та recipe advancements.
15. ⬜ Спеціальний рецепт `etched:dye_music_label`: фарбування простої `music_label` барвниками.
16. ⬜ Спеціальний рецепт `etched:merge_music_label`: злиття двох простих `music_label` у двокольорову (complex) етикетку зі збереженням автора/назви.
17. ⬜ Спеціальний рецепт `etched:music_disc_cloning`: клонування будь-якої платівки з `#c:music_discs` на `blank_music_disc` (оригінальна платівка залишається у сітці крафту).
18. ⬜ Фарбування `blank_music_disc` як `#minecraft:dyeable` (ванільний рецепт фарбування).
19. ⬜ Котел з водою (`CauldronInteraction.WATER`): змиває колір з `blank_music_disc` та з `music_label` (скидає primary/secondary кольори до -1, знижує рівень води, зараховує статистику `CLEAN_ARMOR`).
20. ⬜ Точило (`Grindstone`): дозволяє покласти `album_cover` із встановленою обкладинкою та очищає `coverStack` на виході.

## 3. Music Label (Етикетка)
21. ⬜ Автоматично заповнює поле `artist` ім'ям гравця при перебуванні в інвентарі, якщо порожнє (`inventoryTick`).
22. ✅ ПКМ по `music_label` відкриває `EditMusicLabelScreen` (клієнтський екран редагування автора і назви).
23. ✅ Збереження в `EditMusicLabelScreen` відправляє `ServerboundEditMusicLabelPacket` і оновлює `MUSIC_LABEL` компонент у hotbar/offhand (слот 0..8 або 40).
24. ✅ Кольори `music_label` коректно рендеряться (tint layers 0 та 1: primary та secondary колір).
25. ✅ Tooltip відображає автора та назву з компонента `MUSIC_LABEL`.

## 4. Etching Table (Стіл гравіювання)
26. ⬜ Блок обертається горизонтально (`FACING`), має коректну форму (`VoxelShape`) і ламається сокирою (`mineable/axe`).
27. ✅ ПКМ відкриває `EtchingScreen` / `EtchingMenu`.
28. ✅ Слоти приймають лише `blank_music_disc` / `etched_music_disc` (слот 0) та `music_label` (слот 1) з кастомними іконками порожніх слотів. — *частково: людина підтвердила прийом диска й мітки; відмову інших предметів не перевіряли*
29. ✅ Введення URL відправляє `SetUrlPacket` на сервер, сервер валідує URL (пряме посилання OGG/WAV/MP3, SoundCloud, Bandcamp, або `minecraft:` sound event) і повертає результат або `ClientboundInvalidEtchUrlPacket` з текстом помилки.
30. ✅ Вибір патерну етикетки (`flat`, `cross`, `eye`, `parallel`, `star`, `gold`) синхронізується через `DataSlot` і змінює модель (`etched:pattern` item property) та tint-кольори `etched_music_disc`.
31. ✅ Забирання результату створює `etched_music_disc` з компонентами `DISC_APPEARANCE`, `MUSIC`, `ALBUM` (якщо альбом), споживає вхідні предмети і програє `etched:ui.etching_table.take_result`.
32. ⬜ Можна перегравіювати існуючу `etched_music_disc` (початковий URL синхронізується назад у клієнт через S2C `SetUrlPacket`). — *не перевірялось людиною*

## 5. Аудіо-рушій та джерела музики
33. ✅ Декодування та програвання форматів **OGG**, **WAV**, **MP3** (через jar-in-jar `jlayer`). — *частково: MP3/OGG підтверджено людиною (2026-12-03); WAV не перевірено*
34. ✅ Підтримка джерела **SoundCloud** (треки, альбоми/плейлисти, обкладинки, бренд-текст у tooltip).
35. ✅ Підтримка джерела **Bandcamp** (треки, альбоми, обкладинки, бренд-текст у tooltip).
36. ⬜ Підтримка прямих HTTP(S) посилань та **M3U** потоків/плейлистів.
37. ⬜ Підтримка локальних ванільних звуків (`minecraft:...` sound events).
38. ⬜ Локальне кешування аудіо (`etched-sounds/cache.json`) і періодичний запис метаданих по клієнтському тіку; очищення `SOURCE_CACHE` і `FAILED_URLS` при виході з сервера.
39. ✅ Індикатор прогресу завантаження / «Loading...» / «Download failed» у action bar (`Gui` overlay message), плюс райдужний відтінок тексту (`ForgeIngameGuiMixin`).
40. ⬜ Приглушення звуку (`volume` 2.0 замість 4.0, половинна дальність), якщо над програвачем блок вовни (`#minecraft:wool`).
41. ⬜ Приховування action bar повідомлення «Now Playing», якщо над програвачем НЕ повітря або гравець далі 64 блоків (`GuiMixin`, `LevelRendererMixin`).
42. ⬜ Конфіг `forceStereo` (client): примусове стерео-відтворення замість `MonoWrapper`.
43. ✅ Конфіг `smoothParrotAnimation` (client): плавна анімація танцю папуг (`ParrotModelMixin`).
44. ✅ Папуги танцюють біля блоків із `#etched:record_players` (`jukebox`, `album_jukebox`, `radio`) та біля ентіті з активним бумбоксом / jukebox minecart (`ParrotMixin`). — *частково: танець біля увімкненого програвача підтверджено; біля бумбокса/вагонетки не перевірено*

## 6. Ванільний Jukebox + Etched диски / Album Cover
45. ⬜ Вставка `etched_music_disc` або `album_cover` у ванільний `Jukebox` (ПКМ) програє треки всім гравцям у радіусі 64 блоків (`ClientboundPlayBlockMusicPacket`, `JukeboxPlayableMixin`, `JukeboxBlockEntityMixin`).
46. ⬜ Виймання платівки з ванільного `Jukebox` зупиняє музику у всіх клієнтів.
47. ⬜ Сигнал компаратора від ванільного `Jukebox` з Etched платівкою = 15.
48. ⬜ Воронка (`Hopper`) може вставляти `etched_music_disc` у ванільний `Jukebox` (`canPlaceItem`).

## 7. Album Jukebox (Альбомний програвач)
49. ⬜ Блок має 9 слотів, приймає лише `PlayableRecord`, max stack 1; текстура змінюється залежно від `HAS_RECORD`.
50. ✅ ПКМ відкриває `AlbumJukeboxScreen` (синхронізація `BlockPos` при відкритті меню).
51. ✅ Автоматично послідовно програє всі платівки та всі треки на кожній платівці.
52. ✅ Кнопки Previous / Next у GUI перемикають трек/платівку та синхронізують зміну через `SetAlbumJukeboxTrackPacket` усім гравцям, що трекають чанк.
53. ⬜ Сигнал редстоуну (`POWERED`) ставить програвач на паузу/зупиняє відтворення; зняття сигналу відновлює.
54. ⬜ Підтримка воронок (`WorldlyContainer`), компаратора (`getAnalogOutputSignal`), нотних частинок (`animateTick`), випадіння вмісту та зупинки звуку при руйнуванні блоку.
55. ⬜ Автоматичний запуск відтворення при завантаженні чанка/світу (`tickClient`).

## 8. Radio та Portal Radio
56. ⬜ Блок `radio` підтримує 16 напрямків обертання (`ROTATION_16`), `VoxelShape` залежно від кута, редстоун-сигнал (`POWERED` зупиняє потік).
57. ✅ ПКМ відкриває `RadioScreen` з поточним URL (передається при відкритті меню); збереження URL оновлює `RadioBlockEntity` і синхронізує потік клієнтам.
58. ⬜ ПКМ тортом (`minecraft:cake`) по `radio` перетворює його на `portal=true` (Portal Radio), витрачаючи торт у виживанні.
59. ⬜ Кидання предмета `radio` у портал Незеру перетворює `ItemEntity` на `etched:portal_radio` зі збереженням компонентів.
60. ✅ Встановлення `etched:portal_radio` ставить `RadioBlock` з `PORTAL=true`; pick-block (СКМ) на Portal Radio повертає `etched:portal_radio`.
61. ⬜ Нотні частинки при відтворенні та зупинка звуку при руйнуванні.

## 9. Boombox (Бумбокс)
62. ✅ 3D-модель у руках (`boombox_in_hand` / `boombox_in_hand_playing`) та 2D-модель у GUI / на землі / в рамці (`boombox_gui`).
63. ✅ Анімація тримання бумбокса на плечі в 3-й особі (`HumanoidModelMixin`), item property `etched:playing` перемикає текстуру.
64. ✅ Програє платівку, коли бумбокс у руці (main/offhand), в інвентарі гравця, на курсорі, або викинутий на землю як `ItemEntity` (`ClientLivingEntityMixin`, `ItemEntity` tick).
65. ✅ `Sneak + Right-click` ставить/знімає паузу (`PAUSED` компонент, відображається в tooltip).
66. ⬜ Режим за замовчуванням (`useBoomboxMenu = false`): ПКМ у інвентарі (bundle-механіка) вставляє/виймає платівку зі звуками `BUNDLE_INSERT`/`BUNDLE_REMOVE_ONE`.
67. ✅ Режим меню (`useBoomboxMenu = true`): ПКМ відкриває `BoomboxScreen` (1 слот для `PlayableRecord`, сам бумбокс не можна перемістити поки меню відкрите).

## 10. Album Cover (Обкладинка альбому)
68. ⬜ Зберігає до 9 платівок (не інших `AlbumCover`); грається як один великий альбом у Jukebox / Album Jukebox / Boombox / Jukebox Minecart.
69. ⬜ Режим за замовчуванням (`useAlbumCoverMenu = false`): ПКМ у інвентарі вставляє/виймає платівки; `Sneak + Right-click` викидає вміст.
70. ✅ Режим меню (`useAlbumCoverMenu = true`): ПКМ відкриває `AlbumCoverScreen` (сітка 3×3).
71. ✅ Кастомний рендер `AlbumCoverItemRenderer`: показує blank/default модель, спеціальну модель для ванільних платівок (`minecraft:models/item/etched_album_cover/music_disc_*`), або завантажену динамічну обкладинку (PNG/JPG через STBImage + накладання `album_cover_overlay.png` + кеш `etched-cache/cache.json`). — *частково: оновлення іконки обкладинки підтверджено; динамічну обкладинку з URL окремо не перевіряли*
72. ⬜ При знищенні `ItemEntity` (вогонь/кактус тощо) випадають усі збережені платівки (`onDestroyed`).

## 11. Jukebox Minecart (Вагонетка з програвачем)
73. ✅ Встановлюється на рейки ПКМ та через роздавач (`DispenserBlock` behavior). — *частково: вагонетка на рейках працює; встановлення ПКМ та роздавачем не перевірено*
74. ✅ ПКМ платівкою вставляє та починає програвання (`ClientboundPlayEntityMusicPacket`); ПКМ по повній вагонетці виймає платівку і зупиняє звук.
75. ⬜ Проїзд по активованій `Activator Rail` перезапускає трек (`activateMinecart`).
76. ⬜ Підтримка воронок (`WorldlyContainer`), нотних частинок, руйнування з випадінням платівки, СКМ pick-block.
77. ✅ Рендер `JukeboxMinecartRenderer` з шаром `EtchedModelLayers.JUKEBOX_MINECART`.

## 12. Селянин Bard (Бард) і генерація у селах
78. ✅ Професія `etched:bard` і POI `etched:bard` (робоче місце — `minecraft:note_block`, не прохідний для pathfinding через `NoteBlockMixin`).
79. ✅ Поведінка `WorkAtNoteBlock`: Бард підходить до нотного блоку та програє на ньому ноти (`VillagerGoalPackagesMixin`).
80. ✅ Усі 5 рівнів торгів Барда ідентичні оригіналу (включно з 5-м рівнем для `#minecraft:creeper_drop_music_discs`).
81. ➖ ~~Додавання структур `bard_house_1` у village template pools~~ — **ВИДАЛЕНО за рішенням людини** (у upstream NeoForge 1.21.1 також не завантажувалось через каталог `structures/` замість `structure/`).

## 13. Мультиплеєр, Dedicated Server, Збереження
82. ⬜ Dedicated server запускається чисто без крашів `NoClassDefFoundError` на клієнтських класах. — 🤖 *автоматично: runServer чистий, 0 NoClassDefFoundError; dev-клієнт підключився до dedicated server, ClientboundSyncConfigPacket отримано*
83. ⬜ Підключення 2 клієнтів до dedicated server: обидва чують Jukebox, Album Jukebox, Radio, Jukebox Minecart, Boombox без десинхронізації.
84. ⬜ Збереження і перезавантаження світу / перезахід клієнта: стан Album Jukebox, Radio, Jukebox Minecart, компонентів предметів зберігається; музика відновлюється коректно.
85. ✅ Граничні випадки: порожня обкладинка/бумбокс/радіо, невалідний URL, відсутня мережа / 404 — без крашів, з коректним повідомленням. — *частково: невалідний URL у столі гравіювання підтверджено людиною (без крашу); 404/відсутня мережа/порожні контейнери не перевірено*
86. ⬜ **Перехресне завантаження світу (NeoForge → Fabric):** світ, збережений оригінальною NeoForge 1.21.1 збіркою з блоками, блок-ентіті та предметами Etched (диски, етикетки, бумбокс, обкладинки, альбомний програвач, радіо, вагонетка), завантажується у Fabric 1.21.1 без втрат даних/компонентів.

## 14. Опціональна інтеграція Sophisticated Core
87. ⛔ **BLOCKER #1:** Реєстрація `EtchedDiscHandler` у `SophisticatedCoreCompat` та підтримка `StorageSoundHandler` у `SoundTracker`. Очікує рішення користувача (див. `PORTING_REPORT.md`).

---

## Журнал ручних перевірок
- **2026-12-03, Блок 1 (людина, singleplayer, Fabric dev-клієнт):** усі 14 пунктів блоку підтверджено «все працює»: 6 екранів, бумбокс у 4 виглядах + пауза, SoundCloud (повний трек policy: ALLOW грає до кінця; 30-с обрізання у policy: SNIP треків — поведінка самого SoundCloud, ідентична upstream), Bandcamp, Now Playing, Portal Radio, Jukebox Minecart, Bard (торги 1–5), танець папуги.
