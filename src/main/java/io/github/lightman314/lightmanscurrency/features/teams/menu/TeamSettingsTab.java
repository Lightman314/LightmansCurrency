package io.github.lightman314.lightmanscurrency.features.teams.menu;

import io.github.lightman314.lightmanscurrency.api.ownership.MemberLevel;
import io.github.lightman314.lightmanscurrency.features.teams.LCTeamImpl;

import javax.annotation.Nullable;

public abstract class TeamSettingsTab extends TeamManagerTab{

    public TeamSettingsTab(TeamManagerMenu menu) { super(menu); }
    protected abstract MemberLevel requiredLevel();
    @Override
    public final boolean canOpen() { return this.canOpen(this.getSelectedTeam()); }
    public boolean canOpen(@Nullable LCTeamImpl selectedTeam) { return selectedTeam != null && selectedTeam.getPlayerLevel(this.getPlayer()).is(this.requiredLevel()); }

}