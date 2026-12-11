package io.github.lightman314.lightmanscurrency.client.features.teams.menu;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.screen.menu.tabbed.TabbedMenuScreen;
import io.github.lightman314.lightmanscurrency.api.client.gui.sprites.LCSprites;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.positioner.IWidgetPositioner;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.positioner.WidgetFacing;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.positioner.WidgetPositioner;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenPosition;
import io.github.lightman314.lightmanscurrency.features.teams.LCTeamImpl;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerTab;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import javax.annotation.Nullable;

public class TeamManagerScreen extends TabbedMenuScreen<TeamManagerMenu,TeamManagerTab,TeamManagerClientTab<?>> {

    public static final Identifier GUI_TEXTURE = LCApi.id("textures/gui/teammanager.png");

    public TeamManagerScreen(TeamManagerMenu menu,Inventory inventory) { super(menu,inventory,200,200); }

    @Nullable
    private LCTeamImpl selectedTeamCache = null;
    public LCTeamImpl getSelectedTeam() { return this.selectedTeamCache; }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics,int xm,int ym) { }

    @Override
    protected void renderTick(ScreenPosition mousePos) {
        //Cache the results so that we don't need to collect the team multiple times per frame
        this.selectedTeamCache = this.getMenu().getSelectedTeam();
    }

    @Override
    protected IWidgetPositioner createTabPositioner() { return WidgetPositioner.allEdgesClockwise(this,20,WidgetFacing.TOP); }

    @Override
    protected void extractBackground(FancyGuiExtractor gui, ScreenArea area) {
        gui.blitSprite(LCSprites.SQUARE_BACKGROUND,area);
        super.extractBackground(gui,area);
    }

}