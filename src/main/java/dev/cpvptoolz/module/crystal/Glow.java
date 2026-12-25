package dev.cpvptoolz.module.crystal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.cpvptoolz.module.Category;
import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.setting.BoolSetting;
import dev.cpvptoolz.setting.ColorSetting;
import dev.cpvptoolz.setting.NumberSetting;
import dev.cpvptoolz.util.Boxes;
import dev.cpvptoolz.util.Sight;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Gives end crystals and respawn anchors the vanilla "glowing" outline, but only ones the camera can see.
 * Glowing through walls would be an ESP, which servers ban.
 */
public final class Glow extends Module {
	/** Any fully opaque texture works: the outline shader only reads its alpha. */
	private static final RenderType ANCHOR_OUTLINE =
			RenderTypes.outline(Identifier.withDefaultNamespace("textures/block/respawn_anchor_bottom.png"));

	private final BoolSetting crystals = add(new BoolSetting("crystals", "Crystals", true));
	private final ColorSetting crystalColor = add(new ColorSetting("crystalColor", "Crystal color", 0xFF5CF4));
	private final BoolSetting anchors = add(new BoolSetting("anchors", "Anchors", true));
	private final ColorSetting chargedColor = add(new ColorSetting("chargedColor", "Charged anchor", 0xFFC23D));
	private final ColorSetting emptyColor = add(new ColorSetting("emptyColor", "Empty anchor", 0x8A5CFF));
	private final NumberSetting range = add(new NumberSetting("range", "Range", 32, 8, 64, 4, " blocks"));

	/** Crystal entity id to whether it was in sight, worked out at most once per tick. */
	private final Map<Integer, Boolean> crystalSight = new HashMap<>();
	private List<Anchor> visibleAnchors = List.of();

	private record Anchor(BlockPos pos, boolean charged) {
	}

	public Glow() {
		super("glow", "Crystal & Anchor Glow", Category.CRYSTAL, Items.RESPAWN_ANCHOR,
				"Glowing outline on crystals and anchors you can see.", true);
	}

	@Override
	public void tick(Minecraft client) {
		crystalSight.clear();
		visibleAnchors = anchors.get() ? findVisibleAnchors(client.level, cameraPos()) : List.of();
	}

	@Override
	public void clear() {
		crystalSight.clear();
		visibleAnchors = List.of();
	}

	private static Vec3 cameraPos() {
		return Minecraft.getInstance().gameRenderer.getMainCamera().position();
	}

	/** Outline colour for a crystal, or 0 for none. */
	public int crystalOutline(EndCrystal crystal) {
		if (!isEnabled() || !crystals.get()) {
			return 0;
		}

		Vec3 camera = cameraPos();

		if (crystal.distanceToSqr(camera) > (double) range.get() * range.get()) {
			return 0;
		}

		boolean seen = crystalSight.computeIfAbsent(crystal.getId(),
				id -> Sight.canSee(crystal.level(), camera, crystal.getBoundingBox().deflate(0.3), null));
		return seen ? crystalColor.argb() : 0;
	}

	public int visibleAnchorCount() {
		return visibleAnchors.size();
	}

	private List<Anchor> findVisibleAnchors(ClientLevel level, Vec3 camera) {
		List<Anchor> found = new ArrayList<>();
		BlockPos center = BlockPos.containing(camera);
		int reach = range.get();
		double reachSqr = (double) reach * reach;

		for (int chunkX = SectionPos.blockToSectionCoord(center.getX() - reach); chunkX <= SectionPos.blockToSectionCoord(center.getX() + reach); chunkX++) {
			for (int chunkZ = SectionPos.blockToSectionCoord(center.getZ() - reach); chunkZ <= SectionPos.blockToSectionCoord(center.getZ() + reach); chunkZ++) {
				ChunkAccess chunk = level.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);

				if (chunk == null) {
					continue;
				}

				LevelChunkSection[] sections = chunk.getSections();

				for (int index = 0; index < sections.length; index++) {
					int minY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(index));

					if (minY > center.getY() + reach || minY + 15 < center.getY() - reach) {
						continue;
					}

					// The palette check skips nearly every section without looking at its 4096 blocks.
					if (!sections[index].hasOnlyAir() && sections[index].maybeHas(state -> state.is(Blocks.RESPAWN_ANCHOR))) {
						scanSection(level, sections[index], SectionPos.sectionToBlockCoord(chunkX), minY,
								SectionPos.sectionToBlockCoord(chunkZ), camera, reachSqr, found);
					}
				}
			}
		}

		return found;
	}

	private static void scanSection(ClientLevel level, LevelChunkSection section, int minX, int minY, int minZ,
			Vec3 camera, double reachSqr, List<Anchor> found) {
		for (int y = 0; y < 16; y++) {
			for (int z = 0; z < 16; z++) {
				for (int x = 0; x < 16; x++) {
					BlockState state = section.getBlockState(x, y, z);

					if (!state.is(Blocks.RESPAWN_ANCHOR)) {
						continue;
					}

					BlockPos pos = new BlockPos(minX + x, minY + y, minZ + z);

					if (camera.distanceToSqr(Vec3.atCenterOf(pos)) <= reachSqr
							&& Sight.canSee(level, camera, new AABB(pos).deflate(0.05), pos)) {
						found.add(new Anchor(pos, state.getValue(RespawnAnchorBlock.CHARGE) > 0));
					}
				}
			}
		}
	}

	/** The outline pass only runs when something claims to glow, and blocks can't do that on their own. */
	public void extract(WorldExtractionContext context) {
		if (isEnabled() && !visibleAnchors.isEmpty()) {
			context.worldState().haveGlowingEntities = true;
		}
	}

	public void submit(WorldRenderContext context) {
		if (!isEnabled() || visibleAnchors.isEmpty()) {
			return;
		}

		Vec3 camera = context.worldState().cameraRenderState.pos;
		PoseStack poseStack = context.matrices();
		int charged = chargedColor.argb();
		int empty = emptyColor.argb();

		for (Anchor anchor : visibleAnchors) {
			AABB box = new AABB(anchor.pos()).move(camera.reverse());
			context.commandQueue().submitCustomGeometry(poseStack, ANCHOR_OUTLINE,
					(pose, out) -> Boxes.outline(pose, out, box, anchor.charged() ? charged : empty));
		}
	}
}
