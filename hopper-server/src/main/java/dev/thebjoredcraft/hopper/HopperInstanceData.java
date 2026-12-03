package dev.thebjoredcraft.hopper;

import dev.thebjoredcraft.hopper.type.HopperInstanceType;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;

public class HopperInstanceData {
  private final List<UUID> assignedPlayers = new ArrayList<>();

  private final NamespacedKey levelKey;
  private final HopperInstanceType type;
  private final boolean fallbackInstance;
  private final int fallbackPriority;
  
  public HopperInstanceData(NamespacedKey levelKey, HopperInstanceType type, boolean isFallback, int fallbackPriority) {
    this.levelKey = levelKey;
    this.type = type;
    this.fallbackInstance = isFallback;
    this.fallbackPriority = fallbackPriority;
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

  public List<UUID> getAssignedPlayers() {
    return assignedPlayers;
  }

  public boolean isFallbackInstance() {
    return fallbackInstance;
  }

  public int getFallbackPriority() {
    return fallbackPriority;
  }
}
