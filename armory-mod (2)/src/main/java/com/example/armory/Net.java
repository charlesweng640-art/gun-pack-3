package com.example.armory;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class Net {
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Armory.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    /** action: 0 shoot (arg = aiming), 1 reload, 2 fire mode */
    public record Action(int action, boolean aiming) {}

    /** Gun bench request. action: 0 set part, 1 set skin, 2 craft */
    public record Bench(BlockPos pos, int action, String slot, String value, int color) {}

    static void register() {
        CHANNEL.registerMessage(0, Action.class,
                (m, b) -> { b.writeVarInt(m.action); b.writeBoolean(m.aiming); },
                b -> new Action(b.readVarInt(), b.readBoolean()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer p = ctx.get().getSender();
                        if (p == null || !(p.getMainHandItem().getItem() instanceof GunItem gun)) return;
                        if (m.action == 0) Shooting.fire(p, m.aiming);
                        else if (m.action == 1) gun.startReload(p, p.getMainHandItem());
                        else {
                            var tag = p.getMainHandItem().getOrCreateTag();
                            tag.putInt("mode", (tag.getInt("mode") + 1) % gun.type.modes.length());
                        }
                    });
                    ctx.get().setPacketHandled(true);
                });
        CHANNEL.registerMessage(1, Bench.class,
                (m, b) -> {
                    b.writeBlockPos(m.pos); b.writeVarInt(m.action); b.writeUtf(m.slot);
                    b.writeUtf(m.value); b.writeInt(m.color);
                },
                b -> new Bench(b.readBlockPos(), b.readVarInt(), b.readUtf(32), b.readUtf(32), b.readInt()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> BenchLogic.handle(ctx.get().getSender(), m));
                    ctx.get().setPacketHandled(true);
                });
    }
}
