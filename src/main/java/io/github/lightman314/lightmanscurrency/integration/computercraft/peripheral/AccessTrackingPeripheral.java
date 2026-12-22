package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral;

import dan200.computercraft.api.peripheral.AttachedComputerSet;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IPeripheral;
import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.misc.ItemResourcePeripheral;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import javax.annotation.Nullable;
import javax.annotation.OverridingMethodsMustInvokeSuper;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public abstract class AccessTrackingPeripheral extends LCPeripheral{

    private final List<AccessTrackingPeripheral> children = new ArrayList<>();
    @Nullable
    private AccessTrackingPeripheral parent;
    public AccessTrackingPeripheral setParent(AccessTrackingPeripheral parent) {
        if(this.parent != null) {
            LightmansCurrency.LogWarning("Attemped to attach an access tracking perihperal to a second parent!",new Throwable());
            return this;
        }
        this.parent = parent;
        this.setRegistryAccess(this.parent);
        this.parent.children.add(this);
        //Manually trigger "onAttachment" code for new peripherals as they are attached
        this.getConnectedComputers().forEach(this::onAttachment);
        //Manually trigger "onFirstAttachment" code for new peripherals as they are attached
        if(this.getConnectedComputers().hasComputers())
            this.onFirstAttachment();
        return this;
    }

    @Override
    protected boolean hasComputer(IComputerAccess computer) {
        if(this.parent != null)
            return this.parent.hasComputer(computer);
        return super.hasComputer(computer);
    }

    protected boolean childStillValid(IPeripheral child) { return true; }
    protected final boolean stillValid() {
        if(this.parent == null)
            return true;
        return this.parent.childStillValid(this);
    }

    protected final void queueEvent(String event,Object... arguments) { this.getConnectedComputers().queueEvent(event,arguments); }
    protected final void queueEvent(String event,Function<IComputerAccess,Object[]> argumentBuilder) { this.getConnectedComputers().forEach(computer -> computer.queueEvent(event,argumentBuilder.apply(computer)));}

    protected final AttachedComputerSet getConnectedComputers() {
        if(this.parent != null)
            return this.parent.getConnectedComputers();
        return this.computers;
    }
    protected static String getComputerID(IComputerAccess computer) { return "computercraft#" + computer.getID(); }
    public final PlayerReference getFakePlayer(IComputerAccess computer) { return PlayerReference.dummy(getComputerID(computer)); }

    @Override
    @OverridingMethodsMustInvokeSuper
    protected void onFirstAttachment() {
        super.onFirstAttachment();
        for(AccessTrackingPeripheral child : this.children)
            child.onFirstAttachment();
    }

    @Override
    @OverridingMethodsMustInvokeSuper
    protected void onAttachment(IComputerAccess computer) {
        super.onAttachment(computer);
        for(AccessTrackingPeripheral child : this.children)
            child.onAttachment(computer);
    }

    @Override
    @OverridingMethodsMustInvokeSuper
    protected void onLastDetachment() {
        super.onLastDetachment();
        for(AccessTrackingPeripheral child : this.children)
            child.onLastDetachment();
    }

    @Override
    @OverridingMethodsMustInvokeSuper
    protected void onDetachment(IComputerAccess computer) {
        super.onDetachment(computer);
        for(AccessTrackingPeripheral child : this.children)
            child.onDetachment(computer);
    }

    public static Object wrapItemResources(IComputerAccess computer, BooleanSupplier canAccess, ResourceHandler<ItemResource> handler, AccessTrackingPeripheral parent) { return wrapItemResources(computer,canAccess,() -> handler,parent); }
    public static Object wrapItemResources(IComputerAccess computer,BooleanSupplier canAccess,Supplier<ResourceHandler<ItemResource>> handler,AccessTrackingPeripheral parent) {
        ItemResourcePeripheral p = new ItemResourcePeripheral(canAccess,handler);
        p.setParent(parent);
        return p.asTable(computer);
    }

    @Override
    public boolean equals(@Nullable IPeripheral peripheral) { return this == peripheral; }

    public static abstract class WithEventListeners extends AccessTrackingPeripheral {

        private final List<Consumer<? extends Event>> eventListeners = new ArrayList<>();

        @Override
        @OverridingMethodsMustInvokeSuper
        protected void onFirstAttachment() {
            super.onFirstAttachment();
            this.eventListeners.clear();
            this.registerEventListeners();
        }

        @Override
        @OverridingMethodsMustInvokeSuper
        protected void onLastDetachment() {
            super.onLastDetachment();
            List<Consumer<? extends Event>> listeners = List.copyOf(this.eventListeners);
            this.eventListeners.clear();;
            for(var listener : listeners) {
                NeoForge.EVENT_BUS.unregister(listener);
            }
        }

        protected abstract void registerEventListeners();

        protected final <T extends Event> void registerEventListener(Consumer<T> listener) { this.registerEventListener(listener,EventPriority.NORMAL); }
        protected final <T extends Event> void registerEventListener(Consumer<T> listener,EventPriority priority) { this.registerEventListener(listener,false,priority); }
        protected final <T extends Event> void registerEventListener(Consumer<T> listener,boolean receiveCancelled,EventPriority priority) {
            this.eventListeners.add(listener);
            NeoForge.EVENT_BUS.addListener(priority,receiveCancelled,listener);
        }

    }

}