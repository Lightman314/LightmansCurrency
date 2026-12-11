package io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.rules.builtin;

import com.mojang.datafixers.util.Pair;
import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.TimeInputWidget;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.IconButton;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.TextButton;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.interfaces.TooltipSource;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.IScrollable;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.ScrollArea;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.VerticalScrollBar;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.text.TextBoxWrapper;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.text.parsers.IntParser;
import io.github.lightman314.lightmanscurrency.api.helpers.ListHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.helpers.time.TimeData;
import io.github.lightman314.lightmanscurrency.api.helpers.time.TimeHelper;
import io.github.lightman314.lightmanscurrency.api.helpers.time.TimeUnit;
import io.github.lightman314.lightmanscurrency.api.icon.CommonIcons;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.rules.RuleClientTab;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.storage.builtin.rules.TradeRulesClientTab;
import io.github.lightman314.lightmanscurrency.api.trader.rules.TradeRuleType;
import io.github.lightman314.lightmanscurrency.api.trader.rules.builtin.DiscountCodesRule;
import io.github.lightman314.lightmanscurrency.api.trader.rules.builtin.DiscountCodesRule.DiscountRule;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketHelper;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;

public class DiscountCodesClientTab extends RuleClientTab<DiscountCodesRule> implements IScrollable {

    public static final int ROWS = 4;

    public DiscountCodesClientTab(TradeRulesClientTab tab) { super(tab); }

    @Override
    public TradeRuleType<DiscountCodesRule> getType() { return DiscountCodesRule.TYPE; }

    String selectedCode = "";
    private int scroll = 0;
    @Override
    public int getScroll() { return this.scroll; }
    @Override
    public void setScroll(int scroll) { this.scroll = scroll; }
    @Override
    public int getMaxScroll() { return IScrollable.calculateMaxScroll(this.getData().size(),ROWS); }

    private TextBoxWrapper<String> entryCreationInput = null;

    private TextBoxWrapper<String> codeModificationInput = null;
    private TextBoxWrapper<Integer> discountInput = null;
    private TextBoxWrapper<Integer> limitInput = null;
    private TimeInputWidget timerInput = null;

    private boolean hasCodeSelected() { return !this.selectedCode.isBlank() && this.getData().containsKey(this.selectedCode); }
    private boolean isSelectionMode() { return !this.hasCodeSelected(); }

    private Map<String,DiscountRule> getData() { return this.getRule().getDiscountRules(); }

    @Override
    protected void initialize(ScreenArea area) {

        //Selection Mode
        for(int i = 0; i < ROWS; ++i) {
            final int index = i;
            this.addChild(TextButton.builder()
                    .atPos(area.pos.offset(30,10 + (20 * i)))
                    .ofWidth(area.width - 60)
                    .withText(() -> this.getSelectionButtonText(index))
                    .visible(() -> this.isSelectionButtonVisible(index))
                    .tooltip(TooltipSource.simple(DiscountCodesRule.TOOLTIP_ENTRY))
                    .onPress(() -> this.selectEntry(index))
                    .build());
        }

        //Scroll Area & Bar
        this.addChild(ScrollArea.builder()
                .atPosition(area.pos.offset(30,10))
                .ofSize(area.width - 60,20 * ROWS)
                .forScrollable(this)
                .active(this::isSelectionMode)
                .build());
        this.addChild(VerticalScrollBar.builder(this)
                .atPos(area.pos.offset(30 + area.width - 60,30))
                .ofHeight(20 * ROWS)
                .visible(this::isSelectionMode)
                .build());

        //Create Input & Button
        this.entryCreationInput = this.addChild(TextBoxWrapper.stringBuilder()
                .atPos(area.pos.offset(30,109))
                .ofWidth(area.width - 60)
                .withMaxLength(16)
                .allowedString(TicketHelper::isValidCouponCode)
                .withOldWidget(this.entryCreationInput)
                .visible(this::isSelectionMode)
                .build());
        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(area.width - 110,131))
                .ofWidth(80)
                .withText(DiscountCodesRule.BUTTON_CREATE)
                .visible(this::isSelectionMode)
                .active(this::isNewCodeAvailable)
                .onPress(this::createNewEntry)
                .build());

        //Edit Mode
        //Delete Button
        this.addChild(IconButton.builder()
                .atPos(area.pos.offset(10,10))
                .withIcon(CommonIcons.X)
                .onPress(this::deleteSelected)
                .visible(this::hasCodeSelected)
                .tooltip(TooltipSource.simple(DiscountCodesRule.TOOLTIP_DELETE))
                .build());

        //Back Button
        this.addChild(IconButton.builder()
                .atPos(area.pos.offset(area.width - 30,10))
                .withIcon(CommonIcons.ARROW_BACK)
                .onPress(() -> this.changeSelection(""))
                .visible(this::hasCodeSelected)
                .tooltip(TooltipSource.simple(DiscountCodesRule.TOOLTIP_BACK))
                .build());

        //Code Edit Input/Button
        this.codeModificationInput = this.addChild(TextBoxWrapper.stringBuilder()
                .atPos(area.pos.offset(40,10))
                .ofWidth(area.width - 80)
                .withMaxLength(16)
                .allowedString(TicketHelper::isValidCouponCode)
                .visible(this::hasCodeSelected)
                .withOldWidget(this.codeModificationInput)
                .build());
        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(40,35))
                .ofWidth(area.width - 80)
                .withText(DiscountCodesRule.BUTTON_CHANGE)
                .active(this::isModifiedCodeAvailable)
                .visible(this::hasCodeSelected)
                .onPress(this::modifyCurrentEntry)
                .build());

        //Discount Input
        this.discountInput = this.addChild(TextBoxWrapper.intBuilder()
                .atPos(area.pos.offset(20,75))
                .ofWidth(75)
                .parser(IntParser.ONE_TO_ONE_HUNDRED)
                .withMaxLength(3)
                .withHandler(this::setDiscount)
                .visible(this::hasCodeSelected)
                .withOldWidget(this.discountInput)
                .build());
        //Limit Input
        this.limitInput = this.addChild(TextBoxWrapper.intBuilder()
                .atPos(area.pos.offset(area.halfWidth() + 10,75))
                .ofWidth(75)
                .parser(IntParser.builder().min(0).max(100).build())
                .withMaxLength(3)
                .withHandler(this::setLimit)
                .visible(this::hasCodeSelected)
                .withOldWidget(this.limitInput)
                .build());

        //Timer Input
        this.timerInput = this.addChild(TimeInputWidget.builder()
                .atPos(area.pos.offset(area.halfWidth() - 25,108))
                .withUnitRange(TimeUnit.HOUR,TimeUnit.DAY)
                .maxDuration(TimeHelper.DURATION_YEAR)
                .withHandler(this::setTimer)
                .visible(this::hasCodeSelected)
                .build());

    }

    @Override
    public void extractBackground(FancyGuiExtractor gui, ScreenArea area) {
        if(this.hasCodeSelected()) {
            //Render Input Labels
            gui.text(DiscountCodesRule.GUI_DISCOUNT.get(),20,65,0xFF404040,false);
            gui.text(DiscountCodesRule.GUI_LIMIT.get(),area.halfWidth() + 10,65,0xFF404040,false);
            //Render Time Limit INfo
            DiscountRule rule = this.getData().get(this.selectedCode);
            if(rule == null)
                return;
            Component text = rule.timeLimit > 0 ? DiscountCodesRule.GUI_DURATION.get(new TimeData(rule.timeLimit).getShortString()) : DiscountCodesRule.GUI_NO_DURATION.get();
            gui.centeredText(text,area.halfWidth(),98,0xFF404040,false);
        }
    }

    @Nullable
    private Pair<String, DiscountRule> getEntry(int index) {
        List<Map.Entry<String, DiscountRule>> list = List.copyOf(this.getData().entrySet());
        Map.Entry<String, DiscountRule> entry = ListHelper.getOrNull(list,index + this.scroll);
        return entry == null ? null : Pair.of(entry.getKey(),entry.getValue());
    }

    private boolean isSelectionButtonVisible(int index) {
        if(this.hasCodeSelected())
            return false;
        return this.getEntry(index) != null;
    }

    private Component getSelectionButtonText(int index) {
        var entry = this.getEntry(index);
        if(entry != null)
            return DiscountCodesRule.BUTTON_ENTRY.get(entry.getFirst(),entry.getSecond().discount);
        return Component.empty();
    }

    private void selectEntry(int index) {
        var entry = this.getEntry(index);
        if(entry != null)
            this.changeSelection(entry.getFirst());
    }

    private boolean isNewCodeAvailable() {
        if(this.entryCreationInput != null)
            return this.isCodeAvailable(this.entryCreationInput.getString());
        return false;
    }
    private boolean isModifiedCodeAvailable() {
        if(this.codeModificationInput != null)
            return this.isCodeAvailable(this.codeModificationInput.getString());
        return false;
    }
    private boolean isCodeAvailable(String code) {
        if(TicketHelper.isValidCouponCode(code))
            return !this.getData().containsKey(code);
        return false;
    }

    private void createNewEntry() {
        String newCode = "";
        if(this.entryCreationInput != null)
            newCode = this.entryCreationInput.getString();
        if(!this.isCodeAvailable(newCode))
            return;
        //Send creation request
        this.requestChange(FancyPacketMap.map()
                .setString("create",newCode));
        //Select the created code automatically
        this.changeSelection(newCode);
        //Reset the input field
        this.entryCreationInput.setStringValue("");
    }

    private void deleteSelected() {
        if(this.selectedCode.isBlank())
            return;
        //Send deletion request
        this.requestChange(FancyPacketMap.map()
                .setString("delete",this.selectedCode));
        this.changeSelection("");
    }

    private void modifyCurrentEntry() {
        String newCode = "";
        if(this.codeModificationInput != null)
            newCode = this.codeModificationInput.getString();
        if(!this.isCodeAvailable(newCode))
            return;
        //Send modification request
        this.sendEditRequest(FancyPacketMap.map().setString("rename",newCode));
        //Select the newly edited code
        this.changeSelection(newCode);
    }

    private void changeSelection(String newCode) {
        this.selectedCode = newCode;
        Map<String,DiscountRule> data = this.getData();
        if(data.containsKey(this.selectedCode)) {
            DiscountRule rule = data.get(this.selectedCode);
            if(this.codeModificationInput != null)
                this.codeModificationInput.setStringValue(this.selectedCode);
            if(this.discountInput != null)
                this.discountInput.setValue(rule.discount);
            if(this.limitInput != null)
                this.limitInput.setValue(rule.limit);
            if(this.timerInput != null)
                this.timerInput.setTime(rule.timeLimit);
        }
    }

    private void setDiscount(int discount) {
        this.sendEditRequest(FancyPacketMap.map().setInt("discount",discount));
    }

    private void setLimit(int limit) {
        this.sendEditRequest(FancyPacketMap.map().setInt("limit",limit));
    }

    private void setTimer(TimeData data) {
        this.sendEditRequest(FancyPacketMap.map().setLong("timer",data.milliseconds));
    }

    private void sendEditRequest(FancyPacketMap.Mutable message) {
        this.requestChange(FancyPacketMap.map()
                .setMap("edit",message
                        .setString("code",this.selectedCode)));
    }

}