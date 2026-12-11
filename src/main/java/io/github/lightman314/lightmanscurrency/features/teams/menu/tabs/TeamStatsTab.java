package io.github.lightman314.lightmanscurrency.features.teams.menu.tabs;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.ownership.MemberLevel;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamSettingsTab;
import net.minecraft.resources.Identifier;

public class TeamStatsTab extends TeamSettingsTab {

    public static final Identifier KEY = LCApi.id("stats");

    public static final TextEntry TOOLTIP = TextEntry.tooltip(LCApi.MODID,"team.management.stats");

    public TeamStatsTab(TeamManagerMenu menu) { super(menu); }

    @Override
    protected MemberLevel requiredLevel() { return MemberLevel.MEMBERS; }
    @Override
    public Identifier getClientTabKey() { return KEY; }

    public void clearStats(boolean fullClear) {
        this.teamAction(team -> {
            if(team.isAdmin(this.getPlayer()))
                team.clearStats(fullClear);
            if(this.isClient())
                this.send(FancyPacketMap.map().setBoolean("clearStats",fullClear));
        });
    }

    @Override
    public void handleMessage(FancyPacketMap message) {
        if(message.contains("clearStats"))
            this.clearStats(message.getBoolean("clearStats"));
    }

}