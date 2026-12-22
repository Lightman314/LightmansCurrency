package io.github.lightman314.lightmanscurrency.client.features.trader.item.block_entity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.lightman314.lightmanscurrency.api.helpers.MathHelper;
import io.github.lightman314.lightmanscurrency.api.world.block.interfaces.IRotatableBlock;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.special.FreezerBlock;
import io.github.lightman314.lightmanscurrency.features.trader.item.blocks.special.FreezerTraderBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;

import javax.annotation.Nullable;

public class FreezerBlockEntityRenderer extends ItemTraderBlockEntityRenderer<FreezerTraderBlockEntity,FreezerTraderRenderState> {

    public static final BlockEntityRendererProvider<FreezerTraderBlockEntity,FreezerTraderRenderState> PROVIDER = c -> new FreezerBlockEntityRenderer(c.itemModelResolver());

    protected FreezerBlockEntityRenderer(ItemModelResolver itemModelResolver) {
        super(itemModelResolver,FreezerTraderRenderState::new);
    }

    @Override
    public void extractRenderState(FreezerTraderBlockEntity blockEntity,FreezerTraderRenderState state,float partialTicks,Vec3 cameraPosition,@Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        super.extractRenderState(blockEntity,state,partialTicks,cameraPosition,breakProgress);
        FreezerTraderRenderState.extractFreezerRenderState(blockEntity,state,this.itemModelResolver,partialTicks);
    }

    @Override
    public void submit(FreezerTraderRenderState state, PoseStack pose, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        super.submit(state,pose,submitNodeCollector,camera);

        //Render the door
        if(state.blockState.getBlock() instanceof FreezerBlock block) {
            pose.pushPose();

            Direction facing = block.getFacing(state.blockState);
            Vector3fc corner = IRotatableBlock.getOffsetVect(facing);
            Vector3fc right = IRotatableBlock.getRightVect(facing);
            Vector3fc forward = IRotatableBlock.getFrontVect(facing);

            FreezerDoorData doorData = state.doorData;

            Vector3fc hinge = MathHelper.vectorAdd(corner,MathHelper.vectorMult(right,doorData.hingeX()),MathHelper.vectorMult(forward,doorData.hingeZ()));

            Quaternionfc rotation = new Quaternionf().fromAxisAngleDeg(MathHelper.YP,facing.get2DDataValue() * -90f + (doorData.rotation() * state.doorAngle) - 180f);

            pose.translate(hinge.x(),hinge.y(),hinge.z());
            pose.mulPose(rotation);

            state.doorModel.submit(pose,submitNodeCollector,state.lightCoords, OverlayTexture.NO_OVERLAY,0);

            pose.popPose();
        }

    }
}
