package io.github.lightman314.lightmanscurrency.api.trader.trade.data.price;

import io.github.lightman314.lightmanscurrency.api.trader.trade.TradeContext;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeDirection;

import java.util.Set;

public abstract class SaleOnlyTradePrice extends TradePrice {

    @Override
    public final Set<TradeDirection> supportedTradeTypes() { return SALE_ONLY_SET; }

    @Override
    public final long getAvailableStock(TradeContext context) { return 0; }

    @Override
    protected final TransferResult transferFromTraderToCustomer(TradeContext context) {
        //We do not support transfers from trader to customer
        return TransferResult.FAILED_TO_TAKE;
    }

}
