package eu.pb4.polydecorations.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockLootSubProvider.class)
public class BlockLootSubProviderMixin {

  @WrapOperation(
      method = "<init>",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/data/loot/LootTableSubProvider$Context;lookup(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/core/HolderGetter;"
      )
  )
  public HolderGetter<?> skipRegistryIfMissing(
      LootTableSubProvider.Context instance,
      ResourceKey<?> resourceKey,
      Operation<HolderGetter<?>> original
  ) {
    try {
      return original.call(instance, resourceKey);
    } catch (IllegalStateException err) {
      return null;
    }
  }

}
