package com.loginmod.commands;

import com.loginmod.manager.CleanTrashManager;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public class CleanTrashCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("donrac")
                // Yêu cầu quyền OP (level 2 trở lên)
                .requires(source -> source.hasPermission(2))

                .then(Commands.literal("on")
                    .executes(ctx -> {
                        CommandSourceStack source = ctx.getSource();
                        MinecraftServer server = source.getServer();

                        if (CleanTrashManager.isEnabled()) {
                            source.sendSuccess(Component.literal(
                                "§2§l[DọnRác] §aChức năng dọn rác đã được BẬT rồi!"
                            ), false);
                            return 0;
                        }

                        CleanTrashManager.setEnabled(true, server);
                        // Thông báo toàn server
                        server.getPlayerList().broadcastSystemMessage(Component.literal(
                            "\n§2§l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬\n" +
                            "§a§l       ♻ DỌN RÁC TỰ ĐỘNG: BẬT\n" +
                            "§7  Server sẽ tự dọn vật phẩm rơi\n" +
                            "§7  mỗi §a" + CleanTrashManager.INTERVAL_MINUTES + " phút §7một lần.\n" +
                            "§2§l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬\n"
                        ), false);
                        return 1;
                    })
                )

                .then(Commands.literal("off")
                    .executes(ctx -> {
                        CommandSourceStack source = ctx.getSource();
                        MinecraftServer server = source.getServer();

                        if (!CleanTrashManager.isEnabled()) {
                            source.sendSuccess(Component.literal(
                                "§2§l[DọnRác] §cChức năng dọn rác đã được TẮT rồi!"
                            ), false);
                            return 0;
                        }

                        CleanTrashManager.setEnabled(false, server);
                        server.getPlayerList().broadcastSystemMessage(Component.literal(
                            "\n§2§l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬\n" +
                            "§c§l       ✖ DỌN RÁC TỰ ĐỘNG: TẮT\n" +
                            "§7  Chế độ dọn rác đã bị tắt.\n" +
                            "§2§l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬\n"
                        ), false);
                        return 1;
                    })
                )

                // /donrac (không có tham số) → hiện trạng thái
                .executes(ctx -> {
                    String status = CleanTrashManager.isEnabled()
                        ? "§a§lBẬT §7(mỗi " + CleanTrashManager.INTERVAL_MINUTES + " phút)"
                        : "§c§lTẮT";
                    ctx.getSource().sendSuccess(Component.literal(
                        "§2§l[DọnRác] §fTrạng thái: " + status + "\n" +
                        "§7Dùng §a/donrac on §7hoặc §c/donrac off"
                    ), false);
                    return 1;
                })
        );
    }
}
