package io.github.lightman314.lightmanscurrency.api.bank_account.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

public interface BankAccountDataCollector<T> {
    T collectAccount(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    default <X> BankAccountDataCollector<X> map(Function<T,X> mapper) { return c -> mapper.apply(this.collectAccount(c)); }
    default BankAccountDataCollector<Collection<T>> asCollection() { return map(List::of); }
}