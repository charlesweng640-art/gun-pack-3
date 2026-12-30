package com.example.armory;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import java.util.*;

@Mod(Armory.ID)
public class Armory {
    public static final String ID = "armory";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final RegistryObject<Block> BENCH = BLOCKS.register("gun_bench",
            () -> new GunBenchBlock(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.METAL)));
    public static final RegistryObject<Item> BENCH_ITEM = ITEMS.register("gun_bench",
            () -> new BlockItem(BENCH.get(), new Item.Properties()));

    public static final List<RegistryObject<Item>> GUNS = new ArrayList<>();
    public static final Map<String, RegistryObject<Item>> AMMO = new LinkedHashMap<>();
    public static final Map<String, RegistryObject<Item>> PARTS = new LinkedHashMap<>();
    public static final Map<String, RegistryObject<SoundEvent>> SOUND = new HashMap<>();

    static {
        for (GunType g : GunType.values())
            GUNS.add(ITEMS.register(g.id(), () -> new GunItem(g)));
        for (GunType g : GunType.values())
            AMMO.computeIfAbsent(g.ammo, a -> ITEMS.register(a, () -> new Item(new Item.Properties())));
        for (Part p : Part.values())
            PARTS.put(p.id(), ITEMS.register(p.id(), () -> new Item(new Item.Properties().stacksTo(16))));
        for (String s : new String[]{"pistol", "magnum", "smg", "rifle", "heavy", "sniper", "shotgun", "lmg",
                "suppressed", "empty", "reload"})
            SOUND.put(s, SOUNDS.register(s, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, s))));
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("guns", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.armory"))
            .icon(() -> new ItemStack(GUNS.get(GunType.AK47.ordinal()).get()))
            .displayItems((params, out) -> {
                out.accept(BENCH_ITEM.get());
                GUNS.forEach(g -> out.accept(g.get()));
                AMMO.values().forEach(a -> out.accept(new ItemStack(a.get())));
                PARTS.values().forEach(p -> out.accept(p.get()));
            }).build());

    public Armory() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        SOUNDS.register(bus);
        TABS.register(bus);
        Net.register();
    }
}
