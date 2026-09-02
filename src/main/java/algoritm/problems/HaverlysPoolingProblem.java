package algoritm.problems;

/** RC05 — Haverly's pooling problem (2 inequality + 4 equality constraints). */
public class HaverlysPoolingProblem extends EngineeringProblem {

    public HaverlysPoolingProblem() {
        super("Haverly's Pooling Problem (RC05)",
                new double[]{0, 0, 0, 0, 0, 0, 0, 0, 0},
                new double[]{100, 200, 100, 100, 100, 100, 200, 100, 200},
                10000);
    }

    @Override
    public double calculateObjective(double[] x) {
        return -(9.0 * x[0] + 15.0 * x[1] - 6.0 * x[2] - 16.0 * x[3] - 10.0 * (x[4] + x[5]));
    }

    @Override
    protected double penaltyOf(double[] x) {
        double[] g = new double[2];
        g[0] = x[8] * x[6] + 2.0 * x[4] - 2.5 * x[0];
        g[1] = x[8] * x[7] + 2.0 * x[5] - 1.5 * x[1];

        double[] h = new double[4];
        h[0] = x[6] + x[7] - x[2] - x[3];
        h[1] = x[0] - x[4] - x[6];
        h[2] = x[1] - x[5] - x[7];
        h[3] = x[8] * x[6] + x[8] * x[7] - 3.0 * x[2] - x[3];

        return summarizeAllConstraints(g, h);
    }
}
