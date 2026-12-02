package dev.thebjoredcraft.hopper;

import dev.thebjoredcraft.hopper.type.HopperInstanceType;
import java.util.Comparator;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.jspecify.annotations.Nullable;

public class HopperInstanceManager {
  private static HopperInstanceManager instance;
  private final ConcurrentHashMap<NamespacedKey, HopperInstance> instances = new ConcurrentHashMap<>();
  
  public HopperInstance createInstance(World world) {
    return createInstance(world, HopperInstanceType.PUBLIC, true, 0);
  }
  
  public HopperInstance createInstance(World world, HopperInstanceType type, boolean isFallback, int fallbackPriority) {
    HopperInstance instance = new HopperInstance(world.getKey(), type, isFallback, fallbackPriority);
    instances.put(world.getKey(), instance);
    return instance;
  }
  
  
  public @Nullable HopperInstance getFallbackInstance() {
    return instances.values().stream()
        .filter(HopperInstance::isFallbackInstance)
        .min(Comparator.comparingInt(HopperInstance::getFallbackPriority))
        .orElse(null);
  }
  
  public static @Nullable ServerLevel getFallbackLevel() {
    HopperInstance fallbackInstance = HopperInstanceManager.getInstance().getFallbackInstance();
    if (fallbackInstance != null) {
      return ((CraftWorld) fallbackInstance.getWorld()).getHandle();
    }
    return null;
  }
  
  public ConcurrentHashMap<NamespacedKey, HopperInstance> getInstances() {
    return instances;
  }

  public static HopperInstanceManager getInstance() {
    if (instance == null) {
      instance = new HopperInstanceManager();
    }
    return instance;
  }
}
