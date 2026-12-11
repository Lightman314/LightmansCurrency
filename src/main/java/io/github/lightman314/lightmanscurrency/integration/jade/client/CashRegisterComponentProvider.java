package io.github.lightman314.lightmanscurrency.integration.jade.client;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.IDisplayNode;
import io.github.lightman314.lightmanscurrency.features.cash_register.CashRegisterBlock;
import io.github.lightman314.lightmanscurrency.features.cash_register.CashRegisterBlockEntity;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.config.IPluginConfig;

import java.util.List;

public class CashRegisterComponentProvider implements IBlockComponentProvider {

    public static final Identifier ID = LCApi.id("cash_register");
    public static final Identifier CONFIG_LIMIT = LCApi.id("cash_register.limit");

    public static void register(IWailaClientRegistration registration) {
        //Register self and the config option
        registration.registerBlockComponent(new CashRegisterComponentProvider(),CashRegisterBlock.class);
        registration.addConfig(CONFIG_LIMIT,6,1,64,true);
        //Mark this as a client-only compatible feature
        registration.markAsClientFeature(ID);
        registration.markAsClientFeature(CONFIG_LIMIT);
    }

    @Override
    public Identifier getUid() { return ID; }

    @Override
    public void appendTooltip(ITooltip tooltip,BlockAccessor accessor,IPluginConfig config) {
        if(accessor.getBlockEntity() instanceof CashRegisterBlockEntity be) {
            List<TraderData> traders = be.getTraders();
            if(traders.isEmpty())
                tooltip.add(CashRegisterBlockEntity.MESSAGE_NOT_LINKED.get());
            else {
                if(traders.size() > config.getInt(CONFIG_LIMIT))
                    tooltip.add(CashRegisterBlockEntity.TOOLTIP_LINKED_TO_TRADERS.get(traders.size()));
                else {
                    for(TraderData trader : traders)
                        tooltip.add(IDisplayNode.getTraderTitle(trader));
                }
            }
        }
    }

}