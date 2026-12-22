package io.github.lightman314.lightmanscurrency.integration.computercraft.data;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaValues;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.money.values.FlexibleMoneyValue;
import io.github.lightman314.lightmanscurrency.api.money.values.MoneyValue;
import io.github.lightman314.lightmanscurrency.api.money.values.parsing.MoneyValueParser;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.price.TradePrice;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.price.builtin.MoneyPrice;
import net.minecraft.IdentifierException;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

import java.util.*;

public class LCArgumentHelper {

    public static FlexibleMoneyValue parseFlexibleMoneyValue(IArguments args,int index,HolderLookup.Provider registryAcces) throws LuaException
    {
        if(Objects.equals(args.getType(index),"string"))
            return FlexibleMoneyValue.positive(parseMoneyValue(args,index,true,false,registryAcces));
        else
        {
            //Try to parse from map
            Map<?,?> table = args.getTable(index);
            boolean negative = Objects.equals(table.get("negative"),true);
            MoneyValue val = parseMoneyValue(args,index,true,false,registryAcces);
            return FlexibleMoneyValue.of(negative,val);
        }
    }

    public static MoneyValue parseMoneyValue(IArguments args,int index,boolean allowEmpty,boolean allowFree,HolderLookup.Provider registryAcces) throws LuaException
    {
        if(Objects.equals(args.getType(index), "string"))
        {
            try {
                //Try parse from money value argument
                return MoneyValueParser.parse(new StringReader(args.getString(index)),allowEmpty,allowFree);
            } catch (CommandSyntaxException ignored) { throw LuaValues.badArgumentOf(args,index,"money_value"); }
        }
        else
        {
            Map<?,?> table = args.getTable(index);
            //Get the "data" entry from a Money Value result if it's present
            if(table.get("data") instanceof Map<?,?> other)
                table = other;
            //Try to parse from map
            return parse(args,index,table,MoneyValue.LENIENT_CODEC,"money_value",registryAcces);
        }
    }

    public static TradePrice parseTradePrice(IArguments args,int index,HolderLookup.Provider registryAccess) throws LuaException {
        try {
            //Allow money value argument directly
            MoneyValue money = parseMoneyValue(args,index,true,true,registryAccess);
            return new MoneyPrice(money);
        } catch (LuaException ignored) {
            LCLuaTable table = new LCLuaTable(args.getTable(index));
            if(table.containsKey("price_type")) {
                //Move the "price_type" field back into the normal "type" field before attempting to parse directly
                table.put("type",table.get("price_type"));
                return parse(args,index,table,TradePrice.CODEC,"price",registryAccess);
            }
            throw LuaValues.badArgumentOf(args,index,"price");
        }
    }

    public static LuaException badEnumError(IArguments args,int index) throws LuaException { return new LuaException("bad argument #" + (index + 1) + " (unknown option " + args.getString(index) + ")");}

    public static PlayerReference parsePlayer(IArguments args,int index) throws LuaException {
        PlayerReference player = PlayerReference.of(ISidedContext.LOGICAL_SERVER,args.getString(0));
        if(player == null)
            throw LuaValues.badArgumentOf(args,index,"player");
        return player;
    }

    public static Identifier parseID(IArguments args,int index) throws LuaException { return parseID(args,index,"minecraft"); }
    public static Identifier parseID(IArguments args,int index,String defaultNamespace) throws LuaException
    {
        try {
            String string = args.getString(index);
            if(string.contains(":"))
                return Identifier.parse(string);
            return Identifier.fromNamespaceAndPath(defaultNamespace,string);
        } catch (IdentifierException e) { throw LuaValues.badArgumentOf(args,index,"id"); }
    }

    public static <T> T parseValue(IArguments args,int index,Registry<T> registry,String name) throws LuaException { return parseValue(args,index,"minecraft",registry,name); }
    public static <T> T parseValue(IArguments args,int index,String defaultNamespace,Registry<T> registry,String name) throws LuaException{
        try {
            Identifier id = parseID(args,index,defaultNamespace);
            return Objects.requireNonNull(registry.getValue(id));
        } catch (NullPointerException | LuaException ignored) { throw LuaValues.badArgumentOf(args,index,name); }
    }

    public static Component parseText(IArguments args,int index,HolderLookup.Provider registryAccess) throws LuaException {
        return parseCustom(args,index,ComponentSerialization.CODEC,"text",registryAccess);
    }

    public static ItemStack parseItem(IArguments args,int index,HolderLookup.Provider registryAccess) throws LuaException
    {
        if(Objects.equals(args.getType(index), "string"))
        {
            Identifier itemID = parseID(args,index);
            if(BuiltInRegistries.ITEM.containsKey(itemID))
                return new ItemStack(BuiltInRegistries.ITEM.getValue(itemID));
            throw LuaValues.badArgumentOf(args,index,"item");
        }
        else
        {
            Map<?,?> table = args.getTable(index);
            if(isBasicItemTable(table))
                return parseBasicItem(args,index,table);
            //Try to parse from map
            return parseCustom(args,index,ItemStack.OPTIONAL_CODEC,"item",registryAccess);
        }
    }

    public static FluidStack parseFluid(IArguments args,int index,HolderLookup.Provider registryAccess) throws LuaException
    {
        if(Objects.equals(args.getType(index), "string"))
        {
            Identifier fluidID = parseID(args,index);
            if(BuiltInRegistries.FLUID.containsKey(fluidID))
                return new FluidStack(BuiltInRegistries.FLUID.getValue(fluidID),FluidType.BUCKET_VOLUME);
            throw LuaValues.badArgumentOf(args,index,"fluid");
        }
        else
            return parseCustom(args,index,FluidStack.OPTIONAL_CODEC,"fluid",registryAccess);
    }

    public static <T> T parseCustom(IArguments args,int index,Codec<T> codec,String name,HolderLookup.Provider registryAccess) throws LuaException {
        return parse(args,index,args.get(index),codec,name,registryAccess);
    }
    private static <T> T parse(IArguments args,int index,Object object,Codec<T> codec,String name,HolderLookup.Provider registryAccess) throws LuaException {
        DynamicOps<Object> ops = registryAccess.createSerializationContext(TableOps.INSTANCE);
        try { return codec.decode(ops,object).getOrThrow().getFirst();
        } catch (IllegalStateException ignores) { throw LuaValues.badArgumentOf(args,index,name); }
    }

    public static boolean isBasicItemTable(Map<?,?> table) { return table.containsKey("name") && table.containsKey("count"); }

    public static List<ItemStack> parseBasicItems(IArguments args, int index) throws LuaException
    {
        Map<?,?> table = args.getTable(0);
        List<ItemStack> list = new ArrayList<>();
        if(table.containsKey("name") && table.containsKey("count"))
            list.add(parseBasicItem(args,index,table));
        else for(Object key : table.keySet())
        {
            if(table.get(key) instanceof Map<?,?> entry)
                list.add(parseBasicItem(args,index,entry));
            else
                throw LuaValues.badArgumentOf(args,index,"item");
        }
        return list;
    }

    public static ItemStack parseBasicItem(IArguments args, int index) throws LuaException { return parseBasicItem(args,index,args.getTable(index)); }
    public static ItemStack parseBasicItem(IArguments args, int index, Map<?,?> table) throws LuaException
    {
        try {
            Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse((String)table.get("name")));
            int count = ((Number)table.get("count")).intValue();
            ItemStack stack = new ItemStack(item,count);
            //LCComputerHelper.modifyItemParsing(stack,table);
            return stack;
        } catch (ClassCastException | NullPointerException | IdentifierException e) {
            //LightmansCurrency.LogDebug("Failed parse",e);
            throw LuaValues.badArgumentOf(args,index,"item");
        }
    }

}