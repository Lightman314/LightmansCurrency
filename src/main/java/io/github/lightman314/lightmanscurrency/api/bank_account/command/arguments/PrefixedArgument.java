package io.github.lightman314.lightmanscurrency.api.bank_account.command.arguments;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.ArgumentBuildContext;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.BankAccountArgument;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.BankAccountCommand;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class PrefixedArgument<T> implements BankAccountArgument<T> {

    private final String prefix;
    private final BankAccountArgument<T> argument;
    public PrefixedArgument(String prefix,BankAccountArgument<T> argument) {
        this.prefix = prefix;
        this.argument = argument;
    }

    @Override
    public void buildArguments(ArgumentBuildContext context, BankAccountCommand<T> command) {
        LiteralArgumentBuilder<CommandSourceStack> literal = Commands.literal(this.prefix);
        this.argument.buildArguments(context.forNode(literal),command);
        context.then(literal);
    }

}