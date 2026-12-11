package io.github.lightman314.lightmanscurrency.api.bank_account.command.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.*;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.Commands;

import java.util.function.Function;

public class SingleArgument<T> implements BankAccountArgument<T> {

    private final Function<CommandBuildContext, ArgumentType<?>> argument;
    private final String argumentName;
    private final BankAccountDataCollector<T> collector;
    public SingleArgument(ArgumentType<?> argumentType, String argumentName, BankAccountDataCollector<T> collector) {
        this((Function<CommandBuildContext, ArgumentType<?>>)c -> argumentType,argumentName,collector);
    }
    public SingleArgument(Function<CommandBuildContext,ArgumentType<?>> argument, String argumentName, BankAccountDataCollector<T> collector) {
        this.argument = argument;
        this.argumentName = argumentName;
        this.collector = collector;
    }

    @Override
    public void buildArguments(ArgumentBuildContext context, BankAccountCommand<T> command) {
        context.then(context.applyEndingNodes(Commands.argument(this.argumentName,context.buildArgument(this.argument)),command.asCommand(this.collector)));
    }
}
