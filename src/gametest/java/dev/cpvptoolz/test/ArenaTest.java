package dev.cpvptoolz.test;

import java.util.Set;
import java.util.UUID;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import com.terraformersmc.modmenu.api.ModMenuApi;

import dev.cpvptoolz.CPvPToolz;
import dev.cpvptoolz.Config;
import dev.cpvptoolz.gui.HudEditScreen;
import dev.cpvptoolz.gui.ModuleScreen;
import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.module.Modules;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.embedded.EmbeddedChannel;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.minecraft.client.CameraType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/** Boots a real client, builds a small crystal arena and checks each module against it. */
@SuppressWarnings("UnstableApiUsage")
public final class ArenaTest implements FabricClientGameTest {
	private ClientGameTestContext context;
	private TestSingleplayerContext world;

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		context.runOnClient(client -> client.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0));
		configRoundTrip();
		modMenuEntry();
		context.setScreen(() -> new ModuleScreen(null));
		context.waitTicks(20);
		shot("menu_from_title");
		context.setScreen(() -> new HudEditScreen(null));
		context.waitTicks(5);
		shot("hud_editor_from_title");
		context.setScreen(() -> new com.terraformersmc.modmenu.gui.ModsScreen(null));
		context.waitTicks(20);
		shot("mod_list");
		context.setScreen(net.minecraft.client.gui.screens.TitleScreen::new);

		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			world = singleplayer;
			world.getClientWorld().waitForChunksRender();
			run("gamerule minecraft:advance_time false", "time set noon", "gamemode creative @a", "tp @a 0.5 -60 0.5 0 8");

			// CPVP_TEST_ONLY=menu skips the arena for a quick look at the screens.
			if (!"menu".equals(System.getenv("CPVP_TEST_ONLY"))) {
				glow();
				arrows();
				crossbow();
				shields();
				crystalModules();
			}

			menu();
			hud();
			popsAndClearView();
		}
	}

	// Checks that need no world

	private void configRoundTrip() {
		context.runOnClient(client -> {
			JsonObject before = Config.write();
			Modules.ALL.forEach(Module::toggle);
			Modules.STEADY_CRYSTALS.settings().forEach(setting -> {
				if (setting.key().equals("spin")) {
					setting.fromJson(new com.google.gson.JsonPrimitive(130));
				}
			});
			JsonObject changed = Config.write();
			check(!before.equals(changed), "toggling should change the saved config");
			Config.read(before);
			check(Config.write().equals(before), "config should survive a save and load");

			JsonObject broken = new JsonObject();
			JsonObject glow = new JsonObject();
			glow.addProperty("range", "not a number");
			broken.add("glow", glow);
			Config.read(broken);
			check(Config.write().equals(before), "a bad value should leave the setting alone");
		});
	}

	private void modMenuEntry() {
		context.runOnClient(client -> {
			boolean found = FabricLoader.getInstance().getEntrypointContainers("modmenu", ModMenuApi.class).stream()
					.filter(entry -> entry.getProvider().getMetadata().getId().equals(CPvPToolz.MOD_ID))
					.map(EntrypointContainer::getEntrypoint)
					.anyMatch(api -> api.getModConfigScreenFactory().create(null) instanceof ModuleScreen);
			check(found, "Mod Menu should open the module screen");
		});
	}

	// In-world checks

	private void glow() {
		run("fill -4 -60 6 4 -60 6 obsidian",
				"setblock -3 -59 6 respawn_anchor[charges=0]",
				"setblock -1 -59 6 respawn_anchor[charges=3]",
				"summon end_crystal 1.5 -59 6.5 {ShowBottom:0b}",
				// Sealed box: an anchor and a crystal nobody can see.
				"fill 4 -60 8 10 -55 14 stone hollow",
				"setblock 6 -59 11 respawn_anchor[charges=1]",
				"summon end_crystal 8.5 -59 11.5 {ShowBottom:0b,Tags:[\"hidden\"]}");
		context.waitTicks(10);
		context.runOnClient(client -> {
			check(Modules.GLOW.visibleAnchorCount() == 2, "expected 2 visible anchors, got " + Modules.GLOW.visibleAnchorCount());
			int glowing = 0;
			int hidden = 0;

			for (var entity : client.level.entitiesForRendering()) {
				if (entity instanceof EndCrystal crystal) {
					if (Modules.GLOW.crystalOutline(crystal) != 0) {
						glowing++;
					} else {
						hidden++;
					}
				}
			}

			check(glowing == 1 && hidden == 1, "one crystal in the open should glow and the walled one should not, got " + glowing + "/" + hidden);
		});
		shot("glow_on");
		set(Modules.GLOW, false);
		shot("glow_off");
		set(Modules.GLOW, true);
	}

	private void arrows() {
		run("kill @e[type=end_crystal]", "fill -4 -60 6 10 -55 14 air", "tp @a 0.5 -60 0.5 0 0");
		String[] potions = {"poison", "slowness", "harming", "healing", "slow_falling", "turtle_master", "weakness"};

		for (int i = 0; i < potions.length; i++) {
			run("summon arrow " + (3.0 - i) + " -58.6 4.5 {NoGravity:1b,Rotation:[60f,0f],item:{id:\"minecraft:tipped_arrow\",count:1,"
					+ "components:{\"minecraft:potion_contents\":{potion:\"minecraft:" + potions[i] + "\"}}}}");
		}

		run("summon arrow 1.5 -57.6 4.5 {NoGravity:1b,Rotation:[60f,0f]}", "summon spectral_arrow -0.5 -57.6 4.5 {NoGravity:1b,Rotation:[60f,0f]}");
		context.waitTicks(5);
		context.runOnClient(client -> {
			int tinted = 0;

			for (var entity : client.level.entitiesForRendering()) {
				if (entity instanceof Arrow arrow && Modules.ARROW_HITBOXES.look(arrow) != null && Modules.ARROW_HITBOXES.look(arrow).tinted()) {
					tinted++;
				}
			}

			check(tinted == potions.length, "every tipped arrow should be tinted, got " + tinted);
		});
		shot("arrows_on");
		set(Modules.ARROW_HITBOXES, false);
		shot("arrows_off");
		set(Modules.ARROW_HITBOXES, true);
		run("kill @e[type=arrow]", "kill @e[type=spectral_arrow]");
	}

	private void crossbow() {
		run("item replace entity @a weapon.mainhand with crossbow[charged_projectiles=[{id:\"minecraft:arrow\",count:1}]]",
				"item replace entity @a weapon.offhand with totem_of_undying");
		context.waitTicks(20);
		context.runOnClient(client -> check(Modules.ONE_HANDED_CROSSBOW.showsBothHands(client.player), "offhand should stay visible with a loaded crossbow"));
		shot("crossbow_first_on");
		camera(CameraType.THIRD_PERSON_FRONT);
		shot("crossbow_third_on");
		set(Modules.ONE_HANDED_CROSSBOW, false);
		shot("crossbow_third_off");
		camera(CameraType.FIRST_PERSON);
		shot("crossbow_first_off");
		set(Modules.ONE_HANDED_CROSSBOW, true);

		run("item replace entity @a weapon.mainhand with crossbow", "give @a arrow 5");
		context.waitTicks(20);
		context.getInput().holdKey(options -> options.keyUse);
		context.waitTicks(16);
		shot("crossbow_reload_first");
		camera(CameraType.THIRD_PERSON_FRONT);
		shot("crossbow_reload_third");
		camera(CameraType.FIRST_PERSON);
		context.getInput().releaseKey(options -> options.keyUse);
		run("clear @a");
	}

	/** Uses a second player on the server, so the stun reaches the client the way it does on a real one. */
	private void shields() {
		run("gamemode survival @a", "effect give @a resistance 600 4 true", "tp @a 0.5 -60 0.5 0 0",
				"item replace entity @a weapon.mainhand with netherite_axe");
		UUID rivalId = world.getServer().computeOnServer(server -> {
			GameProfile profile = new GameProfile(UUID.randomUUID(), "Rival");
			CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
			ServerPlayer rival = new ServerPlayer(server, server.overworld(), profile, cookie.clientInformation());
			// Nobody is on the other end, and packets that never arrive would stall the test framework.
			Connection connection = new Connection(PacketFlow.SERVERBOUND) {
				@Override
				public void send(Packet<?> packet, ChannelFutureListener listener, boolean flush) {
				}
			};
			new EmbeddedChannel(connection);
			server.getPlayerList().placeNewPlayer(connection, rival, cookie);
			rival.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			rival.setGameMode(GameType.SURVIVAL);
			rival.teleportTo(server.overworld(), 0.5, -60.0, 2.9, Set.of(), 180.0F, 0.0F, false);
			return profile.id();
		});
		raiseShield(rivalId);
		context.waitTicks(20);
		checkStunned(rivalId, false, "a raised shield should start out green");
		shot("shield_other_ready");

		context.getInput().pressKey(options -> options.keyAttack);
		context.waitTicks(4);
		world.getServer().runOnServer(server -> {
			ServerPlayer rival = server.getPlayerList().getPlayer(rivalId);
			check(rival.getCooldowns().isOnCooldown(rival.getOffhandItem()), "the axe hit should have stunned the shield on the server");
		});
		checkStunned(rivalId, true, "a shield hit by an axe should turn red");
		shot("shield_other_stunned");
		context.waitTicks(80);
		checkStunned(rivalId, true, "the stun should last five seconds");
		context.waitTicks(20);
		checkStunned(rivalId, false, "the shield should be green again after five seconds");

		// Blocking again before the timer is up means the stun is over.
		run("playsound minecraft:item.shield.break player @a 0.5 -60 2.9");
		checkStunned(rivalId, true, "the disable sound should mark the player standing there");
		context.waitTicks(12);
		raiseShield(rivalId);
		context.waitTicks(4);
		checkStunned(rivalId, false, "blocking again should end the stun early");
		run("item replace entity Rival weapon.offhand with shield[base_color=\"blue\",banner_patterns=[{pattern:\"minecraft:creeper\",color:\"white\"}],enchantment_glint_override=true]");
		world.getServer().runOnServer(server -> server.getPlayerList().getPlayer(rivalId).doTick());
		context.waitTicks(5);
		shot("shield_banner");

		// Your own shield, with a banner design that has to stay visible under the colour.
		world.getServer().runOnServer(server -> {
			ItemStack shield = new ItemStack(Items.SHIELD);
			shield.set(DataComponents.BASE_COLOR, DyeColor.BLACK);
			ServerPlayer self = self(server, rivalId);
			self.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			self.setItemInHand(InteractionHand.OFF_HAND, shield);
		});
		context.waitTicks(10);
		context.getInput().holdKey(options -> options.keyUse);
		context.waitTicks(12);
		shot("shield_own_ready");
		world.getServer().runOnServer(server -> {
			ServerPlayer rival = server.getPlayerList().getPlayer(rivalId);
			rival.stopUsingItem();
			rival.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.NETHERITE_AXE));
			rival.attack(self(server, rivalId));
		});
		context.waitTicks(4);
		context.runOnClient(client -> check(Modules.SHIELD_STATUSES.isStunned(client.player, client.player.getOffhandItem()), "your own stunned shield should turn red"));
		checkStunned(rivalId, false, "your stun should not be pinned on the attacker");
		shot("shield_own_stunned");
		set(Modules.SHIELD_STATUSES, false);
		shot("shield_off");
		set(Modules.SHIELD_STATUSES, true);
		context.getInput().releaseKey(options -> options.keyUse);

		world.getServer().runOnServer(server -> server.getPlayerList().remove(server.getPlayerList().getPlayer(rivalId)));
		run("clear @a", "effect clear @a", "gamemode creative @a");
	}

	private void raiseShield(UUID playerId) {
		world.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayer(playerId);
			player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
			player.startUsingItem(InteractionHand.OFF_HAND);

			// Nothing drives this player's ticks, and a shield only blocks after being up for a moment.
			for (int i = 0; i < 10; i++) {
				player.doTick();
			}
		});
	}

	private static ServerPlayer self(net.minecraft.server.MinecraftServer server, UUID rivalId) {
		return server.getPlayerList().getPlayers().stream().filter(player -> !player.getUUID().equals(rivalId)).findFirst().orElseThrow();
	}

	private void checkStunned(UUID playerId, boolean expected, String message) {
		context.runOnClient(client -> {
			Player player = client.level.getPlayerByUUID(playerId);
			check(player != null, "the second player should be visible");
			check(Modules.SHIELD_STATUSES.isStunned(player, player.getOffhandItem()) == expected, message);
		});
	}

	private void crystalModules() {
		set(Modules.STEADY_CRYSTALS, true);
		set(Modules.CRYSTAL_SPOT, true);
		run("setblock 0 -61 3 obsidian", "setblock 2 -61 4 obsidian", "summon end_crystal 2.5 -60 4.5 {ShowBottom:0b}",
				"item replace entity @a weapon.mainhand with end_crystal 64", "tp @a 0.5 -60 0.5 0 28");
		context.waitTicks(10);
		context.runOnClient(client -> check(Modules.CRYSTAL_SPOT.isShowing(), "aiming at obsidian with a crystal should highlight it"));
		shot("crystal_spot_ready");
		run("summon item 0.5 -60 3.5 {Item:{id:\"minecraft:stone\",count:1},NoGravity:1b,PickupDelay:32767}");
		context.waitTicks(5);
		shot("crystal_spot_blocked");
		run("kill @e[type=item]");
	}

	private void menu() {
		context.getInput().pressKey(CPvPToolz.menuKey());
		context.waitForScreen(ModuleScreen.class);
		context.waitTicks(3);
		shot("menu");

		// GUI coordinates for the test window (427x240). The Shield Statuses row: its box toggles it, its name opens its settings.
		click(176, 119);
		context.runOnClient(client -> check(!Modules.SHIELD_STATUSES.isEnabled(), "clicking the checkbox should turn the module off"));
		click(176, 119);
		context.runOnClient(client -> check(Modules.SHIELD_STATUSES.isEnabled(), "clicking it again should turn it back on"));
		click(60, 119, InputConstants.MOUSE_BUTTON_RIGHT);
		context.runOnClient(client -> check(!Modules.SHIELD_STATUSES.isEnabled(), "a right click on the name should turn the module off"));
		click(60, 119, InputConstants.MOUSE_BUTTON_RIGHT);
		click(60, 119);
		context.runOnClient(client -> check(Modules.SHIELD_STATUSES.isEnabled(), "a left click on the name should only open its settings"));
		shot("menu_shields");

		click(216, 130);
		check(shieldSetting("readyOverlay").equals("0"), "the opacity slider should go down to 0%");
		click(408, 130);
		check(shieldSetting("readyOverlay").equals("100"), "the opacity slider should go up to 100%");
		click(213, 224);
		check(shieldSetting("readyOverlay").equals("40"), "Reset Module should put the opacity back");

		// Clicking the anchor sets it off; follow the blast for a few frames.
		click(213, 26);

		for (int frame = 1; frame <= 5; frame++) {
			context.takeScreenshot("blast_" + frame);
			context.waitTicks(3);
		}

		context.setScreen(() -> new HudEditScreen(null));
		context.waitTicks(3);
		shot("hud_editor");
		context.setScreen(() -> null);

		context.getInput().pressKey(CPvPToolz.menuKey());
		context.waitForScreen(ModuleScreen.class);
		context.getInput().pressKey(CPvPToolz.menuKey());
		context.waitForScreen(null);
	}

	private void hud() {
		for (Module module : Modules.ALL) {
			set(module, true);
		}

		run("gamemode survival @a", "effect give @a resistance 600 4 true", "clear @a", "give @a end_crystal 64", "give @a obsidian 20",
				"give @a respawn_anchor 10", "give @a glowstone 40", "give @a totem_of_undying 1", "give @a ender_pearl 16",
				"item replace entity @a armor.chest with netherite_chestplate[damage=560]", "tp @a 0.5 -60 0.5 0 -90");
		context.waitTicks(5);
		context.runOnClient(client -> {
			for (int slot = 0; slot < 9; slot++) {
				if (client.player.getInventory().getItem(slot).is(net.minecraft.world.item.Items.ENDER_PEARL)) {
					client.player.getInventory().setSelectedSlot(slot);
				}
			}
		});
		context.waitTicks(3);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(4);
		shot("hud");
	}

	private void popsAndClearView() {
		run("effect clear @a", "kill @e[type=ender_pearl]", "clear @a", "item replace entity @a weapon.offhand with totem_of_undying", "tp @a 0.5 -60 0.5 0 0");
		context.waitTicks(25);
		run("damage @p 1000 minecraft:generic");
		context.waitTicks(12);
		context.runOnClient(client -> check(Modules.POP_COUNTER.popsOf(client.player) == 1,
				"own pop should be counted once, got " + Modules.POP_COUNTER.popsOf(client.player)));
		shot("totem_pop_clear");

		run("effect clear @a", "effect give @a resistance 60 4 true", "setblock 0 -60 0 fire");
		context.waitTicks(6);
		shot("fire_clear");
		set(Modules.CLEAR_VIEW, false);
		shot("fire_vanilla");
		set(Modules.CLEAR_VIEW, true);

		run("setblock 0 -60 0 air", "gamemode creative @a", "setblock 0 -60 6 obsidian", "summon end_crystal 0.5 -59 6.5 {Tags:[\"boom\"]}");
		context.waitTicks(3);
		run("damage @n[tag=boom] 1 minecraft:generic");
		context.takeScreenshot("explosion_clear");
	}

	// Helpers

	private void run(String... commands) {
		for (String command : commands) {
			world.getServer().runCommand(command);
		}

		context.waitTicks(2);
	}

	private void set(Module module, boolean on) {
		context.runOnClient(client -> module.setEnabled(on));
		context.waitTicks(2);
	}

	private String shieldSetting(String key) {
		return context.computeOnClient(client -> Modules.SHIELD_STATUSES.settings().stream()
				.filter(setting -> setting.key().equals(key)).findFirst().orElseThrow().toJson().toString());
	}

	private void click(double x, double y) {
		click(x, y, InputConstants.MOUSE_BUTTON_LEFT);
	}

	private void click(double x, double y, int button) {
		// The window runs at GUI scale 2.
		context.getInput().setCursorPos(x * 2, y * 2);
		context.getInput().pressMouse(button);
		context.waitTicks(2);
	}

	private void camera(CameraType type) {
		context.runOnClient(client -> client.options.setCameraType(type));
		context.waitTicks(3);
	}

	private void shot(String name) {
		context.waitTicks(2);
		context.takeScreenshot(name);
	}

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
