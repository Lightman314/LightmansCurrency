package io.github.lightman314.lightmanscurrency.features.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.BankArgumentHelper;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.BankCommandFinalizer;
import io.github.lightman314.lightmanscurrency.api.bank_account.notifications.BankInteractionNotification;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.command.arguments.MoneyValueArgument;
import io.github.lightman314.lightmanscurrency.api.money.values.MoneyValue;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.Collection;

public final class LCBankCommand {
    private LCBankCommand() {}

    public static final TextEntry GIVE_FAIL = TextEntry.command(LCApi.MODID,"lcbank.give.fail");
    public static final TextEntry GIVE_SUCCESS_SINGLE = TextEntry.command(LCApi.MODID,"lcbank.give.success.single");
    public static final TextEntry GIVE_SUCCESS_MULTI = TextEntry.command(LCApi.MODID,"lcbank.give.success.multi");

    public static final TextEntry TAKE_FAIL = TextEntry.command(LCApi.MODID,"lcbank.take.fail");
    public static final TextEntry TAKE_SUCCESS_SINGLE = TextEntry.command(LCApi.MODID,"lcbank.take.success.single");
    public static final TextEntry TAKE_SUCCESS_MULTI = TextEntry.command(LCApi.MODID,"lcbank.take.success.multi");

    public static final TextEntry VIEW_EMPTY = TextEntry.command(LCApi.MODID,"lcbank.view.empty");
    public static final TextEntry VIEW_SUCCESS = TextEntry.command(LCApi.MODID,"lcbank.view.success");

    public static final TextEntry QUERY_SUCCESS = TextEntry.command(LCApi.MODID,"lcbank.query.success");
    public static final TextEntry QUERY_FAIL = TextEntry.command(LCApi.MODID,"lcbank.query.fail");

    public static final TextEntry DOES_NOT_EXIST = TextEntry.command(LCApi.MODID,"lcbank.does_not_exist");

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("lcbank")
                .requires(stack -> stack.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .then(BankArgumentHelper.builtMultiAccountArgument(Commands.literal("give"),addAmountAndNotifyArgs(context),context,LCBankCommand::giveTo))
                .then(BankArgumentHelper.builtMultiAccountArgument(Commands.literal("take"),addAmountAndNotifyArgs(context),context,LCBankCommand::takeFrom))
                .then(BankArgumentHelper.buildSingleAccountArgument(Commands.literal("view"),context,LCBankCommand::viewAccount))
                .then(BankArgumentHelper.buildSingleAccountArgument(Commands.literal("query"),addAmountArgument(context),context,LCBankCommand::queryAmount));
        dispatcher.register(command);
    }

    private static BankCommandFinalizer addAmountArgument(CommandBuildContext context) {
        return (builder,command) ->
            builder.then(
                    Commands.argument("amount",MoneyValueArgument.argument(context))
                            .executes(command));
    }
    private static BankCommandFinalizer addAmountAndNotifyArgs(CommandBuildContext context) {
        return (builder,command) ->
            builder.then(
                    Commands.argument("amount",MoneyValueArgument.argument(context))
                            .executes(command)
                            .then(Commands.argument("notifyPlayers",BoolArgumentType.bool())
                                    .executes(command)));
    }

    private static int giveTo(CommandContext<CommandSourceStack> context,Collection<BankReference> accounts) {
        int count = 0;
        MoneyValue amount = MoneyValueArgument.getMoneyValue(context,"amount");
        boolean notifyPlayers = true;
        try {
            //Place within a try/catch since this argument may not be present
            notifyPlayers = BoolArgumentType.getBool(context,"notifyPlayers");
        } catch (IllegalArgumentException ignored) {}
        Component bankName = null;
        for(BankReference reference : accounts) {
            BankAccount account = reference.get();
            if(account != null) {
                try(Transaction transaction = Transaction.openRoot()) {
                    account.depositMoney(amount,transaction);
                    transaction.commit();
                    account.postNotification(BankInteractionNotification.forServer(account.getName(),true,amount),notifyPlayers);
                }
                count++;
                if(count == 1)
                    bankName = account.getName();
            }
        }
        CommandSourceStack source = context.getSource();
        if(count <= 0)
            source.sendFailure(GIVE_FAIL);
        else {
            if(count == 1 && bankName != null) {
                final Component name = bankName;
                source.sendSuccess(() -> GIVE_SUCCESS_SINGLE.get(amount.getText(),name),true);
            }
            else {
                final int c = count;
                source.sendSuccess(() -> GIVE_SUCCESS_MULTI.get(amount.getText(),c),true);
            }
        }
        return count;
    }

    private static int takeFrom(CommandContext<CommandSourceStack> context,Collection<BankReference> accounts) {
        int count = 0;
        MoneyValue amount = MoneyValueArgument.getMoneyValue(context,"amount");
        boolean notifyPlayers = BoolArgumentType.getBool(context,"notifyPlayers");
        MoneyValue largestAmount = MoneyValue.empty();
        Component bankName = null;
        for(BankReference reference : accounts) {
            BankAccount account = reference.get();
            if(account != null) {
                try(Transaction tx = Transaction.openRoot()) {
                    MoneyValue extracted = account.withdrawMoney(amount,tx);
                    if(!extracted.isEmpty()) {
                        tx.commit();
                        if(extracted.containsValue(largestAmount))
                            largestAmount = extracted;
                        count++;
                        if(count == 1)
                            bankName = account.getName();
                        account.postNotification(BankInteractionNotification.forServer(account.getName(),false,extracted),notifyPlayers);
                    }
                }
            }
        }
        CommandSourceStack source = context.getSource();
        if(count <= 0)
            source.sendFailure(TAKE_FAIL);
        else {
            final Component taken = largestAmount.getText();
            if(count == 1) {
                final Component name = bankName;
                source.sendSuccess(() -> TAKE_SUCCESS_SINGLE.get(taken,name),true);
            }
            else {
                final int c = count;
                source.sendSuccess(() -> TAKE_SUCCESS_MULTI.get(taken,c),true);
            }
        }
        return count;
    }

    private static int viewAccount(CommandContext<CommandSourceStack> context,BankReference reference) {
        BankAccount account = reference.get();
        CommandSourceStack source = context.getSource();
        if (account != null) {
            final Component name = account.getName();
            if(account.isEmpty())
                source.sendSuccess(() -> VIEW_EMPTY.get(name),false);
            else {
                source.sendSuccess(() -> VIEW_SUCCESS.get(name),false);
                for(MoneyValue value : account.getAllResources()) {
                    Component text = value.getText();
                    source.sendSuccess(() -> text,false);
                }
            }
            return 1;
        }
        source.sendFailure(DOES_NOT_EXIST);
        return 0;
    }

    private static int queryAmount(CommandContext<CommandSourceStack> context,BankReference reference) {
        final MoneyValue amount = MoneyValueArgument.getMoneyValue(context,"amount");
        BankAccount account = reference.get();
        CommandSourceStack source = context.getSource();
        if(account != null) {
            final Component name = account.getName();
            final Component value = amount.getText();
            if(account.containsResource(amount)) {
                source.sendSuccess(() -> QUERY_SUCCESS.get(name,value),false);
                return 1;
            }
            else {
                source.sendFailure(QUERY_FAIL.get(name,value));
                return 0;
            }
        }
        source.sendFailure(DOES_NOT_EXIST);
        return 0;
    }


}