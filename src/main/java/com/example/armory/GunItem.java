package com.example.armory;

import com.example.armory.client.GunRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import java.util.List;
import java.util.function.Consumer;

public class GunItem extends Item {
    public final GunType type;

    public GunItem(GunType type) {
        super(new Item.Properties().stacksTo(1));
        this.type = type;
    }

    public static int ammo(ItemStack s) { return s.getOrCreateTag().getInt("ammo"); }

    public static Part part(ItemStack s, Part.Slot slot) {
        return s.hasTag() ? Part.byId(s.getTag().getString(slot.name())) : null;
    }

    public int capacity(ItemStack s) {
        Part m = part(s, Part.Slot.MAGAZINE);
        if (m == Part.EXTENDED_MAG) return type.mag * 3 / 2;
        if (m == Part.DRUM_MAG) return type.mag * 2;
        return type.mag;
    }

    public char mode(ItemStack s) {
        int i = s.hasTag() ? s.getTag().getInt("mode") : 0;
        return type.modes.charAt(Math.floorMod(i, type.modes.length()));
    }

    public void startReload(Player p, ItemStack s) {
        if (s.getOrCreateTag().contains("reloadEnd") || ammo(s) >= capacity(s)) return;
        if (!p.getAbilities().instabuild && countAmmo(p) == 0) return;
        s.getTag().putLong("reloadEnd", p.level().getGameTime() + type.reload);
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), Armory.SOUND.get("reload").get(),
                SoundSource.PLAYERS, 1f, 1f);
    }

    public int countAmmo(Player p) {
        Item a = Armory.AMMO.get(type.ammo).get();
        int n = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack st = p.getInventory().getItem(i);
            if (st.is(a)) n += st.getCount();
        }
        return n;
    }

    @Override
    public void inventoryTick(ItemStack s, Level level, Entity e, int slot, boolean selected) {
        if (level.isClientSide || !(e instanceof Player p) || !s.hasTag() || !s.getTag().contains("reloadEnd")) return;
        long left = s.getTag().getLong("reloadEnd") - level.getGameTime();
        if (!selected || left > type.reload) {
            s.getTag().remove("reloadEnd");
            return;
        }
        if (left > 0) return;
        s.getTag().remove("reloadEnd");
        int need = capacity(s) - ammo(s);
        int got = p.getAbilities().instabuild ? need : 0;
        Item a = Armory.AMMO.get(type.ammo).get();
        for (int i = 0; got < need && i < p.getInventory().getContainerSize(); i++) {
            ItemStack st = p.getInventory().getItem(i);
            if (!st.is(a)) continue;
            int take = Math.min(need - got, st.getCount());
            st.shrink(take);
            got += take;
        }
        s.getTag().putInt("ammo", ammo(s) + got);
    }

    @Override
    public void appendHoverText(ItemStack s, Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal(type.cat + "  |  " + type.ammo.substring(5) + "  |  " + type.rpm + " RPM")
                .withStyle(ChatFormatting.GRAY));
        tip.add(Component.literal("Damage " + type.damage + (type.pellets() > 1 ? " x8" : "")).withStyle(ChatFormatting.GRAY));
        for (Part.Slot slot : Part.Slot.values()) {
            Part p = part(s, slot);
            if (p != null) tip.add(Component.literal("+ " + p.label).withStyle(ChatFormatting.GOLD));
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean slotChanged) {
        return slotChanged || a.getItem() != b.getItem();
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) { return true; }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private GunRenderer renderer;

            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity holder, InteractionHand hand, ItemStack stack) {
                return HumanoidModel.ArmPose.CROSSBOW_HOLD; // both hands on the gun
            }

            @Override
            public GunRenderer getCustomRenderer() {
                if (renderer == null) renderer = new GunRenderer();
                return renderer;
            }
        });
    }
}
