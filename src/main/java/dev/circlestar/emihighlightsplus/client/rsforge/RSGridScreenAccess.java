package dev.circlestar.emihighlightsplus.client.rsforge;

import dev.circlestar.emihighlightsplus.client.RequiredIngredientProvider;

public interface RSGridScreenAccess {
    RequiredIngredientProvider.Snapshot eh$rsRequiredSnapshot();
    boolean eh$rsPlayerOnlyProgress();
    boolean eh$rsGridSnapshotReady();
    void eh$rsMarkGridSnapshotReady();
}
