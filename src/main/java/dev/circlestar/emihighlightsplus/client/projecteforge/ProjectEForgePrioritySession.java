package dev.circlestar.emihighlightsplus.client.projecteforge;

import moze_intel.projecte.gameObjs.container.TransmutationContainer;
import net.minecraft.client.Minecraft;

/** Identifies only the inventory backing the currently open ProjectE Table or Tablet. */
public final class ProjectEForgePrioritySession {
    private ProjectEForgePrioritySession() {
    }

    public static boolean matches(Object inventory) {
        var player = Minecraft.getInstance().player;
        return player != null
                && player.containerMenu instanceof TransmutationContainer menu
                && menu.transmutationInventory == inventory;
    }
}
