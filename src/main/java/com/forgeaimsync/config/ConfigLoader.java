package com.forgeaimsync.config;

import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ConfigLoader {
    
    private static final Path CONFIG_DIR = FMLPaths.CONFIGDIR.get().resolve("forgeaimsync");
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("items.txt");
    private static final Set<String> ITEM_IDS = new HashSet<>();
    private static boolean loaded = false;
    
    public static Set<String> getItemIds() {
        if (!loaded) {
            load();
        }
        return Collections.unmodifiableSet(ITEM_IDS);
    }
    
    private static void load() {
        loaded = true;
        try {
            if (Files.notExists(CONFIG_DIR)) {
                Files.createDirectories(CONFIG_DIR);
            }
            
            if (Files.notExists(CONFIG_FILE)) {
                List<String> defaultContent = new ArrayList<>();
                defaultContent.add("# ForgeAimSync - Compatible Items List");
                defaultContent.add("# One item ID per line, format: modid:item_name");
                defaultContent.add("# Lines starting with # are comments");
                defaultContent.add("#");
                defaultContent.add("# Spartan Weaponry throwing weapons (charge-based)");
                defaultContent.add("spartanweaponry:javelin");
                defaultContent.add("spartanweaponry:throwing_knife");
                defaultContent.add("spartanweaponry:tomahawk");
                defaultContent.add("spartanweaponry:boomerang");
                defaultContent.add("spartanweaponry:throwing_axe");
                defaultContent.add("#");
                defaultContent.add("# Spartan Weaponry ranged weapons (if applicable)");
                defaultContent.add("# spartanweaponry:longbow");
                defaultContent.add("# spartanweaponry:heavy_crossbow");
                Files.write(CONFIG_FILE, defaultContent);
                ITEM_IDS.addAll(List.of("javelin", "throwing_knife", "tomahawk", "boomerang", "throwing_axe"));
            } else {
                List<String> lines = Files.readAllLines(CONFIG_FILE);
                for (String line : lines) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) continue;
                    
                    String[] parts = line.split(":");
                    if (parts.length == 2) {
                        ITEM_IDS.add(parts[1].trim());
                    } else {
                        ITEM_IDS.add(line);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
