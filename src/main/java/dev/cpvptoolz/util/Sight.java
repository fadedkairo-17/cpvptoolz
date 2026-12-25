package dev.cpvptoolz.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Line-of-sight checks. Vanilla's entity outline ignores walls, so the glow module only asks for one
 * when the camera can actually see part of the target.
 */
public final class Sight {
	private Sight() {
	}

	/**
	 * @param self the block being looked for, or null when the target is an entity; hitting it counts as seeing it
	 */
	public static boolean canSee(Level level, Vec3 camera, AABB target, BlockPos self) {
		if (target.contains(camera) || clear(level, camera, target.getCenter(), self)) {
			return true;
		}

		for (int corner = 0; corner < 8; corner++) {
			Vec3 point = new Vec3(
					(corner & 1) == 0 ? target.minX : target.maxX,
					(corner & 2) == 0 ? target.minY : target.maxY,
					(corner & 4) == 0 ? target.minZ : target.maxZ);

			if (clear(level, camera, point, self)) {
				return true;
			}
		}

		return false;
	}

	private static boolean clear(Level level, Vec3 from, Vec3 to, BlockPos self) {
		// VISUAL lets the ray pass through glass, matching what the player sees.
		BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
		return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(self);
	}
}
