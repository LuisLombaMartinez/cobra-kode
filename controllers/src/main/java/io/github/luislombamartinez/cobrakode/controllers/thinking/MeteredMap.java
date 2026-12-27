package io.github.luislombamartinez.cobrakode.controllers.thinking;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class MeteredMap<K, V> extends MeteredStructure {

    private final Map<K, V> entries = new HashMap<>();

    MeteredMap(Meter meter) {
        super(meter);
    }

    public void put(K key, V value) {
        Objects.requireNonNull(value);
        use();
        if (!entries.containsKey(key)) {
            entryAdded();
        }
        entries.put(key, value);
    }

    public Optional<V> get(K key) {
        use();
        return Optional.ofNullable(entries.get(key));
    }

    public void remove(K key) {
        use();
        if (entries.remove(key) != null) {
            entryRemoved();
        }
    }

    @Override
    public int size() {
        return entries.size();
    }
}
