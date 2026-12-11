package io.github.lightman314.lightmanscurrency.integration.jade;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.blocks.PaygateBlock;
import io.github.lightman314.lightmanscurrency.integration.jade.client.*;
import io.github.lightman314.lightmanscurrency.integration.jade.common.*;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin(LCApi.MODID)
public class LCJadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        //Register Trader Display
        TraderComponentProvider.register(registration);
        //Register Paygate Display
        registration.registerBlockComponent(new PaygateComponentProvider(),PaygateBlock.class);
        //Cash Register Paygate Display
        CashRegisterComponentProvider.register(registration);
    }

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(PaygateDataProvider.INSTANCE,PaygateBlock.class);
    }

}