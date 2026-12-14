package com.firekatana;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Khiên lửa: 5 giây, giảm 60% sát thương, đốt kẻ tấn công, vỡ ra hất văng. */
public final class FireShield {
	private static final int DURATION = 100;   // 5 giây
	private static final int COOLDOWN = 200;   // 10 giây, tính từ lúc khiên vỡ
	private static final double RADIUS = 1.8;
	private static final double BURST_RADIUS = 5.0;
	public static final float DAMAGE_MULTIPLIER = 0.4F;

	private static final DustParticleOptions EMBER = new DustParticleOptions(0xFF5A0A, 1.2F);
	private static final Map<UUID, Integer> ACTIVE = new HashMap<>();
	private static final Map<UUID, Integer> READY_AT = new HashMap<>();

	public static boolean isActive(LivingEntity entity) {
		return ACTIVE.containsKey(entity.getUUID());
	}

	static void activate(ServerPlayer player) {
		if (!player.isAlive() || player.isSpectator()) return;
		if (!player.getMainHandItem().is(FireKatanaMod.FIRE_KATANA)) return;
		ServerLevel level = (ServerLevel) player.level();
		int now = level.getServer().getTickCount();
		if (isActive(player) || now < READY_AT.getOrDefault(player.getUUID(), 0)) return;
		ACTIVE.put(player.getUUID(), DURATION);
		READY_AT.put(player.getUUID(), now + DURATION + COOLDOWN);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.5F, 0.5F);
	}

	static void tickAll(MinecraftServer server) {
		Iterator<Map.Entry<UUID, Integer>> it = ACTIVE.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, Integer> entry = it.next();
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			if (player == null || !player.isAlive()) {
				it.remove();
				continue;
			}
			int left = entry.getValue() - 1;
			if (left <= 0) {
				it.remove();
				burst(player);
			} else {
				entry.setValue(left);
				draw(player, left);
			}
		}
	}

	static void clear() {
		ACTIVE.clear();
		READY_AT.clear();
	}

	/** Ba vòng lửa xoay ở chân, hông và đầu; thưa để không che mắt. */
	private static void draw(ServerPlayer player, int left) {
		ServerLevel level = (ServerLevel) player.level();
		double[] heights = {0.1, 0.9, 2.1};
		for (int ring = 0; ring < heights.length; ring++) {
			double spin = left * 0.2 * (ring == 1 ? -1 : 1);
			for (int i = 0; i < 12; i++) {
				double a = i * Math.PI / 6 + spin;
				double x = player.getX() + Math.cos(a) * RADIUS;
				double z = player.getZ() + Math.sin(a) * RADIUS;
				level.sendParticles(ParticleTypes.SMALL_FLAME, x, player.getY() + heights[ring], z, 1, 0, 0.05, 0, 0);
				if (i % 3 == 0) level.sendParticles(EMBER, x, player.getY() + heights[ring] + 0.2, z, 1, 0.05, 0.2, 0.05, 0);
			}
		}
	}

	private static void burst(ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();
		Vec3 center = player.position();
		level.sendParticles(ParticleTypes.FLAME, center.x, center.y + 1, center.z, 200, 0.5, 0.5, 0.5, 0.45);
		level.sendParticles(ParticleTypes.LAVA, center.x, center.y + 1, center.z, 30, 1.0, 0.5, 1.0, 0);
		level.playSound(null, center.x, center.y, center.z, SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 1.5F, 0.8F);
		for (LivingEntity target : Targets.around(level, center, BURST_RADIUS, player)) {
			Vec3 away = target.position().subtract(center).multiply(1, 0, 1).normalize();
			target.setDeltaMovement(away.x * 1.8, 0.6, away.z * 1.8);
			target.hurtMarked = true;
		}
	}
}
