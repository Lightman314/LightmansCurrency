package io.github.lightman314.lightmanscurrency.features.teams.menu;

import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.debug.DebugHelper;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.api.world.menu.tabbed.TabBuilder;
import io.github.lightman314.lightmanscurrency.api.world.menu.tabbed.TabbedMenu;
import io.github.lightman314.lightmanscurrency.core.LCMenuTypes;
import io.github.lightman314.lightmanscurrency.features.teams.LCTeamImpl;
import io.github.lightman314.lightmanscurrency.features.teams.TeamDataCache;
import io.github.lightman314.lightmanscurrency.features.teams.menu.tabs.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

import javax.annotation.Nullable;

public class TeamManagerMenu extends TabbedMenu<TeamManagerMenu,TeamManagerTab> {

    public static final TextEntry TOOLTIP_OPEN = TextEntry.tooltip(LCApi.MODID,"team.management.open");

    public TeamManagerMenu(int containerId,Player player) { this(LCMenuTypes.TEAM_MANAGER.get(),containerId,player); }
    protected TeamManagerMenu(@Nullable MenuType<?> menuType, int containerId, Player player) {
        super(menuType, containerId, player);
    }

    private long selectedTeam = -1;
    @Nullable
    public LCTeamImpl getSelectedTeam() {
        if(this.selectedTeam < 0)
            return null;
        TeamDataCache data = TeamDataCache.TYPE.get(this);
        return data == null ? null : data.getTeam(this.selectedTeam);
    }
    public void setSelectedTeam(long teamID) {
        this.selectedTeam = teamID;
        LightmansCurrency.LogDebug("Selected team " + teamID + " on the " + DebugHelper.sideName(this));
    }
    @Override
    protected void addInventorySlots(Inventory inventory) { }
    @Override
    protected void collectTabs(TabBuilder<TeamManagerMenu,TeamManagerTab> builder) {
        builder.addTab(new TeamSelectionTab(this));
        builder.addTab(new TeamMemberEditTab(this));
        //Display Settings
        builder.addTab(new TeamDisplayTab(this));
        builder.addTab(new TeamBankAccountTab(this));
        builder.addTab(new TeamStatsTab(this));

        builder.addTab(new TeamOwnerTab(this));
    }

    @Override
    public boolean stillValid(Player player) { return true; }

}
