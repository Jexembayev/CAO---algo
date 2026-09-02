package algoritm.problems;

/** RC03 — optimal operation of an alkylation unit (14 inequality constraints). */
public class OptimalOperationOfAlkylationUnit extends EngineeringProblem {

    public OptimalOperationOfAlkylationUnit() {
        super("Optimal Operation of Alkylation Unit (RC03)",
                new double[]{1000, 0, 2000, 0, 0, 0, 0},
                new double[]{2000, 100, 4000, 100, 100, 20, 200},
                10000);
    }

    @Override
    public double calculateObjective(double[] x) {
        return -(0.035 * x[0] * x[5] + 1.715 * x[0] + 10.0 * x[1] + 4.0565 * x[2] - 0.063 * x[2] * x[4]);
    }

    @Override
    protected double penaltyOf(double[] x) {
        double[] g = new double[14];
        g[0] = 0.0059553571 * Math.pow(x[5], 2) * x[0] + 0.88392857 * x[2] - 0.1175625 * x[5] * x[0] - x[0];
        g[1] = 1.1088 * x[0] + 0.1303533 * x[0] * x[5] - 0.0066033 * x[0] * Math.pow(x[5], 2) - x[2];
        g[2] = 6.66173269 * Math.pow(x[5], 2) - 56.596669 * x[3] + 172.39878 * x[4] - 10000.0 - 191.20592 * x[5];
        g[3] = 1.08702 * x[5] - 0.03762 * Math.pow(x[5], 2) + 0.32175 * x[3] + 56.85075 - x[4];
        g[4] = 0.006198 * x[6] * x[3] * x[2] + 2462.3121 * x[1] - 25.125634 * x[1] * x[3] - x[2] * x[3];
        g[5] = 161.18996 * x[2] * x[3] + 5000.0 * x[1] * x[3] - 489510.0 * x[1] - x[2] * x[3] * x[6];
        g[6] = 0.33 * x[6] + 44.333333 - x[4];
        g[7] = 0.022556 * x[4] - 1.0 - 0.007595 * x[6];
        g[8] = 0.00061 * x[2] - 1.0 - 0.0005 * x[0];
        g[9] = 0.819672 * x[0] - x[2] + 0.819672;
        g[10] = 24500.0 * x[1] - 250.0 * x[1] * x[3] - x[2] * x[3];
        g[11] = 1020.4082 * x[3] * x[1] + 1.2244898 * x[2] * x[3] - 100000.0 * x[1];
        g[12] = 6.25 * x[0] * x[5] + 6.25 * x[0] - 7.625 * x[2] - 100000.0;
        g[13] = 1.22 * x[2] - x[5] * x[0] - x[0] + 1.0;
        return summarizeAllConstraints(g, null);
    }
}
