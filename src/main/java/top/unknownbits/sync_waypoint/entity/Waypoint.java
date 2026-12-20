package top.unknownbits.sync_waypoint.entity;

import com.mojang.authlib.GameProfile;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3i;
import top.unknownbits.sync_waypoint.Extension;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Waypoint {

    /**
     * 全局唯一识别码
     */
    private final UUID uuid;

    /**
     * 创建者
     */
    private final GameProfile creator;

    /**
     * 编辑者
     */
    private final List<GameProfile> authors;

    /**
     * 维度信息
     */
    private final Identifier dimension;

    /**
     * 介绍
     */
    private final Text description;

    /**
     * 坐标点
     */
    private Vec3i position;

    /**
     * 名称
     */
    private Text name;

    public Waypoint(GameProfile creator, Vec3i pos, Identifier dim) {
        this(UUID.randomUUID(), creator, new ArrayList<>(), dim, Text.empty(), pos, Text.empty());
    }

    public Waypoint(GameProfile creator, Vec3i pos, String dim) {
        this(creator, pos, Identifier.of(dim));
    }

    public Waypoint(GameProfile creator, Vec3i pos, String dim, Text id) {
        this(UUID.randomUUID(), creator, new ArrayList<>(), Identifier.of(dim), Text.empty(), pos, id);
    }

    public Waypoint(UUID uuid, GameProfile creator, List<GameProfile> authors, Identifier dimension, Text description, Vec3i position, Text name) {
        this.uuid = uuid;
        this.creator = creator;
        this.authors = authors;
        this.dimension = dimension;
        this.description = description;
        this.position = position;
        this.name = name;
    }

    // 标头:名称:标识:x:y:z:颜色:禁用:集合:世界
    // xaero-waypoint:Waypoint:X:164:63:158:14:false:0:Internal-overworld-waypoints
    private static Waypoint generateFromXaeroMap(String data, GameProfile creator) {
        String[] cache = data.split(":");
        if (cache.length < 10) return null;
        int x = Integer.parseInt(cache[3]);
        int y = Integer.parseInt(cache[4]);
        int z = Integer.parseInt(cache[5]);
        String worldSet = cache[9];
        String dim = worldSet;
        if (worldSet.startsWith("Internal-") && worldSet.endsWith("-waypoints")) {
            dim = worldSet.substring("Internal-".length(), worldSet.length() - "-waypoints".length());
        }
        return new Waypoint(creator, new Vec3i(x, y, z), dim, Text.literal(cache[1]));
    }

    // [x:19, y:63, z:3, dim:minecraft:overworld]
    private static Waypoint generateFromJourneyMap(String data, GameProfile creator) {
        String[] cache = data.split(":");
        if (cache.length < 5) return null;
        int x = Integer.parseInt(cache[1].split(",")[0]);
        int y = Integer.parseInt(cache[2].split(",")[0]);
        int z = Integer.parseInt(cache[3].split(",")[0]);
        String dim;
        if (cache.length >= 6) {
            dim = cache[4] + ":" + cache[5].replace("]", "");
        } else {
            dim = cache[4].replace("]", "");
        }
        return new Waypoint(creator, new Vec3i(x, y, z), dim);
    }

    public static Waypoint of(String data, GameProfile creator) {
        if (data == null || creator == null) return null;
        try {
            if (data.startsWith("xaero-waypoint:")) return generateFromXaeroMap(data, creator);
            // Xaero 的点击链接使用 xaero_waypoint_add: 前缀，字段布局与 xaero-waypoint: 一致
            if (data.startsWith("xaero_waypoint_add:")) {
                return generateFromXaeroMap("xaero-waypoint:" + data.substring("xaero_waypoint_add:".length()), creator);
            }
            if (data.startsWith("[x:")) return generateFromJourneyMap(data, creator);
        } catch (RuntimeException e) {
            Extension.logger.warn("Failed to parse waypoint: {}", data, e);
        }
        return null;
    }

    public void modify(GameProfile author, Vec3i position) {
        for (GameProfile gameProfile : authors)
            if (gameProfile.getId().equals(author.getId()))
                return;
        this.authors.add(author);
        this.position = position;
    }

    public GameProfile getCreator() {
        return creator;
    }

    public Vec3i getPosition() {
        return position;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Waypoint v)) return false;
        return Objects.equals(this.position, v.position);
    }

    @Override
    public int hashCode() {
        return Objects.hash(position);
    }

    @Override
    public String toString() {
        return "uuid:" + this.uuid +
                ",name:" + this.name.getString() +
                ",creator:" + this.creator.getName() +
                ",description:" + this.description +
                ",position:" + this.position.toShortString() +
                ",dimension:" + this.dimension.toShortTranslationKey();
    }

    public List<GameProfile> getAuthors() {
        return authors;
    }

    public UUID getUuid() {
        return uuid;
    }

    public Text getName() {
        return name;
    }

    public Text getDescription() {
        return description;
    }

    public Identifier getDimension() {
        return dimension;
    }
}
