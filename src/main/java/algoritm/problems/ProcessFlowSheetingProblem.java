package algoritm.problems;

/** RC10 — process flow sheeting problem; the third variable is binary. */
public class ProcessFlowSheetingProblem extends EngineeringProblem {

    public ProcessFlowSheetingProblem() {
        super("Process Flow Sheeting Problem (RC10)",
                new double[]{0.2, -2.22554, -0.51},
                new double[]{1.0, -1.0, 1.49},
                10000);
    }

    @Override
    public double calculateObjective(double[] x) {
        double x3 = roundBinary(x[2]);
        return -0.7 * x3 + 0.8 + 5.0 * Math.pow(0.5 - x[0], 2);
    }

    @Override
    protected double penaltyOf(double[] x) {
        double x3 = roundBinary(x[2]);
        double[] g = new double[3];
        g[0] = -Math.exp(x[0] - 0.2) - x[1];
        g[1] = x[1] + 1.1 * x3 + 1.0;
        g[2] = x[0] - x3 - 0.2;
        return summarizeAllConstraints(g, null);
    }
}
