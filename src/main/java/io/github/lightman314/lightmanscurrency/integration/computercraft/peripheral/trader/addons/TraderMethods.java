package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.IRegistryAccess;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.permissions.Permission;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public abstract class TraderMethods implements ISidedContext, IRegistryAccess {

    protected final AbstractTraderPeripheral peripheral;
    public TraderMethods(AbstractTraderPeripheral peripheral) { this.peripheral = peripheral; }

    public abstract Identifier getType();

    public void addToTypes(Consumer<String> builder) {
        builder.accept(LCPeripheral.typeString(this.getType()));
    }

    @Override
    public final boolean isClient() { return this.peripheral.isClient(); }
    @Override
    public final boolean isServer() { return this.peripheral.isServer(); }

    @Override
    public final HolderLookup.Provider registryAccess() { return this.peripheral.registryAccess(); }

    public final <P> P getPermission(IComputerAccess computer, Permission<P> permission) { return this.peripheral.getPermissionValue(computer,permission); }

    protected final PlayerReference getFakePlayer(IComputerAccess computerAccess) { return this.peripheral.getFakePlayer(computerAccess); }
    protected final TraderData getTrader() throws LuaException { return this.peripheral.getTrader(); }
    @Nullable
    protected final TraderData safeGetTrader() { return this.peripheral.safeGetTrader(); }

    public abstract void registerNodeMethods(LCPeripheralMethod.Registration registration);

    public interface Source {
        void addTraderNodeMethods(AbstractTraderPeripheral peripheral, Consumer<TraderNodeMethods<?>> builder);
    }

}
