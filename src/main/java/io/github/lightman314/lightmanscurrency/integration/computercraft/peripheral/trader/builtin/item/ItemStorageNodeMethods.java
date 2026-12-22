package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.item;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import io.github.lightman314.lightmanscurrency.core.lightmanscurrency.LCPermissions;
import io.github.lightman314.lightmanscurrency.features.trader.item_common.ItemStorageNode;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.AccessTrackingPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TraderNodeMethods;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class ItemStorageNodeMethods extends TraderNodeMethods<ItemStorageNode> {

    public ItemStorageNodeMethods(AbstractTraderPeripheral peripheral) { super(peripheral,ItemStorageNode.TYPE); }

    public int getStorageStackLimit() throws LuaException { return this.getNode().getStorageCapacity(); }

    public Object getStorage(IComputerAccess computer) {
        return AccessTrackingPeripheral.wrapItemResources(computer,() -> this.getPermission(computer, LCPermissions.OPEN_STORAGE),this::safeGetStorage,this.peripheral);
    }

    private ResourceHandler<ItemResource> safeGetStorage() {
        ItemStorageNode node = this.safeGetNode();
        return node == null ? null : node.getStorage();
    }

    @Override
    public void registerNodeMethods(LCPeripheralMethod.Registration registration) {
        registration.register(LCPeripheralMethod.builder("getStorageStackLimit").simple(this::getStorageStackLimit));
        registration.register(LCPeripheralMethod.builder("getStorage").withContextOnly(this::getStorage));
    }

}