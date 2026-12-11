package io.github.lightman314.lightmanscurrency.datagen.common.tags;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.LCRegistries;
import io.github.lightman314.lightmanscurrency.api.LCTags;
import io.github.lightman314.lightmanscurrency.api.trader.rules.TradeRuleType;
import io.github.lightman314.lightmanscurrency.api.trader.rules.builtin.DiscountCodesRule;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;

import java.util.concurrent.CompletableFuture;

public class LCTradeRuleTagsProvider extends IntrinsicHolderTagsProvider<TradeRuleType<?>> {

    public LCTradeRuleTagsProvider(PackOutput output,CompletableFuture<HolderLookup.Provider> lookupProvider) { this(output,lookupProvider,LCApi.MODID); }
    protected LCTradeRuleTagsProvider(PackOutput output,CompletableFuture<HolderLookup.Provider> lookupProvider,String modId) {
        super(output,LCRegistries.Trader.TRADE_RULE_TYPE_KEY,lookupProvider,TradeRuleType::getResourceKey,modId);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        this.tag(LCTags.TradeRules.USES_COUPON_CODES)
                .add(DiscountCodesRule.TYPE);
    }

}