package io.github.lightman314.lightmanscurrency.integration.jade.client;

import io.github.lightman314.lightmanscurrency.api.helpers.MathHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.time.TimeUnit;
import io.github.lightman314.lightmanscurrency.api.text.LCText;
import io.github.lightman314.lightmanscurrency.api.world.data.DirectionalSettings;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.blocks.PaygateBlockEntity.OutputVisibilityData;
import io.github.lightman314.lightmanscurrency.features.trader.paygate.nodes.PaygateTradesNode;
import io.github.lightman314.lightmanscurrency.integration.jade.common.PaygateDataProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.Optional;

public class PaygateComponentProvider implements IBlockComponentProvider {

    @Override
    public Identifier getUid() { return PaygateDataProvider.ID; }

    @Override
    public void appendTooltip(ITooltip tooltip,BlockAccessor accessor,IPluginConfig config) {
        PaygateDataProvider.INSTANCE.decodeFromData(accessor).ifPresent(list -> {
            for(OutputVisibilityData data : list) {
                int seconds = MathHelper.divideAndRoundUp(data.timer(),20);
                Component timeText = Component.literal(String.valueOf(seconds)).append(TimeUnit.SECOND.getShortText());
                Optional<String> name = data.name();
                if(name.isEmpty() && data.sides().size() == 6)
                    tooltip.add(PaygateTradesNode.TOOLTIP_TIME_REMAINING.get(timeText).withStyle(ChatFormatting.GRAY));
                else {
                    Component nameText;
                    if(name.isEmpty())
                        nameText = getSidesList(data);
                    else
                        nameText = Component.literal(name.get());
                    tooltip.add(PaygateTradesNode.TOOLTIP_SIDED_TIME_REMAINING.get(nameText,timeText).withStyle(ChatFormatting.GRAY));
                }
            }
        });

    }

    private static Component getSidesList(OutputVisibilityData data) {
        MutableComponent text = Component.empty();
        boolean seperator = false;
        for(Direction side : data.sides()) {
            if(seperator)
                text.append(LCText.GUI_SEPERATOR.get());
            text.append(DirectionalSettings.GUI_INPUT_SIDES.getComponent(side));
        }
        return text;
    }

}