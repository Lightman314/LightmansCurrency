package io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.paygate;

import dan200.computercraft.api.lua.LuaException;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.builtin.WorldNode;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.blocks.PaygateBlockEntity;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.nodes.PaygateTradesNode;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.trade.PaygateTradeData;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.AccessTrackingPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.LCPeripheralMethod;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.AbstractTraderPeripheral;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.builtin.paygate.trade.PaygateTradeWrapper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.trader.addons.TradeOfferNodeMethods;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PaygateTradeNodeMethods extends TradeOfferNodeMethods<PaygateTradeData,PaygateTradesNode> {

    public PaygateTradeNodeMethods(AbstractTraderPeripheral peripheral) { super(peripheral,PaygateTradesNode.TYPE); }

    @Override
    protected AccessTrackingPeripheral createTradeWrapper(int index) throws LuaException {
        return new PaygateTradeWrapper(this.getSource(index,PaygateTradeData.class));
    }

    @Nullable
    private PaygateBlockEntity safeGetBlockEntity() {
        TraderData trader = this.peripheral.safeGetTrader();
        if(trader == null)
            return null;
        WorldNode node = trader.getNode(WorldNode.TYPE);
        if(node == null)
            return null;
        ResourceKey<Level> level = node.getPosition().getDimension();
        if(level == null)
            return null;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if(server == null)
            return null;
        if(node.getBlockEntity(server.getLevel(level)) instanceof PaygateBlockEntity be)
            return be;
        return null;
    }
    private PaygateBlockEntity getBlockEntity() throws LuaException{
        PaygateBlockEntity be = this.safeGetBlockEntity();
        if(be == null)
            throw new LuaException("An unexpected error occurred attempting to access the Paygate!");
        return be;
    }

    public LCLuaTable getRedstoneState() throws LuaException {
        PaygateBlockEntity be = this.getBlockEntity();
        LCLuaTable table = new LCLuaTable();
        Set<Direction> unusedSides = new HashSet<>(List.of(Direction.values()));
        for(PaygateBlockEntity.OutputVisibilityData data : be.getVisibilityData()) {
            LCLuaTable entry = new LCLuaTable();
            if(data.name().isPresent())
                entry.put("name",data.name().get());
            entry.put("power",data.power());
            entry.put("timer",data.timer());
            for(Direction side : data.sides()){
                table.put(side.toString(),entry);
                unusedSides.remove(side);
            }
        }
        for(Direction side : unusedSides)
            table.put(side.toString(),new LCLuaTable());
        return table;
    }

    @Override
    public void registerNodeMethods(LCPeripheralMethod.Registration registration) {
        super.registerNodeMethods(registration);
        registration.register(LCPeripheralMethod.builder("getRedstoneState").simple(this::getRedstoneState));
    }

}