package com.ghost.init;

import com.ghost.client.PlayerDataSender;
import com.ghost.client.ToastNotifications;
import com.ghost.config.GhostConfig;
import com.ghost.entity.GhostEntitySynchronizer;
import com.ghost.entity.GhostSkinCache;
import com.ghost.net.ConnectionResult.FailureReason;
import com.ghost.net.GhostSyncService;
import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;

//? if <=1.20.6 {
import net.minecraft.client.gui.screens.SkinCustomizationScreen;
//?} else {
/*import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
*///?}
import java.net.URI;
import java.util.concurrent.TimeUnit;

public class ClientEventHandler {
    private final PlayerDataSender playerDataSender;
    private final GhostEntitySynchronizer ghostEntitySynchronizer;
    private final GhostSyncService ghostSyncService;

    public ClientEventHandler(final GhostSyncService ghostSyncService,
                              final GhostEntitySynchronizer ghostEntitySynchronizer) {
        this.ghostEntitySynchronizer = ghostEntitySynchronizer;
        this.ghostSyncService = ghostSyncService;
        this.playerDataSender = new PlayerDataSender(this.ghostSyncService);
        // サーバー都合の切断時にも前回送信状態をリセットし、再接続直後の即時同期を保証する
        this.ghostSyncService.addDisconnectListener(this.playerDataSender::reset);
        // 通信確立後にサーバー停止等で予期せず切断された場合はトーストで通知する
        this.ghostSyncService.addUnexpectedDisconnectListener(() -> {
            Minecraft mc = Minecraft.getInstance();
            mc.execute(() -> {
                if (mc.level != null && mc.isLocalServer()) {
                    ToastNotifications.showUnexpectedDisconnectToast();
                }
            });
        });
    }

    public void registerEvents() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (client.isLocalServer()) {
                GhostConfig config = GhostConfig.getInstance();
                if (!config.isAutoConnect()) {
                    LogUtils.getLogger().info("Joined a single player world. Auto-connect is disabled in config.");
                    return;
                }
                LogUtils.getLogger().info("Joined a single player world. Auto-connecting to GhostServer...");
                final URI serverUri;
                try {
                    serverUri = config.toWebSocketUri();
                } catch (Exception ex) {
                    LogUtils.getLogger().error("Invalid server configuration for auto-connect.", ex);
                    client.execute(() -> ToastNotifications.showConnectionFailureToast(FailureReason.INVALID_URI));
                    return;
                }

                ghostSyncService.connectWithResultAsync(serverUri, config.getServerPassword(), 3, TimeUnit.SECONDS)
                        .whenComplete((result, error) -> client.execute(() -> {
                            if (error != null) {
                                LogUtils.getLogger().error("Failed to connect to GhostServer asynchronously", error);
                                ToastNotifications.showConnectionFailureToast(FailureReason.CONNECTION_ERROR);
                            } else if (result != null && result.connected()) {
                                ToastNotifications.showConnectionSuccessToast();
                            } else {
                                FailureReason reason = result != null
                                        ? result.failureReason()
                                        : FailureReason.CONNECTION_ERROR;
                                ToastNotifications.showConnectionFailureToast(reason);
                            }
                        }));
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ghostSyncService.disconnect();
            playerDataSender.reset();
            GhostSkinCache.clear();
        });

        //? if >=26.1 {
        /*// ゴースト状態の反映は tickEntities() の先頭で行い、1 tick の固定遅延を防ぐ
        ClientTickEvents.START_LEVEL_TICK.register(ghostEntitySynchronizer::onTick);
        // 自プレイヤーのデータ送信は当 tick の移動完了後に行う
        ClientTickEvents.END_LEVEL_TICK.register(playerDataSender::sendPlayerData);
        *///?} else {
        // ゴースト状態の反映は tickEntities() の先頭で行い、1 tick の固定遅延を防ぐ
        ClientTickEvents.START_WORLD_TICK.register(ghostEntitySynchronizer::onTick);
        // 自プレイヤーのデータ送信は当 tick の移動完了後に行う
        ClientTickEvents.END_WORLD_TICK.register(playerDataSender::sendPlayerData);
        //?}

        // スキンカスタマイズ画面が閉じられた時に即座にデータ送信
        ScreenEvents.AFTER_INIT.register(
                (client, screen, scaledWidth, scaledHeight) -> ScreenEvents.remove(screen).register(removedScreen -> {
                    if (removedScreen instanceof SkinCustomizationScreen) {
                        Minecraft mc = Minecraft.getInstance();
                        if (mc.player != null && mc.level != null) {
                            playerDataSender.sendPlayerData(mc.level);
                        }
                    }
                }));
    }
}
