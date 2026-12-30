package com.example.armory;

import java.util.Locale;

public enum GunType {
    GLOCK17("Glock 17", Cat.PISTOL, "ammo_9mm", 5f, 450, 17, 30, "S", 3, 0, 1, false, 0x151517, 0x151517, "pistol"),
    GLOCK18C("Glock 18C", Cat.PISTOL, "ammo_9mm", 4.5f, 1200, 19, 30, "SA", 3, 0, 1, false, 0x151517, 0x151517, "pistol"),
    BERETTA_M9("Beretta M9", Cat.PISTOL, "ammo_9mm", 5f, 420, 15, 32, "S", 4, 0, 1, false, 0x3A3A3D, 0x3A3A3D, "pistol"),
    M1911("Colt M1911", Cat.PISTOL, "ammo_45acp", 6.5f, 360, 7, 30, "S", 4, 0, 1, false, 0x3A3A3D, 0x7A4A24, "pistol"),
    SIG_P226("SIG Sauer P226", Cat.PISTOL, "ammo_9mm", 5.2f, 420, 15, 30, "S", 3, 0, 1, false, 0x2B2B2E, 0x151517, "pistol"),
    USP45("HK USP 45", Cat.PISTOL, "ammo_45acp", 6.5f, 360, 12, 32, "S", 4, 0, 1, false, 0x151517, 0x151517, "pistol"),
    FIVESEVEN("FN Five-seveN", Cat.PISTOL, "ammo_57", 5.5f, 420, 20, 30, "S", 4, 0, 1, false, 0x151517, 0xA08A64, "pistol"),
    DEAGLE("Desert Eagle", Cat.PISTOL, "ammo_50ae", 11f, 200, 7, 38, "S", 6, 0, 1, false, 0xB8BCC2, 0x151517, "magnum"),
    PYTHON("Colt Python", Cat.PISTOL, "ammo_357", 10f, 150, 6, 55, "S", 6, 0, 0, false, 0xB8BCC2, 0x7A4A24, "magnum"),
    SW629("S&W Model 629", Cat.PISTOL, "ammo_44", 11f, 140, 6, 58, "S", 6, 0, 0, false, 0xB8BCC2, 0x151517, "magnum"),
    MP5("HK MP5A3", Cat.SMG, "ammo_9mm", 5f, 800, 30, 45, "SBA", 5, 2, 2, false, 0x2B2B2E, 0x151517, "smg"),
    UZI("IMI Uzi", Cat.SMG, "ammo_9mm", 4.8f, 600, 32, 42, "SA", 3, 1, 1, false, 0x2B2B2E, 0x151517, "smg"),
    MP7("HK MP7A1", Cat.SMG, "ammo_46", 4.6f, 950, 40, 42, "SA", 4, 1, 1, false, 0x151517, 0x151517, "smg"),
    P90("FN P90", Cat.SMG, "ammo_57", 4.8f, 900, 50, 55, "SA", 4, 3, 0, true, 0x151517, 0x55603F, "smg"),
    UMP45("HK UMP45", Cat.SMG, "ammo_45acp", 6f, 600, 25, 45, "SBA", 5, 2, 1, false, 0x151517, 0x151517, "smg"),
    VECTOR("KRISS Vector", Cat.SMG, "ammo_45acp", 5.5f, 1100, 25, 42, "SBA", 4, 2, 1, false, 0x151517, 0xA08A64, "smg"),
    MAC10("MAC-10", Cat.SMG, "ammo_45acp", 5f, 1100, 30, 40, "SA", 2, 1, 1, false, 0x3A3A3D, 0x3A3A3D, "smg"),
    THOMPSON("Thompson M1A1", Cat.SMG, "ammo_45acp", 6.2f, 700, 30, 50, "SA", 7, 2, 1, false, 0x2B2B2E, 0x7A4A24, "smg"),
    AK47("AK-47", Cat.RIFLE, "ammo_762x39", 8.5f, 600, 30, 50, "SA", 10, 2, 2, false, 0x2B2B2E, 0x7A4A24, "heavy"),
    AKM("AKM", Cat.RIFLE, "ammo_762x39", 8.3f, 620, 30, 50, "SA", 10, 2, 2, false, 0x3A3A3D, 0x7A4A24, "heavy"),
    AK74("AK-74", Cat.RIFLE, "ammo_545", 7f, 650, 30, 48, "SA", 10, 2, 2, false, 0x2B2B2E, 0x7A4A24, "rifle"),
    M4A1("M4A1", Cat.RIFLE, "ammo_556", 7f, 800, 30, 44, "SA", 9, 2, 2, false, 0x151517, 0x151517, "rifle"),
    M16A4("M16A4", Cat.RIFLE, "ammo_556", 7.2f, 850, 30, 46, "SB", 13, 2, 2, false, 0x151517, 0x151517, "rifle"),
    HK416("HK416", Cat.RIFLE, "ammo_556", 7.2f, 850, 30, 46, "SA", 9, 2, 2, false, 0x151517, 0xA08A64, "rifle"),
    SCARL("FN SCAR-L", Cat.RIFLE, "ammo_556", 7.3f, 625, 30, 46, "SA", 9, 2, 2, false, 0xA08A64, 0xA08A64, "rifle"),
    SCARH("FN SCAR-H", Cat.RIFLE, "ammo_762x51", 10f, 550, 20, 50, "SA", 10, 2, 1, false, 0xA08A64, 0xA08A64, "heavy"),
    AUG("Steyr AUG A3", Cat.RIFLE, "ammo_556", 7.2f, 700, 30, 52, "SA", 10, 3, 2, true, 0x151517, 0x55603F, "rifle"),
    FAMAS("FAMAS F1", Cat.RIFLE, "ammo_556", 6.8f, 1000, 25, 52, "SBA", 9, 3, 1, true, 0x2B2B2E, 0x2B2B2E, "rifle"),
    G36C("HK G36C", Cat.RIFLE, "ammo_556", 6.8f, 750, 30, 46, "SBA", 6, 2, 2, false, 0x151517, 0x151517, "rifle"),
    SG552("SIG SG 552", Cat.RIFLE, "ammo_556", 6.8f, 700, 30, 46, "SBA", 6, 2, 2, false, 0x3A3A3D, 0x55603F, "rifle"),
    FAL("FN FAL", Cat.RIFLE, "ammo_762x51", 10f, 650, 20, 52, "SA", 12, 2, 1, false, 0x2B2B2E, 0x7A4A24, "heavy"),
    TAVOR("IWI Tavor X95", Cat.RIFLE, "ammo_556", 7f, 850, 30, 52, "SA", 8, 3, 2, true, 0xA08A64, 0x151517, "rifle"),
    MK14("Mk 14 EBR", Cat.MARKSMAN, "ammo_762x51", 12f, 450, 20, 55, "SA", 13, 2, 1, false, 0xA08A64, 0xA08A64, "heavy"),
    SKS("SKS", Cat.MARKSMAN, "ammo_762x39", 10f, 300, 10, 60, "S", 13, 2, 0, false, 0x2B2B2E, 0x7A4A24, "heavy"),
    SVD("Dragunov SVD", Cat.MARKSMAN, "ammo_762x54r", 15f, 250, 10, 58, "S", 15, 2, 1, false, 0x2B2B2E, 0x7A4A24, "heavy"),
    M110("M110 SASS", Cat.MARKSMAN, "ammo_762x51", 14f, 300, 20, 55, "S", 13, 2, 1, false, 0xA08A64, 0xA08A64, "heavy"),
    KAR98K("Karabiner 98k", Cat.SNIPER, "ammo_762x54r", 20f, 45, 5, 70, "S", 14, 2, 0, false, 0x2B2B2E, 0x7A4A24, "sniper"),
    REM700("Remington 700", Cat.SNIPER, "ammo_762x51", 21f, 50, 5, 68, "S", 14, 2, 0, false, 0x2B2B2E, 0x55603F, "sniper"),
    AWM("AI AWM", Cat.SNIPER, "ammo_338", 28f, 40, 5, 70, "S", 15, 2, 1, false, 0x55603F, 0x55603F, "sniper"),
    M82("Barrett M82A1", Cat.SNIPER, "ammo_50bmg", 36f, 90, 10, 80, "S", 17, 2, 1, false, 0x151517, 0x151517, "sniper"),
    M870("Remington 870", Cat.SHOTGUN, "ammo_12g", 3f, 70, 6, 65, "S", 11, 2, 0, false, 0x2B2B2E, 0x151517, "shotgun"),
    MOSSBERG("Mossberg 500", Cat.SHOTGUN, "ammo_12g", 3f, 75, 6, 65, "S", 11, 2, 0, false, 0x3A3A3D, 0x7A4A24, "shotgun"),
    M1014("Benelli M4", Cat.SHOTGUN, "ammo_12g", 2.8f, 200, 7, 68, "S", 11, 2, 0, false, 0x151517, 0x151517, "shotgun"),
    SPAS12("Franchi SPAS-12", Cat.SHOTGUN, "ammo_12g", 3f, 180, 8, 75, "S", 11, 1, 0, false, 0x151517, 0x151517, "shotgun"),
    AA12("AA-12", Cat.SHOTGUN, "ammo_12g", 2.4f, 300, 20, 60, "SA", 9, 2, 3, false, 0x151517, 0x151517, "shotgun"),
    SAIGA12("Saiga-12", Cat.SHOTGUN, "ammo_12g", 2.8f, 240, 8, 52, "S", 10, 2, 1, false, 0x2B2B2E, 0x151517, "shotgun"),
    M249("M249 SAW", Cat.LMG, "ammo_556", 7f, 850, 100, 120, "A", 12, 2, 3, false, 0x151517, 0x55603F, "lmg"),
    M240("M240B", Cat.LMG, "ammo_762x51", 10f, 650, 100, 140, "A", 15, 2, 3, false, 0x151517, 0x151517, "lmg"),
    PKM("PKM", Cat.LMG, "ammo_762x54r", 10.5f, 650, 100, 140, "A", 15, 2, 3, false, 0x2B2B2E, 0x7A4A24, "lmg"),
    RPK("RPK", Cat.LMG, "ammo_762x39", 8.6f, 600, 75, 70, "SA", 14, 2, 3, false, 0x2B2B2E, 0x7A4A24, "lmg");

    public enum Cat {
        PISTOL(0.035f, 0.006f, 2.2f, 48), SMG(0.045f, 0.008f, 1.3f, 64), RIFLE(0.035f, 0.003f, 1.6f, 128),
        MARKSMAN(0.04f, 0.0015f, 2.6f, 180), SNIPER(0.08f, 0.0005f, 5f, 256), SHOTGUN(0.09f, 0.055f, 4.5f, 40),
        LMG(0.06f, 0.006f, 1.5f, 128);
        public final float hipSpread, aimSpread, recoil;
        public final int range;
        Cat(float hip, float aim, float recoil, int range) {
            hipSpread = hip; aimSpread = aim; this.recoil = recoil; this.range = range;
        }
    }

    public final String label, ammo, modes, sound;
    public final Cat cat;
    public final float damage;
    public final int rpm, mag, reload, barrel, stock, magShape, body, furniture;
    public final boolean bullpup;

    GunType(String label, Cat cat, String ammo, float damage, int rpm, int mag, int reload, String modes,
            int barrel, int stock, int magShape, boolean bullpup, int body, int furniture, String sound) {
        this.label = label; this.cat = cat; this.ammo = ammo; this.damage = damage; this.rpm = rpm;
        this.mag = mag; this.reload = reload; this.modes = modes; this.barrel = barrel; this.stock = stock;
        this.magShape = magShape; this.bullpup = bullpup; this.body = body; this.furniture = furniture;
        this.sound = sound;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public int pellets() { return cat == Cat.SHOTGUN ? 8 : 1; }
}
