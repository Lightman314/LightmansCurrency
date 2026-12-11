package io.github.lightman314.lightmanscurrency.client.features.tickets;

import io.github.lightman314.lightmanscurrency.api.client.gui.helpers.FancyGuiExtractor;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.button.TextButton;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.scrolling.VerticalScrollBar;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.text.ScrollingTextDisplay;
import io.github.lightman314.lightmanscurrency.api.client.gui.widget.text.TextBoxWrapper;
import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import io.github.lightman314.lightmanscurrency.api.helpers.screen.ScreenArea;
import io.github.lightman314.lightmanscurrency.api.icon.IconData;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.ItemIcon;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.customer.TraderCustomerClientTab;
import io.github.lightman314.lightmanscurrency.api.trader.client.world.menu.customer.TraderCustomerScreen;
import io.github.lightman314.lightmanscurrency.api.trader.world.menu.customer.AbstractTabbedCustomerMenu;
import io.github.lightman314.lightmanscurrency.api.trader.world.menu.customer.TraderCustomerTab;
import io.github.lightman314.lightmanscurrency.core.LCItems;
import io.github.lightman314.lightmanscurrency.features.tickets.TicketHelper;
import io.github.lightman314.lightmanscurrency.features.tickets.trader.CouponCodeInputTab;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;

public class CouponCodeInputClientTab extends TraderCustomerClientTab<CouponCodeInputTab> {

    public static final TabBuilder<AbstractTabbedCustomerMenu,CouponCodeInputTab,TraderCustomerTab,TraderCustomerScreen> BUILDER = CouponCodeInputClientTab::new;

    protected CouponCodeInputClientTab(CouponCodeInputTab commonTab, TraderCustomerScreen screen) {
        super(commonTab,screen);
    }

    @Override
    public IconData getIcon() { return ItemIcon.of(LCItems.COUPON); }

    @Override
    public Component getName() { return CouponCodeInputTab.TOOLTIP.get(); }

    private TextBoxWrapper<String> codeInput;

    @Override
    protected void initialize(ScreenArea area, FancyPacketMap message) {

        //Input Field
        this.codeInput = this.addChild(TextBoxWrapper.stringBuilder()
                .atPos(area.pos.offset(30,20))
                .ofWidth(area.width - 60)
                .allowedString(TicketHelper::isValidCouponCode)
                .withOldWidget(this.codeInput)
                .build());

        //Add Button
        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(30,40))
                .ofWidth((area.width - 60) / 2)
                .withText(CouponCodeInputTab.BUTTON_ADD)
                .onPress(this::addCode)
                .active(this::isInputValid)
                .build());

        this.addChild(TextButton.builder()
                .atPos(area.pos.offset(area.halfWidth(),40))
                .ofWidth((area.width - 60) / 2)
                .withText(CouponCodeInputTab.BUTTON_REMOVE)
                .onPress(this::removeCode)
                .active(this::isInputValid)
                .build());

        //Display
        ScrollingTextDisplay display = this.addChild(ScrollingTextDisplay.builder()
                .atPos(area.pos.offset(30,60))
                .ofSize(area.width - 60,78)
                .withText(this::getCurrentCodes)
                .build());
        this.addChild(VerticalScrollBar.builder(display)
                .rightOf(display)
                .build());

    }

    @Override
    public void extractBackground(FancyGuiExtractor gui, ScreenArea area) {

    }

    private List<MutableComponent> getCurrentCodes() { return this.getCommonTab().getCodes().stream().map(Component::literal).toList(); }

    private boolean isInputValid() { return this.codeInput != null && TicketHelper.isValidCouponCode(this.codeInput.getString()); }

    private void addCode() {
        if(this.codeInput != null) {
            this.getCommonTab().addCode(this.codeInput.getString());
            this.codeInput.setStringValue("");
        }
    }
    private void removeCode() {
        if(this.codeInput != null) {
            this.getCommonTab().removeCode(this.codeInput.getString());
            this.codeInput.setStringValue("");
        }
    }

}