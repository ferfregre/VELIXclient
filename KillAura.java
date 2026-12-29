package dev.velix.module.combat;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.InteractionHand;

import java.util.Comparator;

/**
 * Basic client-side target selection and cooldown-aware attack module.
 * Rotation spoofing is intentionally kept out until the 26.3 packet method
 * signatures can be verified against the exact Loom mappings.
 */
public final class KillAura {
    private static boolean enabled;
    private static LivingEntity target;
    private static long lastAttack;
    private static long attackDelayMs = 500L;
    private static double range = 4.0;
    private static double aimFovDegrees = 12.0;

    private KillAura() {}

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> tick(mc));
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        if (!value) target = null;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static double getRange() { return range; }
    public static void setRange(double value) { range = Math.clamp(value, 2.0, 6.0); }
    public static long getAttackDelayMs() { return attackDelayMs; }
    public static void setAttackDelayMs(long value) { attackDelayMs = Math.clamp(value, 100L, 1000L); }
    public static double getAimFovDegrees() { return aimFovDegrees; }
    public static void setAimFovDegrees(double value) { aimFovDegrees = Math.clamp(value, 2.0, 45.0); }
    public static LivingEntity getTarget() {
        return target;
    }

    private static void tick(Minecraft mc) {
        if (!enabled || mc.player == null || mc.level == null || mc.isPaused()) {
            target = null;
            return;
        }

        LocalPlayer player = mc.player;
        target = mc.level.getEntitiesOfClass(
                Player.class,
                player.getBoundingBox().inflate(range),
                entity -> entity != player
                        && entity.isAlive()
                        && !entity.isSpectator()
                        && !entity.isCreative()
                        && !entity.isInvisible()
                        && player.hasLineOfSight(entity)
        ).stream()
                .min(Comparator.comparingDouble(player::distanceTo))
                .orElse(null);

        if (target == null || player.distanceTo(target) > range) return;

        // Only attack when the player's current view is already aimed at the target.
        // Silent packet rotations will be added once verified for the 26.3 mappings.
        Vec3 toTarget = target.getEyePosition().subtract(player.getEyePosition()).normalize();
        double dot = player.getLookAngle().dot(toTarget);
        if (dot < Math.cos(Math.toRadians(aimFovDegrees))) return;

        long now = System.currentTimeMillis();
        if (now - lastAttack < attackDelayMs || player.getAttackStrengthScale(0.0F) < 1.0F) return;

        player.attack(target);
        player.swing(InteractionHand.MAIN_HAND);
        lastAttack = now;
    }
}
