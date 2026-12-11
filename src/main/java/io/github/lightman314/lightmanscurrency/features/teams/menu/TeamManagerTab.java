package io.github.lightman314.lightmanscurrency.features.teams.menu;

import io.github.lightman314.lightmanscurrency.api.world.menu.tabbed.MenuTab;
import io.github.lightman314.lightmanscurrency.features.teams.LCTeamImpl;
import org.jetbrains.annotations.ApiStatus;

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Supplier;

public abstract class TeamManagerTab extends MenuTab<TeamManagerMenu> {

    public TeamManagerTab(TeamManagerMenu menu) { super(menu); }

    private Supplier<LCTeamImpl> teamGetter = () -> this.getMenu().getSelectedTeam();
    @ApiStatus.Internal
    public void setTeamGetter(Supplier<LCTeamImpl> teamGetter) { this.teamGetter = teamGetter; }

    @Nullable
    public final LCTeamImpl getSelectedTeam() { return this.teamGetter.get(); }
    public final void teamAction(Consumer<LCTeamImpl> action) {
        LCTeamImpl team = this.getSelectedTeam();
        if(team != null)
            action.accept(team);
    }

}