package io.github.lightman314.lightmanscurrency.features.teams.ownership;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.ownership.listing.PotentialOwner;
import io.github.lightman314.lightmanscurrency.api.ownership.listing.PotentialOwnerProvider;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeam;
import net.minecraft.world.entity.player.Player;

import java.util.function.Consumer;

public class TeamOwnerProvider implements PotentialOwnerProvider {

    private TeamOwnerProvider() {}
    public static final PotentialOwnerProvider INSTANCE = new TeamOwnerProvider();

    @Override
    public void collectPotentialOwners(Player player,ISidedContext context,Consumer<PotentialOwner> builder) {
        for(LCTeam team : LCApi.getTeamAPI().getAllTeamsForPlayer(player))
            builder.accept(new PotentialTeamOwner(team,player));
    }
}
