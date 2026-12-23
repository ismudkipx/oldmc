package me.mudkipx.oldmc.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import me.mudkipx.oldmc.render.ClassicTitleResources;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.SemanticVersion;
import net.fabricmc.loader.api.Version;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Function;

public enum OldMCOptions implements OptionCatalog.Setting {
    PERCENTAGE("percentage"), GRID("grid"), DIRT_BACKGROUND("dirtBackground"), DEBUG("debug"),
    CLASSIC_MAP_TEXTURES("classicMapTextures"), HIDE_LEAF_LITTER("hideLeafLitter"),
    HIDE_BUSHES("hideBushes"), HIDE_DRY_GRASS("hideDryGrass"), HIDE_CACTUS_FLOWERS("hideCactusFlowers"),
    SODIUM_F3_RIGHT("sodiumF3Right"), SODIUM_F3_VERSION("sodiumF3Version"),
    IMMEDIATELY_FAST_F3_RIGHT("immediatelyFastF3Right"), IMMEDIATELY_FAST_F3_VERSION("immediatelyFastF3Version"),
    IRIS_F3_RIGHT("irisF3Right"), IRIS_F3_VERSION("irisF3Version"),
    CLASSIC_BABY_MOBS("classicBabyMobs"), CLASSIC_BABY_SOUNDS("classicBabySounds"),
    CLASSIC_ADULT_CAT_SOUNDS("classicAdultCatSounds"),
    CLASSIC_BIOME_MOBS("classicBiomeMobs"), CLASSIC_BIOME_SOUNDS("classicBiomeSounds"),
    CLASSIC_BAT("classicBat"), CLASSIC_CREATE_WORLD("classicCreateWorld"),
    CLASSIC_MOJANG_SCREEN("classicMojangScreen"), HIDE_MOJANG_PROGRESS_BAR("hideMojangProgressBar"),
    REMOVE_PACK_LOADING_SCREEN("removePackLoadingScreen"), CLASSIC_LOGO("classicLogo"), CLASSIC_PANORAMA("classicPanorama"),
    TITLE_SIDE_BUTTONS("titleSideButtons"), HIDE_TITLE_ACCESSIBILITY("hideTitleAccessibility", false),
    PAUSE_MENU_TEXT("pauseMenuText"), REMOVE_FEEDBACK("removeFeedback"),
    REMOVE_OTHER_PLAYERS("removeOtherPlayers", false), REMOVE_PLAYER_REPORTING("removePlayerReporting"), VERSION("version");

    private static final Logger LOGGER = LoggerFactory.getLogger("OldMC");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeNulls().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("oldmc.json");
    private static DebugLayout debugLayout = DebugLayout.DEFAULT;
    private static VersionFormat versionFormat = VersionFormat.DEFAULT;
    private static FallingLeafMode fallingLeafMode = FallingLeafMode.DEFAULT;
    private static FlowerBedMode flowerBedMode = FlowerBedMode.DEFAULT;
    private static boolean dirty;
    private static boolean preserveUnreadConfig;
    private static final boolean HAS_SODIUM = FabricLoader.getInstance().isModLoaded("sodium");
    private static final boolean HAS_IMMEDIATELY_FAST = FabricLoader.getInstance().isModLoaded("immediatelyfast");
    private static final boolean HAS_IRIS = FabricLoader.getInstance().isModLoaded("iris");
    private static final boolean HAS_YEAR_VERSION;
    public static final boolean IS_26_2_OR_LATER;
    static final boolean IS_26_3_OR_LATER;
    static final boolean IS_26_4_OR_LATER;
    static {
        var version = FabricLoader.getInstance().getModContainer("minecraft").orElseThrow().getMetadata().getVersion();
        HAS_YEAR_VERSION = version.getFriendlyString().startsWith("26.");
        IS_26_2_OR_LATER = isAtLeast26(version, 2);
        IS_26_3_OR_LATER = isAtLeast26(version, 3);
        IS_26_4_OR_LATER = isAtLeast26(version, 4);
    }

    private static boolean isAtLeast26(Version version, int minor) {
        if (!(version instanceof SemanticVersion semantic)) return false;
        int major = semantic.getVersionComponent(0);
        return major > 26 || major == 26 && semantic.getVersionComponent(1) >= minor;
    }

    private static FriendButtonPlacement friendPlacement = FriendButtonPlacement.DEFAULT;
    private static TitleFriendPlacement titleFriendPlacement = TitleFriendPlacement.DEFAULT;
    public final String key;
    public final boolean defaultValue;
    private boolean enabled;

    OldMCOptions(String key) {
        this(key, true);
    }

    OldMCOptions(String key, boolean defaultValue) {
        this.key = key;
        this.defaultValue = defaultValue;
        this.enabled = defaultValue;
    }

    public static FriendButtonPlacement friendPlacement() {
        return friendPlacement;
    }

    static void setFriendPlacement(FriendButtonPlacement placement) {
        if (friendPlacement != placement) {
            friendPlacement = placement;
            dirty = true;
        }
    }

    public static TitleFriendPlacement titleFriendPlacement() {
        return titleFriendPlacement;
    }

    static void setTitleFriendPlacement(TitleFriendPlacement placement) {
        if (titleFriendPlacement != placement) {
            titleFriendPlacement = placement;
            dirty = true;
        }
    }

    public static DebugLayout debugLayout() {
        if (IS_26_4_OR_LATER) return debugLayout;
        return DEBUG.enabled() ? DebugLayout.MC_1_21_8 : DebugLayout.OFF;
    }

    static void setDebugLayout(DebugLayout value) {
        if (debugLayout != value) {
            debugLayout = value;
            dirty = true;
        }
    }

    public static VersionFormat versionFormat() {
        return versionFormat;
    }

    static void setVersionFormat(VersionFormat value) {
        if (versionFormat != value) {
            versionFormat = value;
            dirty = true;
        }
    }

    public static FallingLeafMode fallingLeafMode() {
        return fallingLeafMode;
    }

    static void setFallingLeafMode(FallingLeafMode value) {
        if (fallingLeafMode != value) {
            fallingLeafMode = value;
            dirty = true;
        }
    }

    public static FlowerBedMode flowerBedMode() {
        return flowerBedMode;
    }

    static void setFlowerBedMode(FlowerBedMode value) {
        if (flowerBedMode != value) {
            flowerBedMode = value;
            dirty = true;
        }
    }

    String nameKey() {
        return "oldmc.option." + key;
    }

    String tooltipKey() {
        if (this == REMOVE_PLAYER_REPORTING && IS_26_4_OR_LATER) {
            return "oldmc.option.removePlayerReporting.otherPlayers.tooltip";
        }
        return nameKey() + ".tooltip";
    }

    @Override
    public boolean available() {
        return switch (this) {
            case DEBUG -> !IS_26_4_OR_LATER;
            case CLASSIC_MOJANG_SCREEN, HIDE_MOJANG_PROGRESS_BAR -> ClassicTitleResources.HAS_MOJANG;
            case CLASSIC_LOGO -> ClassicTitleResources.HAS_LOGO;
            case CLASSIC_PANORAMA -> ClassicTitleResources.PANORAMA.isPresent();
            case CLASSIC_MAP_TEXTURES -> IS_26_3_OR_LATER;
            case REMOVE_OTHER_PLAYERS -> IS_26_4_OR_LATER;
            case SODIUM_F3_RIGHT -> HAS_SODIUM;
            case VERSION, CLASSIC_BABY_MOBS, CLASSIC_BABY_SOUNDS, CLASSIC_ADULT_CAT_SOUNDS -> HAS_YEAR_VERSION;
            case SODIUM_F3_VERSION -> HAS_SODIUM && HAS_YEAR_VERSION;
            case IMMEDIATELY_FAST_F3_RIGHT -> HAS_IMMEDIATELY_FAST;
            case IRIS_F3_RIGHT -> HAS_IRIS;
            case IMMEDIATELY_FAST_F3_VERSION -> HAS_IMMEDIATELY_FAST && HAS_YEAR_VERSION;
            case IRIS_F3_VERSION -> HAS_IRIS && HAS_YEAR_VERSION;
            case PAUSE_MENU_TEXT, TITLE_SIDE_BUTTONS -> IS_26_2_OR_LATER;
            default -> true;
        };
    }

    public boolean enabled() {
        return enabled;
    }

    void set(boolean value) {
        if (enabled != value) {
            enabled = value;
            dirty = true;
        }
    }

    static {
        load();
    }

    private static void load() {
        try {
            JsonElement data = GSON.fromJson(Files.readString(FILE), JsonElement.class);
            if (data != null && !data.isJsonNull()) {
                if (!data.isJsonObject()) throw new JsonParseException("Expected a configuration object");
                var config = data.getAsJsonObject();
                applyConfig(config);
                if (dirty) save(config);
                return;
            }
            LOGGER.warn("[OldMC] Empty configuration file; reset to default values.");
        } catch (NoSuchFileException ignored) {
            // First launch: create the default file without a warning.
        } catch (CharacterCodingException | JsonParseException e) {
            LOGGER.warn("[OldMC] Failed to load configuration file; reset to default values. {}", e.getMessage());
        } catch (IOException e) {
            preserveUnreadConfig = true;
            LOGGER.warn("[OldMC] Could not read {}. Using defaults for this session; changes will not be saved.", FILE, e);
            return;
        }
        for (var option : values()) option.enabled = option.defaultValue;
        debugLayout = DebugLayout.DEFAULT;
        friendPlacement = FriendButtonPlacement.DEFAULT;
        titleFriendPlacement = TitleFriendPlacement.DEFAULT;
        versionFormat = VersionFormat.DEFAULT;
        fallingLeafMode = FallingLeafMode.DEFAULT;
        flowerBedMode = FlowerBedMode.DEFAULT;
        dirty = true;
        saveIfDirty();
    }

    private static void applyConfig(JsonObject data) {
        migrateGroundCover(data);
        if (IS_26_4_OR_LATER) {
            if (!data.has("debugLayout") && data.has(DEBUG.key)) {
                boolean classic = readBoolean(data, DEBUG.key, DEBUG.defaultValue);
                data.addProperty("debugLayout", (classic ? DebugLayout.MC_1_21_8 : DebugLayout.OFF).key);
                data.remove(DEBUG.key);
                dirty = true;
            }
            debugLayout = readChoice(data, "debugLayout", DebugLayout.DEFAULT.key, DebugLayout::fromKey);
        }
        flowerBedMode = readChoice(data, "hideFlowerBeds", FlowerBedMode.DEFAULT.key(), FlowerBedMode::fromKey);
        fallingLeafMode = readFallingLeafMode(data);
        friendPlacement = readChoice(data, "friendButtonPlacement",
                FriendButtonPlacement.DEFAULT.key(), FriendButtonPlacement::fromKey);
        titleFriendPlacement = readChoice(data, "titleFriendButtonPlacement",
                TitleFriendPlacement.DEFAULT.key(), TitleFriendPlacement::fromKey);
        if (data.has("versionFormat") && !data.get("versionFormat").isJsonNull()) {
            versionFormat = readChoice(data, "versionFormat", VersionFormat.DEFAULT.key, VersionFormat::fromKey);
        } else {
            boolean major = readBoolean(data, "majorVersionFormat", VersionFormat.DEFAULT == VersionFormat.MAJOR);
            versionFormat = major ? VersionFormat.MAJOR : VersionFormat.YEAR;
        }
        for (var option : values()) {
            if (option == DEBUG && IS_26_4_OR_LATER) continue;
            option.enabled = readBoolean(data, option.key, option.defaultValue);
        }
    }

    private static void migrateGroundCover(JsonObject data) {
        String bushesAndGrass = "hideBushesAndDryGrass";
        if (data.has(bushesAndGrass)) {
            boolean hidden = readBoolean(data, bushesAndGrass, true);
            if (!data.has(HIDE_BUSHES.key)) data.addProperty(HIDE_BUSHES.key, hidden);
            if (!data.has(HIDE_DRY_GRASS.key)) data.addProperty(HIDE_DRY_GRASS.key, hidden);
            data.remove(bushesAndGrass);
            dirty = true;
        }
        String oldKey = "hideWildflowersAndLeafLitter";
        if (!data.has(oldKey)) return;
        boolean hidden = readBoolean(data, oldKey, true);
        if (!data.has("hideFlowerBeds")) {
            data.addProperty("hideFlowerBeds", (hidden ? FlowerBedMode.WILDFLOWERS : FlowerBedMode.NONE).key());
        }
        if (!data.has(HIDE_LEAF_LITTER.key)) data.addProperty(HIDE_LEAF_LITTER.key, hidden);
        data.remove(oldKey);
        dirty = true;
    }

    private static FallingLeafMode readFallingLeafMode(JsonObject data) {
        String key = "hideFallingLeaves";
        var value = data.get(key);
        if (value != null && value.isJsonPrimitive()) {
            String legacy = value.getAsString();
            if ("true".equalsIgnoreCase(legacy) || "false".equalsIgnoreCase(legacy)) {
                var mode = Boolean.parseBoolean(legacy) ? FallingLeafMode.ADDED_IN_1_21_5 : FallingLeafMode.NONE;
                data.addProperty(key, mode.key());
                dirty = true;
                return mode;
            }
        }
        return readChoice(data, key, FallingLeafMode.DEFAULT.key(), FallingLeafMode::fromKey);
    }

    private static boolean readBoolean(JsonObject data, String key, boolean fallback) {
        var value = data.get(key);
        if (value == null || value.isJsonNull()) return fallback;
        if (value.isJsonPrimitive()) {
            var primitive = value.getAsJsonPrimitive();
            if (primitive.isBoolean()) return primitive.getAsBoolean();
            // Previous versions also accepted the strings "true" and "false".
            if (primitive.isString()) {
                if ("true".equalsIgnoreCase(primitive.getAsString())) return true;
                if ("false".equalsIgnoreCase(primitive.getAsString())) return false;
            }
        }
        data.addProperty(key, fallback);
        markCorrected(key);
        return fallback;
    }

    private static <E extends Enum<E>> E readChoice(JsonObject data, String key, String defaultKey,
                                                    Function<String, E> fromKey) {
        var value = data.get(key);
        if (value != null && !value.isJsonNull()) {
            if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                E choice = fromKey.apply(value.getAsString());
                if (choice != null) return choice;
            }
            data.addProperty(key, defaultKey);
            markCorrected(key);
        }
        return fromKey.apply(defaultKey);
    }

    private static void markCorrected(String key) {
        LOGGER.warn("[OldMC] Invalid value for {}; using its default.", key);
        dirty = true;
    }

    static synchronized void applyChanges(Runnable edits) {
        boolean classicProfileBefore = debugLayout() == DebugLayout.MC_1_21_8;
        boolean versionBefore = VERSION.enabled();
        boolean mapsBefore = CLASSIC_MAP_TEXTURES.enabled();
        boolean panoramaBefore = CLASSIC_PANORAMA.enabled();
        boolean litterBefore = HIDE_LEAF_LITTER.enabled();
        boolean bushesBefore = HIDE_BUSHES.enabled();
        boolean dryGrassBefore = HIDE_DRY_GRASS.enabled();
        boolean cactusFlowersBefore = HIDE_CACTUS_FLOWERS.enabled();
        var flowersBefore = flowerBedMode;
        var formatBefore = versionFormat;
        edits.run();
        if (!dirty) return;
        saveIfDirty();
        var client = Minecraft.getInstance();
        if (panoramaBefore != CLASSIC_PANORAMA.enabled()
                || (CLASSIC_MAP_TEXTURES.available() && mapsBefore != CLASSIC_MAP_TEXTURES.enabled())) {
            client.execute(client::reloadResourcePacks);
        }
        boolean groundCoverChanged = flowersBefore != flowerBedMode || litterBefore != HIDE_LEAF_LITTER.enabled()
                || bushesBefore != HIDE_BUSHES.enabled() || dryGrassBefore != HIDE_DRY_GRASS.enabled()
                || cactusFlowersBefore != HIDE_CACTUS_FLOWERS.enabled();
        if (groundCoverChanged && client.level != null) {
            client.execute(() -> ClientCompat.refreshTerrain(client));
        }
        if (classicProfileBefore != (debugLayout() == DebugLayout.MC_1_21_8)) {
            ((LayoutDebugProfile) client.debugEntries).oldmc$onLayoutChanged();
        }
        if (versionBefore != VERSION.enabled() || (formatBefore != versionFormat && versionBefore)) client.updateTitle();
    }

    static synchronized void saveIfDirty() {
        if (!dirty || preserveUnreadConfig) return;
        var data = new JsonObject();
        data.addProperty("friendButtonPlacement", friendPlacement.key());
        data.addProperty("titleFriendButtonPlacement", titleFriendPlacement.key());
        data.addProperty("versionFormat", versionFormat.key);
        data.addProperty("hideFallingLeaves", fallingLeafMode.key());
        data.addProperty("hideFlowerBeds", flowerBedMode.key());
        if (IS_26_4_OR_LATER) data.addProperty("debugLayout", debugLayout.key);
        for (var option : values()) {
            if (option == DEBUG && IS_26_4_OR_LATER) continue;
            data.addProperty(option.key, option.enabled);
        }
        save(data);
    }

    private static void save(JsonObject data) {
        try {
            Files.createDirectories(FILE.getParent());
            Path tmp = Files.createTempFile(FILE.getParent(), "oldmc-", ".tmp");
            try {
                Files.writeString(tmp, GSON.toJson(data) + "\n");
                try {
                    Files.move(tmp, FILE, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                    Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING);
                }
                dirty = false;
            } finally {
                Files.deleteIfExists(tmp);
            }
        } catch (IOException e) {
            LOGGER.warn("[OldMC] Failed to save configuration file: {}", FILE, e);
        }
    }
}
