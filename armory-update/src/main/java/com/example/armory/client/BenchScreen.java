package com.example.armory.client;

import com.example.armory.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

public class BenchScreen extends Screen {
    private final BlockPos pos;
    private String tab = "Attachments";
    private Part.Slot slot = Part.Slot.SIGHT;
    private int page;
    private final double[] rgb = {0.5, 0.2, 0.8};

    private BenchScreen(BlockPos pos) {
        super(Component.literal("Gun Bench"));
        this.pos = pos;
    }

    public static void open(BlockPos pos) { Minecraft.getInstance().setScreen(new BenchScreen(pos)); }

    private ItemStack gun() { return minecraft.player.getMainHandItem(); }

    private void button(String label, int x, int y, int w, boolean active, Runnable run) {
        Button b = Button.builder(Component.literal(label), btn -> run.run()).bounds(x, y, w, 20).build();
        b.active = active;
        addRenderableWidget(b);
    }

    private void send(int action, String slotName, String value, int color) {
        Net.CHANNEL.sendToServer(new Net.Bench(pos, action, slotName, value, color));
    }

    @Override
    protected void init() {
        int x = 10, y = 30;
        for (String t : new String[]{"Attachments", "Charms", "Skins", "Craft"}) {
            button(t, x, 6, 80, !t.equals(tab), () -> { tab = t; page = 0; rebuildWidgets(); });
            x += 84;
        }
        if (tab.equals("Craft")) {
            initCraft();
            return;
        }
        if (!(gun().getItem() instanceof GunItem g)) return;
        if (tab.equals("Attachments")) {
            for (Part.Slot s : Part.Slot.values()) {
                if (s == Part.Slot.CHARM) continue;
                button(s.name(), 10, y, 80, s != slot, () -> { slot = s; rebuildWidgets(); });
                y += 22;
            }
            partButtons(g, slot, 96);
        } else if (tab.equals("Charms")) {
            partButtons(g, Part.Slot.CHARM, 10);
        } else {
            for (String skin : BenchLogic.SKINS) {
                if (skin.equals("custom")) continue;
                button(skin, 10 + (y > 118 ? 94 : 0), y > 118 ? y - 110 : y, 90, true, () -> send(1, "", skin, 0));
                y += 22;
            }
            String[] names = {"Red", "Green", "Blue"};
            for (int i = 0; i < 3; i++) {
                final int k = i;
                addRenderableWidget(new AbstractSliderButton(10, 150 + i * 22, 184, 20, Component.empty(), rgb[i]) {
                    { updateMessage(); }
                    @Override protected void updateMessage() { setMessage(Component.literal(names[k] + ": " + (int) (value * 255))); }
                    @Override protected void applyValue() { rgb[k] = value; }
                });
            }
            button("Apply custom colour", 10, 216, 184, true, () -> send(1, "", "custom", custom()));
        }
    }

    private int custom() {
        return ((int) (rgb[0] * 255) << 16) | ((int) (rgb[1] * 255) << 8) | (int) (rgb[2] * 255);
    }

    private void partButtons(GunItem g, Part.Slot s, int x) {
        boolean creative = minecraft.player.getAbilities().instabuild;
        int y = 30;
        button("None", x, y, 130, true, () -> send(0, s.name(), "", 0));
        for (Part p : Part.values()) {
            if (p.slot != s || !p.fits(g.type)) continue;
            y += 22;
            boolean has = creative || minecraft.player.getInventory().countItem(Armory.PARTS.get(p.id()).get()) > 0;
            button(p.label, x, y, 130, has, () -> send(0, s.name(), p.id(), 0));
        }
    }

    private void initCraft() {
        List<Item> all = new ArrayList<>();
        Armory.GUNS.forEach(r -> all.add(r.get()));
        Armory.AMMO.values().forEach(r -> all.add(r.get()));
        Armory.PARTS.values().forEach(r -> all.add(r.get()));
        int rows = Math.max(1, (height - 62) / 22), per = rows * 2, pages = (all.size() + per - 1) / per;
        page = Math.floorMod(page, pages);
        for (int i = 0; i < per && page * per + i < all.size(); i++) {
            Item item = all.get(page * per + i);
            String id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item).getPath();
            String label = item instanceof GunItem g ? g.type.label : item.getName(new ItemStack(item)).getString();
            button(label + " (" + BenchLogic.cost(item) + " Fe)", 10 + (i / rows) * 164, 30 + (i % rows) * 22, 160, true,
                    () -> send(2, "", id, 0));
        }
        button("< Prev", 10, height - 26, 80, true, () -> { page--; rebuildWidgets(); });
        button("Next >", 94, height - 26, 80, true, () -> { page++; rebuildWidgets(); });
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        if (tab.equals("Craft")) return;
        ItemStack s = gun();
        if (!(s.getItem() instanceof GunItem gun)) {
            g.drawString(font, "Hold a gun in your main hand to customise it.", 10, 40, 0xFFFFFF);
            return;
        }
        int cx = width - Math.max(70, width / 4);
        g.pose().pushPose();
        g.pose().translate(cx, height / 2f, 0);
        g.pose().scale(6, 6, 6);
        g.renderItem(s, -8, -8);
        g.pose().popPose();
        g.drawCenteredString(font, gun.type.label + "  (mag " + gun.capacity(s) + ")", cx, height / 2 + 56, 0xFFFFFF);
        if (tab.equals("Skins")) g.fill(198, 150, 218, 236, 0xFF000000 | custom());
    }

    /** Refresh greyed-out buttons after inventory changes. */
    private int lastCount;

    @Override
    public void tick() {
        int n = 0;
        for (var r : Armory.PARTS.values()) n = n * 31 + minecraft.player.getInventory().countItem(r.get());
        if (n != lastCount) {
            lastCount = n;
            if (!tab.equals("Skins")) rebuildWidgets();
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
