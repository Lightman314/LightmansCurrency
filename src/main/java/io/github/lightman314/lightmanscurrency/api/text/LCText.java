package io.github.lightman314.lightmanscurrency.api.text;

import io.github.lightman314.lightmanscurrency.api.LCApi;

import java.util.List;

/**
 * Text constants used in various places within my mod
 */
public final class LCText {

    private static final String MODID = LCApi.MODID;

    private LCText() {}

    public static final TextEntryBundle<Boolean> GUI_SETTINGS_VALUE_TRUE_FALSE = TextEntryBundle.of(List.of(true,false),"gui.lightmanscurrency.settings.value",String::valueOf);

    public static final TextEntry GENERIC_PLURAL = new TextEntry("item.lightmanscurrency.generic.plural");
    public static final TextEntry GUI_SEPERATOR = TextEntry.gui(LCApi.MODID,"seperator");
    public static final TextEntry GENERIC_AND = TextEntry.gui(MODID,"and");
    public static final TextEntry GENERIC_CUSTOM_NAME = TextEntry.gui(MODID,"custom_name");
    public static final TextEntry TOOLTIP_ITEM_COUNT = TextEntry.tooltip(MODID,"item.count");
    public static final ColorBundle VANILLA_COLORS = ColorBundle.of(s -> new TextEntry("color.minecraft." + s));

    public static final TextEntry GUI_YES = new TextEntry("gui.yes");
    public static final TextEntry GUI_NO = new TextEntry("gui.no");

    public static final class Upgrades {
        private Upgrades() {}

        public static final TextEntry TOOLTIP_UPGRADE_ITEM_CAPACITY = TextEntry.tooltip(MODID,"upgrade.item_capacity");
        public static final TextEntry TOOLTIP_UPGRADE_TRADE_OFFERS = TextEntry.tooltip(MODID,"upgrade.trade_offer");
        public static final TextEntry TOOLTIP_UPGRADE_NETWORK = TextEntry.tooltip(MODID,"upgrade.network");

        public static final TextEntry TOOLTIP_UPGRADE_TARGET_TRADER = TextEntry.tooltip(MODID,"upgrade.target.traders");
        public static final TextEntry TOOLTIP_UPGRADE_TARGET_TRADER_ITEM = TextEntry.tooltip(MODID,"upgrade.target.traders.item");

    }

    public static final class Resources {
        private Resources() {}

        public static final TextEntry CREATIVE_GROUP_COINS = TextEntry.creativeTab(MODID,"coins");
        public static final TextEntry CREATIVE_GROUP_MACHINES = TextEntry.creativeTab(MODID,"machines");
        public static final TextEntry CREATIVE_GROUP_TRADERS = TextEntry.creativeTab(MODID,"traders");
        public static final TextEntry CREATIVE_GROUP_UPGRADES = TextEntry.creativeTab(MODID,"upgrades");

        public static final TextEntry TOOLTIP_SMITHING_TEMPLATE_DESCRIPTION = TextEntry.tooltip(MODID,"smithing_template.title");
        public static final TextEntry TOOLTIP_SMITHING_TEMPLATE_APPLIES_TO = TextEntry.tooltip(MODID,"smithing_template.applies_to");
        public static final TextEntry TOOLTIP_SMITHING_TEMPLATE_INGREDIENTS = TextEntry.tooltip(MODID,"smithing_template.ingredients");
        public static final TextEntry TOOLTIP_SMITHING_TEMPLATE_BASE_SLOT_DESCRIPTION = TextEntry.tooltip(MODID,"smithing_template.base_slot_description");
        public static final TextEntry TOOLTIP_SMITHING_TEMPLATE_ADDTIONS_SLOT_DESCRIPTION = TextEntry.tooltip(MODID,"smithing_template.additions_slot_description");

        public static final TextEntry KEY_WALLET = TextEntry.keyBind(MODID,"open_wallet");
        public static final TextEntry KEY_TERMINAL = TextEntry.keyBind(MODID,"portable_terminal");
        public static final TextEntry KEY_ATM = TextEntry.keyBind(MODID,"portable_atm");

    }

    public static final class Config {
        private Config() {}


        public static final TextEntry CONFIG_TITLE_FILES = TextEntry.gui(MODID,"config.title.files");
        public static final TextEntry CONFIG_TITLE_SEPERATOR = TextEntry.gui(MODID,"config.title.seperator");
        public static final TextEntry CONFIG_LABEL_FILE = TextEntry.tooltip(MODID,"config.label.file");
        public static final TextEntry CONFIG_OPTION_COUNT = TextEntry.tooltip(MODID,"config.option_count");
        public static final TextEntry CONFIG_UNDO = TextEntry.button(MODID,"config.undo");
        public static final TextEntry CONFIG_UNDO_ALL = TextEntry.button(MODID,"config.undo_all");
        public static final TextEntry CONFIG_RESET_DEFAULT = TextEntry.button(MODID,"config.reset_to_default");
        public static final TextEntry CONFIG_OPTION_LIST_COUNT = TextEntry.button(MODID,"config.option.list_count");
        public static final TextEntry CONFIG_OPTION_LIST_ENTRY = TextEntry.gui(MODID,"config.option.list_entry");
        public static final TextEntry CONFIG_OPTION_LIST_ADD = TextEntry.button(MODID,"config.option.list_add");
        public static final TextEntry CONFIG_OPTION_LIST_REMOVE = TextEntry.tooltip(MODID,"config.option.list_remove");
        public static final TextEntry CONFIG_OPTION_EDIT_TOOLTIP = TextEntry.tooltip(MODID,"config.option.edit");
        public static final TextEntry CONFIG_OPTION_NOT_SUPPORTED = TextEntry.button(MODID,"config.option.not_supported");

    }

    @Deprecated(forRemoval = true)
    public static final class Ownership {
        private Ownership() {}

        public static final TextEntry TOOLTIP_OWNER_TEAM_FTB = TextEntry.tooltip(MODID,"ownership.team.ftb");

    }

    public static final class Jei {
        private Jei() {}

        public static final TextEntry TICKET_STUB = TextEntry.jeiInfo(LCApi.MODID,"ticket_stub");

    }

}
