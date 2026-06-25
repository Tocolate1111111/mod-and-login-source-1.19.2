package com.loginmod;

import com.loginmod.data.PlayerDataManager;
import com.loginmod.events.LoginEventHandler;
import com.loginmod.commands.LoginCommand;
import com.loginmod.commands.RegisterCommand;
import com.loginmod.commands.CleanTrashCommand;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(LoginMod.MOD_ID)
public class LoginMod {

    public static final String MOD_ID = "tocologin";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public LoginMod() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new LoginEventHandler());
    }

    private void setup(final FMLCommonSetupEvent event) {
        PlayerDataManager.init();
        LOGGER.info("[TocoloGin] Mod đã khởi động - Server only mode.");
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        LoginCommand.register(event.getDispatcher());
        RegisterCommand.register(event.getDispatcher());
        CleanTrashCommand.register(event.getDispatcher());
    }
}
