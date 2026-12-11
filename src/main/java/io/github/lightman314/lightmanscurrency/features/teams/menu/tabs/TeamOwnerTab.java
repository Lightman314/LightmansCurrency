package io.github.lightman314.lightmanscurrency.features.teams.menu.tabs;

import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.ownership.MemberLevel;
import io.github.lightman314.lightmanscurrency.api.text.MultiLineTextEntry;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.features.teams.TeamDataCache;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamSettingsTab;
import net.minecraft.resources.Identifier;

public class TeamOwnerTab extends TeamSettingsTab {

    public static final Identifier KEY = LCApi.id("owner");

    public static final TextEntry TOOLTIP = TextEntry.tooltip(LCApi.MODID,"team.management.owner");

    public static final TextEntry TOOLTIP_SET_OWNER = TextEntry.tooltip(LCApi.MODID,"team.management.owner.set");
    public static final TextEntry BUTTON_DISBAND = TextEntry.button(LCApi.MODID,"team.management.owner.disband");
    public static final TextEntry GUI_DISBAND = TextEntry.gui(LCApi.MODID,"team.management.owner.disband");
    public static final MultiLineTextEntry TOOLTIP_DISBAND = MultiLineTextEntry.tooltip(LCApi.MODID,"team.management.owner.disband");
    public static final TextEntry GUI_ID = TextEntry.gui(LCApi.MODID,"team.management.owner.id");

    public TeamOwnerTab(TeamManagerMenu menu) { super(menu); }

    @Override
    protected MemberLevel requiredLevel() { return MemberLevel.OWNER; }
    @Override
    public Identifier getClientTabKey() { return KEY; }

    public void setOwner(PlayerReference owner) {
        if(owner == null)
            return;
        this.teamAction(team -> {
            team.changeOwner(this.getPlayer(),owner);
            if(this.isClient())
                this.send(FancyPacketMap.map().setPlayer("setOwner",owner));
            //Switch back to the first tab that isn't the selection tab if we can no longer access the ownership tab
            if(this.isServer() && !this.canOpen(team))
                this.getMenu().changeTab(1);
        });
    }

    public void disbandTeam() {
        if(this.isClient())
            this.send(FancyPacketMap.flag("disband"));
        else {
            this.teamAction(team -> {
                if(team.isOwner(this.getPlayer())) {
                    TeamDataCache data = TeamDataCache.TYPE.get(this);
                    if(data != null) {
                        data.disbandTeam(team);
                        //Deselect the team, and switch back to the team selection tab
                        this.getMenu().setSelectedTeam(-1);
                        this.getMenu().changeTab(0);
                    }
                }
                else
                    LightmansCurrency.LogDebug("Attempted to disband team " + team.getID() + ", but " + this.getPlayer().getGameProfile().name() + " is not the owner!");
            });
        }
    }

    @Override
    public void handleMessage(FancyPacketMap message) {
        if(message.contains("setOwner"))
            this.setOwner(message.getPlayer("setOwner"));
        if(message.contains("disband"))
            this.disbandTeam();
    }
}
