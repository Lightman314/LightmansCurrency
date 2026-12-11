package io.github.lightman314.lightmanscurrency.api.world.menu.slots;

import net.minecraft.world.inventory.Slot;

public interface ISlotBuilder {

    <T extends Slot> T addSlot(T slot);

}
