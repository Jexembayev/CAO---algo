package algoritm.problems;

/**
 * Constrained engineering problem: objective and penalty are reported separately.
 *
 * Ported from the HSE benchmark suite (org.wikience.problems.engineering) so that
 * fitness, penalty scaling and the equality tolerance stay identical.
 *
 * Fitness driving the search is {@code objective + penaltyFactor * penalty};
 * {@code penalty == 0} means a feasible solution.
 */
public abstract class EngineeringProblem {

    protected static final double EPS = 1e-4;

    public final String name;
    public final int dim;
    protected final double[] lowerBounds;
    protected final double[] upperBounds;
    public double penaltyFactor;

    private int nConstraints = 0;
    private int nViolated = 0;

    protected EngineeringProblem(String name, double[] lower, double[] upper, double penaltyFactor) {
        if (lower.length != upper.length) {
            throw new IllegalArgumentException("Bounds length mismatch for " + name);
        }
        this.name = name;
        this.dim = lower.length;
        this.lowerBounds = lower;
        this.upperBounds = upper;
        this.penaltyFactor = penaltyFactor;
    }

    public abstract double calculateObjective(double[] x);

    protected abstract double penaltyOf(double[] x);

    /** Raw penalty (sum of violations), before scaling by the factor. */
    public double calculatePenalty(double[] x) {
        nConstraints = 0;
        nViolated = 0;
        return penaltyOf(x);
    }

    public double calculateFitness(double[] x) {
        return calculateObjective(x) + scalePenalty(calculatePenalty(x));
    }

    public double scalePenalty(double penalty) {
        return penalty == 0 ? 0 : penaltyFactor * penalty;
    }

    /** Valid right after {@link #calculatePenalty(double[])} for the same point. */
    public int getNumberOfViolatedConstraints() {
        return nViolated;
    }

    public int getNumberOfConstraints() {
        return nConstraints;
    }

    public double[] lowerBounds() {
        return lowerBounds.clone();
    }

    public double[] upperBounds() {
        return upperBounds.clone();
    }

    protected double equalityConstraint(double h) {
        nConstraints++;
        h = Math.abs(h);
        if (h <= EPS) return 0;
        nViolated++;
        return h;
    }

    protected double inequalityConstraint(double g) {
        nConstraints++;
        if (g <= 0) return 0;
        nViolated++;
        return g;
    }

    protected double summarizeAllConstraints(double[] g, double[] h) {
        double penalty = 0;
        if (g != null) {
            for (double v : g) penalty += inequalityConstraint(v);
        }
        if (h != null) {
            for (double v : h) penalty += equalityConstraint(v);
        }
        return penalty;
    }

    /** Binary variables arrive as continuous coordinates and are rounded to {0, 1}. */
    protected static double roundBinary(double value) {
        return Math.max(0.0, Math.min(1.0, Math.rint(value)));
    }
}
