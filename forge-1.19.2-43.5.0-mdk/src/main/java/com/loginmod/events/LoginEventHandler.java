package com.loginmod.events;

import com.loginmod.data.PlayerDataManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LoginEventHandler {

    private static final Map<UUID, Vec3> joinPositions = new HashMap<>();

    // ======= MÀU SẮC CHỦ ĐẠO - XANH EMERALD =======
    // §a = Xanh lá tươi (Emerald)
    // §2 = Xanh lá đậm
    // §b = Xanh lam nhạt (nhấn)
    // §f = Trắng (nội dung)
    // §7 = Xám nhạt (phụ)
    // §8 = Xám đậm (viền)

    private static final String LINE  = "§2§l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬";
    private static final String SPACE = "\n";

    private static final String MSG_WELCOME_NEW =
        LINE + SPACE +
        "§a§l        ✦ CHÀO MỪNG BẠN ĐẾN! ✦" + SPACE +
        "§7     Server đang chờ bạn đăng ký" + SPACE + SPACE +
        "§a  ● §fTạo tài khoản:" + SPACE +
        "§2    /register §a<mật_khẩu> <xác_nhận>" + SPACE + SPACE +
        "§7  Mật khẩu tối thiểu §a6 ký tự" + SPACE +
        LINE;

    private static final String MSG_WELCOME_BACK =
        LINE + SPACE +
        "§a§l       ✦ CHÀO MỪNG TRỞ LẠI! ✦" + SPACE +
        "§7       Vui lòng xác nhận danh tính" + SPACE + SPACE +
        "§a  ● §fĐăng nhập:" + SPACE +
        "§2    /login §a<mật_khẩu>" + SPACE +
        LINE;

    private static final String MSG_BLOCKED =
        "§2§l[✖] §cBạn chưa đăng nhập!\n" +
        "§7     Dùng §a/login <mật_khẩu> §7để tiếp tục.";

    private static final String MSG_NO_DROP =
        "§2§l[✖] §cKhông thể vứt vật phẩm khi chưa đăng nhập!";

    private static final String MSG_NO_PICKUP =
        "§2§l[✖] §cKhông thể nhặt vật phẩm khi chưa đăng nhập!";

    private static final String ACTIONBAR_MSG =
        "§a⬛ §2§lĐĂNG NHẬP: §a/login <mật_khẩu>   " +
        "§7| §2§lĐĂNG KÝ: §a/register <pass> <pass>";

    // ======= PLAYER JOIN =======
    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        PlayerDataManager.removeAuthenticated(player.getUUID());
        joinPositions.put(player.getUUID(), player.position());
        applyBlindness(player);

        if (PlayerDataManager.isRegistered(player.getGameProfile().getName())) {
            player.sendSystemMessage(Component.literal(MSG_WELCOME_BACK));
        } else {
            player.sendSystemMessage(Component.literal(MSG_WELCOME_NEW));
        }
    }

    // ======= PLAYER RỜI =======
    @SubscribeEvent
    public void onPlayerLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        PlayerDataManager.removeAuthenticated(player.getUUID());
        joinPositions.remove(player.getUUID());
    }

    // ======= SERVER TICK =======
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
                applyBlindness(player);

                Vec3 lockPos = joinPositions.get(player.getUUID());
                if (lockPos != null) {
                    double dx = Math.abs(player.getX() - lockPos.x);
                    double dz = Math.abs(player.getZ() - lockPos.z);
                    if (dx > 0.5 || dz > 0.5) {
                        player.teleportTo(lockPos.x, lockPos.y, lockPos.z);
                    }
                    player.setDeltaMovement(0, 0, 0);
                }

                // ActionBar nhắc nhở mỗi 3 giây
                if (player.tickCount % 60 == 0) {
                    player.displayClientMessage(
                        Component.literal(ACTIONBAR_MSG), true
                    );
                }
            }
        }
    }

    private void applyBlindness(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(
            MobEffects.BLINDNESS, 60, 0, false, false, false
        ));
    }

    public static void removeLockEffects(ServerPlayer player) {
        player.removeEffect(MobEffects.BLINDNESS);
        joinPositions.remove(player.getUUID());
        player.displayClientMessage(Component.literal(""), true);
    }

    // ======= CHẶN NHẬN SÁT THƯƠNG =======
    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
            if (!(event.getSource() == DamageSource.OUT_OF_WORLD))
                event.setCanceled(true);
        }
    }

    // ======= CHẶN CHAT =======
    @SubscribeEvent
    public void onChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
            event.setCanceled(true);
            player.sendSystemMessage(Component.literal(MSG_BLOCKED));
        }
    }

    // ======= CHẶN VỨT VẬT PHẨM (Q) =======
    @SubscribeEvent
    public void onItemToss(ItemTossEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
            event.setCanceled(true);
            // Trả vật phẩm lại tay player
            player.getInventory().add(event.getEntity().getItem());
            player.sendSystemMessage(Component.literal(MSG_NO_DROP));
        }
    }

    // ======= CHẶN NHẶT VẬT PHẨM =======
    @SubscribeEvent
    public void onItemPickup(EntityItemPickupEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
            event.setCanceled(true);
            player.sendSystemMessage(Component.literal(MSG_NO_PICKUP));
        }
    }

    // ======= CHẶN TƯƠNG TÁC =======
    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) event.setCanceled(true);
    }

    // ======= CHẶN LỆNH =======
    @SubscribeEvent
    public void onCommand(CommandEvent event) {
        String input = event.getParseResults().getReader().getString().trim();
        if (input.startsWith("login") || input.startsWith("register")) return;

        if (event.getParseResults().getContext().getSource().getEntity() instanceof ServerPlayer player) {
            if (!PlayerDataManager.isAuthenticated(player.getUUID())) {
                event.setCanceled(true);
                player.sendSystemMessage(Component.literal(MSG_BLOCKED));
            }
        }
    }

    // ======= CHẶN CHẾT =======
    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!PlayerDataManager.isAuthenticated(player.getUUID())) event.setCanceled(true);
    }
}
