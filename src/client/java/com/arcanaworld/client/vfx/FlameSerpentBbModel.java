package com.arcanaworld.client.vfx;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads and renders the Blockbench 5.0 Flame Serpent model
 * ({@code /assets/arcanaworld/models/vfx/flame_serpent_projectile.bbmodel})
 * with its 256x256 pixel atlas, 242 cubes, 61 hierarchical groups,
 * and 4 embedded animations ({@code Launch}, {@code Travel}, {@code Impact}, {@code Dissipate}).
 */
public final class FlameSerpentBbModel {

    private static final float INV_ATLAS = 1.0f / 256.0f;
    private static final float BLOCK_SCALE = 1.0f / 16.0f;
    private static final int FULL_BRIGHT = 0xF000F0;

    private static FlameSerpentBbModel INSTANCE;

    public static synchronized FlameSerpentBbModel get() {
        if (INSTANCE == null) {
            INSTANCE = loadFromResource();
        }
        return INSTANCE;
    }

    public record FaceUv(float u1, float v1, float u2, float v2) {}

    public static final class BbCube {
        public final String name;
        public final float fx, fy, fz;
        public final float tx, ty, tz;
        public final float ox, oy, oz;
        public final float rx, ry, rz;
        public final boolean hasRotation;
        public final boolean isCore;
        public final boolean isGolden;
        public final float restCenterZ;
        // 0=north(-Z), 1=south(+Z), 2=west(-X), 3=east(+X), 4=up(+Y), 5=down(-Y)
        public final FaceUv[] faces = new FaceUv[6];

        public BbCube(String name, float fx, float fy, float fz, float tx, float ty, float tz,
                      float ox, float oy, float oz, float rx, float ry, float rz, boolean hasRotation) {
            this.name = name;
            this.fx = fx;
            this.fy = fy;
            this.fz = fz;
            this.tx = tx;
            this.ty = ty;
            this.tz = tz;
            this.ox = ox;
            this.oy = oy;
            this.oz = oz;
            this.rx = rx;
            this.ry = ry;
            this.rz = rz;
            this.hasRotation = hasRotation;
            String lower = name.toLowerCase();
            this.isCore = lower.contains("core") || lower.contains("eye");
            this.isGolden = lower.contains("gold") || lower.contains("yellow");
            this.restCenterZ = (fz + tz) * 0.5f;
        }
    }

    public static final class BbGroup {
        public final String uuid;
        public final String name;
        public final float ox, oy, oz;
        public final float rx, ry, rz;
        public final List<BbCube> cubes = new ArrayList<>();
        public final List<BbGroup> children = new ArrayList<>();

        public BbGroup(String uuid, String name, float ox, float oy, float oz, float rx, float ry, float rz) {
            this.uuid = uuid;
            this.name = name;
            this.ox = ox;
            this.oy = oy;
            this.oz = oz;
            this.rx = rx;
            this.ry = ry;
            this.rz = rz;
        }
    }

    public record Keyframe(float time, float x, float y, float z, boolean catmullRom) {}

    public static final class BoneChannel {
        public final List<Keyframe> rotations = new ArrayList<>();
        public final List<Keyframe> positions = new ArrayList<>();
        public final List<Keyframe> scales = new ArrayList<>();

        public void sort() {
            Comparator<Keyframe> cmp = Comparator.comparingDouble(Keyframe::time);
            rotations.sort(cmp);
            positions.sort(cmp);
            scales.sort(cmp);
        }

        public static void sample(List<Keyframe> list, float time, float defX, float defY, float defZ, float[] out) {
            if (list.isEmpty()) {
                out[0] = defX;
                out[1] = defY;
                out[2] = defZ;
                return;
            }
            if (list.size() == 1 || time <= list.get(0).time()) {
                Keyframe k = list.get(0);
                out[0] = k.x();
                out[1] = k.y();
                out[2] = k.z();
                return;
            }
            int lastIdx = list.size() - 1;
            if (time >= list.get(lastIdx).time()) {
                Keyframe k = list.get(lastIdx);
                out[0] = k.x();
                out[1] = k.y();
                out[2] = k.z();
                return;
            }
            for (int i = 0; i < lastIdx; i++) {
                Keyframe a = list.get(i);
                Keyframe b = list.get(i + 1);
                if (time >= a.time() && time <= b.time()) {
                    float dt = Math.max(0.0001f, b.time() - a.time());
                    float t = MathHelper.clamp((time - a.time()) / dt, 0.0f, 1.0f);
                    if (a.catmullRom()) {
                        t = t * t * (3.0f - 2.0f * t);
                    }
                    out[0] = MathHelper.lerp(t, a.x(), b.x());
                    out[1] = MathHelper.lerp(t, a.y(), b.y());
                    out[2] = MathHelper.lerp(t, a.z(), b.z());
                    return;
                }
            }
            Keyframe k = list.get(lastIdx);
            out[0] = k.x();
            out[1] = k.y();
            out[2] = k.z();
        }
    }

    public static final class BbAnimation {
        public final String name;
        public final float length;
        public final boolean loop;
        public final Map<String, BoneChannel> byGroupName = new HashMap<>();

        public BbAnimation(String name, float length, boolean loop) {
            this.name = name;
            this.length = length;
            this.loop = loop;
        }
    }

    /** Sampled spine pose in camera-relative world coordinates. */
    public interface SpineSampler {
        void sampleAtModelZ(float modelZ, float[] outWorldPosAndYawPitch);
    }

    private final List<BbGroup> rootGroups = new ArrayList<>();
    private final Map<String, BbAnimation> animations = new HashMap<>();
    private final boolean valid;

    private FlameSerpentBbModel(boolean valid) {
        this.valid = valid;
    }

    public boolean isValid() {
        return valid && !rootGroups.isEmpty();
    }

    /**
     * Renders the articulated Blockbench Flame Serpent along a world-space spine trajectory.
     *
     * @param matrices        Current camera-relative MatrixStack (at world origin offset by -camPos)
     * @param atlasConsumer   VertexConsumer bound to the Flame Serpent 256px atlas texture
     * @param spineSampler    Callback mapping a model Z coordinate (+16 head to -22 tail) to camera-relative [x, y, z, yawRad, pitchRad]
     * @param modelScale      Overall dragon scale multiplier (1.0f = native Blockbench 1/16 block size)
     * @param animName        Active animation ("Launch", "Travel", "Impact", "Dissipate")
     * @param animTimeSec     Animation time in seconds
     * @param secondaryAnim   Optional secondary animation to blend/layer (e.g. "Travel" layered with "Launch")
     * @param secondaryTime   Secondary animation time in seconds
     * @param secondaryWeight Weight of secondary animation (0..1)
     * @param overallAlpha    Overall opacity [0..1]
     * @param coreFlash       Extra white-hot flash intensity on core/eye elements [0..1]
     */
    public void renderAlongSpine(MatrixStack matrices,
                                 VertexConsumer atlasConsumer,
                                 SpineSampler spineSampler,
                                 float modelScale,
                                 String animName,
                                 float animTimeSec,
                                 String secondaryAnim,
                                 float secondaryTime,
                                 float secondaryWeight,
                                 float overallAlpha,
                                 float coreFlash) {
        if (!isValid() || overallAlpha <= 0.01f) {
            return;
        }
        BbAnimation primary = animations.get(animName);
        BbAnimation secondary = secondaryAnim != null ? animations.get(secondaryAnim) : null;
        float t1 = wrapTime(primary, animTimeSec);
        float t2 = wrapTime(secondary, secondaryTime);

        float[] spineOut = new float[5];
        float[] rot1 = new float[3], pos1 = new float[3], scl1 = new float[3];
        float[] rot2 = new float[3], pos2 = new float[3], scl2 = new float[3];

        for (BbGroup root : rootGroups) {
            for (BbGroup topGroup : root.children) {
                renderTopLevelSection(matrices, atlasConsumer, topGroup, spineSampler, modelScale,
                        primary, t1, secondary, t2, secondaryWeight, overallAlpha, coreFlash,
                        spineOut, rot1, pos1, scl1, rot2, pos2, scl2);
            }
        }
    }

    private static float wrapTime(BbAnimation anim, float timeSec) {
        if (anim == null || anim.length <= 0.0001f) {
            return 0.0f;
        }
        if (anim.loop) {
            float m = timeSec % anim.length;
            return m < 0.0f ? m + anim.length : m;
        }
        return MathHelper.clamp(timeSec, 0.0f, anim.length);
    }

    private void renderTopLevelSection(MatrixStack matrices,
                                       VertexConsumer vc,
                                       BbGroup group,
                                       SpineSampler spineSampler,
                                       float modelScale,
                                       BbAnimation primary, float t1,
                                       BbAnimation secondary, float t2, float secWeight,
                                       float alpha, float coreFlash,
                                       float[] spineOut,
                                       float[] rot1, float[] pos1, float[] scl1,
                                       float[] rot2, float[] pos2, float[] scl2) {
        String name = group.name;
        float unitScale = BLOCK_SCALE * modelScale;

        // Groups with origin [0,0,0] that hold cubes spanning the whole body length
        // (Golden_Flame_Layer, Orange_Flame_Layer, Red_Flame_Layer, Inner_Core)
        // need per-cube or per-child-group spine anchoring so they curve with the dragon!
        if ("Inner_Core".equals(name)) {
            sampleGroupAnim(group.name, primary, t1, secondary, t2, secWeight, rot1, pos1, scl1, rot2, pos2, scl2);
            // Render the 3 neck core cubes anchored at neck Z
            for (BbCube cube : group.cubes) {
                renderCubeAnchoredAtZ(matrices, vc, cube, cube.restCenterZ,
                        pos1[0], pos1[1], pos1[2], rot1[0], rot1[1], rot1[2], scl1[0], scl1[1], scl1[2],
                        spineSampler, unitScale, alpha, coreFlash, spineOut);
            }
            // Render Body_Core_01..18 child groups anchored at their own group origin Z
            for (BbGroup child : group.children) {
                renderSpineAnchoredGroup(matrices, vc, child, child.oz, spineSampler, unitScale,
                        primary, t1, secondary, t2, secWeight, alpha, coreFlash,
                        spineOut, rot1, pos1, scl1, rot2, pos2, scl2);
            }
            return;
        }

        if ("Golden_Flame_Layer".equals(name) || "Orange_Flame_Layer".equals(name) || "Red_Flame_Layer".equals(name)) {
            sampleGroupAnim(group.name, primary, t1, secondary, t2, secWeight, rot1, pos1, scl1, rot2, pos2, scl2);
            for (BbCube cube : group.cubes) {
                renderCubeAnchoredAtZ(matrices, vc, cube, cube.restCenterZ,
                        pos1[0], pos1[1], pos1[2], rot1[0], rot1[1], rot1[2], scl1[0], scl1[1], scl1[2],
                        spineSampler, unitScale, alpha, coreFlash, spineOut);
            }
            return;
        }

        if ("Ember_Anchors".equals(name)) {
            return;
        }

        // Head (oz=13), Tail (oz=-15), Body_Segment_01..18 (oz=9.2..-15.96)
        renderSpineAnchoredGroup(matrices, vc, group, group.oz, spineSampler, unitScale,
                primary, t1, secondary, t2, secWeight, alpha, coreFlash,
                spineOut, rot1, pos1, scl1, rot2, pos2, scl2);
    }

    private void renderSpineAnchoredGroup(MatrixStack matrices,
                                          VertexConsumer vc,
                                          BbGroup group,
                                          float anchorZ,
                                          SpineSampler spineSampler,
                                          float unitScale,
                                          BbAnimation primary, float t1,
                                          BbAnimation secondary, float t2, float secWeight,
                                          float alpha, float coreFlash,
                                          float[] spineOut,
                                          float[] rot1, float[] pos1, float[] scl1,
                                          float[] rot2, float[] pos2, float[] scl2) {
        spineSampler.sampleAtModelZ(anchorZ, spineOut);
        matrices.push();
        matrices.translate(spineOut[0], spineOut[1], spineOut[2]);
        // Orient local +Z along the spine tangent (yaw around Y, pitch around X)
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(spineOut[3]));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(spineOut[4]));
        matrices.scale(unitScale, unitScale, unitScale);
        // Shift model space so anchorZ is at the spine point (preserving X/Y S-curve & group offsets)
        matrices.translate(0.0f, 0.0f, -anchorZ);

        renderGroupHierarchy(matrices, vc, group, primary, t1, secondary, t2, secWeight,
                alpha, coreFlash, rot1, pos1, scl1, rot2, pos2, scl2);
        matrices.pop();
    }

    private void renderCubeAnchoredAtZ(MatrixStack matrices,
                                       VertexConsumer vc,
                                       BbCube cube,
                                       float anchorZ,
                                       float animPx, float animPy, float animPz,
                                       float animRx, float animRy, float animRz,
                                       float animSx, float animSy, float animSz,
                                       SpineSampler spineSampler,
                                       float unitScale,
                                       float alpha,
                                       float coreFlash,
                                       float[] spineOut) {
        if (animSx <= 0.005f || animSy <= 0.005f || animSz <= 0.005f) {
            return;
        }
        spineSampler.sampleAtModelZ(anchorZ, spineOut);
        matrices.push();
        matrices.translate(spineOut[0], spineOut[1], spineOut[2]);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(spineOut[3]));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(spineOut[4]));
        matrices.scale(unitScale, unitScale, unitScale);
        matrices.translate(animPx, animPy, animPz - anchorZ);
        if (Math.abs(animRx) > 0.001f || Math.abs(animRy) > 0.001f || Math.abs(animRz) > 0.001f
                || Math.abs(animSx - 1.0f) > 0.001f || Math.abs(animSy - 1.0f) > 0.001f || Math.abs(animSz - 1.0f) > 0.001f) {
            matrices.translate(cube.ox, cube.oy, cube.oz);
            applyBlockbenchEuler(matrices, animRx, animRy, animRz);
            matrices.scale(animSx, animSy, animSz);
            matrices.translate(-cube.ox, -cube.oy, -cube.oz);
        }
        emitCube(matrices, vc, cube, alpha, coreFlash);
        matrices.pop();
    }

    private void renderGroupHierarchy(MatrixStack matrices,
                                      VertexConsumer vc,
                                      BbGroup group,
                                      BbAnimation primary, float t1,
                                      BbAnimation secondary, float t2, float secWeight,
                                      float alpha, float coreFlash,
                                      float[] rot1, float[] pos1, float[] scl1,
                                      float[] rot2, float[] pos2, float[] scl2) {
        sampleGroupAnim(group.name, primary, t1, secondary, t2, secWeight, rot1, pos1, scl1, rot2, pos2, scl2);
        if (scl1[0] <= 0.005f || scl1[1] <= 0.005f || scl1[2] <= 0.005f) {
            return;
        }

        matrices.push();
        matrices.translate(group.ox + pos1[0], group.oy + pos1[1], group.oz + pos1[2]);
        applyBlockbenchEuler(matrices, group.rx + rot1[0], group.ry + rot1[1], group.rz + rot1[2]);
        if (Math.abs(scl1[0] - 1.0f) > 0.001f || Math.abs(scl1[1] - 1.0f) > 0.001f || Math.abs(scl1[2] - 1.0f) > 0.001f) {
            matrices.scale(scl1[0], scl1[1], scl1[2]);
        }
        matrices.translate(-group.ox, -group.oy, -group.oz);

        for (BbCube cube : group.cubes) {
            emitCube(matrices, vc, cube, alpha, coreFlash);
        }
        for (BbGroup child : group.children) {
            renderGroupHierarchy(matrices, vc, child, primary, t1, secondary, t2, secWeight,
                    alpha, coreFlash, rot1, pos1, scl1, rot2, pos2, scl2);
        }
        matrices.pop();
    }

    private static void sampleGroupAnim(String groupName,
                                        BbAnimation primary, float t1,
                                        BbAnimation secondary, float t2, float secWeight,
                                        float[] rot1, float[] pos1, float[] scl1,
                                        float[] rot2, float[] pos2, float[] scl2) {
        BoneChannel ch1 = primary != null ? primary.byGroupName.get(groupName) : null;
        if (ch1 != null) {
            BoneChannel.sample(ch1.rotations, t1, 0.0f, 0.0f, 0.0f, rot1);
            BoneChannel.sample(ch1.positions, t1, 0.0f, 0.0f, 0.0f, pos1);
            BoneChannel.sample(ch1.scales, t1, 1.0f, 1.0f, 1.0f, scl1);
        } else {
            rot1[0] = rot1[1] = rot1[2] = 0.0f;
            pos1[0] = pos1[1] = pos1[2] = 0.0f;
            scl1[0] = scl1[1] = scl1[2] = 1.0f;
        }

        if (secondary != null && secWeight > 0.001f) {
            BoneChannel ch2 = secondary.byGroupName.get(groupName);
            if (ch2 != null) {
                BoneChannel.sample(ch2.rotations, t2, 0.0f, 0.0f, 0.0f, rot2);
                BoneChannel.sample(ch2.positions, t2, 0.0f, 0.0f, 0.0f, pos2);
                BoneChannel.sample(ch2.scales, t2, 1.0f, 1.0f, 1.0f, scl2);
                rot1[0] += rot2[0] * secWeight;
                rot1[1] += rot2[1] * secWeight;
                rot1[2] += rot2[2] * secWeight;
                pos1[0] += pos2[0] * secWeight;
                pos1[1] += pos2[1] * secWeight;
                pos1[2] += pos2[2] * secWeight;
                scl1[0] = MathHelper.lerp(secWeight, scl1[0], scl1[0] * scl2[0]);
                scl1[1] = MathHelper.lerp(secWeight, scl1[1], scl1[1] * scl2[1]);
                scl1[2] = MathHelper.lerp(secWeight, scl1[2], scl1[2] * scl2[2]);
            }
        }
    }

    private static void applyBlockbenchEuler(MatrixStack matrices, float rxDeg, float ryDeg, float rzDeg) {
        if (Math.abs(rzDeg) > 0.001f) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rzDeg));
        }
        if (Math.abs(ryDeg) > 0.001f) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(ryDeg));
        }
        if (Math.abs(rxDeg) > 0.001f) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(rxDeg));
        }
    }

    private static void emitCube(MatrixStack matrices, VertexConsumer vc, BbCube cube, float alpha, float coreFlash) {
        matrices.push();
        if (cube.hasRotation) {
            matrices.translate(cube.ox, cube.oy, cube.oz);
            applyBlockbenchEuler(matrices, cube.rx, cube.ry, cube.rz);
            matrices.translate(-cube.ox, -cube.oy, -cube.oz);
        }
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f mat = entry.getPositionMatrix();

        int a = MathHelper.clamp((int) (alpha * (cube.isCore ? 255.0f : 242.0f)), 0, 255);
        int r = 255;
        int g = 255;
        int b = 255;
        if (cube.isCore && coreFlash > 0.01f) {
            a = Math.min(255, a + (int) (coreFlash * 40.0f));
        } else if (!cube.isCore && coreFlash > 0.01f) {
            b = MathHelper.clamp(255 - (int) (coreFlash * 35.0f), 190, 255);
        }

        float x1 = cube.fx, y1 = cube.fy, z1 = cube.fz;
        float x2 = cube.tx, y2 = cube.ty, z2 = cube.tz;

        // 0: north (-Z)
        FaceUv fNorth = cube.faces[0];
        if (fNorth != null) {
            emitQuad(entry, mat, vc,
                    x2, y2, z1, fNorth.u1, fNorth.v1,
                    x1, y2, z1, fNorth.u2, fNorth.v1,
                    x1, y1, z1, fNorth.u2, fNorth.v2,
                    x2, y1, z1, fNorth.u1, fNorth.v2,
                    0.0f, 0.0f, -1.0f, r, g, b, a);
        }
        // 1: south (+Z)
        FaceUv fSouth = cube.faces[1];
        if (fSouth != null) {
            emitQuad(entry, mat, vc,
                    x1, y2, z2, fSouth.u1, fSouth.v1,
                    x2, y2, z2, fSouth.u2, fSouth.v1,
                    x2, y1, z2, fSouth.u2, fSouth.v2,
                    x1, y1, z2, fSouth.u1, fSouth.v2,
                    0.0f, 0.0f, 1.0f, r, g, b, a);
        }
        // 2: west (-X)
        FaceUv fWest = cube.faces[2];
        if (fWest != null) {
            emitQuad(entry, mat, vc,
                    x1, y2, z1, fWest.u1, fWest.v1,
                    x1, y2, z2, fWest.u2, fWest.v1,
                    x1, y1, z2, fWest.u2, fWest.v2,
                    x1, y1, z1, fWest.u1, fWest.v2,
                    -1.0f, 0.0f, 0.0f, r, g, b, a);
        }
        // 3: east (+X)
        FaceUv fEast = cube.faces[3];
        if (fEast != null) {
            emitQuad(entry, mat, vc,
                    x2, y2, z2, fEast.u1, fEast.v1,
                    x2, y2, z1, fEast.u2, fEast.v1,
                    x2, y1, z1, fEast.u2, fEast.v2,
                    x2, y1, z2, fEast.u1, fEast.v2,
                    1.0f, 0.0f, 0.0f, r, g, b, a);
        }
        // 4: up (+Y)
        FaceUv fUp = cube.faces[4];
        if (fUp != null) {
            emitQuad(entry, mat, vc,
                    x1, y2, z1, fUp.u1, fUp.v1,
                    x2, y2, z1, fUp.u2, fUp.v1,
                    x2, y2, z2, fUp.u2, fUp.v2,
                    x1, y2, z2, fUp.u1, fUp.v2,
                    0.0f, 1.0f, 0.0f, r, g, b, a);
        }
        // 5: down (-Y)
        FaceUv fDown = cube.faces[5];
        if (fDown != null) {
            emitQuad(entry, mat, vc,
                    x1, y1, z2, fDown.u1, fDown.v1,
                    x2, y1, z2, fDown.u2, fDown.v1,
                    x2, y1, z1, fDown.u2, fDown.v2,
                    x1, y1, z1, fDown.u1, fDown.v2,
                    0.0f, -1.0f, 0.0f, r, g, b, a);
        }
        matrices.pop();
    }

    private static void emitQuad(MatrixStack.Entry entry, Matrix4f mat, VertexConsumer vc,
                                 float x1, float y1, float z1, float u1, float v1,
                                 float x2, float y2, float z2, float u2, float v2,
                                 float x3, float y3, float z3, float u3, float v3,
                                 float x4, float y4, float z4, float u4, float v4,
                                 float nx, float ny, float nz,
                                 int r, int g, int b, int a) {
        vc.vertex(mat, x1, y1, z1).color(r, g, b, a).texture(u1, v1).overlay(OverlayTexture.DEFAULT_UV).light(FULL_BRIGHT).normal(entry, nx, ny, nz);
        vc.vertex(mat, x2, y2, z2).color(r, g, b, a).texture(u2, v2).overlay(OverlayTexture.DEFAULT_UV).light(FULL_BRIGHT).normal(entry, nx, ny, nz);
        vc.vertex(mat, x3, y3, z3).color(r, g, b, a).texture(u3, v3).overlay(OverlayTexture.DEFAULT_UV).light(FULL_BRIGHT).normal(entry, nx, ny, nz);
        vc.vertex(mat, x4, y4, z4).color(r, g, b, a).texture(u4, v4).overlay(OverlayTexture.DEFAULT_UV).light(FULL_BRIGHT).normal(entry, nx, ny, nz);
    }

    private static FlameSerpentBbModel loadFromResource() {
        String resourcePath = "/assets/arcanaworld/models/vfx/flame_serpent_projectile.bbmodel";
        try (InputStream in = FlameSerpentBbModel.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                return new FlameSerpentBbModel(false);
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            FlameSerpentBbModel model = new FlameSerpentBbModel(true);
            model.parse(root);
            return model;
        } catch (Exception e) {
            return new FlameSerpentBbModel(false);
        }
    }

    private void parse(JsonObject root) {
        Map<String, BbCube> elementMap = new HashMap<>();
        JsonArray elements = root.getAsJsonArray("elements");
        if (elements != null) {
            for (JsonElement el : elements) {
                JsonObject obj = el.getAsJsonObject();
                String uuid = getString(obj, "uuid", "");
                String name = getString(obj, "name", "cube");
                float[] from = getVec3(obj, "from", 0.0f, 0.0f, 0.0f);
                float[] to = getVec3(obj, "to", 0.0f, 0.0f, 0.0f);
                float[] origin = getVec3(obj, "origin", 0.0f, 0.0f, 0.0f);
                float[] rot = getVec3(obj, "rotation", 0.0f, 0.0f, 0.0f);
                boolean hasRot = Math.abs(rot[0]) > 0.001f || Math.abs(rot[1]) > 0.001f || Math.abs(rot[2]) > 0.001f;
                BbCube cube = new BbCube(name, from[0], from[1], from[2], to[0], to[1], to[2],
                        origin[0], origin[1], origin[2], rot[0], rot[1], rot[2], hasRot);
                JsonObject faces = obj.getAsJsonObject("faces");
                if (faces != null) {
                    cube.faces[0] = parseFace(faces, "north");
                    cube.faces[1] = parseFace(faces, "south");
                    cube.faces[2] = parseFace(faces, "west");
                    cube.faces[3] = parseFace(faces, "east");
                    cube.faces[4] = parseFace(faces, "up");
                    cube.faces[5] = parseFace(faces, "down");
                }
                elementMap.put(uuid, cube);
            }
        }

        Map<String, BbGroup> groupMap = new HashMap<>();
        JsonArray groups = root.getAsJsonArray("groups");
        if (groups != null) {
            for (JsonElement el : groups) {
                JsonObject obj = el.getAsJsonObject();
                String uuid = getString(obj, "uuid", "");
                String name = getString(obj, "name", "group");
                float[] origin = getVec3(obj, "origin", 0.0f, 0.0f, 0.0f);
                float[] rot = getVec3(obj, "rotation", 0.0f, 0.0f, 0.0f);
                groupMap.put(uuid, new BbGroup(uuid, name, origin[0], origin[1], origin[2], rot[0], rot[1], rot[2]));
            }
        }

        JsonArray outliner = root.getAsJsonArray("outliner");
        if (outliner != null) {
            for (JsonElement item : outliner) {
                if (item.isJsonObject()) {
                    BbGroup g = parseOutlinerNode(item.getAsJsonObject(), groupMap, elementMap);
                    if (g != null) {
                        rootGroups.add(g);
                    }
                }
            }
        }

        JsonArray animArray = root.getAsJsonArray("animations");
        if (animArray != null) {
            for (JsonElement el : animArray) {
                JsonObject animObj = el.getAsJsonObject();
                String name = getString(animObj, "name", "");
                float length = animObj.has("length") ? animObj.get("length").getAsFloat() : 1.0f;
                boolean loop = "loop".equalsIgnoreCase(getString(animObj, "loop", "once"));
                BbAnimation anim = new BbAnimation(name, length, loop);

                JsonObject animators = animObj.getAsJsonObject("animators");
                if (animators != null) {
                    for (Map.Entry<String, JsonElement> entry : animators.entrySet()) {
                        JsonObject aObj = entry.getValue().getAsJsonObject();
                        String boneName = getString(aObj, "name", "");
                        BoneChannel channel = new BoneChannel();
                        JsonArray kfs = aObj.getAsJsonArray("keyframes");
                        if (kfs != null) {
                            for (JsonElement kfEl : kfs) {
                                JsonObject kfObj = kfEl.getAsJsonObject();
                                String chType = getString(kfObj, "channel", "");
                                float time = kfObj.has("time") ? kfObj.get("time").getAsFloat() : 0.0f;
                                boolean catmull = "catmullrom".equalsIgnoreCase(getString(kfObj, "interpolation", "linear"));
                                JsonArray dps = kfObj.getAsJsonArray("data_points");
                                if (dps != null && !dps.isEmpty()) {
                                    JsonObject dp = dps.get(0).getAsJsonObject();
                                    float x = parseCoord(dp, "x", "scale".equals(chType) ? 1.0f : 0.0f);
                                    float y = parseCoord(dp, "y", "scale".equals(chType) ? 1.0f : 0.0f);
                                    float z = parseCoord(dp, "z", "scale".equals(chType) ? 1.0f : 0.0f);
                                    Keyframe kf = new Keyframe(time, x, y, z, catmull);
                                    if ("rotation".equals(chType)) {
                                        channel.rotations.add(kf);
                                    } else if ("position".equals(chType)) {
                                        channel.positions.add(kf);
                                    } else if ("scale".equals(chType)) {
                                        channel.scales.add(kf);
                                    }
                                }
                            }
                        }
                        channel.sort();
                        anim.byGroupName.put(boneName, channel);
                    }
                }
                animations.put(name, anim);
            }
        }
    }

    private static BbGroup parseOutlinerNode(JsonObject node, Map<String, BbGroup> groupMap, Map<String, BbCube> elementMap) {
        String uuid = getString(node, "uuid", "");
        BbGroup group = groupMap.get(uuid);
        if (group == null) {
            String name = getString(node, "name", "group");
            float[] origin = getVec3(node, "origin", 0.0f, 0.0f, 0.0f);
            float[] rot = getVec3(node, "rotation", 0.0f, 0.0f, 0.0f);
            group = new BbGroup(uuid, name, origin[0], origin[1], origin[2], rot[0], rot[1], rot[2]);
        }
        JsonArray children = node.getAsJsonArray("children");
        if (children != null) {
            for (JsonElement child : children) {
                if (child.isJsonPrimitive()) {
                    BbCube cube = elementMap.get(child.getAsString());
                    if (cube != null) {
                        group.cubes.add(cube);
                    }
                } else if (child.isJsonObject()) {
                    BbGroup sub = parseOutlinerNode(child.getAsJsonObject(), groupMap, elementMap);
                    if (sub != null) {
                        group.children.add(sub);
                    }
                }
            }
        }
        return group;
    }

    private static FaceUv parseFace(JsonObject faces, String dir) {
        if (!faces.has(dir) || !faces.get(dir).isJsonObject()) {
            return null;
        }
        JsonObject f = faces.getAsJsonObject(dir);
        if (!f.has("uv") || !f.get("uv").isJsonArray()) {
            return null;
        }
        JsonArray uv = f.getAsJsonArray("uv");
        if (uv.size() < 4) {
            return null;
        }
        return new FaceUv(
                uv.get(0).getAsFloat() * INV_ATLAS,
                uv.get(1).getAsFloat() * INV_ATLAS,
                uv.get(2).getAsFloat() * INV_ATLAS,
                uv.get(3).getAsFloat() * INV_ATLAS
        );
    }

    private static String getString(JsonObject obj, String key, String def) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : def;
    }

    private static float[] getVec3(JsonObject obj, String key, float dx, float dy, float dz) {
        if (!obj.has(key) || !obj.get(key).isJsonArray()) {
            return new float[]{dx, dy, dz};
        }
        JsonArray arr = obj.getAsJsonArray(key);
        if (arr.size() < 3) {
            return new float[]{dx, dy, dz};
        }
        return new float[]{arr.get(0).getAsFloat(), arr.get(1).getAsFloat(), arr.get(2).getAsFloat()};
    }

    private static float parseCoord(JsonObject dp, String key, float def) {
        if (!dp.has(key) || dp.get(key).isJsonNull()) {
            return def;
        }
        try {
            return Float.parseFloat(dp.get(key).getAsString().trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
