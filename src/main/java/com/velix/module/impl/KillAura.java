package com.velix.module.impl;

import com.velix.module.Module;
import com.velix.setting.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.*;

public class KillAura extends Module {

    // ==================== НАСТРОЙКИ ====================
    public final NumberSetting aimSpeed = new NumberSetting("Aim Speed", 1.0f, 0.1f, 3.0f, 0.05f);
    public final ModeSetting rotationMode = new ModeSetting("Rotation",
            "Human", new String[]{"Human","Fast","Smooth","Legit","Matrix","Vulcan","Grim","Spartan","NCP","Off"});
    public final BooleanSetting gcdAlign = new BooleanSetting("GCD Align", true);
    public final BooleanSetting antiPattern = new BooleanSetting("Anti-Pattern", true);
    public final NumberSetting jitter = new NumberSetting("Jitter", 0.08f, 0f, 0.3f, 0.01f);
    public final NumberSetting maxYawStep = new NumberSetting("Max Yaw Step", 30f, 5f, 90f, 1f);
    public final NumberSetting speedRandMs = new NumberSetting("Speed Random (ms)", 0f, 0f, 200f, 10f);
    public final BooleanSetting moveFix = new BooleanSetting("Move Fix", true);
    public final BooleanSetting onlyCrits = new BooleanSetting("Only Crits", false);

    public final ModeSetting targetType = new ModeSetting("Target Type", "Players",
            new String[]{"All","Players","Mobs"});
    public final ModeSetting targetArmor = new ModeSetting("Armor Filter", "All",
            new String[]{"All","Armored","Naked"});
    public final ModeSetting aimPoint = new ModeSetting("Aim Point", "Eyes",
            new String[]{"Eyes","Body","Legs"});
    public final BooleanSetting checkVisibility = new BooleanSetting("Visibility", true);
    public final BooleanSetting ignoreInvisible = new BooleanSetting("Ignore Invis", true);
    public final BooleanSetting ignoreCreative = new BooleanSetting("Ignore Creative", true);
    public final BooleanSetting ignoreSpectators = new BooleanSetting("Ignore Spec", true);
    public final BooleanSetting ignoreNamed = new BooleanSetting("Ignore Named", false);
    public final BooleanSetting ignoreTeammates = new BooleanSetting("Ignore Team", true);
    public final NumberSetting minHp = new NumberSetting("Min HP", 0f, 0f, 20f, 1f);
    public final NumberSetting maxHp = new NumberSetting("Max HP", 20f, 0f, 20f, 1f);
    public final NumberSetting fovAngle = new NumberSetting("FOV", 180f, 10f, 180f, 5f);
    public final ModeSetting sortMode = new ModeSetting("Sort", "Distance",
            new String[]{"Distance","Health","FOV","Threat","Armor"});

    public final NumberSetting reactionMin = new NumberSetting("Reaction Min", 120f, 50f, 500f, 10f);
    public final NumberSetting reactionMax = new NumberSetting("Reaction Max", 250f, 50f, 500f, 10f);
    public final NumberSetting attackDelayMin = new NumberSetting("Attack Min", 100f, 50f, 300f, 5f);
    public final NumberSetting attackDelayMax = new NumberSetting("Attack Max", 150f, 50f, 300f, 5f);
    public final NumberSetting missChance = new NumberSetting("Miss Chance", 0.04f, 0f, 0.2f, 0.01f);

    // ==================== СОСТОЯНИЕ ====================
    private LivingEntity target;
    private float spoofYaw, spoofPitch, previousYawStep;
    private long lastAttack, lastSwitch, targetAcquiredAt, reactionDelayMs;

    private static KillAura instance;

    public KillAura() {
        super("KillAura");
        instance = this;
        for (Setting<?> s : List.of(aimSpeed, rotationMode, gcdAlign, antiPattern, jitter,
                maxYawStep, speedRandMs, moveFix, onlyCrits, targetType, targetArmor, aimPoint,
                checkVisibility, ignoreInvisible, ignoreCreative, ignoreSpectators,
                ignoreNamed, ignoreTeammates, minHp, maxHp, fovAngle, sortMode,
                reactionMin, reactionMax, attackDelayMin, attackDelayMax, missChance))
            addSetting(s);
    }

    @Override public void onDisable() { target = null; }

    // ==================== ТИК ====================
    @Override
    public void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        ClientPlayerEntity player = mc.player;

        LivingEntity newT = selectTarget(mc, player);
        if (newT != target) {
            if (target != null && newT != null && System.currentTimeMillis() - lastSwitch < 300) {
                newT = target;
            }
            if (newT != target) {
                target = newT;
                lastSwitch = System.currentTimeMillis();
                targetAcquiredAt = lastSwitch;
                reactionDelayMs = rnd(reactionMin.value, reactionMax.value);
                previousYawStep = 0;
            }
        }
        if (target == null || !target.isAlive()) { target = null; return; }

        // Углы на цель
        Vec3d aim = aimPointOf(target);
        Vec3d eye = player.getEyePos();
        double dx = aim.x - eye.x, dy = aim.y - eye.y, dz = aim.z - eye.z;
        double dist = Math.sqrt(dx*dx + dz*dz);
        float wantYaw = (float) (Math.toDegrees(Math.atan2(dz, dx))) - 90f;
        float wantPitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));

        applyRotation(player, wantYaw, wantPitch, mc);

        long now = System.currentTimeMillis();
        if (now - targetAcquiredAt < reactionDelayMs) return;
        if (now - lastAttack < attackDelayMin.value + rnd(0, speedRandMs.value)) return;
        if (!aimHits(player, target)) return;
        if (onlyCrits.value && !isCrit(player)) return;
        if (missChance.value > 0 && Math.random() < missChance.value) return;

        // Пакет взгляда + атака
        player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                spoofYaw, spoofPitch, player.isOnGround(), player.horizontalCollision));
        mc.interactionManager.attackEntity(player, target);
        player.swingHand(Hand.MAIN_HAND);
        lastAttack = now;
    }

    // ==================== РОТАЦИЯ ====================
    private void applyRotation(ClientPlayerEntity player, float wantYaw, float wantPitch, MinecraftClient mc) {
        float dYaw = MathHelper.wrapDegrees(wantYaw - spoofYaw);
        float dPitch = wantPitch - spoofPitch;

        if (rotationMode.value.equals("Off")) { spoofYaw = wantYaw; spoofPitch = wantPitch; return; }

        float speed = aimSpeed.value;
        switch (rotationMode.value) {
            case "Human" -> speed *= Math.abs(dYaw) > 30 ? 1.5f : Math.abs(dYaw) > 10 ? 1.0f : 0.5f;
            case "Fast" -> speed *= 1.8f;
            case "Smooth" -> speed *= 0.5f;
            case "Legit" -> speed *= 0.3f;
            case "Matrix" -> speed *= 1.2f;
            case "Vulcan" -> speed *= 1.0f;
            case "Grim" -> speed *= 1.0f;
            case "Spartan" -> speed *= 0.8f;
            case "NCP" -> speed *= 1.5f;
        }

        float sYaw = dYaw * speed, sPitch = dPitch * speed;

        // Лимит шага
        float limit = rotationMode.value.equals("Grim") ? 10f
                : rotationMode.value.equals("Matrix") ? 20f : maxYawStep.value;
        sYaw = MathHelper.clamp(sYaw, -limit, limit);
        sPitch = MathHelper.clamp(sPitch, -limit, limit);

        // Anti-pattern
        if (antiPattern.value && Math.abs(sYaw - previousYawStep) <= 3f)
            sYaw = previousYawStep + 3.1f;
        previousYawStep = sYaw;

        // GCD align
        if (gcdAlign.value) {
            float sens = (float) (double) mc.options.getMouseSensitivity().getValue();
            float base = sens * 0.6f + 0.2f;
            float gcd = base * base * base * 8f * 0.15f;
            if (gcd > 0) {
                sYaw = Math.round(sYaw / gcd) * gcd;
                sPitch = Math.round(sPitch / gcd) * gcd;
            }
        }

        // Jitter
        if (jitter.value > 0) {
            sYaw += (float)(Math.random()*jitter.value*2 - jitter.value);
            sPitch += (float)(Math.random()*jitter.value*2 - jitter.value);
        }

        spoofYaw += sYaw;
        spoofPitch = MathHelper.clamp(spoofPitch + sPitch, -90f, 90f);
    }

    // ==================== ВЫБОР ЦЕЛИ ====================
    private LivingEntity selectTarget(MinecraftClient mc, ClientPlayerEntity player) {
        List<LivingEntity> list = new ArrayList<>();
        for (var e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || le == player || !le.isAlive()) continue;
            if (targetType.value.equals("Players") && !(le instanceof PlayerEntity)) continue;
            if (targetType.value.equals("Mobs") && le instanceof PlayerEntity) continue;
            if (ignoreInvisible.value && le.isInvisible()) continue;
            if (ignoreCreative.value && le instanceof PlayerEntity p && p.isCreative()) continue;
            if (ignoreSpectators.value && le instanceof PlayerEntity p && p.isSpectator()) continue;
            if (ignoreNamed.value && le.hasCustomName()) continue;
            if (ignoreTeammates.value && isTeam(player, le)) continue;
            if (le.getHealth() < minHp.value || le.getHealth() > maxHp.value) continue;
            if (player.distanceTo(le) > 6.0) continue;
            if (fovOf(player, le) > fovAngle.value) continue;
            if (targetArmor.value.equals("Armored") && le.getArmor() == 0) continue;
            if (targetArmor.value.equals("Naked") && le.getArmor() > 0) continue;
            if (checkVisibility.value && !player.canSee(le)) continue;
            if (!wallClear(player, le)) continue;
            list.add(le);
        }
        if (list.isEmpty()) return null;
        if (target != null && list.contains(target)) return target;
        switch (sortMode.value) {
            case "Distance" -> list.sort(Comparator.comparingDouble(player::distanceTo));
            case "Health" -> list.sort(Comparator.comparingDouble(LivingEntity::getHealth));
            case "FOV" -> list.sort(Comparator.comparingDouble(e -> fovOf(player, e)));
            case "Threat" -> list.sort((a,b) -> Float.compare(threat(b), threat(a)));
            case "Armor" -> list.sort((a,b) -> Float.compare(a.getArmor(), b.getArmor()));
        }
        return list.get(0);
    }

    // ==================== ХИТ-ЧЕК ====================
    private boolean aimHits(ClientPlayerEntity player, LivingEntity target) {
        Vec3d eye = player.getEyePos();
        Vec3d dir = Vec3d.fromPolar(spoofPitch, spoofYaw);
        Vec3d end = eye.add(dir.multiply(6.0));
        Box box = target.getBoundingBox().expand(0.3);
        if (box.raycast(eye, end).isPresent()) return true;
        Vec3d to = target.getEyePos().subtract(eye).normalize();
        return Math.toDegrees(Math.acos(dir.dotProduct(to))) < 12.0;
    }

    private boolean isCrit(ClientPlayerEntity p) {
        return p.fallDistance > 0 && !p.isOnGround() && !p.isClimbing()
                && !p.isTouchingWater() && !p.isInLava()
                && !p.hasStatusEffect(StatusEffects.BLINDNESS)
                && !p.hasStatusEffect(StatusEffects.LEVITATION)
                && !p.hasVehicle();
    }

    private Vec3d aimPointOf(LivingEntity t) {
        return switch (aimPoint.value) {
            case "Body" -> new Vec3d(t.getX(), t.getY() + t.getHeight()*0.5, t.getZ());
            case "Legs" -> new Vec3d(t.getX(), t.getY() + t.getHeight()*0.2, t.getZ());
            default -> t.getEyePos();
        };
    }

    private boolean wallClear(ClientPlayerEntity player, LivingEntity t) {
        var hit = MinecraftClient.getInstance().world.raycast(new RaycastContext(
                player.getEyePos(), t.getEyePos(),
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE, player));
        return hit.getType() == net.minecraft.util.hit.HitResult.Type.MISS;
    }

    private float fovOf(ClientPlayerEntity p, LivingEntity le) {
        Vec3d dir = new Vec3d(le.getX(), le.getY(), le.getZ()).subtract(p.getEyePos()).normalize();
        Vec3d look = Vec3d.fromPolar(p.getPitch(), p.getYaw());
        return (float) Math.toDegrees(Math.acos(dir.dotProduct(look)));
    }

    private boolean isTeam(ClientPlayerEntity p, LivingEntity le) {
        return le instanceof PlayerEntity pl && p.getScoreboardTeam() != null
                && p.getScoreboardTeam().equals(pl.getScoreboardTeam());
    }

    private float threat(LivingEntity le) {
        return (le.getMainHandStack().isEmpty()?0:0.5f)
                + (le.getArmor()/20f)*0.35f + (le.isBlocking()?0.15f:0f);
    }

    private static long rnd(float a, float b) {
        return (long)(a + Math.random() * Math.max(1, b - a));
    }

    // ==================== ДОСТУП ДЛЯ MIXIN ====================
    public static float getSpoofYaw(float fallback) {
        return instance != null && instance.target != null ? instance.spoofYaw : fallback;
    }
    public static float getSpoofPitch(float fallback) {
        return instance != null && instance.target != null ? instance.spoofPitch : fallback;
    }
    public static boolean isActive() {
        return instance != null && instance.enabled && instance.target != null;
    }
    public static boolean isMoveFix() {
        return isActive() && instance.moveFix.value;
    }
}
