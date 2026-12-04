package dev.thebjoredcraft.hopper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.logging.Logger;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.io.FileUtils;
import org.bukkit.NamespacedKey;

public class HopperTemplateManager {
  public static HopperTemplateManager INSTANCE = new HopperTemplateManager();
  private final Logger LOGGER = Logger.getLogger("HopperTemplateManager");
  
  private final Path templatesDirectory = Path.of("./templates");
  
  public void createDirs() {
    templatesDirectory.toFile().mkdirs();
  }
  
  public boolean copyTemplate(String templateName, NamespacedKey levelKey) {
    File templateDirectory = templatesDirectory.resolve(templateName).toFile();

    if(!templateDirectory.exists() || !templateDirectory.isDirectory()) {
      return false;
    }

    try {
      FileUtils.copyDirectory(templateDirectory, new File(MinecraftServer.getServer().storageSource.getLevelDirectory()
          .path()
          .resolve(levelKey.getNamespace())
          .resolve(levelKey.value())
          .toUri()
      ));
    } catch (IOException e) {
      LOGGER.severe(e.getMessage());
      return false;
    }

    return true;
  }
}
