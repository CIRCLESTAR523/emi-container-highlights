package dev.circlestar.emihighlightsplus.client.compatforge;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class OptionalCompatMixinPlugin implements IMixinConfigPlugin {
    @Override public void onLoad(String mixinPackage) { }
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        var mods = LoadingModList.get();
        if (mods != null && (mixinClassName.endsWith("RSGridScreenMixin") || mixinClassName.endsWith("RSGridHighlightMixin") || mixinClassName.endsWith("RSGridViewPriorityMixin"))) {
            return mods.getMods().stream().anyMatch(mod -> mod.getModId().equals("refinedstorage")
                    && mod.getVersion().toString().equals("1.12.4"));
        }
        if (mods != null && mixinClassName.endsWith("ProjectETransmutationPriorityMixin")) {
            return mods.getMods().stream().anyMatch(mod -> mod.getModId().equals("projecte")
                    && mod.getVersion().toString().equals("1.0.1"));
        }
        return (mixinClassName.endsWith("AE2HighlightMixin") || mixinClassName.endsWith("AE2RepoPriorityMixin")) && mods != null
                && mods.getMods().stream().anyMatch(mod -> mod.getModId().equals("ae2")
                && mod.getVersion().toString().equals("15.4.9"));
    }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) { }
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String name, ClassNode node, String mixin, IMixinInfo info) { }
    @Override public void postApply(String name, ClassNode node, String mixin, IMixinInfo info) { }
}
