package dev.thebjoredcraft.hopper.api;

public record HopperWorldCreatorData(
    boolean fallback,
    int fallbackPriority
) {
  public static HopperWorldCreatorData DEFAULT = new HopperWorldCreatorData(true, 0);
}
