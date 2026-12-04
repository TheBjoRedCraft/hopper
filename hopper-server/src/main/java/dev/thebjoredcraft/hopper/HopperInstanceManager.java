package dev.thebjoredcraft.hopper;

import dev.thebjoredcraft.hopper.api.HopperInstanceData;
import dev.thebjoredcraft.hopper.api.type.HopperInstanceType;
import java.util.Comparator;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

public class HopperInstanceManager {
  private static HopperInstanceManager instance;
  private final ConcurrentHashMap<NamespacedKey, HopperInstanceData> instances = new ConcurrentHashMap<>();
  private final ConcurrentHashMap<UUID, HopperInstanceData> preservedData = new ConcurrentHashMap<>();
  
  public HopperInstanceData createInstance(World world) {
    return createInstance(world, HopperInstanceType.PUBLIC, true, 0, true);
  }
  
  public HopperInstanceData createInstance(World world, HopperInstanceType type, boolean isFallback, int fallbackPriority, boolean isolated) {
    HopperInstanceData instance = new HopperInstanceData(world.getKey(), type, isFallback, fallbackPriority, isolated, false);
    instances.put(world.getKey(), instance);
    return instance;
  }
  
  
  public @Nullable HopperInstanceData getFallbackInstance() {
    return instances.values().stream()
        .filter(HopperInstanceData::isFallbackInstance)
        .min(Comparator.comparingInt(HopperInstanceData::getFallbackPriority))
        .orElse(null);
  }
  
  public static @Nullable ServerLevel getFallbackLevel() {
    HopperInstanceData fallbackInstance = HopperInstanceManager.getInstance().getFallbackInstance();
    if (fallbackInstance != null && fallbackInstance.getWorld() != null) {
      return ((CraftWorld) fallbackInstance.getWorld()).getHandle();
    }
    return null;
  }
  
  public static HopperInstanceData getCurrentInstance(ServerPlayer player) {
    return HopperInstanceManager.getInstance().getInstances().get(player.level().getWorld().getKey());
  }
  
  public static HopperInstanceData byLevel(ServerLevel level) {
    return HopperInstanceManager.getInstance().getInstances().get(level.getWorld().getKey());
  }
  
  public static boolean canSee(Player player, Player target) {
    HopperInstanceData playerInstance = getCurrentInstance(((CraftPlayer) player).getHandle());
    HopperInstanceData targetInstance = getCurrentInstance(((CraftPlayer) target).getHandle());
    
    if(playerInstance == null || targetInstance == null) {
      return true;
    }
    
    if(playerInstance.isIsolated() || targetInstance.isIsolated()) {
      return playerInstance == targetInstance;
    }
    
    return true;
  }
  
  public void reserveData(UUID worldUuid, HopperInstanceData data) {
    preservedData.put(worldUuid, data);
  }
  
  public void registerInstance(ServerLevel level) {
    HopperInstanceData data = preservedData.remove(level.uuid);
    
    if(data != null) {
      instances.put(level.getWorld().getKey(), data);
      return;
    }
    
    instances.put(level.getWorld().getKey(), new HopperInstanceData(level.getWorld().getKey(), HopperInstanceType.PUBLIC, true, 0, true, false));
  }
  
  public void unregisterInstance(ServerLevel level) {
    instances.remove(level.getWorld().getKey());
  }
  
  public ConcurrentHashMap<NamespacedKey, HopperInstanceData> getInstances() {
    return instances;
  }

  public static HopperInstanceManager getInstance() {
    if (instance == null) {
      instance = new HopperInstanceManager();
    }
    return instance;
  }
}
