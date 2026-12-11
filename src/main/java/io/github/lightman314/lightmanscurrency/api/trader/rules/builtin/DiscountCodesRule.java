package io.github.lightman314.lightmanscurrency.api.trader.rules.builtin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.time.TimeData;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.ItemIcon;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.api.trader.event.TradeEvent;
import io.github.lightman314.lightmanscurrency.api.trader.persistent.PersistentDataException;
import io.github.lightman314.lightmanscurrency.api.trader.rules.IPersistentRule;
import io.github.lightman314.lightmanscurrency.api.trader.rules.PriceModifyingTradeRule;
import io.github.lightman314.lightmanscurrency.api.trader.rules.TradeRuleType;
import io.github.lightman314.lightmanscurrency.api.trader.rules.data.InteractionMemory;
import io.github.lightman314.lightmanscurrency.api.trader.tracking.ISyncingContext;
import io.github.lightman314.lightmanscurrency.api.trader.trade.TradeContext;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeData;
import io.github.lightman314.lightmanscurrency.core.LCItems;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCFancyPacketTypes;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketHelper;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketTradeResources;
import io.github.lightman314.lightmanscurrency.features.tickets.resources.coupon.CouponResourceHandler;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class DiscountCodesRule extends PriceModifyingTradeRule implements IPersistentRule {

    private static final MapCodec<DiscountCodesRule> MAP_CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            activeField(),
            Codec.unboundedMap(Codec.STRING, DiscountRule.CODEC).fieldOf("codes").forGetter(r -> r.discounts)
    ).apply(builder, DiscountCodesRule::new));
    public static TradeRuleType<DiscountCodesRule> TYPE = new TradeRuleType<>(MAP_CODEC, DiscountCodesRule::new);

    public static final TextEntry INFO_LIMIT = TextEntry.tradeRuleMessage(TYPE,"limit");
    public static final TextEntry INFO_TIMED = TextEntry.tradeRuleMessage(TYPE,"timed");
    public static final TextEntry INFO_SALE = TextEntry.tradeRuleMessage(TYPE,"sale");
    public static final TextEntry INFO_PURCHASE = TextEntry.tradeRuleMessage(TYPE,"purchase");

    public static final TextEntry BUTTON_ENTRY = TextEntry.tradeRuleButton(TYPE,"entry");
    public static final TextEntry TOOLTIP_ENTRY = TextEntry.tradeRuleTooltip(TYPE,"entry");
    public static final TextEntry BUTTON_CREATE = TextEntry.tradeRuleButton(TYPE,"create");
    public static final TextEntry TOOLTIP_DELETE = TextEntry.tradeRuleButton(TYPE,"delete");
    public static final TextEntry TOOLTIP_BACK = TextEntry.tradeRuleButton(TYPE,"back");
    public static final TextEntry BUTTON_CHANGE = TextEntry.tradeRuleButton(TYPE,"change");

    public static final TextEntry GUI_DISCOUNT = TextEntry.tradeRuleGui(TYPE,"discount");
    public static final TextEntry GUI_LIMIT = TextEntry.tradeRuleGui(TYPE,"limit");
    public static final TextEntry GUI_DURATION = TextEntry.tradeRuleGui(TYPE,"duration");
    public static final TextEntry GUI_NO_DURATION = TextEntry.tradeRuleGui(TYPE,"no_duration");

    private final Map<String, DiscountRule> discounts = new HashMap<>();
    public Map<String, DiscountRule> getDiscountRules() { return Collections.unmodifiableMap(this.discounts); }
    private DiscountCodesRule() {}
    private DiscountCodesRule(boolean active, Map<String, DiscountRule> data) {
        super(active);
        data.forEach((code,rule) -> this.discounts.put(code,rule.initialize(this,code)));
    }

    private void setEntryChanged(String code,Consumer<FancyPacketMap.Mutable> writer) {
        this.setChanged(p -> p.modifyMap("changed",d -> d.modifyMap(code,writer)));
    }
    private void setMemoryChanged(String code,Consumer<FancyPacketMap.Mutable> writer,Predicate<ISyncingContext> target) {
        this.setChanged(p -> p.modifyMap("changed",d -> d.modifyMap(code,writer)),target);
    }
    private void setEntryRenamed(String oldCode,String newCode) {
        this.setChanged(p -> p.addToList("renamed",LCFancyPacketTypes.MAP,FancyPacketMap.map().setString("old",oldCode).setString("new",newCode)));
    }
    private void setRulesDeleted(String code) {
        this.setChanged(p -> p.addToList("deleted",LCFancyPacketTypes.STRING,code));
    }

    @Override
    public TradeRuleType<?> getType() { return TYPE; }

    @Override
    public IconData getIcon() { return ItemIcon.of(LCItems.COUPON); }

    @Override
    protected boolean isAdditionalDefaultValues() { return this.discounts.isEmpty(); }

    @Override
    protected void createSyncPacket(FancyPacketMap.Mutable builder,ISyncingContext context) {
        FancyPacketMap.Mutable dataMap = FancyPacketMap.map();
        this.discounts.forEach((code,rules) ->
                dataMap.setMap(code,rules.writeToPacket(context)));
        builder.setMap("changed",dataMap);
    }

    @Override
    protected void handlePacket(FancyPacketMap message) {
        for(String deleted : message.getList("deleted",LCFancyPacketTypes.STRING))
            this.discounts.remove(deleted);
        for(FancyPacketMap entry : message.getList("renamed",LCFancyPacketTypes.MAP)) {
            String oldCode = entry.getString("old");
            String newCode = entry.getString("new");
            if(this.discounts.containsKey(oldCode)) {
                DiscountRule rule = this.discounts.remove(oldCode);
                this.discounts.put(newCode,rule.updateCode(newCode));
            }
        }
        FancyPacketMap data = message.getMap("changed");
        for(String code : data.keySet()) {
            DiscountRule rule;
            if(this.discounts.containsKey(code))
                rule = this.discounts.get(code);
            else {
                rule = new DiscountRule().initialize(this,code);
                this.discounts.put(code,rule);
            }
            rule.handleUpdatePacket(data.getMap(code));
        }
    }

    @Override
    protected void beforeTrade(TradeEvent.Pre event) {
        TradeContext context = event.getContext();
        TradeData trade = event.getTrade();
        if(trade.isOther())
            return;
        CouponResourceHandler handler = context.getCustomerResource(TicketTradeResources.COUPON_HANDLER);
        this.discounts.forEach((code,rule) -> {
            if(handler.hasCode(code)) {
                //Limit info
                if(rule.limit > 0) {
                    event.addNeutral(INFO_LIMIT.get(rule.memory.getCount(event,rule.timeLimit),rule.limit));
                    if(rule.timeLimit > 0)
                        event.addNeutral(INFO_TIMED.get(new TimeData(rule.timeLimit).getString()));
                }
                if(rule.validLimit(event)) {
                    //Discount info
                    switch (trade.getDirection()) {
                        case SALE -> event.addHelpful(INFO_SALE.get(rule.discount));
                        case PURCHASE -> event.addHelpful(INFO_PURCHASE.get(rule.discount));
                    }
                }
            }
        });
    }

    @Override
    protected void tradeCost(TradeEvent.Cost event) {
        TradeContext context = event.getContext();
        TradeData trade = event.getTrade();
        if(trade.isOther())
            return;
        CouponResourceHandler handler = context.getCustomerResource(TicketTradeResources.COUPON_HANDLER);
        this.discounts.forEach((code,rule) -> {
            if(rule.validLimit(event) && handler.hasCode(code)) {
                context.addFlag(TYPE.getKey(),rule.getDiscountKey());
                //Give discount
                switch (trade.getDirection()) {
                    case SALE -> event.giveDiscount(rule.discount);
                    case PURCHASE -> event.hikePrice(rule.discount);
                }
            }
        });
    }

    @Override
    protected void extraCost(TradeEvent.AfterPriceExchange event) {
        TradeContext context = event.getContext();
        TradeData trade = event.getTrade();
        if(trade.isOther())
            return;
        CouponResourceHandler handler = context.getCustomerResource(TicketTradeResources.COUPON_HANDLER);
        this.discounts.forEach((code,rule) -> {
            if(rule.validLimit(event) && context.consumeFlag(TYPE.getKey(),rule.getDiscountKey())) {
                int taken = handler.collectCoupon(code,1,context.getTransaction());
                if(taken != 1) //Abort the trade if the players coupon was taken as part of the trades price
                    event.setFailedToTake();
                else //Flag the trade as successfully consuming the coupon for memory purposes
                    context.addFlag(TYPE.getKey(),rule.getConsumedKey());
            }
        });
    }

    @Override
    protected void afterTrade(TradeEvent.Post event) {
        TradeContext context = event.getContext();
        this.discounts.forEach((code,rule) -> {
            //Add the interaction to memory if relevant
            if(context.consumeFlag(TYPE.getKey(),rule.getConsumedKey())) {
                if(rule.limit > 0)
                    rule.memory.addEntry(event);
            }
            rule.memory.clearExpiredData(rule.timeLimit);
        });
    }

    @Override
    protected void handlePlayerInteraction(FancyPacketMap request) {
        if(request.contains("edit")) {
            FancyPacketMap edit = request.getMap("edit");
            String code = edit.getString("code");
            DiscountRule entry = this.discounts.get(code);
            if(entry == null) {
                return;
            }
            if(edit.contains("rename")) {
                String newName = edit.getString("rename");
                if(this.discounts.containsKey(newName) || !TicketHelper.isValidCouponCode(newName))
                    return;
                this.discounts.remove(code,entry);
                this.discounts.put(newName,entry.updateCode(newName));
                this.setEntryRenamed(code,newName);
            }
            if(edit.contains("discount")) {
                entry.discount = Math.clamp(edit.getInt("discount"),1,100);
                this.setEntryChanged(code,p -> p.setInt("discount",entry.discount));
            }
            if(edit.contains("limit")) {
                entry.limit = Math.clamp(edit.getInt("limit"),0,100);
                this.setEntryChanged(code,p -> p.setInt("limit",entry.limit));
            }
            if(edit.contains("timer")) {
                entry.timeLimit = edit.getLong("timer");
                this.setEntryChanged(code,p -> p.setLong("timeLimit",entry.timeLimit));
            }
        }
        if(request.contains("create")) {
            String newCode = request.getString("create");
            if(this.discounts.containsKey(newCode) || !TicketHelper.isValidCouponCode(newCode))
                return;
            this.discounts.put(newCode,new DiscountRule().initialize(this,newCode));
            this.setEntryChanged(newCode,p -> {});
        }
        if(request.contains("delete")) {
            String deleted = request.getString("delete");
            if(this.discounts.containsKey(deleted)) {
                this.discounts.remove(deleted);
                this.setRulesDeleted(deleted);
            }
        }
    }

    @Override
    protected void resetAdditionalToDefault() {
        this.discounts.clear();
    }

    @Override
    public void writePersistentData(ValueOutput output) throws PersistentDataException {
        this.encodeSettings(output);
    }

    @Override
    public void loadPersistentData(ValueInput input) throws PersistentDataException {
        this.decodeSettings(input);
        if(this.discounts.isEmpty())
            throw new PersistentDataException("Must have at least one discount code!");
    }

    @Override
    public void writePersistentSaveData(ValueOutput ouput) {
        this.discounts.forEach((code,rules) ->
                ouput.store(code,InteractionMemory.CODEC,rules.memory));
    }

    @Override
    public void readPersisentSaveData(ValueInput input) {
        this.discounts.forEach((code,rules) ->
                input.read(code,InteractionMemory.CODEC).ifPresent(rules.memory::copyFrom));
    }

    @Override
    public void encodeSettings(ValueOutput output) {
        this.discounts.forEach((code,rule) -> {
            ValueOutput child = output.child(code);
            rule.saveSettings(output);
        });
    }

    @Override
    public void decodeSettings(ValueInput input) {
        this.discounts.clear();
        for(String code : input.keySet()) {
            input.child(code).ifPresent(child -> {
                DiscountRule rules = new DiscountRule();
                rules.loadSettings(child);
                this.discounts.put(code,rules.initialize(this,code));
            });
        }
    }

    public static final class DiscountRule implements ISidedContext {

        public static final Codec<DiscountRule> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                Codec.INT.fieldOf("discount").forGetter(n -> n.discount),
                Codec.INT.fieldOf("limit").forGetter(n -> n.limit),
                Codec.LONG.fieldOf("timer").forGetter(n -> n.timeLimit),
                InteractionMemory.CODEC.fieldOf("memory").forGetter(n -> n.memory)
        ).apply(builder, DiscountRule::new));
        private static final Codec<DiscountRule> PARTIAL = RecordCodecBuilder.create(builder -> builder.group(
                Codec.INT.fieldOf("discount").forGetter(n -> n.discount),
                Codec.INT.fieldOf("limit").forGetter(n -> n.limit),
                Codec.LONG.fieldOf("timer").forGetter(n -> n.timeLimit)
        ).apply(builder, DiscountRule::new));

        private String getDiscountKey() { return this.code + ";" + this.discount; }
        private String getConsumedKey() { return this.code + ";" + this.discount + "!"; }

        private ISidedContext context = ISidedContext.LOGICAL_CLIENT;
        public DiscountRule initialize(DiscountCodesRule rule, String code) {
            this.context = rule;
            this.code = code;
            this.memory.withListener((builder,target) -> rule.setMemoryChanged(this.code,builder,target));
            return this;
        }
        @Override
        public boolean isClient() { return this.context.isClient(); }

        private String code = "";
        private DiscountRule updateCode(String newCode) { this.code = newCode; return this; }

        public int discount;
        public int limit;
        public long timeLimit;
        public final InteractionMemory memory;
        public DiscountRule() { this(10,0,0,new InteractionMemory()); }
        private DiscountRule(int discount, int limit, long timeLimit) { this(discount,limit,timeLimit,new InteractionMemory()); }
        private DiscountRule(int discount, int limit, long timeLimit, InteractionMemory memory) {
            this.discount = discount;
            this.limit = limit;
            this.timeLimit = timeLimit;
            this.memory = memory.setSidedContext(this);
        }

        public boolean validLimit(TradeEvent event) { return this.limit <= 0 || this.memory.getCount(event,this.timeLimit) < this.limit; }

        public FancyPacketMap writeToPacket(ISyncingContext context) {
            return FancyPacketMap.map().setInt("discount",this.discount)
                    .setInt("limit",this.limit)
                    .setLong("timeLimit",this.timeLimit)
                    .setMap("memory",this.memory.createFullSyncPacket(context));
        }
        public void handleUpdatePacket(FancyPacketMap packet) {
            if(packet.contains("discount"))
                this.discount = packet.getInt("discount");
            if(packet.contains("limit"))
                this.limit = packet.getInt("limit");
            if(packet.contains("timeLimit"))
                this.timeLimit = packet.getLong("timeLimit");
            if(packet.contains("memory"))
                this.memory.handlePacket(packet.getMap("memory"));
        }

        public void saveSettings(ValueOutput output) {
            output.putInt("discount",this.discount);
            if(this.limit > 0)
                output.putInt("limit",this.limit);
            if(this.timeLimit > 0)
                output.putLong("timer",this.timeLimit);
        }

        public void loadSettings(ValueInput input) {
            this.discount = input.getIntOr("discount",10);
            this.limit = input.getIntOr("limit",0);
            this.timeLimit = input.getLongOr("timer",0);
        }

    }

}
