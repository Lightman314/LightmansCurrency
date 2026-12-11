package io.github.lightman314.lightmanscurrency.features.commands;

import com.google.gson.JsonElement;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.BankArgumentHelper;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.command.arguments.TraderArgument;
import io.github.lightman314.lightmanscurrency.api.helpers.JsonHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.data.CodecInteractionHelper;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeam;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeamArgument;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.features.teams.LCTeamImpl;
import io.github.lightman314.lightmanscurrency.network.message.debug.SPacketDebugBankAccount;
import io.github.lightman314.lightmanscurrency.network.message.debug.SPacketDebugTeam;
import io.github.lightman314.lightmanscurrency.network.message.debug.SPacketDebugTraderData;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;

public final class LCDebugCommand {

    private LCDebugCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register(Commands.literal("lcdebug")
                .requires(stack -> stack.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                .then(Commands.literal("trader")
                        .then(Commands.argument("traderID",TraderArgument.traderWithPersistent())
                            .executes(LCDebugCommand::debugTrader)))
                .then(BankArgumentHelper.buildSingleAccountArgument(Commands.literal("bank"),context,LCDebugCommand::debugAccount))
                .then(Commands.literal("team")
                        .then(Commands.argument("teamID",LCTeamArgument.anyTeam())
                                .executes(LCDebugCommand::debugTeam)))
        );
    }

    private static int debugTrader(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        TraderData trader = TraderArgument.getTrader(context,"traderID");
        int result = 0;
        CodecInteractionHelper<JsonElement> encoder = CodecInteractionHelper.createJson(source.registryAccess());
        LightmansCurrency.LogInfo("Server Copy of Trader #" + trader.getID() + ":\n" + JsonHelper.PRETTY_GSON.toJson(encoder.write(trader,TraderData.DEBUG_CODEC)));
        source.sendSuccess(() -> Component.literal("Server data for trader #" + trader.getID() + " has been printed to the logs!"),false);
        result++;
        if(source.isPlayer())
        {
            new SPacketDebugTraderData(trader.getID()).sendTo(source.getPlayer());
            result++;
        }
        return result;
    }

    private static int debugAccount(CommandContext<CommandSourceStack> context,BankReference reference) {
        CommandSourceStack source = context.getSource();
        BankAccount account = reference.get();
        int result = 0;
        CodecInteractionHelper<JsonElement> encoder = CodecInteractionHelper.createJson(source.registryAccess());
        if(account != null) {
            LightmansCurrency.LogInfo("Server Copy of " + account.getName().getString() + ":\n" + JsonHelper.PRETTY_GSON.toJson(encoder.write(account,BankAccount.CODEC)));
            source.sendSuccess(() -> Component.literal("Server data for " + account.getName().getString() + " has been printed to the logs!"),false);
            result++;
        }
        else
            source.sendSuccess(() -> Component.literal("Unable to debug the server copy of the account as it is not present on the server!"),false);
        if(source.isPlayer()) {
            new SPacketDebugBankAccount(reference).sendTo(source.getPlayer());
            result++;
        }
        return result;
    }

    private static int debugTeam(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        LCTeam team = LCTeamArgument.getTeam(context,"teamID");
        int result = 0;
        CodecInteractionHelper<JsonElement> encoder = CodecInteractionHelper.createJson(source.registryAccess());
        if(team instanceof LCTeamImpl impl) {
            LightmansCurrency.LogInfo("Server Copy of " + team.getName() + ":\n" + JsonHelper.PRETTY_GSON.toJson(encoder.write(impl,LCTeamImpl.CODEC)));
            source.sendSuccess(() -> Component.literal("Server data for " + team.getName() + " has been printed to the logs!"),false);
            result++;
        }
        if(source.isPlayer()) {
            new SPacketDebugTeam(team.getID()).sendTo(source.getPlayerOrException());
            result++;
        }
        return result;
    }

}
