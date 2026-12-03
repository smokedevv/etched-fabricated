package gg.moonflower.etched.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class EtchedConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static final class BooleanValue {
        private final boolean defaultValue;
        private boolean value;

        public BooleanValue(boolean defaultValue) {
            this.defaultValue = defaultValue;
            this.value = defaultValue;
        }

        public boolean get() {
            return this.value;
        }

        public void set(boolean value) {
            this.value = value;
        }

        public boolean getDefault() {
            return this.defaultValue;
        }
    }

    public static class Client {

        private static final String SECTION_GAME_FEEL = "Game Feel";
        private static final String KEY_FORCE_STEREO = "Force Stereo";
        private static final String KEY_SMOOTH_PARROT_ANIMATION = "Smooth Parrot Animation";

        public final BooleanValue forceStereo = new BooleanValue(false);
        public final BooleanValue smoothParrotAnimation = new BooleanValue(true);

        public void load() {
            Path path = FabricLoader.getInstance().getConfigDir().resolve(Etched.MOD_ID + "-client.json");
            JsonObject root = readJson(path);
            if (root != null) {
                JsonObject gameFeel = getSection(root, SECTION_GAME_FEEL);
                this.forceStereo.set(getBoolean(gameFeel, KEY_FORCE_STEREO, this.forceStereo.getDefault()));
                this.smoothParrotAnimation.set(getBoolean(gameFeel, KEY_SMOOTH_PARROT_ANIMATION, this.smoothParrotAnimation.getDefault()));
            }
            this.save(path);
        }

        private void save(Path path) {
            JsonObject root = new JsonObject();
            JsonObject gameFeel = new JsonObject();
            gameFeel.addProperty(KEY_FORCE_STEREO, this.forceStereo.get());
            gameFeel.addProperty(KEY_SMOOTH_PARROT_ANIMATION, this.smoothParrotAnimation.get());
            root.add(SECTION_GAME_FEEL, gameFeel);
            writeJson(path, root);
        }
    }

    public static class Server {

        private static final String SECTION_BOOMBOX = "Boombox";
        private static final String KEY_USE_BOOMBOX_MENU = "Use boombox menu";
        private static final String SECTION_ALBUM_COVER = "Album Cover";
        private static final String KEY_USE_ALBUM_COVER_MENU = "Use album cover menu";

        public final BooleanValue useBoomboxMenu = new BooleanValue(false);
        public final BooleanValue useAlbumCoverMenu = new BooleanValue(false);

        private boolean localUseBoomboxMenu = false;
        private boolean localUseAlbumCoverMenu = false;

        public void load() {
            Path path = FabricLoader.getInstance().getConfigDir().resolve(Etched.MOD_ID + "-server.json");
            JsonObject root = readJson(path);
            if (root != null) {
                JsonObject boombox = getSection(root, SECTION_BOOMBOX);
                this.localUseBoomboxMenu = getBoolean(boombox, KEY_USE_BOOMBOX_MENU, this.useBoomboxMenu.getDefault());
                JsonObject albumCover = getSection(root, SECTION_ALBUM_COVER);
                this.localUseAlbumCoverMenu = getBoolean(albumCover, KEY_USE_ALBUM_COVER_MENU, this.useAlbumCoverMenu.getDefault());
            } else {
                this.localUseBoomboxMenu = this.useBoomboxMenu.getDefault();
                this.localUseAlbumCoverMenu = this.useAlbumCoverMenu.getDefault();
            }
            this.useBoomboxMenu.set(this.localUseBoomboxMenu);
            this.useAlbumCoverMenu.set(this.localUseAlbumCoverMenu);
            this.save(path);
        }

        public void applySynced(boolean useBoomboxMenu, boolean useAlbumCoverMenu) {
            this.useBoomboxMenu.set(useBoomboxMenu);
            this.useAlbumCoverMenu.set(useAlbumCoverMenu);
        }

        public void resetSynced() {
            this.useBoomboxMenu.set(this.localUseBoomboxMenu);
            this.useAlbumCoverMenu.set(this.localUseAlbumCoverMenu);
        }

        private void save(Path path) {
            JsonObject root = new JsonObject();
            JsonObject boombox = new JsonObject();
            boombox.addProperty(KEY_USE_BOOMBOX_MENU, this.useBoomboxMenu.get());
            root.add(SECTION_BOOMBOX, boombox);

            JsonObject albumCover = new JsonObject();
            albumCover.addProperty(KEY_USE_ALBUM_COVER_MENU, this.useAlbumCoverMenu.get());
            root.add(SECTION_ALBUM_COVER, albumCover);
            writeJson(path, root);
        }
    }

    private static JsonObject getSection(JsonObject root, String name) {
        JsonElement el = root.get(name);
        return el != null && el.isJsonObject() ? el.getAsJsonObject() : new JsonObject();
    }

    private static boolean getBoolean(JsonObject obj, String key, boolean fallback) {
        JsonElement el = obj.get(key);
        if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isBoolean()) {
            return el.getAsBoolean();
        }
        return fallback;
    }

    private static JsonObject readJson(Path path) {
        if (!Files.exists(path)) {
            return null;
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement parsed = JsonParser.parseReader(reader);
            return parsed != null && parsed.isJsonObject() ? parsed.getAsJsonObject() : null;
        } catch (Exception e) {
            Etched.LOGGER.error("Failed to read config file {}", path, e);
            return null;
        }
    }

    private static void writeJson(Path path, JsonObject root) {
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException e) {
            Etched.LOGGER.error("Failed to write config file {}", path, e);
        }
    }
}
