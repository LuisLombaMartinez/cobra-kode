package io.github.luislombamartinez.cobrakode.engine;

/**
 * An immutable random number generator (SplitMix64). Drawing a number returns the generator to use next, so the
 * randomness can be part of the game state and the engine stays pure.
 */
public record RandomSequence(long state) {

    private static final long GOLDEN_GAMMA = 0x9E3779B97F4A7C15L;

    public record Draw(int value, RandomSequence next) {}

    /** Derives an independent sequence, so that one snake's randomness never affects another's or the apples'. */
    public static RandomSequence derived(long seed, int stream) {
        return new RandomSequence(mix(mix(seed) + (stream + 1L) * GOLDEN_GAMMA));
    }

    /** Draws a number from 0 (inclusive) to {@code bound} (exclusive). */
    public Draw draw(int bound) {
        if (bound < 1) {
            throw new IllegalArgumentException("The bound must be positive, got " + bound);
        }
        long nextState = state + GOLDEN_GAMMA;
        return new Draw((int) Long.remainderUnsigned(mix(nextState), bound), new RandomSequence(nextState));
    }

    private static long mix(long value) {
        long mixed = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        mixed = (mixed ^ (mixed >>> 27)) * 0x94D049BB133111EBL;
        return mixed ^ (mixed >>> 31);
    }
}
