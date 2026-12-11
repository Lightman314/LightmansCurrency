package io.github.lightman314.lightmanscurrency.api.bank_account.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;

public interface BankCommandFinalizer {
    BankCommandFinalizer SIMPLE = ArgumentBuilder::executes;
    ArgumentBuilder<CommandSourceStack,?> wrapFinalEntry(ArgumentBuilder<CommandSourceStack,?> finalEntry,Command<CommandSourceStack> command);
}