package top.unknownbits.sync_waypoint.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3i;
import top.unknownbits.sync_waypoint.Extension;
import top.unknownbits.sync_waypoint.entity.Waypoint;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// 标头:名称:标识:x:y:z:未知:未知:世界标识
// xaero-waypoint:Waypoint:X:164:63:158:14:false:0:Internal-overworld-waypoints
// [x:19, y:63, z:3, dim:minecraft:overworld]
public class DataStorage {
    static final DataStorage INSTANCE = new DataStorage();
    private final List<Waypoint> waypointList;
    private int per_page;

    private DataStorage() {
        this.waypointList = new ArrayList<>();
        this.per_page = 5;
    }

    public static DataStorage getInstance() {
        return INSTANCE;
    }

    public int getPer_page() {
        return per_page;
    }

    public void setPer_page(int per_page) {
        this.per_page = per_page;
    }

    public List<Waypoint> getWaypointList() {
        return waypointList;
    }

    public void save() {
        Path path = getStorageFile();
        try {
            Files.createDirectories(path.getParent());
            JsonArray array = new JsonArray();
            for (Waypoint wp : waypointList) {
                array.add(toJson(wp));
            }
            Files.writeString(path, Extension.GSON.toJson(array));
        } catch (IOException e) {
            Extension.logger.error("Failed to save waypoints", e);
        }
    }

    public void load() {
        Path path = getStorageFile();
        if (!Files.exists(path)) return;
        try {
            JsonArray array = JsonParser.parseString(Files.readString(path)).getAsJsonArray();
            waypointList.clear();
            for (JsonElement element : array) {
                Waypoint wp = fromJson(element.getAsJsonObject());
                if (wp != null) waypointList.add(wp);
            }
        } catch (Exception e) {
            Extension.logger.error("Failed to load waypoints", e);
        }
    }

    private static Path getStorageFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("sync-waypoint").resolve("waypoints.json");
    }

    private static JsonObject toJson(Waypoint wp) {
        JsonObject obj = new JsonObject();
        obj.addProperty("uuid", wp.getUuid().toString());
        obj.add("creator", Extension.GSON.toJsonTree(wp.getCreator(), GameProfile.class));
        JsonArray authors = new JsonArray();
        for (GameProfile author : wp.getAuthors()) {
            authors.add(Extension.GSON.toJsonTree(author, GameProfile.class));
        }
        obj.add("authors", authors);
        obj.addProperty("dimension", wp.getDimension().toString());
        obj.addProperty("name", wp.getName().getString());
        obj.addProperty("description", wp.getDescription().getString());
        obj.addProperty("x", wp.getPosition().getX());
        obj.addProperty("y", wp.getPosition().getY());
        obj.addProperty("z", wp.getPosition().getZ());
        return obj;
    }

    private static Waypoint fromJson(JsonObject obj) {
        UUID uuid = UUID.fromString(obj.get("uuid").getAsString());
        GameProfile creator = Extension.GSON.fromJson(obj.get("creator"), GameProfile.class);
        List<GameProfile> authors = new ArrayList<>();
        if (obj.has("authors") && obj.get("authors").isJsonArray()) {
            for (JsonElement element : obj.get("authors").getAsJsonArray()) {
                authors.add(Extension.GSON.fromJson(element, GameProfile.class));
            }
        }
        Identifier dimension = Identifier.of(obj.get("dimension").getAsString());
        String name = obj.has("name") ? obj.get("name").getAsString() : "";
        String description = obj.has("description") ? obj.get("description").getAsString() : "";
        int x = obj.get("x").getAsInt();
        int y = obj.get("y").getAsInt();
        int z = obj.get("z").getAsInt();
        return new Waypoint(uuid, creator, authors, dimension, Text.literal(description), new Vec3i(x, y, z), Text.literal(name));
    }
}
