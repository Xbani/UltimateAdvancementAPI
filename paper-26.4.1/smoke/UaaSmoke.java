import com.fren_gor.ultimateAdvancementAPI.AdvancementTab;
import com.fren_gor.ultimateAdvancementAPI.UltimateAdvancementAPI;
import com.fren_gor.ultimateAdvancementAPI.advancement.RootAdvancement;
import com.fren_gor.ultimateAdvancementAPI.advancement.display.AdvancementDisplay;
import com.fren_gor.ultimateAdvancementAPI.advancement.display.AdvancementFrameType;
import org.bukkit.Material;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class UaaSmoke extends JavaPlugin implements Listener {
    private UltimateAdvancementAPI api;
    private AdvancementTab tab;
    private RootAdvancement root;

    @Override public void onEnable() {
        api = UltimateAdvancementAPI.getInstance(this);
        tab = api.createAdvancementTab("uaasmoke");
        root = new RootAdvancement(tab, "root",
            new AdvancementDisplay(Material.STONE, "Smoke test", AdvancementFrameType.TASK, false, false, 0, 0, "Test"),
            "textures/block/stone.png");
        tab.registerAdvancements(root);
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("UAA_SMOKE_REGISTERED");
    }

    @EventHandler public void onJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        new BukkitRunnable() {
            int waits;
            @Override public void run() {
                if (!player.isOnline()) { cancel(); return; }
                if (!api.isLoaded(player)) {
                    if (++waits < 80) return;
                    cancel();
                    throw new IllegalStateException("Advancement user did not load");
                }
                tab.showTab(player);
                root.grant(player);
                if (!root.isGranted(player)) throw new IllegalStateException("Grant did not persist in cache");
                getLogger().info("UAA_SMOKE_JOIN_SHOW_GRANT_OK");
                cancel();
            }
        }.runTaskTimer(this, 1, 1);
    }
}
