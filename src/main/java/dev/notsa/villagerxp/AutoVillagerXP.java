package dev.notsa.villagerxp.modules;

import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.GoalNear;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.Hand;

import java.util.Comparator;
import java.util.List;

public class AutoVillagerXP extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Integer> range = sgGeneral.add(new IntSetting.Builder()
        .name("search-range")
        .description("Max blocks to search for villagers.")
        .defaultValue(50)
        .min(10)
        .sliderMax(200)
        .build()
    );

    private final Setting<Integer> maxTrades = sgGeneral.add(new IntSetting.Builder()
        .name("max-trades")
        .description("Trades per villager before moving on.")
        .defaultValue(10)
        .min(1)
        .sliderMax(50)
        .build()
    );

    private VillagerEntity target;
    private int tradeCount;
    private boolean hasOpenedGui;

    public AutoVillagerXP() {
        super(Categories.Misc, "auto-villager-xp", "Uses Baritone to find villagers and open trades for XP (trade clicking is placeholder).");
    }

    @Override
    public void onActivate() {
        target = null;
        tradeCount = 0;
        hasOpenedGui = false;
    }

    @Override
    public void onDeactivate() {
        if (mc.player != null) {
            BaritoneAPI.getProvider().getPrimaryBaritone().getCommandManager().execute("stop");
        }
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) return;

        // Reset target if invalid
        if (target == null || !target.isAlive() || mc.player.squaredDistanceTo(target) > range.get() * range.get() + 10) {
            hasOpenedGui = false;
            tradeCount = 0;

            List<VillagerEntity> villagers = mc.world.getEntitiesByClass(
                VillagerEntity.class,
                mc.player.getBoundingBox().expand(range.get()),
                v -> v.isAlive() && !v.hasCustomer()
            );

            target = villagers.stream()
                .min(Comparator.comparingDouble(v -> mc.player.squaredDistanceTo(v)))
                .orElse(null);

            if (target == null) {
                error("No usable villagers found.");
                toggle();
                return;
            }

            info("Targeting villager at " + target.getBlockPos());
            BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess()
                .setGoalAndPath(new GoalNear(target.getBlockPos(), 3));  // 3 = close enough
        }

        // When close enough
        if (target != null && mc.player.squaredDistanceTo(target) <= 9) {  // ~3 blocks
            BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();

            if (!hasOpenedGui) {
                mc.getNetworkHandler().sendPacket(
                    PlayerInteractEntityC2SPacket.interact(target, mc.player.isSneaking(), Hand.MAIN_HAND)
                );
                hasOpenedGui = true;
                info("Opened trade GUI with villager.");
            } else if (tradeCount < maxTrades.get()) {
                // === TRADE AUTOMATION PLACEHOLDER ===
                // Full auto requires:
                // - Check if mc.currentScreen is MerchantScreen
                // - Use mc.interactionManager.clickSlot(...) on specific slots
                // - Or send SelectMerchantTradeC2SPacket + Confirm packets
                // For now: just count up (extend later)
                info("Simulating trade #" + (tradeCount + 1) + " (add real click logic here)");
                tradeCount++;
            } else {
                info("Done with this villager. Searching next...");
                target = null;
            }
        }
    }
}
