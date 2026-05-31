package com.forgeaimsync;

import com.forgeaimsync.helper.AimSyncHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
public class ClientProxy {
    
    public static void register() {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(ClientProxy.class);
    }
    
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            Player player = event.player;
            if (AimSyncHelper.shouldSyncBodyYaw(player)) {
                float headYaw = player.getYRot();
                player.yBodyRotO = headYaw;
                player.yBodyRot = headYaw;
            }
        }
    }
    
    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        if (AimSyncHelper.shouldSyncBodyYaw(player)) {
            float headYaw = player.getYRot();
            player.yBodyRotO = headYaw;
            player.yBodyRot = headYaw;
        }
    }
}
