package dev.thebjoredcraft.hopper;

import dev.thebjoredcraft.hopper.type.HopperInstanceType;
import java.util.Comparator;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.jspecify.annotations.Nullable;

public class HopperInstanceManager {
  private static HopperInstanceManager instance;
  private final ConcurrentHashMap<NamespacedKey, HopperInstanceData> instances = new ConcurrentHashMap<>();
  private final ConcurrentHashMap<UUID, HopperInstanceData> preservedData = new ConcurrentHashMap<>();
  
  public HopperInstanceData createInstance(World world) {
    return createInstance(world, HopperInstanceType.PUBLIC, true, 0);
  }
  
  public HopperInstanceData createInstance(World world, HopperInstanceType type, boolean isFallback, int fallbackPriority) {
    HopperInstanceData instance = new HopperInstanceData(world.getKey(), type, isFallback, fallbackPriority);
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
    if (fallbackInstance != null) {
      return ((CraftWorld) fallbackInstance.getWorld()).getHandle();
    }
    return null;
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
    
    instances.put(level.getWorld().getKey(), new HopperInstanceData(level.getWorld().getKey(), HopperInstanceType.PUBLIC, true, 0));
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
