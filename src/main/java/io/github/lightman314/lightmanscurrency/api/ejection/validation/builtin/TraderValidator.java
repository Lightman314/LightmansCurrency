package io.github.lightman314.lightmanscurrency.api.ejection.validation.builtin;

import com.mojang.serialization.Codec;
import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.ejection.validation.EjectionDataValidator;
import io.github.lightman314.lightmanscurrency.api.ejection.validation.EjectionDataValidatorType;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderState;
import io.github.lightman314.lightmanscurrency.api.trader.data_components.StoredTrader;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.IDisplayNode;
import io.github.lightman314.lightmanscurrency.core.LCDataComponents;
import net.minecraft.world.item.ItemStack;

public class TraderValidator extends EjectionDataValidator {

    public static final EjectionDataValidatorType<TraderValidator> TYPE = new EjectionDataValidatorType<>(
            Codec.LONG.fieldOf("traderID")
                    .xmap(TraderValidator::new,v -> v.traderID));

    private final long traderID;
    public TraderValidator(long traderID) { this.traderID = traderID; }
    public TraderValidator(TraderData trader) { this(trader.getID()); }

    @Override
    public boolean clearItem(ItemStack item) {
        StoredTrader storedTrader = item.get(LCDataComponents.STORED_TRADER);
        if(storedTrader != null) {
            TraderData trader = LCApi.getTraderAPI().getTrader(ISidedContext.LOGICAL_SERVER,this.traderID);
            //The trader should no longer be allowed in the ejected data if the trader is not in the "ejected" state
            if(trader != null && trader.getState() != TraderState.EJECTED) {
                LightmansCurrency.LogInfo("Clearing ejected trader item that contains " + IDisplayNode.getTraderName(trader).getString() + " since it's no longer in an ejected state!");
                return true;
            }
        }
        return false;
    }

    @Override
    public EjectionDataValidatorType<?> getType() { return TYPE; }

}