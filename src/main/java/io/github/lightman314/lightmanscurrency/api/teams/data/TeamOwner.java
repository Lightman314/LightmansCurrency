package io.github.lightman314.lightmanscurrency.api.teams.data;

import com.mojang.serialization.Codec;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.notifications.Notification;
import io.github.lightman314.lightmanscurrency.api.ownership.MemberLevel;
import io.github.lightman314.lightmanscurrency.api.ownership.Owner;
import io.github.lightman314.lightmanscurrency.api.ownership.OwnerType;
import io.github.lightman314.lightmanscurrency.api.stats.interfaces.StatHolder;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeam;
import io.github.lightman314.lightmanscurrency.api.text.MultiLineTextEntry;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;

import javax.annotation.Nullable;

public class TeamOwner extends Owner {

    public static final OwnerType<TeamOwner> TYPE = new OwnerType<>(Codec.LONG.fieldOf("team").xmap(TeamOwner::new,o -> o.teamID),ByteBufCodecs.VAR_LONG.map(TeamOwner::new,o -> o.teamID));

    public static final MultiLineTextEntry TOOLTIP_OWNER_TEAM = MultiLineTextEntry.tooltip(LCApi.MODID,"ownership.team");
    public static final TextEntry COMMAND_OWNER_LABEL_TEAM = TextEntry.command(LCApi.MODID,"owner.label.team");

    private final long teamID;
    public TeamOwner(long teamID) { this.teamID = teamID; }
    public TeamOwner(LCTeam team) { this(team.getID()); }

    @Nullable
    private LCTeam getTeam() { return LCApi.getTeamAPI().getTeam(this,this.teamID); }

    @Override
    public Component getName() {
        LCTeam team = this.getTeam();
        return team == null ? Component.literal("UNDEFINED") : Component.literal(team.getName());
    }

    @Override
    public Component getCommandLabel() { return COMMAND_OWNER_LABEL_TEAM.get(this.getName(),this.teamID); }

    @Override
    public boolean stillValid() { return this.getTeam() != null; }
    @Override
    public boolean isOnline() {
        LCTeam team = this.getTeam();
        if(team == null)
            return false;
        return team.getMembersOfLevel(MemberLevel.MEMBERS).stream().anyMatch(PlayerReference::isOnline);
    }

    @Override
    public boolean isAdmin(PlayerReference player) {
        LCTeam team = this.getTeam();
        return team != null && team.isAdmin(player);
    }

    @Override
    public boolean isMember(PlayerReference player) {
        LCTeam team = this.getTeam();
        return team != null && team.isMember(player);
    }

    @Override
    public PlayerReference asPlayerReference() {
        LCTeam team = this.getTeam();
        return team == null ? PlayerReference.NULL : team.getOwner().copyWithName(team.getName());
    }

    @Nullable
    @Override
    public BankReference asBankReference() {
        LCTeam team = this.getTeam();
        return team == null ? null : team.getBankReference();
    }

    @Nullable
    @Override
    public StatHolder getStatistics() { return this.getTeam(); }

    @Override
    public void postNotification(Notification notification,MemberLevel targets,boolean sendToChat) {
        LCTeam team = this.getTeam();
        if(team != null) {
            for(PlayerReference player : team.getMembersOfLevel(targets))
                LCApi.getNotificationAPI().pushPlayerNotification(player.id,notification,sendToChat);
        }
    }

    @Override
    public OwnerType<?> getType() { return TYPE; }
    @Override
    public Owner copy() { return new TeamOwner(this.teamID); }

    @Override
    protected boolean matches(Owner other) { return other instanceof TeamOwner o && o.teamID == this.teamID; }
    @Override
    protected int hash() { return Long.hashCode(this.teamID); }

}
