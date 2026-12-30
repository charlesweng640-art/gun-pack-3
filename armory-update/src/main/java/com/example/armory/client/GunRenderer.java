package com.example.armory.client;

import com.example.armory.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.util.Random;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Builds every gun out of boxes, so attachments, charms and skins show on the model. Units are 1/16 block. */
public class GunRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation WHITE = new ResourceLocation(Armory.ID, "textures/misc/white.png");
    private PoseStack pose;
    private VertexConsumer vc;
    private int light, overlay;

    public GunRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack ps, MultiBufferSource buffers,
                             int packedLight, int packedOverlay) {
        if (!(stack.getItem() instanceof GunItem gun)) return;
        GunType t = gun.type;
        pose = ps;
        vc = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        light = packedLight;
        overlay = packedOverlay;

        boolean pistol = t.cat == GunType.Cat.PISTOL;
        boolean revolver = pistol && t.magShape == 0;
        float back = pistol ? 2 : (t.bullpup ? 9 : 5);      // rear end of receiver (+z)
        float front = pistol ? -4 : (t.bullpup ? -3 : -4);  // front end of receiver (-z)
        float muzzle = front - (pistol ? Math.max(0, t.barrel - 3) : t.barrel);

        int body = t.body, furn = t.furniture;
        String skin = stack.hasTag() ? stack.getTag().getString("skin") : "";
        int tint = switch (skin) {
            case "black" -> 0x141416;
            case "fde" -> 0xA8895C;
            case "olive" -> 0x4E5B36;
            case "arctic" -> 0xE4E9EE;
            case "crimson" -> 0x8E1B22;
            case "gold" -> 0xD9A62B;
            case "navy" -> 0x1D2F5C;
            case "pink" -> 0xE65C9C;
            case "custom" -> stack.getTag().getInt("color");
            default -> -1;
        };
        if (tint >= 0) {
            body = tint;
            furn = shade(tint, 0.7f);
        }

        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        if (ctx == ItemDisplayContext.GUI || ctx == ItemDisplayContext.GROUND || ctx == ItemDisplayContext.FIXED) {
            float rear = back + (t.stock > 0 && !t.bullpup ? 6 : 0);
            float fit = Math.min(1.8f, 16f / (rear - muzzle));
            ps.scale(fit, fit, fit);
            ps.translate(0, 0, -(rear + muzzle) / 2 / 16f);
        }
        var player = Minecraft.getInstance().player;
        if (ctx.firstPerson() && player != null && (ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                == (player.getMainArm() == HumanoidArm.RIGHT)) {
            float side = ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -1 : 1;
            float sightY = GunItem.part(stack, Part.Slot.SIGHT) != null ? 3.6f : 2.3f;
            float aim = Anim.aim, rel = Anim.reload;
            ps.translate(-side * 0.56f / 0.8f * aim, (0.395f / 0.8f - sightY / 16f) * aim, 0);
            // lowered and angled across the body while sprinting
            ps.translate(-0.08f * (1 - aim) - side * 0.18f * Anim.sprint, -0.05f * Anim.sprint, 0);
            ps.mulPose(Axis.YP.rotationDegrees(side * 38 * Anim.sprint));
            ps.mulPose(Axis.XP.rotationDegrees(-12 * Anim.sprint));
            // recoil and reload
            ps.translate(0, -0.12f * rel, Anim.kick * (0.09f - 0.04f * aim));
            ps.mulPose(Axis.XP.rotationDegrees(Anim.kick * (6 - 4 * aim) + 14 * rel));
            ps.mulPose(Axis.ZP.rotationDegrees(side * 32 * rel));
            float[] p = Anim.inspectPose();
            if (p != null) {
                ps.translate(side * p[3], p[4], p[5]);
                ps.mulPose(Axis.YP.rotationDegrees(side * p[0]));
                ps.mulPose(Axis.XP.rotationDegrees(p[1]));
                ps.mulPose(Axis.ZP.rotationDegrees(side * p[2]));
            }
        }

        // receiver / slide
        box(-1, 0, front, 1, 2, back, body);
        box(-0.8f, -0.8f, front, 0.8f, 0, back, shade(body, 0.8f));
        // barrel
        if (muzzle < front) tube(-0.4f, 0.6f, muzzle, 0.4f, 1.4f, front, shade(body, 0.6f));
        if (revolver) tube(-1.3f, -0.4f, -2, 1.3f, 1.9f, 0, shade(body, 0.85f));
        // pistol grip and trigger guard
        float gz = pistol ? 0 : (t.bullpup ? -0.5f : 1.5f);
        ps.pushPose();
        ps.translate(0, -0.8f / 16, (gz + 1) / 16);
        ps.mulPose(Axis.XP.rotationDegrees(-14));
        box(-0.75f, -3.6f, -1, 0.75f, 0.3f, 1, furn);
        ps.popPose();
        box(-0.2f, -2, gz - 1.6f, 0.2f, -1.7f, gz, body);
        box(-0.2f, -1.8f, gz - 1.6f, 0.2f, -0.8f, gz - 1.3f, body);
        // handguard
        if (!pistol && t.barrel > 4) {
            float len = Math.min(7, t.barrel - 2);
            box(-1.1f, -0.2f, front - len, 1.1f, 1.8f, front, furn);
        }
        // stock
        Part stockPart = GunItem.part(stack, Part.Slot.STOCK);
        if (t.bullpup) box(-1.1f, -1.8f, back - 1, 1.1f, 2, back + 1, furn);
        else if (t.stock == 1) {
            box(-0.9f, 1, back, -0.6f, 1.4f, back + 5, body);
            box(0.6f, 1, back, 0.9f, 1.4f, back + 5, body);
            box(-0.9f, -1.5f, back + 5, 0.9f, 1.5f, back + 5.6f, body);
        } else if (t.stock == 2) {
            box(-0.6f, 0, back, 0.6f, 1.4f, back + 3, furn);
            box(-0.8f, -1.6f, back + 3, 0.8f, 1.6f, back + 6, furn);
            if (stockPart == Part.TACTICAL_STOCK) box(-0.9f, 1.6f, back + 2.5f, 0.9f, 2, back + 6, 0x222224);
            if (stockPart == Part.PADDED_STOCK) box(-0.9f, -1.8f, back + 6, 0.9f, 1.8f, back + 6.8f, 0x0E0E0E);
        }
        // magazine
        Part magPart = GunItem.part(stack, Part.Slot.MAGAZINE);
        float extra = magPart == Part.EXTENDED_MAG ? 1.8f : 0;
        float mz = pistol ? gz + 0.3f : (t.bullpup ? 3.5f : -2.5f);
        int magColor = shade(body, 0.75f);
        if (magPart == Part.DRUM_MAG) tube(-1.6f, -5, mz - 1, 1.6f, -0.8f, mz + 2.5f, magColor);
        else if (pistol && t.magShape == 1) {
            if (extra > 0) box(-0.65f, -4 - extra, gz + 0.2f, 0.65f, -4, gz + 1.8f, magColor);
        } else if (t.magShape == 1) box(-0.6f, -4 - extra, mz, 0.6f, -0.8f, mz + 1.8f, magColor);
        else if (t.magShape == 2) { // curved
            ps.pushPose();
            ps.translate(0, -0.8f / 16, (mz + 1) / 16);
            int segments = extra > 0 ? 8 : 6;
            for (int i = 0; i < segments; i++) {
                ps.mulPose(Axis.XP.rotationDegrees(5));
                box(-0.6f, -1.3f, -1, 0.6f, 0.25f, 1, magColor);
                ps.translate(0, -0.85f / 16, 0);
            }
            ps.popPose();
        } else if (t.magShape == 3) box(-1.5f, -4.5f, mz, 1.5f, -0.8f, mz + 3, magColor);
        else if (t.cat == GunType.Cat.SHOTGUN) tube(-0.45f, -0.3f, muzzle + 1, 0.45f, 0.5f, front, magColor);
        if (t == GunType.P90) box(-0.8f, 2, -3, 0.8f, 2.7f, 5, 0x6B5A30);

        // sights
        Part sight = GunItem.part(stack, Part.Slot.SIGHT);
        if (sight == null) {
            box(-0.55f, 2, back - 1, -0.15f, 2.6f, back - 0.6f, 0x0C0C0C);
            box(0.15f, 2, back - 1, 0.55f, 2.6f, back - 0.6f, 0x0C0C0C);
            box(-0.12f, pistol ? 2 : 1.4f, muzzle + 0.3f, 0.12f, 2.5f, muzzle + 0.7f, 0x0C0C0C);
        } else if (sight == Part.RED_DOT || sight == Part.HOLO) {
            float w = sight == Part.HOLO ? 1 : 0.7f;
            box(-w, 2, -1, w, 2.5f, 1.5f, 0x111113);
            box(-w, 2.5f, -1, -w + 0.2f, 4.6f, -0.6f, 0x111113);
            box(w - 0.2f, 2.5f, -1, w, 4.6f, -0.6f, 0x111113);
            box(-w, 4.4f, -1, w, 4.7f, -0.6f, 0x111113);
            box(-0.08f, 3.52f, -0.85f, 0.08f, 3.68f, -0.75f, 0xFF2020);
        } else {
            float len = sight == Part.SNIPER_SCOPE ? 7 : 4;
            box(-0.3f, 2, -1, 0.3f, 2.8f, 1, 0x111113);
            tube(-0.8f, 2.8f, -len / 2, 0.8f, 4.4f, len / 2, 0x151518);
            tube(-1, 2.6f, -len / 2 - 1, 1, 4.6f, -len / 2, 0x0D0D0F);
        }
        // muzzle device
        Part mz2 = GunItem.part(stack, Part.Slot.MUZZLE);
        if (mz2 == Part.SUPPRESSOR) tube(-0.8f, 0.2f, muzzle - 6, 0.8f, 1.8f, muzzle, 0x101012);
        else if (mz2 == Part.COMPENSATOR) tube(-0.65f, 0.35f, muzzle - 2, 0.65f, 1.65f, muzzle, 0x45454A);
        else if (mz2 == Part.MUZZLE_BRAKE) box(-1, 0.55f, muzzle - 2, 1, 1.45f, muzzle, 0x333338);
        // grip and laser
        Part grip = GunItem.part(stack, Part.Slot.GRIP);
        float hz = front - 3;
        if (grip == Part.VERTICAL_GRIP) box(-0.45f, -3, hz, 0.45f, -0.2f, hz + 1, 0x151517);
        if (grip == Part.ANGLED_GRIP) {
            box(-0.45f, -1.2f, hz - 1, 0.45f, -0.2f, hz + 2, 0x151517);
            box(-0.45f, -2.2f, hz, 0.45f, -1.2f, hz + 1, 0x151517);
        }
        Part laser = GunItem.part(stack, Part.Slot.LASER);
        if (laser != null) {
            float lz = pistol ? front : front - 2;
            box(1, 0.2f, lz, 1.8f, 1.2f, lz + 2, 0x18181A);
            box(1.2f, 0.5f, lz - 0.1f, 1.6f, 0.9f, lz, laser == Part.RED_LASER ? 0xFF2020 : 0x20FF40);
        }
        // charm: chain plus trinket hanging off the left side
        Part charm = GunItem.part(stack, Part.Slot.CHARM);
        if (charm != null) {
            box(-1.25f, -1.6f, back - 1.2f, -1.05f, 0.5f, back - 1, 0xC0C0C8);
            int c = switch (charm) {
                case CHARM_DICE -> 0xF4F4F4;
                case CHARM_SKULL -> 0xD8D2B8;
                case CHARM_HEART -> 0xE0243C;
                case CHARM_STAR -> 0xFFC928;
                case CHARM_CREEPER -> 0x4CB53C;
                default -> 0x8A8F98;
            };
            box(-1.7f, -3, back - 1.7f, -0.9f, -1.6f, back - 0.5f, c);
            if (charm == Part.CHARM_CREEPER || charm == Part.CHARM_SKULL || charm == Part.CHARM_DICE) {
                box(-1.8f, -2.1f, back - 1.5f, -1.7f, -1.8f, back - 1.2f, 0x101010);
                box(-1.8f, -2.1f, back - 1, -1.7f, -1.8f, back - 0.7f, 0x101010);
            }
        }
        details(stack, t, pistol, back, front, muzzle, body);

        // hands last: drawing the skin switches the render buffer
        if (ctx.firstPerson() && player != null && !player.isInvisible() && (ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                == (player.getMainArm() == HumanoidArm.RIGHT)) {
            boolean righty = player.getMainArm() == HumanoidArm.RIGHT;
            float s = righty ? 1 : -1;
            hand(buffers, righty, 0.2f * s, -2.4f, gz + 1.2f, -0.35f * s, 0.35f, -0.85f);
            if (Anim.inspectPose() == null) {
                float rel = Anim.reload;
                float hx = pistol ? -0.7f : -0.5f, hy = pistol ? -3.2f : -0.9f, hZ = pistol ? gz + 0.9f : front - 2.5f;
                float magZ = pistol ? gz + 1 : (t.bullpup ? 4.4f : -1.5f);
                hand(buffers, !righty, s * hx * (1 - rel), hy + (-5.5f - hy) * rel, hZ + (magZ - hZ) * rel,
                        0.6f * s, 0.4f, -0.7f);
            }
        }
        ps.popPose();
    }

    /** Draws the player's own arm with its hand at (x, y, z), pointing along (dx, dy, dz). */
    private void hand(MultiBufferSource buffers, boolean rightArm, float x, float y, float z,
                      float dx, float dy, float dz) {
        var player = Minecraft.getInstance().player;
        PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher()
                .<AbstractClientPlayer>getRenderer(player);
        pose.pushPose();
        pose.translate(x / 16, y / 16, z / 16);
        pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(dx, dy, dz).normalize()));
        pose.scale(0.7f, 1.5f, 0.7f);
        pose.translate((rightArm ? 6 : -6) / 16f, -11.5f / 16, 0);
        if (rightArm) renderer.renderRightHand(pose, buffers, light, player);
        else renderer.renderLeftHand(pose, buffers, light, player);
        pose.popPose();
    }

    /** Pins, ejection port, rail, carbon build-up and battle scars. */
    private void details(ItemStack stack, GunType t, boolean pistol, float back, float front, float muzzle, int body) {
        // ejection port, pins and trigger
        mark(1.012f, 1.0f, -1.6f, 1.0f, 0.4f, 0.55f, 0x0A0A0B);
        for (float z : new float[]{front + 0.8f, back - 0.9f}) {
            mark(1.014f, 0.6f, z, 0.6f, z + 0.35f, 0.35f, 0x8C8C92);
            mark(-1.014f, 0.6f, z, 0.6f, z + 0.35f, 0.35f, 0x8C8C92);
        }
        box(-0.12f, -1.7f, pistol ? -0.7f : 0.5f, 0.12f, -0.8f, pistol ? -0.4f : 0.8f, 0x0E0E10);
        if (!pistol) // top rail teeth
            for (float z = front; z < back - 2; z += 0.7f) box(-0.45f, 1.9f, z, 0.45f, 2.15f, z + 0.35f, shade(body, 0.6f));
        if (muzzle < front) tube(-0.44f, 0.56f, muzzle, 0.44f, 1.44f, muzzle + 0.8f, 0x0B0A09);

        // scars: every gun has a few, and more appear the more it is fired
        int wear = stack.hasTag() ? stack.getTag().getInt("wear") : 0;
        Random r = new Random(t.ordinal() * 7919L + 17);
        int scars = 14 + wear / 12;
        for (int i = 0; i < scars; i++) {
            float side = i % 2 == 0 ? 1.02f : -1.02f;
            float y = 0.45f + r.nextFloat() * 1.05f, z = front + r.nextFloat() * (back - front - 1.2f);
            float len = 0.25f + r.nextFloat() * 1.1f, slope = (r.nextFloat() - 0.5f) * 0.6f;
            float y2 = Math.max(0.45f, Math.min(1.55f, y + slope));
            mark(side, y, z, y2, z + len, 0.07f, i % 3 == 0 ? shade(body, 0.45f) : 0xA9A7A2);
            if (i % 5 == 0) mark(side, y - 0.1f, z, y - 0.05f, z + 0.25f, 0.22f, 0x8A6E55); // paint chip
        }
    }

    /** A thin flat stripe on the side of the receiver. */
    private void mark(float x, float y1, float z1, float y2, float z2, float width, int c) {
        float[] n = {Math.signum(x), 0, 0};
        float h = width / 2;
        vertex(new float[]{x, y1 - h, z1}, n, c);
        vertex(new float[]{x, y1 + h, z1}, n, c);
        vertex(new float[]{x, y2 + h, z2}, n, c);
        vertex(new float[]{x, y2 - h, z2}, n, c);
    }

    private static int shade(int c, float f) {
        return ((int) (((c >> 16) & 255) * f) << 16) | ((int) (((c >> 8) & 255) * f) << 8) | (int) ((c & 255) * f);
    }

    /** A part with softly rounded edges. */
    private void box(float x1, float y1, float z1, float x2, float y2, float z2, int c) {
        solid(x1, y1, z1, x2, y2, z2, c, false);
    }

    /** A cylinder running along the gun. */
    private void tube(float x1, float y1, float z1, float x2, float y2, float z2, int c) {
        solid(x1, y1, z1, x2, y2, z2, c, true);
    }

    private static final int STEPS = 5; // per corner

    private void solid(float x1, float y1, float z1, float x2, float y2, float z2, int c, boolean round) {
        float[] lo = {x1, y1, z1}, size = {x2 - x1, y2 - y1, z2 - z1};
        // extrude along the longest side (or the gun's axis for cylinders)
        int w = round ? 2 : size[2] >= size[0] && size[2] >= size[1] ? 2 : size[1] >= size[0] ? 1 : 0;
        int u = (w + 1) % 3, v = (w + 2) % 3;
        float hu = size[u] / 2, hv = size[v] / 2, cu = lo[u] + hu, cv = lo[v] + hv;
        float r = Math.min(hu, hv) * (round ? 1f : 0.45f);
        float e = Math.min(Math.min(r, size[w] * 0.25f), 0.25f); // bevel on the ends
        int n = 4 * (STEPS + 1);
        float[] pu = new float[n], pv = new float[n], nu = new float[n], nv = new float[n];
        for (int q = 0, i = 0; q < 4; q++) {
            float ou = (q == 0 || q == 3 ? 1 : -1) * (hu - r), ov = (q < 2 ? 1 : -1) * (hv - r);
            for (int k = 0; k <= STEPS; k++, i++) {
                double ang = (q + (double) k / STEPS) * Math.PI / 2;
                nu[i] = (float) Math.cos(ang);
                nv[i] = (float) Math.sin(ang);
                pu[i] = ou + r * nu[i];
                pv[i] = ov + r * nv[i];
            }
        }
        float[] at = {lo[w], lo[w] + e, lo[w] + size[w] - e, lo[w] + size[w]};
        float[] inset = {e, 0, 0, e}, tilt = {-0.7f, 0, 0, 0.7f};
        float[] pos = new float[3], nor = new float[3];
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            for (int k = 0; k < 3; k++) {
                int[] ring = {k, k, k + 1, k + 1}, point = {i, j, j, i};
                for (int m = 0; m < 4; m++) {
                    int a = ring[m], b = point[m];
                    pos[w] = at[a];
                    pos[u] = cu + pu[b] - nu[b] * Math.min(inset[a], r);
                    pos[v] = cv + pv[b] - nv[b] * Math.min(inset[a], r);
                    float len = (float) Math.sqrt(1 + tilt[a] * tilt[a]);
                    nor[w] = tilt[a] / len;
                    nor[u] = nu[b] / len;
                    nor[v] = nv[b] / len;
                    vertex(pos, nor, c);
                }
            }
            for (int end = 0; end < 4; end += 3) { // caps
                nor[w] = end == 0 ? -1 : 1;
                nor[u] = 0;
                nor[v] = 0;
                pos[w] = at[end];
                int[] point = {-1, i, j, j};
                for (int b : point) {
                    pos[u] = b < 0 ? cu : cu + pu[b] - nu[b] * Math.min(e, r);
                    pos[v] = b < 0 ? cv : cv + pv[b] - nv[b] * Math.min(e, r);
                    vertex(pos, nor, c);
                }
            }
        }
    }

    private void vertex(float[] p, float[] n, int c) {
        Matrix4f m = pose.last().pose();
        Matrix3f nm = pose.last().normal();
        vc.vertex(m, p[0] / 16, p[1] / 16, p[2] / 16).color((c >> 16) & 255, (c >> 8) & 255, c & 255, 255)
                .uv(0, 0).overlayCoords(overlay).uv2(light).normal(nm, n[0], n[1], n[2]).endVertex();
    }
}
