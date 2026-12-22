package io.github.lightman314.lightmanscurrency.features.trader.item;

import io.github.lightman314.lightmanscurrency.api.trader.nodes.NodeCollector;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.CustomerTrackingNode;

public class FreezerTraderType extends ItemTraderType {

    @Override
    protected void addAdditionalNodes(NodeCollector collector) {
        super.addAdditionalNodes(collector);
        collector.addNode(CustomerTrackingNode.TYPE);
    }
}
