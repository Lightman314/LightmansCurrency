package io.github.lightman314.lightmanscurrency.features.teams.menu.tabs;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.ownership.MemberLevel;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamSettingsTab;
import net.minecraft.resources.Identifier;

public class TeamMemberEditTab extends TeamSettingsTab {

    public static final Identifier KEY = LCApi.id("member_modification");

    public static final TextEntry TOOLTIP = TextEntry.tooltip(LCApi.MODID,"team.management.members");
    public static final TextEntry TOOLTIP_PROMOTE = TextEntry.tooltip(LCApi.MODID,"team.management.members.promote");
    public static final TextEntry TOOLTIP_DEMOTE = TextEntry.tooltip(LCApi.MODID,"team.management.members.demote");
    public static final TextEntry TOOLTIP_REMOVE = TextEntry.tooltip(LCApi.MODID,"team.management.members.remove");

    public TeamMemberEditTab(TeamManagerMenu menu) { super(menu); }

    @Override
    protected MemberLevel requiredLevel() { return MemberLevel.MEMBERS; }
    @Override
    public Identifier getClientTabKey() { return KEY; }

    public void promotePlayer(PlayerReference player) {
        if(player == null)
            return;
        this.teamAction(team -> {
            team.promotePlayer(this.getPlayer(),player);
            if(this.isClient())
                this.send(FancyPacketMap.map().setPlayer("promote",player));
        });
    }

    public void demotePlayer(PlayerReference player) {
        if(player == null)
            return;
        this.teamAction(team -> {
            team.demotePlayer(this.getPlayer(),player);
            if(this.isClient())
                this.send(FancyPacketMap.map().setPlayer("demote",player));
        });
    }

    @Override
    public void handleMessage(FancyPacketMap message) {
        if(message.contains("promote"))
            this.promotePlayer(message.getPlayer("promote"));
        if(message.contains("demote"))
            this.demotePlayer(message.getPlayer("demote"));
    }

}