package com.arcanaworld.client;

import com.arcanaworld.network.SpellVisualPayload;
import com.arcanaworld.presentation.ArcanaSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * Hybrid 3-layer VFX engine combining:
 * (1) Java world-space 3D procedural geometry,
 * (2) Custom authored PNG materials, magic circles & flipbooks,
 * (3) Budget-enforced native Minecraft particles, audio, & Ultimate camera/screen feedback.
 */
public final class HybridVfxEngine {
    private static final Identifier TEX_MAGIC_OUTER = Identifier.of("arcanaworld", "textures/vfx/core/magic_circle_outer.png");
    private static final Identifier TEX_MAGIC_INNER = Identifier.of("arcanaworld", "textures/vfx/core/magic_circle_inner.png");
    private static final Identifier TEX_ULT_SIGIL = Identifier.of("arcanaworld", "textures/vfx/core/ultimate_crown_sigil.png");
    private static final Identifier TEX_SLASH = Identifier.of("arcanaworld", "textures/vfx/core/slash_crescent.png");
    private static final Identifier TEX_BEAM = Identifier.of("arcanaworld", "textures/vfx/core/beam_core.png");
    private static final Identifier TEX_PILLAR = Identifier.of("arcanaworld", "textures/vfx/core/pillar_column.png");
    private static final Identifier TEX_VORTEX = Identifier.of("arcanaworld", "textures/vfx/core/vortex_spiral.png");
    private static final Identifier TEX_METEOR = Identifier.of("arcanaworld", "textures/vfx/core/meteor_shell.png");
    private static final Identifier TEX_IMPACT = Identifier.of("arcanaworld", "textures/vfx/core/impact_burst.png");
    private static final Identifier TEX_SHOCKWAVE = Identifier.of("arcanaworld", "textures/vfx/core/shockwave_ring.png");
    private static final Identifier TEX_RUNE_SPARK = Identifier.of("arcanaworld", "textures/vfx/core/rune_spark.png");
    private static final Identifier TEX_SPARK_RIBBON = Identifier.of("arcanaworld", "textures/vfx/fire/spark_ribbon.png");

    private static final class VisualInstance {
        final UUID instanceId;
        final String skillId;
        final Identifier dimension;
        final SchoolTheme.Theme theme;
        final boolean ultimate;
        final String shape;
        byte phase;
        Vec3d origin;
        Vec3d direction;
        Vec3d dimensions;
        long startTick;
        int durationTicks;
        int emittedParticles;
        final List<Vec3d> trail = new ArrayList<>();

        VisualInstance(SpellVisualPayload p, long now, boolean ultimate, String shape) {
            this.instanceId = p.instance();
            this.skillId = p.skill().toString();
            this.dimension = p.dimension();
            this.theme = SchoolTheme.fromSkill(this.skillId);
            this.ultimate = ultimate;
            this.shape = shape;
            this.phase = p.phase();
            this.origin = p.origin();
            this.direction = p.direction().lengthSquared() > 1e-6 ? p.direction().normalize() : new Vec3d(0, 0, 1);
            this.dimensions = p.dimensions();
            this.startTick = now;
            this.durationTicks = Math.max(8, p.duration());
            this.trail.add(p.origin());
        }

        void updateFrom(SpellVisualPayload p, long now) {
            this.origin = p.origin();
            if (p.direction().lengthSquared() > 1e-6) this.direction = p.direction().normalize();
            if (p.dimensions().lengthSquared() > 1e-6) this.dimensions = p.dimensions();
            if (p.phase() == SpellVisualPayload.RELEASE) {
                this.startTick = now;
                this.durationTicks = Math.max(10, p.duration());
            }
            this.trail.add(p.origin());
            if (this.trail.size() > 10) this.trail.removeFirst();
        }
    }

    private static final LinkedHashMap<UUID, VisualInstance> INSTANCES = new LinkedHashMap<>();
    private static long currentTicks = 0;
    private static Identifier currentDimension;
    private static float shakeStrength = 0f;
    private static int ultFlashTicks = 0;
    private static int ultFlashRgb = 0xffb85c;

    private HybridVfxEngine() {}

    public static void clear() {
        INSTANCES.clear();
        ultFlashTicks=0;
        currentDimension = null;
        shakeStrength = 0f;
        ultFlashTicks = 0;
    }

    public static void onVisualPacket(SpellVisualPayload payload) {
        var client = MinecraftClient.getInstance();
        if (client.world == null || !client.world.getRegistryKey().getValue().equals(payload.dimension())) return;

        UUID key=payload.instance();
        if(payload.phase()==SpellVisualPayload.END){INSTANCES.remove(key);return;}
        if(payload.dimensions().y<0||!payload.skill().getNamespace().equals("arcanaworld"))return;
        var existing=INSTANCES.get(key);
        if(payload.phase()==SpellVisualPayload.UPDATE){
            if(existing!=null)existing.updateFrom(payload,currentTicks);
            return;
        }
        if(existing!=null&&existing.phase==payload.phase())return;
        var catalog=ArcanaGrimoire.catalog();
        if(catalog==null)return;
        var spec=catalog.schools().values().stream().flatMap(row->row.skills().stream())
            .filter(skill->skill.id().equals(payload.skill().toString())).findFirst().orElse(null);
        if(spec==null)return;
        var program=SpellTargetingPreview.read(spec.id());
        if(program==null)return;
        boolean primary=key.equals(payload.cast());
        if(!primary&&payload.phase()!=SpellVisualPayload.IMPACT
                &&!program.shape().contains("PROJECTILE")&&!program.shape().equals("SERPENT"))return;
        var visual=new VisualInstance(payload,currentTicks,spec.ultimate(),program.shape());
        visual.durationTicks=Math.clamp(payload.duration(),1,payload.phase()==SpellVisualPayload.IMPACT?8:32);
        if(existing!=null)visual.emittedParticles=existing.emittedParticles;
        INSTANCES.put(key,visual);
        while(INSTANCES.size()>64)INSTANCES.remove(INSTANCES.keySet().iterator().next());
        if(!primary||!spec.ultimate()||client.player==null||!client.player.getUuid().equals(payload.owner()))return;
        if(payload.phase()==SpellVisualPayload.TELEGRAPH&&payload.direction().lengthSquared()>0
                &&spec.school()!=com.arcanaworld.magic.MagicSchool.FIRE){
            client.player.playSound(ArcanaSounds.ULTIMATE_CHARGE,.30f,1);
        }
        if(payload.phase()==SpellVisualPayload.RELEASE||payload.phase()==SpellVisualPayload.IMPACT){
            shakeStrength=.65f;
            ultFlashTicks=7;
            ultFlashRgb=visual.theme.primaryRgb();
        }
    }

    public static void tick(MinecraftClient client) {
        currentTicks++;
        Identifier dim = client.world == null ? null : client.world.getRegistryKey().getValue();
        if (!Objects.equals(dim, currentDimension)) {
            clear();
            currentDimension = dim;
        }
        if (shakeStrength > 0f) shakeStrength = Math.max(0f, shakeStrength * 0.80f - 0.04f);
        if (ultFlashTicks > 0) ultFlashTicks--;

        INSTANCES.values().removeIf(v -> currentTicks - v.startTick > v.durationTicks);

        if (client.world == null) return;
        int activeUlts = (int) INSTANCES.values().stream().filter(v -> v.ultimate && v.phase == SpellVisualPayload.RELEASE).count();
        boolean throttled = (client.getCurrentFps() > 0 && client.getCurrentFps() < 45) || activeUlts > 4;
        var quality = ClientPreferences.vfxQuality();

        for (var v : INSTANCES.values()) {
            long age = currentTicks - v.startTick;
            if(age<0||v.phase==SpellVisualPayload.IMPACT||client.player==null
                    ||client.player.squaredDistanceTo(v.origin)>32*32)continue;
            int hardCap = v.ultimate ? quality.ultimateCap : quality.normalCap;
            int effectiveCap = throttled ? Math.round(hardCap * 0.5f) : hardCap;
            emitOngoingParticles(client, v, age, Math.max(0,effectiveCap-12));
        }
    }

    public static float[] cameraShakeOffset(float tickDelta) {
        if (shakeStrength <= 0.01f || !ClientPreferences.cameraShake()) return new float[]{0f, 0f};
        double t = (currentTicks + tickDelta) * 2.1;
        return new float[]{
            (float) (Math.sin(t * 1.7) * shakeStrength),
            (float) (Math.cos(t * 2.3) * shakeStrength * 0.7)
        };
    }

    public static void renderScreenFlash(DrawContext draw) {
        if (ultFlashTicks <= 0 || ClientPreferences.reducedFlash()) return;
        var client = MinecraftClient.getInstance();
        int sw = client.getWindow().getScaledWidth();
        int sh = client.getWindow().getScaledHeight();
        int alpha = Math.min(72, ultFlashTicks * 6);
        int edgeColor = (alpha << 24) | (ultFlashRgb & 0xffffff);
        int t = 14;
        draw.fill(0, 0, sw, t, edgeColor);
        draw.fill(0, sh - t, sw, sh, edgeColor);
        draw.fill(0, t, t, sh - t, edgeColor);
        draw.fill(sw - t, t, sw, sh - t, edgeColor);
    }

    public static void renderWorld(WorldRenderContext context) {
        if (INSTANCES.isEmpty() || context.matrixStack() == null) return;
        var client = MinecraftClient.getInstance();
        if (client.world == null) return;

        Matrix4f matrix = context.matrixStack().peek().getPositionMatrix();
        Vec3d cam = context.camera().getPos();
        float tickDelta = context.tickCounter().getTickDelta(false);
        float detailScale = ClientPreferences.vfxQuality().detailScale;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);

        try { for (var v : INSTANCES.values()) {
            if(v.origin.squaredDistanceTo(cam)>48*48)continue;
            if (!client.world.getRegistryKey().getValue().equals(v.dimension)) continue;
            double progress = Math.clamp((currentTicks - v.startTick + tickDelta) / (double) Math.max(1, v.durationTicks), 0.0, 1.0);
            if (v.phase == SpellVisualPayload.TELEGRAPH) {
                renderTelegraph(matrix, cam, v, progress, detailScale);
            } else if (v.phase == SpellVisualPayload.IMPACT) {
                renderImpact(matrix, cam, v, progress);
            } else {
                renderActiveRelease(matrix, cam, v, progress, detailScale);
            }
        }

        } finally {
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        }
    }

    private static void renderTelegraph(Matrix4f matrix, Vec3d cam, VisualInstance v, double progress, float detail) {
        if(v.shape.contains("CONE")||v.shape.equals("WALL")||v.shape.equals("GRID")||v.shape.equals("RECTANGLE_ZONE"))return;
        double radius = Math.clamp(Math.min(v.dimensions.x,v.dimensions.z)*.5,.56,5.5);
        float rot = (float) (progress * Math.PI * 2.5);
        int a = (int) (185 * (0.4 + 0.6 * progress));
        var t = v.theme;

        // Outer rotating astrolabe circle + counter-rotating inner sigil
        drawFlatDisc(matrix, cam, v.origin.add(0, 0.06, 0), radius, TEX_MAGIC_OUTER,
            (int) (t.r() * 255), (int) (t.g() * 255), (int) (t.b() * 255), a, rot);
        drawFlatDisc(matrix, cam, v.origin.add(0, 0.08, 0), radius * (0.35 + 0.55 * progress), TEX_MAGIC_INNER,
            (int) (t.hr() * 255), (int) (t.hg() * 255), (int) (t.hb() * 255), a, -rot * 1.4f);

        if (v.ultimate && detail >= 0.7f) {
            drawVerticalColumn(matrix, cam, v.origin, radius * 0.45, 10.0 * progress, TEX_PILLAR,
                (int) (t.hr() * 255), (int) (t.hg() * 255), (int) (t.hb() * 255), (int) (110 * progress));
        }
    }

    private static void renderActiveRelease(Matrix4f matrix, Vec3d cam, VisualInstance v, double progress, float detail) {
        var t = v.theme;
        int pr = (int) (t.r() * 255), pg = (int) (t.g() * 255), pb = (int) (t.b() * 255);
        int hr = (int) (t.hr() * 255), hg = (int) (t.hg() * 255), hb = (int) (t.hb() * 255);
        int fade = (int) (128 * (1.0 - Math.pow(progress, 1.5)));
        String s = v.shape;

        if(s.equals("SKYFALL")||s.contains("CONE")||s.equals("WALL")||s.equals("GRID")
                ||s.equals("RECTANGLE_ZONE")||s.equals("WAVE")||s.equals("DRAGON_RUSH"))return;
        if (s.equals("BOX") || s.equals("REALITY_CLEAVE") || s.equals("RIFT_LINE") || s.equals("WAVE")) {
            double len = Math.max(2.0, v.dimensions.z);
            double wid = Math.max(1.5, v.dimensions.x);
            Identifier tex = v.skillId.equals("arcanaworld:fire_spark_slash") ? TEX_SPARK_RIBBON : TEX_SLASH;
            drawSweepingCrescent(matrix, cam, v.origin, v.direction, wid, len, progress, tex, pr, pg, pb, hr, hg, hb, fade);
            if (v.ultimate) {
                drawFlatDisc(matrix, cam, v.origin.add(v.direction.multiply(len * 0.4)).add(0, 0.1, 0), wid * 0.9, TEX_ULT_SIGIL, hr, hg, hb, fade, (float) (progress * 3.0));
            }
        } else if (s.equals("RAY") || s.equals("RAY_SEQUENCE") || s.equals("DELAYED_RAY") || s.equals("EMERGENCE") || s.equals("CHAIN") || s.equals("TETHER")) {
            double len = Math.max(4.0, v.dimensions.z > 0 ? v.dimensions.z : 16.0);
            double wid = Math.max(0.35, v.dimensions.x);
            Vec3d end = v.origin.add(v.direction.multiply(len));
            drawCrossedBeam(matrix, cam, v.origin, end, wid * (1.2 - 0.5 * progress), TEX_BEAM, hr, hg, hb, fade);
            drawOrientedRing(matrix, cam, v.origin.add(v.direction.multiply(0.6)), v.direction, wid * 2.2, TEX_MAGIC_INNER, pr, pg, pb, fade, (float) (progress * 4.0));
        } else if (s.equals("SKYFALL") || s.equals("PILLAR") || s.equals("RAIN") || s.equals("HORIZON") || s.equals("GENESIS") || s.equals("CONSTELLATION_BURST")) {
            double rad = Math.max(3.0, Math.max(v.dimensions.x, v.dimensions.z) * 0.5);
            // Ground Ultimate Sigil + Counter-rotating Magic Circle + Towering Pillar + Shockwave
            drawFlatDisc(matrix, cam, v.origin.add(0, 0.08, 0), rad, TEX_MAGIC_OUTER, pr, pg, pb, fade, (float) (progress * 3.2));
            drawFlatDisc(matrix, cam, v.origin.add(0, 0.12, 0), rad * 0.88, TEX_ULT_SIGIL, hr, hg, hb, fade, (float) (-progress * 4.0));
            double pillarH = v.ultimate ? 14.0 : 8.0;
            drawVerticalColumn(matrix, cam, v.origin, rad * 0.52 * (1.0 - 0.35 * progress), pillarH, TEX_PILLAR, hr, hg, hb, fade);
        } else if (s.equals("PROJECTILE") || s.equals("ORGANIC_PROJECTILE") || s.equals("ERUPTION_PROJECTILE") || s.equals("MORPHING_PROJECTILE")
                || s.equals("SERPENT") || s.equals("EXPLODING_PROJECTILE") || s.equals("PROJECTILE_SEQUENCE") || s.equals("PORTAL_BARRAGE") || s.equals("DRAGON_RUSH")) {
            double size = v.ultimate ? 2.2 : Math.max(0.6, v.dimensions.x * 1.2);
            drawFacetedCore(matrix, cam, v.origin, size * 0.45, TEX_METEOR, hr, hg, hb, fade);
            drawBillboard(matrix, cam, v.origin, size * 1.15, TEX_RUNE_SPARK, (int) Math.min(3, progress * 4), 4, pr, pg, pb, fade);
            if (v.trail.size() >= 2) {
                for (int i = 1; i < v.trail.size(); i++) {
                    drawCrossedBeam(matrix, cam, v.trail.get(i - 1), v.trail.get(i), size * 0.4 * (i / (double) v.trail.size()), TEX_BEAM, pr, pg, pb, fade);
                }
            }
            if (v.ultimate) {
                drawOrientedRing(matrix, cam, v.origin, v.direction, size * 1.8, TEX_MAGIC_INNER, hr, hg, hb, fade, (float) (progress * 8.0));
            }
        } else if(v.dimensions.x>1&&v.dimensions.z>1) {
            // Sphere / Cylinder / Vortex / Cone / Hex / Dome / Eclipse / Stasis / Self AoE
            double rad = Math.min(5.5, Math.min(v.dimensions.x, v.dimensions.z) * 0.5);
            drawFlatDisc(matrix, cam, v.origin.add(0, 0.08, 0), rad, TEX_VORTEX, pr, pg, pb, fade, (float) (progress * 6.0));
            drawFlatDisc(matrix, cam, v.origin.add(0, 0.11, 0), rad * 0.95, TEX_MAGIC_OUTER, hr, hg, hb, (int) (fade * 0.9), (float) (-progress * 2.5));
            if (v.ultimate) {
                drawFlatDisc(matrix, cam, v.origin.add(0, 0.16, 0), rad * 0.85, TEX_ULT_SIGIL, hr, hg, hb, fade, (float) (progress * 4.5));
                drawVerticalColumn(matrix, cam, v.origin, rad * 0.38, 9.0, TEX_PILLAR, pr, pg, pb, (int) (fade * 0.75));
            }
        }
    }

    private static void renderImpact(Matrix4f matrix, Vec3d cam, VisualInstance v, double progress) {
        var t = v.theme;
        int frame = Math.min(3, (int) (progress * 4));
        int hr = (int) (t.hr() * 255), hg = (int) (t.hg() * 255), hb = (int) (t.hb() * 255);
        int pr = (int) (t.r() * 255), pg = (int) (t.g() * 255), pb = (int) (t.b() * 255);
        int alpha = (int) (240 * (1.0 - progress));
        double size = (v.ultimate ? .78 : .44) * (0.7 + 0.6 * progress);
        drawBillboard(matrix, cam, v.origin, size, TEX_IMPACT, frame, 4, hr, hg, hb, alpha);
        drawBillboard(matrix, cam, v.origin, size * 1.25, TEX_SHOCKWAVE, frame, 4, pr, pg, pb, alpha);
    }

    private static void emitOngoingParticles(MinecraftClient client, VisualInstance v, long age, int cap) {
        if (v.emittedParticles >= cap) return;
        int perTick = v.ultimate ? 3 : 1;
        var rng = new Random(v.instanceId.getLeastSignificantBits() ^ age);
        double rad = Math.max(1.2, Math.min(10.0, Math.max(v.dimensions.x, v.dimensions.z) * 0.45));
        for (int i = 0; i < perTick && v.emittedParticles < cap; i++) {
            double ang = age * 0.35 + i * (Math.PI * 2.0 / perTick);
            double r = v.phase == SpellVisualPayload.TELEGRAPH ? rad * (1.0 - (age / (double) Math.max(1, v.durationTicks))) : rad * rng.nextDouble();
            double px = v.origin.x + Math.cos(ang) * r;
            double pz = v.origin.z + Math.sin(ang) * r;
            double py = v.origin.y + (v.phase == SpellVisualPayload.TELEGRAPH ? 0.15 : rng.nextDouble() * 1.4);
            var effect = ((i+age) % 3 == 0) ? v.theme.secondaryParticle() : v.theme.primaryParticle();
            client.world.addParticle(effect, px, py, pz, 0.0, v.ultimate ? 0.06 : 0.025, 0.0);
            v.emittedParticles++;
        }
    }

    private static void drawFlatDisc(Matrix4f m, Vec3d cam, Vec3d center, double radius, Identifier tex, int r, int g, int b, int a, float rot) {
        RenderSystem.setShaderTexture(0, tex);
        var buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        float c = (float) Math.cos(rot), s = (float) Math.sin(rot);
        double[][] pts = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
        float[][] uvs = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
        for (int i = 0; i < 4; i++) {
            double lx = pts[i][0] * radius, lz = pts[i][1] * radius;
            buf.vertex(m, (float) (center.x + lx * c - lz * s - cam.x), (float) (center.y - cam.y), (float) (center.z + lx * s + lz * c - cam.z))
                .texture(uvs[i][0], uvs[i][1]).color(r, g, b, a);
        }
        var mesh = buf.endNullable();
        if (mesh != null) BufferRenderer.drawWithGlobalProgram(mesh);
    }

    private static void drawOrientedRing(Matrix4f m, Vec3d cam, Vec3d center, Vec3d normal, double radius, Identifier tex, int r, int g, int b, int a, float rot) {
        Vec3d n = normal.normalize();
        Vec3d up = Math.abs(n.y) > 0.9 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
        Vec3d uAxis = n.crossProduct(up).normalize();
        Vec3d vAxis = n.crossProduct(uAxis).normalize();
        RenderSystem.setShaderTexture(0, tex);
        var buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        float c = (float) Math.cos(rot), s = (float) Math.sin(rot);
        double[][] pts = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
        float[][] uvs = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
        for (int i = 0; i < 4; i++) {
            double lx = (pts[i][0] * c - pts[i][1] * s) * radius;
            double ly = (pts[i][0] * s + pts[i][1] * c) * radius;
            Vec3d p = center.add(uAxis.multiply(lx)).add(vAxis.multiply(ly));
            buf.vertex(m, (float) (p.x - cam.x), (float) (p.y - cam.y), (float) (p.z - cam.z)).texture(uvs[i][0], uvs[i][1]).color(r, g, b, a);
        }
        var mesh = buf.endNullable();
        if (mesh != null) BufferRenderer.drawWithGlobalProgram(mesh);
    }

    private static void drawSweepingCrescent(Matrix4f m, Vec3d cam, Vec3d origin, Vec3d dir, double width, double length, double progress,
                                             Identifier tex, int pr, int pg, int pb, int hr, int hg, int hb, int alpha) {
        Vec3d flat = new Vec3d(dir.x, 0, dir.z);
        if (flat.lengthSquared() < 1e-6) flat = new Vec3d(0, 0, 1);
        flat = flat.normalize();
        RenderSystem.setShaderTexture(0, tex);
        var buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        // Primary sweeping curved ribbon + slightly elevated highlight echo
        for (int layer = 0; layer < 2; layer++) {
            double yOff = layer == 0 ? 0.05 : 0.22;
            int r = layer == 0 ? pr : hr, g = layer == 0 ? pg : hg, b = layer == 0 ? pb : hb;
            int a = layer == 0 ? alpha : (int) (alpha * 0.72);
            for (int i = 0; i < 12; i++) {
                double a0 = -1 + i / 6.0, a1 = -1 + (i + 1) / 6.0;
                for (int vertex = 0; vertex < 4; vertex++) {
                    double across = (vertex == 0 || vertex == 3) ? a0 : a1;
                    double halfThick = 0.04 + 0.36 * (1.0 - Math.pow(Math.abs(across), 1.4));
                    double edge = vertex < 2 ? -halfThick : halfThick;
                    double along = Math.clamp(length * Math.min(1.0, progress * 1.4) - length * 0.2 * across * across + edge, 0, length);
                    double right = across * width * 0.55;
                    double wx = origin.x + flat.x * along + flat.z * right - cam.x;
                    double wy = origin.y + yOff + across * 0.12 * (layer == 0 ? 1 : -1) - cam.y;
                    double wz = origin.z + flat.z * along - flat.x * right - cam.z;
                    buf.vertex(m, (float) wx, (float) wy, (float) wz).texture((float) ((across + 1) * 0.5), vertex < 2 ? 0 : 1).color(r, g, b, a);
                }
            }
        }
        var mesh = buf.endNullable();
        if (mesh != null) BufferRenderer.drawWithGlobalProgram(mesh);
    }

    private static void drawCrossedBeam(Matrix4f m, Vec3d cam, Vec3d a, Vec3d b, double width, Identifier tex, int r, int g, int bCol, int alpha) {
        Vec3d dir = b.subtract(a);
        if (dir.lengthSquared() < 1e-6) return;
        Vec3d perp = dir.crossProduct(new Vec3d(0, 1, 0));
        if (perp.lengthSquared() < 1e-6) perp = new Vec3d(1, 0, 0);
        perp = perp.normalize().multiply(width * 0.5);
        Vec3d up = dir.normalize().crossProduct(perp).normalize().multiply(width * 0.5);
        RenderSystem.setShaderTexture(0, tex);
        var buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        quad(buf, m, cam, a.subtract(perp), a.add(perp), b.add(perp), b.subtract(perp), 0, 1, r, g, bCol, alpha);
        quad(buf, m, cam, a.subtract(up), a.add(up), b.add(up), b.subtract(up), 0, 1, r, g, bCol, alpha);
        var mesh = buf.endNullable();
        if (mesh != null) BufferRenderer.drawWithGlobalProgram(mesh);
    }

    private static void drawVerticalColumn(Matrix4f m, Vec3d cam, Vec3d base, double radius, double height, Identifier tex, int r, int g, int b, int a) {
        RenderSystem.setShaderTexture(0, tex);
        var buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        Vec3d top = base.add(0, height, 0);
        for (int k = 0; k < 3; k++) {
            double ang = k * Math.PI / 3.0;
            Vec3d side = new Vec3d(Math.cos(ang) * radius, 0, Math.sin(ang) * radius);
            quad(buf, m, cam, base.subtract(side), base.add(side), top.add(side), top.subtract(side), 0, 1, r, g, b, a);
        }
        var mesh = buf.endNullable();
        if (mesh != null) BufferRenderer.drawWithGlobalProgram(mesh);
    }

    private static void drawFacetedCore(Matrix4f m, Vec3d cam, Vec3d center, double r, Identifier tex, int red, int g, int b, int a) {
        RenderSystem.setShaderTexture(0, tex);
        var buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        Vec3d x = new Vec3d(r, 0, 0), y = new Vec3d(0, r, 0), z = new Vec3d(0, 0, r);
        quad(buf, m, cam, center.subtract(x).subtract(y).add(z), center.add(x).subtract(y).add(z), center.add(x).add(y).add(z), center.subtract(x).add(y).add(z), 0, 1, red, g, b, a);
        quad(buf, m, cam, center.subtract(x).subtract(y).subtract(z), center.add(x).subtract(y).subtract(z), center.add(x).add(y).subtract(z), center.subtract(x).add(y).subtract(z), 0, 1, red, g, b, a);
        quad(buf, m, cam, center.add(x).subtract(y).subtract(z), center.add(x).subtract(y).add(z), center.add(x).add(y).add(z), center.add(x).add(y).subtract(z), 0, 1, red, g, b, a);
        quad(buf, m, cam, center.subtract(x).subtract(y).subtract(z), center.subtract(x).subtract(y).add(z), center.subtract(x).add(y).add(z), center.subtract(x).add(y).subtract(z), 0, 1, red, g, b, a);
        var mesh = buf.endNullable();
        if (mesh != null) BufferRenderer.drawWithGlobalProgram(mesh);
    }

    private static void drawBillboard(Matrix4f m, Vec3d cam, Vec3d pos, double halfSize, Identifier tex, int frame, int frames, int r, int g, int b, int a) {
        var client = MinecraftClient.getInstance();
        var camera = client.gameRenderer.getCamera();
        Vec3d look = Vec3d.fromPolar(camera.getPitch(), camera.getYaw()).normalize();
        Vec3d right = look.crossProduct(new Vec3d(0, 1, 0));
        if (right.lengthSquared() < 1e-6) right = new Vec3d(1, 0, 0);
        right = right.normalize().multiply(halfSize);
        Vec3d up = right.crossProduct(look).normalize().multiply(halfSize);
        RenderSystem.setShaderTexture(0, tex);
        var buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        float v0 = frame / (float) frames, v1 = (frame + 1) / (float) frames;
        quad(buf, m, cam, pos.subtract(right).subtract(up), pos.add(right).subtract(up), pos.add(right).add(up), pos.subtract(right).add(up), v0, v1, r, g, b, a);
        var mesh = buf.endNullable();
        if (mesh != null) BufferRenderer.drawWithGlobalProgram(mesh);
    }

    private static void quad(BufferBuilder buf, Matrix4f m, Vec3d cam, Vec3d p0, Vec3d p1, Vec3d p2, Vec3d p3, float v0, float v1, int r, int g, int b, int a) {
        buf.vertex(m, (float) (p0.x - cam.x), (float) (p0.y - cam.y), (float) (p0.z - cam.z)).texture(0, v1).color(r, g, b, a);
        buf.vertex(m, (float) (p1.x - cam.x), (float) (p1.y - cam.y), (float) (p1.z - cam.z)).texture(1, v1).color(r, g, b, a);
        buf.vertex(m, (float) (p2.x - cam.x), (float) (p2.y - cam.y), (float) (p2.z - cam.z)).texture(1, v0).color(r, g, b, a);
        buf.vertex(m, (float) (p3.x - cam.x), (float) (p3.y - cam.y), (float) (p3.z - cam.z)).texture(0, v0).color(r, g, b, a);
    }

}
