package io.github.lightman314.lightmanscurrency.client.features.trader.item.block_entity;

public record FreezerDoorData(float rotation,float hingeX,float hingeZ) {

    public static final FreezerDoorData DEFAULT = new FreezerDoorData(90f,15.5f/16f,3.5f/16f);

}
