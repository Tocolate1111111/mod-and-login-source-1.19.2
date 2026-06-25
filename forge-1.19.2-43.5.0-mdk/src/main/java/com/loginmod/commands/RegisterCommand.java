package com.loginmod.commands;

import com.loginmod.data.PlayerDataManager;
import com.loginmod.events.LoginEventHandler;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class RegisterCommand {

    private static final int MIN_PASSWORD_LENGTH = 6;

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("register")
                .then(Commands.argument("matkhau", StringArgumentType.word())
                    .then(Commands.argument("xacnhan", StringArgumentType.word())
                        .executes(ctx -> {
                            String password = StringArgumentType.getString(ctx, "matkhau");
                            String confirm  = StringArgumentType.getString(ctx, "xacnhan");
                            CommandSourceStack source = ctx.getSource();

                            if (!(source.getEntity() instanceof ServerPlayer player)) {
                                source.sendFailure(Component.literal("§cChỉ người chơi mới dùng được lệnh này."));
                                return 0;
                            }

                            String name = player.getGameProfile().getName();

                            if (PlayerDataManager.isRegistered(name)) {
                                player.sendSystemMessage(Component.literal(
                                    "§c§l[!] §cTài khoản §f" + name + " §cđã tồn tại!\n" +
                                    "§7Dùng §a/login <mật_khẩu> §7để đăng nhập."
                                ));
                                return 0;
                            }

                            if (password.length() < MIN_PASSWORD_LENGTH) {
                                player.sendSystemMessage(Component.literal(
                                    "§c§l[!] §cMật khẩu quá ngắn!\n" +
                                    "§7Mật khẩu phải có ít nhất §f" + MIN_PASSWORD_LENGTH + " ký tự§7."
                                ));
                                return 0;
                            }

                            if (!password.equals(confirm)) {
                                player.sendSystemMessage(Component.literal(
                                    "§c§l[✗] §cMật khẩu xác nhận không khớp!\n" +
                                    "§7Vui lòng nhập lại: §a/register <mật_khẩu> <xác_nhận>"
                                ));
                                return 0;
                            }

                            // Đăng ký thành công → gỡ hiệu ứng khóa
                            PlayerDataManager.register(name, password);
                            PlayerDataManager.setAuthenticated(player.getUUID());
                            LoginEventHandler.removeLockEffects(player);

                            player.sendSystemMessage(Component.literal(
                                "§a§l[✔] §aĐăng ký tài khoản thành công!\n" +
                                "§7Xin chào §f§l" + name + "§7! Bạn đã tự động đăng nhập.\n" +
                                "§7Chúc bạn chơi game vui vẻ! §e✦"
                            ));
                            return 1;
                        })
                    )
                )
        );
    }
}
