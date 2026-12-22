package io.github.lightman314.lightmanscurrency.features.trader.item;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.codecs.CodecHelper;
import io.github.lightman314.lightmanscurrency.api.codecs.partial.SPart4;
import io.github.lightman314.lightmanscurrency.api.text.TextEntry;
import io.github.lightman314.lightmanscurrency.api.trader.trade.TradeContext;
import io.github.lightman314.lightmanscurrency.features.trader.item.requirements.ItemMatchRequirement;
import io.github.lightman314.lightmanscurrency.features.trader.item.requirements.ItemRequirement;
import io.github.lightman314.lightmanscurrency.features.trader.item.requirements.StackMatchRequirement;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.ResourceStack;
import org.apache.commons.lang3.NotImplementedException;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class TradeItem {

    public static final Codec<TradeItem> CODEC = RecordCodecBuilder.create(builder -> baseFields(builder).apply(builder, TradeItem::new));
    public static final Codec<TradeItem> LENIENT_CODEC = lenientCodec(CODEC,TradeItem::new);
    public static final Codec<List<TradeItem>> LENIENT_LIST_CODEC = CodecHelper.lenientListCodec(LENIENT_CODEC);

    public static <T extends TradeItem> Products.P4<RecordCodecBuilder.Mu<T>,ItemResource,Integer,Optional<String>,Boolean> baseFields(RecordCodecBuilder.Instance<T> builder) {
        return builder.group(ItemResource.OPTIONAL_CODEC.optionalFieldOf("item",ItemResource.EMPTY).forGetter(r -> r.item),
                Codec.intRange(0,Integer.MAX_VALUE).optionalFieldOf("count",0).forGetter(TradeItem::getCount),
                Codec.STRING.optionalFieldOf("name").forGetter(TradeItem::getOptionalNameChange),
                Codec.BOOL.optionalFieldOf("strict",true).forGetter(TradeItem::isStrict));
    }
    public static <T extends TradeItem> Codec<T> lenientCodec(Codec<T> strictCodec,Supplier<T> factory) { return Codec.withAlternative(strictCodec,ItemStack.CODEC.xmap(stack -> {
        T ti = factory.get();
        ti.setStack(stack);
        return ti;
    },TradeItem::getStack)); }

    public static final StreamCodec<RegistryFriendlyByteBuf, TradeItem> STREAM_CODEC = baseStream().assemble(TradeItem::new);

    public static <T extends TradeItem> SPart4<RegistryFriendlyByteBuf,T,ItemResource,Integer,Optional<String>,Boolean> baseStream(Class<T> clazz) { return baseStream(); }
    public static <T extends TradeItem> SPart4<RegistryFriendlyByteBuf,T,ItemResource,Integer,Optional<String>,Boolean> baseStream() {
        return new SPart4<>(
                ItemResource.STREAM_CODEC,r -> r.item,
                ByteBufCodecs.INT,TradeItem::getCount,
                ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8),TradeItem::getOptionalNameChange,
                ByteBufCodecs.BOOL,TradeItem::isStrict);
    }

    public static final int MAX_NAME_LENGTH = 32;

    public static final TextEntry GUI_TRADE_ITEM_ENFORCE_DATA = TextEntry.gui(LCApi.MODID,"trade.item.enforce_data");
    public static final TextEntry TOOLTIP_TRADE_ITEM_EDIT_EMPTY = TextEntry.tooltip(LCApi.MODID,"trade.item.edit_item");
    public static final TextEntry TOOLTIP_TRADE_ITEM_EDIT_SHIFT = TextEntry.tooltip(LCApi.MODID,"trade.item.shift_edit_item");
    public static final TextEntry TOOLTIP_TRADE_ITEM_DATA_WARNING_OUTPUT = TextEntry.tooltip(LCApi.MODID,"trade.item.data_warning.output");
    public static final TextEntry TOOLTIP_TRADE_ITEM_DATA_WARNING_INPUT = TextEntry.tooltip(LCApi.MODID,"trade.item.data_warning.input");
    public static final TextEntry TOOLTIP_TRADE_INFO_ORIGINAL_NAME = TextEntry.tooltip(LCApi.MODID,"trade.info.original_name");
    public static final TextEntry GUI_ITEM_EDIT_SEARCH = TextEntry.gui(LCApi.MODID,"item_edit.search");
    public static final TextEntry TOOLTIP_ITEM_EDIT_SCROLL = TextEntry.tooltip(LCApi.MODID,"item_edit.scroll");

    private Runnable listener = () -> {};
    private UnaryOperator<ItemResource> filter = UnaryOperator.identity();
    public final TradeItem withFilter(UnaryOperator<ItemResource> filter) { this.filter = filter; return this; }
    public final TradeItem withListener(Runnable listener) { this.listener = listener; return this; }

    protected final void setChanged() { this.listener.run(); }

    ItemResource item;
    protected ItemResource getItem() { return this.item; }

    public ItemStack getStack() { return this.item.toStack(this.count); }
    public ItemStack getDisplayStack(TradeContext context) {
        if(this.isFilter()) {
            //TODO display the cycling filter item
        }
        return this.getStack();
    }

    public ResourceStack<ItemResource> getDummyStack() {
        if(this.isEmpty())
            return new ResourceStack<>(ItemResource.EMPTY,0);
        if(this.isFilter())
            throw new NotImplementedException("Filter Items Not Yet Implemented!");
        return new ResourceStack<>(this.item,this.count);
    }

    public void setResource(ItemResource resource) {
        ItemResource newItem = this.filter.apply(resource);
        if(this.item.equals(newItem))
            return;
        this.item = newItem;
        if(this.count > this.item.getMaxStackSize())
            this.count = this.item.getMaxStackSize();
        this.onItemChanged(this.item);
        this.setChanged();
    }
    protected void onItemChanged(ItemResource newItem) {}
    public void setStack(ItemStack stack) { this.setResource(ItemResource.of(stack)); this.setCount(stack.getCount()); }

    private int count;
    public int getCount() { return this.count; }
    public void setCount(int count) {
        int newCount = Math.clamp(count,0,this.item.getMaxStackSize());
        if(this.count != newCount) {
            this.count = newCount;
            this.setChanged();
        }
    }
    public boolean grow(int amount) {
        if(this.count < this.item.getMaxStackSize())
        {
            this.setCount(this.count + amount);
            return true;
        }
        return false;
    }
    public boolean shrink(int amount) {
        ItemStack stack = this.item.toStack();
        if(this.count > 0)
        {
            this.setCount(Math.max(0,this.count - amount));
            if(this.count == 0)
                this.item = ItemResource.EMPTY;
            return true;
        }
        return false;
    }

    public boolean isValid() { return !this.isEmpty(); }
    public boolean isEmpty() { return this.item.isEmpty() || this.count <= 0; }

    private Optional<String> nameChange;
    public boolean hasNameChange() { return this.nameChange.isPresent(); }
    public Optional<String> getOptionalNameChange() { return this.nameChange; }
    public boolean displayNameChange() { return true; }
    @Nullable
    public String getNameChange() { return this.nameChange.orElse(null); }
    public void setNameChange(String name) {
        Optional<String> newOptional = name.isBlank() ? Optional.empty() : Optional.of(name);
        if(!newOptional.equals(this.nameChange)) {
            this.nameChange = newOptional;
            this.setChanged();
        }
    }

    public boolean isSimple() { return this.isStrict(); }

    private boolean strict;
    public boolean isStrict() { return this.strict && !this.isFilter(); }
    public void setStrict(boolean strict) {
        if(this.strict != strict) {
            this.strict = strict;
            this.setChanged();
        }
    }

    public boolean allowStrictToggle() { return !this.isFilter(); }

    public boolean isFilter() {
        //TODO filter impl
        return false;
    }

    public static <T extends TradeItem> void loadList(List<T> list,List<T> data) {
        for(int i = 0; i < list.size() && i < data.size(); ++i)
            list.get(i).copyFrom(data.get(i));
    }

    public static <T extends TradeItem> ImmutableList<T> createList(int size,Supplier<T> factory) { return createList(size,i -> factory.get()); }
    public static <T extends TradeItem> ImmutableList<T> createList(int size,Function<Integer,T> factory) {
        ImmutableList.Builder<T> builder = ImmutableList.builderWithExpectedSize(size);
        for(int i = 0; i < size; ++i)
            builder.add(factory.apply(i));
        return builder.build();
    }

    public TradeItem() { this(ItemResource.EMPTY,0,Optional.empty(),true); }
    protected TradeItem(ItemResource item,int count,Optional<String> nameChange,boolean strict) {
        this.item = item;
        this.count = count;
        this.nameChange = nameChange;
        this.strict = strict;
    }

    public void copyFrom(@Nullable TradeItem other) {
        if(other == null)
            return;
        this.item = other.item;
        this.count = other.count;
        this.nameChange = other.nameChange;
        this.strict = other.strict;
    }

    public final TradeItem copy() {
        TradeItem copy = this.createEmpty();
        copy.copyFrom(this);
        return copy;
    }

    protected TradeItem createEmpty() { return new TradeItem(); }

    public ItemRequirement asRequirement() {
        if(this.isFilter()) {
            throw new NotImplementedException("Filters not yet implemented!");
        }
        if(this.isStrict())
            return new StackMatchRequirement(this.item,this.count);
        return new ItemMatchRequirement(this.item.getItem(),this.count);
    }

    @Override
    public int hashCode() { return Objects.hash(this.item,this.count,this.nameChange,this.strict); }

    @Override
    public boolean equals(Object obj) {
        if(obj == this)
            return true;
        if(obj instanceof TradeItem other)
            return this.item.equals(other.item) && this.count == other.count && this.nameChange.equals(other.nameChange) && this.strict == other.strict;
        return false;
    }

    public static List<ItemRequirement> asRequirements(List<? extends TradeItem> items) {
        return ItemRequirement.combine(items.stream().map(TradeItem::asRequirement).toList());
    }

    public static <T extends TradeItem> List<T> combineMatching(List<T> items) {
        List<T> list = new ArrayList<>();
        for(TradeItem item : items)
        {
            //Ignore invalid requirements
            if(!item.isValid())
                continue;
            boolean add = true;
            for(TradeItem r : list)
            {
                if(r.equals(item))
                {
                    r.count += item.count;
                    add = false;
                    break;
                }
            }
            if(add)
                list.add((T)item.copy());
        }
        return list;
    }

    public static boolean allowedInStorage(List<? extends TradeItem> tradeItems,ItemResource item) {
        return tradeItems.stream().map(TradeItem::asRequirement).anyMatch(ti -> ti.test(item));
    }

    @Override
    public String toString() {
        return "TradeItem[" + this.item.toString() + "," + this.count + ",\"" + this.nameChange.orElse("") + "\"," + this.strict + "]";
    }

}