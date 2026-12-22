package io.github.lightman314.lightmanscurrency.features.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.command.arguments.TraderArgument;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderState;
import io.github.lightman314.lightmanscurrency.api.trader.data_components.StoredTrader;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNodeType;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.WorldNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.IAdminInfoProvider;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.IDisplayNode;
import io.github.lightman314.lightmanscurrency.api.trader.world.block.TraderBlock;
import io.github.lightman314.lightmanscurrency.api.trader.world.block_entity.TraderBlockEntity;
import io.github.lightman314.lightmanscurrency.core.LCDataComponents;
import io.github.lightman314.lightmanscurrency.features.admin.AdminMode;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.server.command.EnumArgument;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class LCAdminCommand {

    private LCAdminCommand() {}

    public static final TextEntry TOGGLE_ADMIN = TextEntry.command(LCApi.MODID,"lcadmin.toggleadmin");
    public static final TextEntry TOGGLE_ADMIN_ENABLED = TextEntry.command(LCApi.MODID,"lcadmin.toggleadmin.enabled");
    public static final TextEntry TOGGLE_ADMIN_DISABLED = TextEntry.command(LCApi.MODID,"lcadmin.toggleadmin.disabled");
    public static final TextEntry TRADER_DELETE_SUCCESS = TextEntry.command(LCApi.MODID,"lcadmin.trader.delete");
    public static final TextEntry TRADER_RECOVER_SUCCESS = TextEntry.command(LCApi.MODID,"lcadmin.trader.recover");

    public static final TextEntry TRADER_FORCE_STATE_SUCCESS = TextEntry.command(LCApi.MODID,"lcadmin.trader.forceState");
    public static final TextEntry TRADER_FORCE_STATE_ALREADY_THAT_STATE = TextEntry.command(LCApi.MODID,"lcadmin.trader.forceState.already_that_state");
    public static final TextEntry TRADER_FORCE_STATE_ALREADY_PERSISTENT = TextEntry.command(LCApi.MODID,"lcadmin.trader.forceState.already_persistent");
    public static final TextEntry TRADER_FORCE_STATE_SET_PERSISTENT = TextEntry.command(LCApi.MODID,"lcadmin.trader.forceState.set_persistent");
    public static final TextEntry TRADER_FORCE_STATE_NOT_WORLD_BASED = TextEntry.command(LCApi.MODID,"lcadmin.trader.forceState.not_world_based");

    public static final TextEntry TRADER_LIST_TITLE = TextEntry.command(LCApi.MODID,"lcadmin.trader.list.title");
    public static final TextEntry TRADER_LIST_NONE = TextEntry.command(LCApi.MODID,"lcadmin.trader.list.none");
    public static final TextEntry TRADER_LIST_NONE_MATCHING = TextEntry.command(LCApi.MODID,"lcadmin.trader.list.none.search");

    public static final TextEntry TRADER_LIST_TRADER_ID = TextEntry.command(LCApi.MODID,"lcadmin.trader.list.trader_id");
    public static final TextEntry TRADER_LIST_TRADER_ID_TOOLTIP = TextEntry.command(LCApi.MODID,"lcadmin.trader.list.trader_id.tooltip");
    public static final TextEntry TRADER_LIST_TYPE = TextEntry.command(LCApi.MODID,"lcadmin.trader.list.type");
    private static String traderListKey(TraderNodeType<?> type) {
        Identifier key = type.getKey();
        return "lcadmin.trader.list." + (key.getNamespace().equals(LCApi.MODID) ? "" : key.getNamespace() + ".") + key.getPath();
    }
    public static TextEntry traderListText(TraderNodeType<?> type) { return TextEntry.command(LCApi.MODID,() -> traderListKey(type)); }
    public static TextEntry traderListText(TraderNodeType<?> type,String entry) { return TextEntry.command(LCApi.MODID,() -> traderListKey(type) + "." + entry); }

    public static final TextEntry TRADER_PREPARE_FOR_STRUCTURE_SUCCESS = TextEntry.command(LCApi.MODID,"lcadmin.trader.prepareForStructure.success");
    public static final TextEntry TRADER_PREPARE_FOR_STRUCTURE_ERROR = TextEntry.command(LCApi.MODID,"lcadmin.trader.prepareForStructure.error");

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher,CommandBuildContext context) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("lcadmin")
                .requires(stack -> stack.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .then(Commands.literal("toggleAdmin")
                        .requires(CommandSourceStack::isPlayer)
                        .executes(LCAdminCommand::toggleAdminMode))
                .then(Commands.literal("trader")
                        .then(Commands.literal("delete")
                                .then(Commands.argument("trader",TraderArgument.trader())
                                        .executes(LCAdminCommand::deleteTrader)))
                        .then(Commands.literal("recover")
                                .then(Commands.argument("trader",TraderArgument.recoverableTrader())
                                        .then(Commands.argument("player",EntityArgument.player())
                                                .executes(LCAdminCommand::recoverTrader))
                                        .requires(CommandSourceStack::isPlayer)
                                        .executes(LCAdminCommand::recoverTraderSelf)))
                        .then(Commands.literal("forceState")
                                .then(Commands.argument("trader",TraderArgument.trader())
                                        .then(Commands.argument("state",EnumArgument.enumArgument(TraderState.class))
                                                .executes(LCAdminCommand::forceTraderState))))
                        .then(Commands.literal("list")
                                .executes(c -> listTraderData(c,""))
                                .then(Commands.argument("searchText",StringArgumentType.greedyString())
                                        .executes(c -> listTraderData(c,StringArgumentType.getString(c,"searchText")))))
                        .then(Commands.literal("prepareForStructure")
                                .then(Commands.argument("traderPos",BlockPosArgument.blockPos())
                                        .executes(LCAdminCommand::prepareForStructure)))
                );

        dispatcher.register(command);
    }

    private static int toggleAdminMode(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack stack = context.getSource();

        Component newMode = AdminMode.toggleAdmin(stack.getPlayerOrException()) ? TOGGLE_ADMIN_ENABLED.getWithStyle(ChatFormatting.GREEN) : TOGGLE_ADMIN_DISABLED.getWithStyle(ChatFormatting.RED);
        stack.sendSuccess(() -> TOGGLE_ADMIN.get(newMode),true);
        return 1;
    }

    private static int deleteTrader(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        TraderData trader = TraderArgument.getTrader(context,"trader");
        LCApi.getTraderAPI().deleteTrader(trader);
        context.getSource().sendSuccess(() -> TRADER_DELETE_SUCCESS.get(IDisplayNode.getTraderName(trader)),true);
        return 1;
    }

    private static int recoverTrader(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return recoverTraderInternal(context,EntityArgument.getPlayer(context,"player"));
    }
    private static int recoverTraderSelf(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return recoverTraderInternal(context,context.getSource().getPlayerOrException());
    }
    private static int recoverTraderInternal(CommandContext<CommandSourceStack> context,ServerPlayer target) throws CommandSyntaxException {
        TraderData trader = TraderArgument.getTrader(context,"trader");
        WorldNode node = trader.getNode(WorldNode.TYPE);
        if(node != null) {
            ItemStack item = new ItemStack(node.getBlock());
            item.set(LCDataComponents.STORED_TRADER,new StoredTrader(trader,node.getState().allowAccess));
            target.getInventory().placeItemBackInInventory(item);
            context.getSource().sendSuccess(() -> TRADER_RECOVER_SUCCESS.get(target.getName(),IDisplayNode.getTraderName(trader)),true);
        }
        return 0;
    }

    private static int forceTraderState(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        TraderData trader = TraderArgument.getTrader(context,"trader");
        TraderState newState = context.getArgument("state",TraderState.class);
        WorldNode node = trader.getNode(WorldNode.TYPE);
        CommandSourceStack stack = context.getSource();
        if(node != null) {
            TraderState state = node.getState();
            if(state != newState) {
                if(state == TraderState.PERSISTENT) {
                    stack.sendFailure(TRADER_FORCE_STATE_ALREADY_PERSISTENT);
                    return 0;
                }
                if(newState == TraderState.PERSISTENT) {
                    stack.sendFailure(TRADER_FORCE_STATE_SET_PERSISTENT);
                    return 0;
                }
                node.setState(newState);
                stack.sendSuccess(() -> TRADER_FORCE_STATE_SUCCESS.get(IDisplayNode.getTraderName(trader),trader.getID(),newState),true);
                return 1;
            }
            else
                stack.sendFailure(TRADER_FORCE_STATE_ALREADY_THAT_STATE.get(IDisplayNode.getTraderName(trader),trader.getID(),newState));
        }
        else
            stack.sendFailure(TRADER_FORCE_STATE_NOT_WORLD_BASED.get(IDisplayNode.getTraderName(trader),trader.getID()));
        return 0;
    }

    private static int listTraderData(CommandContext<CommandSourceStack> context,String searchText) {
        CommandSourceStack source = context.getSource();

        List<TraderData> results = LCApi.getTraderAPI().getAllTraders(ISidedContext.LOGICAL_SERVER);
        if(!searchText.isBlank())
            results = LCApi.getTraderAPI().filterTraders(results,searchText,null);
        if(!results.isEmpty()) {
            //Sort by trader id
            results.sort(Comparator.comparingLong(TraderData::getID));
            source.sendSuccess(TRADER_LIST_TITLE::get,false);
            for(int i = 0; i < results.size(); ++i) {
                TraderData trader = results.get(i);
                //Spacer
                if(i > 0)
                    source.sendSuccess(Component::empty,false);
                //Collect builder for this trader
                List<SortableLine> lines = new ArrayList<>();
                IAdminInfoProvider.Builder builder = (p, line) -> lines.add(new SortableLine(p,line));
                //Trader ID
                String traderID = String.valueOf(trader.getID());
                builder.accept(-1000000,TRADER_LIST_TRADER_ID.get(Component.literal(traderID).withStyle(s -> s
                        .withClickEvent(new ClickEvent.CopyToClipboard(traderID))
                        .withHoverEvent(new HoverEvent.ShowText(TRADER_LIST_TRADER_ID_TOOLTIP.get())))));
                //Type
                builder.accept(-900000,TRADER_LIST_TYPE.get(trader.getType().getKey()));

                //Get data from nodes
                for(IAdminInfoProvider node : trader.getNodes(IAdminInfoProvider.class))
                    node.displayAdminListData(builder);

                //Sort the lines and send them
                lines.sort(Comparator.comparingInt(SortableLine::priority));
                for(var line : lines)
                    source.sendSuccess(line::line,false);
            }
        }
        else {
            if(searchText.isEmpty())
                source.sendSuccess(TRADER_LIST_NONE::get,false);
            else
                source.sendSuccess(TRADER_LIST_NONE_MATCHING::get,false);
        }
        return results.size();
    }

    private record SortableLine(int priority,Component line) {}

    private static int prepareForStructure(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        BlockPos pos = BlockPosArgument.getLoadedBlockPos(context,"traderPos");
        CommandSourceStack source = context.getSource();
        Level level = source.getLevel();
        BlockState state = level.getBlockState(pos);
        if(state.getBlock() instanceof TraderBlock tb) {
            TraderBlockEntity be = tb.getBlockEntity(level,state,pos);
            if(be != null && be.recordCurrentTraderState()) {
                source.sendSuccess(() -> TRADER_PREPARE_FOR_STRUCTURE_SUCCESS,true);
                return 1;
            }
        }
        source.sendFailure(TRADER_PREPARE_FOR_STRUCTURE_ERROR);
        return 0;
    }

}