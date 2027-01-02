package forestry.core.platform.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import forestry.core.platform.tile.TemperatureState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

/** Item icons for the blocks that are drawn by code. */
public final class CodeItemModels {
	private static void cube(Consumer<Vector3fc> output) {
		for (int i = 0; i < 8; i++) {
			output.accept(new Vector3f(i & 1, (i >> 1) & 1, (i >> 2) & 1));
		}
	}

	public record Engine(String texture) implements NoDataSpecialModelRenderer.Unbaked {
		public static final MapCodec<Engine> CODEC = Codec.STRING.fieldOf("texture").xmap(Engine::new, Engine::texture);

		@Override
		public NoDataSpecialModelRenderer bake(SpecialModelRenderer.BakingContext context) {
			EngineRenderer.Parts parts = new EngineRenderer.Parts(context.entityModelSet().bakeLayer(ForestryModelLayers.ENGINE_LAYER), this.texture);
			return new NoDataSpecialModelRenderer() {
				@Override
				public void submit(PoseStack stack, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
					parts.submit(stack, collector, light, overlay, Direction.UP, 3.0F, TemperatureState.COOL, null);
				}

				@Override
				public void getExtents(Consumer<Vector3fc> output) {
					cube(output);
				}
			};
		}

		@Override
		public MapCodec<Engine> type() {
			return CODEC;
		}
	}

	public record Chest(String texture) implements NoDataSpecialModelRenderer.Unbaked {
		public static final MapCodec<Chest> CODEC = Codec.STRING.fieldOf("texture").xmap(Chest::new, Chest::texture);

		@Override
		public NoDataSpecialModelRenderer bake(SpecialModelRenderer.BakingContext context) {
			NaturalistChestRenderer.Parts parts = new NaturalistChestRenderer.Parts(context.entityModelSet().bakeLayer(ForestryModelLayers.NATURALIST_CHEST_LAYER), this.texture);
			return new NoDataSpecialModelRenderer() {
				@Override
				public void submit(PoseStack stack, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
					parts.submit(stack, collector, light, overlay, Direction.SOUTH, 0, null);
				}

				@Override
				public void getExtents(Consumer<Vector3fc> output) {
					cube(output);
				}
			};
		}

		@Override
		public MapCodec<Chest> type() {
			return CODEC;
		}
	}

	public record Rainmaker() implements NoDataSpecialModelRenderer.Unbaked {
		public static final MapCodec<Rainmaker> CODEC = MapCodec.unit(new Rainmaker());

		@Override
		public NoDataSpecialModelRenderer bake(SpecialModelRenderer.BakingContext context) {
			RainmakerRenderer.Parts parts = new RainmakerRenderer.Parts(context.entityModelSet().bakeLayer(ForestryModelLayers.MILL_LAYER));
			return new NoDataSpecialModelRenderer() {
				@Override
				public void submit(PoseStack stack, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
					parts.submit(stack, collector, light, overlay, 0, 0, null);
				}

				@Override
				public void getExtents(Consumer<Vector3fc> output) {
					cube(output);
				}
			};
		}

		@Override
		public MapCodec<Rainmaker> type() {
			return CODEC;
		}
	}
}
