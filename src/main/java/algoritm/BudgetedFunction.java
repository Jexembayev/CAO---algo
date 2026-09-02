package algoritm;

/**
 * Counts every call to the objective and stops the run when the NFE budget
 * is exhausted. {@link #nfe()} is the number of completed evaluations —
 * it never exceeds {@code budget}.
 */
final class BudgetedFunction implements FunctionLibrary.Function {

    private final FunctionLibrary.Function inner;
    private final long budget;
    private long nfe = 0;

    BudgetedFunction(FunctionLibrary.Function inner, long budget) {
        this.inner = inner;
        this.budget = budget;
    }

    @Override
    public double evaluate(double[] x) {
        if (nfe >= budget) {
            throw new BudgetExhausted(nfe);
        }
        nfe++;
        return inner.evaluate(x);
    }

    long nfe() {
        return nfe;
    }
}
