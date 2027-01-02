package forestry.core.platform.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import forestry.api.ForestryConstants;
import forestry.core.platform.block.BaseBlock;
import forestry.core.platform.tile.NaturalistChestBlockEntity;
import forestry.core.platform.util.RenderUtil;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class NaturalistChestRenderer implements BlockEntityRenderer<NaturalistChestBlockEntity, NaturalistChestRenderer.State> {
	public static class State extends BlockEntityRenderState {
		Direction facing = Direction.SOUTH;
		float lidRotation;
	}

	/** The parts and texture of one chest type, shared by the block and its item. */
	public static class Parts {
		private final ModelPart lid;
		private final ModelPart base;
		private final ModelPart lock;
		private final Identifier texture;

		public Parts(ModelPart root, String textureName) {
			this.lid = root.getChild("lid");
			this.base = root.getChild("base");
			this.lock = root.getChild("lock");
			this.texture = ForestryConstants.forestry("textures/block/" + textureName + ".png");
		}

		public void submit(PoseStack stack, SubmitNodeCollector collector, int light, int overlay, Direction facing, float lidRotation,
						   @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
			stack.pushPose();
			RenderUtil.rotateByHorizontalDirection(stack, facing);
			part(collector, stack, this.base, light, overlay, crumbling);
			// the parts are shared between chests, so the lid is turned with the pose instead of the part
			hinged(collector, stack, this.lid, 9.0F / 16, 1.0F / 16, lidRotation, light, overlay, crumbling);
			hinged(collector, stack, this.lock, 8.0F / 16, 0, lidRotation, light, overlay, crumbling);
			stack.popPose();
		}

		private void hinged(SubmitNodeCollector collector, PoseStack stack, ModelPart part, float y, float z, float rotation, int light, int overlay,
							@Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
			stack.pushPose();
			stack.translate(0, y, z);
			stack.mulPose(Axis.XP.rotation(rotation));
			stack.translate(0, -y, -z);
			part(collector, stack, part, light, overlay, crumbling);
			stack.popPose();
		}

		private void part(SubmitNodeCollector collector, PoseStack stack, ModelPart part, int light, int overlay,
						  @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
			collector.submitModelPart(part, stack, RenderTypes.entityCutout(this.texture), light, overlay, null, -1, crumbling);
		}
	}

	private final Parts parts;

	public NaturalistChestRenderer(BlockEntityRendererProvider.Context context, String textureName) {
		this.parts = new Parts(context.bakeLayer(ForestryModelLayers.NATURALIST_CHEST_LAYER), textureName);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 19)
			.addBox(1.0F, 0.0F, 1.0F, 14.0F, 10.0F, 14.0F), PartPose.offset(0, 0, 0));
		root.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0)
			.addBox(1.0F, 0.0F, 0.0F, 14.0F, 5.0F, 14.0F), PartPose.offset(0, 9.0F, 1.0F));
		root.addOrReplaceChild("lock", CubeListBuilder.create().texOffs(0, 0)
			.addBox(7.0F, -1.0F, 15.0F, 2.0F, 4.0F, 1.0F), PartPose.offset(0, 8.0F, 0));

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(NaturalistChestBlockEntity chest, State state, float partialTick, Vec3 camera,
								   @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(chest, state, partialTick, camera, breakProgress);
		state.facing = chest.getBlockState().getValue(BaseBlock.FACING);
		float open = 1.0F - Mth.lerp(partialTick, chest.prevLidAngle, chest.lidAngle);
		state.lidRotation = -((1.0F - open * open * open) * Mth.HALF_PI);
	}

	@Override
	public void submit(State state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera) {
		this.parts.submit(stack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.facing, state.lidRotation, state.breakProgress);
	}
}
