package com.ghost.converter;

import com.ghost.api.dto.EquipmentDto;
import com.ghost.api.dto.PlayerData;
import com.ghost.api.dto.Vec2Dto;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;

import static com.ghost.converter.McDtoConverter.fromMc;

public final class PlayerDataConverter {
    private PlayerDataConverter() {
    }

    public static PlayerData fromPlayer(Player player) {
        byte skinParts = 0;
        for (PlayerModelPart part : PlayerModelPart.values()) {
            if (player.isModelPartShown(part)) {
                skinParts |= (byte) part.getMask();
            }
        }

        // 装備情報の抽出
        EquipmentDto equipment = new EquipmentDto(
                fromMc(player.getItemBySlot(EquipmentSlot.MAINHAND)),
                fromMc(player.getItemBySlot(EquipmentSlot.OFFHAND)),
                fromMc(player.getItemBySlot(EquipmentSlot.HEAD)),
                fromMc(player.getItemBySlot(EquipmentSlot.CHEST)),
                fromMc(player.getItemBySlot(EquipmentSlot.LEGS)),
                fromMc(player.getItemBySlot(EquipmentSlot.FEET)));

        // クライアント側の LocalPlayer は死亡しても getPose() が DYING にならないことがあるため明示判定する
        boolean isDying = player.isDeadOrDying() || player.deathTime > 0;
        String poseName = isDying ? Pose.DYING.name() : player.getPose().toString();

        //? if >=26.3 {
        /*// 26.3 では経過 tick が SwingState に隠蔽されたため、進行度と総継続時間から復元する
        int swing_tick = 0;
        var currentSwing = player.getCurrentSwing();
        if (currentSwing != null && currentSwing.durationTicks() > 0) {
            swing_tick = Math.round(player.getSwingAnimation(1.0F) * currentSwing.durationTicks());
        }
        *///?} else {
        int swing_tick = player.swingTime;
        //?}

        return new PlayerData(
                fromMc(player.position()),
                new Vec2Dto(player.getXRot(), player.getYHeadRot()),
                player.getStringUUID(),
                player.getName().getString(),
                poseName,
                //? if >=1.21.11 {
                /*player.level().dimension().identifier().toString(),
                 *///?} elif >=1.20.1 {
                /*player.level().dimension().location().toString(),
                 *///?} else {
                player.level.dimension().location().toString(),
                //?}
                skinParts,
                fromMc(player.getMainArm()),
                isDying ? 0 : swing_tick,
                equipment,
                !isDying && player.isUsingItem(),
                fromMc(player.getUsedItemHand()));
    }
}