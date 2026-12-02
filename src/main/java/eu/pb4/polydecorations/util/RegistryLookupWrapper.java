package eu.pb4.polydecorations.util;

import com.mojang.serialization.Lifecycle;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponentLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RegistryLookupWrapper<T> implements Registry<T> {

    private final RegistryLookup<T> bootstrapRegistry;

    public RegistryLookupWrapper(RegistryLookup<T> bootstrapRegistry) {
        this.bootstrapRegistry = bootstrapRegistry;
    }

    @Override
    public @NonNull ResourceKey<? extends Registry<T>> key() {
        //noinspection unchecked
        return (ResourceKey<? extends Registry<T>>) bootstrapRegistry.key();
    }

    @Override
    public @NonNull Lifecycle registryLifecycle() {
        return bootstrapRegistry.registryLifecycle();
    }

    @Override
    public @Nullable Identifier getKey(@NonNull T thing) {
        return getResourceKey(thing).map(ResourceKey::identifier).orElse(null);
    }

    @Override
    public @NonNull Optional<ResourceKey<T>> getResourceKey(@NonNull T thing) {
        return bootstrapRegistry.listElements().filter(ref -> ref.value() == thing).map(
                Holder.Reference::key
        ).findAny();
    }

    @Override
    public int getId(@Nullable T thing) {
        var list = bootstrapRegistry.listElements().toList();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == thing) return i;
        }
        return -1;
    }

    @Override
    public @Nullable T byId(int id) {
        return get(id).map(
                Holder.Reference::value
        ).orElse(null);
    }

    @Override
    public int size() {
        return (int) bootstrapRegistry.listElements().count();
    }

    @Override
    public @Nullable T getValue(@Nullable ResourceKey<T> key) {
        if (key == null) return null;
        return bootstrapRegistry.get(key).map(Holder.Reference::value).orElse(null);
    }

    @Override
    public @Nullable T getValue(@Nullable Identifier key) {
        if (key == null) return null;
        return getValue(ResourceKey.create(key(), key));
    }

    @Override
    public @NonNull Optional<RegistrationInfo> registrationInfo(@NonNull ResourceKey<T> element) {
        return Optional.empty();
    }

    @Override
    public @NonNull Optional<Holder.Reference<T>> getAny() {
        return bootstrapRegistry.listElements().findFirst();
    }

    @Override
    public @NonNull Set<Identifier> keySet() {
        return bootstrapRegistry.listElementIds().map(ResourceKey::identifier).collect(Collectors.toSet());
    }

    @Override
    public @NonNull Set<Map.Entry<ResourceKey<T>, T>> entrySet() {
        return bootstrapRegistry.listElements().map(
                entry -> new AbstractMap.SimpleEntry<>(entry.key(), entry.value())
        ).collect(Collectors.toSet());
    }

    @Override
    public @NonNull Set<ResourceKey<T>> registryKeySet() {
        return bootstrapRegistry.listElementIds().collect(Collectors.toSet());
    }

    @Override
    public @NonNull Optional<Holder.Reference<T>> getRandom(@NonNull RandomSource random) {
        int size = size();
        if (size == 0) return Optional.empty();
        return bootstrapRegistry.listElements().skip(random.nextInt(size)).findAny();
    }

    @Override
    public boolean containsKey(@NonNull Identifier key) {
        return containsKey(ResourceKey.create(key(), key));
    }

    @Override
    public boolean containsKey(@NonNull ResourceKey<T> key) {
        return bootstrapRegistry.get(key).isPresent();
    }

    @Override
    public @NonNull Registry<T> freeze() {
        return this;
    }

    @Override
    public Holder.@NonNull Reference<T> createIntrusiveHolder(@NonNull T value) {
        throw new IllegalStateException("This registry can't create intrusive holders");
    }

    @Override
    public @NonNull Optional<Holder.Reference<T>> get(int id) {
        return bootstrapRegistry.listElements().skip(id).findFirst();
    }

    @Override
    public @NonNull Optional<Holder.Reference<T>> get(@NonNull Identifier id) {
        return bootstrapRegistry.get(ResourceKey.create(key(), id));
    }

    @Override
    public @NonNull Holder<T> wrapAsHolder(@NonNull T value) {
        return bootstrapRegistry.listElements().filter(e -> e == value).map(
                e -> (Holder<T>) e
        ).findAny().orElseGet(
                () -> Holder.direct(value)
        );
    }

    @Override
    public @NonNull Stream<HolderSet.Named<T>> getTags() {
        return bootstrapRegistry.listTags();
    }

    @Override
    public @NonNull PendingTags<T> prepareTagReload(TagLoader.@NonNull LoadResult<T> tags) {
        throw new IllegalStateException("Bootstrap registry cannot do tag reload");
    }

    @Override
    public @NonNull DataComponentLookup<T> componentLookup() {
        //noinspection unchecked
        return new DataComponentLookup<>(
                (Iterable<? extends Holder<T>>) listElements().map(e -> (Holder<T>) e).toList().iterator()
        );
    }

    @Override
    public @NonNull Stream<Holder.Reference<T>> listElements() {
        return bootstrapRegistry.listElements();
    }

    @Override
    public @NonNull Stream<HolderSet.Named<T>> listTags() {
        return bootstrapRegistry.listTags();
    }

    @Override
    public @NonNull Optional<Holder.Reference<T>> get(@NonNull ResourceKey<T> id) {
        return bootstrapRegistry.get(id);
    }

    @Override
    public @NonNull Optional<HolderSet.Named<T>> get(@NonNull TagKey<T> id) {
        return bootstrapRegistry.get(id);
    }

    @Override
    public @NotNull Iterator<T> iterator() {
        return bootstrapRegistry.listElements().map(Holder.Reference::value).iterator();
    }

    @Override
    public boolean canSerialize(final @NonNull HolderOwner<T> owner) {
        return owner == bootstrapRegistry;
    }
}
