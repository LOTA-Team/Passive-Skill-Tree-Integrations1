package com.lota.passiveskilltreeintegrations.handler;

import com.lota.passiveskilltreeintegrations.PassiveSkillTreeIntegrationsMod;
import com.lota.passiveskilltreeintegrations.capability.PlayerGuideBindings;
import com.lota.passiveskilltreeintegrations.network.NetworkHandler;
import com.lota.passiveskilltreeintegrations.network.SyncPlayerBindingsMessage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.Map;

@Mod.EventBusSubscriber(modid = PassiveSkillTreeIntegrationsMod.MOD_ID)
public class GuideBindingEventHandler {

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(PlayerGuideBindings.class);
    }

    @SubscribeEvent
    public static void attachCapability(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(
                    new ResourceLocation(PassiveSkillTreeIntegrationsMod.MOD_ID, "guide_bindings"),
                    new PlayerGuideBindings.Provider()
            );
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        event.getOriginal().getCapability(PlayerGuideBindings.CAPABILITY).ifPresent(oldBindings -> {
            Map<ResourceLocation, ItemStack> allBindings = oldBindings.getAllBindings();
            event.getEntity().getCapability(PlayerGuideBindings.CAPABILITY).ifPresent(newBindings -> {
                newBindings.copyFrom(allBindings);
            });
        });
    }

    @SubscribeEvent
    public static void onPlayerChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        syncBindingsToClient(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        syncBindingsToClient(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerLogIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            syncBindingsToClient(serverPlayer);
        }
    }

    public static void syncBindingsToClient(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        serverPlayer.getCapability(PlayerGuideBindings.CAPABILITY).ifPresent(bindings -> {
            SyncPlayerBindingsMessage message = new SyncPlayerBindingsMessage(bindings.getAllBindings());
            NetworkHandler.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer), message);
        });
    }
}