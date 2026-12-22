package io.github.lightman314.lightmanscurrency.integration.computercraft.data;

import java.util.*;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.helpers.data.PlayerReference;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.money.resource.MoneyResourceHandler;
import io.github.lightman314.lightmanscurrency.api.money.values.FlexibleMoneyValue;
import io.github.lightman314.lightmanscurrency.api.money.values.MoneyValue;
import io.github.lightman314.lightmanscurrency.api.money.values.parsing.MoneyValueParser;
import io.github.lightman314.lightmanscurrency.api.trader.trade.TradeCustomer;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.price.TradePrice;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.price.builtin.MoneyPrice;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.player.Player;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaTable;
import dan200.computercraft.api.lua.LuaValues;

import javax.annotation.Nullable;


public class LCLuaTable implements LuaTable<Object, Object> {

    private final Map<Object, Object> map;

    public LCLuaTable() { this.map = new HashMap<>(); }
    public LCLuaTable(Map<?, ?> map) { this.map = new HashMap<>(map); }

    public boolean isList() { return this.length() > 0; }

    public LCLuaTable copy() { return new LCLuaTable(this.map); }

    public static <T> Object fromCustom(T value, Codec<T> codec,HolderLookup.Provider registryAccess) throws LuaException {
        return codec.encodeStart(registryAccess.createSerializationContext(TableOps.INSTANCE),value).getOrThrow(LuaException::new);
    }

    //Unique to LC
    public static LCLuaTable fromTag(CompoundTag compound)
    {
        LCLuaTable table = new LCLuaTable();
        for(String key : compound.keySet())
        {
            Tag tag = compound.get(key);
            table.put(key,parseTag(compound.get(key)));
        }
        return table;
    }

    public static <T> Object fromValue(T value,Codec<T> codec,HolderLookup.Provider registryAccess) throws LuaException
    {
        DynamicOps<Object> ops = registryAccess.createSerializationContext(TableOps.INSTANCE);
        return codec.encodeStart(ops,value).getOrThrow(LuaException::new);
    }

    public static <T> LCLuaTable fromValueAsTable(T value,Codec<T> codec,HolderLookup.Provider registryAccess) throws LuaException
    {
        Object result = fromValue(value,codec,registryAccess);
        if(result instanceof LCLuaTable table)
            return table;
        if(result instanceof Map<?,?> map)
            return new LCLuaTable(map);
        LCLuaTable table = new LCLuaTable();
        table.put("data",result);
        return table;
    }

    public static CompoundTag toTag(Map<?,?> table)
    {
        CompoundTag tag = new CompoundTag();
        for(Object key : table.keySet())
        {
            if(key instanceof String k)
            {
                Tag t = parseObject(table.get(k));
                if(t != null)
                    tag.put(k,t);
            }
        }
        return tag;
    }

    public static Object parseTag(Tag tag)
    {
        if(tag instanceof ByteArrayTag t)
            return fromArray(t.getAsByteArray());
        if(tag instanceof ByteTag t)
            return t.value();
        if(tag instanceof CompoundTag t)
            return fromTag(t);
        if(tag instanceof DoubleTag t)
            return t.value();
        if(tag instanceof FloatTag t)
            return t.value();
        if(tag instanceof IntArrayTag t)
            return fromArray(t.getAsIntArray(),true);
        if(tag instanceof IntTag t)
            return t.value();
        if(tag instanceof ListTag t)
        {
            List<Object> result = new ArrayList<>();
            for (Tag value : t)
                result.add(parseTag(value));
            return fromList(result);
        }
        if(tag instanceof LongArrayTag t)
            return fromArray(t.getAsLongArray());
        if(tag instanceof LongTag t)
            return t.value();
        if(tag instanceof ShortTag t)
            return t.value();
        if(tag instanceof StringTag t)
            return t.value();
        LightmansCurrency.LogDebug("Unknown Tag type received " + tag.getClass().getName());
        return null;
    }

    public static LCLuaTable fromArray(byte[] array)
    {
        Object[] newArray = new Object[array.length];
        for(int i = 0; i < array.length; ++i)
            newArray[i] = array[i];
        return fromArray(newArray);
    }

    public static Object fromArray(int[] array,boolean uuidTest)
    {
        if(uuidTest && array.length == 4)
            return UUIDUtil.uuidFromIntArray(array).toString();
        Object[] newArray = new Object[array.length];
        for(int i = 0; i < array.length; ++i)
            newArray[i] = array[i];
        return fromArray(newArray);
    }

    public static LCLuaTable fromArray(long[] array)
    {
        Object[] newArray = new Object[array.length];
        for(int i = 0; i < array.length; ++i)
            newArray[i] = array[i];
        return fromArray(newArray);
    }

    public static LCLuaTable fromArray(Object[] array)
    {
        LCLuaTable table = new LCLuaTable();
        for(int i = 0; i < array.length; ++i)
            table.put(i + 1,array[i]);
        return table;
    }

    public static LCLuaTable fromList(List<?> list)
    {
        LCLuaTable table = new LCLuaTable();
        for(Object o : list)
            table.add(o);
        for(int i = 0; i < list.size(); ++i)
            table.put(i + 1,list.get(i));
        return table;
    }

    @Nullable
    public static Tag parseObject(Object object)
    {
        if(object instanceof byte[] ba)
            return new ByteArrayTag(ba);
        if(object instanceof Byte b)
            return ByteTag.valueOf(b);
        if(object instanceof Map<?,?> map)
        {
            Set<?> keys = map.keySet();
            if(keys.isEmpty())
                return new CompoundTag();
            if(isStringKey(keys))
                return toTag(map);
            else if(isIntKey(keys))
                return toListTag(map);
        }
        if(object instanceof Double d)
            return DoubleTag.valueOf(d);
        if(object instanceof Float f)
            return FloatTag.valueOf(f);
        if(object instanceof int[] ia)
            return new IntArrayTag(ia);
        if(object instanceof Integer i)
            return IntTag.valueOf(i);
        if(object instanceof List<?> list)
        {
            ListTag result = new ListTag();
            for(Object value : list)
                result.add(parseObject(value));
            return result;
        }
        if(object instanceof long[] la)
            return new LongArrayTag(la);
        if(object instanceof Long l)
            return LongTag.valueOf(l);
        if(object instanceof Short s)
            return ShortTag.valueOf(s);
        if(object instanceof String s)
        {
            //Attempt to undo UUID to String conversion
            try {
                UUID uuid = UUID.fromString(s);
                return new IntArrayTag(UUIDUtil.uuidToIntArray(uuid));
            } catch (IllegalArgumentException ignored) {}
            return StringTag.valueOf(s);
        }
        //Just in case tables always parse as arrays
        if(object instanceof Object[] oa)
        {
            ListTag result = new ListTag();
            for(Object value : oa)
                result.add(parseObject(value));
            return result;
        }
        return null;
    }

    private static Tag toListTag(Map<?,?> map)
    {
        ListTag result = new ListTag();
        List<Tag> backingList = new ArrayList<>();
        int type = 0;
        for(Object key : map.keySet())
        {
            if(key instanceof Number n)
            {
                int index = n.intValue();
                //If the index is invalid, ignore the entry
                if(index < 1)
                    continue;
                while(backingList.size() < index)
                    backingList.add(null);
                Tag newEntry = parseObject(map.get(key));
                //Confirm no conflicting types were added
                if(type == 0)
                    type = newEntry.getId();
                else
                {
                    //Cannot parse anything anyway so stop trying
                    if(type != newEntry.getId())
                        return result;
                }
                //Add to backing list
                backingList.set(index - 1,newEntry);
            }
        }
        if(backingList.stream().anyMatch(Objects::isNull))
            return result;
        if(type == Tag.TAG_BYTE)
        {
            //Turn into byte array
            try {
                byte[] array = new byte[backingList.size()];
                for(int i = 0; i < backingList.size(); ++i)
                    array[i] = ((NumericTag)backingList.get(i)).byteValue();
                return new ByteArrayTag(array);
            } catch (ClassCastException ignored) {}
        }
        if(type == Tag.TAG_INT)
        {
            //Turn into int array
            try {
                int[] array = new int[backingList.size()];
                for(int i = 0; i < backingList.size(); ++i)
                    array[i] = ((NumericTag)backingList.get(i)).intValue();
                return new IntArrayTag(array);
            } catch (ClassCastException ignored) {}
        }
        if(type == Tag.TAG_LONG)
        {
            //Turn into long array
            try {
                long[] array = new long[backingList.size()];
                for(int i = 0; i < backingList.size(); ++i)
                    array[i] = ((NumericTag)backingList.get(i)).longValue();
                return new LongArrayTag(array);
            } catch (ClassCastException ignored) {}
        }
        result.addAll(backingList);
        return result;
    }

    private static boolean isStringKey(Set<?> set) { return set.stream().allMatch(key -> key instanceof String); }

    private static boolean isIntKey(Set<?> set) { return set.stream().allMatch(key -> key instanceof Number); }

    public static LCLuaTable fromMoney(MoneyValue value,HolderLookup.Provider registryAccess) throws LuaException {
        LCLuaTable table = new LCLuaTable();
        table.put("type",value.getKey().toString());
        table.put("numeric",value.getInternalValue());
        table.put("text",value.getString("Empty"));
        table.put("data",fromValue(value,MoneyValue.CODEC,registryAccess));
        table.put("arg",MoneyValueParser.writeParsable(value));
        return table;
    }

    public static LCLuaTable fromMoney(FlexibleMoneyValue value,HolderLookup.Provider registryAccess) throws LuaException {
        LCLuaTable table = fromMoney(value.value,registryAccess);
        if(value.negative)
            table.put("negative",value.negative);
        return table;
    }

    public static LCLuaTable fromMoney(MoneyResourceHandler values,HolderLookup.Provider registryAccess) throws LuaException
    {
        LCLuaTable table = new LCLuaTable();
        for(MoneyValue value : values.getAllResources())
            table.put(value.getKey().toString(),fromMoney(value,registryAccess));
        return table;
    }

    public static LCLuaTable fromPrice(TradePrice price,HolderLookup.Provider registryAccess) throws LuaException {
        if(price instanceof MoneyPrice moneyPrice) {
            //Perform normal money-price shenanigans here
            LCLuaTable table = fromMoney(moneyPrice.getPrice(),registryAccess);
            table.put("price_type",MoneyPrice.TYPE.getKey().toString());
            return table;
        }
        else {
            LCLuaTable table = fromValueAsTable(price,TradePrice.CODEC,registryAccess);
            Object old = table.remove("type");
            if(old != null)
                table.put("price_type",old);
            return table;
        }
    }

    public static LCLuaTable fromPlayer(Player player) { return fromPlayer(PlayerReference.of(player)); }
    public static LCLuaTable fromPlayer(PlayerReference player) {
        LCLuaTable table = new LCLuaTable();
        table.put("name",player.getName(ISidedContext.LOGICAL_SERVER));
        table.put("id",player.id);
        return table;
    }
    public static LCLuaTable fromCustomer(TradeCustomer customer) {
        LCLuaTable table = fromPlayer(customer.asReference());
        table.put("type",customer.getType().toString());
        return table;
    }

    public boolean getBoolean(String key) throws LuaException {
        Object value = get(key);

        if (!(value instanceof Boolean))
            throw LuaValues.badField(key, "boolean", LuaValues.getType(value));

        return (Boolean) value;
    }

    public String getString(String key) throws LuaException {
        Object value = get(key);

        if (!(value instanceof String))
            throw LuaValues.badField(key, "string", LuaValues.getType(value));

        return (String) value;
    }

    public LCLuaTable getTable(String key) throws LuaException {
        Object value = get(key);

        if (!(value instanceof Map<?, ?>))
            throw LuaValues.badField(key, "table", LuaValues.getType(value));

        return new LCLuaTable((Map<?, ?>) value);
    }

    public Optional<Boolean> getOptBoolean(String key) throws LuaException {
        Object value = get(key);

        if (value == null)
            return Optional.empty();

        if (!(value instanceof Boolean))
            throw LuaValues.badField(key, "boolean", LuaValues.getType(value));

        return Optional.of((Boolean) value);
    }

    public Set<String> stringKeySet() throws LuaException {
        Set<String> stringSet = new HashSet<>();

        for (Object key : keySet()) {
            if (!(key instanceof String))
                throw new LuaException("key " + key + " is not string (got " + LuaValues.getType(key) + ")");

            stringSet.add((String) key);
        }

        return Collections.unmodifiableSet(stringSet);
    }

    public Collection<LCLuaTable> tableValues() throws LuaException {
        List<LCLuaTable> tables = new ArrayList<>();

        for (int i = 1; i <= size(); i++) {
            Object value = get((double) i);

            if (!(value instanceof Map<?, ?>))
                throw new LuaException("value " + value + " is not table (got " + LuaValues.getType(value) + ")");

            tables.add(new LCLuaTable((Map<?, ?>) value));
        }

        return Collections.unmodifiableList(tables);
    }

    public Map<Object, Object> getMap() {
        return map;
    }

    @Nullable
    @Override
    public Object put(Object key, Object value) { return this.map.put(key, value); }

    public void add(Object object) { this.put((double)(this.length() + 1),object); }

    @Override
    public int size() { return map.size(); }

    @Override
    public boolean isEmpty() { return map.isEmpty(); }

    @Override
    public boolean containsKey(Object o) { return map.containsKey(o); }

    @Override
    public boolean containsValue(Object o) { return map.containsValue(o); }

    @Override
    public Object get(Object o) {
        return map.get(o);
    }

    @Override
    public Set<Object> keySet() {
        return map.keySet();
    }

    @Override
    public Collection<Object> values() {
        return map.values();
    }

    @Override
    public Set<Entry<Object, Object>> entrySet() {
        return map.entrySet();
    }

}