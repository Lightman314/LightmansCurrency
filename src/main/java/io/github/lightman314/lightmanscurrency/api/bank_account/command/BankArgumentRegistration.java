package io.github.lightman314.lightmanscurrency.api.bank_account.command;

import io.github.lightman314.lightmanscurrency.api.bank_account.command.arguments.WildcardArgument;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.bank_account.source.BankAccountSource;
import net.minecraft.resources.Identifier;

import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

public interface BankArgumentRegistration {
    void registerSingle(Identifier key,BankAccountArgument<BankReference> argument);

    default void registerSingleAndMulti(Identifier key,BankAccountArgument<BankReference> argument) {
        this.registerSingle(key,argument);
        this.registerMulti(key,argument.map(List::of));
    }

    void registerMulti(Identifier key,BankAccountArgument<Collection<BankReference>> argument);

    default void registerWildcard(Identifier key,BankAccountSource source) { this.registerMulti(key,WildcardArgument.fromBankSource(source)); }
    default void registerWildcard(Identifier key,Supplier<Collection<BankReference>> wildcard) { this.registerMulti(key,new WildcardArgument<>(wildcard)); }
    default void registerWildcard(Identifier key,BankAccountDataCollector<Collection<BankReference>> wildcard) { this.registerMulti(key,new WildcardArgument<>(wildcard)); }

}
