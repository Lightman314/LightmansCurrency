package io.github.lightman314.lightmanscurrency.client.features.teams.menu.tabs;

import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.bank.BankBalanceDisplay;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.TextButton;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.icon.CommonIcons;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.ownership.MemberLevel;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamManagerScreen;
import io.github.lightman314.lightmanscurrency.client.features.teams.menu.TeamSettingsClientTab;
import io.github.lightman314.lightmanscurrency.features.teams.LCTeamImpl;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerTab;
import io.github.lightman314.lightmanscurrency.features.teams.menu.tabs.TeamBankAccountTab;
import net.minecraft.network.chat.Component;

import javax.annotation.Nullable;

public class TeamBankAccountClientTab extends TeamSettingsClientTab<TeamBankAccountTab> {

    public static final TabBuilder<TeamManagerMenu,TeamBankAccountTab,TeamManagerTab,TeamManagerScreen> BUILDER = TeamBankAccountClientTab::new;

    protected TeamBankAccountClientTab(TeamBankAccountTab commonTab, TeamManagerScreen screen) {
        super(commonTab, screen);
    }

    @Override
    public IconData getIcon() { return CommonIcons.BANK; }

    @Override
    public Component getName() { return TeamBankAccountTab.TOOLTIP.get(); }

    @Override
    protected void initialize(ScreenArea area, FancyPacketMap message) {

        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(20,20))
                .ofWidth(area.width - 40)
                .withText(TeamBankAccountTab.BUTTON_CREATE_ACCOUNT)
                .onPress(this.getCommonTab()::createBankAccount)
                .active(this::canCreateAccount)
                .build());

        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(20,80))
                .ofWidth(area.width - 40)
                .withText(this::getBankAccessText)
                .onPress(this::cycleBankAccess)
                .visible(this::hasBankAccount)
                .build());

        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(20,120))
                .ofWidth(area.width - 40)
                .withText(this::getSalaryAccessText)
                .onPress(this::cycleSalaryAccess)
                .visible(this::hasBankAccount)
                .build());

        //Bank Balance Display
        this.addChild(BankBalanceDisplay.getAccountBalanceDisplay(this::getTeamAccount,Component.empty())
                .atPos(area.pos.offset(20,46))
                .ofWidth(area.width - 40)
                .build());

    }

    @Override
    public void extractBackground(FancyGuiExtractor gui, ScreenArea area) {

        BankAccount account = this.getTeamAccount();
        if(account != null) {
            //Bank Access Label
            gui.text(TeamBankAccountTab.GUI_BANK_ACCESS,20,70,0xFF404040,false);
            //Salary Access Label
            gui.text(TeamBankAccountTab.GUI_SALARY_ACCESS,20,110,0xFF404040,false);
        }
    }

    private boolean canCreateAccount() {
        LCTeamImpl team = this.getSelectedTeam();
        return team != null && !team.hasBankAccount();
    }

    private boolean hasBankAccount() {
        LCTeamImpl team = this.getSelectedTeam();
        return team != null && team.hasBankAccount();
    }

    private Component getBankAccessText() {
        LCTeamImpl team = this.getSelectedTeam();
        MemberLevel level = team == null ? MemberLevel.NONE : team.getBankAccessRequirement();
        return level.getBlurb();
    }

    private void cycleBankAccess() {
        LCTeamImpl team = this.getSelectedTeam();
        if(team != null)
            this.getCommonTab().changeBankRequirement(team.getBankAccessRequirement().nextAccessible());
    }

    private Component getSalaryAccessText() {
        LCTeamImpl team = this.getSelectedTeam();
        MemberLevel level = team == null ? MemberLevel.NONE : team.getBankSalaryRequirement();
        return level.getBlurb();
    }

    private void cycleSalaryAccess() {
        LCTeamImpl team = this.getSelectedTeam();
        if(team != null)
            this.getCommonTab().changeSalaryRequirement(team.getBankSalaryRequirement().nextAccessible());
    }

    @Nullable
    private BankAccount getTeamAccount() {
        LCTeamImpl team = this.getSelectedTeam();
        return team == null ? null : team.getBankAccount();
    }

}