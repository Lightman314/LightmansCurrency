package io.github.lightman314.lightmanscurrency.api.bank_account.source.builtin;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.BankAccountDataCollector;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.BankArgumentRegistration;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.arguments.SingleArgument;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.builtin.PlayerBankReference;
import io.github.lightman314.lightmanscurrency.api.bank_account.source.BankAccountSource;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.features.api_impl.data.PlayerBankDataCache;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.world.entity.player.Player;

import java.util.*;

public final class PlayerBankSource extends BankAccountSource {

    public static final PlayerBankSource INSTANCE = new PlayerBankSource();

    public static final TextEntry ERROR_INVALID_PLAYER_INPUT_TYPE = TextEntry.argument(LCApi.MODID,"player.invalid_input");
    public static final DynamicCommandExceptionType INVALID_PLAYER_INPUT_TYPE = new DynamicCommandExceptionType(ERROR_INVALID_PLAYER_INPUT_TYPE::get);

    private PlayerBankSource() {}

    @Override
    public List<BankReference> collectAllReferences(ISidedContext context) {
        PlayerBankDataCache data = PlayerBankDataCache.TYPE.get(context);
        if(data == null)
            return List.of();
        return data.getPlayerBankAccounts();
    }

    @Override
    public void registerAccountArgument(BankArgumentRegistration registration) {
        BankAccountDataCollector<BankReference> offlineGetter = PlayerBankSource::getOfflineAccount;
        registration.registerSingle(LCApi.id("player"),
                new SingleArgument<>(EntityArgument.player(),"player", c -> PlayerBankReference.of(EntityArgument.getPlayer(c,"player")))
                        .withPrefix("online").and(
                new SingleArgument<>(StringArgumentType.word(),"nameOrID",offlineGetter)
                        .withPrefix("offline")
        ));
        registration.registerMulti(LCApi.id("players"),
                new SingleArgument<>(EntityArgument.players(),"players",PlayerBankSource::getPlayerAccounts)
                        .withPrefix("online").and(
                new SingleArgument<>(StringArgumentType.word(),"nameOrID",offlineGetter.asCollection())
                        .withPrefix("offline")
        ));
        registration.registerWildcard(LCApi.id("all_players"),this);
        //Register "all" account wildcard here
        registration.registerWildcard(LCApi.id("all"),() -> LCApi.getBankAPI().getAllBankReferences(ISidedContext.LOGICAL_SERVER));
    }

    private static BankReference getOfflineAccount(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String input = StringArgumentType.getString(context,"nameOrID");
        try {
            return PlayerBankReference.of(UUID.fromString(input));
        } catch (IllegalArgumentException e) {
            PlayerReference pr = PlayerReference.of(ISidedContext.LOGICAL_SERVER,input);
            if(pr == null)
                throw INVALID_PLAYER_INPUT_TYPE.create(input);
            return PlayerBankReference.of(pr).setSidedContext(ISidedContext.LOGICAL_SERVER);
        }
    }

    private static Collection<BankReference> getPlayerAccounts(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        List<BankReference> results = new ArrayList<>();
        for(Player player : EntityArgument.getPlayers(context,"players"))
            results.add(PlayerBankReference.of(player));
        return results;
    }

}