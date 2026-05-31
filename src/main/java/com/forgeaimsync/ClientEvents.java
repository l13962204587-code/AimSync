package com.forgeaimsync;

import com.forgeaimsync.helper.AimSyncHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientEvents {
    
    private static final Map<Integer, Float> lastWrappedYaw = new ConcurrentHashMap<>();
    private static final Map<Integer, Float> continuousYaw = new ConcurrentHashMap<>();
    private static final Map<Integer, Float> remoteSmoothYaw = new ConcurrentHashMap<>();
    private static final float DEG_TO_RAD = 0.017453292F;
    private static final float REMOTE_LERP_FACTOR = 0.15F;
    
    public static void register() {
        MinecraftForge.EVENT_BUS.register(ClientEvents.class);
    }
    
    private static float getContinuousYaw(Player player) {
        int id = player.getId();
        float wrapped = player.getYRot();
        Float last = lastWrappedYaw.get(id);
        float cont = continuousYaw.getOrDefault(id, wrapped);
        
        if (last == null) {
            cont = wrapped;
        } else {
            float delta = wrapped - last;
            if (delta > 180) delta -= 360;
            if (delta < -180) delta += 360;
            cont += delta;
        }
        
        lastWrappedYaw.put(id, wrapped);
        continuousYaw.put(id, cont);
        return cont;
    }
    
    private static float getRemoteSmoothYaw(Player player) {
        int id = player.getId();
        float target = player.getYRot();
        float last = remoteSmoothYaw.getOrDefault(id, target);
        
        float delta = target - last;
        if (delta > 180) delta -= 360;
        if (delta < -180) delta += 360;
        
        float smoothed = last + delta * REMOTE_LERP_FACTOR;
        remoteSmoothYaw.put(id, smoothed);
        return smoothed;
    }
    
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        
        for (Player player : mc.level.players()) {
            if (!AimSyncHelper.shouldSyncBodyYaw(player)) continue;
            
            float yaw = player.getYRot();
            player.yBodyRot = yaw;
            player.yBodyRotO = yaw;
            player.yHeadRot = yaw;
            player.yHeadRotO = yaw;
        }
    }
    
    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!AimSyncHelper.shouldSyncBodyYaw(player)) return;
        
        Minecraft mc = Minecraft.getInstance();
        boolean isLocal = (player == mc.player);
        
        float yaw;
        if (isLocal) {
            yaw = getContinuousYaw(player);
        } else {
            yaw = getRemoteSmoothYaw(player);
        }
        
        float yawRad = yaw * DEG_TO_RAD;
        
        player.yBodyRot = yaw;
        player.yBodyRotO = yaw;
        player.yHeadRot = yaw;
        player.yHeadRotO = yaw;
        
        if (event.getRenderer().getModel() instanceof HumanoidModel<?> model) {
            model.body.yRot = yawRad;
            model.head.yRot = 0.0F;
        }
    }
}
