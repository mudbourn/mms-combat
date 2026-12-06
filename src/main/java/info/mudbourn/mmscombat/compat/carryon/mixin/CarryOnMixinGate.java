package info.mudbourn.mmscombat.compat.carryon.mixin;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

// Applies the Carry On mixins only when Carry On is loaded, and their revive and Better Combat parts only with those mods.
public final class CarryOnMixinGate implements IMixinConfigPlugin {

    private final boolean present = FabricLoader.getInstance().isModLoaded("carryon");

    private final boolean revive = FabricLoader.getInstance().isModLoaded("absolutrevive");

    private final boolean betterCombat = FabricLoader.getInstance().isModLoaded("bettercombat");

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return present
            && (revive || !mixinClassName.contains("DownedCarry"))
            && (betterCombat || !mixinClassName.contains("BetterCombat"));
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return List.of();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
