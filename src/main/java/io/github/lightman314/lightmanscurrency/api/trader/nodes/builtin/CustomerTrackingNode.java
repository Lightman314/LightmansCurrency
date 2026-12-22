package io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin;

import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.INodeAccess;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNodeType;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.IMenuTrackingNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.IUnitNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.templates.SimpleSyncedNode;
import io.github.lightman314.lightmanscurrency.api.trader.tracking.ISyncingContext;
import io.github.lightman314.lightmanscurrency.api.world.menu.validation.MenuValidator;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class CustomerTrackingNode extends SimpleSyncedNode implements IUnitNode, IMenuTrackingNode {

    public static final TraderNodeType<CustomerTrackingNode> TYPE = TraderNodeType.unit(CustomerTrackingNode::new);

    private final Set<UUID> players = new HashSet<>();
    private int clientCount = 0;

    @Override
    public TraderNodeType<?> getType() { return TYPE; }

    @Override
    public void createSyncPacket(FancyPacketMap.Mutable builder, ISyncingContext context) {
        builder.setInt("count",this.players.size());
    }

    @Override
    public void onDataSync(FancyPacketMap data) {
        this.clientCount = data.getInt("count");
    }

    public int getPlayerCount() { return this.isClient() ? this.clientCount : this.players.size(); }
    public static int getCount(@Nullable INodeAccess trader) { return trader == null ? 0 : trader.getNodeValue(TYPE,CustomerTrackingNode::getPlayerCount,0); }

    private void syncCount() { this.setChanged(p -> p.setInt("count",this.players.size())); }

    @Override
    public void onPlayerOpenMenu(Player player,MenuValidator validator) {
        if(this.isServer() && this.players.add(player.getUUID()))
            this.syncCount();
    }

    @Override
    public void onPlayerCloseMenu(Player player) {
        if(this.isServer() && this.players.remove(player.getUUID()))
            this.syncCount();
    }

}