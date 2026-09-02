package algoritm;

/**
 * Thrown when a further {@code evaluate} would exceed the NFE budget.
 * This is a normal stop, not a failed run.
 */
final class BudgetExhausted extends RuntimeException {
    private final long nfe;

    BudgetExhausted(long nfe) {
        super("NFE budget exhausted at " + nfe);
        this.nfe = nfe;
    }

    long nfe() {
        return nfe;
    }
}
