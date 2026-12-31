package com.example.vapemod;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

/** Выдох: обычный пар, колечки (Shift) и дым, медленно идущий вниз (Ctrl). */
public final class VaporEffects {
    public enum Mode { NORMAL, RINGS, DOWN }

    private VaporEffects() {}

    public static Mode modeOf(ServerPlayerEntity p) {
        if (p.isShiftKeyDown()) return Mode.RINGS;
        return ModeState.isDown(p.getUUID()) ? Mode.DOWN : Mode.NORMAL;
    }

    private static void send(ServerWorld w, BasicParticleType type, Vector3d pos, Vector3d vel) {
        // count = 0: клиент создаёт одну частицу и использует (vx, vy, vz) как скорость
        w.sendParticles(type, pos.x, pos.y, pos.z, 0, vel.x, vel.y, vel.z, 1.0D);
    }

    public static void spawn(ServerWorld w, ServerPlayerEntity p, Mode mode) {
        Vector3d look = p.getViewVector(1.0F).normalize();
        Vector3d origin = p.getEyePosition(1.0F).add(look.scale(0.45D)).add(0.0D, -0.12D, 0.0D);
        Vector3d right = look.cross(new Vector3d(0.0D, 1.0D, 0.0D));
        if (right.lengthSqr() < 1.0E-4D) right = new Vector3d(1.0D, 0.0D, 0.0D);
        right = right.normalize();
        Vector3d up = right.cross(look).normalize();
        boolean ctrl = ModeState.isDown(p.getUUID());
        Random r = p.getRandom();

        switch (mode) {
            case RINGS: {
                // три колечка друг за другом; с Ctrl они ещё и сносятся вниз
                for (int k = 0; k < 3; k++) {
                    Vector3d center = origin.add(look.scale(0.05D + k * 0.30D));
                    double radius = 0.065D + k * 0.012D;
                    for (int i = 0; i < 16; i++) {
                        double a = Math.PI * 2.0D * i / 16.0D;
                        Vector3d dir = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                        Vector3d pos = center.add(dir.scale(radius));
                        Vector3d vel = look.scale(0.05D).add(dir.scale(0.010D)).add(0.0D, ctrl ? -0.010D : 0.0D, 0.0D);
                        send(w, ModParticles.VAPOR_RING.get(), pos, vel);
                    }
                }
                break;
            }
            case DOWN: {
                for (int i = 0; i < 12; i++) {
                    Vector3d pos = origin.add((r.nextDouble() - 0.5D) * 0.05D, (r.nextDouble() - 0.5D) * 0.05D, (r.nextDouble() - 0.5D) * 0.05D);
                    Vector3d vel = look.scale(0.02D + r.nextDouble() * 0.015D)
                            .add((r.nextDouble() - 0.5D) * 0.012D, -0.030D - r.nextDouble() * 0.010D, (r.nextDouble() - 0.5D) * 0.012D);
                    send(w, ModParticles.VAPOR_DOWN.get(), pos, vel);
                }
                break;
            }
            default: {
                for (int i = 0; i < 9; i++) {
                    Vector3d pos = origin.add((r.nextDouble() - 0.5D) * 0.05D, (r.nextDouble() - 0.5D) * 0.05D, (r.nextDouble() - 0.5D) * 0.05D);
                    Vector3d vel = look.scale(0.045D + r.nextDouble() * 0.025D)
                            .add((r.nextDouble() - 0.5D) * 0.016D, 0.008D + r.nextDouble() * 0.008D, (r.nextDouble() - 0.5D) * 0.016D);
                    send(w, ModParticles.VAPOR.get(), pos, vel);
                }
            }
        }
    }
}
