package io.github.lightman314.lightmanscurrency.api.teams;

import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

public interface TeamAPI {

    @Nullable
    LCTeam getTeam(ISidedContext context, long teamID);

    List<LCTeam> getAllTeams(ISidedContext context);

    List<LCTeam> getAllTeamsForPlayer(Player player);

    @Nullable
    LCTeam createTeam(Player owner, String name);
    Comparator<LCTeam> SorterForPlayer(Player player);

}