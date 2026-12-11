package io.github.lightman314.lightmanscurrency.api.bank_account.command.arguments;

import io.github.lightman314.lightmanscurrency.api.bank_account.command.ArgumentBuildContext;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.BankAccountArgument;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.BankAccountCommand;

import java.util.ArrayList;
import java.util.List;

public class CombinedArgument<T> implements BankAccountArgument<T> {

    private final List<BankAccountArgument<T>> arguments;
    private CombinedArgument(List<BankAccountArgument<T>> arguments) { this.arguments = List.copyOf(arguments); }

    public static <T> BankAccountArgument<T> combine(BankAccountArgument<T>... arguments) {
        if(arguments.length == 0)
            throw new IllegalArgumentException("Cannot combine an empty argument list!");
        if(arguments.length == 1)
            return arguments[0];
        List<BankAccountArgument<T>> result = new ArrayList<>();
        for(BankAccountArgument<T> a : arguments)
            addToCollection(result,a);
        return new CombinedArgument<>(result);
    }

    private static <T> void addToCollection(List<BankAccountArgument<T>> list,BankAccountArgument<T> argument) {
        if(argument instanceof CombinedArgument<T> ca)
            list.addAll(ca.arguments);
        else
            list.add(argument);
    }

    @Override
    public void buildArguments(ArgumentBuildContext context, BankAccountCommand<T> command) {
        for(BankAccountArgument<T> argument : this.arguments)
            argument.buildArguments(context,command);
    }

}