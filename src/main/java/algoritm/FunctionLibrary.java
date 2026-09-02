package algoritm;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Library of benchmark functions for testing optimisation algorithms.
 *
 * All functions operate on a d-dimensional real vector and return a scalar
 * (lower is better — minimisation).
 *
 * Includes classic functions plus the full BBOB/COCO noiseless suite (f1–f24)
 * in a fixed canonical instance (fopt = 0). Search domain of interest: [-5, 5]^D.
 *
 * @see <a href="https://numbbo.github.io/gforge/downloads/download16.00/bbobdocfunctions.pdf">BBOB definitions</a>
 */
public class FunctionLibrary {

    public interface Function {
        double evaluate(double[] position);
    }

    private static final Map<String, Function> FUNCTIONS = new HashMap<>();
    private static final Set<String> BBOB_NAMES = new HashSet<>();

    /** Cached orthogonal matrices keyed by "seed:dim". */
    private static final ConcurrentHashMap<String, double[][]> ORTHO_CACHE = new ConcurrentHashMap<>();
    /** Cached Gallagher peak data keyed by "peaks:dim". */
    private static final ConcurrentHashMap<String, GallagherData> GALLAGHER_CACHE = new ConcurrentHashMap<>();

    static {
        // ── Classic (kept for backward compatibility) ─────────────────────────
        FUNCTIONS.put("sphere", FunctionLibrary::sphere);
        FUNCTIONS.put("ackley", FunctionLibrary::ackley);
        FUNCTIONS.put("rosenbrock", FunctionLibrary::rosenbrockClassic);
        FUNCTIONS.put("rastrigin", FunctionLibrary::rastriginClassic);
        FUNCTIONS.put("michalewicz", FunctionLibrary::michalewicz);

        // ── BBOB noiseless suite f1–f24 ───────────────────────────────────────
        bbob("f1", FunctionLibrary::f1Sphere);
        bbob("f2", FunctionLibrary::f2Ellipsoid);
        bbob("f3", FunctionLibrary::f3Rastrigin);
        bbob("f4", FunctionLibrary::f4BuecheRastrigin);
        bbob("f5", FunctionLibrary::f5LinearSlope);
        bbob("f6", FunctionLibrary::f6AttractiveSector);
        bbob("f7", FunctionLibrary::f7StepEllipsoid);
        bbob("f8", FunctionLibrary::f8Rosenbrock);
        bbob("f9", FunctionLibrary::f9RosenbrockRotated);
        bbob("f10", FunctionLibrary::f10Ellipsoid);
        bbob("f11", FunctionLibrary::f11Discus);
        bbob("f12", FunctionLibrary::f12BentCigar);
        bbob("f13", FunctionLibrary::f13SharpRidge);
        bbob("f14", FunctionLibrary::f14DifferentPowers);
        bbob("f15", FunctionLibrary::f15Rastrigin);
        bbob("f16", FunctionLibrary::f16Weierstrass);
        bbob("f17", FunctionLibrary::f17SchaffersF7);
        bbob("f18", FunctionLibrary::f18SchaffersF7Ill);
        bbob("f19", FunctionLibrary::f19GriewankRosenbrock);
        bbob("f20", FunctionLibrary::f20Schwefel);
        bbob("f21", FunctionLibrary::f21Gallagher101);
        bbob("f22", FunctionLibrary::f22Gallagher21);
        bbob("f23", FunctionLibrary::f23Katsuura);
        bbob("f24", FunctionLibrary::f24LunacekBiRastrigin);

        bbob("bbob_sphere", FunctionLibrary::f1Sphere);
        bbob("ellipsoid", FunctionLibrary::f2Ellipsoid);
        bbob("bueche_rastrigin", FunctionLibrary::f4BuecheRastrigin);
        bbob("linear_slope", FunctionLibrary::f5LinearSlope);
        bbob("attractive_sector", FunctionLibrary::f6AttractiveSector);
        bbob("step_ellipsoid", FunctionLibrary::f7StepEllipsoid);
        bbob("discus", FunctionLibrary::f11Discus);
        bbob("bent_cigar", FunctionLibrary::f12BentCigar);
        bbob("sharp_ridge", FunctionLibrary::f13SharpRidge);
        bbob("different_powers", FunctionLibrary::f14DifferentPowers);
        bbob("weierstrass", FunctionLibrary::f16Weierstrass);
        bbob("schaffers_f7", FunctionLibrary::f17SchaffersF7);
        bbob("griewank_rosenbrock", FunctionLibrary::f19GriewankRosenbrock);
        bbob("schwefel", FunctionLibrary::f20Schwefel);
        bbob("gallagher101", FunctionLibrary::f21Gallagher101);
        bbob("gallagher21", FunctionLibrary::f22Gallagher21);
        bbob("katsuura", FunctionLibrary::f23Katsuura);
        bbob("lunacek", FunctionLibrary::f24LunacekBiRastrigin);
    }

    private static void bbob(String name, Function fn) {
        FUNCTIONS.put(name, fn);
        BBOB_NAMES.add(name);
    }

    public static Function getFunction(String name) {
        return FUNCTIONS.get(name.toLowerCase());
    }

    public static Set<String> availableFunctions() {
        return FUNCTIONS.keySet();
    }

    /** True for f1–f24 and their aliases (search domain [-5, 5]^D). */
    public static boolean isBbob(String name) {
        return name != null && BBOB_NAMES.contains(name.toLowerCase());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Classic functions
    // ═══════════════════════════════════════════════════════════════════════════

    private static double sphere(double[] pos) {
        double sum = 0;
        for (double x : pos) sum += x * x;
        return sum;
    }

    private static double ackley(double[] pos) {
        double sum1 = 0, sum2 = 0;
        for (double x : pos) {
            sum1 += x * x;
            sum2 += Math.cos(2 * Math.PI * x);
        }
        int d = pos.length;
        return -20 * Math.exp(-0.2 * Math.sqrt(sum1 / d))
                - Math.exp(sum2 / d) + 20 + Math.E;
    }

    private static double rosenbrockClassic(double[] pos) {
        double sum = 0;
        for (int i = 0; i < pos.length - 1; i++) {
            sum += 100 * Math.pow(pos[i + 1] - pos[i] * pos[i], 2)
                    + Math.pow(pos[i] - 1, 2);
        }
        return sum;
    }

    private static double rastriginClassic(double[] pos) {
        double sum = 10.0 * pos.length;
        for (double x : pos) sum += x * x - 10 * Math.cos(2 * Math.PI * x);
        return sum;
    }

    private static double michalewicz(double[] pos) {
        double sum = 0;
        int m = 10;
        for (int i = 0; i < pos.length; i++) {
            double xi = pos[i];
            sum += Math.sin(xi)
                    * Math.pow(Math.sin((i + 1) * xi * xi / Math.PI), 2 * m);
        }
        return -sum;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // BBOB transforms & utilities
    // ═══════════════════════════════════════════════════════════════════════════

    private static double fpen(double[] x) {
        double sum = 0;
        for (double xi : x) {
            double v = Math.abs(xi) - 5.0;
            if (v > 0) sum += v * v;
        }
        return sum;
    }

    /** T_osz — oscillating transformation (element-wise). */
    private static double[] tosz(double[] x) {
        double[] z = new double[x.length];
        for (int i = 0; i < x.length; i++) {
            z[i] = toszScalar(x[i]);
        }
        return z;
    }

    private static double toszScalar(double x) {
        if (x == 0.0) return 0.0;
        double xhat = Math.log(Math.abs(x));
        double c1 = x > 0 ? 10.0 : 5.5;
        double c2 = x > 0 ? 7.9 : 3.1;
        return Math.signum(x) * Math.exp(xhat + 0.049 * (Math.sin(c1 * xhat) + Math.sin(c2 * xhat)));
    }

    /** T_asy^β — asymmetry transformation (element-wise). */
    private static double[] tasy(double[] x, double beta) {
        int D = x.length;
        double[] z = new double[D];
        for (int i = 0; i < D; i++) {
            if (x[i] > 0) {
                double exp = 1.0 + beta * i / Math.max(1, D - 1) * Math.sqrt(x[i]);
                z[i] = Math.pow(x[i], exp);
            } else {
                z[i] = x[i];
            }
        }
        return z;
    }

    /** Apply diagonal Λ_α: z_i = α^{(i-1)/(2(D-1))} * x_i */
    private static double[] scaleLambda(double[] x, double alpha) {
        int D = x.length;
        double[] z = new double[D];
        for (int i = 0; i < D; i++) {
            double lam = (D == 1) ? 1.0 : Math.pow(alpha, 0.5 * i / (D - 1.0));
            z[i] = lam * x[i];
        }
        return z;
    }

    private static double[] matVec(double[][] M, double[] x) {
        int D = x.length;
        double[] y = new double[D];
        for (int i = 0; i < D; i++) {
            double s = 0;
            for (int j = 0; j < D; j++) s += M[i][j] * x[j];
            y[i] = s;
        }
        return y;
    }

    /** Deterministic orthogonal matrix via Gram-Schmidt (seeded RNG). */
    private static double[][] orthogonal(int D, long seed) {
        String key = seed + ":" + D;
        return ORTHO_CACHE.computeIfAbsent(key, k -> {
            Random rng = new Random(seed + 1000L * D);
            double[][] A = new double[D][D];
            for (int i = 0; i < D; i++)
                for (int j = 0; j < D; j++)
                    A[i][j] = rng.nextGaussian();

            // Modified Gram-Schmidt
            for (int j = 0; j < D; j++) {
                for (int i = 0; i < j; i++) {
                    double dot = 0;
                    for (int r = 0; r < D; r++) dot += A[r][j] * A[r][i];
                    for (int r = 0; r < D; r++) A[r][j] -= dot * A[r][i];
                }
                double norm = 0;
                for (int r = 0; r < D; r++) norm += A[r][j] * A[r][j];
                norm = Math.sqrt(norm);
                if (norm < 1e-12) norm = 1e-12;
                for (int r = 0; r < D; r++) A[r][j] /= norm;
            }
            return A;
        });
    }

    private static double[][] R(int D) { return orthogonal(D, 1); }
    private static double[][] Q(int D) { return orthogonal(D, 2); }

    // ═══════════════════════════════════════════════════════════════════════════
    // BBOB f1–f24 (canonical instance, fopt = 0, xopt ≈ 0 where applicable)
    // ═══════════════════════════════════════════════════════════════════════════

    /** f1 Sphere */
    private static double f1Sphere(double[] x) {
        return sphere(x);
    }

    /** f2 Separable Ellipsoidal */
    private static double f2Ellipsoid(double[] x) {
        double[] z = tosz(x);
        int D = z.length;
        double sum = 0;
        for (int i = 0; i < D; i++) {
            double c = (D == 1) ? 1.0 : Math.pow(1e6, i / (D - 1.0));
            sum += c * z[i] * z[i];
        }
        return sum;
    }

    /** f3 Rastrigin (separable, transformed) */
    private static double f3Rastrigin(double[] x) {
        double[] z = scaleLambda(tasy(tosz(x), 0.2), 10.0);
        int D = z.length;
        double sum = 10.0 * D;
        for (double zi : z) sum += zi * zi - 10.0 * Math.cos(2 * Math.PI * zi);
        return sum;
    }

    /** f4 Büche-Rastrigin */
    private static double f4BuecheRastrigin(double[] x) {
        int D = x.length;
        double[] z = new double[D];
        for (int i = 0; i < D; i++) {
            double t = toszScalar(x[i]);
            double s = Math.pow(10.0, 0.5 * i / Math.max(1, D - 1.0));
            if (t > 0 && (i % 2 == 0)) s *= 10.0;
            z[i] = s * t;
        }
        double sum = 10.0 * D;
        for (double zi : z) sum += zi * zi - 10.0 * Math.cos(2 * Math.PI * zi);
        return sum + 100.0 * fpen(x);
    }

    /** f5 Linear Slope — optimum on the boundary (+5, …, +5) */
    private static double f5LinearSlope(double[] x) {
        int D = x.length;
        double sum = 0;
        for (int i = 0; i < D; i++) {
            double s = Math.pow(10.0, i / Math.max(1.0, D - 1.0));
            double zi = (x[i] < 5.0) ? x[i] : 5.0;
            sum += 5.0 * s - s * zi;
        }
        return sum;
    }

    /** f6 Attractive Sector */
    private static double f6AttractiveSector(double[] x) {
        int D = x.length;
        // Canonical: xopt = ones → sector where z_i > 0 is attractive
        double[] xopt = new double[D];
        Arrays.fill(xopt, 1.0);
        double[] diff = new double[D];
        for (int i = 0; i < D; i++) diff[i] = x[i] - xopt[i];
        double[] z = matVec(Q(D), scaleLambda(matVec(R(D), diff), 10.0));
        double sum = 0;
        for (int i = 0; i < D; i++) {
            double s = (z[i] * xopt[i] > 0) ? 100.0 : 1.0;
            sum += (s * z[i]) * (s * z[i]);
        }
        return Math.pow(toszScalar(sum), 0.9);
    }

    /** f7 Step Ellipsoidal */
    private static double f7StepEllipsoid(double[] x) {
        int D = x.length;
        double[] zhat = scaleLambda(matVec(R(D), x), 10.0);
        double[] ztilde = new double[D];
        for (int i = 0; i < D; i++) {
            if (Math.abs(zhat[i]) > 0.5)
                ztilde[i] = Math.floor(0.5 + zhat[i]);
            else
                ztilde[i] = Math.floor(0.5 + 10.0 * zhat[i]) / 10.0;
        }
        double[] z = matVec(Q(D), ztilde);
        double sum = 0;
        for (int i = 0; i < D; i++) {
            double c = (D == 1) ? 1.0 : Math.pow(10.0, 2.0 * i / (D - 1.0));
            sum += c * z[i] * z[i];
        }
        return 0.1 * Math.max(Math.abs(zhat[0]) / 1e4, sum) + fpen(x);
    }

    /** f8 Rosenbrock, original */
    private static double f8Rosenbrock(double[] x) {
        int D = x.length;
        double factor = Math.max(1.0, Math.sqrt(D) / 8.0);
        double[] z = new double[D];
        for (int i = 0; i < D; i++) z[i] = factor * x[i] + 1.0;
        double sum = 0;
        for (int i = 0; i < D - 1; i++) {
            sum += 100.0 * Math.pow(z[i] * z[i] - z[i + 1], 2) + Math.pow(z[i] - 1.0, 2);
        }
        return sum;
    }

    /** f9 Rosenbrock, rotated */
    private static double f9RosenbrockRotated(double[] x) {
        int D = x.length;
        double factor = Math.max(1.0, Math.sqrt(D) / 8.0);
        double[] rx = matVec(R(D), x);
        double[] z = new double[D];
        for (int i = 0; i < D; i++) z[i] = factor * rx[i] + 0.5;
        double sum = 0;
        for (int i = 0; i < D - 1; i++) {
            sum += 100.0 * Math.pow(z[i] * z[i] - z[i + 1], 2) + Math.pow(z[i] - 1.0, 2);
        }
        return sum;
    }

    /** f10 Ellipsoidal (rotated) */
    private static double f10Ellipsoid(double[] x) {
        double[] z = tosz(matVec(R(x.length), x));
        int D = z.length;
        double sum = 0;
        for (int i = 0; i < D; i++) {
            double c = (D == 1) ? 1.0 : Math.pow(1e6, i / (D - 1.0));
            sum += c * z[i] * z[i];
        }
        return sum;
    }

    /** f11 Discus */
    private static double f11Discus(double[] x) {
        double[] z = tosz(matVec(R(x.length), x));
        double sum = 1e6 * z[0] * z[0];
        for (int i = 1; i < z.length; i++) sum += z[i] * z[i];
        return sum;
    }

    /** f12 Bent Cigar */
    private static double f12BentCigar(double[] x) {
        int D = x.length;
        double[] z = matVec(R(D), tasy(matVec(R(D), x), 0.5));
        double sum = z[0] * z[0];
        for (int i = 1; i < D; i++) sum += 1e6 * z[i] * z[i];
        return sum;
    }

    /** f13 Sharp Ridge */
    private static double f13SharpRidge(double[] x) {
        int D = x.length;
        double[] z = matVec(Q(D), scaleLambda(matVec(R(D), x), 10.0));
        double tail = 0;
        for (int i = 1; i < D; i++) tail += z[i] * z[i];
        return z[0] * z[0] + 100.0 * Math.sqrt(tail);
    }

    /** f14 Different Powers */
    private static double f14DifferentPowers(double[] x) {
        double[] z = matVec(R(x.length), x);
        int D = z.length;
        double sum = 0;
        for (int i = 0; i < D; i++) {
            double exp = 2.0 + 4.0 * i / Math.max(1.0, D - 1.0);
            sum += Math.pow(Math.abs(z[i]), exp);
        }
        return Math.sqrt(sum);
    }

    /** f15 Rastrigin (rotated) */
    private static double f15Rastrigin(double[] x) {
        int D = x.length;
        double[] z = matVec(R(D),
                scaleLambda(
                        matVec(Q(D), tasy(tosz(matVec(R(D), x)), 0.2)),
                        10.0));
        double sum = 10.0 * D;
        for (double zi : z) sum += zi * zi - 10.0 * Math.cos(2 * Math.PI * zi);
        return sum;
    }

    /** f16 Weierstrass */
    private static double f16Weierstrass(double[] x) {
        int D = x.length;
        double[] z = matVec(R(D),
                scaleLambda(matVec(Q(D), tosz(matVec(R(D), x))), 0.01));
        double f0 = 0;
        for (int k = 0; k <= 11; k++) {
            f0 += Math.pow(0.5, k) * Math.cos(2 * Math.PI * Math.pow(3, k) * 0.5);
        }
        double sum = 0;
        for (int i = 0; i < D; i++) {
            double inner = 0;
            for (int k = 0; k <= 11; k++) {
                inner += Math.pow(0.5, k)
                        * Math.cos(2 * Math.PI * Math.pow(3, k) * (z[i] + 0.5));
            }
            sum += inner;
        }
        return 10.0 * Math.pow(sum / D - f0, 3) + (10.0 / D) * fpen(x);
    }

    /** f17 Schaffers F7 */
    private static double f17SchaffersF7(double[] x) {
        return schaffers(x, 10.0);
    }

    /** f18 Schaffers F7, moderately ill-conditioned */
    private static double f18SchaffersF7Ill(double[] x) {
        return schaffers(x, 1000.0);
    }

    private static double schaffers(double[] x, double lambdaAlpha) {
        int D = x.length;
        if (D < 2) return 10.0 * fpen(x);
        double[] z = scaleLambda(matVec(Q(D), tasy(matVec(R(D), x), 0.5)), lambdaAlpha);
        double sum = 0;
        for (int i = 0; i < D - 1; i++) {
            double si = Math.sqrt(z[i] * z[i] + z[i + 1] * z[i + 1]);
            double term = Math.sqrt(si)
                    + Math.sqrt(si) * Math.pow(Math.sin(50.0 * Math.pow(si, 0.2)), 2);
            sum += term * term;
        }
        return sum / (D - 1.0) + 10.0 * fpen(x);
    }

    /** f19 Composite Griewank-Rosenbrock F8F2 */
    private static double f19GriewankRosenbrock(double[] x) {
        int D = x.length;
        if (D < 2) return 0;
        double factor = Math.max(1.0, Math.sqrt(D) / 8.0);
        double[] rx = matVec(R(D), x);
        double[] z = new double[D];
        for (int i = 0; i < D; i++) z[i] = factor * rx[i] + 0.5;
        double sum = 0;
        for (int i = 0; i < D - 1; i++) {
            double si = 100.0 * Math.pow(z[i] * z[i] - z[i + 1], 2) + Math.pow(z[i] - 1.0, 2);
            sum += si / 4000.0 - Math.cos(si);
        }
        return 10.0 / (D - 1.0) * sum + 10.0;
    }

    /** f20 Schwefel */
    private static double f20Schwefel(double[] x) {
        int D = x.length;
        // Canonical: all signs +1, xopt_i = 4.2096874633/2
        double xoptAbs2 = 2.0 * Math.abs(4.2096874633 / 2.0);
        double[] xhat = new double[D];
        for (int i = 0; i < D; i++) xhat[i] = 2.0 * x[i];

        double[] zhat = new double[D];
        zhat[0] = xhat[0];
        for (int i = 0; i < D - 1; i++) {
            zhat[i + 1] = xhat[i + 1] + 0.25 * (xhat[i] - xoptAbs2);
        }

        double[] z = new double[D];
        for (int i = 0; i < D; i++) {
            double lam = (D == 1) ? 1.0 : Math.pow(10.0, 0.5 * i / (D - 1.0));
            z[i] = 100.0 * (lam * (zhat[i] - xoptAbs2) + xoptAbs2);
        }

        double sum = 0;
        for (double zi : z) sum += zi * Math.sin(Math.sqrt(Math.abs(zi)));
        double[] zscaled = new double[D];
        for (int i = 0; i < D; i++) zscaled[i] = z[i] / 100.0;
        return -sum / (100.0 * D) + 4.189828872724339 + 100.0 * fpen(zscaled);
    }

    /** f21 Gallagher's Gaussian 101-me Peaks */
    private static double f21Gallagher101(double[] x) {
        return gallagher(x, 101, 99, 1000.0, 30);
    }

    /** f22 Gallagher's Gaussian 21-hi Peaks */
    private static double f22Gallagher21(double[] x) {
        return gallagher(x, 21, 19, 1_000_000.0, 31);
    }

    private static double gallagher(double[] x, int nPeaks, int alphaDenom,
                                   double alpha0, long seed) {
        int D = x.length;
        GallagherData data = GALLAGHER_CACHE.computeIfAbsent(
                nPeaks + ":" + D + ":" + seed,
                k -> buildGallagher(D, nPeaks, alphaDenom, alpha0, seed));

        double[][] Rmat = R(D);
        double maxVal = Double.NEGATIVE_INFINITY;
        for (int p = 0; p < nPeaks; p++) {
            double[] diff = new double[D];
            for (int i = 0; i < D; i++) diff[i] = x[i] - data.peaks[p][i];
            double[] rd = matVec(Rmat, diff);
            // (x-y)^T R^T C R (x-y) with C = Λ_α / α^{1/4} (diag, permuted)
            double quad = 0;
            for (int i = 0; i < D; i++) {
                quad += data.cond[p][i] * rd[i] * rd[i];
            }
            double val = data.weights[p] * Math.exp(-0.5 / D * quad);
            if (val > maxVal) maxVal = val;
        }
        // COCO: square(Tosz(10 - max_i …))
        double t = toszScalar(10.0 - maxVal);
        return t * t + fpen(x);
    }

    private static GallagherData buildGallagher(int D, int nPeaks, int alphaDenom,
                                                double alpha0, long seed) {
        Random rng = new Random(seed + 10_000L * D);
        GallagherData data = new GallagherData(nPeaks, D);

        // Peak 0 = global optimum in [-4,4]^D, weight 10
        data.weights[0] = 10.0;
        for (int i = 0; i < D; i++)
            data.peaks[0][i] = -4.0 + 8.0 * rng.nextDouble();

        for (int p = 1; p < nPeaks; p++) {
            data.weights[p] = 1.1 + 8.0 * (p - 1) / (double) alphaDenom;
            for (int i = 0; i < D; i++)
                data.peaks[p][i] = -4.9 + 9.8 * rng.nextDouble();
        }

        // Conditioning factors α_i
        double[] alphas = new double[nPeaks];
        alphas[0] = alpha0;
        // Sample without replacement from {1000^{2j/denom}}
        double[] pool = new double[alphaDenom + 1];
        for (int j = 0; j <= alphaDenom; j++)
            pool[j] = Math.pow(1000.0, 2.0 * j / alphaDenom);
        // Shuffle pool
        for (int i = pool.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            double tmp = pool[i];
            pool[i] = pool[j];
            pool[j] = tmp;
        }
        for (int p = 1; p < nPeaks; p++)
            alphas[p] = pool[(p - 1) % pool.length];

        for (int p = 0; p < nPeaks; p++) {
            double a = alphas[p];
            double[] diag = new double[D];
            for (int i = 0; i < D; i++) {
                double lam = (D == 1) ? 1.0 : Math.pow(a, 0.5 * i / (D - 1.0));
                diag[i] = lam / Math.pow(a, 0.25);
            }
            // Random permutation of diagonal
            for (int i = D - 1; i > 0; i--) {
                int j = rng.nextInt(i + 1);
                double tmp = diag[i];
                diag[i] = diag[j];
                diag[j] = tmp;
            }
            data.cond[p] = diag;
        }
        return data;
    }

    /** f23 Katsuura */
    private static double f23Katsuura(double[] x) {
        int D = x.length;
        double[] z = matVec(Q(D), scaleLambda(matVec(R(D), x), 100.0));
        double prod = 1.0;
        for (int i = 0; i < D; i++) {
            double sum = 0;
            for (int j = 1; j <= 32; j++) {
                double pow2 = Math.pow(2, j);
                sum += Math.abs(pow2 * z[i] - Math.round(pow2 * z[i])) / pow2;
            }
            prod *= Math.pow(1.0 + (i + 1) * sum, 10.0 / Math.pow(D, 1.2));
        }
        return (10.0 / (D * D)) * prod - 10.0 / (D * D) + fpen(x);
    }

    /** f24 Lunacek bi-Rastrigin */
    private static double f24LunacekBiRastrigin(double[] x) {
        int D = x.length;
        double mu0 = 2.5;
        double d = 1.0;
        double s = 1.0 - 0.5 / (Math.sqrt(D + 20.0) - 4.1);
        double mu1 = -Math.sqrt((mu0 * mu0 - d) / s);

        // Canonical: all signs +1 → x̂ = 2x
        double[] xhat = new double[D];
        for (int i = 0; i < D; i++) xhat[i] = 2.0 * x[i];

        double sum0 = 0, sum1 = 0;
        for (int i = 0; i < D; i++) {
            sum0 += (xhat[i] - mu0) * (xhat[i] - mu0);
            sum1 += (xhat[i] - mu1) * (xhat[i] - mu1);
        }

        double[] centered = new double[D];
        for (int i = 0; i < D; i++) centered[i] = xhat[i] - mu0;
        double[] z = matVec(Q(D), scaleLambda(matVec(R(D), centered), 100.0));

        double ras = 10.0 * D;
        for (double zi : z) ras -= 10.0 * Math.cos(2 * Math.PI * zi);

        return Math.min(sum0, d * D + s * sum1) + ras + 1e4 * fpen(x);
    }

    // ── Gallagher helper type ─────────────────────────────────────────────────

    private static final class GallagherData {
        final double[] weights;
        final double[][] peaks;
        final double[][] cond;

        GallagherData(int nPeaks, int D) {
            weights = new double[nPeaks];
            peaks = new double[nPeaks][D];
            cond = new double[nPeaks][D];
        }
    }
}
