package io.github.lightman314.lightmanscurrency.features.trader.item.trade;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Products;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lightman314.lightmanscurrency.api.codecs.CodecHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.ExtractionResults;
import io.github.lightman314.lightmanscurrency.api.helpers.ResourceHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketType;
import io.github.lightman314.lightmanscurrency.api.trader.filtering.FilterHelper;
import io.github.lightman314.lightmanscurrency.api.trader.filtering.PendingSearch;
import io.github.lightman314.lightmanscurrency.api.trader.filtering.interfaces.ISearchFilterTrade;
import io.github.lightman314.lightmanscurrency.api.trader.persistent.PersistentDataException;
import io.github.lightman314.lightmanscurrency.api.trader.rules.TradeRule;
import io.github.lightman314.lightmanscurrency.api.trader.rules.TradeRuleHolder;
import io.github.lightman314.lightmanscurrency.api.trader.rules.TradeRuleType;
import io.github.lightman314.lightmanscurrency.api.trader.tracking.ISyncingContext;
import io.github.lightman314.lightmanscurrency.api.trader.trade.TradeContext;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeDataWithRules;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeDirection;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.edit.TradeEditContext;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.edit.TradeSlot;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.price.TradePrice;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.price.builtin.MoneyPrice;
import io.github.lightman314.lightmanscurrency.api.trader.trade.resources.BuiltInResourceTypes;
import io.github.lightman314.lightmanscurrency.api.trader.trade.settings.SettingsIOTrade;
import io.github.lightman314.lightmanscurrency.features.trader.item.TradeItem;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.IItemStorageFilter;
import io.github.lightman314.lightmanscurrency.features.trader.item.requirements.ItemRequirement;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.ResourceStack;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import javax.annotation.Nullable;
import javax.annotation.OverridingMethodsMustInvokeSuper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class AbstractItemTradeData<T extends TradeItem> extends TradeDataWithRules implements IItemStorageFilter, SettingsIOTrade, ISearchFilterTrade {

    public static <T extends AbstractItemTradeData<TradeItem>> Products.P4<RecordCodecBuilder.Mu<T>,TradePrice,TradeDirection,List<TradeItem>,Map<TradeRuleType<?>,TradeRule>> baseFields(RecordCodecBuilder.Instance<T> builder) { return baseFields(builder,TradeItem.CODEC); }
    public static <T extends AbstractItemTradeData<I>,I extends TradeItem> Products.P4<RecordCodecBuilder.Mu<T>,TradePrice,TradeDirection,List<I>,Map<TradeRuleType<?>,TradeRule>> baseFields(RecordCodecBuilder.Instance<T> builder,Codec<I> tradeItemCodec) {
        return builder.group(TradePrice.CODEC.fieldOf("price").forGetter(AbstractItemTradeData::getInternalPrice),
                TradeDirection.CODEC.optionalFieldOf("direction",TradeDirection.SALE).forGetter(AbstractItemTradeData::getDirection),
                tradeItemCodec.listOf().fieldOf("items").forGetter(t -> t.sellItems),
                tradeRuleArg());
    }
    public static <T extends AbstractItemTradeData<TradeItem>> MapCodec<T> buildCodec(Function4<TradePrice,TradeDirection,List<TradeItem>,Map<TradeRuleType<?>,TradeRule>,T> factory) { return buildCodec(factory,TradeItem.CODEC); }
    public static <T extends AbstractItemTradeData<I>,I extends TradeItem> MapCodec<T> buildCodec(Function4<TradePrice,TradeDirection,List<I>,Map<TradeRuleType<?>,TradeRule>,T> factory,Codec<I> tradeItemCodec) { return RecordCodecBuilder.mapCodec(builder -> baseFields(builder,tradeItemCodec).apply(builder,factory)); }

    public AbstractItemTradeData() { super(); }
    protected AbstractItemTradeData(TradePrice price,TradeDirection direction,List<T> items,Map<TradeRuleType<?>,TradeRule> rules) {
        super(price,rules);
        if(!direction.isOther())
            this.direction = direction;
        TradeItem.loadList(this.sellItems,items);
    }

    @Override
    public boolean isCustomerReady() {
        if (!this.getInternalPrice().isValid(this.getTrader(),this))
            return false;
        return this.sellItems.stream().anyMatch(TradeItem::isValid);
    }

    private TradeDirection direction = TradeDirection.SALE;
    @Override
    public TradeDirection getDirection() { return this.direction; }
    public boolean setDirection(TradeDirection type) {
        if(type.isOther() || type == this.direction)
            return false;
        this.direction = type;
        this.setChanged(builder -> builder.setEnum("trade_type",this.direction));
        return true;
    }

    final ImmutableList<T> sellItems = this.createInitialList();
    private boolean invalidSlot(int slot) { return slot < 0 || slot >= 2; }
    public T getItem(int slot) {
        if(this.invalidSlot(slot))
            return this.createDummyTradeItem();
        return this.sellItems.get(slot);
    }
    protected abstract T createDummyTradeItem();
    protected final T createTradeItem(int index) {
        T item = this.createDummyTradeItem();
        item.withFilter(this::mutateSellItem)
                .withListener(() -> this.setItemChanged(index));
        return item;
    }
    protected ImmutableList<T> createInitialList() { return TradeItem.createList(2,this::createTradeItem); }
    public List<T> getCombinedItems() { return TradeItem.combineMatching(this.sellItems); }
    public List<ItemRequirement> getCombinedRequirements() { return TradeItem.asRequirements(this.sellItems); }

    public boolean alwayStrictItem(int slot) { return false; }

    @Nullable
    public Identifier getBackgroundOverride() { return null; }
    @Nullable
    public Identifier getItemSelectionFilter() { return null; }

    protected ItemResource mutateSellItem(ItemResource resource) {
        return resource;
    }

    protected abstract Codec<T> getTradeItemCodec();
    protected Codec<List<T>> getLenientListCodec() { return CodecHelper.lenientListCodec(TradeItem.lenientCodec(this.getTradeItemCodec(),this::createDummyTradeItem)); }
    protected abstract FancyPacketType<T> getTradeItemPacket();


    private void setItemChanged(int slot) {
        this.setChanged(builder -> builder.set("item_" + slot,this.getTradeItemPacket(),this.getItem(slot)));
    }

    @Override
    public void getAdditionalFullPacket(FancyPacketMap.Mutable packet, ISyncingContext context) {
        packet.setEnum("trade_type",this.direction);
        for(int i = 0; i < this.sellItems.size(); ++i)
            packet.set("item_" + i,this.getTradeItemPacket(),this.sellItems.get(i));
    }

    @Override
    public void handleAdditionalPacket(FancyPacketMap packet) {
        if(packet.contains("trade_type"))
            this.direction = packet.getEnum("trade_type",TradeDirection.class);
        for(int i = 0; i < this.sellItems.size(); ++i) {
            if(packet.contains("item_" + i))
                this.getItem(i).copyFrom(packet.get("item_" + i,this.getTradeItemPacket()));
        }
    }

    @Override
    public final long getStock(TradeContext context) {
        if(this.isPurchase())
            return this.getPrice(context).getAvailableStock(context);
        //Calculate the number of items that can be obtained from the trade
        try(Transaction tx = Transaction.open(context.getTransaction())) {
            return this.calculateTradeStock(context.getTraderResource(BuiltInResourceTypes.ITEM),tx);
        }
    }

    @Override
    public boolean showOtherOutOfSpaceWarning(TradeContext context) {
        if(!this.isPurchase())
            return false;
        List<ItemRequirement> requirements = this.getCombinedRequirements();
        if(requirements.isEmpty())
            return false;
        try(Transaction tx = Transaction.open(context.getTransaction())) {
            ResourceHandler<ItemResource> customerItems = context.getCustomerResource(BuiltInResourceTypes.ITEM);
            List<ResourceStack<ItemResource>> queryItems = new ArrayList<>();
            for(ItemRequirement requirement : requirements) {
                ExtractionResults<ItemResource> results = ResourceHelper.extractFirstToTarget(customerItems,requirement,requirement.getCount(),tx);
                if(results.totalCount() != requirement.getCount()) {
                    //Extract the results manually
                    queryItems.add(requirement.getDummyStack());
                }
                else
                    queryItems.addAll(results.extracted());
            }
            queryItems = ResourceHelper.mergeResources(queryItems);
            ResourceHandler<ItemResource> traderItems = context.getTraderResource(BuiltInResourceTypes.ITEM);
            for(ResourceStack<ItemResource> stack : queryItems) {
                int inserted = traderItems.insert(stack.resource(),stack.amount(),tx);
                if(inserted != stack.amount())
                    return true;
            }
        }
        return false;
    }

    @Override
    public boolean showOtherCannotAffordWarning(TradeContext context) {
        List<ItemRequirement> requirements = this.getCombinedRequirements();
        if(requirements.isEmpty())
            return false;
        try(Transaction tx = Transaction.open(context.getTransaction())) {
            ResourceHandler<ItemResource> customerItems = context.getCustomerResource(BuiltInResourceTypes.ITEM);
            for(ItemRequirement requirement : requirements) {
                ExtractionResults<ItemResource> results = ResourceHelper.extractFirstToTarget(customerItems,requirement,requirement.getCount(),tx);
                if(results.totalCount() != requirement.getCount())
                    return true;
            }
        }
        return false;
    }

    protected long calculateTradeStock(ResourceHandler<ItemResource> storage, Transaction transaction) {
        List<ItemRequirement> items = this.getCombinedRequirements();
        if(items.isEmpty())
            return 0;
        long minStock = Long.MAX_VALUE;
        for(ItemRequirement item : items) {
            long count = ResourceHelper.getResourceCount(storage,item,transaction);
            long stock = count / item.getCount();
            minStock = Math.min(minStock,stock);
        }
        return minStock;
    }

    @Override
    public boolean processTradeClick(Player player,TradeSlot slot,int button,ItemStack heldItem,TradeEditContext context) {
        if(slot.isPriceSlot(this.direction))
            return this.getInternalPrice().onClickInteraction(player,this,slot,button,heldItem,context);
        //Simply open the advanced edit tab if clicking outside the input/output slot
        if(!slot.isInputOrOutput()) {
            if(context.handler().isSimpleEdit()) {
                //Open with the default price slot if clicking outside the expected area
                context.handler().openAdvancedEdit(this,TradeSlot.defaultPriceSlot(this.direction));
                return true;
            }
            return false;
        }
        int itemSlot = slot.slot();
        if(this.invalidSlot(itemSlot))
            return false;

        TradeItem item = this.getItem(itemSlot);
        //Selection interactions (if shift is held, or both the held and actual item are empty
        if(context.hasShiftDown() || (item.isEmpty() && heldItem.isEmpty()))
        {
            if(context.handler().isSimpleEdit())
            {
                //Open the advanced edit menu
                context.handler().openAdvancedEdit(this,slot);
            }
            if(context.handler().isAdvancedEdit() && !context.handler().isSelected(slot))
            {
                //If this item slot isn't currently selected, change to the selection
                context.handler().changeSelection(slot);
            }
            return true;
        }
        //Normal item interactions
        if(item.isEmpty() || !ItemStack.isSameItemSameComponents(item.getStack(),heldItem))
        {
            //Define the item
            ItemStack newStack = heldItem.copy();
            if(button == 1) //Right-click -> only place one
                newStack.setCount(1);
            item.setStack(newStack);
        }
        else
        {
            //Completely override the count if it's a left-click (unless the count is the same)
            if(button == 0 && item.getCount() != heldItem.getCount())
                item.setCount(heldItem.getCount());
            else if(!item.grow(1)) //Otherwise grow by one (and abort the packet if we cannot do so)
                return false;
        }
        this.setItemChanged(itemSlot);
        return true;
    }

    @Override
    public boolean processTradeScroll(Player player,TradeSlot slot,float deltaY,ItemStack heldItem,TradeEditContext context) {
        if(slot.isPriceSlot(this.direction))
            return this.getInternalPrice().onScrollInteraction(player,this,slot,deltaY,heldItem,context);
        else if(context.handler().isAdvancedEdit())
        {
            int itemSlot = slot.slot();
            TradeItem stack = this.getItem(itemSlot);
            if(!stack.isEmpty())
            {
                if(deltaY > 0 && stack.grow(1))
                {
                    this.setItemChanged(itemSlot);
                    return true;
                }
                if(deltaY < 0 && stack.shrink(1))
                {
                    this.setItemChanged(itemSlot);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean itemAllowedInStorage(ItemResource resource) { return TradeItem.allowedInStorage(this.sellItems,resource); }
    @Override
    public boolean denyItemExtraction(ItemResource resource) {
        //Deny extraction of sale items
        if(this.isSale())
            return !TradeItem.allowedInStorage(this.sellItems,resource);
        return true;
    }

    @Override
    public void encodeSettings(ValueOutput output) {
        output.store("price",TradePrice.CODEC,this.getInternalPrice());
        output.store("direction",TradeDirection.CODEC,this.direction);
        output.store("item1",this.getTradeItemCodec(),this.getItem(0));
        output.store("item2",this.getTradeItemCodec(),this.getItem(2));
    }

    @Override
    public void decodeSettings(ValueInput data) {
        this.setPrice(data.read("price",TradePrice.CODEC).orElse(MoneyPrice.empty()));
        this.setDirection(data.read("direction",TradeDirection.CODEC).orElse(TradeDirection.SALE));
        this.getItem(0).copyFrom(data.read("item1",this.getTradeItemCodec()).orElse(this.createDummyTradeItem()));
        this.setItemChanged(0);
        this.getItem(1).copyFrom(data.read("item2",this.getTradeItemCodec()).orElse(this.createDummyTradeItem()));
        this.setItemChanged(1);
    }

    @Override
    public void applySearchFilters(PendingSearch search) {
        List<FilterHelper.ItemWithContext> itemList = this.sellItems.stream().map(FilterHelper.ItemWithContext::new).toList();
        search.processFilter(FilterHelper.ITEM,FilterHelper.filterItemsWithContext(itemList,this.registryAccess()));
        search.processFilter(FilterHelper.TOOLTIP,FilterHelper.filterItemTooltipsWithContext(itemList,this.registryAccess()));
    }

    @OverridingMethodsMustInvokeSuper
    public void writePersistentData(ValueOutput output) throws PersistentDataException {
        //Write Trade Rules
        ValueOutput rules = output.child("rules");
        TradeRuleHolder.writePersistentRuleData(this,rules);
        if(rules.isEmpty())
            output.discard("rules");
        //Price
        output.store("price",TradePrice.CODEC,this.getInternalPrice());
        ValueOutput.TypedOutputList<T> sellItemList = output.list("sellItems",this.getTradeItemCodec());
        //Trade Items
        for(T item : this.sellItems) {
            if(item.isValid())
                sellItemList.add(item);
        }
        if(sellItemList.isEmpty())
            throw new PersistentDataException("Trade with no valid sell items cannot be written to a persistent trader!");
    }

    public void readPersistentData(ValueInput input,ProblemReporter reporter) throws PersistentDataException {
        //Read Trade Rules
        TradeRuleHolder.readPersistentRuleData(this,input.childOrEmpty("rules"),reporter.forChild(new ProblemReporter.FieldPathElement("rules")));
        //Price
        this.setPrice(input.read("price",TradePrice.CODEC).orElseThrow(() -> new PersistentDataException("Invalid trade price!")));
        //Trade Items
        List<T> temp = input.read("sellItems",this.getLenientListCodec()).orElseThrow(() -> new PersistentDataException("Missing 'sellItems' entry!"));
        int index = 0;
        int entryIndex = 0;
        for(TradeItem entry : temp) {
            if(index < 2 && entry.isValid())
                this.sellItems.get(index++).copyFrom(entry);
            else
                reporter.forChild(new ProblemReporter.IndexedFieldPathElement("sellItems",entryIndex)).report(new PersistentDataException("Item is empty!"));
            entryIndex++;
        }
        if(index <= 0)
            throw new PersistentDataException("No valid sellItems were given!");
    }

    public void writePersistentSaveData(ValueOutput output) {
        ValueOutput rules = output.child("rules");
        TradeRuleHolder.writePersistentRuleSaveData(this,rules);
        if(rules.isEmpty())
            output.discard("rules");
    }

    public void readPersistentSaveData(ValueInput input) {
        TradeRuleHolder.readPersistentRuleSaveData(this,input.childOrEmpty("rules"));
    }

}
