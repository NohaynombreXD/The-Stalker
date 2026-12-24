package com.taphmilanesa.thestalker.item;

import com.taphmilanesa.thestalker.event.StalkerSession;
import com.taphmilanesa.thestalker.util.StalkerUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * Ojo del Observador (Bedrock: thestalker:observer_eye).
 * Bajo techo → escena NO SALGAS / ventana.
 * Afuera → evento de distancia (~500 bloques de contador).
 */
public class ObserverEyeItem extends Item {
    public ObserverEyeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }

        if (StalkerSession.isBusy(serverPlayer.getUUID())) {
            serverPlayer.sendOverlayMessage(Component.literal("§7Ya hay un evento en marcha."));
            return InteractionResult.FAIL;
        }

        if (StalkerUtil.isIndoors(serverPlayer)) {
            StalkerSession.startKnockIntro(serverPlayer);
        } else {
            serverPlayer.sendOverlayMessage(Component.translatable("message.thestalker.outdoors_hint"));
            StalkerSession.startDistanceEvent(serverPlayer);
        }
        return InteractionResult.CONSUME;
    }
}
