package io.github.lightman314.lightmanscurrency.integration.computercraft.apis;

import dan200.computercraft.api.lua.*;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.IRegistryAccess;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.helpers.resource.NormalItemStorage;
import io.github.lightman314.lightmanscurrency.api.money.resource.MoneyResourceHandler;
import io.github.lightman314.lightmanscurrency.api.money.values.FlexibleMoneyValue;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCArgumentHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.data.LCLuaTable;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class LuaMoneyAPI implements ILuaAPI, IRegistryAccess {

    public static final ILuaAPIFactory FACTORY = LuaMoneyAPI::new;

    private final IComputerSystem computer;
    private LuaMoneyAPI(IComputerSystem computer) {
        this.computer = computer;
    }

    @Override
    public HolderLookup.Provider registryAccess() { return this.computer.getLevel().registryAccess(); }

    @Override
    public String[] getNames() { return new String[] { "lc_money" }; }

    @LuaFunction
    public LCLuaTable addMoney(IArguments args) throws LuaException
    {
        FlexibleMoneyValue val1 = LCArgumentHelper.parseFlexibleMoneyValue(args,0,this.registryAccess());
        FlexibleMoneyValue val2 = LCArgumentHelper.parseFlexibleMoneyValue(args,1,this.registryAccess());
        if(!val1.compatibleType(val2))
            throw new LuaException("Cannot add money of incompatible types!");
        return LCLuaTable.fromMoney(val1.addValue(val2),this.registryAccess());
    }

    @LuaFunction
    public LCLuaTable subtractMoney(IArguments args) throws LuaException
    {
        FlexibleMoneyValue val1 = LCArgumentHelper.parseFlexibleMoneyValue(args,0,this.registryAccess());
        FlexibleMoneyValue val2 = LCArgumentHelper.parseFlexibleMoneyValue(args,1,this.registryAccess());
        if(!val1.compatibleType(val2))
            throw new LuaException("Cannot add money of incompatible types!");
        return LCLuaTable.fromMoney(val1.subtractValue(val2),this.registryAccess());
    }

    @LuaFunction
    public LCLuaTable percentageOfMoney(IArguments args) throws LuaException
    {
        FlexibleMoneyValue val = LCArgumentHelper.parseFlexibleMoneyValue(args,0,this.registryAccess());
        int percentage = args.getInt(1);
        boolean roundUp = args.optBoolean(2,false);
        return LCLuaTable.fromMoney(val.percentageOfValue(percentage,roundUp),this.registryAccess());
    }

    @LuaFunction
    public LCLuaTable multiplyMoney(IArguments args) throws LuaException
    {
        FlexibleMoneyValue val = LCArgumentHelper.parseFlexibleMoneyValue(args,0,this.registryAccess());
        double mult = args.getFiniteDouble(1);
        return LCLuaTable.fromMoney(val.multiplyValue(mult),this.registryAccess());
    }

    @LuaFunction
    public LCLuaTable readInventoryValues(IArguments args) throws LuaException
    {
        List<ItemStack> list = LCArgumentHelper.parseBasicItems(args,0);
        NormalItemStorage storage = new NormalItemStorage(list.size());
        storage.copyFrom(list);
        MoneyResourceHandler wrapper = LCApi.getMoneyAPI().getContainersMoneyViewer(storage,ISidedContext.LOGICAL_SERVER,false);
        return LCLuaTable.fromMoney(wrapper,this.registryAccess());
    }
}