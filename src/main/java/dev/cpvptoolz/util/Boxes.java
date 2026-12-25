package dev.cpvptoolz.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.world.phys.AABB;

/** Box geometry for the line, filled-quad and entity-outline render types. */
public final class Boxes {
	private Boxes() {
	}

	/** For {@code RenderTypes.lines()}. */
	public static void lines(PoseStack.Pose pose, VertexConsumer out, AABB box, int argb, float width) {
		float x0 = (float) box.minX;
		float y0 = (float) box.minY;
		float z0 = (float) box.minZ;
		float x1 = (float) box.maxX;
		float y1 = (float) box.maxY;
		float z1 = (float) box.maxZ;

		for (float y : new float[] {y0, y1}) {
			line(pose, out, x0, y, z0, x1, y, z0, argb, width);
			line(pose, out, x1, y, z0, x1, y, z1, argb, width);
			line(pose, out, x1, y, z1, x0, y, z1, argb, width);
			line(pose, out, x0, y, z1, x0, y, z0, argb, width);
		}

		line(pose, out, x0, y0, z0, x0, y1, z0, argb, width);
		line(pose, out, x1, y0, z0, x1, y1, z0, argb, width);
		line(pose, out, x1, y0, z1, x1, y1, z1, argb, width);
		line(pose, out, x0, y0, z1, x0, y1, z1, argb, width);
	}

	private static void line(PoseStack.Pose pose, VertexConsumer out, float x0, float y0, float z0, float x1, float y1, float z1, int argb, float width) {
		float nx = Math.signum(x1 - x0);
		float ny = Math.signum(y1 - y0);
		float nz = Math.signum(z1 - z0);
		out.addVertex(pose, x0, y0, z0).setColor(argb).setNormal(pose, nx, ny, nz).setLineWidth(width);
		out.addVertex(pose, x1, y1, z1).setColor(argb).setNormal(pose, nx, ny, nz).setLineWidth(width);
	}

	/** For {@code RenderTypes.debugQuads()}, which draws both sides of each face. */
	public static void fill(PoseStack.Pose pose, VertexConsumer out, AABB box, int argb) {
		faces(box, (x, y, z, u, v) -> out.addVertex(pose, x, y, z).setColor(argb));
	}

	/** For {@code RenderTypes.outline(texture)}. */
	public static void outline(PoseStack.Pose pose, VertexConsumer out, AABB box, int argb) {
		faces(box, (x, y, z, u, v) -> out.addVertex(pose, x, y, z).setUv(u, v).setColor(argb));
	}

	private static void faces(AABB box, Corner corner) {
		float x0 = (float) box.minX;
		float y0 = (float) box.minY;
		float z0 = (float) box.minZ;
		float x1 = (float) box.maxX;
		float y1 = (float) box.maxY;
		float z1 = (float) box.maxZ;

		quad(corner, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
		quad(corner, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
		quad(corner, x0, y1, z0, x1, y1, z0, x1, y0, z0, x0, y0, z0);
		quad(corner, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
		quad(corner, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
		quad(corner, x1, y1, z0, x1, y1, z1, x1, y0, z1, x1, y0, z0);
	}

	private static void quad(Corner corner, float ax, float ay, float az, float bx, float by, float bz,
			float cx, float cy, float cz, float dx, float dy, float dz) {
		corner.emit(ax, ay, az, 0.0F, 0.0F);
		corner.emit(bx, by, bz, 1.0F, 0.0F);
		corner.emit(cx, cy, cz, 1.0F, 1.0F);
		corner.emit(dx, dy, dz, 0.0F, 1.0F);
	}

	@FunctionalInterface
	private interface Corner {
		void emit(float x, float y, float z, float u, float v);
	}
}
