package io.github.lightman314.lightmanscurrency.features.tickets.recipe;

import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.helpers.resource.NormalItemStorage;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public final class TicketStationRecipeInput implements RecipeInput, ISidedContext {

    private final ISidedContext context;
    private final NormalItemStorage storage;
    private final TicketRecipeData data;
    public TicketStationRecipeInput(ISidedContext context,NormalItemStorage storage,TicketRecipeData data) {
        this.context = context;
        this.storage = storage;
        this.data = data;
    }

    @Override
    public boolean isClient() { return this.context.isClient(); }

    @Override
    public ItemStack getItem(int index) { return this.storage.getStack(index); }

    @Override
    public int size() { return this.storage.size(); }

    public TicketRecipeData getData() { return this.data; }

    public String getCode() { return this.data.code(); }
    public int getDurability() { return this.data.durability(); }

}
