package com.lota.passiveskilltreeintegrations.event;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.lota.passiveskilltreeintegrations.init.EFSTEventListeners;
import daripher.skilltree.client.widget.editor.SkillTreeEditor;
import daripher.skilltree.data.serializers.SerializationHelper;
import daripher.skilltree.network.NetworkHelper;
import daripher.skilltree.skill.bonus.EventListenerBonus;
import daripher.skilltree.skill.bonus.SkillBonus;
import daripher.skilltree.skill.bonus.event.SkillEventListener;
import daripher.skilltree.skill.bonus.predicate.living.LivingEntityPredicate;
import daripher.skilltree.skill.bonus.predicate.living.NoneLivingEntityPredicate;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nonnull;
import java.util.Objects;
import java.util.function.Consumer;

public class EpicCriticalRollEventListener implements SkillEventListener {
    private LivingEntityPredicate playerCondition = NoneLivingEntityPredicate.INSTANCE;
    private LivingEntityPredicate enemyCondition = NoneLivingEntityPredicate.INSTANCE;

    public void onEvent(@Nonnull Player player, @Nonnull EventListenerBonus<?> skill) {
        // This listener is evaluated in LotaCritEventHandler during Epic Fight critical roll.
    }

    public boolean shouldGuaranteeCritical(@Nonnull Player player, @Nonnull LivingEntity enemy) {
        return playerCondition.test(player) && enemyCondition.test(enemy);
    }

    @Override
    public MutableComponent getTooltip(Component bonusTooltip) {
        MutableComponent eventTooltip = Component.translatable(getDescriptionId(), bonusTooltip);
        eventTooltip = playerCondition.getTooltip(eventTooltip, SkillBonus.Target.PLAYER);
        eventTooltip = enemyCondition.getTooltip(eventTooltip, SkillBonus.Target.ENEMY);
        return eventTooltip;
    }

    @Override
    public SkillEventListener.Serializer getSerializer() {
        return EFSTEventListeners.EPIC_CRITICAL_ROLL.get();
    }

    @Override
    public void addEditorWidgets(SkillTreeEditor editor, Consumer<SkillEventListener> consumer) {
        editor.addLabel(0, 0, "Player Condition", ChatFormatting.GREEN);
        editor.increaseHeight(19);
        editor
                .addSelectionMenu(0, 0, 200, playerCondition)
                .setResponder(condition -> selectPlayerCondition(editor, consumer, condition))
                .setMenuInitFunc(() -> addPlayerConditionWidgets(editor, consumer));
        editor.increaseHeight(19);
        editor.addLabel(0, 0, "Target Condition", ChatFormatting.GREEN);
        editor.increaseHeight(19);
        editor
                .addSelectionMenu(0, 0, 200, enemyCondition)
                .setResponder(condition -> selectEnemyCondition(editor, consumer, condition))
                .setMenuInitFunc(() -> addEnemyConditionWidgets(editor, consumer));
        editor.increaseHeight(29);
    }

    @Override
    public SkillBonus.Target getTarget() {
        return SkillBonus.Target.PLAYER;
    }

    public void setPlayerCondition(LivingEntityPredicate playerCondition) {
        this.playerCondition = playerCondition;
    }

    public void setEnemyCondition(LivingEntityPredicate enemyCondition) {
        this.enemyCondition = enemyCondition;
    }

    private void addPlayerConditionWidgets(SkillTreeEditor editor, Consumer<SkillEventListener> consumer) {
        playerCondition.addEditorWidgets(editor, condition -> {
            setPlayerCondition(condition);
            consumer.accept(this);
        });
    }

    private void addEnemyConditionWidgets(SkillTreeEditor editor, Consumer<SkillEventListener> consumer) {
        enemyCondition.addEditorWidgets(editor, condition -> {
            setEnemyCondition(condition);
            consumer.accept(this);
        });
    }

    private void selectPlayerCondition(
            SkillTreeEditor editor,
            Consumer<SkillEventListener> consumer,
            LivingEntityPredicate condition
    ) {
        setPlayerCondition(condition);
        consumer.accept(this);
        editor.rebuildWidgets();
    }

    private void selectEnemyCondition(
            SkillTreeEditor editor,
            Consumer<SkillEventListener> consumer,
            LivingEntityPredicate condition
    ) {
        setEnemyCondition(condition);
        consumer.accept(this);
        editor.rebuildWidgets();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        EpicCriticalRollEventListener listener = (EpicCriticalRollEventListener) object;
        return Objects.equals(playerCondition, listener.playerCondition)
                && Objects.equals(enemyCondition, listener.enemyCondition);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerCondition, enemyCondition);
    }

    public static class Serializer implements SkillEventListener.Serializer {
        @Override
        public SkillEventListener deserialize(JsonObject json) throws JsonParseException {
            EpicCriticalRollEventListener listener = new EpicCriticalRollEventListener();
            listener.setPlayerCondition(SerializationHelper.deserializeLivingCondition(json, "player_condition"));
            listener.setEnemyCondition(SerializationHelper.deserializeLivingCondition(json, "enemy_condition"));
            return listener;
        }

        @Override
        public void serialize(JsonObject json, SkillEventListener listener) {
            if (!(listener instanceof EpicCriticalRollEventListener criticalRollListener)) {
                throw new IllegalArgumentException();
            }
            SerializationHelper.serializeLivingCondition(json, criticalRollListener.playerCondition, "player_condition");
            SerializationHelper.serializeLivingCondition(json, criticalRollListener.enemyCondition, "enemy_condition");
        }

        @Override
        public SkillEventListener deserialize(CompoundTag tag) {
            EpicCriticalRollEventListener listener = new EpicCriticalRollEventListener();
            listener.setPlayerCondition(SerializationHelper.deserializeLivingCondition(tag, "player_condition"));
            listener.setEnemyCondition(SerializationHelper.deserializeLivingCondition(tag, "enemy_condition"));
            return listener;
        }

        @Override
        public CompoundTag serialize(SkillEventListener listener) {
            if (!(listener instanceof EpicCriticalRollEventListener criticalRollListener)) {
                throw new IllegalArgumentException();
            }
            CompoundTag tag = new CompoundTag();
            SerializationHelper.serializeLivingCondition(tag, criticalRollListener.playerCondition, "player_condition");
            SerializationHelper.serializeLivingCondition(tag, criticalRollListener.enemyCondition, "enemy_condition");
            return tag;
        }

        @Override
        public SkillEventListener deserialize(FriendlyByteBuf buffer) {
            EpicCriticalRollEventListener listener = new EpicCriticalRollEventListener();
            listener.setPlayerCondition(NetworkHelper.readLivingCondition(buffer));
            listener.setEnemyCondition(NetworkHelper.readLivingCondition(buffer));
            return listener;
        }

        @Override
        public void serialize(FriendlyByteBuf buffer, SkillEventListener listener) {
            if (!(listener instanceof EpicCriticalRollEventListener criticalRollListener)) {
                throw new IllegalArgumentException();
            }
            NetworkHelper.writeLivingCondition(buffer, criticalRollListener.playerCondition);
            NetworkHelper.writeLivingCondition(buffer, criticalRollListener.enemyCondition);
        }

        @Override
        public SkillEventListener createDefaultInstance() {
            return new EpicCriticalRollEventListener();
        }
    }
}
