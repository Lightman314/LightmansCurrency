package io.github.lightman314.lightmanscurrency.api.trader.trade;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.ownership.Owner;
import io.github.lightman314.lightmanscurrency.api.ownership.holder.OwnerHolder;
import io.github.lightman314.lightmanscurrency.api.stats.StatKey;
import io.github.lightman314.lightmanscurrency.api.stats.interfaces.StatListener;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.UUID;

public final class TradeCustomer implements StatListener {

    public static final TradeCustomer EDITING = new TradeCustomer(PlayerReference.NULL,CustomerType.EDITING,null);
    public static final TradeCustomer PREVIEW = new TradeCustomer(PlayerReference.NULL,CustomerType.PREVIEW,null);

    private final PlayerReference customer;
    private final CustomerType type;
    @Nullable
    private final StatListener customerStats;
    private TradeCustomer(PlayerReference customer, CustomerType type,@Nullable StatListener customerStats) {
        this.customer = customer;
        this.type = type;
        this.customerStats = customerStats;
    }

    public static TradeCustomer of(Player player) { return new TradeCustomer(PlayerReference.of(player),CustomerType.PLAYER,LCApi.getPlayerStatsAPI().getPlayerStats(player)); }

    public static TradeCustomer ofNPC(Entity entity) { return ofNPC(entity.getUUID(),entity.getName().getString()); }
    public static TradeCustomer ofNPC(Entity entity,@Nullable StatListener customerStats) { return ofNPC(entity.getUUID(),entity.getName().getString(),customerStats); }
    public static TradeCustomer ofNPC(UUID entityID,String name) { return ofNPC(PlayerReference.of(entityID,name)); }
    public static TradeCustomer ofNPC(UUID entityID,String name,@Nullable StatListener customerStats) { return ofNPC(PlayerReference.of(entityID,name),customerStats); }
    public static TradeCustomer ofNPC(PlayerReference entity) { return ofNPC(entity,null); }
    public static TradeCustomer ofNPC(PlayerReference entity,@Nullable StatListener customerStats) { return new TradeCustomer(entity,CustomerType.NPC,customerStats); }

    public static TradeCustomer ofMachine(OwnerHolder owner) { return ofMachine(owner.getValidOwner()); }
    public static TradeCustomer ofMachine(OwnerHolder owner,@Nullable StatListener customerStats) { return ofMachine(owner.getValidOwner(),customerStats); }
    public static TradeCustomer ofMachine(Owner owner) { return ofMachine(owner.asPlayerReference()); }
    public static TradeCustomer ofMachine(Owner owner,@Nullable StatListener customerStats) { return ofMachine(owner.asPlayerReference(),customerStats); }
    public static TradeCustomer ofMachine(UUID ownerID,String name) { return ofMachine(PlayerReference.ofForcedName(ownerID,name)); }
    public static TradeCustomer ofMachine(UUID ownerID,String name,@Nullable StatListener customerStats) { return ofMachine(PlayerReference.ofForcedName(ownerID,name),customerStats); }
    public static TradeCustomer ofMachine(PlayerReference owner) { return ofMachine(owner,null); }
    public static TradeCustomer ofMachine(PlayerReference owner,@Nullable StatListener customerStats) { return new TradeCustomer(owner,CustomerType.MACHINE,customerStats); }

    public Component getName(ISidedContext context) { return Component.literal(this.asReference().getName(context)); }

    public UUID getID() { return this.customer.id; }
    public PlayerReference asReference() { return this.customer; }
    public CustomerType getType() { return this.type; }

    public boolean isPlayer() { return this.type == CustomerType.PLAYER; }
    public boolean isNPC() { return this.type == CustomerType.NPC; }
    public boolean isMachine() { return this.type == CustomerType.MACHINE; }
    public boolean isEditing() { return this.type == CustomerType.EDITING; }
    public boolean isPreview() { return this.type == CustomerType.PREVIEW; }

    @Override
    public <T> void addToStat(StatKey<?, T> key, T addValue) {
        if(this.customerStats != null)
            this.customerStats.addToStat(key,addValue);
    }

    public enum CustomerType { PLAYER,NPC,MACHINE,EDITING,PREVIEW }

}