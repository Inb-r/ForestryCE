package forestry.core.platform.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import forestry.api.ForestryConstants;
import forestry.core.content.machines.MillBlockEntity;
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
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class RainmakerRenderer implements BlockEntityRenderer<MillBlockEntity, RainmakerRenderer.State> {
	private enum Textures {PEDESTAL, EXTENSION, BLADE, CHARGE}

	public static class State extends BlockEntityRenderState {
		int charge;
		float step;
	}

	/** The parts of the rainmaker, shared by the block and its item. */
	public static class Parts {
		private final ModelPart pedestal;
		private final ModelPart column;
		private final ModelPart extension;
		private final ModelPart blade;

		public Parts(ModelPart root) {
			this.pedestal = root.getChild(Textures.PEDESTAL.name());
			this.column = root.getChild(Textures.CHARGE.name());
			this.extension = root.getChild(Textures.EXTENSION.name());
			this.blade = root.getChild(Textures.BLADE.name());
		}

		public void submit(PoseStack stack, SubmitNodeCollector collector, int light, int overlay, int charge, float step,
						   @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
			stack.pushPose();
			part(collector, stack, this.pedestal, "pedestal", light, overlay, crumbling);
			part(collector, stack, this.column, "column_" + Mth.clamp(charge, 0, 7), light, overlay, crumbling);
			part(collector, stack, this.extension, "extension", light, overlay, crumbling);

			stack.pushPose();
			stack.translate(step, 0, 0);
			part(collector, stack, this.blade, "blade", light, overlay, crumbling);
			stack.popPose();

			stack.translate(1, 0, 1);
			stack.mulPose(Axis.YP.rotation(Mth.PI));
			stack.translate(step, 0, 0);
			part(collector, stack, this.blade, "blade", light, overlay, crumbling);
			stack.popPose();
		}

		private static void part(SubmitNodeCollector collector, PoseStack stack, ModelPart part, String name, int light, int overlay,
								 @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
			collector.submitModelPart(part, stack, RenderTypes.entityCutout(ForestryConstants.forestry("textures/block/rainmaker_" + name + ".png")),
				light, overlay, null, -1, crumbling);
		}
	}

	private final Parts parts;

	public RainmakerRenderer(BlockEntityRendererProvider.Context context) {
		this.parts = new Parts(context.bakeLayer(ForestryModelLayers.MILL_LAYER));
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		partdefinition.addOrReplaceChild(Textures.PEDESTAL.name(), CubeListBuilder.create().texOffs(0, 0)
			.addBox(0f, 0f, 0f, 16, 1, 16), PartPose.offset(0, 0, 0));
		partdefinition.addOrReplaceChild(Textures.CHARGE.name(), CubeListBuilder.create().texOffs(0, 0)
			.addBox(0f, 0f, 0f, 4, 15, 4), PartPose.offset(6, 1, 6));
		partdefinition.addOrReplaceChild(Textures.EXTENSION.name(), CubeListBuilder.create().texOffs(0, 0)
			.addBox(0f, 0f, 0f, 14, 2, 2), PartPose.offset(1, 8, 7));
		partdefinition.addOrReplaceChild(Textures.BLADE.name(), CubeListBuilder.create().texOffs(0, 0)
			.addBox(0f, 0f, 0f, 1, 12, 8), PartPose.offset(10, 3, 4));

		return LayerDefinition.create(meshdefinition, 64, 32);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(MillBlockEntity mill, State state, float partialTick, Vec3 camera,
								   @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(mill, state, partialTick, camera, breakProgress);
		state.charge = mill.charge;
		state.step = getBladeStep(mill, partialTick) / 16f;
	}

	@Override
	public void submit(State state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera) {
		this.parts.submit(stack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.charge, state.step, state.breakProgress);
	}

	private static float getBladeStep(MillBlockEntity mill, float partialTick) {
		float progress;

		if (mill.hasLevel()) {
			progress = mill.progress;
			if (mill.stage != 0) {
				float smoothing = mill.speed * partialTick;
				progress = (progress + smoothing);
			}
		} else {
			progress = 0.0f;
		}

		if (progress > 0.5f) {
			return 3.99f - (progress - 0.5f) * 2f * 3.99f;
		} else {
			return progress * 2f * 3.99f;
		}
	}
}
