package io.github.lightman314.lightmanscurrency.integration.computercraft.events;

import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.Event;

import java.util.List;

public class PeripheralMethodsEvent extends Event {

    private final LCPeripheral peripheral;
    public LCPeripheral getPeripheral() { return this.peripheral; }
    public String getPeripheralType() { return this.peripheral.getType(); }
    public List<String> getPeripheralTypes() { return this.peripheral.getTypeList(); }
    public boolean isType(String type) { return this.peripheral.isType(type); }
    private final LCPeripheralMethod.Registration registration;

    public PeripheralMethodsEvent(LCPeripheral peripheral,LCPeripheralMethod.Registration registration) {
        this.peripheral = peripheral;
        this.registration = registration;
    }

    public LCPeripheralMethod.Registration getRegistration(String modid) { return this.registration.forChild(modid + "_"); }
    public LCPeripheralMethod.Registration getRegistration(Identifier entry) { return this.registration.forChild(entry); }

}
