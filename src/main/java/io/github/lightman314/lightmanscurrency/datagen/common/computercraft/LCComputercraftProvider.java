package io.github.lightman314.lightmanscurrency.datagen.common.computercraft;

import dan200.computercraft.api.pocket.IPocketUpgrade;
import io.github.lightman314.lightmanscurrency.api.LCApi;
import io.github.lightman314.lightmanscurrency.core.LCBlocks;
import io.github.lightman314.lightmanscurrency.core.LCItems;
import io.github.lightman314.lightmanscurrency.integration.computercraft.pocket_upgrades.ATMPocketUpgrade;
import io.github.lightman314.lightmanscurrency.integration.computercraft.pocket_upgrades.TerminalPocketUpgrade;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.fml.ModList;

public class LCComputercraftProvider {

    private LCComputercraftProvider() {}

    public static void datapackAddon(RegistrySetBuilder builder) {
        builder.add(IPocketUpgrade.REGISTRY,LCComputercraftProvider::bootstrap);
    }

    private static void bootstrap(BootstrapContext<IPocketUpgrade> context) {
        context.register(makeKey("terminal_block"),new TerminalPocketUpgrade(new ItemStackTemplate(LCBlocks.TRADING_TERMINAL.asItem())));
        context.register(makeKey("terminal_portable"),new TerminalPocketUpgrade(new ItemStackTemplate(LCItems.TRADING_TERMINAL_PORTABLE)));
        context.register(makeKey("atm_block"),new ATMPocketUpgrade(new ItemStackTemplate(LCBlocks.ATM.asItem())));
        context.register(makeKey("atm_portable"),new TerminalPocketUpgrade(new ItemStackTemplate(LCItems.ATM_PORTABLE)));
    }

    private static ResourceKey<IPocketUpgrade> makeKey(String key) { return makeKey(LCApi.id(key)); }
    private static ResourceKey<IPocketUpgrade> makeKey(Identifier key) { return ResourceKey.create(IPocketUpgrade.REGISTRY,key); }

    public static class Launcher {
        private Launcher() {}
        public static RegistrySetBuilder safeAdd(RegistrySetBuilder builder) {
            if(ModList.get().isLoaded("computercraft"))
                LCComputercraftProvider.datapackAddon(builder);
            return builder;
        }
    }

}