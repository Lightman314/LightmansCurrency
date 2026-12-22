package io.github.lightman314.lightmanscurrency.integration.computercraft.pocket_upgrades;

import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.upgrades.UpgradeType;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class LCPocketUpgrades {

    private LCPocketUpgrades() {}

    public static final DeferredRegister<UpgradeType<? extends IPocketUpgrade>> REGISTER = DeferredRegister.create(IPocketUpgrade.typeRegistry(),LCApi.MODID);

    public static final DeferredHolder<UpgradeType<? extends IPocketUpgrade>,UpgradeType<TerminalPocketUpgrade>> TERMINAL_UPGRADE = REGISTER.register("terminal",() -> UpgradeType.simpleWithCustomItem(TerminalPocketUpgrade::new));
    public static final DeferredHolder<UpgradeType<? extends IPocketUpgrade>,UpgradeType<ATMPocketUpgrade>> ATM_UPGRADE = REGISTER.register("atm",() -> UpgradeType.simpleWithCustomItem(ATMPocketUpgrade::new));

}