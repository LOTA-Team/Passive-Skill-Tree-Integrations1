package com.lota.passiveskilltreeintegrations.network;

import com.lota.passiveskilltreeintegrations.PassiveSkillTreeIntegrationsMod;
import com.lota.passiveskilltreeintegrations.capability.PlayerGuideBindings;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BindSkillGuideMessage {
    private final ResourceLocation skillId;
    private final boolean bind;

    public BindSkillGuideMessage(ResourceLocation skillId, boolean bind) {
        this.skillId = skillId;
        this.bind = bind;
    }

    public static BindSkillGuideMessage decode(FriendlyByteBuf buffer) {
        ResourceLocation skillId = buffer.readResourceLocation();
        boolean bind = buffer.readBoolean();
        return new BindSkillGuideMessage(skillId, bind);
    }

    public static void encode(BindSkillGuideMessage message, FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(message.skillId);
        buffer.writeBoolean(message.bind);
    }

    public static void handle(BindSkillGuideMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;

            player.getCapability(PlayerGuideBindings.CAPABILITY).ifPresent(bindings -> {
                if (message.bind) {
                    ItemStack heldItem = player.getMainHandItem();
                    if (heldItem.isEmpty()) {
                        player.displayClientMessage(
                                net.minecraft.network.chat.Component.translatable("message.passive_skill_tree_integrations.bind.no_item"),
                                true
                        );
                        return;
                    }
                    if (!heldItem.hasTag()) {
                        player.displayClientMessage(
                                net.minecraft.network.chat.Component.translatable("message.passive_skill_tree_integrations.bind.no_tag"),
                                true
                        );
                        return;
                    }
                    bindings.setGuide(message.skillId, heldItem.copy());
                    player.displayClientMessage(
                            net.minecraft.network.chat.Component.translatable("message.passive_skill_tree_integrations.bind.success"),
                            true
                    );
                } else {
                    bindings.setGuide(message.skillId, ItemStack.EMPTY);
                    player.displayClientMessage(
                            net.minecraft.network.chat.Component.translatable("message.passive_skill_tree_integrations.bind.removed"),
                            true
                    );
                }
            });
        });
        context.setPacketHandled(true);
    }
}