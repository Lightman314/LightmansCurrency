package io.github.lightman314.lightmanscurrency.client.features.ejection;

import io.github.lightman314.lightmanscurrency.LightmansCurrency;
import io.github.lightman314.lightmanscurrency.network.message.menus.SPacketSetEjectionFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

@EventBusSubscriber(Dist.CLIENT)
public class ClientEjectionData {
    private ClientEjectionData() {}

    private static boolean hasEjectionData = false;
    public static boolean hasEjectionData() { return hasEjectionData; }

    @SubscribeEvent
    private static void onLoggedOff(ClientPlayerNetworkEvent.LoggingOut event) {
        hasEjectionData = false;
    }

    public static void handlePacket(SPacketSetEjectionFlag packet) {
        hasEjectionData = packet.flag;
        LightmansCurrency.LogDebug("Received ejection state: " + packet.flag);
    }

}