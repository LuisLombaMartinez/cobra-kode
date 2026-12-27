package io.github.luislombamartinez.cobrakode.controllers.thinking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Comparator;
import org.junit.jupiter.api.Test;

class WorkbenchTest {

    private final Meter meter = new Meter(new Budget(5, 3));
    private final Workbench workbench = new Workbench(meter);

    @Test
    void everyUseCostsTimeAndEveryEntryCostsMemory() {
        MeteredQueue<String> queue = workbench.queue(Lifetime.TICK);
        queue.add("a");
        queue.add("b");
        queue.remove();

        assertThat(meter.timeUsed()).isEqualTo(3);
        assertThat(workbench.remainingMemory()).isEqualTo(2);
        assertThat(meter.memoryPeak()).isEqualTo(2);
    }

    @Test
    void repeatedEntriesTakeNoExtraMemory() {
        MeteredSet<String> set = workbench.set(Lifetime.TICK);
        MeteredMap<String, Integer> map = workbench.map(Lifetime.TICK);

        assertThat(set.add("a")).isTrue();
        assertThat(set.add("a")).isFalse();
        map.put("a", 1);
        map.put("a", 2);

        assertThat(workbench.remainingMemory()).isEqualTo(1);
        assertThat(map.get("a")).contains(2);
    }

    @Test
    void runningOutOfTimeStopsTheController() {
        MeteredSet<String> set = workbench.set(Lifetime.TICK);
        for (int look = 0; look < 5; look++) {
            set.contains("a");
        }

        assertThatThrownBy(() -> set.contains("a")).isInstanceOf(BudgetExceededException.class);
    }

    @Test
    void runningOutOfMemoryStopsTheController() {
        MeteredQueue<Integer> queue = workbench.queue(Lifetime.TICK);
        for (int entry = 0; entry < 3; entry++) {
            queue.add(entry);
        }

        assertThatThrownBy(() -> queue.add(3)).isInstanceOf(BudgetExceededException.class);
        assertThat(queue.size()).isEqualTo(3);
    }

    @Test
    void aNewTickRestoresTimeButNotTheMemoryStillInUse() {
        MeteredQueue<String> kept = workbench.queue(Lifetime.GAME);
        MeteredQueue<String> scratch = workbench.queue(Lifetime.TICK);
        kept.add("a");
        scratch.add("b");

        workbench.endTick();
        meter.startTick();

        assertThat(workbench.remainingTime()).isEqualTo(5);
        assertThat(workbench.remainingMemory()).isEqualTo(2);
        assertThat(kept.remove()).isEqualTo("a");
        assertThatThrownBy(scratch::remove).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void equalPrioritiesComeOutInArrivalOrder() {
        MeteredPriorityQueue<String> queue =
                workbench.priorityQueue(Lifetime.TICK, Comparator.comparingInt(String::length));
        queue.add("bb");
        queue.add("aa");
        queue.add("c");

        assertThat(queue.remove()).isEqualTo("c");
        assertThat(queue.remove()).isEqualTo("bb");
    }
}
