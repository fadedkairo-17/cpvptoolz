package dev.cpvptoolz.module;

import java.util.List;

import dev.cpvptoolz.module.combat.ArrowHitboxes;
import dev.cpvptoolz.module.combat.ClearView;
import dev.cpvptoolz.module.combat.OneHandedCrossbow;
import dev.cpvptoolz.module.combat.ShieldStatuses;
import dev.cpvptoolz.module.crystal.CrystalSpot;
import dev.cpvptoolz.module.crystal.Glow;
import dev.cpvptoolz.module.crystal.SteadyCrystals;
import dev.cpvptoolz.module.hud.ArmorAlert;
import dev.cpvptoolz.module.hud.CooldownTimer;
import dev.cpvptoolz.module.hud.PopCounter;
import dev.cpvptoolz.module.hud.SupplyHud;
import dev.cpvptoolz.module.hud.TotemAlert;

/** Every module, in menu order. */
public final class Modules {
	public static final OneHandedCrossbow ONE_HANDED_CROSSBOW = new OneHandedCrossbow();
	public static final ArrowHitboxes ARROW_HITBOXES = new ArrowHitboxes();
	public static final ShieldStatuses SHIELD_STATUSES = new ShieldStatuses();
	public static final ClearView CLEAR_VIEW = new ClearView();
	public static final Glow GLOW = new Glow();
	public static final SteadyCrystals STEADY_CRYSTALS = new SteadyCrystals();
	public static final CrystalSpot CRYSTAL_SPOT = new CrystalSpot();
	public static final TotemAlert TOTEM_ALERT = new TotemAlert();
	public static final PopCounter POP_COUNTER = new PopCounter();
	public static final SupplyHud SUPPLY_HUD = new SupplyHud();
	public static final CooldownTimer COOLDOWN_TIMER = new CooldownTimer();
	public static final ArmorAlert ARMOR_ALERT = new ArmorAlert();

	public static final List<Module> ALL = List.of(
			ONE_HANDED_CROSSBOW, ARROW_HITBOXES, SHIELD_STATUSES, CLEAR_VIEW,
			GLOW, STEADY_CRYSTALS, CRYSTAL_SPOT,
			TOTEM_ALERT, POP_COUNTER, SUPPLY_HUD, COOLDOWN_TIMER, ARMOR_ALERT);

	private Modules() {
	}
}
