package io.github.lightman314.lightmanscurrency.api.ejection.validation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.github.lightman314.lightmanscurrency.api.LCRegistries;
import net.minecraft.world.item.ItemStack;

public abstract class EjectionDataValidator {

    public static final Codec<EjectionDataValidator> CODEC = LCRegistries.Misc.EJECTION_VALIDATOR.byNameCodec()
            .dispatch(EjectionDataValidator::getType,EjectionDataValidatorType::codec);

    public static EjectionDataValidator empty() { return EmptyValidator.INSTANCE; }

    public abstract boolean clearItem(ItemStack item);

    public boolean isEmpty() { return this instanceof EmptyValidator; }

    public abstract EjectionDataValidatorType<?> getType();

    private static final class EmptyValidator extends EjectionDataValidator {

        private static final EmptyValidator INSTANCE = new EmptyValidator();
        private static final EjectionDataValidatorType<EmptyValidator> TYPE = new EjectionDataValidatorType<>(MapCodec.unit(INSTANCE));

        @Override
        public boolean clearItem(ItemStack item) { return false; }
        @Override
        public EjectionDataValidatorType<?> getType() { return TYPE; }
    }

}
