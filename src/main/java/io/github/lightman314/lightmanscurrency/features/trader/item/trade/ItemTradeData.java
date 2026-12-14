package io.github.lightman314.lightmanscurrency.features.trader.item.trade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketType;
import io.github.lightman314.lightmanscurrency.api.trader.rules.TradeRule;
import io.github.lightman314.lightmanscurrency.api.trader.rules.TradeRuleType;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeDataType;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeDirection;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.price.TradePrice;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCFancyPacketTypes;
import io.github.lightman314.lightmanscurrency.features.trader.item.TradeItem;

import java.util.List;
import java.util.Map;

public class ItemTradeData extends AbstractItemTradeData<TradeItem> {

    private static final MapCodec<ItemTradeData> MAP_CODEC = buildCodec(ItemTradeData::new);
    public static final Codec<ItemTradeData> CODEC = MAP_CODEC.codec();

    public static final TradeDataType<ItemTradeData> TYPE = new TradeDataType<>(MAP_CODEC);

    public ItemTradeData() {}
    protected ItemTradeData(TradePrice price,TradeDirection direction, List<TradeItem> sellItems, Map<TradeRuleType<?>, TradeRule> ruleMap) {
        super(price,direction,sellItems,ruleMap);
    }

    @Override
    protected TradeItem createDummyTradeItem() { return new TradeItem(); }

    @Override
    protected Codec<TradeItem> getTradeItemCodec() { return TradeItem.CODEC; }
    @Override
    protected Codec<List<TradeItem>> getLenientListCodec() { return TradeItem.LENIENT_LIST_CODEC; }
    @Override
    protected FancyPacketType<TradeItem> getTradeItemPacket() { return LCFancyPacketTypes.TRADE_ITEM.get(); }
    @Override
    public TradeDataType<?> getType() { return TYPE; }

}
