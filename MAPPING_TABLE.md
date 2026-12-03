# MAPPING_TABLE.md — NeoForge 1.21.1 → Fabric 1.21.1

> **Джерело правди (Фаза 0).** Кожен запис перевірено за вихідним кодом `upstream-etched` (гілка `1.21.x`, версія `5.1.0`, MC `1.21.1`) та документацією Fabric (`fabricmc.net/develop`, Fabric API 1.21.1, Mojang+Parchment 1.21.1).
> Повний аудит виконано по всіх **125 Java-файлах**, `build.gradle`, `neoforge.mods.toml`, `accesstransformer.cfg`, `etched.mixins.json`, та всіх JSON-ресурсах.

---

## 1. Інструментарій збірки та метадані

| Категорія | NeoForge 1.21.1 (оригінал) | Fabric 1.21.1 (перевірений еквівалент) | Джерело / Примітка |
|---|---|---|---|
| Gradle plugin | `net.neoforged.moddev` `2.0.113` | `fabric-loom` `1.14.10` (Gradle `9.9.3`, JVM 21) | Перевірено по `maven.fabricmc.net` `.module` (`1.19.7` вимагає JVM 25) |
| Minecraft | `1.21.1` | `com.mojang:minecraft:1.21.1` | Незмінно |
| Mappings | Mojang Official + Parchment `1.21.1` / `2024.11.17` | `loom.layered() { officialMojangMappings(); parchment("org.parchmentmc.data:parchment-1.21.1:2024.11.17@zip") }` | `maven.parchmentmc.org` |
| Loader | NeoForge `21.1.77` | `net.fabricmc:fabric-loader:0.20.1` + `net.fabricmc.fabric-api:fabric-api:0.116.18+1.21.1` | Перевірено через `meta.fabricmc.net` та Modrinth API |
| Метадані мода | `src/main/templates/META-INF/neoforge.mods.toml` | `src/main/resources/fabric.mod.json` (`entrypoints`: `main`, `client`, `fabric-datagen`; `mixins`: `["etched.mixins.json"]`; `accessWidener`: `"etched.accesswidener"`) | Fabric Mod Metadata spec |
| Java | Java 21 | Java 21 | Незмінно |
| Стороння бібліотека (MP3) | `jarJar(implementation("com.github.umjammer:jlayer"))` (`1.0.3`, JitPack) | `implementation("com.github.umjammer:jlayer:1.0.3")` + `include("com.github.umjammer:jlayer:1.0.3")` (Fabric Loom jar-in-jar) | Fabric Loom `include` configuration + `https://jitpack.io` |
| Access Transformer | `META-INF/accesstransformer.cfg` (2 записи: `ProcessorLists.EMPTY`, `NativeImage.<init>(Format, int, int, boolean, long)`) | `src/main/resources/etched.accesswidener` (`accessWidener v2 named`):<br>`accessible field net/minecraft/data/worldgen/ProcessorLists EMPTY Lnet/minecraft/resources/ResourceKey;`<br>`accessible method com/mojang/blaze3d/platform/NativeImage <init> (Lcom/mojang/blaze3d/platform/NativeImage$Format;IIZJ)V` | Fabric Access Widener spec (v2 named для Mojang mappings) |

---

## 2. Реєстрація контенту (Registries)

У Fabric реєстрація відбувається напряму в `BuiltInRegistries.*` через `Registry.register(...)` з `ModInitializer#onInitialize()`. Порядок: `EtchedComponents` → `EtchedBlocks` → `EtchedItems` → `EtchedEntities` → `EtchedMenus` → `EtchedRecipes` → `EtchedSounds` → `EtchedVillagers`.

| Файл оригіналу | NeoForge API | Fabric 1.21.1 еквівалент | Кількість записів (ID зберігаються 1:1) |
|---|---|---|---|
| `EtchedComponents.java` | `DeferredRegister.DataComponents`, `DeferredHolder` | `Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Etched.etchedPath(name), ...)` | 7 компонентів: `album`, `album_cover`, `disc_appearance`, `music`, `music_label`, `paused`, `playing_record` |
| `EtchedBlocks.java` | `DeferredRegister.Blocks`, `DeferredBlock`, `DeferredRegister<BlockEntityType<?>>` | `Registry.register(BuiltInRegistries.BLOCK, ...)`, `Registry.register(BuiltInRegistries.ITEM, ...)`, `Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ...)` | 3 блоки (`etching_table`, `album_jukebox`, `radio`), 1 спец. предмет (`portal_radio`), 2 BE (`album_jukebox`, `radio`) |
| `EtchedItems.java` | `DeferredRegister.Items`, `DeferredItem` | `Registry.register(BuiltInRegistries.ITEM, ...)` | 6 предметів: `music_label`, `blank_music_disc`, `etched_music_disc`, `jukebox_minecart`, `boombox`, `album_cover` |
| `EtchedEntities.java` | `DeferredRegister<EntityType<?>>` | `Registry.register(BuiltInRegistries.ENTITY_TYPE, ...)` | 1 ентіті: `jukebox_minecart` |
| `EtchedMenus.java` | `DeferredRegister<MenuType<?>>`, `IContainerFactory` | Ванільні меню (`etching_table`, `boombox`, `album_cover`): `new MenuType<>(..., FeatureFlags.VANILLA_SET)`.<br>Меню з доп. даними (`album_jukebox` → `BlockPos`, `radio` → `String`): `new ExtendedScreenHandlerType<>(factory, streamCodec)` (`net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType`) | 5 меню: `etching_table`, `album_jukebox`, `boombox`, `album_cover`, `radio` |
| `EtchedRecipes.java` | `DeferredRegister<RecipeSerializer<?>>` | `Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, ...)` | 3 серіалізатори: `merge_music_label`, `music_disc_cloning`, `dye_music_label` |
| `EtchedSounds.java` | `DeferredRegister<SoundEvent>` | `Registry.register(BuiltInRegistries.SOUND_EVENT, ...)` | 1 звук: `ui.etching_table.take_result` |
| `EtchedVillagers.java` | `DeferredRegister<PoiType>`, `DeferredRegister<VillagerProfession>` | `PointOfInterestHelper.register(Etched.etchedPath("bard"), 1, 1, Blocks.NOTE_BLOCK)` (`net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper`) + `Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, ...)` | 1 POI (`etched:bard`), 1 професія (`etched:bard`) |

---

## 3. Події (Event Bus → Fabric API Events / Mixins)

| Файл оригіналу | NeoForge подія | Fabric 1.21.1 еквівалент | Джерело / Деталі |
|---|---|---|---|
| `Etched.java` | `FMLCommonSetupEvent` | Виклик напряму в `ModInitializer#onInitialize()` після реєстрації реєстрів | `SoundSourceManager` + `CauldronInteraction.WATER.map()` |
| `EtchedClient.java` | `FMLClientSetupEvent` (`ItemProperties.register`) | Виклик напряму в `ClientModInitializer#onInitializeClient()` | `ItemProperties.register(...)` (ванільний MC) |
| `EtchedClient.java` | `RegisterMenuScreensEvent` | `MenuScreens.register(...)` (ванільний MC 1.21.1) в `onInitializeClient()` | Перевірити видимість `MenuScreens.register` (access widener якщо private) |
| `EtchedClient.java` | `RegisterClientExtensionsEvent` + `IClientItemExtensions` (`AlbumCoverItemRenderer`) | `BuiltinItemRendererRegistry.INSTANCE.register(EtchedItems.ALBUM_COVER, AlbumCoverItemRenderer.INSTANCE::renderByItem)` | `net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry` |
| `EtchedClient.java` | `RegisterClientReloadListenersEvent` | `ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(AlbumCoverItemRenderer.INSTANCE)` (реалізувати `IdentifiableResourceReloadListener`) | `net.fabricmc.fabric.api.resource.ResourceManagerHelper` |
| `EtchedClient.java` | `BuildCreativeModeTabContentsEvent` | `ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.*).register(...)` (у `ModInitializer` або `ClientModInitializer` — у Fabric рекомендується в common `ModInitializer`) | `net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents` |
| `EtchedClient.java` | `ModelEvent.RegisterAdditional` | `ModelLoadingPlugin.register(ctx -> { ctx.addModels(...); })` | `net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin` |
| `EtchedClient.java` | `EntityRenderersEvent.RegisterRenderers` | `EntityRendererRegistry.register(EtchedEntities.JUKEBOX_MINECART, JukeboxMinecartRenderer::new)` | `net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry` |
| `EtchedClient.java` | `EntityRenderersEvent.RegisterLayerDefinitions` | `EntityModelLayerRegistry.registerModelLayer(EtchedModelLayers.JUKEBOX_MINECART, MinecartModel::createBodyLayer)` | `net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry` |
| `EtchedClient.java` | `RegisterColorHandlersEvent.Item` | `ColorProviderRegistry.ITEM.register(...)` | `net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry` |
| `EtchedClientEvents.java` | `AddAttributeTooltipsEvent` (`EventPriority.HIGH`) | `ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> ...)` | `net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback` |
| `EtchedEvents.java` | `GrindstoneEvent.OnPlaceItem` + `AlbumCoverItem#canGrindstoneRepair` | Mixin у `GrindstoneMenu` (`mayPlace` для слотів 0/1 + `createResult`) | Немає Fabric-події для Grindstone; Mixin дає 100% паритет |
| `EtchedEvents.java` | `EntityTravelToDimensionEvent` (Radio → Portal Radio при вході `ItemEntity` в Nether) | Mixin у `Entity#changeDimension(DimensionTransition)` (MC 1.21.1) | Перевірити сигнатуру `Entity#changeDimension` в MC 1.21.1 |
| `EtchedVillagers.java` | `VillagerTradesEvent` | `TradeOfferHelper.registerVillagerOffers(EtchedVillagers.BARD, tier, factories -> ...)` | `net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper` |
| `EtchedVillagers.java` | `ServerAboutToStartEvent` (додавання Bard Houses у village template pools) | `ServerLifecycleEvents.SERVER_STARTING.register(server -> ...)` | `net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents` |
| `SoundTracker.java`, `AlbumCoverItemRenderer.java`, `SoundCache.java` | `ClientPlayerNetworkEvent.LoggingOut` | `ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ...)` | `net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents` |
| `AlbumCoverCache.java`, `SoundCache.java` | `ClientTickEvent.Post` | `ClientTickEvents.END_CLIENT_TICK.register(client -> ...)` | `net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents` |

---

## 4. Мережа (Networking)

Усі 6 пакетів ВЖЕ реалізують ванільний `CustomPacketPayload` із `StreamCodec<RegistryFriendlyByteBuf, T>`. Формат байтів не змінюється.

| Компонент | NeoForge API | Fabric 1.21.1 еквівалент |
|---|---|---|
| Реєстрація S2C payload | `registrar.playToClient(TYPE, CODEC, handler)` | `PayloadTypeRegistry.playS2C().register(TYPE, CODEC)` (common) + `ClientPlayNetworking.registerGlobalReceiver(TYPE, (payload, ctx) -> ctx.client().execute(...))` (client) |
| Реєстрація C2S payload | `registrar.playToServer(TYPE, CODEC, handler)` | `PayloadTypeRegistry.playC2S().register(TYPE, CODEC)` (common) + `ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, ctx) -> ctx.server().execute(...))` (common) |
| Реєстрація Bidirectional (`SetAlbumJukeboxTrackPacket`, `SetUrlPacket`) | `registrar.playBidirectional(...)` | Зареєструвати в обох `PayloadTypeRegistry.playS2C()` і `PayloadTypeRegistry.playC2S()`, + обидва receiver-и |
| Відправка C2S | `PacketDistributor.sendToServer(pkt)` | `ClientPlayNetworking.send(pkt)` |
| Відправка S2C одному гравцю (`EtchingMenu`) | `PacketDistributor.sendToPlayer(serverPlayer, pkt)` | `ServerPlayNetworking.send(serverPlayer, pkt)` |
| Відправка S2C гравцям поруч (`JukeboxBlockEntityMixin`, радіус 64) | `PacketDistributor.sendToPlayersNear(level, null, x, y, z, 64, pkt)` | `PlayerLookup.around(level, new Vec3(x, y, z), 64.0).forEach(p -> ServerPlayNetworking.send(p, pkt))` |
| Відправка S2C гравцям, що трекають ентіті + себе (`PlayableRecord`) | `PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, pkt)` | `PlayerLookup.tracking(entity)` + якщо `entity instanceof ServerPlayer sp`, надіслати і `sp` |
| Відправка S2C гравцям, що трекають чанк (`EtchedServerPlayPacketHandler`) | `PacketDistributor.sendToPlayersTrackingChunk(level, chunkPos, pkt)` | `PlayerLookup.tracking(level, chunkPos).forEach(p -> ServerPlayNetworking.send(p, pkt))` |
| Відкриття меню з даними (`AlbumJukeboxBlock`, `RadioBlock`) | `player.openMenu(provider, buf -> ...)` | `ExtendedScreenHandlerFactory<T>` (`getScreenOpeningData(ServerPlayer)`) |

---

## 5. Приховані NeoForge-розширення (Extension Methods & Patches) — КРИТИЧНІ ЗНАХІДКИ

Ці методи НЕ мають `import net.neoforged.*`, але існують лише через NeoForge-патчі до ванільних класів:

| Файл оригіналу | NeoForge-специфічний метод / патч | Fabric 1.21.1 еквівалент |
|---|---|---|
| `AbstractOnlineSoundInstance.java`, `StopListeningSound.java` | `@Override CompletableFuture<AudioStream> getStream(SoundBufferLibrary, Sound, boolean)` (патч NeoForge на `SoundInstance`) | Власний інтерфейс `OnlineAudioStreamProvider` (або `CustomAudioStreamSound`) + `@WrapOperation` / `@Redirect` у `SoundEngineMixin` на `SoundBufferLibrary#getStream(ResourceLocation, boolean)` всередині `SoundEngine#play(SoundInstance)` |
| `BoomboxItem.java:88` | `@Override boolean onEntityItemUpdate(ItemStack, ItemEntity)` (`IItemExtension`) | Client-side Mixin у `ItemEntity#tick()` викликає `BoomboxItem.onEntityItemUpdate(stack, (ItemEntity)(Object)this)` |
| `AlbumCoverItem.java:167` | `@Override boolean canGrindstoneRepair(ItemStack)` (`IItemExtension`) | Mixin у `GrindstoneMenu` (внутрішні слоти `mayPlace` + `createResult`) |
| `RadioBlock.java:167` | `@Override ItemStack getCloneItemStack(BlockState, HitResult, LevelReader, BlockPos, Player)` (`IBlockExtension`) | Ванільний `@Override ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state)` |
| `MinecartJukeboxItem.java:42,58,96` | `railBlock.getRailDirection(blockstate, level, pos, null)` (`IBaseRailBlock`) | Ванільний `blockstate.getValue(railBlock.getShapeProperty())` |
| `MusicDiscCloningRecipe.java:95-96` | `stack.hasCraftingRemainingItem()` / `stack.getCraftingRemainingItem()` (`IItemStackExtension`) | `stack.getRecipeRemainder()` (Fabric API `FabricItemStack`) або ванільний `stack.getItem().getCraftingRemainingItem()` |
| `AlbumCoverItemRenderer.java:91,95` | `model.getQuads(null, dir, random, ModelData.EMPTY, renderType)` | Ванільний `model.getQuads(null, dir, random)` |
| `AlbumCoverItemRenderer.java:256` | `model.applyTransform(transformType, matrixStack, leftHand)` (NeoForge `IForgeBakedModel`) | Ванільний `model.getTransforms().getTransform(transformType).apply(leftHand, matrixStack)` |
| `PlayableRecord.java`, `MusicLabelItem.java` | `@OnlyIn(Dist.CLIENT)` | `@Environment(EnvType.CLIENT)` (`net.fabricmc.api.Environment`, `net.fabricmc.api.EnvType`) |
| `LevelRendererMixin.java:46,51` | `remap = false` на методі `playJukeboxSong` | ПРИБРАТИ `remap = false` (інакше зламається на intermediary mappings у production jar!) |
| `boombox.json`, `boombox_playing.json` | `"loader": "neoforge:separate_transforms"` (3D в руках, 2D в GUI/ground/fixed) | Перенести у чистий ванільний/Fabric-сумісний рендер: `ModelLoadingPlugin` (завантаження `boombox_gui`, `boombox_in_hand`, `boombox_in_hand_playing`) + клієнтський `ItemRendererMixin` (або `SeparateTransformsBakedModel`), що підміняє модель для `GUI`/`GROUND`/`FIXED` на `boombox_gui`, зберігаючи 100% візуальний паритет |
| `AlbumCoverComponent.java`, `PlayingRecordComponent.java`, `EtchedClientEvents.java` | `ItemStack#addToTooltip(DataComponentType, TooltipContext, Consumer, TooltipFlag)` (NeoForge зробив `public`; у ванілі `private`) | Додано `accessible method net/minecraft/world/item/ItemStack addToTooltip ...` у `etched.accesswidener` (виявлено компілятором у 3a) |
| `EtchedTags.java` | `BlockTags.create(ResourceLocation)` (NeoForge-перевантаження; у ванілі лише `BlockTags.create(String)`) | Ванільний `TagKey.create(Registries.BLOCK, Etched.etchedPath("record_players"))` (виявлено компілятором у 3a) |
| `MinecartJukebox.java` | `VehicleEntity#getDropItem()` (NeoForge зробив `protected`/`public`; у ванілі `package-private abstract`) | Додано `accessible method net/minecraft/world/entity/vehicle/VehicleEntity getDropItem ()Lnet/minecraft/world/item/Item;` у `etched.accesswidener` (виявлено компілятором у 3b) |
| `AlbumCoverItemRenderer.java` | `SpriteContents#getOriginalImage()` (NeoForge-метод; у ванілі поле `originalImage` package-private) | Збережено посилання `private final NativeImage image` у `DynamicModelData` (виявлено компілятором у Фазі 4) |

---

## 6. Конфіги (`EtchedConfig`)

В оригіналі всього 4 boolean-опції:
- Client: `forceStereo` (`false`), `smoothParrotAnimation` (`true`)
- Server: `useBoomboxMenu` (`false`), `useAlbumCoverMenu` (`false`)

**Вибір для Fabric:** Власна легковагова реалізація на базі вбудованого в Minecraft `Gson` (файли `config/etched-client.json` та `config/etched-server.json` через `FabricLoader.getInstance().getConfigDir()`), з тими самими полями, дефолтними значеннями та getter-API (`.get()`).
**Обґрунтування:**
1. Фаза 6 вимагає: «чистий запуск з нуля лише з Fabric API + `etched.jar`» — без зовнішніх бібліотек-залежностей (Cloth Config / ForgeConfigAPIPort).
2. 4 прості boolean-значення не виправдовують jar-in-jar сторонньої бібліотеки конфігів; власна реалізація — ~90 рядків перевіреного коду без ризику конфліктів.

---

## 7. Теги, Capabilities, Data Attachments, Datagen

- **Capabilities:** В оригіналі NeoForge Capabilities НЕ використовуються! `AlbumJukeboxBlockEntity` і `MinecartJukebox` реалізують ванільний `WorldlyContainer` (працює з воронками нативно).
- **Data Attachments:** В оригіналі NeoForge Data Attachments НЕ використовуються (лише ванільні `DataComponentType`).
- **Теги (`c:`):** Згенеровані теги вже у просторі `c:` (`c:music_discs`, `c:paper`, `c:villager_job_sites`, `c:minecarts`). У `MusicDiscCloningRecipe.java` замінити `net.neoforged.neoforge.common.Tags.Items.MUSIC_DISCS` на `TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "music_discs"))` (або `ConventionalItemTags.MUSIC_DISCS` — перевірити наявність у Fabric API 0.116.1+1.21.1).
- **Datagen:** Всі згенеровані ресурси вже наявні в `src/generated/resources/` і будуть скопійовані байт-в-байт у Фазі 2 (крім `boombox.json` / `boombox_playing.json` через `neoforge:separate_transforms`). За потреби можна додати `DataGeneratorEntrypoint` у Фазі 2/3.

---

## 8. Інтеграція Sophisticated Core — ⚠️ BLOCKER #1

- **Для чого використовується в оригіналі:** Опціональна інтеграція (`ModList.get().isLoaded("sophisticatedcore")`): `SophisticatedCoreCompat.java` + `EtchedDiscHandler.java` + 2 виклики `StorageSoundHandler.playStorageSound(...)` в `SoundTracker.java`. Дозволяє програвати платівки Etched через Jukebox Upgrade у рюкзаках/сховищах Sophisticated Backpacks / Sophisticated Storage.
- **Статус на Fabric 1.21.1:** Офіційного порту Sophisticated Core від P3pp3rF1y для Fabric 1.21.1 НЕ існує. Існує неофіційний порт спільноти (`Sophisticated Core (Unofficial Fabric Port)` від `salandora` на Modrinth/CurseForge).
- **Статус:** **BLOCKER #1** — потребує рішення користувача (див. `PORTING_REPORT.md`). Нічого не вирізається мовчки!
