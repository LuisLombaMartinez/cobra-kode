package io.github.luislombamartinez.cobrakode.controllers.thinking;

import java.util.HashSet;
import java.util.Set;

public final class MeteredSet<T> extends MeteredStructure {

    private final Set<T> entries = new HashSet<>();

    MeteredSet(Meter meter) {
        super(meter);
    }

    /** @return whether the entry is new */
    public boolean add(T entry) {
        use();
        if (entries.contains(entry)) {
            return false;
        }
        entryAdded();
        return entries.add(entry);
    }

    public boolean contains(T entry) {
        use();
        return entries.contains(entry);
    }

    public void remove(T entry) {
        use();
        if (entries.remove(entry)) {
            entryRemoved();
        }
    }

    @Override
    public int size() {
        return entries.size();
    }
}
