package forestry.core.platform.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import forestry.api.ForestryConstants;
import forestry.arboriculture.entities.ForestryBoat;
import forestry.arboriculture.wood.ForestryWoodType;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.joml.Quaternionf;

/** Vanilla's boat shapes with a texture chosen by the wood of each boat. */
public class ForestryBoatRenderer extends EntityRenderer<AbstractBoat, ForestryBoatRenderer.State> {
	public static class State extends BoatRenderState {
		ForestryWoodType wood = ForestryWoodType.CAMELTHORN;
	}

	private final String folder;
	private final BoatModel model;
	private final Model.Simple waterPatch;

	public ForestryBoatRenderer(EntityRendererProvider.Context context, boolean chest) {
		super(context);
		this.shadowRadius = 0.8F;
		this.folder = chest ? "chest_boat" : "boat";
		this.model = new BoatModel(context.bakeLayer(chest ? ModelLayers.OAK_CHEST_BOAT : ModelLayers.OAK_BOAT));
		this.waterPatch = new Model.Simple(context.bakeLayer(ModelLayers.BOAT_WATER_PATCH), texture -> RenderTypes.waterMask());
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(AbstractBoat boat, State state, float partialTicks) {
		super.extractRenderState(boat, state, partialTicks);
		state.wood = boat instanceof ForestryBoat forestry ? forestry.getWoodType() : ForestryWoodType.CAMELTHORN;
		state.yRot = boat.getYRot(partialTicks);
		state.hurtTime = boat.getHurtTime() - partialTicks;
		state.hurtDir = boat.getHurtDir();
		state.damageTime = Math.max(boat.getDamage() - partialTicks, 0.0F);
		state.bubbleAngle = boat.getBubbleAngle(partialTicks);
		state.isUnderWater = boat.isUnderWater();
		state.rowingTimeLeft = boat.getRowingTime(0, partialTicks);
		state.rowingTimeRight = boat.getRowingTime(1, partialTicks);
	}

	@Override
	public void submit(State state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera) {
		Identifier texture = ForestryConstants.forestry("textures/entity/" + this.folder + "/" + state.wood.getSerializedName() + ".png");

		stack.pushPose();
		stack.translate(0.0F, 0.375F, 0.0F);
		stack.mulPose(Axis.YP.rotationDegrees(180.0F - state.yRot));
		if (state.hurtTime > 0.0F) {
			stack.mulPose(Axis.XP.rotationDegrees(Mth.sin(state.hurtTime) * state.hurtTime * state.damageTime / 10.0F * state.hurtDir));
		}
		if (!state.isUnderWater && !Mth.equal(state.bubbleAngle, 0.0F)) {
			stack.mulPose(new Quaternionf().setAngleAxis(state.bubbleAngle * Mth.DEG_TO_RAD, 1.0F, 0.0F, 1.0F));
		}
		stack.scale(-1.0F, -1.0F, 1.0F);
		stack.mulPose(Axis.YP.rotationDegrees(90.0F));
		collector.submitModel(this.model, state, stack, texture, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
		if (!state.isUnderWater) {
			collector.submitModel(this.waterPatch, Unit.INSTANCE, stack, texture, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
		}
		stack.popPose();
		super.submit(state, stack, collector, camera);
	}
}
