package com.firekatana;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Nhát chém lửa bay 10 block, hút mục tiêu rồi nổ cột lửa. */
final class FlameWave {
	// Chỉnh sức mạnh ở đây
	private static final double RANGE = 10.0;
	private static final double SPEED = 0.6;          // block mỗi tick
	private static final double PULL_RADIUS = 4.5;
	private static final double BLAST_RADIUS = 6.0;
	private static final float WAVE_DAMAGE = 6.0F;
	private static final float PILLAR_DAMAGE = 30.0F; // 15 tim, chưa trừ giáp
	private static final int GATHER_TICKS = 15;
	private static final int PILLAR_TICKS = 20;

	private static final DustParticleOptions RED = new DustParticleOptions(0xD81E05, 2.5F);
	private static final DustParticleOptions ORANGE = new DustParticleOptions(0xFF8C1A, 2.0F);
	private static final List<FlameWave> ACTIVE = new ArrayList<>();

	private final ServerLevel level;
	private final ServerPlayer owner;
	private final Vec3 dir;
	private final List<LivingEntity> slashed = new ArrayList<>();
	private Vec3 pos;
	private double travelled;
	private int gather;
	private int pillar;

	private FlameWave(ServerLevel level, ServerPlayer owner) {
		this.level = level;
		this.owner = owner;
		float yaw = (float) Math.toRadians(owner.getYRot());
		this.dir = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
		this.pos = owner.position().add(dir);
	}

	static void start(ServerLevel level, ServerPlayer owner) {
		ACTIVE.add(new FlameWave(level, owner));
		level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.5F, 0.6F);
	}

	static void tickAll() {
		Iterator<FlameWave> it = ACTIVE.iterator();
		while (it.hasNext()) {
			if (it.next().tick()) it.remove();
		}
	}

	static void clear() {
		ACTIVE.clear();
	}

	/** Trả về true khi chiêu kết thúc. */
	private boolean tick() {
		if (travelled < RANGE && gather == 0) {
			Vec3 next = pos.add(dir.scale(SPEED));
			BlockPos head = BlockPos.containing(next.add(0, 1.2, 0));
			if (!level.getBlockState(head).getCollisionShape(level, head).isEmpty()) {
				travelled = RANGE; // đụng tường thì dừng và nổ tại đây
				return false;
			}
			pos = next;
			travelled += SPEED;
			drawSlash();
			pull(0.45);
			return false;
		}
		if (gather < GATHER_TICKS) {
			gather++;
			pull(0.6);
			drawVortex();
			return false;
		}
		if (pillar == 0) explode();
		drawPillar();
		return ++pillar >= PILLAR_TICKS;
	}

	private void pull(double strength) {
		for (LivingEntity target : Targets.around(level, pos, PULL_RADIUS, owner)) {
			Vec3 to = pos.subtract(target.position());
			Vec3 motion = to.length() < 0.6 ? to.scale(0.3) : to.normalize().scale(strength);
			target.setDeltaMovement(motion.x, motion.y * 0.5 + 0.05, motion.z);
			target.hurtMarked = true;
			target.igniteForSeconds(6.0F);
			if (!slashed.contains(target)) {
				slashed.add(target);
				target.hurtServer(level, level.damageSources().playerAttack(owner), WAVE_DAMAGE);
			}
		}
	}

	/** Lưỡi liềm lửa khổng lồ, rộng khoảng 8 block, cao 3 block. */
	private void drawSlash() {
		Vec3 side = new Vec3(-dir.z, 0, dir.x);
		for (int i = -16; i <= 16; i++) {
			double t = i / 16.0;
			Vec3 p = pos.add(side.scale(t * 4.0)).add(dir.scale(-t * t * 2.5)).add(0, 1.2 + t * 1.2, 0);
			level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 5, 0.1, 0.35, 0.1, 0.03);
			level.sendParticles(i % 2 == 0 ? RED : ORANGE, p.x, p.y, p.z, 2, 0.15, 0.3, 0.15, 0);
		}
		level.sendParticles(ParticleTypes.LAVA, pos.x, pos.y + 0.5, pos.z, 4, 1.5, 0.3, 1.5, 0);
	}

	private void drawVortex() {
		double radius = PULL_RADIUS * (1.0 - (double) gather / GATHER_TICKS) + 0.5;
		for (int i = 0; i < 24; i++) {
			double a = i * Math.PI / 12 + gather * 0.5;
			level.sendParticles(ParticleTypes.FLAME, pos.x + Math.cos(a) * radius, pos.y + 0.3 + gather * 0.08,
					pos.z + Math.sin(a) * radius, 2, 0.05, 0.1, 0.05, 0.01);
		}
	}

	private void explode() {
		level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 4.0F, 0.7F);
		level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, pos.x, pos.y + 1, pos.z, 3, 1.0, 1.0, 1.0, 0);
		level.sendParticles(ParticleTypes.LAVA, pos.x, pos.y + 1, pos.z, 80, 2.0, 1.0, 2.0, 0);
		for (LivingEntity target : Targets.around(level, pos, BLAST_RADIUS, owner)) {
			target.invulnerableTime = 0; // để cú nổ không bị chặn bởi đòn chém vừa rồi
			target.igniteForSeconds(8.0F);
			target.hurtServer(level, level.damageSources().playerAttack(owner), PILLAR_DAMAGE);
			target.setDeltaMovement(target.getDeltaMovement().add(0, 1.1, 0));
			target.hurtMarked = true;
		}
	}

	private void drawPillar() {
		for (double h = 0; h < 14; h += 0.6) {
			level.sendParticles(ParticleTypes.FLAME, pos.x, pos.y + h, pos.z, 8, 0.9, 0.3, 0.9, 0.05);
			level.sendParticles(RED, pos.x, pos.y + h, pos.z, 6, 1.3, 0.3, 1.3, 0);
		}
		level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y + 13, pos.z, 10, 1.5, 0.5, 1.5, 0.05);
	}
}
