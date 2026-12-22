package io.github.lightman314.lightmanscurrency.features.trader.item.trade.ticket;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.codecs.CodecHelper;
import io.github.lightman314.lightmanscurrency.api.codecs.StreamHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.RecipeHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.interfaces.ISidedContext;
import io.github.lightman314.lightmanscurrency.api.proxy.LCProxy;
import io.github.lightman314.lightmanscurrency.api.trader.trade.TradeContext;
import io.github.lightman314.lightmanscurrency.core.LCRecipeTypes;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketHelper;
import io.github.lightman314.lightmanscurrency.features.tickets.recipe.TicketRecipeData;
import io.github.lightman314.lightmanscurrency.features.tickets.recipe.TicketStationRecipe;
import io.github.lightman314.lightmanscurrency.features.trader.item.TradeItem;
import io.github.lightman314.lightmanscurrency.features.trader.item.requirements.ItemRequirement;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.item.ItemResource;

import javax.annotation.Nullable;
import java.util.*;

public class TicketTradeItem extends TradeItem implements ISidedContext {

    public static final Codec<TicketTradeItem> CODEC = RecordCodecBuilder.create(builder ->
            baseFields(builder).and(builder.group(
                Identifier.CODEC.optionalFieldOf("recipe").forGetter(TicketTradeItem::getRecipeID),
                Codec.STRING.optionalFieldOf("code","").forGetter(TicketTradeItem::getCode),
                Codec.INT.optionalFieldOf("durability",1).forGetter(TicketTradeItem::getDurability)
            )).apply(builder,TicketTradeItem::new));
    public static final Codec<TicketTradeItem> LENIENT_CODEC = lenientCodec(CODEC,TicketTradeItem::new);
    public static final Codec<List<TicketTradeItem>> LENIENT_LIST_CODEC = CodecHelper.lenientListCodec(LENIENT_CODEC);

    public static StreamCodec<RegistryFriendlyByteBuf,TicketTradeItem> STREAM_CODEC = StreamHelper.combine(baseStream(),
            ByteBufCodecs.optional(Identifier.STREAM_CODEC),TicketTradeItem::getRecipeID,
            ByteBufCodecs.STRING_UTF8,TicketTradeItem::getCode,
            ByteBufCodecs.INT,TicketTradeItem::getDurability,
            TicketTradeItem::new);

    @Override
    public boolean displayNameChange() { return !this.isRecipeMode(); }

    @Override
    public boolean isFilter() { return false; }
    //Lock strict state to always true
    @Override
    public boolean isStrict() { return true; }
    @Override
    public void setStrict(boolean strict) { }
    @Override
    public boolean allowStrictToggle() { return false; }

    private Optional<Identifier> recipe = Optional.empty();
    public Optional<Identifier> getRecipeID() { return this.recipe; }
    public void setRecipe(@Nullable Identifier recipeID) {
        if(!Objects.equals(this.recipe.orElse(null),recipeID)) {
            this.recipe = Optional.ofNullable(recipeID);
            this.setChanged();
        }
    }
    private String code = "";
    public String getCode() { return this.code; }
    public void setCode(String code) {
        if(!this.code.equals(code) && (code.isEmpty() || TicketHelper.isValidCouponCode(code))) {
            this.code = code;
            this.setChanged();
        }
    }
    private int durability = 1;
    public int getDurability() { return this.durability; }
    public void setDurability(int durability) {
        if(this.durability != durability) {
            this.durability = durability;
            this.setChanged();
        }
    }

    @Override
    public boolean isClient() { return this.trade == null || this.trade.isClient(); }

    @Override
    protected void onItemChanged(ItemResource newItem) {
        //Update the selected recipe
        if(newItem.isEmpty())
            this.recipe = Optional.empty();
        else {
            List<RecipeHolder<TicketStationRecipe>> matchingRecipes = this.getMatchingRecipes();
            if(this.recipe.isPresent()) {
                Identifier old = this.recipe.get();
                if(matchingRecipes.stream().anyMatch(holder -> holder.id().identifier().equals(old)))
                    return;
            }
            if(matchingRecipes.size() == 1) {
                RecipeHolder<TicketStationRecipe> newRecipe = matchingRecipes.getFirst();
                Identifier result =  newRecipe.id().identifier();
                if(!newRecipe.value().allowIgnoreKioskRecipe())
                    this.recipe = Optional.of(result);
            }
        }
    }

    private TicketTradeData trade;
    private TicketTradeItem() { this.trade = null; }
    public TicketTradeItem(TicketTradeData trade) { this.trade = trade; }
    protected TicketTradeItem(ItemResource item,int count,Optional<String> nameChange,boolean strict,
                              Optional<Identifier> recipe,String code,int durability) {
        super(item,count,nameChange,strict);
        this.trade = null;
        this.recipe = recipe;
        this.code = code;
        this.durability = durability;
    }

    @Override
    public ItemStack getDisplayStack(TradeContext context) {
        ItemStack craftingResult = this.getCraftingResult();
        return craftingResult.isEmpty() ? super.getDisplayStack(context) : craftingResult;
    }

    @Override
    public void copyFrom(@Nullable TradeItem other) {
        super.copyFrom(other);
        if(other instanceof TicketTradeItem tti) {
            //Copy the trade as well, as otherwise it'll never be acknowledged as being in "recipe mode" due to its inability to check the trade for context
            if(this.trade == null)
                this.trade = tti.trade;
            this.recipe = tti.recipe;
            this.code = tti.code;
            this.durability = tti.durability;
        }
    }

    @Override
    protected TradeItem createEmpty() { return new TicketTradeItem(); }

    private boolean allowRecipeChecks() { return this.trade != null && this.trade.isSale(); }
    public boolean hasAvailableRecipes() { return this.allowRecipeChecks() && !this.getMatchingRecipes().isEmpty(); }

    public boolean isRecipeMode() { return this.tryGetRecipe() != null; }

    public TicketRecipeData getRecipeData() { return new TicketRecipeData(this.code,this.durability); }

    public List<RecipeHolder<TicketStationRecipe>> getMatchingRecipes() {
        if(!this.allowRecipeChecks())
            return List.of();
        Level level = LCProxy.get().getDummyLevel(this);
        if(level == null) {
            LightmansCurrency.LogWarning("Unable to get the dummy level for recipe checks!");
            return List.of();
        }
        RecipeMap recipeMap = RecipeHelper.getRecipeMap(level);
        List<RecipeHolder<TicketStationRecipe>> result = new ArrayList<>();
        ItemStack item = this.getItem().toStack();
        Collection<RecipeHolder<TicketStationRecipe>> collection = recipeMap.byType(LCRecipeTypes.TICKET_STATION.get());
        for(RecipeHolder<TicketStationRecipe> recipe : collection) {
            if(recipe.value().matchesTicketKioskSellItem(item))
                result.add(recipe);
        }
        return result;
    }

    @Nullable
    public TicketStationRecipe tryGetRecipe() {
        if(this.recipe.isEmpty() || !this.allowRecipeChecks())
            return null;
        Level level = LCProxy.get().getDummyLevel(this);
        if(level != null) {
            RecipeMap recipeMap = RecipeHelper.getRecipeMap(level);
            RecipeHolder<?> holder = recipeMap.byKey(ResourceKey.create(Registries.RECIPE,this.recipe.get()));
            if(holder.value() instanceof TicketStationRecipe tsr) {
                if(tsr.matchesTicketKioskSellItem(this.getStack()))
                    return tsr;
            }
        }
        return null;
    }

    public static boolean hasTicketRecipe(ItemResource resource,ISidedContext context) {
        ItemStack stack = resource.toStack();
        Level level = LCProxy.get().getDummyLevel(context);
        if(level != null) {
            RecipeMap map = RecipeHelper.getRecipeMap(level);
            return map.byType(LCRecipeTypes.TICKET_STATION.get()).stream().anyMatch(holder -> holder.value().matchesTicketKioskSellItem(stack));
        }
        return false;
    }

    public boolean requestingCodeInput() {
        TicketStationRecipe recipe = this.tryGetRecipe();
        return recipe != null && recipe.requiredCodeInput();
    }

    public boolean requestingDurabilityInput() {
        TicketStationRecipe recipe = this.tryGetRecipe();
        return recipe != null && recipe.requiredDurabilityInput();
    }

    public ItemStack getCraftingResult() {
        TicketStationRecipe recipe = this.tryGetRecipe();
        if(recipe == null)
            return ItemStack.EMPTY;
        ItemStack result = recipe.assembledWithKiosk(this.getStack(),this,this.getRecipeData());
        if(result.isEmpty())
            return result;
        //Rename the ticket to match the custom name
        this.getOptionalNameChange().ifPresent(name -> result.set(DataComponents.CUSTOM_NAME,Component.literal(name)));
        result.setCount(this.getCount());
        return result;
    }

    @Override
    public ItemRequirement asRequirement() {
        TicketStationRecipe recipe = this.tryGetRecipe();
        if(recipe != null)
            return recipe.getSafeKioskStorageRequirement(this.getStack());
        return super.asRequirement();
    }

    @Override
    public boolean isValid() {
        if(!super.isValid())
            return false;
        TicketStationRecipe recipe = this.tryGetRecipe();
        if(recipe != null)
            return recipe.validData(this.getRecipeData());
        return true;
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj) && obj instanceof TicketTradeItem tti && tti.recipe.equals(this.recipe) && tti.code.equals(this.code) && tti.durability == this.durability;
    }

    @Override
    public int hashCode() { return Objects.hash(super.hashCode(),this.recipe,this.code,this.durability); }

}