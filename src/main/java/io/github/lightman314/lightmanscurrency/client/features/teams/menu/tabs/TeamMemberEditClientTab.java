package io.github.lightman314.lightmanscurrency.client.features.teams.menu.tabs;

import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.player.PlayerAction;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.player.PlayerEntry;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.player.PlayerListWidget;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.icon.CommonIcons;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.ownership.MemberLevel;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeam;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamManagerScreen;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamSettingsClientTab;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerTab;
import io.github.lightman314.lightmanscurrency.features.teams.menu.tabs.TeamMemberEditTab;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

import java.util.ArrayList;
import java.util.List;

public class TeamMemberEditClientTab extends TeamSettingsClientTab<TeamMemberEditTab> {

    public static final TabBuilder<TeamManagerMenu,TeamMemberEditTab,TeamManagerTab,TeamManagerScreen> BUILDER = TeamMemberEditClientTab::new;

    protected TeamMemberEditClientTab(TeamMemberEditTab commonTab,TeamManagerScreen screen) {
        super(commonTab,screen);
    }

    @Override
    public IconData getIcon() { return CommonIcons.ALEX_HEAD; }
    @Override
    public Component getName() { return TeamMemberEditTab.TOOLTIP.get(); }

    private PlayerListWidget playerList = null;

    @Override
    protected void initialize(ScreenArea area, FancyPacketMap message) {
        this.playerList = this.addChild(PlayerListWidget.builder()
                .atPos(area.pos.offset(20,9))
                .ofWidth(area.width - 40)
                .withRows(7)
                .addPlayer(this.getCommonTab()::promotePlayer)
                .canAddPlayer(this::canPromote)
                .action(PlayerAction.builder()
                        .action(this.getCommonTab()::demotePlayer)
                        .tooltip(this::getDemoteText)
                        .permission(this::canDemote)
                        .icon(this::getDemoteIcon)
                        .build())
                .action(PlayerAction.builder()
                        .tooltip(TeamMemberEditTab.TOOLTIP_PROMOTE)
                        .permission(this::canPromote)
                        .icon(CommonIcons.PLUS)
                        .action(this.getCommonTab()::promotePlayer)
                        .build())
                .entryList(this::getMemberList)
                .withOldWidget(this.playerList)
                .build());
    }

    @Override
    public void extractBackground(FancyGuiExtractor gui, ScreenArea area) { }

    private List<PlayerEntry> getMemberList() {
        List<PlayerEntry> list = new ArrayList<>();
        LCTeam team = this.getSelectedTeam();
        if(team != null) {
            for(MemberLevel level : MemberLevel.HIGH_TO_LOW) {
                int color = this.getMemberColor(level);
                for(PlayerReference member : team.getMembersOfExactLevel(level))
                    list.add(new PlayerEntry(member,color));
            }
        }
        return list;
    }

    private int getMemberColor(MemberLevel level) {
        if(level.isOwner())
            return ARGB.opaque(ChatFormatting.GREEN.getColor());
        if(level.isAdmin())
            return ARGB.opaque(ChatFormatting.DARK_GREEN.getColor());
        return -1;
    }

    private boolean canAdd(PlayerReference player) {
        LCTeam team = this.getSelectedTeam();
        if(team == null)
            return false;
        //If they're already a member, or this is not an admin we cannot add them
        return !team.isMember(player) && team.isAdmin(this.getPlayer());
    }

    private boolean canPromote(PlayerReference player) {
        LCTeam team = this.getSelectedTeam();
        if(team == null)
            return false;
        MemberLevel level = team.getPlayerLevel(player);
        if(level.isAdmin())
            return false;
        //If they're not a member, only require an admin to promote
        if(level.isNone() && team.isAdmin(this.getPlayer()))
            return true;
        //If they're already a member, only the owner can promote to admin
        return team.isOwner(this.getPlayer());
    }

    private boolean canDemote(PlayerReference player) {
        LCTeam team = this.getSelectedTeam();
        if(team == null)
            return false;
        MemberLevel level = team.getPlayerLevel(player);
        if(level.isNone()) //Cannot get lower than "not a member". Why are we even here?
            return false;
        //You can always demote yourself (unless you're the owner, then you need to assign a new owner first)
        if(player.is(this.getPlayer()) && !level.isOwner())
            return true;
        //You can demote anyone of a lower level than yourself
        MemberLevel myLevel = team.getPlayerLevel(this.getPlayer());
        return myLevel.isGreaterThan(level);
    }

    private Component getDemoteText(PlayerReference player) {
        LCTeam team = this.getSelectedTeam();
        return team == null || !team.isAdmin(player) ? TeamMemberEditTab.TOOLTIP_REMOVE.get() : TeamMemberEditTab.TOOLTIP_DEMOTE.get();
    }

    private IconData getDemoteIcon(PlayerReference player) {
        LCTeam team = this.getSelectedTeam();
        return team == null || !team.isAdmin(player) ? CommonIcons.X : CommonIcons.MINUS;
    }

}
