package dev.thebjoredcraft.hopper.api;

import dev.thebjoredcraft.hopper.api.type.HopperInstanceType;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;

public class HopperInstanceData {
  private final List<UUID> assignedPlayers = new ArrayList<>();

  private final NamespacedKey levelKey;
  private final HopperInstanceType type;
  private final boolean fallbackInstance;
  private final int fallbackPriority;
  private final boolean isolated;
  
  private final boolean keepInMemory;
  
  private String templateName = null;
  
  public HopperInstanceData(NamespacedKey levelKey, HopperInstanceType type, boolean isFallback, int fallbackPriority, boolean isolated, boolean keepInMemory) {
    this.levelKey = levelKey;
    this.type = type;
    this.fallbackInstance = isFallback;
    this.fallbackPriority = fallbackPriority;
    this.isolated = isolated;
    this.keepInMemory = keepInMemory;
  }
  
  public void withTemplate(String name) {
    this.templateName = name;
  }

  public String getTemplateName() {
    return templateName;
  }

  public boolean assignPlayer(UUID playerUuid) {
    return assignedPlayers.add(playerUuid);
  }
  
  public boolean unassignPlayer(UUID playerUuid) {
    return assignedPlayers.remove(playerUuid);
  }
  
  public boolean canSpawn(UUID playerUuid) {
    if(type == HopperInstanceType.PUBLIC) {
      return true;
    }
    
    return assignedPlayers.contains(playerUuid);
  }
  
  public World getWorld() {
    return Bukkit.getWorld(levelKey);
  }
  
  public void broadcastMessage(Component message) {
    getWorld().getPlayers().forEach(player -> player.sendMessage(message));
  }

  public List<UUID> getAssignedPlayers() {
    return assignedPlayers;
  }

  public boolean isFallbackInstance() {
    return fallbackInstance;
  }

  public int getFallbackPriority() {
    return fallbackPriority;
  }

  public boolean isIsolated() {
    return isolated;
  }

  public static HopperInstanceData DEFAULT = new HopperInstanceData(
      new NamespacedKey("hopper", "default"), HopperInstanceType.PUBLIC, true, 0, true, false
  );

  public boolean isKeepInMemory() {
    return keepInMemory;
  }
}
