package com.forgeaimsync;

import com.forgeaimsync.helper.AimSyncHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod(ForgeAimSync.MOD_ID)
public class ForgeAimSync {
    public static final String MOD_ID = "forgeaimsync";
    
    public ForgeAimSync() {
        FMLClientSetupEvent.class.getClass(); // ensure client class loading
        MinecraftForge.EVENT_BUS.register(ClientEvents.class);
    }
}
