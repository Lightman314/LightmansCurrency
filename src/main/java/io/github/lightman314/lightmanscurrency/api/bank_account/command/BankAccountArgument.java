package io.github.lightman314.lightmanscurrency.api.bank_account.command;

import io.github.lightman314.lightmanscurrency.api.bank_account.command.arguments.CombinedArgument;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.arguments.MappedAccountArgument;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.arguments.PrefixedArgument;

import java.util.function.Function;

public interface BankAccountArgument<T> {

    void buildArguments(ArgumentBuildContext context, BankAccountCommand<T> command);

    default BankAccountArgument<T> and(BankAccountArgument<T> other) { return CombinedArgument.combine(this,other); }
    default BankAccountArgument<T> withPrefix(String literal) { return new PrefixedArgument<>(literal,this); }
    default <X> BankAccountArgument<X> map(Function<T,X> mapper) { return new MappedAccountArgument<>(this,mapper); }

}