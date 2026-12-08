package dev.cubism.compat;

import net.neoforged.fml.ModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Applies an optional integration's mixins only when that mod is loaded.
 *
 * Expected package layout: dev.cubism[.client].compat.<modid>.mixin
 * The integration id is extracted from the package, as in the Fabric version.
 */
public final class CompatMixinPlugin implements IMixinConfigPlugin {
    private boolean modLoaded;

    @Override
    public void onLoad(String mixinPackage) {
        String integrationPackage = mixinPackage.substring(0, mixinPackage.lastIndexOf('.'));
        String modId = integrationPackage.substring(integrationPackage.lastIndexOf('.') + 1);
        this.modLoaded = ModList.get().isLoaded(modId);
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return this.modLoaded;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass,
                         String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass,
                          String mixinClassName, IMixinInfo mixinInfo) {
    }
}
