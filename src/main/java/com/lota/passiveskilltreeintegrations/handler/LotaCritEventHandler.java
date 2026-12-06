package com.lota.passiveskilltreeintegrations.handler;

import com.lota.passiveskilltreeintegrations.PassiveSkillTreeIntegrationsMod;
import com.lota.passiveskilltreeintegrations.event.EpicCriticalHitEventListener;
import com.lota.passiveskilltreeintegrations.event.EpicCriticalRollEventListener;
import daripher.skilltree.skill.bonus.EventListenerBonus;
import daripher.skilltree.skill.bonus.SkillBonus;
import daripher.skilltree.skill.bonus.SkillBonusHandler;
import daripher.skilltree.skill.bonus.player.CritChanceBonus;
import daripher.skilltree.skill.bonus.player.CritDamageBonus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class LotaCritEventHandler {
    private static final String LOTA_CRIT_ROLL_EVENT = "com.lota.lotacrit.api.event.CriticalHitRollEvent";
    private static final String LOTA_CRIT_TRIGGERED_EVENT = "com.lota.lotacrit.api.event.CriticalHitTriggeredEvent";

    @SubscribeEvent
    public void onLotaCritTriggered(Event event) {
        if (LOTA_CRIT_ROLL_EVENT.equals(event.getClass().getName())) {
            ServerPlayer player = extractPlayer(event);
            LivingEntity target = extractTarget(event);
            if (player == null || target == null) {
                return;
            }
            applyPstCritChanceBonuses(player, target, event);
            applyPstCritDamageBonuses(player, target, event);
            applyCriticalRollBonuses(player, target, event);
            return;
        }

        if (!LOTA_CRIT_TRIGGERED_EVENT.equals(event.getClass().getName())) {
            return;
        }

        ServerPlayer player = extractPlayer(event);
        LivingEntity target = extractTarget(event);
        if (player == null || target == null) {
            return;
        }

        applyCriticalHitBonuses(player, target);
    }

    private void applyCriticalRollBonuses(ServerPlayer player, LivingEntity target, Event event) {
        for (EventListenerBonus<?> bonus : SkillBonusHandler.getMergedSkillBonuses(player, EventListenerBonus.class)) {
            if (!(bonus.getEventListener() instanceof EpicCriticalRollEventListener listener)) {
                continue;
            }
            if (!listener.shouldGuaranteeCritical(player, target)) {
                continue;
            }
            setGuaranteedCritical(event, true);
            return;
        }
    }

    private void applyPstCritChanceBonuses(ServerPlayer player, LivingEntity target, Event event) {
        Object damageSourceValue = invokeMethod(event, "getDamageSource");
        if (!(damageSourceValue instanceof DamageSource damageSource)) {
            return;
        }

        float totalCritChanceFromPst = 0.0F;
        for (CritChanceBonus bonus : SkillBonusHandler.getMergedSkillBonuses(player, CritChanceBonus.class)) {
            float chanceBonus = bonus.getChanceBonus(damageSource, player, target);
            totalCritChanceFromPst += chanceBonus;
        }

        if (totalCritChanceFromPst <= 0.0F) {
            return;
        }

        if (totalCritChanceFromPst >= 1.0F) {
            setGuaranteedCritical(event, true);
        } else {
            addCriticalChance(event, totalCritChanceFromPst * 100.0D);
        }
    }

    private void applyPstCritDamageBonuses(ServerPlayer player, LivingEntity target, Event event) {
        Object damageSourceValue = invokeMethod(event, "getDamageSource");
        if (!(damageSourceValue instanceof DamageSource damageSource)) {
            return;
        }

        float totalCritDamageFromPst = 0.0F;
        for (CritDamageBonus bonus : SkillBonusHandler.getMergedSkillBonuses(player, CritDamageBonus.class)) {
            float damageBonus = bonus.getDamageBonus(damageSource, player, target);
            totalCritDamageFromPst += damageBonus;
        }

        if (totalCritDamageFromPst != 0.0F) {
            addCriticalDamagePercent(event, totalCritDamageFromPst * 100.0D);
        }
    }

    private void applyCriticalHitBonuses(ServerPlayer player, LivingEntity target) {
        for (EventListenerBonus<?> bonus : SkillBonusHandler.getMergedSkillBonuses(player, EventListenerBonus.class)) {
            if (!(bonus.getEventListener() instanceof EpicCriticalHitEventListener listener)) {
                continue;
            }

            SkillBonus<? extends EventListenerBonus<?>> copy = bonus.copy();
            listener.onEvent(player, target, (EventListenerBonus<?>) copy);
        }
    }

    private ServerPlayer extractPlayer(Event event) {
        Object value = invokeMethod(event, "getPlayer");
        return value instanceof ServerPlayer player ? player : null;
    }

    private LivingEntity extractTarget(Event event) {
        Object value = invokeMethod(event, "getTarget");
        return value instanceof LivingEntity target ? target : null;
    }

    private Object invokeMethod(Event event, String methodName) {
        try {
            return event.getClass().getMethod(methodName).invoke(event);
        } catch (ReflectiveOperationException exception) {
            PassiveSkillTreeIntegrationsMod.LOGGER.debug("Could not read {} from Epic Fight critical hit event", methodName, exception);
            return null;
        }
    }

    private void setGuaranteedCritical(Event event, boolean guaranteed) {
        try {
            event.getClass().getMethod("setGuaranteed", boolean.class).invoke(event, guaranteed);
        } catch (ReflectiveOperationException exception) {
            PassiveSkillTreeIntegrationsMod.LOGGER.debug("Could not set guaranteed critical flag", exception);
        }
    }

    private void addCriticalChance(Event event, double value) {
        try {
            event.getClass().getMethod("addCriticalChance", double.class).invoke(event, value);
        } catch (ReflectiveOperationException exception) {
            PassiveSkillTreeIntegrationsMod.LOGGER.debug("Could not add critical chance from PST bonus bridge", exception);
        }
    }

    private void addCriticalDamagePercent(Event event, double value) {
        try {
            event.getClass().getMethod("addCriticalDamagePercent", double.class).invoke(event, value);
        } catch (ReflectiveOperationException exception) {
            PassiveSkillTreeIntegrationsMod.LOGGER.debug("Could not add critical damage from PST bonus bridge", exception);
        }
    }
}
