package io.github.lightman314.lightmanscurrency.core.lightmanscurrency;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.LCRegistries;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderType;
import io.github.lightman314.lightmanscurrency.features.trader.item.ArmorTraderType;
import io.github.lightman314.lightmanscurrency.features.trader.item.FreezerTraderType;
import io.github.lightman314.lightmanscurrency.features.trader.item.ItemTraderType;
import io.github.lightman314.lightmanscurrency.features.trader.item.TicketTraderType;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.PaygateTraderType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class LCTraderTypes {

    private LCTraderTypes() {}

    public static final DeferredRegister<TraderType> REGISTER = DeferredRegister.create(LCRegistries.Trader.TRADER_TYPES,LCApi.MODID);

    public static final DeferredHolder<TraderType,ItemTraderType> ITEM_TRADER = register("item_trader",new ItemTraderType());
    public static final DeferredHolder<TraderType,ItemTraderType> FREEZER = register("freezer",new FreezerTraderType());
    public static final DeferredHolder<TraderType,ArmorTraderType> ARMOR_DISPLAY = register("armor_display",new ArmorTraderType());
    public static final DeferredHolder<TraderType,TicketTraderType> TICKET_KIOSK = register("ticket_kiosk",new TicketTraderType());
    public static final DeferredHolder<TraderType,PaygateTraderType> PAYGATE = register("paygate",new PaygateTraderType());

    private static <T extends TraderType> DeferredHolder<TraderType,T> register(String name,T type) {
        return REGISTER.register(name,() -> type);
    }

}