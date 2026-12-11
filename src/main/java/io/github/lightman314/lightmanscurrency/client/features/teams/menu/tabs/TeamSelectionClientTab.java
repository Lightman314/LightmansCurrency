package io.github.lightman314.lightmanscurrency.client.features.teams.menu.tabs;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.TextButton;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.text.TextBoxWrapper;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.SpriteIcon;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeam;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamManagerClientTab;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamManagerScreen;
import io.github.lightman314.lightmanscurrency.client.features.teams.widgets.TeamSelectionWidget;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerTab;
import io.github.lightman314.lightmanscurrency.features.teams.menu.tabs.TeamSelectionTab;
import net.minecraft.network.chat.Component;

import java.util.List;

public class TeamSelectionClientTab extends TeamManagerClientTab<TeamSelectionTab> {

    public static final TabBuilder<TeamManagerMenu,TeamSelectionTab, TeamManagerTab,TeamManagerScreen> BUILDER = TeamSelectionClientTab::new;

    protected TeamSelectionClientTab(TeamSelectionTab commonTab, TeamManagerScreen screen) {
        super(commonTab, screen);
    }

    @Override
    public IconData getIcon() { return SpriteIcon.of(LCApi.id("icon/counting")); }

    @Override
    public Component getName() { return TeamSelectionTab.TOOLTIP.get(); }

    private TeamSelectionWidget teamSelection = null;
    private TextBoxWrapper<String> nameInput = null;

    @Override
    protected void initialize(ScreenArea area,FancyPacketMap message) {

        this.teamSelection = this.addChild(TeamSelectionWidget.builder()
                .atPos(area.pos.offset(20,20))
                .ofWidth(area.width - 40)
                .withRows(5)
                .withTeams(this::getTeams)
                .withSelected(this.getMenu()::getSelectedTeam)
                .withHandler(this::selectTeam)
                .withOldWidget(this.teamSelection)
                .build());

        this.nameInput = this.addChild(TextBoxWrapper.stringBuilder()
                .atPos(area.pos.offset(20,140))
                .ofWidth(area.width - 40)
                .withOldWidget(this.nameInput)
                .withMaxLength(32)
                .withOldValue()
                .build());

        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(120,165))
                .ofWidth(60)
                .withText(TeamSelectionTab.BUTTON_TEAM_CREATE)
                .onPress(this::createTeam)
                .active(this::canCreateTeam)
                .build());

    }

    private List<LCTeam> getTeams() {
        return LCApi.getTeamAPI().getAllTeamsForPlayer(this.getPlayer());
    }

    @Override
    public void extractBackground(FancyGuiExtractor gui, ScreenArea area) {
        //Title
        gui.text(TeamSelectionTab.TOOLTIP.get(),6,8,0xFF404040,false);
        //Create Team
        gui.text(TeamSelectionTab.GUI_TEAM_CREATE.get(),20,130,0xFF404040,false);
    }

    private void selectTeam(LCTeam team) {
        if(team != null)
            this.getCommonTab().selectTeam(team.getID());
    }

    private boolean canCreateTeam() { return this.nameInput != null && !this.nameInput.getString().isBlank(); }

    private void createTeam() {
        if(this.nameInput != null) {
            this.getCommonTab().createTeam(this.nameInput.getString());
            this.nameInput.setStringValue("");
        }
    }

}
