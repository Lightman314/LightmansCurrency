package io.github.lightman314.lightmanscurrency.api.bank_account.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;

import java.util.function.Function;

public interface ArgumentBuildContext {

    void then(ArgumentBuilder<CommandSourceStack,?> builder);
    void wrapCurrentNode(Command<CommandSourceStack> command);

    ArgumentBuildContext forNode(ArgumentBuilder<CommandSourceStack,?> node);

    ArgumentType<?> buildArgument(Function<CommandBuildContext,ArgumentType<?>> builder);

    ArgumentBuilder<CommandSourceStack,?> applyEndingNodes(ArgumentBuilder<CommandSourceStack,?> endingNode,Command<CommandSourceStack> command);

}