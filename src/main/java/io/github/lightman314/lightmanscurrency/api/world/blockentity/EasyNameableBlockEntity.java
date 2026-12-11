package io.github.lightman314.lightmanscurrency.api.world.blockentity;

import io.github.lightman314.lightmanscurrency.api.helpers.network.FancyPacketMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import javax.annotation.OverridingMethodsMustInvokeSuper;

public abstract class EasyNameableBlockEntity extends EasyBlockEntity implements Nameable {

    @Nullable
    private Component name = null;
    @Override
    public Component getName() { return this.name == null ? this.getBlockName() : this.name; }
    @Override
    @Nullable
    public Component getCustomName() { return this.name; }

    public EasyNameableBlockEntity(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }

    @Override
    @OverridingMethodsMustInvokeSuper
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("name", ComponentSerialization.CODEC,this.name);
    }

    @Override
    @OverridingMethodsMustInvokeSuper
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.name = input.read("name",ComponentSerialization.CODEC).orElse(this.name);
    }

    @Override
    @OverridingMethodsMustInvokeSuper
    protected void applyImplicitComponents(DataComponentGetter components) {
        this.name = components.get(DataComponents.CUSTOM_NAME);
    }

    @Override
    @OverridingMethodsMustInvokeSuper
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        if(this.name != null)
            components.set(DataComponents.CUSTOM_NAME,this.name);
    }

    @Override
    @SuppressWarnings("deprecation")
    @OverridingMethodsMustInvokeSuper
    public void removeComponentsFromTag(ValueOutput output) {
        output.discard("name");
    }

    public static abstract class Synced extends EasyBlockEntity.Synced implements Nameable {

        @Nullable
        private Component name = null;
        @Override
        public Component getName() { return this.name == null ? this.getBlockName() : this.name; }
        @Override
        @Nullable
        public Component getCustomName() { return this.name; }

        public Synced(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
            super(type, worldPosition, blockState);
        }

        @Override
        @OverridingMethodsMustInvokeSuper
        protected void saveAdditional(ValueOutput output) {
            super.saveAdditional(output);
            output.storeNullable("name", ComponentSerialization.CODEC,this.name);
        }

        @Override
        @OverridingMethodsMustInvokeSuper
        protected void loadAdditional(ValueInput input) {
            super.loadAdditional(input);
            this.name = input.read("name",ComponentSerialization.CODEC).orElse(this.name);
        }

        @Override
        @OverridingMethodsMustInvokeSuper
        protected void applyImplicitComponents(DataComponentGetter components) {
            this.name = components.get(DataComponents.CUSTOM_NAME);
        }

        @Override
        @OverridingMethodsMustInvokeSuper
        protected void collectImplicitComponents(DataComponentMap.Builder components) {
            if(this.name != null)
                components.set(DataComponents.CUSTOM_NAME,this.name);
        }

        @Override
        @SuppressWarnings("deprecation")
        @OverridingMethodsMustInvokeSuper
        public void removeComponentsFromTag(ValueOutput output) {
            output.discard("name");
        }

        protected final void writeCustomName(FancyPacketMap.Mutable packet) {
            if(this.name != null)
                packet.setText("name",this.name);
        }

        @Override
        @OverridingMethodsMustInvokeSuper
        public void handleSyncPacket(FancyPacketMap packet) {
            if(packet.contains("name"))
                this.name = packet.getText("name");
        }
    }

}
