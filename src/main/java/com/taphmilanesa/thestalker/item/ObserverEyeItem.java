package com.taphmilanesa.thestalker.item;

import com.taphmilanesa.thestalker.event.StalkerSession;
import com.taphmilanesa.thestalker.util.StalkerUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.success(stack);
        }

        if (StalkerSession.isBusy(serverPlayer.getUUID())) {
            serverPlayer.displayClientMessage(
                    Component.literal("§7Ya hay un evento en marcha."), true);
            return InteractionResultHolder.fail(stack);
        }

        if (StalkerUtil.isIndoors(serverPlayer)) {
            StalkerSession.startKnockIntro(serverPlayer);
        } else {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.thestalker.outdoors_hint"), true);
            StalkerSession.startDistanceEvent(serverPlayer);
        }
        return InteractionResultHolder.consume(stack);
    }
}
