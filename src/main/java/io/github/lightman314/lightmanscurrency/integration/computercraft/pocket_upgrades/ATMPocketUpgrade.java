package io.github.lightman314.lightmanscurrency.integration.computercraft.pocket_upgrades;

import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.pocket.IPocketAccess;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.upgrades.UpgradeType;
import io.github.lightman314.lightmanscurrency.api.helpers.ItemHelper;
import io.github.lightman314.lightmanscurrency.integration.computercraft.peripheral.misc.ATMPeripheral;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStackTemplate;

import javax.annotation.Nullable;

public class ATMPocketUpgrade implements IPocketUpgrade {

    private final ItemStackTemplate item;
    public ATMPocketUpgrade(ItemStackTemplate item) { this.item = item; }

    @Override
    public UpgradeType<? extends IPocketUpgrade> getType() { return LCPocketUpgrades.ATM_UPGRADE.get(); }

    @Override
    public Component getAdjective() { return ItemHelper.getHoverName(item); }

    @Override
    public ItemStackTemplate getCraftingItem() { return this.item; }

    @Override
    @Nullable
    public IPeripheral createPeripheral(IPocketAccess access) { return new ATMPeripheral(access.getLevel().registryAccess()); }

}