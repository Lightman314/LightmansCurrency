package io.github.lightman314.lightmanscurrency.api.ejection.validation;

import com.mojang.serialization.MapCodec;
import io.github.lightman314.lightmanscurrency.api.helpers.registry.AbstractType;
import net.minecraft.core.Registry;

public final class EjectionDataValidatorType<T extends EjectionDataValidator> extends AbstractType.WithCodec<T, EjectionDataValidatorType<?>> {

    public EjectionDataValidatorType(MapCodec<T> codec) { super(codec); }

    @Override
    protected Registry<EjectionDataValidatorType<?>> getRegistry() { return null; }

    @Override
    protected String getName() { return "EjectionValidation"; }
}
