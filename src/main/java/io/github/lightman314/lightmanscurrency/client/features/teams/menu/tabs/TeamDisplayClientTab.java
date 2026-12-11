package io.github.lightman314.lightmanscurrency.client.features.teams.menu.tabs;

import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.sprites.LCSprites;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.IconDefinitionWidget;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.SpriteButton;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.TextButton;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.text.TextBoxWrapper;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.CountOverlayIcon;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.ItemIcon;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamManagerScreen;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamSettingsClientTab;
import io.github.lightman314.lightmanscurrency.features.teams.LCTeamImpl;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerTab;
import io.github.lightman314.lightmanscurrency.features.teams.menu.tabs.TeamDisplayTab;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

public class TeamDisplayClientTab extends TeamSettingsClientTab<TeamDisplayTab> {

    public static final TabBuilder<TeamManagerMenu,TeamDisplayTab,TeamManagerTab,TeamManagerScreen> BUILDER = TeamDisplayClientTab::new;

    protected TeamDisplayClientTab(TeamDisplayTab commonTab, TeamManagerScreen screen) {
        super(commonTab, screen);
    }

    @Override
    public IconData getIcon() { return ItemIcon.of(Items.WRITABLE_BOOK); }

    @Override
    public Component getName() { return TeamDisplayTab.TOOLTIP.get(); }

    private TextBoxWrapper<String> nameInput = null;

    @Override
    protected void initialize(ScreenArea area, FancyPacketMap message) {

        LCTeamImpl team = this.getSelectedTeam();

        this.nameInput = this.addChild(TextBoxWrapper.stringBuilder()
                .atPos(area.pos.offset(20,18))
                .ofWidth(area.width - 40)
                .withMaxLength(32)
                .withStartingString(team == null ? "" : team.getName())
                .withOldWidget(this.nameInput)
                .withOldValue()
                .build());

        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(20,40))
                .ofWidth(area.width - 40)
                .withText(TeamDisplayTab.BUTTON_RENAME)
                .onPress(this::changeName)
                .active(this::canChangeName)
                .build());

        //Icon Input
        this.addChild(IconDefinitionWidget.builder()
                .atPos(area.pos.offset(area.halfWidth() - 9,73))
                .withIcon(this::getCustomIcon)
                .withHeldItem(this.getMenu())
                .withHandler(this.getCommonTab()::changeIcon)
                .build());

        //Icon Count Toggle
        this.addChild(SpriteButton.builder()
                .atPos(area.pos.offset(20,93))
                .withSprite(LCSprites.CHECKBOX.buildSprite(this::getIconShowsCount))
                .onPress(this::toggleIconShowsCount)
                .build());


    }

    @Override
    public void extractBackground(FancyGuiExtractor gui, ScreenArea area) {

        LCTeamImpl team = this.getSelectedTeam();
        if(team == null)
            return;

        //Name Label
        gui.textWithScrollingOverflow(TeamDisplayTab.GUI_NAME.get(team.getName()),20,8, area.width - 30,0xFF404040,false);

        //Icon Label
        gui.centeredText(TeamDisplayTab.GUI_ICON.get(),area.halfWidth(),62,0xFF404040,false);

        //Icon Shows Count Label
        gui.text(TeamDisplayTab.GUI_ICON_SHOWS_COUNT.get(),32,94,0xFF404040,false);

        //Inventory Label and slots
        gui.text(Component.translatable("container.inventory"),20, area.height - 94,0xFF404040,false);
        gui.blitSlots(this.getCommonTab().getInventorySlots());

    }

    private void changeName() {
        if(this.nameInput != null) {
            String newName = this.nameInput.getString();
            if(newName.isBlank())
                return;
            LCTeamImpl team = this.getSelectedTeam();
            if(team == null)
                return;
            if(!newName.equals(team.getName()))
                this.getCommonTab().changeName(newName);
        }
    }

    private boolean canChangeName() {
        LCTeamImpl team = this.getSelectedTeam();
        if(team != null && this.nameInput != null) {
            String newName = this.nameInput.getString();
            return !newName.isBlank() && !team.getName().equals(newName);
        }
        return false;
    }

    private IconData getCustomIcon() {
        LCTeamImpl team = this.getSelectedTeam();
        IconData icon = team == null ? null : team.getCustomIcon();
        if(icon == null)
            return IconData.empty();
        if(team.iconShowsMemberCount())
            icon = CountOverlayIcon.of(team.getMemberCount()).above(icon);
        return icon;
    }

    private boolean getIconShowsCount() {
        LCTeamImpl team = this.getSelectedTeam();
        return team != null && team.iconShowsMemberCount();
    }

    private void toggleIconShowsCount() {
        this.getCommonTab().setIconShowsCount(!this.getIconShowsCount());
    }

}
