package com.prettydrops.mixin;

import com.prettydrops.PrettyDropsConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds realistic physics to dropped items, layered on top of the vanilla
 * item entity tick: air drag, ground friction, bouncing landings,
 * rolling and water buoyancy.
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    /** Vertical speed the item had before the vanilla tick ran. */
    @Unique
    private double prettydrops$preTickVy;

    /** Horizontal speed the item had before the vanilla tick ran. */
    @Unique
    private Vec3 prettydrops$preTickHoriz;

    @Inject(method = "tick", at = @At("HEAD"))
    private void prettydrops$captureVelocity(CallbackInfo ci) {
        if (!PrettyDropsConfig.enabled) {
            return;
        }
        Entity self = (Entity) (Object) this;
        Vec3 motion = self.getDeltaMovement();
        this.prettydrops$preTickVy = motion.y;
        this.prettydrops$preTickHoriz = new Vec3(motion.x, 0.0, motion.z);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void prettydrops$applyRealisticPhysics(CallbackInfo ci) {
        if (!PrettyDropsConfig.enabled) {
            return;
        }
        ItemEntity self = (ItemEntity) (Object) this;
        if (self.level().isClientSide()) {
            return;
        }
        if (self.hasPickUpDelay() && self.getAge() < 2) {
            return;
        }
        if (self.getItem().isEmpty()) {
            return;
        }

        Vec3 motion = self.getDeltaMovement();
        boolean inWater = self.isInWater();
        boolean landed = self.verticalCollision && this.prettydrops$preTickVy < -PrettyDropsConfig.minBounceSpeed;
        boolean sliding = self.verticalCollisionBelow && !inWater;

        if (landed && !inWater) {
            // Bounce: keep a share of the impact speed, bleed horizontal speed.
            double bounce = -this.prettydrops$preTickVy * PrettyDropsConfig.bounceRestitution;
            double keep = PrettyDropsConfig.groundFriction;
            motion = new Vec3(motion.x * keep, bounce, motion.z * keep);
        } else if (inWater) {
            // Sinking is slowed and gently reversed by buoyancy.
            double y = motion.y * 0.85 + PrettyDropsConfig.waterBuoyancy;
            y = Math.clamp(y, -0.08, 0.12);
            motion = new Vec3(motion.x * 0.92, y, motion.z * 0.92);
        } else {
            // Air drag on the way down or up.
            motion = new Vec3(
                    motion.x * PrettyDropsConfig.airDragHorizontal,
                    motion.y * PrettyDropsConfig.airDragVertical,
                    motion.z * PrettyDropsConfig.airDragHorizontal);
        }

        if (sliding) {
            // Friction while the item settles on the ground.
            motion = new Vec3(
                    motion.x * PrettyDropsConfig.groundFriction,
                    motion.y,
                    motion.z * PrettyDropsConfig.groundFriction);
        }

        self.setDeltaMovement(motion);
        self.fallDistance = 0.0;
    }
}
