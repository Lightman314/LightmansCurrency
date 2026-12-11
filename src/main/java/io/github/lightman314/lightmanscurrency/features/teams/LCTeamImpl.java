package io.github.lightman314.lightmanscurrency.features.teams;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.salary.SalaryAccess;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.icon.CommonIcons;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.CountOverlayIcon;
import io.github.lightman314.lightmanscurrency.api.notifications.Notification;
import io.github.lightman314.lightmanscurrency.api.ownership.MemberLevel;
import io.github.lightman314.lightmanscurrency.api.stats.StatisticsDataHolder;
import io.github.lightman314.lightmanscurrency.api.stats.interfaces.StatHolder;
import io.github.lightman314.lightmanscurrency.api.teams.LCTeam;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCFancyPacketTypes;
import io.github.lightman314.lightmanscurrency.features.teams.bank.TeamBankAccount;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Consumer;

public class LCTeamImpl implements LCTeam,ISidedContext.Mutable<LCTeamImpl>,StatHolder.Clearable.Slave {

    public static final Codec<LCTeamImpl> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.LONG.fieldOf("id").forGetter(LCTeamImpl::getID),
            PlayerReference.CODEC.fieldOf("owner").forGetter(LCTeamImpl::getOwner),
            PlayerReference.LIST_CODEC.fieldOf("admins").forGetter(t -> t.admins),
            PlayerReference.LIST_CODEC.fieldOf("members").forGetter(t -> t.members),
            Codec.STRING.fieldOf("name").forGetter(LCTeamImpl::getName),
            IconData.CODEC.optionalFieldOf("customIcon").forGetter(LCTeamImpl::customIcon),
            Codec.BOOL.fieldOf("iconShowsCount").forGetter(LCTeamImpl::iconShowsMemberCount),
            MemberLevel.CODEC.fieldOf("bankAccess").forGetter(LCTeamImpl::getBankAccessRequirement),
            MemberLevel.CODEC.fieldOf("salaryAccess").forGetter(LCTeamImpl::getBankSalaryRequirement),
            TeamBankAccount.CODEC.optionalFieldOf("account").forGetter(LCTeamImpl::getAccount),
            StatisticsDataHolder.CODEC.fieldOf("stats").forGetter(t -> t.teamStats)
    ).apply(builder,LCTeamImpl::new));

    private TeamChangeListener listener = (t,sp) -> {};
    public LCTeamImpl withListener(TeamChangeListener listener) { this.listener = listener; return this; }

    private ISidedContext context = ISidedContext.LOGICAL_CLIENT;
    @Override
    public LCTeamImpl setSidedContext(ISidedContext context) { this.context = context; return this; }
    @Override
    public boolean isClient() { return this.context.isClient(); }

    private FancyPacketMap.Mutable changes = null;
    public FancyPacketMap getAndClearChanges() {
        FancyPacketMap.Mutable result;
        if(this.changes == null)
            result = FancyPacketMap.map();
        else {
            result = this.changes;
            this.changes = null;
        }
        if(this.account != null)
            result.setOptionalMap("account",this.account.getAndCleanSimplePacket());
        return result;
    }

    public final void setChanged(Consumer<FancyPacketMap.Mutable> change) {
        if(this.changes == null)
            this.changes = FancyPacketMap.map();
        change.accept(this.changes);
        this.listener.onTeamChanged(this,true);
    }

    private void setAccountChanged(boolean tracked) {
        this.listener.onTeamChanged(this,!tracked);
        if(tracked)
            LCApi.getBankAPI().setAccountsAdvancedDataChanged(this.getBankReference());
    }

    private void setMembersChanged(MemberLevel newLevel,PlayerReference player) { this.setMembersChanged(newLevel,player,false); }
    private void setMembersChanged(MemberLevel newLevel,PlayerReference player,boolean topOfList) {
        this.setChanged(builder -> builder.addToList("memberChanges",LCFancyPacketTypes.MAP,FancyPacketMap.map()
                .setEnum("level",newLevel)
                .setPlayer("player",player)
                .setOptionalFlag("top",topOfList)));
    }
    private void setStatsChanged(Consumer<FancyPacketMap.Mutable> change) {
        this.setChanged(p -> p.modifyMap("stats",change));
    }

    private final long id;
    @Override
    public long getID() { return this.id; }

    private PlayerReference owner;
    @Override
    public PlayerReference getOwner() { return this.owner; }
    private List<PlayerReference> admins = new ArrayList<>();
    private List<PlayerReference> members = new ArrayList<>();

    @Override
    public List<PlayerReference> getMembersOfExactLevel(MemberLevel level) {
        if(level == MemberLevel.OWNER)
            return List.of(this.owner);
        if(level == MemberLevel.ADMINS)
            return Collections.unmodifiableList(this.admins);
        if(level == MemberLevel.MEMBERS)
            return Collections.unmodifiableList(this.members);
        return List.of();
    }

    @Override
    public List<PlayerReference> getMembersOfLevel(MemberLevel level) {
        List<PlayerReference> result = new ArrayList<>();
        if(level == MemberLevel.NONE)
            return result;
        if(level.isOwner())
            result.add(this.owner);
        if(level.allowsAdmins())
            result.addAll(this.admins);
        if(level.allowsMembers())
            result.addAll(this.members);
        return result;
    }

    @Override
    public int getMemberCount() { return this.members.size() + this.admins.size() + 1; }

    @Override
    public MemberLevel getPlayerLevel(Player player) {
        if(LCApi.isInAdminMode(player))
            return MemberLevel.OWNER;
        return this.getPlayerLevel(PlayerReference.of(player));
    }

    @Override
    public MemberLevel getPlayerLevel(PlayerReference player) {
        if(this.owner.is(player))
            return MemberLevel.OWNER;
        if(PlayerReference.isInList(this.admins,player))
            return MemberLevel.ADMINS;
        if(PlayerReference.isInList(this.members,player))
            return MemberLevel.MEMBERS;
        return MemberLevel.NONE;
    }

    public void promotePlayer(Player requestor,PlayerReference target) {
        MemberLevel requestorLevel = this.getPlayerLevel(requestor);
        //Only admins can promote players
        if(!requestorLevel.isAdmin())
            return;
        MemberLevel targetLevel = this.getPlayerLevel(target);
        //Cannot promote admins higher
        if(targetLevel.isAdmin())
            return;
        //Promote from member to admin
        if(targetLevel.isMember()) {
            //Only the owner can promote members into admins
            if(!requestorLevel.isOwner())
                return;
            //Remove from members and add to admins
            PlayerReference.removeFromList(this.members,target);
            PlayerReference.addToList(this.admins,target);

            this.setMembersChanged(MemberLevel.ADMINS,target);
        }
        //Add to members
        else {
            this.members.add(target);
            if(this.account != null)
                this.account.checkForOnlinePlayers();
            this.setMembersChanged(MemberLevel.MEMBERS,target);
        }
    }

    public void demotePlayer(Player requestor,PlayerReference target) {
        boolean isSelf = target.is(requestor);
        MemberLevel requestorLevel = this.getPlayerLevel(requestor);
        //Only admins can demote unless you're demoting yourself
        if(!requestorLevel.isAdmin() && !isSelf)
            return;
        MemberLevel targetLevel = this.getPlayerLevel(target);
        if(targetLevel.isAdmin()) {
            //Cannot demote the owner
            if(targetLevel.isOwner())
                return;
            //Only the owner can demote admins (unless an admin is demoting themself)
            if(!requestorLevel.isOwner() && !isSelf)
                return;
            PlayerReference.removeFromList(this.admins,target);
            //Add to the top of the members list if demoted from admin
            this.members.addFirst(target);
            this.setMembersChanged(MemberLevel.MEMBERS,target,true);
        }
        else if(targetLevel.isMember()) {
            PlayerReference.removeFromList(this.members,target);
            this.setMembersChanged(MemberLevel.NONE,target);
        }
    }

    public void changeOwner(Player requestor,PlayerReference target) {
        if(!this.isOwner(requestor) || target == null)
            return;
        //Cannot set the owner to the already present owner
        if(this.owner.is(target))
            return;
        PlayerReference oldOwner = this.owner;
        //Set the previous owner as an admin
        this.admins.addFirst(oldOwner);
        //Set the new owner
        this.owner = target;
        //Check if the new owner is an admin or a member, and if so remove them
        PlayerReference.removeFromList(this.admins,this.owner);
        PlayerReference.removeFromList(this.members,this.owner);
        //Set changed
        this.setMembersChanged(MemberLevel.OWNER,target);
        this.setMembersChanged(MemberLevel.ADMINS,oldOwner,true);
    }

    private void handleAccessPacket(FancyPacketMap entry) {
        //Only do this type of interaction on the client
        if(this.isServer())
            return;
        MemberLevel newLevel = entry.getEnum("level",MemberLevel.class);
        PlayerReference player = entry.getPlayer("player");
        boolean top = entry.contains("top");
        if(newLevel == null || player == null)
            return;
        switch (newLevel) {
            case OWNER -> {
                PlayerReference.removeFromList(this.admins,player);
                PlayerReference.removeFromList(this.members,player);
                this.owner = player;
            }
            case ADMINS -> {
                PlayerReference.removeFromList(this.members,player);
                PlayerReference.addToList(this.admins,player,top);
                if(this.owner.is(player))
                    this.owner = PlayerReference.NULL;
            }
            case MEMBERS -> {
                PlayerReference.removeFromList(this.admins,player);
                PlayerReference.addToList(this.members,player,top);
                if(this.owner.is(player))
                    this.owner = PlayerReference.NULL;
            }
            case NONE -> {
                PlayerReference.removeFromList(this.admins,player);
                PlayerReference.removeFromList(this.members,player);
                if(this.owner.is(player))
                    this.owner = PlayerReference.NULL;
            }
        }
    }

    private String name;
    @Override
    public String getName() { return this.name; }
    public void setName(Player requestor,String newName) {
        if(this.isAdmin(requestor) && !newName.isBlank() && !newName.equals(this.name)) {
            this.setNameInternal(newName);
            this.setChanged(builder -> builder.setString("name",this.name));
        }
    }
    private void setNameInternal(String newName) {
        this.name = newName;
        if(this.account != null)
            this.account.updateOwnersName(this.name);
    }

    private Optional<IconData> customIcon = Optional.empty();
    @Override
    public IconData getIcon() {
        IconData icon = this.customIcon.orElse(CommonIcons.ALEX_HEAD);
        if(this.iconShowsMemberCount)
            icon = CountOverlayIcon.of(this.getMemberCount()).above(icon);
        return icon;
    }
    @Nullable
    @Override
    public IconData getCustomIcon() { return this.customIcon.orElse(null); }
    private Optional<IconData> customIcon() { return this.customIcon; }
    public void setCustomIcon(Player requestor,IconData icon) {
        if(this.isAdmin(requestor)) {
            this.customIcon = icon.asOptional();
            this.setChanged(builder -> builder.set("icon",LCFancyPacketTypes.ICON,this.customIcon.orElse(IconData.empty())));
        }
    }

    private boolean iconShowsMemberCount = true;
    @Override
    public boolean iconShowsMemberCount() { return this.iconShowsMemberCount; }
    public void setIconShowsMemberCount(Player requestor,boolean newState) {
        if(this.isAdmin(requestor) && newState != this.iconShowsMemberCount) {
            this.iconShowsMemberCount = newState;
            this.setChanged(builder -> builder.setBoolean("iconShowsCount",this.iconShowsMemberCount));
        }
    }

    MemberLevel bankAccountAccess = MemberLevel.OWNER;
    @Override
    public MemberLevel getBankAccessRequirement() { return this.bankAccountAccess; }
    public void setBankAccessRequirement(Player requestor,MemberLevel requirement) {
        if(this.isOwner(requestor) && requirement.isMember() && requirement != this.bankAccountAccess) {
            this.bankAccountAccess = requirement;
            this.setChanged(builder -> builder.setEnum("accountAccess",this.bankAccountAccess));
        }
    }
    MemberLevel bankSalaryAccess = MemberLevel.OWNER;
    @Override
    public MemberLevel getBankSalaryRequirement() { return this.bankSalaryAccess; }
    public void setBankSalaryRequirement(Player requestor,MemberLevel requirement) {
        if(this.isOwner(requestor) && requirement.isMember() && requirement != this.bankSalaryAccess) {
            this.bankSalaryAccess = requirement;
            this.setChanged(builder -> builder.setEnum("salaryAccess",this.bankSalaryAccess));
        }
    }

    @Override
    public SalaryAccess getSalaryAccess(PlayerReference player) {
        MemberLevel level = this.getPlayerLevel(player);
        if(level.is(this.bankSalaryAccess))
            return SalaryAccess.EDIT;
        if(level.isMember())
            return SalaryAccess.VIEW_RELATED;
        return SalaryAccess.NONE;
    }

    private TeamBankAccount account = null;
    private Optional<TeamBankAccount> getAccount() { return Optional.ofNullable(this.account); }
    @Override
    public boolean hasBankAccount() { return this.account != null; }
    @Nullable
    @Override
    public BankAccount getBankAccount() { return this.account; }
    @Override
    public boolean canAccessBankAccount(PlayerReference player) { return this.getPlayerLevel(player).is(this.bankAccountAccess); }

    public void createBankAccount(Player requestor) {
        if(this.hasBankAccount() || !this.isOwner(requestor))
            return;
        this.createAccountInternal();
        this.setChanged(builder -> builder.setFlag("account"));
    }
    private void createAccountInternal() {
        if(this.account != null)
            return;
        this.setAccount(new TeamBankAccount());
    }

    private void setAccount(TeamBankAccount account) {
        this.account = account;
        this.account.setSidedContext(this).setListener(this::setAccountChanged);
        this.account.updateOwnersName(this.name);
        this.account.setNotificationConsumer(this::sendBankNotification);
    }

    private void sendBankNotification(Notification notification) {
        for(PlayerReference target : this.getMembersOfLevel(this.bankAccountAccess)) {
            LCApi.getNotificationAPI().pushPlayerNotification(target.id,notification);
        }
    }

    private final StatisticsDataHolder teamStats = new StatisticsDataHolder().withListener(this::setStatsChanged);
    @Override
    public Clearable getStatParent() { return this.teamStats; }

    public LCTeamImpl(long teamID) { this(PlayerReference.NULL,"Undefined",teamID); }
    public LCTeamImpl(PlayerReference owner,String name,long teamID) {
        this.id = teamID;
        this.owner = owner;
        this.name = name;
    }
    private LCTeamImpl(long teamID,PlayerReference owner,List<PlayerReference> admins,List<PlayerReference> members,String name,Optional<IconData> customIcon,boolean iconShowsMemberCount,MemberLevel bankAccountAccess,MemberLevel bankSalaryAccess,Optional<TeamBankAccount> account,StatisticsDataHolder stats) {
        this.id = teamID;
        this.owner = owner;
        this.admins.addAll(admins);
        this.members.addAll(members);
        this.name = name;
        this.customIcon = customIcon;
        this.iconShowsMemberCount = iconShowsMemberCount;
        this.bankAccountAccess = bankAccountAccess;
        this.bankSalaryAccess = bankSalaryAccess;
        if(account.isPresent())
            this.setAccount(account.orElseThrow());
        this.teamStats.copyFrom(stats);
    }

    public FancyPacketMap getInitialPacket() {
        FancyPacketMap.Mutable packet = FancyPacketMap.map();
        packet.set("owner",LCFancyPacketTypes.PLAYER_REFERENCE,this.owner);
        packet.setList("admins",LCFancyPacketTypes.PLAYER_REFERENCE,this.admins);
        packet.setList("members",LCFancyPacketTypes.PLAYER_REFERENCE,this.members);
        packet.setString("name",this.name);
        packet.set("icon",LCFancyPacketTypes.ICON,this.customIcon.orElse(IconData.empty()));
        packet.setBoolean("iconShowsCount",this.iconShowsMemberCount);
        packet.setEnum("accountAccess",this.bankAccountAccess);
        packet.setEnum("salaryAccess",this.bankSalaryAccess);
        if(this.account != null)
            packet.setMap("account",this.account.getInitialSimplePacket());
        FancyPacketMap.Mutable statPacket = FancyPacketMap.map();
        this.teamStats.writePacket(statPacket);
        packet.setMap("stats",statPacket);
        return packet;
    }

    public void handlePacket(FancyPacketMap packet) {
        if(packet.contains("owner"))
            this.owner = packet.get("owner",LCFancyPacketTypes.PLAYER_REFERENCE,this.owner);
        if(packet.contains("admins"))
            this.admins = packet.getList("admins",LCFancyPacketTypes.PLAYER_REFERENCE);
        if(packet.contains("members"))
            this.members = packet.getList("members",LCFancyPacketTypes.PLAYER_REFERENCE);
        for(FancyPacketMap entry : packet.getList("memberChanges",LCFancyPacketTypes.MAP))
            this.handleAccessPacket(entry);
        if(packet.contains("name"))
            this.setNameInternal(packet.getString("name"));
        if(packet.contains("icon"))
            this.customIcon = packet.get("icon",LCFancyPacketTypes.ICON,IconData.empty()).asOptional();
        if(packet.contains("iconShowsCount"))
            this.iconShowsMemberCount = packet.getBoolean("iconShowsCount");
        if(packet.contains("accountAccess"))
            this.bankAccountAccess = packet.getEnum("accountAccess",MemberLevel.class,this.bankAccountAccess);
        if(packet.contains("salaryAccess"))
            this.bankSalaryAccess = packet.getEnum("salaryAccess",MemberLevel.class,this.bankSalaryAccess);
        if(packet.contains("account")) {
            if(this.account == null)
                this.createAccountInternal();
            this.account.handlePacket(packet.getMap("account"));
        }
        if(packet.contains("stats"))
            this.teamStats.handlePacket(packet.getMap("stats"));
    }

    public interface TeamChangeListener {
        void onTeamChanged(@Nullable LCTeamImpl team,boolean sendPacket);
    }

}