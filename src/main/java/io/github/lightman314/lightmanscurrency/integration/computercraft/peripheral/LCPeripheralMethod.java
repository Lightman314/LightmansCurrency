package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IComputerAccess;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.*;

public final class LCPeripheralMethod {

    private String fullName;
    private final String name;
    private final String prefix;
    private void usePrefix() { this.fullName = this.prefix + this.name; }
    public String getMethodName() { return this.fullName; }
    private final Supplier<Boolean> accessible;
    public boolean isAccessible() { return this.accessible.get(); }
    private final LuaBiFunction<IComputerAccess,IArguments,Object[]> method;
    private LCPeripheralMethod(String name,String prefix,Supplier<Boolean> accessible, LuaBiFunction<IComputerAccess,IArguments,Object[]> method) {
        this.name = name;
        this.prefix = prefix;
        this.fullName = this.name;
        this.accessible = accessible;
        this.method = method;
    }

    private LCPeripheralMethod forceAttachPrefix(String prefix) {
        if(prefix.equals(this.prefix))
            return this;
        return new LCPeripheralMethod(this.name,prefix,this.accessible,this.method);
    }

    public Object[] execute(IComputerAccess computer,IArguments args) throws LuaException{
        Object[] result = this.method.apply(computer,args);
        if(result != null)
            return result;
        return new Object[]{};
    }

    public interface LuaConsumer<A> { void accept(A value) throws LuaException; }
    public interface LuaBiConsumer<A,B> { void accept(A value1,B value2) throws LuaException; }
    public interface LuaFunction<A,R> { @Nullable R apply(A value) throws LuaException; }
    public interface LuaBiFunction<A,B,R> { @Nullable R apply(A value1, B value2) throws LuaException; }
    public interface LuaSupplier<R> { @Nullable R get() throws LuaException; }
    public interface LuaRunnable { void run() throws LuaException; }

    public static Builder builder(String name) { return new Builder(name); }

    public static class Builder
    {
        private final String name;
        private String prefix = "";
        private Supplier<Boolean> accessible = () -> true;
        private LuaBiFunction<IComputerAccess,IArguments,Object[]> method = null;
        private Builder(String name) { this.name = name; }

        public Builder optionalPrefix(String prefix) { this.prefix = prefix; return this; }
        public Builder optionalPrefix(Identifier prefix) { return this.optionalPrefix(LCPeripheral.typeString(prefix) + "_"); }

        public Builder withAccess(Supplier<Boolean> canAccess) { this.accessible = canAccess; return this; }

        private Builder noReturn(LuaBiConsumer<IComputerAccess,IArguments> method) { this.method = (comp,args) -> { method.accept(comp,args); return null; }; return this; }
        private Builder singleReturn(LuaBiFunction<IComputerAccess,IArguments,Object> method) { this.method = (comp,args) -> new Object[] {method.apply(comp,args)}; return this; }

        public Builder withContext(LuaBiFunction<IComputerAccess,IArguments,Object> method) { return singleReturn(method); }
        public Builder withContext(LuaBiConsumer<IComputerAccess,IArguments> method) { return noReturn(method); }

        public Builder withContextOnly(LuaFunction<IComputerAccess,Object> method) { return singleReturn((comp,args) -> method.apply(comp)); }
        public Builder withContextOnly(LuaConsumer<IComputerAccess> method) { return noReturn((comp,args) -> method.accept(comp)); }

        public Builder withArgs(LuaFunction<IArguments,Object> method) { return singleReturn((comp,args) -> method.apply(args)); }
        public Builder withArgs(LuaConsumer<IArguments> method) { return noReturn((comp,args) -> method.accept(args)); }

        public Builder simple(LuaSupplier<Object> method) { return singleReturn((comp,args) -> method.get()); }
        public Builder simple(LuaRunnable method) { return noReturn((comp,args) -> method.run()); }

        public LCPeripheralMethod build() { return new LCPeripheralMethod(this.name,this.prefix,this.accessible,Objects.requireNonNull(this.method)); }

    }

    public interface Registration {
        static Registration create() { return new RegistrationImpl(); }
        static Registration forChild(Registration registration,String prefix) {
            if(prefix.isBlank())
                return registration;
            return new RegistrationChild(registration,prefix);
        }
        Registration forChild(String prefix);
        default Registration forChild(Identifier prefix) { return forChild(prefix + "_"); }
        @ApiStatus.Internal
        List<LCPeripheralMethod> getResults();
        void register(LCPeripheralMethod method);
        default void register(LCPeripheralMethod.Builder builder) { this.register(builder.build()); }
        default void remove(String method) { this.remove(method,""); }
        void remove(String method,String optionalPrefix);
    }

    private static final class RegistrationImpl implements Registration
    {
        private final Set<String> forcedPrefix = new HashSet<>();
        private final Map<String, LCPeripheralMethod> methodMap = new HashMap<>();
        private RegistrationImpl() { }

        @Override
        public Registration forChild(String prefix) { return Registration.forChild(this,prefix); }
        @Override
        public List<LCPeripheralMethod> getResults() { return new ArrayList<>(this.methodMap.values()); }
        @Override
        public void register(LCPeripheralMethod method) {
            String name = method.getMethodName();
            if(this.forcedPrefix.contains(name)) {
                method.usePrefix();
                name = method.getMethodName();
            }
            if(this.methodMap.containsKey(name)) {
                //Flag this method name as conflicting so that any future attempts to add it will also use their prefix
                this.forcedPrefix.add(name);
                //Get the original, remove it from the map, tell it to use its prefix, and then re-register it
                LCPeripheralMethod original = this.methodMap.get(name);
                original.usePrefix();
                this.methodMap.remove(name);
                this.register(original);
                //Force the new method to use its prefix as well and continue registration as normal
                method.usePrefix();
                name = method.getMethodName();
            }
            this.methodMap.put(name,method);
        }
        @Override
        public void register(LCPeripheralMethod.Builder builder) { this.register(builder.build()); }
        @Override
        public void remove(String method,String optionalPrefix) {
            this.methodMap.remove(method);
        }

    }

    private static final class RegistrationChild implements Registration {

        private final Registration registration;
        private final String prefix;
        private RegistrationChild(Registration registration,String prefix) {
            this.registration = registration;
            this.prefix = prefix;
        }

        @Override
        public Registration forChild(String prefix) {
            if(prefix.isBlank())
                return this;
            return forChild(this.prefix + "_" + prefix);
        }

        @Override
        public List<LCPeripheralMethod> getResults() { return this.registration.getResults(); }
        @Override
        public void register(LCPeripheralMethod method) { this.registration.register(method.forceAttachPrefix(this.prefix)); }
        @Override
        public void register(Builder builder) { this.registration.register(builder.optionalPrefix(this.prefix)); }
        @Override
        public void remove(String method) { this.registration.remove(method,this.prefix); }
        @Override
        public void remove(String method, String optionalPrefix) { this.registration.remove(method,optionalPrefix); }
    }

}