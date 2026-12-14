package io.github.lightman314.lightmanscurrency.features.trader.item;

import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNodeType;
import io.github.lightman314.lightmanscurrency.features.trader.item.nodes.AbstractItemTradesNode;
import io.github.lightman314.lightmanscurrency.features.trader.item.nodes.TicketTradesNode;

public class TicketTraderType extends AbstractItemTraderType {

    @Override
    protected TraderNodeType<? extends AbstractItemTradesNode<?>> getTradeNode() { return TicketTradesNode.TYPE; }

}