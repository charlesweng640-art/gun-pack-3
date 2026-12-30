package com.example.armory;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;

public class BenchLogic {
    public static final String[] SKINS = {"factory", "black", "fde", "olive", "arctic", "crimson", "gold", "navy", "pink", "custom"};

    static void handle(ServerPlayer p, Net.Bench m) {
        if (p == null || !p.level().isLoaded(m.pos()) || !p.level().getBlockState(m.pos()).is(Armory.BENCH.get())
                || p.distanceToSqr(m.pos().getCenter()) > 64) return;
        if (m.action() == 2) {
            craft(p, m.value());
            return;
        }
        ItemStack s = p.getMainHandItem();
        if (!(s.getItem() instanceof GunItem gun)) return;
        if (m.action() == 1) {
            s.getOrCreateTag().putString("skin", m.value());
            s.getTag().putInt("color", m.color() & 0xFFFFFF);
            return;
        }
        Part.Slot slot;
        try {
            slot = Part.Slot.valueOf(m.slot());
        } catch (IllegalArgumentException e) {
            return;
        }
        Part next = Part.byId(m.value()); // null = remove
        Part old = GunItem.part(s, slot);
        if (next == old || (next != null && (next.slot != slot || !next.fits(gun.type)))) return;
        boolean creative = p.getAbilities().instabuild;
        if (next != null && !creative && !consume(p, Armory.PARTS.get(next.id()).get(), 1)) return;
        if (old != null && !creative) give(p, new ItemStack(Armory.PARTS.get(old.id()).get()));
        if (next == null) s.getOrCreateTag().remove(slot.name());
        else s.getOrCreateTag().putString(slot.name(), next.id());
        // Shrinking the magazine hands the extra rounds back
        int extra = GunItem.ammo(s) - gun.capacity(s);
        if (extra > 0) {
            s.getTag().putInt("ammo", gun.capacity(s));
            give(p, new ItemStack(Armory.AMMO.get(gun.type.ammo).get(), extra));
        }
    }

    /** Iron ingot cost of a craftable item, or 0 if the bench cannot make it. */
    public static int cost(Item item) {
        if (item instanceof GunItem g) return switch (g.type.cat) {
            case PISTOL -> 5;
            case SMG -> 9;
            case RIFLE, SHOTGUN -> 12;
            case MARKSMAN -> 15;
            case SNIPER, LMG -> 20;
        };
        if (Armory.AMMO.values().stream().anyMatch(a -> a.get() == item)) return 1;
        if (Armory.PARTS.values().stream().anyMatch(a -> a.get() == item)) return 2;
        return 0;
    }

    private static void craft(ServerPlayer p, String id) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(Armory.ID, id));
        if (item == null) return;
        int cost = cost(item);
        if (cost == 0) return;
        if (!p.getAbilities().instabuild && !consume(p, Items.IRON_INGOT, cost)) return;
        boolean isAmmo = id.startsWith("ammo_");
        give(p, new ItemStack(item, isAmmo ? 30 : 1));
    }

    private static void give(ServerPlayer p, ItemStack s) {
        if (!p.getInventory().add(s)) p.drop(s, false);
    }

    private static boolean consume(ServerPlayer p, Item item, int n) {
        var inv = p.getInventory();
        if (inv.countItem(item) < n) return false;
        for (int i = 0; n > 0 && i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (!st.is(item)) continue;
            int take = Math.min(n, st.getCount());
            st.shrink(take);
            n -= take;
        }
        return true;
    }
}
