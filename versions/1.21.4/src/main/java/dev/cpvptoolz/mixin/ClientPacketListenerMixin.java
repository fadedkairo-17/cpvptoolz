package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cpvptoolz.module.Modules;
import dev.cpvptoolz.module.combat.ClearView;
import dev.cpvptoolz.module.combat.Shields;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
	@WrapOperation(
			method = "handleEntityEvent",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;handleEntityEvent(B)V"))
	private void cpvptoolz$onShieldStunned(Entity entity, byte event, Operation<Void> original) {
		original.call(entity, event);

		if (event == Shields.STUNNED_EVENT && entity instanceof Player player) {
			Modules.SHIELD_STATUSES.stun(player, Shields.STUN_TICKS);
		}
	}

	/** The only emitter started from an entity event is the totem pop. */
	@WrapOperation(
			method = "handleEntityEvent",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/ParticleEngine;createTrackingEmitter(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/particles/ParticleOptions;I)V"))
	private void cpvptoolz$onTotemPop(ParticleEngine engine, Entity entity, ParticleOptions particle, int lifetime, Operation<Void> original) {
		boolean self = entity == Minecraft.getInstance().player;

		if (self) {
			Modules.TOTEM_ALERT.onOwnPop();
		}

		if (entity instanceof Player player) {
			Modules.POP_COUNTER.onPop(player);
		}

		if (!self || !Modules.CLEAR_VIEW.hidesOwnTotemParticles()) {
			original.call(engine, entity, particle, lifetime);
		}
	}

	@WrapOperation(
			method = "handleExplosion",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
	private void cpvptoolz$explosionParticle(ClientLevel level, ParticleOptions particle, double x, double y, double z,
			double dx, double dy, double dz, Operation<Void> original) {
		// Plain ifs: a switch on an enum would add a synthetic class to the mixin package.
		ClearView.Explosions mode = Modules.CLEAR_VIEW.explosions();

		if (mode == ClearView.Explosions.VANILLA) {
			original.call(level, particle, x, y, z, dx, dy, dz);
		} else if (mode == ClearView.Explosions.SMALL) {
			// One puff instead of the emitter that spawns dozens of them.
			original.call(level, ParticleTypes.EXPLOSION, x, y, z, 1.0, 0.0, 0.0);
		}
	}
}
