package io.github.lightman314.lightmanscurrency.integration.jade.client;

import com.google.common.primitives.Ints;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.trader.TradeButton;
import io.github.lightman314.lightmanscurrency.api.helpers.MathHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenPosition;
import io.github.lightman314.lightmanscurrency.api.helpers.time.TimeHelper;
import io.github.lightman314.lightmanscurrency.api.ownership.Owner;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.data_components.StoredTrader;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces.IDisplayNode;
import io.github.lightman314.lightmanscurrency.api.trader.nodes.templates.TradingNode;
import io.github.lightman314.lightmanscurrency.api.trader.trade.TradeContext;
import io.github.lightman314.lightmanscurrency.api.trader.trade.TradeCustomer;
import io.github.lightman314.lightmanscurrency.api.trader.trade.data.TradeData;
import io.github.lightman314.lightmanscurrency.api.trader.world.block.TraderBlock;
import io.github.lightman314.lightmanscurrency.api.trader.world.block_entity.TraderBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;

import java.util.ArrayList;
import java.util.List;

public class TraderComponentProvider implements IBlockComponentProvider {

    public static final Identifier ID = LCApi.id("trader");
    public static final Identifier CONFIG_SHOW_STORAGE = LCApi.id("trader.show_storage");
    public static final Identifier CONFIG_TITLE_DISPLAY = LCApi.id("trader.title_display");
    public static final Identifier CONFIG_TRADER_ID = LCApi.id("trader.trader_id");
    public static final Identifier CONFIG_TRADE_COUNT = LCApi.id("trader.trade_count");
    public static final Identifier CONFIG_CYCLE_TIME = LCApi.id("trader.cycle_time");

    public static void register(IWailaClientRegistration registration) {
        registration.registerBlockComponent(new TraderComponentProvider(),TraderBlock.class);
        registration.addConfig(TraderComponentProvider.CONFIG_SHOW_STORAGE,false);
        registration.addConfig(TraderComponentProvider.CONFIG_TITLE_DISPLAY, TitleDisplayMode.FULL_TITLE);
        registration.addConfig(TraderComponentProvider.CONFIG_TRADER_ID,false);
        registration.addConfig(TraderComponentProvider.CONFIG_TRADE_COUNT,6,1,16,true);
        registration.addConfig(TraderComponentProvider.CONFIG_CYCLE_TIME,TimeHelper.DURATION_SECOND * 5,TimeHelper.DURATION_SECOND,TimeHelper.DURATION_MINUTE,false);
        //Inform Jade that the trader display doesn't require a server component
        registration.markAsClientFeature(TraderComponentProvider.ID);
        registration.markAsClientFeature(TraderComponentProvider.CONFIG_SHOW_STORAGE);
        registration.markAsClientFeature(TraderComponentProvider.CONFIG_TITLE_DISPLAY);
        registration.markAsClientFeature(TraderComponentProvider.CONFIG_TRADER_ID);
        registration.markAsClientFeature(TraderComponentProvider.CONFIG_TRADE_COUNT);
        registration.markAsClientFeature(TraderComponentProvider.CONFIG_CYCLE_TIME);
    }

    @Override
    public Identifier getUid() { return ID; }

    //Lower priority so it always shows after other providers like the Paygate Provider
    @Override
    public int getDefaultPriority() { return 1000; }

    @Nullable
    private TraderData getTrader(BlockAccessor accessor) {
        if(accessor.getBlock() instanceof TraderBlock tb) {
            TraderBlockEntity be = tb.getBlockEntity(accessor.getLevel(),accessor.getBlockState(),accessor.getPosition());
            if(be != null)
                return be.getTrader();
        }
        return null;
    }

    @Override
    public void appendTooltip(ITooltip tooltip,BlockAccessor accessor,IPluginConfig config) {
        //Remove universal storage tooltips
        if(!config.get(CONFIG_SHOW_STORAGE)) {
            tooltip.remove(JadeIds.UNIVERSAL_ITEM_STORAGE);
            tooltip.remove(JadeIds.UNIVERSAL_FLUID_STORAGE);
            tooltip.remove(JadeIds.UNIVERSAL_ENERGY_STORAGE);
        }
        TraderData trader = this.getTrader(accessor);
        if(trader != null) {
            TitleDisplayMode mode = config.getEnum(CONFIG_TITLE_DISPLAY);
            //Replace the object name with the traders name if relevant
            if(mode.nameReplacement()) {
                Component newName;
                if(mode.onlyNameReplacement())
                    newName = IDisplayNode.getCustomTraderName(trader);
                else
                    newName = IDisplayNode.getTraderTitle(trader);
                if(newName != null)
                    tooltip.replace(JadeIds.CORE_OBJECT_NAME,newName.copy().withStyle(ChatFormatting.WHITE));
            }
            //Trader Owner
            if(mode.ownerAsLine())
                tooltip.add(Owner.COMMAND_OWNER_LABEL_CUSTOM.get(trader.getOwner().getName()));
            if(config.get(CONFIG_TRADER_ID))
                tooltip.add(StoredTrader.WITH_DATA_ID.get(trader.getID()));
            //Collect trades to display
            List<TradeData> trades = new ArrayList<>();
            for(TradingNode<?> node : trader.getTradingNodes())
                trades.addAll(node.getCustomerReadyTrades());
            if(trades.isEmpty())
                return;
            int displayable = config.getInt(CONFIG_TRADE_COUNT);
            int cycleTime = config.getInt(CONFIG_CYCLE_TIME);
            int sections = MathHelper.divideAndRoundUp(trades.size(),displayable);
            int startIndex = Ints.saturatedCast(((TimeHelper.getCurrentTime() / cycleTime) % sections) * displayable);
            int endIndex = startIndex + displayable;
            TradeContext.Builder context = TradeContext.builder(trader,accessor.getLevel(),TradeCustomer.PREVIEW,accessor.getLevel().getRandom(),false);
            for(int i = startIndex; i < endIndex && i < trades.size(); ++i) {
                final TradeData trade = trades.get(i);
                TradeButton button = TradeButton.builder()
                        .atPos(1,1)
                        .withContext(() -> context)
                        .withTrade(() -> trade)
                        .build();
                //Manually trigger the render tick
                button.renderTick(ScreenPosition.ZERO);
                tooltip.add(button);
            }
        }
    }

    public enum TitleDisplayMode {
        FULL_TITLE,SEPERATED,NAME_ONLY,OWNER_ONLY,NONE;
        boolean ownerAsLine() { return this == SEPERATED || this == OWNER_ONLY; }
        boolean nameReplacement() { return this == FULL_TITLE || this.onlyNameReplacement(); }
        boolean onlyNameReplacement() { return this == SEPERATED || this == NAME_ONLY; }
    }

}
