package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral;

import dan200.computercraft.api.lua.*;
import dan200.computercraft.api.peripheral.AttachedComputerSet;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IDynamicPeripheral;
import dan200.computercraft.core.computer.GuardedLuaContext;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.IRegistryAccess;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.events.PeripheralMethodsEvent;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.NeoForge;
import org.apache.commons.lang3.mutable.MutableBoolean;

import java.util.ArrayList;
import java.util.List;

public abstract class LCPeripheral extends IRegistryAccess.WithHolder implements IDynamicPeripheral, ISidedContext {

    protected final AttachedComputerSet computers = new AttachedComputerSet();

    public List<String> getTypeList() {
        List<String> types = new ArrayList<>();
        types.add(this.getType());
        types.addAll(this.getAdditionalTypes());
        return types;
    }
    public LCLuaTable getTypes() { return LCLuaTable.fromList(this.getTypeList()); }

    @Override
    public final boolean isClient() { return false; }
    @Override
    public final boolean isServer() { return true; }

    public static String typeString(String key) { return typeString(LCApi.id(key)); }
    public static String typeString(Identifier key) {
        if(key.getNamespace().equals(LCApi.MODID))
            return key.getPath();
        return key.toString();
    }

    private boolean isTypeArg(IArguments args) throws LuaException { return this.isType(args.getString(0)); }
    public boolean isType(String queryType) { return this.getTypeList().contains(queryType); }

    protected boolean hasComputer(IComputerAccess computer) {
        MutableBoolean found = new MutableBoolean(false);
        this.computers.forEach(c -> { if(c == computer) found.setTrue(); });
        return found.get();
    }

    @Override
    public final void attach(IComputerAccess computer) {
        boolean wasEmpty = !this.computers.hasComputers();
        this.computers.add(computer);
        this.onAttachment(computer);
        if(wasEmpty)
            this.onFirstAttachment();
    }

    protected void onAttachment(IComputerAccess computer) {}
    protected void onFirstAttachment() {}

    @Override
    public final void detach(IComputerAccess computer) {
        this.computers.remove(computer);
        this.onDetachment(computer);
        if(!this.computers.hasComputers())
            this.onLastDetachment();
    }

    protected void onDetachment(IComputerAccess computer) {}
    protected void onLastDetachment() {}

    private List<LCPeripheralMethod> methods = null;
    protected abstract void registerMethods(LCPeripheralMethod.Registration registration);

    protected final void validateMethods() {
        if(this.methods == null) {
            LCPeripheralMethod.Registration registration = LCPeripheralMethod.Registration.create();
            //Register built-in methods
            registration.register(LCPeripheralMethod.builder("getType").simple(this::getType));
            registration.register(LCPeripheralMethod.builder("getTypes").simple(this::getTypes));
            registration.register(LCPeripheralMethod.builder("isType").withArgs(this::isTypeArg));
            //Register peripheral methods
            this.registerMethods(registration);
            //Allow addons to add methods via event
            NeoForge.EVENT_BUS.post(new PeripheralMethodsEvent(this,registration));
            //Collect the method list from the map values
            this.methods = registration.getResults();
            this.afterInitialization();
        }
    }

    protected void afterInitialization() {}

    private List<LCPeripheralMethod> getMethods() {
        this.validateMethods();
        return this.methods.stream().filter(LCPeripheralMethod::isAccessible).toList();
    }

    @Override
    public String[] getMethodNames() { return this.getMethods().stream().map(LCPeripheralMethod::getMethodName).toArray(String[]::new); }

    @Override
    public MethodResult callMethod(IComputerAccess computer,ILuaContext context,int methodIndex,IArguments args) throws LuaException {
        this.validateMethods();
        LCPeripheralMethod m = this.getMethods().get(methodIndex);
        //Copy the arguments for safekeeping
        IArguments argumentCopy = new ObjectArguments(args.getAll());
        return context.executeMainThreadTask(() -> m.execute(computer,argumentCopy));
    }

    public final Object asTable(IComputerAccess access) { return new LCPeripheralWrapper(this,access); }

    private record LCPeripheralWrapper(LCPeripheral peripheral,IComputerAccess computer) implements IDynamicLuaObject, GuardedLuaContext.Guard {

        @Override
        public boolean checkValid() { return this.peripheral.hasComputer(this.computer); }
        @Override
        public String[] getMethodNames() { return this.checkValid() ? this.peripheral.getMethodNames() : new String[]{}; }
        @Override
        public MethodResult callMethod(ILuaContext context,int index,IArguments args) throws LuaException {
            if(this.checkValid())
                return this.peripheral.callMethod(this.computer,context,index,args);
            else
                throw new LuaException("Peripheral is no longer mounted!");
        }

    }

}
