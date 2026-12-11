package io.github.lightman314.lightmanscurrency.features.teams.menu.tabs;

import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.debug.DebugHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeam;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerTab;
import net.minecraft.resources.Identifier;

public class TeamSelectionTab extends TeamManagerTab {

    public static final Identifier KEY = LCApi.id("team_selection");

    public static final TextEntry TOOLTIP = TextEntry.tooltip(LCApi.MODID,"team.management.selection");
    public static final TextEntry GUI_TEAM_SELECT = TextEntry.gui(LCApi.MODID,"team.management.selection.manage");
    public static final TextEntry GUI_TEAM_CREATE = TextEntry.gui(LCApi.MODID,"team.management.selection.create");
    public static final TextEntry BUTTON_TEAM_CREATE = TextEntry.button(LCApi.MODID,"team.management.selection.create");

    public TeamSelectionTab(TeamManagerMenu menu) { super(menu); }
    @Override
    public Identifier getClientTabKey() { return KEY; }

    public void selectTeam(long teamID) {
        if(this.isClient()) {
            this.send(FancyPacketMap.map()
                    .setLong("selectTeam",teamID));
        }
        this.getMenu().setSelectedTeam(teamID);
    }

    public void createTeam(String teamName) {
        if(teamName.isBlank())
            return;
        if(this.isClient()) {
            this.send(FancyPacketMap.map()
                    .setString("createTeam",teamName));
        }
        else {
            LCTeam newTeam = LCApi.getTeamAPI().createTeam(this.getPlayer(),teamName);
            if(newTeam != null) {
                //Select the new team by default
                this.getMenu().setSelectedTeam(newTeam.getID());
                //Send a packet back to the client about the newly created team
                this.sendToClient(FancyPacketMap.map().setLong("createdTeam",newTeam.getID()));
            }
        }
    }

    @Override
    public void handleMessage(FancyPacketMap message) {
        if(message.contains("selectTeam"))
            this.selectTeam(message.getLong("selectTeam",-1));
        if(message.contains("createTeam"))
            this.createTeam(message.getString("createTeam"));
        if(message.contains("createdTeam"))
            this.getMenu().setSelectedTeam(message.getLong("createdTeam"));
    }

}
