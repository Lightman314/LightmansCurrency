package io.github.lightman314.lightmanscurrency.api.teams;

import io.github.lightman314.lightmanscurrency.api.bank_account.BankAccount;
import io.github.lightman314.lightmanscurrency.api.bank_account.reference.BankReference;
import io.github.lightman314.lightmanscurrency.api.bank_account.salary.SalaryAccess;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.ownership.MemberLevel;
import io.github.lightman314.lightmanscurrency.api.ownership.Owner;
import io.github.lightman314.lightmanscurrency.api.stats.interfaces.StatHolder;
import io.github.lightman314.lightmanscurrency.api.teams.data.TeamBankReference;
import io.github.lightman314.lightmanscurrency.api.teams.data.TeamOwner;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.List;

/**
 * An abstract interface representing all a casual user would need to know about the teams created by Lightman's Currency<br>
 * @see TeamAPI for how to access and create new team instances.
 */
public interface LCTeam extends ISidedContext, StatHolder.Clearable{

    /**
     * The teams ID.<br>
     * Used in {@link TeamAPI#getTeam(ISidedContext, long)} to access a team, so it's the ideal method of storing a reference to a team.
     */
    long getID();

    /**
     * @return A new {@link TeamOwner} instance that refers to this team as its owner
     */
    default Owner asOwner() { return new TeamOwner(this.getID()); }

    /**
     * The teams name.<br>
     * Expected to be between 1 and 16 characters.
     */
    String getName();

    /**
     * The teams icon that will be displayed<br>
     * @see #getCustomIcon()
     */
    IconData getIcon();

    /**
     * The teams customized icon<br>
     * May be {@link IconData#empty()} if not defined
     */
    IconData getCustomIcon();

    /**
     * Whether the teams custom icon will have the teams member count overlaid on top
     */
    boolean iconShowsMemberCount();

    /**
     * The teams primary owner.<br>
     * Only this player has permission to transfer the teams ownership to another player.
     * @see #getMembersOfExactLevel(MemberLevel)
     */
    PlayerReference getOwner();

    /**
     * A list of all team members that are of the exact {@link MemberLevel} given
     */
    List<PlayerReference> getMembersOfExactLevel(MemberLevel level);

    /**
     * A list of all team members that are of the given {@link MemberLevel} or higher<br>
     * Will return an empty list if given {@link MemberLevel#NONE}
     */
    List<PlayerReference> getMembersOfLevel(MemberLevel level);

    /**
     * The total number of members in this team
     */
    int getMemberCount();

    /**
     * Whether this team has its own private bank account.
     */
    boolean hasBankAccount();
    /**
     * The teams bank account.
     */
    @Nullable
    BankAccount getBankAccount();

    /**
     * A method with which to create a {@link BankReference} that refers to this teams private bank account.<br>
     * Returns <code>null</code> if this team doesn't currently have one.
     */
    @Nullable
    default BankReference getBankReference() { return this.hasBankAccount() ? new TeamBankReference(this.getID()).setSidedContext(this) : null; }

    /**
     * Whether the given player can access the teams private bank account.
     */
    boolean canAccessBankAccount(PlayerReference player);

    /**
     * The member level requirement needed to access the teams private bank account.
     */
    MemberLevel getBankAccessRequirement();

    /**
     * The member level requirement needed to edit the teams salaries.
     */
    MemberLevel getBankSalaryRequirement();

    /**
     * The {@link SalaryAccess} level of the given player.
     */
    SalaryAccess getSalaryAccess(PlayerReference player);

    /**
     * The {@link MemberLevel} of the given player
     * @see #isOwner(Player)
     * @see #isAdmin(Player)
     * @see #isMember(Player)
     */
    MemberLevel getPlayerLevel(Player player);
    /**
     * The {@link MemberLevel} of the given player
     * @see #isOwner(PlayerReference)
     * @see #isAdmin(PlayerReference)
     * @see #isMember(PlayerReference)
     */
    MemberLevel getPlayerLevel(PlayerReference player);

    default boolean isOwner(Player player) { return this.getPlayerLevel(player).isOwner(); }
    default boolean isOwner(PlayerReference player) { return this.getPlayerLevel(player).isOwner(); }

    default boolean isAdmin(Player player) { return this.getPlayerLevel(player).isAdmin(); }
    default boolean isAdmin(PlayerReference player) { return this.getPlayerLevel(player).isAdmin(); }

    default boolean isMember(Player player) { return this.getPlayerLevel(player).isMember(); }
    default boolean isMember(PlayerReference player) { return this.getPlayerLevel(player).isMember(); }
    
}