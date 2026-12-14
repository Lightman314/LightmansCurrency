package io.github.lightman314.lightmanscurrency.features.trader.item.trade.ticket;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.LCTags;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.helpers.item_selection.ItemSelectionFilter;
import io.github.lightman314.lightmanscurrency.api.helpers.item_selection.ItemSelectionHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketType;
import io.github.lightman314.lightmanscurrency.api.trader.rules.TradeRule;
import io.github.lightman314.lightmanscurrency.api.trader.rules.TradeRuleType;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeDataType;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeDirection;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.price.TradePrice;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCFancyPacketTypes;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.AbstractItemTradeData;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.transfer.item.ItemResource;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

public class TicketTradeData extends AbstractItemTradeData<TicketTradeItem> {

    private static final MapCodec<TicketTradeData> MAP_CODEC = RecordCodecBuilder.mapCodec(builder ->
            baseFields(builder,TicketTradeItem.CODEC)
            .apply(builder,TicketTradeData::new));
    public static final Codec<TicketTradeData> CODEC = MAP_CODEC.codec();

    public static final TradeDataType<TicketTradeData> TYPE = new TradeDataType<>(MAP_CODEC);

    public static final Identifier FILTER_ID = LCApi.id("ticket_ingredients");
    public static final ItemSelectionFilter TICKET_FILTER;

    static {
        TICKET_FILTER = new ItemSelectionFilter(FILTER_ID,stack -> TicketTradeItem.hasTicketRecipe(ItemResource.of(stack),ISidedContext.LOGICAL_CLIENT));
        ItemSelectionHelper.registerFilter(TICKET_FILTER);
    }

    @Override
    public TradeDataType<?> getType() { return TYPE; }

    public TicketTradeData() {}
    private TicketTradeData(TradePrice price,TradeDirection direction,List<TicketTradeItem> items,Map<TradeRuleType<?>, TradeRule> rules) {
        super(price,direction,items,rules);
    }

    @Override
    protected TicketTradeItem createDummyTradeItem() { return new TicketTradeItem(this); }

    @Nullable
    @Override
    public Identifier getBackgroundOverride() { return LCApi.id("container/slot/ticket"); }

    @Override
    protected ItemResource mutateSellItem(ItemResource resource) {
        if(TicketTradeItem.hasTicketRecipe(resource,this) || resource.is(LCTags.Items.TICKET_MATERIAL))
            return resource;
        return ItemResource.EMPTY;
    }

    @Nullable
    @Override
    public Identifier getItemSelectionFilter() { return FILTER_ID; }
    @Override
    protected Codec<TicketTradeItem> getTradeItemCodec() { return TicketTradeItem.CODEC; }
    @Override
    protected FancyPacketType<TicketTradeItem> getTradeItemPacket() { return LCFancyPacketTypes.TICKET_TRADE_ITEM.get(); }

}