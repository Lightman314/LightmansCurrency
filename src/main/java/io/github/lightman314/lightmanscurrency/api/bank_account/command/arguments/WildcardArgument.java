package io.github.lightman314.lightmanscurrency.api.bank_account.command.arguments;

import io.github.lightman314.lightmanscurrency.api.bank_account.command.*;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.bank_account.source.BankAccountSource;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;

import java.util.Collection;
import java.util.function.Supplier;

public class WildcardArgument<T> implements BankAccountArgument<T> {

    private final BankAccountDataCollector<T> dataSource;
    public WildcardArgument(Supplier<T> dataSource) { this(c -> dataSource.get()); }
    public WildcardArgument(BankAccountDataCollector<T> dataSource) { this.dataSource = dataSource; }

    public static BankAccountArgument<Collection<BankReference>> fromBankSource(BankAccountSource source) { return new WildcardArgument<>(c -> source.collectAllReferences(ISidedContext.LOGICAL_SERVER)); }

    @Override
    public void buildArguments(ArgumentBuildContext context, BankAccountCommand<T> command) {
        context.wrapCurrentNode(command.asCommand(this.dataSource));
    }

}