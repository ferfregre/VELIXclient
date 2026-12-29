package dev.velix.mixin;

import dev.velix.module.combat.KillAura;
import dev.velix.module.combat.SilentRotation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Unique private float velix$cameraYaw;
    @Unique private float velix$cameraPitch;
    @Unique private boolean velix$spoofed;

    @Inject(method = "sendPosition", at = @At("HEAD"))
    private void velix$applySilentRotation(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        if (!KillAura.isEnabled() || KillAura.getTarget() == null) {
            SilentRotation.clear();
            velix$spoofed = false;
            return;
        }

        SilentRotation.update(player, KillAura.getTarget());
        if (!SilentRotation.isActive()) return;

        velix$cameraYaw = player.getYRot();
        velix$cameraPitch = player.getXRot();
        player.setYRot(SilentRotation.getServerYaw());
        player.setXRot(SilentRotation.getServerPitch());
        velix$spoofed = true;
    }

    @Inject(method = "sendPosition", at = @At("TAIL"))
    private void velix$restoreCameraRotation(CallbackInfo ci) {
        if (!velix$spoofed) return;
        LocalPlayer player = (LocalPlayer) (Object) this;
        player.setYRot(velix$cameraYaw);
        player.setXRot(velix$cameraPitch);
        velix$spoofed = false;
    }
    @ModifyVariable(
            method = "move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Vec3 velix$fixMovementDirection(Vec3 movement) {
        if (!KillAura.isEnabled() || !SilentRotation.isActive()) return movement;

        LocalPlayer player = (LocalPlayer) (Object) this;
        float yawDifference = player.getYRot() - SilentRotation.getServerYaw();
        return movement.yRot((float) Math.toRadians(yawDifference));
    }

}
