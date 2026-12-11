package io.github.lightman314.lightmanscurrency.features.api_impl;

import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.ownership.MemberLevel;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeam;
import io.github.lightman314.lightmanscurrency.api.teams.TeamAPI;
import io.github.lightman314.lightmanscurrency.features.teams.TeamDataCache;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class TeamAPIImpl implements TeamAPI {

    public static final TeamAPIImpl INSTANCE = new TeamAPIImpl();

    private TeamAPIImpl() {}

    @Override
    @Nullable
    public LCTeam getTeam(ISidedContext context, long teamID) {
        TeamDataCache data = TeamDataCache.TYPE.get(context);
        if(data == null)
            return null;
        return data.getTeam(teamID);
    }

    @Override
    public List<LCTeam> getAllTeams(ISidedContext context) {
        TeamDataCache data = TeamDataCache.TYPE.get(context);
        if(data == null)
            return new ArrayList<>();
        return new ArrayList<>(data.getAllTeams());
    }

    @Override
    public List<LCTeam> getAllTeamsForPlayer(Player player) {
        List<LCTeam> allTeams = this.getAllTeams(ISidedContext.wrap(player));
        return allTeams.stream().filter(t -> t.isMember(player)).toList();
    }

    @Nullable
    @Override
    public LCTeam createTeam(Player owner, String name) {
        TeamDataCache data = TeamDataCache.TYPE.get(ISidedContext.wrap(owner));
        if(data == null || data.isClient())
            return null;
        return data.createTeam(owner,name);
    }

    @Override
    public Comparator<LCTeam> SorterForPlayer(Player player) { return new TeamSorter(player); }

    private record TeamSorter(Player player) implements Comparator<LCTeam> {
        @Override
        public int compare(LCTeam o1,LCTeam o2) {
            MemberLevel l1 = o1.getPlayerLevel(this.player);
            MemberLevel l2 = o2.getPlayerLevel(this.player);
            int accessSort = Integer.compare(l2.ordinal(),l1.ordinal());
            if(accessSort != 0)
                return accessSort;
            return o1.getName().compareToIgnoreCase(o2.getName());
        }
    }

}