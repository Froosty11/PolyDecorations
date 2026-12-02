package eu.pb4.polydecorations.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(RecipeProvider.class)
public class RecipeProviderMixin {

    @WrapOperation(
        method = "<init>",
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = "Lnet/minecraft/core/registries/Registries;TRIM_PATTERN:Lnet/minecraft/resources/ResourceKey;",
                opcode = Opcodes.GETSTATIC
            )
        ),
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/data/worldgen/BootstrapContext;lookup(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/core/HolderGetter;",
            ordinal = 0
        )
    )
    public HolderGetter<TrimPattern> skipRegistryIfMissing(
            BootstrapContext<Recipe<?>> instance,
            ResourceKey<Registry<TrimPattern>> resourceKey,
            Operation<HolderGetter<TrimPattern>> original
    ) {
        try {
            return original.call(instance, resourceKey);
        } catch (IllegalStateException err) {
            return null;
        }
    }

}
