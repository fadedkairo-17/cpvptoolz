package dev.cpvptoolz.module.crystal;

import dev.cpvptoolz.module.Category;
import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.setting.BoolSetting;
import dev.cpvptoolz.setting.ColorSetting;
import dev.cpvptoolz.util.Boxes;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Colours the block under the crosshair by whether a crystal would go down on it. */
public final class CrystalSpot extends Module {
	private final BoolSetting onlyHolding = add(new BoolSetting("onlyHolding", "Only with crystal in hand", true));
	private final ColorSetting readyColor = add(new ColorSetting("readyColor", "Can place", 0x3DFF7A));
	private final ColorSetting blockedColor = add(new ColorSetting("blockedColor", "Blocked", 0xFF4040));

	private BlockPos target;
	private boolean placeable;

	public CrystalSpot() {
		super("crystal_spot", "Crystal Spot", Category.CRYSTAL, Items.OBSIDIAN,
				"Shows if the obsidian you're aiming at can take a crystal.", false);
	}

	@Override
	public void clear() {
		target = null;
	}

	public boolean isShowing() {
		return isEnabled() && target != null;
	}

	public void extract() {
		target = null;
		Minecraft client = Minecraft.getInstance();

		if (!isEnabled() || client.player == null || client.level == null || client.options.hideGui
				|| !(client.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
			return;
		}

		if (onlyHolding.get() && !client.player.getMainHandItem().is(Items.END_CRYSTAL)
				&& !client.player.getOffhandItem().is(Items.END_CRYSTAL)) {
			return;
		}

		BlockState state = client.level.getBlockState(hit.getBlockPos());

		if (state.is(Blocks.OBSIDIAN) || state.is(Blocks.BEDROCK)) {
			target = hit.getBlockPos();
			placeable = canPlaceCrystal(client.level, target);
		}
	}

	/** Same rule the crystal item uses: air above, and nothing standing in the 1x2x1 space. */
	public static boolean canPlaceCrystal(Level level, BlockPos base) {
		BlockPos above = base.above();
		return level.isEmptyBlock(above)
				&& level.getEntities(null, new AABB(above).expandTowards(0.0, 1.0, 0.0)).isEmpty();
	}

	public void submit(WorldRenderContext context) {
		if (!isShowing()) {
			return;
		}

		Vec3 camera = context.worldState().cameraRenderState.pos;
		AABB block = new AABB(target).inflate(0.003).move(camera.reverse());
		AABB top = new AABB(block.minX, block.maxY, block.minZ, block.maxX, block.maxY + 0.002, block.maxZ);
		ColorSetting color = placeable ? readyColor : blockedColor;
		int line = color.argb();
		int face = color.argb(70);

		context.commandQueue().submitCustomGeometry(context.matrices(), RenderTypes.debugQuads(),
				(pose, out) -> Boxes.fill(pose, out, top, face));
		context.commandQueue().submitCustomGeometry(context.matrices(), RenderTypes.lines(),
				(pose, out) -> Boxes.lines(pose, out, block, line, 3.0F));
	}
}
