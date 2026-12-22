package io.github.lightman314.lightmanscurrency.core.lightmanscurrency;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.LCRegistries;
import io.github.lightman314.lightmanscurrency.api.ejection.validation.EjectionDataValidator;
import io.github.lightman314.lightmanscurrency.api.ejection.validation.EjectionDataValidatorType;
import io.github.lightman314.lightmanscurrency.api.ejection.validation.builtin.TraderValidator;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class LCEjectionValidators {
    private LCEjectionValidators() {}

    public static final DeferredRegister<EjectionDataValidatorType<?>> REGISTER = DeferredRegister.create(LCRegistries.Misc.EJECTION_VALIDATOR,LCApi.MODID);

    static {
        register("none",EjectionDataValidator.empty().getType());
        register("trader",TraderValidator.TYPE);
    }

    private static void register(String name,EjectionDataValidatorType<?> type) {
        REGISTER.register(name,() -> type);
    }


}
