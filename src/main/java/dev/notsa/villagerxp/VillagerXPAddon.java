package dev.notsa.villagerxp;  // ← match your new package

import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VillagerXPAddon extends MeteorAddon {
    public static final Logger LOG = LoggerFactory.getLogger(VillagerXPAddon.class);

    @Override
    public void onInitialize() {
        LOG.info("Initializing Villager XP Baritone Addon");
        Modules.get().add(new AutoVillagerXP());  // ← will add your module here
    }

    @Override
    public String getPackage() {
        return "dev.notsa.villagerxp";  // ← must match!
    }
}
