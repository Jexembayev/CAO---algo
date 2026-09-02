package algoritm.problems;

/** RC12 — process synthesis problem; the second variable is binary. */
public class ProcessSynthesisProblem extends EngineeringProblem {

    public ProcessSynthesisProblem() {
        super("Process Synthesis Problem (RC12)",
                new double[]{0, -0.51},
                new double[]{1.6, 1.49},
                10000);
    }

    @Override
    public double calculateObjective(double[] x) {
        double x2 = roundBinary(x[1]);
        return x2 + 2.0 * x[0];
    }

    @Override
    protected double penaltyOf(double[] x) {
        double x2 = roundBinary(x[1]);
        double[] g = new double[2];
        g[0] = 1.25 - x[0] * x[0] - x2;
        g[1] = x[0] + x2 - 1.6;
        return summarizeAllConstraints(g, null);
    }
}
