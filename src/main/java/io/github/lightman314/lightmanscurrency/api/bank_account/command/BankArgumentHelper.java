package io.github.lightman314.lightmanscurrency.api.bank_account.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.features.api_impl.BankAPIImpl;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.resources.Identifier;

import java.util.*;
import java.util.function.Function;

public final class BankArgumentHelper {
    private BankArgumentHelper() {}

    private static Map<Identifier,BankAccountArgument<BankReference>> getSingleArguments() { return getResults(new SingleRegistrationResults()).singles; }
    private static Map<Identifier,BankAccountArgument<Collection<BankReference>>> getMultiArguments() { return getResults(new MultiRegistrationResults()).multis; }

    private static FullRegistrationResults getAllArguments() { return getResults(new FullRegistrationResults()); }
    private static <T extends BankArgumentRegistration> T getResults(T collector) {
        BankAPIImpl.INSTANCE.forEachSource(source -> source.registerAccountArgument(collector));
        return collector;
    }

    public static ArgumentBuilder<CommandSourceStack,?> buildSingleAccountArgument(ArgumentBuilder<CommandSourceStack,?> builder,CommandBuildContext context,BankAccountCommand<BankReference> executes) { return buildSingleAccountArgument(builder,BankCommandFinalizer.SIMPLE,context,executes); }
    public static ArgumentBuilder<CommandSourceStack,?> buildSingleAccountArgument(ArgumentBuilder<CommandSourceStack,?> builder,BankCommandFinalizer finalizer,CommandBuildContext context,BankAccountCommand<BankReference> executes) {
        getSingleArguments().forEach((key, arg) -> {
            ArgumentBuilder<CommandSourceStack,?> literal = Commands.literal(getLiteral(key));
            BuildContext bc = new BuildContext(literal,context,finalizer);
            arg.buildArguments(bc,executes);
            builder.then(literal);
        });
        return builder;
    }

    public static ArgumentBuilder<CommandSourceStack,?> builtMultiAccountArgument(ArgumentBuilder<CommandSourceStack,?> builder,CommandBuildContext context,BankAccountCommand<Collection<BankReference>> executes) { return builtMultiAccountArgument(builder,BankCommandFinalizer.SIMPLE,context,executes); }
    public static ArgumentBuilder<CommandSourceStack,?> builtMultiAccountArgument(ArgumentBuilder<CommandSourceStack,?> builder,BankCommandFinalizer finalizer,CommandBuildContext context,BankAccountCommand<Collection<BankReference>> executes) {
        getMultiArguments().forEach((key,arg) -> {
            ArgumentBuilder<CommandSourceStack,?> literal = Commands.literal(getLiteral(key));
            BuildContext bc = new BuildContext(literal,context,finalizer);
            arg.buildArguments(bc,executes);
            builder.then(literal);
        });
        return builder;
    }

    private static String getBuilderName(ArgumentBuilder<?,?> builder) {
        if(builder instanceof LiteralArgumentBuilder<?> lab)
            return lab.getLiteral();
        if(builder instanceof RequiredArgumentBuilder<?,?> rab)
            return rab.getName();
        return builder.getClass().getSimpleName();
    }

    private static String getLiteral(Identifier key) { return key.getNamespace().equals(LCApi.MODID) ? key.getPath() : key.toString(); }

    private record FullRegistrationResults(Map<Identifier,BankAccountArgument<BankReference>> singles, Map<Identifier,BankAccountArgument<Collection<BankReference>>> multis) implements BankArgumentRegistration {
        private FullRegistrationResults() { this(new HashMap<>(),new HashMap<>()); }
        @Override
        public void registerSingle(Identifier key,BankAccountArgument<BankReference> argument) {
            if(this.singles.containsKey(key))
                throw new IllegalArgumentException("Cannot register two single account arguments of type " + key);
            this.singles.put(key,argument);
        }
        @Override
        public void registerMulti(Identifier key,BankAccountArgument<Collection<BankReference>> argument) {
            if(this.multis.containsKey(key))
                throw new IllegalArgumentException("Cannot register two multi-account arguments of type " + key);
            this.multis.put(key,argument);
        }
    }

    private record SingleRegistrationResults(Map<Identifier,BankAccountArgument<BankReference>> singles) implements BankArgumentRegistration {
        private SingleRegistrationResults() { this(new HashMap<>()); }
        @Override
        public void registerSingle(Identifier key, BankAccountArgument<BankReference> argument) {
            if(this.singles.containsKey(key))
                throw new IllegalArgumentException("Cannot register two single account arguments of type " + key);
            this.singles.put(key,argument);
        }
        @Override
        public void registerMulti(Identifier key, BankAccountArgument<Collection<BankReference>> argument) { }
    }
    private record MultiRegistrationResults(Map<Identifier,BankAccountArgument<Collection<BankReference>>> multis) implements BankArgumentRegistration {
        private MultiRegistrationResults() { this(new HashMap<>()); }
        @Override
        public void registerSingle(Identifier key, BankAccountArgument<BankReference> argument) { }
        @Override
        public void registerMulti(Identifier key,BankAccountArgument<Collection<BankReference>> argument) {
            if(this.multis.containsKey(key))
                throw new IllegalArgumentException("Cannot register two multi-account arguments of type " + key);
            this.multis.put(key,argument);
        }
    }

    private record BuildContext(ArgumentBuilder<CommandSourceStack,?> node,CommandBuildContext context,BankCommandFinalizer finalizer) implements ArgumentBuildContext {
        @Override
        public void then(ArgumentBuilder<CommandSourceStack, ?> builder) { this.node.then(builder); }
        @Override
        public void wrapCurrentNode(Command<CommandSourceStack> command) { this.applyEndingNodes(this.node,command); }
        @Override
        public ArgumentBuildContext forNode(ArgumentBuilder<CommandSourceStack, ?> node) { return new BuildContext(node,this.context,this.finalizer); }
        @Override
        public ArgumentType<?> buildArgument(Function<CommandBuildContext, ArgumentType<?>> builder) { return builder.apply(this.context); }
        @Override
        public ArgumentBuilder<CommandSourceStack,?> applyEndingNodes(ArgumentBuilder<CommandSourceStack,?> endingNode, Command<CommandSourceStack> command) { return this.finalizer.wrapFinalEntry(endingNode,command); }
    }

}
