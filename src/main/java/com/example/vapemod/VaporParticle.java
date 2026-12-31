package com.example.vapemod;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;

/** Объёмный (3D) пар: вращающийся полупрозрачный кубик, который растёт и тает. */
public class VaporParticle extends Particle {
    public enum Kind { NORMAL, RING, DOWN }

    private static final ResourceLocation TEXTURE = new ResourceLocation(VapeMod.MODID, "textures/particle/vapor.png");

    private static final IParticleRenderType RENDER_TYPE = new IParticleRenderType() {
        @Override
        public void begin(BufferBuilder buffer, TextureManager textures) {
            RenderSystem.depthMask(false);
            textures.bind(TEXTURE);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.alphaFunc(516, 0.003921569F);
            RenderSystem.disableCull();
            buffer.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
        }

        @Override
        public void end(Tessellator tessellator) {
            tessellator.end();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
        }

        @Override
        public String toString() {
            return "VAPOR_3D";
        }
    };

    // вершины куба: индекс = (x>0)*4 + (y>0)*2 + (z>0)
    private static final int[][] FACES = {
            {5, 4, 6, 7},   // +X
            {0, 1, 3, 2},   // -X
            {2, 3, 7, 6},   // +Y
            {1, 0, 4, 5},   // -Y
            {1, 5, 7, 3},   // +Z
            {4, 0, 2, 6}    // -Z
    };
    private static final float[][] NORMALS = {
            {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
    };
    private static final float[][] UV = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};

    private final float baseSize;
    private final float growth;
    private final float maxAlpha;
    private final double damping;
    private final double lift;
    private final float yaw0;
    private final float pitch0;
    private final float spinYaw;
    private final float spinPitch;

    protected VaporParticle(ClientWorld world, double x, double y, double z, double vx, double vy, double vz, Kind kind) {
        super(world, x, y, z);
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        this.setSize(0.04F, 0.04F);
        float size;
        float grow;
        float alpha;
        double damp;
        double up;
        int life;
        switch (kind) {
            case RING:
                size = 0.030F; grow = 1.5F; alpha = 0.70F; damp = 0.985D; up = 0.0D; life = 36 + random.nextInt(8);
                break;
            case DOWN:
                size = 0.060F; grow = 2.6F; alpha = 0.50F; damp = 0.965D; up = -0.0002D; life = 55 + random.nextInt(20);
                break;
            default:
                size = 0.045F + random.nextFloat() * 0.02F; grow = 2.2F; alpha = 0.55F; damp = 0.94D; up = 0.0009D;
                life = 26 + random.nextInt(14);
        }
        this.baseSize = size;
        this.growth = grow;
        this.maxAlpha = alpha;
        this.damping = damp;
        this.lift = up;
        this.lifetime = life;
        this.yaw0 = random.nextFloat() * 6.2831855F;
        this.pitch0 = random.nextFloat() * 6.2831855F;
        this.spinYaw = (random.nextFloat() - 0.5F) * (kind == Kind.RING ? 0.05F : 0.16F);
        this.spinPitch = (random.nextFloat() - 0.5F) * (kind == Kind.RING ? 0.05F : 0.12F);
        this.rCol = 1.0F;
        this.gCol = 1.0F;
        this.bCol = 1.0F;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.yd += this.lift;
        this.xd *= this.damping;
        this.yd *= this.damping;
        this.zd *= this.damping;
        this.move(this.xd, this.yd, this.zd);
    }

    @Override
    public IParticleRenderType getRenderType() {
        return RENDER_TYPE;
    }

    @Override
    public void render(IVertexBuilder buffer, ActiveRenderInfo camera, float partialTicks) {
        Vector3d cam = camera.getPosition();
        float px = (float) (MathHelper.lerp(partialTicks, this.xo, this.x) - cam.x());
        float py = (float) (MathHelper.lerp(partialTicks, this.yo, this.y) - cam.y());
        float pz = (float) (MathHelper.lerp(partialTicks, this.zo, this.z) - cam.z());

        float t = Math.min(1.0F, (this.age + partialTicks) / (float) this.lifetime);
        float size = this.baseSize * (1.0F + this.growth * t);
        float fadeIn = Math.min(1.0F, (this.age + partialTicks) / 3.0F);
        float alpha = this.maxAlpha * fadeIn * (float) Math.pow(1.0F - t, 1.2D);

        float tt = this.age + partialTicks;
        float yaw = this.yaw0 + this.spinYaw * tt;
        float pitch = this.pitch0 + this.spinPitch * tt;
        float cy = MathHelper.cos(yaw), sy = MathHelper.sin(yaw);
        float cp = MathHelper.cos(pitch), sp = MathHelper.sin(pitch);

        float[][] c = new float[8][3];
        for (int i = 0; i < 8; i++) {
            float x = (i & 4) != 0 ? 1.0F : -1.0F;
            float y = (i & 2) != 0 ? 1.0F : -1.0F;
            float z = (i & 1) != 0 ? 1.0F : -1.0F;
            float[] r = rotate(x, y, z, cy, sy, cp, sp);
            c[i][0] = px + r[0] * size;
            c[i][1] = py + r[1] * size;
            c[i][2] = pz + r[2] * size;
        }

        int light = this.getLightColor(partialTicks);
        for (int f = 0; f < 6; f++) {
            float[] n = rotate(NORMALS[f][0], NORMALS[f][1], NORMALS[f][2], cy, sy, cp, sp);
            float shade = 0.62F + 0.38F * (0.5F * (n[1] + 1.0F));
            for (int v = 0; v < 4; v++) {
                float[] p = c[FACES[f][v]];
                buffer.vertex(p[0], p[1], p[2]).uv(UV[v][0], UV[v][1]).color(shade, shade, shade, alpha).uv2(light).endVertex();
            }
        }
    }

    private static float[] rotate(float x, float y, float z, float cy, float sy, float cp, float sp) {
        float x1 = x * cy + z * sy;
        float z1 = -x * sy + z * cy;
        float y2 = y * cp - z1 * sp;
        float z2 = y * sp + z1 * cp;
        return new float[]{x1, y2, z2};
    }

    public static class Factory implements IParticleFactory<BasicParticleType> {
        private final Kind kind;

        public Factory(Kind kind) {
            this.kind = kind;
        }

        @Override
        public Particle createParticle(BasicParticleType type, ClientWorld world, double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed) {
            return new VaporParticle(world, x, y, z, xSpeed, ySpeed, zSpeed, kind);
        }
    }
}
