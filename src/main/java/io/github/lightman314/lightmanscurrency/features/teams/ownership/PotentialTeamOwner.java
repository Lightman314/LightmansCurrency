package io.github.lightman314.lightmanscurrency.features.teams.ownership;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.ownership.listing.PotentialOwner;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeam;
import io.github.lightman314.lightmanscurrency.api.teams.data.TeamOwner;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.List;

public class PotentialTeamOwner extends PotentialOwner {

    public static int getPriority(LCTeam team,Player player) {
        //Teams they own directly at the top
        if(team.isOwner(player))
            return 10;
        //Teams they're admins of below those
        if(team.isAdmin(player))
            return 5;
        //Only a member? Default priority.
        return 0;
    }

    private final long teamID;
    public PotentialTeamOwner(LCTeam team,Player player) {
        super(team.asOwner(),getPriority(team,player));
        this.teamID = team.getID();
    }

    @Nullable
    private LCTeam getTeam() { return LCApi.getTeamAPI().getTeam(this,this.teamID); }

    @Override
    public IconData getIcon() {
        LCTeam team = this.getTeam();
        return team == null ? IconData.empty() : team.getIcon();
    }

    @Override
    public void appendTooltip(List<Component> tooltip) {
        LCTeam team = this.getTeam();
        if(team != null)
            tooltip.addAll(TeamOwner.TOOLTIP_OWNER_TEAM.get(team.getName(),team.getMemberCount()));
    }

}
