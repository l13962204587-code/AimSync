package com.forgeaimsync.helper;

import com.forgeaimsync.config.ConfigLoader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraftforge.registries.ForgeRegistries;

public class AimSyncHelper {
    
    public static boolean shouldSyncBodyYaw(Player player) {
        if (player == null) return false;
        
        ItemStack mainHand = player.getMainHandItem();
        if (shouldSyncForItem(mainHand, player)) return true;
        
        ItemStack offHand = player.getOffhandItem();
        if (shouldSyncForItem(offHand, player)) return true;
        
        return false;
    }
    
    private static boolean shouldSyncForItem(ItemStack stack, Player player) {
        if (stack.isEmpty()) return false;
        
        if (stack.getItem() instanceof TridentItem && player.isUsingItem()) {
            return true;
        }
        
        if (stack.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(stack)) {
            return true;
        }
        
        String itemName = ForgeRegistries.ITEMS.getKey(stack.getItem()).getPath();
        if (itemName != null && matchesConfigItem(itemName) && player.isUsingItem()) {
            return true;
        }
        
        return false;
    }
    
    private static boolean matchesConfigItem(String itemName) {
        for (String pattern : ConfigLoader.getItemIds()) {
            if (itemName.contains(pattern)) {
                return true;
            }
        }
        return false;
    }
}
