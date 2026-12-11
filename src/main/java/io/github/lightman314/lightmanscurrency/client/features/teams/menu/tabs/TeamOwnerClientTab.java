package io.github.lightman314.lightmanscurrency.client.features.teams.menu.tabs;

import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.TextButton;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.interfaces.TooltipSource;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.player.PlayerListWidget;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.ItemIcon;
import io.github.lightman314.lightmanscurrency.api.ownership.Owner;
import io.github.lightman314.lightmanscurrency.api.text.LCText;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamManagerScreen;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamSettingsClientTab;
import io.github.lightman314.lightmanscurrency.features.teams.LCTeamImpl;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerTab;
import io.github.lightman314.lightmanscurrency.features.teams.menu.tabs.TeamOwnerTab;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

import java.util.List;

public class TeamOwnerClientTab extends TeamSettingsClientTab<TeamOwnerTab> {

    public static final TabBuilder<TeamManagerMenu,TeamOwnerTab,TeamManagerTab,TeamManagerScreen> BUILDER = TeamOwnerClientTab::new;

    protected TeamOwnerClientTab(TeamOwnerTab commonTab,TeamManagerScreen screen) {
        super(commonTab, screen);
    }

    @Override
    public IconData getIcon() { return ItemIcon.of(Items.PLAYER_HEAD); }

    @Override
    public Component getName() { return TeamOwnerTab.TOOLTIP; }

    private PlayerListWidget ownerEditWidget = null;
    private boolean disbandConfirmation = false;

    @Override
    protected void initialize(ScreenArea area, FancyPacketMap message) {

        this.ownerEditWidget = this.addChild(PlayerListWidget.builder()
                .atPos(area.pos.offset(20,30))
                .ofWidth(area.width - 40)
                .withRows(1)
                .addPlayer(this.getCommonTab()::setOwner)
                .canAddPlayer(this::canSetOwner)
                .addPlayerTooltip(this::getSetOwnerTooltip)
                .playerList(this::getOwner)
                .withOldWidget(this.ownerEditWidget)
                .build());

        //Disband Buttons
        TooltipSource disbandWarning = TooltipSource.simple(TeamOwnerTab.TOOLTIP_DISBAND)
                .withAutoWrap(ChatFormatting.YELLOW,ChatFormatting.BOLD);
        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(20,110))
                .ofWidth(area.width - 40)
                .withText(TeamOwnerTab.BUTTON_DISBAND)
                .tooltip(disbandWarning)
                .onPress(this::attemptToDisband)
                .build());
        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(20,150))
                .ofWidth(area.halfWidth() - 25)
                .withText(LCText.GUI_YES)
                .tooltip(disbandWarning)
                .onPress(this.getCommonTab()::disbandTeam)
                .visible(this::requestingDisbandConfirmation)
                .build());
        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(area.halfWidth() + 5,150))
                .ofWidth(area.halfWidth() - 25)
                .withText(LCText.GUI_NO)
                .onPress(this::attemptToDisband)
                .visible(this::requestingDisbandConfirmation)
                .build());

    }

    @Override
    protected void afterTabClosed() {
        //Reset disband status after closing the tab
        this.disbandConfirmation = false;
    }

    @Override
    public void extractBackground(FancyGuiExtractor gui, ScreenArea area) {

        LCTeamImpl team = this.getSelectedTeam();
        if(team == null)
            return;

        //Current Owner Label
        gui.textWithScrollingOverflow(Owner.GUI_CURRENT_OWNER.get(team.getOwner().getName(this)),20,20,area.width - 40,0xFF404040,false);
        //Disband Confirmation
        if(this.disbandConfirmation)
            gui.centeredText(TeamOwnerTab.GUI_DISBAND,area.halfWidth(),135,0xFF404040,false);
        //Team ID
        gui.centeredText(TeamOwnerTab.GUI_ID.get(team.getID()),area.halfWidth(),184,0xFF404040,false);

    }

    private List<PlayerReference> getOwner() {
        LCTeamImpl team = this.getSelectedTeam();
        return team == null ? List.of() : List.of(team.getOwner());
    }

    private boolean canSetOwner(PlayerReference player) {
        LCTeamImpl team = this.getSelectedTeam();
        return team != null && !team.isOwner(player);
    }

    private Component getSetOwnerTooltip(PlayerReference player) { return TeamOwnerTab.TOOLTIP_SET_OWNER.get(player.getName(this)); }

    private boolean requestingDisbandConfirmation() { return this.disbandConfirmation; }

    private void attemptToDisband() { this.disbandConfirmation = !this.disbandConfirmation; }

}