package com.example.armory;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import org.joml.Vector3f;
import java.util.*;

public class Shooting {
    private static final Map<UUID, Double> NEXT = new HashMap<>();

    public static void fire(ServerPlayer p, boolean aiming) {
        ItemStack s = p.getMainHandItem();
        if (p.isSpectator() || !(s.getItem() instanceof GunItem gun) || s.getOrCreateTag().contains("reloadEnd")) return;
        GunType t = gun.type;
        ServerLevel level = p.serverLevel();
        long now = level.getGameTime();
        double next = NEXT.getOrDefault(p.getUUID(), 0d);
        if (next - now > 100) next = 0; // different world
        if (now < next - 1.5) return;
        NEXT.put(p.getUUID(), Math.max(next, now) + 1200.0 / t.rpm);

        if (GunItem.ammo(s) <= 0) {
            level.playSound(null, p.getX(), p.getY(), p.getZ(), Armory.SOUND.get("empty").get(), SoundSource.PLAYERS, 1f, 1f);
            gun.startReload(p, s);
            return;
        }
        s.getTag().putInt("ammo", GunItem.ammo(s) - 1);
        s.getTag().putInt("wear", Math.min(600, s.getTag().getInt("wear") + 1));

        boolean quiet = GunItem.part(s, Part.Slot.MUZZLE) == Part.SUPPRESSOR;
        level.playSound(null, p.getX(), p.getY(), p.getZ(), Armory.SOUND.get(quiet ? "suppressed" : t.sound).get(),
                SoundSource.PLAYERS, quiet ? 1.2f : 8f, 0.96f + p.getRandom().nextFloat() * 0.08f);

        float spread = aiming ? t.cat.aimSpread : t.cat.hipSpread;
        Part laser = GunItem.part(s, Part.Slot.LASER);
        if (laser != null && !aiming) spread *= 0.6f;
        if (GunItem.part(s, Part.Slot.GRIP) == Part.ANGLED_GRIP) spread *= 0.85f;
        if (t.cat == GunType.Cat.SHOTGUN) spread = aiming ? 0.04f : 0.06f;

        Vec3 eye = p.getEyePosition();
        for (int i = 0; i < t.pellets(); i++) {
            Vec3 dir = p.getLookAngle().add(p.getRandom().nextGaussian() * spread,
                    p.getRandom().nextGaussian() * spread, p.getRandom().nextGaussian() * spread).normalize();
            trace(p, level, eye, dir, t, laser);
        }
        if (!quiet) {
            Vec3 m = eye.add(p.getLookAngle().scale(1.2)).add(0, -0.2, 0);
            level.sendParticles(ParticleTypes.SMOKE, m.x, m.y, m.z, 3, 0.03, 0.03, 0.03, 0.01);
        }
    }

    private static void trace(ServerPlayer p, ServerLevel level, Vec3 start, Vec3 dir, GunType t, Part laser) {
        Vec3 end = start.add(dir.scale(t.cat.range));
        BlockHitResult block = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();

        LivingEntity target = null;
        Vec3 hit = null;
        for (Entity e : level.getEntities(p, new AABB(start, end).inflate(1),
                x -> x instanceof LivingEntity && x.isAlive() && x.isPickable())) {
            Optional<Vec3> o = e.getBoundingBox().inflate(0.1).clip(start, end);
            if (o.isPresent() && (hit == null || start.distanceToSqr(o.get()) < start.distanceToSqr(hit))) {
                target = (LivingEntity) e;
                hit = o.get();
            }
        }
        Vec3 stop = hit != null ? hit : end;
        for (double d = 2; d < Math.min(start.distanceTo(stop), 48); d += 3) {
            Vec3 v = start.add(dir.scale(d));
            level.sendParticles(ParticleTypes.CRIT, v.x, v.y, v.z, 1, 0, 0, 0, 0);
        }
        if (laser != null) {
            Vector3f c = laser == Part.RED_LASER ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
            level.sendParticles(new DustParticleOptions(c, 0.6f), stop.x, stop.y, stop.z, 1, 0, 0, 0, 0);
        }
        if (target != null) {
            float dmg = t.damage;
            double frac = start.distanceTo(hit) / t.cat.range;
            if (frac > 0.5) dmg *= (float) (1.0 - (frac - 0.5) * 0.8); // damage falloff
            if (hit.y > target.getEyeY() - 0.25) dmg *= 1.8f; // headshot
            target.invulnerableTime = 0;
            target.hurt(level.damageSources().playerAttack(p), dmg);
        } else if (block.getType() != HitResult.Type.MISS) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(block.getBlockPos())),
                    stop.x, stop.y, stop.z, 8, 0.05, 0.05, 0.05, 0.05);
        }
    }
}
