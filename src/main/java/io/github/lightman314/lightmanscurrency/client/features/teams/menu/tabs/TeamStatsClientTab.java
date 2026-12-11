package io.github.lightman314.lightmanscurrency.client.features.teams.menu.tabs;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.StatDisplayWidget;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.TextButton;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.VerticalScrollBar;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.SpriteIcon;
import io.github.lightman314.lightmanscurrency.api.stats.interfaces.StatHolder;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamManagerScreen;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamSettingsClientTab;
import io.github.lightman314.lightmanscurrency.features.teams.LCTeamImpl;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerTab;
import io.github.lightman314.lightmanscurrency.features.teams.menu.tabs.TeamStatsTab;
import net.minecraft.network.chat.Component;

public class TeamStatsClientTab extends TeamSettingsClientTab<TeamStatsTab> {

    public static final TabBuilder<TeamManagerMenu,TeamStatsTab,TeamManagerTab,TeamManagerScreen> BUILDER = TeamStatsClientTab::new;

    protected TeamStatsClientTab(TeamStatsTab commonTab,TeamManagerScreen screen) {
        super(commonTab, screen);
    }

    @Override
    public IconData getIcon() { return SpriteIcon.of(LCApi.id("icon/price_fluctuation")); }

    @Override
    public Component getName() { return TeamStatsTab.TOOLTIP; }

    private StatDisplayWidget statDisplay = null;

    @Override
    protected void initialize(ScreenArea area, FancyPacketMap message) {

        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(20,10))
                .ofWidth(area.width - 40)
                .withText(StatHolder.BUTTON_CLEAR_STATS)
                .onPress((b,e) -> this.getCommonTab().clearStats(e.hasShiftDown()))
                .active(this::isAdmin)
                .build());

        this.statDisplay = this.addChild(StatDisplayWidget.builder()
                .atPos(area.pos.offset(20,37))
                .ofSize(area.width - 40,area.height - 50)
                .forStats(this::getSelectedTeam)
                .withOldWidget(this.statDisplay)
                .build());
        this.addChild(VerticalScrollBar.builder(this.statDisplay)
                .rightOf(this.statDisplay)
                .build());


    }

    @Override
    public void extractBackground(FancyGuiExtractor gui, ScreenArea area) { }

    private boolean isAdmin() {
        LCTeamImpl team = this.getSelectedTeam();
        return team != null && team.isAdmin(this.getPlayer());
    }

}