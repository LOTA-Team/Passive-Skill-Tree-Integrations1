package com.lota.passiveskilltreeintegrations.network;

import com.lota.passiveskilltreeintegrations.client.ClientGuideBindingsHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class SyncPlayerBindingsMessage {
    private final Map<ResourceLocation, ItemStack> bindings;

    public SyncPlayerBindingsMessage(Map<ResourceLocation, ItemStack> bindings) {
        this.bindings = new HashMap<>();
        bindings.forEach((id, stack) -> this.bindings.put(id, stack.copy()));
    }

    public static SyncPlayerBindingsMessage decode(FriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        Map<ResourceLocation, ItemStack> bindings = new HashMap<>();
        for (int i = 0; i < count; i++) {
            ResourceLocation skillId = buffer.readResourceLocation();
            bindings.put(skillId, buffer.readItem());
        }
        return new SyncPlayerBindingsMessage(bindings);
    }

    public static void encode(SyncPlayerBindingsMessage message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.bindings.size());
        message.bindings.forEach((skillId, stack) -> {
            buffer.writeResourceLocation(skillId);
            buffer.writeItem(stack);
        });
    }

    public static void handle(SyncPlayerBindingsMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> ClientGuideBindingsHandler.receiveBindings(message.bindings));
        context.setPacketHandled(true);
    }
}