package io.github.lightman314.lightmanscurrency.api.trader.world.menu.customer;

import io.github.lightman314.lightmanscurrency.api.money.OverflowHandler;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderSource;
import io.github.lightman314.lightmanscurrency.api.trader.trade.TradeContext;
import io.github.lightman314.lightmanscurrency.api.world.menu.tabbed.ISortedTab;
import io.github.lightman314.lightmanscurrency.api.world.menu.tabbed.MenuTab;

import javax.annotation.Nullable;

public abstract class TraderCustomerTab extends MenuTab<AbstractTabbedCustomerMenu> implements TraderAccess, ISortedTab {

    public static final int SLOT_OFFSET = AbstractTabbedCustomerMenu.SLOT_OFFSET;

    @Override
    public final TraderSource getTraderSource() { return this.getMenu().getTraderSource(); }

    public TraderCustomerTab(AbstractTabbedCustomerMenu menu) {
        super(menu);
    }

    public void buildContext(TradeContext.Builder builder) { }

    @Nullable
    public OverflowHandler.Modifier buildPlayerOverflowModifier() { return null; }

    @Override
    public int getTabSortPriority() { return 0; }

}