package io.github.lightman314.lightmanscurrency.api.helpers.resource;

import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class ScrollableResourceHandler<T extends Resource> implements ResourceHandler<T>, IndexModifier<T> {

    private int scroll = 0;
    public int getScroll() { return this.scroll; }
    public void setScroll(int scroll) { this.scroll = Math.max(scroll,0); }
    public int getMaxScroll() {
        //Copied from IScrollable#calculateMaxScroll
        //Not calling directly just in case IScrollable ends up a client-only class at some point
        return Math.max(0,Math.ceilDiv(this.handler.size(),this.slotsPerScroll) - (this.visibleEntries/this.slotsPerScroll));
    }

    private final ResourceHandler<T> handler;
    private final IndexModifier<T> indexModifier;
    private final int slotsPerScroll;
    private final int visibleEntries;
    public <X extends ResourceHandler<T> & IndexModifier<T>> ScrollableResourceHandler(X handler,int slotsPerScroll,int visibleEntries) { this(handler,handler,slotsPerScroll,visibleEntries); }
    public ScrollableResourceHandler(ResourceHandler<T> handler,IndexModifier<T> modifier,int slotsPerScroll,int visibleEntries) {
        this.handler = handler;
        this.indexModifier = modifier;
        assert slotsPerScroll > 0;
        assert visibleEntries > 0;
        this.slotsPerScroll = slotsPerScroll;
        this.visibleEntries = visibleEntries;
    }

    private int getActualIndex(int index) { return index + (this.scroll * this.slotsPerScroll); }

    @Override
    public void set(int index,T resource,int amount) { this.indexModifier.set(this.getActualIndex(index),resource,amount); }
    @Override
    public int size() { return this.handler.size(); }
    @Override
    public T getResource(int index) { return this.handler.getResource(this.getActualIndex(index)); }
    @Override
    public long getAmountAsLong(int index) { return this.handler.getAmountAsLong(this.getActualIndex(index)); }
    @Override
    public long getCapacityAsLong(int index, T resource) { return this.handler.getCapacityAsLong(this.getActualIndex(index),resource); }
    @Override
    public boolean isValid(int index, T resource) { return this.handler.isValid(this.getActualIndex(index),resource); }
    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) { return this.handler.insert(this.getActualIndex(index),resource,amount,transaction); }
    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) { return this.handler.extract(this.getActualIndex(index),resource,amount,transaction); }
}
