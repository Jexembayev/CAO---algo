package algoritm.problems;

/** HP — Himmelblau's nonlinear problem. Best known objective ≈ -30665.539. */
public class Himmelblau extends EngineeringProblem {

    public Himmelblau() {
        super("Himmelblau (HP)",
                new double[]{78, 33, 27, 27, 27},
                new double[]{102, 45, 45, 45, 45},
                10000);
    }

    @Override
    public double calculateObjective(double[] x) {
        return 5.3578547 * Math.pow(x[2], 2) + 0.8356891 * x[0] * x[4] + 37.293239 * x[0] - 40792.141;
    }

    @Override
    protected double penaltyOf(double[] x) {
        double[] g = new double[6];

        double cnt1 = 85.334407 + 0.0056858 * x[1] * x[4] + 0.0006262 * x[0] * x[3] - 0.0022053 * x[2] * x[4];
        g[0] = cnt1 - 92;
        g[1] = -cnt1;

        double cnt2 = 80.51249 + 0.0071317 * x[1] * x[4] + 0.0029955 * x[0] * x[1] + 0.0021813 * Math.pow(x[2], 2);
        g[2] = cnt2 - 110;
        g[3] = -cnt2 + 90;

        double cnt3 = 9.300961 + 0.0047026 * x[2] * x[4] + 0.0012547 * x[0] * x[2] + 0.0019085 * x[2] * x[3];
        g[4] = cnt3 - 25;
        g[5] = -cnt3 + 20;

        return summarizeAllConstraints(g, null);
    }
}
