package io.github.lightman314.lightmanscurrency.api.bank_account.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;

public interface BankAccountCommand<T> {
    int run(CommandContext<CommandSourceStack> context,T accountData) throws CommandSyntaxException;
    default Command<CommandSourceStack> asCommand(BankAccountDataCollector<T> collector) { return c -> this.run(c,collector.collectAccount(c)); }
}