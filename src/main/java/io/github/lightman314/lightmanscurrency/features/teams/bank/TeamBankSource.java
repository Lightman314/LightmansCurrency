package io.github.lightman314.lightmanscurrency.features.teams.bank;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.BankArgumentRegistration;
import io.github.lightman314.lightmanscurrency.api.bank_account.command.arguments.SingleArgument;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.bank_account.source.BankAccountSource;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeam;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeamArgument;

import java.util.List;
import java.util.Objects;

public class TeamBankSource extends BankAccountSource {

    public static final TeamBankSource INSTANCE = new TeamBankSource();

    private TeamBankSource() {}

    @Override
    public List<BankReference> collectAllReferences(ISidedContext context) {
        return LCApi.getTeamAPI().getAllTeams(context).stream().map(LCTeam::getBankReference).filter(Objects::nonNull).toList();
    }

    @Override
    public void registerAccountArgument(BankArgumentRegistration registration) {
        registration.registerSingleAndMulti(LCApi.id("team"),new SingleArgument<>(
                LCTeamArgument.teamWithBankAccount(),
                "teamID",
                c -> LCTeamArgument.getTeam(c,"teamID").getBankReference()
        ));
        registration.registerWildcard(LCApi.id("all_teams"),this);
    }
}