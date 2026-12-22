package io.github.lightman314.lightmanscurrency.api.trader.nodes.interfaces;

import io.github.lightman314.lightmanscurrency.api.trader.data.TraderData;
import io.github.lightman314.lightmanscurrency.api.trader.data.TraderSource;
import io.github.lightman314.lightmanscurrency.api.world.menu.validation.MenuValidator;
import net.minecraft.world.entity.player.Player;

public interface IMenuTrackingNode {

    void onPlayerOpenMenu(Player player,MenuValidator validator);
    void onPlayerCloseMenu(Player player);

    static void onPlayerOpenMenu(TraderSource source,Player player,MenuValidator validator) {
        for(TraderData trader : source.getTraders()) {
            for(IMenuTrackingNode node : trader.getNodes(IMenuTrackingNode.class))
                node.onPlayerOpenMenu(player,validator);
        }
    }

    static void onPlayerCloseMenu(TraderSource source,Player player) {
        for(TraderData trader : source.getTraders()) {
            for(IMenuTrackingNode node : trader.getNodes(IMenuTrackingNode.class))
                node.onPlayerCloseMenu(player);
        }
    }

}
