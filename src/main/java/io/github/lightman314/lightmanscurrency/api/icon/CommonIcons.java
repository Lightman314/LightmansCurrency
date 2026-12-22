package io.github.lightman314.lightmanscurrency.api.icon;

import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.api.helpers.ItemHelper;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.ItemIcon;
import io.github.lightman314.lightmanscurrency.api.icon.builtin.SpriteIcon;

public final class CommonIcons {
    private CommonIcons() {}

    public static final IconData X = SpriteIcon.of(LCApi.id("icon/sign_x"));
    public static final IconData MINUS = SpriteIcon.of(LCApi.id("icon/sign_minus"));
    public static final IconData PLUS = SpriteIcon.of(LCApi.id("icon/sign_plus"));
    public static final IconData CHECKMARK = SpriteIcon.of(LCApi.id("icon/checkmark"));

    public static final IconData ARROW_UP = SpriteIcon.of(LCApi.id("icon/arrow_up"));
    public static final IconData ARROW_DOWN = SpriteIcon.of(LCApi.id("icon/arrow_down"));
    public static final IconData ARROW_LEFT = SpriteIcon.of(LCApi.id("icon/arrow_left"));
    public static final IconData ARROW_RIGHT = SpriteIcon.of(LCApi.id("icon/arrow_right"));
    public static final IconData ARROW_BACK = SpriteIcon.of(LCApi.id("icon/arrow_back"));

    public static final IconData COUNTING = SpriteIcon.of(LCApi.id("icon/counting"));

    public static final IconData COLLECT_MONEY = SpriteIcon.of(LCApi.id("icon/collect_coins"));
    public static final IconData STORE_MONEY = SpriteIcon.of(LCApi.id("icon/store_coins"));

    public static final IconData SETTINGS = SpriteIcon.of(LCApi.id("icon/settings"));
    public static final IconData BANK = SpriteIcon.of(LCApi.id("icon/bank"));
    public static final IconData CREATIVE = SpriteIcon.of(LCApi.id("icon/creative"));

    public static final IconData ALEX_HEAD = ItemIcon.of(ItemHelper.ALEX_HEAD);
    public static final IconData PLAYER_HEAD_2D = SpriteIcon.of(LCApi.id("icon/player_head"));

}