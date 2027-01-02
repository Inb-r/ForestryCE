package forestry.core.platform.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import forestry.api.ForestryConstants;
import forestry.core.content.energy.blocks.EngineBlock;
import forestry.core.content.energy.tiles.EngineBlockEntity;
import forestry.core.platform.tile.TemperatureState;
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

public class EngineRenderer implements BlockEntityRenderer<EngineBlockEntity, EngineRenderer.State> {
	public static class State extends BlockEntityRenderState {
		Direction facing = Direction.UP;
		float step;
		TemperatureState temperature = TemperatureState.COOL;
	}

	/** The parts and textures of one engine type, shared by the block and its item. */
	public static class Parts {
		private final ModelPart boiler;
		private final ModelPart trunk;
		private final ModelPart piston;
		private final ModelPart extension;
		private final String prefix;

		public Parts(ModelPart root, String prefix) {
			this.boiler = root.getChild("boiler");
			this.trunk = root.getChild("trunk");
			this.piston = root.getChild("piston");
			this.extension = root.getChild("extension");
			this.prefix = prefix;
		}

		private static Identifier texture(String name) {
			return ForestryConstants.forestry("textures/block/" + name + ".png");
		}

		public void submit(PoseStack stack, SubmitNodeCollector collector, int light, int overlay, Direction facing, float step,
						   TemperatureState temperature, @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
			stack.pushPose();
			stack.translate(0.5, 0.5, 0.5);
			switch (facing) {
				case EAST -> stack.mulPose(Axis.ZP.rotation(-Mth.HALF_PI));
				case WEST -> stack.mulPose(Axis.ZP.rotation(Mth.HALF_PI));
				case DOWN -> stack.mulPose(Axis.ZP.rotation(Mth.PI));
				case NORTH -> stack.mulPose(Axis.XP.rotation(-Mth.HALF_PI));
				case SOUTH -> stack.mulPose(Axis.XP.rotation(Mth.HALF_PI));
				default -> {
				}
			}
			stack.translate(-0.5, -0.5, -0.5);

			part(collector, stack, this.boiler, this.prefix + "base", light, overlay, crumbling);

			stack.pushPose();
			stack.translate(0, step / 16, 0);
			part(collector, stack, this.piston, this.prefix + "piston", light, overlay, crumbling);
			stack.popPose();

			String heat = switch (temperature) {
				case OVERHEATING -> "highest";
				case RUNNING_HOT -> "higher";
				case OPERATING_TEMPERATURE -> "high";
				case WARMED_UP -> "medium";
				default -> "low";
			};
			part(collector, stack, this.trunk, "engine_trunk_" + heat, light, overlay, crumbling);

			if (step > 0) {
				for (int i = 0; i <= step + 2; i += 2) {
					part(collector, stack, this.extension, this.prefix + "extension", light, overlay, crumbling);
					stack.translate(0, 2F / 16F, 0);
				}
			}
			stack.popPose();
		}

		private static void part(SubmitNodeCollector collector, PoseStack stack, ModelPart part, String texture, int light, int overlay,
								 @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
			collector.submitModelPart(part, stack, RenderTypes.entityCutout(texture(texture)), light, overlay, null, -1, crumbling);
		}
	}

	private final Parts parts;

	public EngineRenderer(BlockEntityRendererProvider.Context context, String prefix) {
		this.parts = new Parts(context.bakeLayer(ForestryModelLayers.ENGINE_LAYER), prefix);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("boiler", CubeListBuilder.create().texOffs(0, 0)
			.addBox(0, 0, 0, 16, 6, 16), PartPose.offset(0, 0, 0));
		root.addOrReplaceChild("trunk", CubeListBuilder.create().texOffs(0, 0)
			.addBox(0, 0, 0, 8, 12, 8), PartPose.offset(4, 4, 4));
		root.addOrReplaceChild("piston", CubeListBuilder.create().texOffs(0, 0)
			.addBox(0, 0, 0, 12, 4, 12), PartPose.offset(2, 6, 2));
		root.addOrReplaceChild("extension", CubeListBuilder.create().texOffs(0, 0)
			.addBox(0, 0, 0, 10, 2, 10), PartPose.offset(3, 5, 3));

		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(EngineBlockEntity engine, State state, float partialTick, Vec3 camera,
								   @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(engine, state, partialTick, camera, breakProgress);
		state.facing = engine.getBlockState().getValue(EngineBlock.VERTICAL_FACING);
		state.temperature = engine.getTemperatureState();

		float progress = engine.progress;
		if (engine.pistonMoving) {
			progress += engine.pistonSpeedServer * partialTick;
		}
		state.step = progress > 0.5f ? 6f - (progress - 0.5f) * 2f * 6F : progress * 2f * 6f;
	}

	@Override
	public void submit(State state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera) {
		this.parts.submit(stack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.facing, state.step, state.temperature, state.breakProgress);
	}
}
