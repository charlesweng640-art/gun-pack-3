package com.example.armory.client;

import com.example.armory.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public class ClientEvents {
    static final KeyMapping RELOAD = new KeyMapping("key.armory.reload", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.armory");
    static final KeyMapping MODE = new KeyMapping("key.armory.mode", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.armory");
    static final KeyMapping INSPECT = new KeyMapping("key.armory.inspect", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_I, "key.categories.armory");

    private static double cooldown;
    private static int lastSlot = -1;
    private static boolean wasDown;
    private static int burst;

    private static ItemStack held() {
        var p = Minecraft.getInstance().player;
        return p != null && p.getMainHandItem().getItem() instanceof GunItem ? p.getMainHandItem() : null;
    }

    public static boolean isAiming() {
        Minecraft mc = Minecraft.getInstance();
        return mc.screen == null && held() != null && mc.options.keyUse.isDown();
    }

    private static Part scope() {
        ItemStack s = held();
        if (s == null || !isAiming()) return null;
        Part p = GunItem.part(s, Part.Slot.SIGHT);
        return p == Part.ACOG || p == Part.SNIPER_SCOPE ? p : null;
    }

    @Mod.EventBusSubscriber(modid = Armory.ID, value = Dist.CLIENT)
    public static class Game {
        @SubscribeEvent
        public static void click(InputEvent.InteractionKeyMappingTriggered e) {
            if (held() == null) return;
            // left click never punches; right click still opens the bench when looking at it
            var mc = Minecraft.getInstance();
            boolean bench = mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult h && mc.level != null
                    && mc.level.getBlockState(h.getBlockPos()).is(Armory.BENCH.get());
            if (e.isAttack() || (e.isUseItem() && !bench)) {
                e.setSwingHand(false);
                e.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent e) {
            if (e.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            ItemStack s = held();
            if (cooldown > 0) cooldown -= 1;
            int slot = mc.player == null ? -1 : mc.player.getInventory().selected;
            if (slot != lastSlot || s == null || mc.screen != null) Anim.stopInspect();
            lastSlot = slot;
            if (s == null || mc.screen != null) {
                burst = 0;
                wasDown = false;
                return;
            }
            GunItem gun = (GunItem) s.getItem();
            while (RELOAD.consumeClick()) Net.CHANNEL.sendToServer(new Net.Action(1, false));
            while (MODE.consumeClick()) Net.CHANNEL.sendToServer(new Net.Action(2, false));

            while (INSPECT.consumeClick())
                if (!isAiming() && !s.getOrCreateTag().contains("reloadEnd")) Anim.inspect();

            boolean down = mc.options.keyAttack.isDown();
            boolean pressed = down && !wasDown;
            wasDown = down;
            char mode = gun.mode(s);
            if (mode == 'B' && pressed && burst == 0) burst = 3;
            boolean want = mode == 'A' ? down : mode == 'B' ? burst > 0 : pressed;
            if (!want || cooldown >= 1) return;
            cooldown = Math.max(cooldown, 0) + 1200.0 / gun.type.rpm;
            if (burst > 0) burst--;
            Net.CHANNEL.sendToServer(new Net.Action(0, isAiming()));
            if (GunItem.ammo(s) > 0 && !s.getOrCreateTag().contains("reloadEnd")) recoil(s, gun.type);
            else burst = 0;
        }

        private static void recoil(ItemStack s, GunType t) {
            float kick = t.cat.recoil;
            Part muzzle = GunItem.part(s, Part.Slot.MUZZLE);
            if (muzzle == Part.COMPENSATOR) kick *= 0.75f;
            if (muzzle == Part.MUZZLE_BRAKE) kick *= 0.7f;
            if (muzzle == Part.SUPPRESSOR) kick *= 0.9f;
            if (GunItem.part(s, Part.Slot.GRIP) == Part.VERTICAL_GRIP) kick *= 0.75f;
            if (GunItem.part(s, Part.Slot.STOCK) != null) kick *= 0.8f;
            if (isAiming()) kick *= 0.7f;
            var p = Minecraft.getInstance().player;
            Anim.pendingPitch += kick;
            Anim.pendingYaw += (p.getRandom().nextFloat() - 0.5f) * kick * 0.7f;
            Anim.shot();
        }

        @SubscribeEvent
        public static void frame(TickEvent.RenderTickEvent e) {
            if (e.phase != TickEvent.Phase.START) return;
            var p = Minecraft.getInstance().player;
            ItemStack s = held();
            float dt = Anim.frame(isAiming(), s != null && s.hasTag() && s.getTag().contains("reloadEnd"));
            if (p == null) return;
            // feed the camera recoil in over several frames instead of one jump
            float part = 1 - (float) Math.exp(-dt / 35);
            float pitch = Anim.pendingPitch * part, yaw = Anim.pendingYaw * part;
            Anim.pendingPitch -= pitch;
            Anim.pendingYaw -= yaw;
            p.setXRot(p.getXRot() - pitch);
            p.setYRot(p.getYRot() + yaw);
        }

        @SubscribeEvent
        public static void zoom(ComputeFovModifierEvent e) {
            if (!isAiming()) return;
            Part s = scope();
            float z = s == Part.SNIPER_SCOPE ? 0.125f : s == Part.ACOG ? 0.25f : 0.75f;
            e.setNewFovModifier(e.getFovModifier() * z);
        }

        @SubscribeEvent
        public static void hand(RenderHandEvent e) {
            if (scope() != null && Anim.aim > 0.85f) e.setCanceled(true);
        }
    }

    @Mod.EventBusSubscriber(modid = Armory.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class Setup {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent e) {
            e.register(RELOAD);
            e.register(MODE);
            e.register(INSPECT);
        }

        @SubscribeEvent
        public static void hud(RegisterGuiOverlaysEvent e) {
            e.registerAboveAll("ammo", (gui, g, partial, w, h) -> {
                ItemStack s = held();
                if (s == null) return;
                GunItem gun = (GunItem) s.getItem();
                if (scope() != null && Anim.aim > 0.85f) { // black scope surround and reticle
                    int r = h / 2 - 8, cx = w / 2, cy = h / 2;
                    for (int y = 0; y < h; y++) {
                        int dy = y - cy;
                        int half = Math.abs(dy) < r ? (int) Math.sqrt(r * r - dy * dy) : 0;
                        g.fill(0, y, cx - half, y + 1, 0xFF000000);
                        g.fill(cx + half, y, w, y + 1, 0xFF000000);
                    }
                    g.fill(cx - r, cy, cx + r, cy + 1, 0xC0000000);
                    g.fill(cx, cy - r, cx + 1, cy + r, 0xC0000000);
                    g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFF2020);
                }
                var font = Minecraft.getInstance().font;
                char m = gun.mode(s);
                String mode = m == 'A' ? "AUTO" : m == 'B' ? "BURST" : "SEMI";
                boolean reloading = s.hasTag() && s.getTag().contains("reloadEnd");
                var me = Minecraft.getInstance().player;
                String reserve = me.getAbilities().instabuild ? "INF" : String.valueOf(gun.countAmmo(me));
                String text = reloading ? "RELOADING" : GunItem.ammo(s) + " / " + reserve;
                g.drawString(font, gun.type.label, w - 110, h - 44, 0xFFFFFF);
                g.drawString(font, text + "  [" + mode + "]", w - 110, h - 32, 0xFFD040);
            });
        }
    }
}
