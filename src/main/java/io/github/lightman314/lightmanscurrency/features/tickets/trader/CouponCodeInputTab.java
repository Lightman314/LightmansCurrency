package io.github.lightman314.lightmanscurrency.features.tickets.trader;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.LCTags;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.event.CustomerMenuTabsEvent;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.templates.TradingNode;
import io.github.lightman314.lightmanscurrency.api.trader.rules.TradeRuleHolder;
import io.github.lightman314.lightmanscurrency.api.trader.trade.TradeContext;
import io.github.lightman314.lightmanscurrency.api.trader.world.menu.customer.AbstractTabbedCustomerMenu;
import io.github.lightman314.lightmanscurrency.api.trader.world.menu.customer.TraderCustomerTab;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketHelper;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketTradeResources;
import io.github.lightman314.lightmanscurrency.features.tickets.resources.coupon.CouponResourceHandler;
import io.github.lightman314.lightmanscurrency.features.tickets.resources.ticket_stub.TicketStubCollector;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@EventBusSubscriber
public class CouponCodeInputTab extends TraderCustomerTab implements CouponResourceHandler {

    public static final Identifier KEY = LCApi.id("coupon_code_input");

    public static final TextEntry TOOLTIP = TextEntry.tooltip(LCApi.MODID,"trader.coupon_code_input");
    public static final TextEntry BUTTON_ADD = TextEntry.button(LCApi.MODID,"trader.coupon_code_input.add");
    public static final TextEntry BUTTON_REMOVE = TextEntry.button(LCApi.MODID,"trader.coupon_code_input.remove");

    private final List<String> codes = new ArrayList<>();
    public List<String> getCodes() { return Collections.unmodifiableList(this.codes); }

    public CouponCodeInputTab(AbstractTabbedCustomerMenu menu) {
        super(menu);
    }

    @Override
    public Identifier getClientTabKey() { return KEY; }

    @Override
    public void buildContext(TradeContext.Builder builder) {
        builder.withResource(TicketTradeResources.COUPON_HANDLER,this);
    }

    public void addCode(String code) {
        if(TicketHelper.isValidCouponCode(code) && !this.codes.contains(code))
            this.codes.add(code);
        if(this.isClient())
            this.send(FancyPacketMap.map().setString("addCode",code));
    }

    public void removeCode(String code) {
        this.codes.remove(code);
        if(this.isClient())
            this.send(FancyPacketMap.map().setString("removeCode",code));
    }

    @Override
    public boolean hasUnlimitedUses(String code) { return this.codes.contains(code); }
    @Override
    public long getCount(String code) { return this.hasUnlimitedUses(code) ? Long.MAX_VALUE : 0; }
    @Override
    public int collectCoupon(String code,int count,TicketStubCollector stubCollector,TransactionContext transaction) {
        if(this.hasUnlimitedUses(code))
            return count;
        return 0;
    }

    @Override
    public int collectTicketStub(ItemStack destroyedTicket,int count,TransactionContext transaction) {
        Holder<Item> stub = TicketHelper.getTicketStub(destroyedTicket);
        if(stub != null) {
            PlayerInventoryWrapper inventory = PlayerInventoryWrapper.of(this.getPlayer());
            inventory.placeItemBackInInventory(ItemResource.of(stub),count,transaction);
            return count;
        }
        return 0;
    }

    @Override
    public void handleMessage(FancyPacketMap message) {
        if(message.contains("addCode"))
            this.addCode(message.getString("addCode"));
        if(message.contains("removeCode"))
            this.removeCode(message.getString("removeCode"));
    }

    @SubscribeEvent
    private static void addToMenu(CustomerMenuTabsEvent.Pre event) {
        for(TraderData trader : event.getTraders()) {
            if(trader.hasNode(LCTags.TraderNodes.USES_COUPON_CODES)) {
                event.safeAddTab(CouponCodeInputTab::new);
                return;
            }
            for(TradeRuleHolder holder : trader.getNodes(TradeRuleHolder.class)) {
                if(holder.hasRule(LCTags.TradeRules.USES_COUPON_CODES)) {
                    event.safeAddTab(CouponCodeInputTab::new);
                    return;
                }
            }
            for(TradingNode<?> node : trader.getTradingNodes()) {
                //Only check the first trade in the node, as all trades should be the same class have the same rules
                if(node.getTrade(0) instanceof TradeRuleHolder holder) {
                    if(holder.hasRule(LCTags.TradeRules.USES_COUPON_CODES)) {
                        event.safeAddTab(CouponCodeInputTab::new);
                        return;
                    }
                }
            }
        }
    }

}
