package top.unknownbits.sync_waypoint.util;

import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import top.unknownbits.sync_waypoint.widgets.ButtonWidget;

public class RenderTextFactory {
    public final static Text SEPARATOR = Text.literal(" ");

    public final static MutableText AddButton = ButtonWidget.literal("[+]",
            TextColor.fromFormatting(Formatting.GREEN),
            new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/waypoints add"),
            new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.translatable("sync-waypoints.add", SEPARATOR)));
    public final static MutableText RemoveButton = ButtonWidget.literal("[-]",
            TextColor.fromFormatting(Formatting.RED),
            new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/waypoints remove"),
            new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.translatable("sync-waypoints.remove", SEPARATOR)));
    public final static MutableText SearchButton = ButtonWidget.literal("[?]",
            TextColor.fromFormatting(Formatting.AQUA),
            new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/waypoints search"),
            new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.translatable("sync-waypoints.search", SEPARATOR)));
    public final static MutableText ListButton = ButtonWidget.literal("[…]",
            TextColor.fromFormatting(Formatting.WHITE),
            new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/waypoints list"),
            new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.translatable("sync-waypoints.list", SEPARATOR)));
    public final static MutableText HelpButton = ButtonWidget.literal("[H]",
            TextColor.fromFormatting(Formatting.YELLOW),
            new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/waypoints help"),
            new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.translatable("sync-waypoints.help", SEPARATOR)));
    public final static MutableText FunctionButtons = ButtonWidget.ButtonsWidget.of(AddButton, RemoveButton, SearchButton, ListButton, HelpButton);
}
