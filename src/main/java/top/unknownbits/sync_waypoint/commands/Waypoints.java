package top.unknownbits.sync_waypoint.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3i;
import top.unknownbits.sync_waypoint.entity.Waypoint;
import top.unknownbits.sync_waypoint.util.DataStorage;
import top.unknownbits.sync_waypoint.util.RenderTextFactory;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class Waypoints {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        var Croot = CommandManager.literal("waypoints")
                .executes(context -> {
                    context.getSource().sendMessage(Text.literal("§e§l【Sync_Waypoint】§r")
                            .append(RenderTextFactory.SEPARATOR)
                            .append(RenderTextFactory.FunctionButtons));
                    return 1;
                });

        var Clist = CommandManager.literal("list")
                .executes(context -> {
                    var source = context.getSource();
                    var list = DataStorage.getInstance().getWaypointList();
                    for (Waypoint waypoint : list) {
                        source.sendMessage(Text.literal(waypoint.toString()));
                    }
                    return 1;
                })
                .then(CommandManager.argument("page", IntegerArgumentType.integer(1))
                        .executes(context -> {
                            var source = context.getSource();
                            var list = find_list(IntegerArgumentType.getInteger(context, "page"));
                            for (Waypoint waypoint : list) {
                                source.sendMessage(Text.literal(waypoint.toString()));
                            }
                            return 1;
                        }));

        var Cadd = CommandManager.literal("add")
                .then(CommandManager.argument("data", StringArgumentType.string())
                        .executes(context -> {
                            var source = context.getSource();
                            var player = source.getPlayer();
                            if (player == null) {
                                source.sendError(Text.literal("该命令只能由玩家执行"));
                                return 0;
                            }
                            var creator = player.getGameProfile();
                            var data = StringArgumentType.getString(context, "data");
                            Waypoint wp = Waypoint.of(data, creator);
                            if (wp == null) {
                                source.sendError(Text.literal("无法解析航点数据"));
                                return 0;
                            }
                            DataStorage.getInstance().getWaypointList().add(wp);
                            DataStorage.getInstance().save();
                            source.sendFeedback(() -> Text.literal("已添加航点: " + wp.getName().getString()), false);
                            return 1;
                        }));

        var Cremove = CommandManager.literal("remove")
                .then(CommandManager.argument("uuid", StringArgumentType.string())
                        .executes(context -> {
                            var source = context.getSource();
                            UUID uuid;
                            try {
                                uuid = UUID.fromString(StringArgumentType.getString(context, "uuid"));
                            } catch (IllegalArgumentException e) {
                                source.sendError(Text.literal("无效的 UUID"));
                                return 0;
                            }
                            var list = DataStorage.getInstance().getWaypointList();
                            boolean removed = list.removeIf(w -> w.getUuid().equals(uuid));
                            if (removed) {
                                DataStorage.getInstance().save();
                                source.sendFeedback(() -> Text.literal("已移除航点"), false);
                                return 1;
                            }
                            source.sendError(Text.literal("未找到该航点"));
                            return 0;
                        }));

        var Cmodify = CommandManager.literal("modify")
                .then(CommandManager.argument("uuid", StringArgumentType.string())
                        .then(CommandManager.argument("x", IntegerArgumentType.integer())
                                .then(CommandManager.argument("y", IntegerArgumentType.integer())
                                        .then(CommandManager.argument("z", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    var source = context.getSource();
                                                    var player = source.getPlayer();
                                                    if (player == null) {
                                                        source.sendError(Text.literal("该命令只能由玩家执行"));
                                                        return 0;
                                                    }
                                                    UUID uuid;
                                                    try {
                                                        uuid = UUID.fromString(StringArgumentType.getString(context, "uuid"));
                                                    } catch (IllegalArgumentException e) {
                                                        source.sendError(Text.literal("无效的 UUID"));
                                                        return 0;
                                                    }
                                                    int x = IntegerArgumentType.getInteger(context, "x");
                                                    int y = IntegerArgumentType.getInteger(context, "y");
                                                    int z = IntegerArgumentType.getInteger(context, "z");
                                                    var list = DataStorage.getInstance().getWaypointList();
                                                    for (Waypoint wp : list) {
                                                        if (wp.getUuid().equals(uuid)) {
                                                            wp.modify(player.getGameProfile(), new Vec3i(x, y, z));
                                                            DataStorage.getInstance().save();
                                                            source.sendFeedback(() -> Text.literal("已修改航点坐标"), false);
                                                            return 1;
                                                        }
                                                    }
                                                    source.sendError(Text.literal("未找到该航点"));
                                                    return 0;
                                                })))));

        var Creload = CommandManager.literal("reload")
                .requires(source -> source.hasPermissionLevel(2))
                .executes(context -> {
                    DataStorage.getInstance().load();
                    context.getSource().sendFeedback(() -> Text.literal("已重新加载航点"), true);
                    return 1;
                });

        var Cpagesize = CommandManager.literal("pagesize")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.argument("size", IntegerArgumentType.integer(1))
                        .executes(context -> {
                            int size = IntegerArgumentType.getInteger(context, "size");
                            DataStorage.getInstance().setPer_page(size);
                            context.getSource().sendFeedback(() -> Text.literal("每页大小已设为 " + size), true);
                            return 1;
                        }));

        dispatcher.register(Croot.then(Clist).then(Cadd).then(Cremove).then(Cmodify).then(Creload).then(Cpagesize));
    }

    private static List<Waypoint> find_list(int pageNo) {
        var list = DataStorage.getInstance().getWaypointList();
        var pageSize = DataStorage.getInstance().getPer_page();
        return list.stream().skip((long) (pageNo - 1) * pageSize).limit(pageSize).collect(Collectors.toList());
    }
}
