package io.github.lightman314.lightmanscurrency.integration.computercraft;

import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = LCApi.MODID,depends = "computercraft")
public class LCComputercraft {

    public LCComputercraft(IEventBus modbus) {
        try {
            LCComputerHelper.setup(modbus);
        } catch (Exception exception) {
            LightmansCurrency.LogError("Error initializing CC compat!",exception);
        }
    }

}
