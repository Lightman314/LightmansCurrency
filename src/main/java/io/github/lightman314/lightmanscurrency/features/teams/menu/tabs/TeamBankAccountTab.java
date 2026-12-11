package io.github.lightman314.lightmanscurrency.features.teams.menu.tabs;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.ownership.MemberLevel;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamManagerMenu;
import io.github.lightman314.lightmanscurrency.features.teams.menu.TeamSettingsTab;
import net.minecraft.resources.Identifier;

public class TeamBankAccountTab extends TeamSettingsTab {

    public static final Identifier KEY = LCApi.id("bank_account");

    public static final TextEntry TOOLTIP = TextEntry.tooltip(LCApi.MODID,"team.management.bank");

    public static final TextEntry BUTTON_CREATE_ACCOUNT = TextEntry.button(LCApi.MODID,"team.management.bank.create");
    public static final TextEntry GUI_BANK_ACCESS = TextEntry.button(LCApi.MODID,"team.management.bank.access.account");
    public static final TextEntry GUI_SALARY_ACCESS = TextEntry.button(LCApi.MODID,"team.management.bank.access.salary");

    public TeamBankAccountTab(TeamManagerMenu menu) { super(menu); }

    @Override
    protected MemberLevel requiredLevel() { return MemberLevel.OWNER; }

    @Override
    public Identifier getClientTabKey() { return KEY; }

    public void createBankAccount() {
        if(this.isClient())
            this.send(FancyPacketMap.flag("createAccount"));
        else
            this.teamAction(team -> team.createBankAccount(this.getPlayer()));
    }

    public void changeBankRequirement(MemberLevel level) {
        if(level == MemberLevel.NONE)
            return;
        this.teamAction(team -> {
            team.setBankAccessRequirement(this.getPlayer(),level);
            if(this.isClient())
                this.send(FancyPacketMap.map().setEnum("setBankRequirement",level));
        });
    }

    public void changeSalaryRequirement(MemberLevel level) {
        if(level == MemberLevel.NONE)
            return;
        this.teamAction(team -> {
            team.setBankSalaryRequirement(this.getPlayer(),level);
            if(this.isClient())
                this.send(FancyPacketMap.map().setEnum("setSalaryRequirement",level));
        });
    }

    @Override
    public void handleMessage(FancyPacketMap message) {
        if(message.contains("createAccount"))
            this.createBankAccount();
        if(message.contains("setBankRequirement"))
            this.changeBankRequirement(message.getEnum("setBankRequirement",MemberLevel.class,MemberLevel.NONE));
        if(message.contains("setSalaryRequirement"))
            this.changeSalaryRequirement(message.getEnum("setSalaryRequirement",MemberLevel.class,MemberLevel.NONE));
    }

}