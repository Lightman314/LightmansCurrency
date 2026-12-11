package io.github.lightman314.lightmanscurrency.client.features.teams.menu;

import io.github.lightman314.lightmanscurrency.api.client.gui.screen.menu.tabbed.ClientMenuTab;
import io.github.lightman314.lightmanscurrency.features.teams.LCTeamImpl;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerTab;

import javax.annotation.Nullable;

public abstract class TeamManagerClientTab<T extends TeamManagerTab> extends ClientMenuTab<TeamManagerMenu,T,TeamManagerTab,TeamManagerScreen> {

    protected TeamManagerClientTab(T commonTab,TeamManagerScreen screen) {
        super(commonTab, screen);
        this.getCommonTab().setTeamGetter(screen::getSelectedTeam);
    }

    @Nullable
    protected LCTeamImpl getSelectedTeam() { return this.getScreen().getSelectedTeam(); }

}