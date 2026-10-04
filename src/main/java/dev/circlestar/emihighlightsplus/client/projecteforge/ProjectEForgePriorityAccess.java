package dev.circlestar.emihighlightsplus.client.projecteforge;

import moze_intel.projecte.api.ItemInfo;

import java.util.Set;

public interface ProjectEForgePriorityAccess {
    void eh$updatePriority(Set<ItemInfo> required);
}
