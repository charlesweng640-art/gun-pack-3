package com.example.armory;

import java.util.Locale;

/** Attachments and charms. Each one occupies one slot on a gun. */
public enum Part {
    RED_DOT(Slot.SIGHT, "Red Dot Sight"), HOLO(Slot.SIGHT, "Holographic Sight"),
    ACOG(Slot.SIGHT, "ACOG 4x Scope"), SNIPER_SCOPE(Slot.SIGHT, "8x Sniper Scope"),
    SUPPRESSOR(Slot.MUZZLE, "Suppressor"), COMPENSATOR(Slot.MUZZLE, "Compensator"),
    MUZZLE_BRAKE(Slot.MUZZLE, "Muzzle Brake"),
    VERTICAL_GRIP(Slot.GRIP, "Vertical Grip"), ANGLED_GRIP(Slot.GRIP, "Angled Grip"),
    EXTENDED_MAG(Slot.MAGAZINE, "Extended Magazine"), DRUM_MAG(Slot.MAGAZINE, "Drum Magazine"),
    TACTICAL_STOCK(Slot.STOCK, "Tactical Stock"), PADDED_STOCK(Slot.STOCK, "Padded Stock"),
    RED_LASER(Slot.LASER, "Red Laser"), GREEN_LASER(Slot.LASER, "Green Laser"),
    CHARM_DICE(Slot.CHARM, "Lucky Dice Charm"), CHARM_SKULL(Slot.CHARM, "Skull Charm"),
    CHARM_HEART(Slot.CHARM, "Heart Charm"), CHARM_STAR(Slot.CHARM, "Gold Star Charm"),
    CHARM_CREEPER(Slot.CHARM, "Creeper Charm"), CHARM_TAG(Slot.CHARM, "Dog Tag Charm");

    public enum Slot { SIGHT, MUZZLE, GRIP, MAGAZINE, STOCK, LASER, CHARM }

    public final Slot slot;
    public final String label;

    Part(Slot slot, String label) { this.slot = slot; this.label = label; }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Part byId(String id) {
        for (Part p : values()) if (p.id().equals(id)) return p;
        return null;
    }

    public boolean fits(GunType g) {
        GunType.Cat c = g.cat;
        boolean pistol = c == GunType.Cat.PISTOL;
        boolean revolver = pistol && g.magShape == 0;
        return switch (slot) {
            case CHARM, LASER -> true;
            case SIGHT -> !pistol || this == RED_DOT || this == HOLO;
            case MUZZLE -> !revolver && (c != GunType.Cat.SHOTGUN || this == SUPPRESSOR);
            case GRIP -> !pistol && c != GunType.Cat.SNIPER;
            case MAGAZINE -> g.magShape != 0 && c != GunType.Cat.LMG
                    && (this == EXTENDED_MAG || c == GunType.Cat.SMG || c == GunType.Cat.RIFLE);
            case STOCK -> !pistol && !g.bullpup;
        };
    }
}
