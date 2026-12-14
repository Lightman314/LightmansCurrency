package io.github.lightman314.lightmanscurrency.client.features.trader.item;

import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.sprites.LCSprites;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.interfaces.IRenderTick;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.HorizontalScrollBar;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.IScrollable;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.ScrollArea;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.text.TextBoxWrapper;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.text.parsers.IntParser;
import io.github.lightman314.lightmanscurrency.api.helpers.ListHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenPosition;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.TraderStorageScreen;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.edit.TradeSlot;
import io.github.lightman314.lightmanscurrency.api.trader.world.menu.storage.TraderStorageMenu;
import io.github.lightman314.lightmanscurrency.api.trader.world.menu.storage.TraderStorageTab;
import io.github.lightman314.lightmanscurrency.client.features.tickets.TicketRecipeSelectionButton;
import io.github.lightman314.lightmanscurrency.client.features.tickets.TicketStationScreen;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketHelper;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketStationMenu;
import io.github.lightman314.lightmanscurrency.features.tickets.recipe.TicketStationRecipe;
import io.github.lightman314.lightmanscurrency.features.trader.item.menu.TicketTradeEditTab;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ticket.TicketTradeData;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ticket.TicketTradeItem;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class TicketTradeEditClientTab extends ItemTradeEditClientTab<TicketTradeEditTab> implements IRenderTick, IScrollable {

    public static final TabBuilder<TraderStorageMenu,TicketTradeEditTab,TraderStorageTab,TraderStorageScreen> BUILDER = TicketTradeEditClientTab::new;

    public static final int ENTRIES = TicketStationScreen.ENTRIES;

    protected TicketTradeEditClientTab(TicketTradeEditTab commonTab, TraderStorageScreen screen) {
        super(commonTab, screen);
    }

    private int scroll = 0;
    @Override
    public int getScroll() { return this.scroll; }
    @Override
    public void setScroll(int scroll) { this.scroll = scroll; }
    @Override
    public int getMaxScroll() { return IScrollable.calculateMaxScroll(this.availableRecipes.size(),ENTRIES); }

    private TextBoxWrapper<String> codeInput;
    private TextBoxWrapper<Integer> durabilityInput;

    @Nullable
    private TicketStationRecipe currentRecipe = null;
    private List<RecipeHolder<TicketStationRecipe>> availableRecipes = List.of();

    @Override
    protected void initialize(ScreenArea area, FancyPacketMap message) {
        super.initialize(area, message);
        //Code Input
        this.codeInput = this.addChild(TextBoxWrapper.stringBuilder()
                .atPos(area.pos.offset(TraderStorageMenu.SLOT_OFFSET + 9,85))
                .ofWidth(82)
                .withMaxLength(TicketHelper.MAX_CODE_LENGTH)
                .allowedString(TicketHelper::isValidCouponCode)
                .withHandler(v -> this.getCommonTab().setCode(this.getItemSelection(),v))
                .visible(this::codeInputVisible)
                .withStartingValue(this.getCurrentCode())
                .withOldWidget(this.codeInput)
                .noBorder()
                .build());

        //Durability Input
        this.durabilityInput = this.addChild(TextBoxWrapper.intBuilder()
                .atPos(area.pos.offset(110 + TraderStorageMenu.SLOT_OFFSET,85))
                .ofWidth(54)
                .parser(IntParser.builder().min(0).empty(0).build())
                .withStartingValue(this.getCurrentDurability())
                .visible(this::durabilityInputVisible)
                .withOldWidget(this.durabilityInput)
                .withHandler(v -> this.getCommonTab().setDurability(this.getItemSelection(),v))
                .noBorder()
                .build());

        //Scroll Area
        this.addChild(ScrollArea.builder()
                .withListener(this.buildScrollListener())
                .atPosition(area.pos.offset(TraderStorageMenu.SLOT_OFFSET + 8,99))
                .ofSize(162,28)
                .build());
        //Recipe Selection Buttons
        for(int x = 0; x < ENTRIES; ++x) {
            this.addChild(TicketRecipeSelectionButton.builder()
                    .atPos(area.pos.offset(TraderStorageMenu.SLOT_OFFSET + 8 + 16 * x,100))
                    .withDisplay(this.getDisplayItem(x))
                    .visible(this.hasRecipe(x))
                    .active(this.recipeNotSelected(x))
                    .onPress(this.selectRecipe(x))
                    .build());
        }
        //Scroll BAr
        this.addChild(HorizontalScrollBar.builder(this)
                .atPos(area.pos.offset(TraderStorageMenu.SLOT_OFFSET + 7,119))
                .ofWidth(162)
                .alwaysShow()
                .visible(this::showRecipeSelection)
                .build());

    }

    @Override
    protected void afterSelectionChange(TradeSlot oldSlot, TradeSlot newSlot) {
        super.afterSelectionChange(oldSlot, newSlot);
        int slot = this.getItemSelection();
        if(slot >= 0) {
            this.codeInput.setStringValue(this.getCurrentCode());
        }
    }

    @Override
    protected boolean showItemSelection() { return this.isItemSelected() && this.getSelectedSlot().isInput(); }

    private String getCurrentCode() {
        int slot = this.getItemSelection();
        if(slot >= 0 && this.getTrade() instanceof TicketTradeData trade)
            return trade.getItem(slot).getCode();
        return "";
    }

    private int getCurrentDurability() {
        int slot = this.getItemSelection();
        if(slot >= 0 && this.getTrade() instanceof TicketTradeData trade)
            return trade.getItem(slot).getDurability();
        return 0;
    }

    @Override
    public void renderTick(ScreenPosition mousePos) {
        int slot = this.getTicketSelection();
        if(slot >= 0 && this.getTrade() instanceof TicketTradeData trade) {
            TicketTradeItem item = trade.getItem(slot);
            this.availableRecipes = item.getMatchingRecipes();
            this.currentRecipe = item.tryGetRecipe();
        }
        else {
            this.availableRecipes = List.of();
            this.currentRecipe = null;
        }
    }

    @Override
    public void extractBackground(FancyGuiExtractor gui, ScreenArea area) {
        super.extractBackground(gui, area);

        if(!this.availableRecipes.isEmpty())
            gui.blit(TicketStationScreen.GUI_TEXTURE,TraderStorageMenu.SLOT_OFFSET + 7,99,7,77,162,20);

        if(this.codeInput.isVisible()) {
            gui.text(TicketStationMenu.GUI_LABEL_CODE,TraderStorageMenu.SLOT_OFFSET + 8,74,0xFF404040,false);
            gui.blitSprite(LCSprites.SEARCH_FIELD,TraderStorageMenu.SLOT_OFFSET + 7,83,90);
        }
        if(this.durabilityInput.isVisible()) {
            gui.text(TicketStationMenu.GUI_LABEL_DURABILITY,TraderStorageMenu.SLOT_OFFSET + 110,74,0xFF404040,false);
            gui.blitSprite(LCSprites.SEARCH_FIELD,TraderStorageMenu.SLOT_OFFSET + 108,83,62);
        }
    }

    @Nullable
    private RecipeHolder<TicketStationRecipe> getRecipeOfDisplaySlot(int slot) {
        return ListHelper.getOrNull(this.availableRecipes,slot + this.scroll);
    }

    protected int getTicketSelection() {
        if(this.getTrade() instanceof TicketTradeData trade) {
            TradeSlot slot = this.getSelectedSlot();
            if(trade.isSale() && slot.isOutput())
                return slot.slot();
        }
        return -1;
    }

    private boolean showRecipeSelection() { return !this.availableRecipes.isEmpty(); }

    private Supplier<ItemStack> getDisplayItem(int slot) {
        return () -> {
            int selected = this.getTicketSelection();
            if(selected >= 0 && this.getTrade() instanceof TicketTradeData trade) {
                RecipeHolder<TicketStationRecipe> recipe = this.getRecipeOfDisplaySlot(slot);
                if(recipe != null) {
                    TicketTradeItem data = trade.getItem(selected);
                    return recipe.value().assembledWithKiosk(data.getStack(),this,data.getRecipeData());
                }
            }
            return ItemStack.EMPTY;
        };
    }

    private BooleanSupplier hasRecipe(int slot) { return () -> this.getRecipeOfDisplaySlot(slot) != null; }

    private BooleanSupplier recipeNotSelected(int slot) {
        return () -> {
            int selected = this.getTicketSelection();
            if(selected >= 0 && this.getTrade() instanceof TicketTradeData trade) {
                Optional<Identifier> recipeID = trade.getItem(selected).getRecipeID();
                RecipeHolder<TicketStationRecipe> recipe = this.getRecipeOfDisplaySlot(slot);
                return recipeID.isEmpty() || recipe == null || !recipe.id().identifier().equals(recipeID.get());
            }
            return true;
        };
    }

    private Runnable selectRecipe(int slot) {
        return () -> {
            int selected = this.getTicketSelection();
            if(selected >= 0) {
                RecipeHolder<TicketStationRecipe> recipe = this.getRecipeOfDisplaySlot(slot);
                if(recipe != null)
                    this.getCommonTab().setRecipeID(selected,recipe.id().identifier());
            }
        };
    }

    private boolean codeInputVisible() { return this.currentRecipe != null && this.currentRecipe.requiredCodeInput(); }

    private boolean durabilityInputVisible() { return this.currentRecipe != null && this.currentRecipe.requiredDurabilityInput(); }

}
