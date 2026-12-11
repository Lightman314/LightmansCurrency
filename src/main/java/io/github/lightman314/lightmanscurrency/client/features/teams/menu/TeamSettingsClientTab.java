package io.github.lightman314.lightmanscurrency.client.features.teams.menu;

import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamSettingsTab;

public abstract class TeamSettingsClientTab<T extends TeamSettingsTab> extends TeamManagerClientTab<T> {

    protected TeamSettingsClientTab(T commonTab,TeamManagerScreen screen) {
        super(commonTab, screen);
    }

    @Override
    public boolean isVisible() { return this.getCommonTab().canOpen(); }
}
