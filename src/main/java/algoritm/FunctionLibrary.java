package algoritm;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Library of standard benchmark functions for testing optimisation algorithms.
 *
 * All functions operate on a d-dimensional real vector and return a scalar
 * (lower is better — minimisation).
 *
 * Available: sphere, ackley, rosenbrock, rastrigin, michalewicz
 */
public class FunctionLibrary {

    public interface Function {
        double evaluate(double[] position);
    }

    private static final Map<String, Function> FUNCTIONS = new HashMap<>();

    static {
        FUNCTIONS.put("sphere", pos -> {
            double sum = 0;
            for (double x : pos) sum += x * x;
            return sum;
        });

        FUNCTIONS.put("ackley", pos -> {
            double sum1 = 0, sum2 = 0;
            for (double x : pos) {
                sum1 += x * x;
                sum2 += Math.cos(2 * Math.PI * x);
            }
            int d = pos.length;
            return -20 * Math.exp(-0.2 * Math.sqrt(sum1 / d))
                    - Math.exp(sum2 / d) + 20 + Math.E;
        });

        FUNCTIONS.put("rosenbrock", pos -> {
            double sum = 0;
            for (int i = 0; i < pos.length - 1; i++) {
                sum += 100 * Math.pow(pos[i + 1] - pos[i] * pos[i], 2)
                        + Math.pow(pos[i] - 1, 2);
            }
            return sum;
        });

        FUNCTIONS.put("rastrigin", pos -> {
            double sum = 10.0 * pos.length;
            for (double x : pos) sum += x * x - 10 * Math.cos(2 * Math.PI * x);
            return sum;
        });

        FUNCTIONS.put("michalewicz", pos -> {
            double sum = 0;
            int m = 10;
            for (int i = 0; i < pos.length; i++) {
                double xi = pos[i];
                sum += Math.sin(xi)
                        * Math.pow(Math.sin((i + 1) * xi * xi / Math.PI), 2 * m);
            }
            return -sum;
        });
    }

    public static Function getFunction(String name) {
        return FUNCTIONS.get(name.toLowerCase());
    }

    public static Set<String> availableFunctions() {
        return FUNCTIONS.keySet();
    }
}
