package io.github.lightman314.lightmanscurrency.api.bank_account.command.arguments;

import io.github.lightman314.lightmanscurrency.api.bank_account.command.ArgumentBuildContext;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.BankAccountArgument;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.BankAccountCommand;

import java.util.function.Function;

public class MappedAccountArgument<X,T> implements BankAccountArgument<T> {

    private final Function<X,T> mapper;
    private final BankAccountArgument<X> argument;
    public MappedAccountArgument(BankAccountArgument<X> argument,Function<X,T> mapper) {
        this.argument = argument;
        this.mapper = mapper;
    }

    @Override
    public void buildArguments(ArgumentBuildContext context, BankAccountCommand<T> command) {
        this.argument.buildArguments(context,this.mapCommand(command));
    }

    private BankAccountCommand<X> mapCommand(BankAccountCommand<T> command) { return (c,x) -> command.run(c,this.mapper.apply(x)); }

}
