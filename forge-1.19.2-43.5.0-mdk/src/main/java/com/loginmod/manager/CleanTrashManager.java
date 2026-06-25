package com.loginmod.manager;

import com.loginmod.LoginMod;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = LoginMod.MOD_ID)
public class CleanTrashManager {

    public static final int INTERVAL_MINUTES = 5; // Dọn mỗi 5 phút
    private static final int INTERVAL_TICKS  = INTERVAL_MINUTES * 60 * 20; // → số tick
    private static final int WARN_60_TICKS   = 60 * 20;  // Cảnh báo trước 60 giây
    private static final int WARN_30_TICKS   = 30 * 20;  // Cảnh báo trước 30 giây
    private static final int WARN_10_TICKS   = 10 * 20;  // Cảnh báo trước 10 giây

    private static boolean enabled = false;
    private static int tickCounter = 0;
    private static MinecraftServer serverRef = null;

    public static boolean isEnabled() { return enabled; }

    public static void setEnabled(boolean value, MinecraftServer server) {
        enabled = value;
        serverRef = server;
        if (value) {
            tickCounter = 0; // Reset bộ đếm khi bật
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!enabled || serverRef == null) return;

        tickCounter++;
        int remaining = INTERVAL_TICKS - tickCounter;

        // Cảnh báo 60 giây trước khi dọn
        if (remaining == WARN_60_TICKS) {
            broadcast("§e§l[♻ DỌN RÁC] §fSẽ dọn vật phẩm rơi sau §a60 giây§f!");
        }
        // Cảnh báo 30 giây
        else if (remaining == WARN_30_TICKS) {
            broadcast("§e§l[♻ DỌN RÁC] §fSẽ dọn vật phẩm rơi sau §a30 giây§f!");
        }
        // Cảnh báo 10 giây - đếm ngược
        else if (remaining <= WARN_10_TICKS && remaining > 0 && remaining % 20 == 0) {
            int secs = remaining / 20;
            broadcast("§c§l[♻ DỌN RÁC] §fDọn sau §c" + secs + " giây§f! Hãy nhặt đồ lên!");
        }

        // Đến giờ dọn rác!
        if (tickCounter >= INTERVAL_TICKS) {
            doClean();
            tickCounter = 0;
        }
    }

    private static void doClean() {
        if (serverRef == null) return;

        int totalRemoved = 0;

        for (ServerLevel level : serverRef.getAllLevels()) {
            List<ItemEntity> toRemove = new ArrayList<>();
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof ItemEntity) {
                    toRemove.add((ItemEntity) entity);
                }
            }
            for (ItemEntity item : toRemove) {
                item.discard();
            }
            totalRemoved += toRemove.size();
        }

        // Thông báo kết quả
        broadcast(
            "\n§2§l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬\n" +
            "§a§l    ♻ DỌN RÁC HOÀN TẤT!\n" +
            "§7  Đã xóa §a§l" + totalRemoved + " §7vật phẩm rơi\n" +
            "§7  khỏi tất cả các chiều.\n" +
            "§2§l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬\n"
        );

        LoginMod.LOGGER.info("[DọnRác] Đã xóa {} vật phẩm rơi.", totalRemoved);
    }

    private static void broadcast(String message) {
        if (serverRef == null) return;
        serverRef.getPlayerList().broadcastSystemMessage(
            Component.literal(message), false
        );
    }
}
