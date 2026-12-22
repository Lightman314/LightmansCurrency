package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons;

import dan200.computercraft.api.lua.LuaException;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNodeType;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;
import java.util.function.Function;

public abstract class TraderNodeMethods<T extends TraderNode> extends TraderMethods {

    public final TraderNodeType<T> type;
    public TraderNodeMethods(AbstractTraderPeripheral peripheral, TraderNodeType<T> type) {
        super(peripheral);
        this.type = type;
    }

    @Override
    public final Identifier getType() { return this.type == null ? LCApi.id("null") : this.type.getKey().withPrefix("lc_node_"); }

    public static String typeKey(TraderNodeType<?> type) { return LCPeripheral.typeString(type.getKey().withPrefix("lc_node_")); }

    protected final T getNode() throws LuaException {
        TraderData trader = this.getTrader();
        T node = trader.getNode(this.type);
        if(node == null)
            throw new LuaException("An unexpected error occurred trying to get the traders data!");
        return node;
    }
    @Nullable
    protected final T safeGetNode() {
        try {
            return this.getNode();
        } catch (LuaException ignored) { return null; }
    }

    public static <T extends TraderNode> Source simpleSource(TraderNodeType<T> type,Function<AbstractTraderPeripheral,TraderNodeMethods<T>> factory) {
        return (p,builder) -> {
            if(p.hasNode(type))
                builder.accept(factory.apply(p));
        };
    }



}
