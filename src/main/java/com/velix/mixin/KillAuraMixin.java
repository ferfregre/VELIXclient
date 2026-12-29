package com.velix.mixin;

import com.velix.module.impl.KillAura;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPlayerEntity.class)
public class KillAuraMixin {

    @Redirect(method = "sendMovementPackets", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;getYaw()F"))
    private float hookYaw(ClientPlayerEntity self) {
        return KillAura.getSpoofYaw(self.getYaw());
    }

    @Redirect(method = "sendMovementPackets", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;getPitch()F"))
    private float hookPitch(ClientPlayerEntity self) {
        return KillAura.getSpoofPitch(self.getPitch());
    }

    @Redirect(method = "tickMovement", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getRotationVector()Lnet/minecraft/util/math/Vec3d;"))
    private Vec3d hookMovement(Entity self) {
        if (KillAura.isMoveFix()) {
            return Vec3d.fromPolar(KillAura.getSpoofPitch(self.getPitch()),
                    KillAura.getSpoofYaw(self.getYaw()));
        }
        return self.getRotationVector();
    }

    @Redirect(method = "travel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getRotationVector()Lnet/minecraft/util/math/Vec3d;"))
    private Vec3d hookTravel(Entity self) {
        if (KillAura.isMoveFix()) {
            return Vec3d.fromPolar(KillAura.getSpoofPitch(self.getPitch()),
                    KillAura.getSpoofYaw(self.getYaw()));
        }
        return self.getRotationVector();
    }
}
