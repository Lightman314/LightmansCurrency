package io.github.lightman314.lightmanscurrency.features.trader.item.nodes;

import com.mojang.serialization.MapCodec;
import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.api.helpers.ExtractionResults;
import io.github.lightman314.lightmanscurrency.api.helpers.ResourceHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.debug.DebugHelper;
import io.github.lightman314.lightmanscurrency.api.trader.TraderAdminSettings;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.TraderNodeType;
import io.github.lightman314.lightmanscurrency.api.trader.trade.TradeContext;
import io.github.lightman314.lightmanscurrency.api.trader.trade.TradeFailedException;
import io.github.lightman314.lightmanscurrency.api.trader.trade.TradeResult;
import io.github.lightman314.lightmanscurrency.api.trader.world.menu.storage.StorageTabBuilder;
import io.github.lightman314.lightmanscurrency.features.trader.item.menu.ItemTradeEditTab;
import io.github.lightman314.lightmanscurrency.features.trader.item.menu.TicketTradeEditTab;
import io.github.lightman314.lightmanscurrency.features.trader.item.requirements.ItemRequirement;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ticket.TicketTradeData;
import io.github.lightman314.lightmanscurrency.features.trader.item.trade.ticket.TicketTradeItem;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class TicketTradesNode extends AbstractItemTradesNode<TicketTradeData> {

    private static final MapCodec<TicketTradesNode> MAP_CODEC = buildCodec(TicketTradeData.CODEC,TicketTradesNode::new);

    public static final TraderNodeType<TicketTradesNode> TYPE = TraderNodeType.simple(TicketTradesNode::new,MAP_CODEC);

    @Override
    protected TicketTradeData createNewTrade() { return new TicketTradeData(); }

    private TicketTradesNode() {}
    private TicketTradesNode(int count, int upgradeCount, List<TicketTradeData> trades) { super(count,upgradeCount,trades); }

    @Override
    public TraderNodeType<?> getType() { return TYPE; }

    @Override
    protected List<ItemStack> transferItemsFromTraderToCustomer(TicketTradeData trade,ResourceHandler<ItemResource> traderStorage,ResourceHandler<ItemResource> customerStorage,TradeContext context) throws TradeFailedException {
        List<TicketTradeItem> relevantItems = trade.getCombinedItems();
        if(relevantItems.isEmpty())
            throw new TradeFailedException(TradeResult.FAIL_INVALID_TRADE);
        List<ItemStack> product = new ArrayList<>();
        TraderAdminSettings settings = context.getAdminSettings();
        for(TicketTradeItem item : relevantItems) {
            ItemRequirement requirement = item.asRequirement();
            LightmansCurrency.LogDebug("Attempting transfer of " + DebugHelper.debugObject(item,TicketTradeItem.CODEC) + "\nRecipe Mode: " + item.isRecipeMode());
            if(item.isRecipeMode()) {
                ItemStack craftingResult = item.getCraftingResult();
                if(craftingResult.isEmpty())
                    throw new TradeFailedException(TradeResult.FAIL_INVALID_TRADE);
                //Extract the ingredients from the trader if we don't have infinite stock
                if(!settings.hasInfiniteStock()) {
                    try (Transaction extractionTransaction = Transaction.open(context.getTransaction())) {
                        ExtractionResults<ItemResource> results = ResourceHelper.extractFirstToTarget(traderStorage,requirement,requirement.getCount(),extractionTransaction);
                        if(results.totalCount() != requirement.getCount())
                            throw new TradeFailedException(TradeResult.FAIL_OUT_OF_STOCK);
                        extractionTransaction.commit();
                    }
                }
                //Now give the items to the customer
                int inserted = ResourceHandlerUtil.insertStacking(customerStorage,ItemResource.of(craftingResult),item.getCount(),context.getTransaction());
                if(inserted != item.getCount())
                    throw new TradeFailedException(TradeResult.FAIL_NO_OUTPUT_SPACE);
                product.add(craftingResult);
            }
            else
                this.transferItemFromTraderToCustomerNormally(product,item.asRequirement(),traderStorage,customerStorage,context);
        }
        return product;
    }

    @Nullable
    @Override
    public Identifier advancedEditTabKey() { return TicketTradeEditTab.KEY; }

    @Override
    public void addTabs(StorageTabBuilder builder) {
        super.addTabs(builder);
        builder.removeTab(ItemTradeEditTab.KEY);
        builder.addTab(TicketTradeEditTab::new);
    }

}