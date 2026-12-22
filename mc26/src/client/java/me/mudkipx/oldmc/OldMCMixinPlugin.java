package me.mudkipx.oldmc;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class OldMCMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        // @Pseudo still logs a warning when Mixin tries to resolve a missing target.
        return switch (mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1)) {
            case "SodiumDebugVersionMixin", "ImmediatelyFastDebugVersionMixin", "IrisDebugVersionMixin",
                    "FriendsButtonMixin" -> getClass().getClassLoader()
                    .getResource(targetClassName.replace('.', '/') + ".class") != null;
            default -> true;
        };
    }

    // Required by the Mixin version bundled with Fabric Loader 0.17.3.
    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String name, ClassNode target, String mixin, IMixinInfo info) {}
    @Override public void postApply(String name, ClassNode target, String mixin, IMixinInfo info) {}
}
