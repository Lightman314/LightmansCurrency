package io.github.lightman314.lightmanscurrency.api.teams.data;

import com.mojang.serialization.Codec;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReferenceType;
import io.github.lightman314.lightmanscurrency.api.bank_account.salary.SalaryAccess;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeam;
import net.minecraft.network.codec.ByteBufCodecs;

import javax.annotation.Nullable;

public class TeamBankReference extends BankReference {

    public static final BankReferenceType<TeamBankReference> TYPE = new BankReferenceType<>(Codec.LONG.fieldOf("team"),ByteBufCodecs.LONG,TeamBankReference::new,TeamBankReference::getTeamID);

    private final long teamID;
    private long getTeamID() { return this.teamID; }
    public TeamBankReference(LCTeam team) { this(team.getID()); }
    public TeamBankReference(long teamID) { this.teamID = teamID; }

    @Override
    public BankReferenceType<?> getType() { return TYPE; }

    @Nullable
    LCTeam getTeam() { return LCApi.getTeamAPI().getTeam(this,this.teamID); }

    @Nullable
    @Override
    public BankAccount get() {
        LCTeam team = this.getTeam();
        if(team != null)
            return team.getBankAccount();
        return null;
    }

    @Override
    public boolean isSalaryTarget(PlayerReference player) {
        LCTeam team = this.getTeam();
        return team != null && team.isMember(player);
    }

    @Override
    public boolean allowedAccess(PlayerReference player) {
        LCTeam team = this.getTeam();
        return team != null && team.canAccessBankAccount(player);
    }

    @Override
    public SalaryAccess salaryPermission(PlayerReference player) {
        LCTeam team = this.getTeam();
        return team != null ? team.getSalaryAccess(player) : SalaryAccess.NONE;
    }

    @Nullable
    @Override
    public IconData getIcon() {
        LCTeam team = this.getTeam();
        return team.getIcon();
    }

    @Override
    protected boolean equals(BankReference other) {
        if(other instanceof TeamBankReference tbr)
            return tbr.teamID == this.teamID;
        return false;
    }

    @Override
    protected int hash() { return Long.hashCode(this.teamID); }

}