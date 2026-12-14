package io.github.lightman314.lightmanscurrency.features.trader.item.menu;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.trader.world.menu.storage.TraderStorageMenu;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ticket.TicketTradeData;
import net.minecraft.resources.Identifier;

public class TicketTradeEditTab extends ItemTradeEditTab {

    public static final Identifier KEY = LCApi.id("advanced_ticket_trade_edit");

    public TicketTradeEditTab(TraderStorageMenu menu) {
        super(menu);
    }

    @Override
    public Identifier getKey() { return KEY; }

    public void setRecipeID(int slot,Identifier recipeID) {
        if(this.getPermission(LCPermissions.EDIT_TRADES) && this.getSelectedTrade() instanceof TicketTradeData trade) {
            trade.getItem(slot).setRecipe(recipeID);
            if(this.isClient()) {
                this.send(FancyPacketMap.map()
                        .setMap("recipeEdit",FancyPacketMap.map()
                                .setInt("slot",slot)
                                .setIdentifier("recipe",recipeID)));
            }
        }
    }

    public void setCode(int slot,String code) {
        if(this.getPermission(LCPermissions.EDIT_TRADES) && this.getSelectedTrade() instanceof TicketTradeData trade) {
            trade.getItem(slot).setCode(code);
            if(this.isClient()) {
                this.send(FancyPacketMap.map()
                        .setMap("codeEdit",FancyPacketMap.map()
                                .setInt("slot",slot)
                                .setString("code",code)));
            }
        }
    }

    public void setDurability(int slot,int durability) {
        if(this.getPermission(LCPermissions.EDIT_TRADES) && this.getSelectedTrade() instanceof TicketTradeData trade) {
            trade.getItem(slot).setDurability(durability);
            if(this.isClient()) {
                this.send(FancyPacketMap.map()
                        .setMap("durabilityEdit",FancyPacketMap.map()
                                .setInt("slot",slot)
                                .setInt("durability",durability)));
            }
        }
    }

    @Override
    public void handleMessage(FancyPacketMap packet) {
        super.handleMessage(packet);
        if(packet.contains("recipeEdit")) {
            FancyPacketMap entry = packet.getMap("recipeEdit");
            this.setRecipeID(entry.getInt("slot"),entry.getIdentifier("recipe"));
        }
        if(packet.contains("codeEdit")) {
            FancyPacketMap entry = packet.getMap("codeEdit");
            this.setCode(entry.getInt("slot"),entry.getString("code"));
        }
        if(packet.contains("durabilityEdit")) {
            FancyPacketMap entry = packet.getMap("durabilityEdit");
            this.setDurability(entry.getInt("slot"),entry.getInt("durability"));
        }
    }
}
