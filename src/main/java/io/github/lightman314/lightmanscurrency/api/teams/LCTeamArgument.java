package io.github.lightman314.lightmanscurrency.api.teams;

import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.features.teams.TeamDataCache;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class LCTeamArgument implements ArgumentType<LCTeam> {

    private static final Collection<String> EXAMPLES = List.of("0","123","456");

    public static final TextEntry MISSING_TEAM = TextEntry.argument(LCApi.MODID,"team.missing");
    public static final TextEntry NO_BANK_ACCOUNT = TextEntry.argument(LCApi.MODID,"team.no_bank_account");

    public static final DynamicCommandExceptionType EXCEPTION_MISSING_TEAM = new DynamicCommandExceptionType(MISSING_TEAM::get);
    public static final DynamicCommandExceptionType EXCEPTION_NO_ACCOUNT = new DynamicCommandExceptionType(NO_BANK_ACCOUNT::get);

    private final boolean requireAccount;
    private LCTeamArgument(boolean requireAccount) { this.requireAccount = requireAccount; }

    public static LCTeam getTeam(CommandContext<?> context,String name) {
        return context.getArgument(name,LCTeam.class);
    }

    @Override
    public LCTeam parse(StringReader reader) throws CommandSyntaxException {
        final int start = reader.getCursor();
        long teamID = reader.readLong();
        LCTeam team = LCApi.getTeamAPI().getTeam(ISidedContext.LOGICAL_SERVER,teamID);
        if(team != null) {
            if(this.requireAccount && !team.hasBankAccount()) {
                reader.setCursor(start);
                throw EXCEPTION_NO_ACCOUNT.createWithContext(reader,teamID);
            }
            return team;
        }
        reader.setCursor(start);
        throw EXCEPTION_MISSING_TEAM.createWithContext(reader,teamID);
    }

    public static LCTeamArgument anyTeam() { return new LCTeamArgument(false); }
    public static LCTeamArgument teamWithBankAccount() { return new LCTeamArgument(true); }

    @Override
    public Collection<String> getExamples() { return EXAMPLES; }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context,SuggestionsBuilder builder) {
        List<String> ids = new ArrayList<>();
        TeamDataCache data = TeamDataCache.TYPE.getUnknown();
        for(LCTeam team : data.getAllTeams())
            builder.suggest(String.valueOf(team.getID()));
        return builder.buildFuture();
    }

    public static class Info implements ArgumentTypeInfo<LCTeamArgument,Info.Template> {

        @Override
        public void serializeToNetwork(Info.Template template, FriendlyByteBuf out) {
            out.writeBoolean(template.requireAccount);
        }

        @Override
        public Info.Template deserializeFromNetwork(FriendlyByteBuf in) {
            return new Info.Template(in.readBoolean());
        }

        @Override
        public void serializeToJson(Info.Template template,JsonObject out) {
            out.addProperty("requireAccount",template.requireAccount);
        }

        @Override
        public Template unpack(LCTeamArgument argument) {
            return new Template(argument.requireAccount);
        }

        public class Template implements ArgumentTypeInfo.Template<LCTeamArgument> {
            private final boolean requireAccount;
            private Template(boolean requireAccount) { this.requireAccount = requireAccount; }
            @Override
            public LCTeamArgument instantiate(CommandBuildContext context) { return new LCTeamArgument(this.requireAccount); }
            @Override
            public ArgumentTypeInfo<LCTeamArgument,?> type() { return Info.this; }
        }
    }

}