package com.loginmod.commands;

import com.loginmod.data.PlayerDataManager;
import com.loginmod.events.LoginEventHandler;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class LoginCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("login")
                .then(Commands.argument("matkhau", StringArgumentType.word())
                    .executes(ctx -> {
                        String password = StringArgumentType.getString(ctx, "matkhau");
                        CommandSourceStack source = ctx.getSource();

                        if (!(source.getEntity() instanceof ServerPlayer player)) {
                            source.sendFailure(Component.literal("§cChỉ người chơi mới dùng được lệnh này."));
                            return 0;
                        }

                        String name = player.getGameProfile().getName();

                        if (PlayerDataManager.isAuthenticated(player.getUUID())) {
                            player.sendSystemMessage(Component.literal("§e§l[!] §eBạn đã đăng nhập rồi!"));
                            return 1;
                        }

                        if (!PlayerDataManager.isRegistered(name)) {
                            player.sendSystemMessage(Component.literal(
                                "§c§l[!] §cBạn chưa có tài khoản!\n" +
                                "§7Dùng §a/register <mật_khẩu> <xác_nhận> §7để tạo tài khoản."
                            ));
                            return 0;
                        }

                        if (!PlayerDataManager.checkPassword(name, password)) {
                            player.sendSystemMessage(Component.literal(
                                "§c§l[✗] §cMật khẩu không đúng! Vui lòng thử lại."
                            ));
                            return 0;
                        }

                        // Đăng nhập thành công → gỡ hiệu ứng khóa
                        PlayerDataManager.setAuthenticated(player.getUUID());
                        LoginEventHandler.removeLockEffects(player);

                        player.sendSystemMessage(Component.literal(
                            "§a§l[✔] §aĐăng nhập thành công!\n" +
                            "§7Chào mừng trở lại, §f§l" + name + "§7! Chúc bạn chơi vui vẻ."
                        ));
                        return 1;
                    })
                )
        );
    }
}
