package dev.velix.module.combat;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Calculates the server-facing rotation without changing the rendered camera. */
public final class SilentRotation {
    private static float serverYaw;
    private static float serverPitch;
    private static boolean active;

    private SilentRotation() {}

    public static void update(LocalPlayer player, LivingEntity target) {
        if (player == null || target == null) {
            active = false;
            return;
        }

        Vec3 delta = target.getEyePosition().subtract(player.getEyePosition());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        serverYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        serverPitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
        active = true;
    }

    public static void clear() {
        active = false;
    }

    public static boolean isActive() {
        return active;
    }

    public static float getServerYaw() {
        return serverYaw;
    }

    public static float getServerPitch() {
        return serverPitch;
    }
}
