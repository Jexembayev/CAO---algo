package algoritm;

import java.util.ArrayList;
import java.util.List;

/**
 * Entry point for the Coyote Optimization Algorithm.
 *
 * Supports two parameter input modes:
 *
 * 1) Orhestra SPOT (system properties — set by the SPOT agent via -D flags):
 *    java -Drun.agents=50 -Drun.dimension=30 -Drun.iterations=200 \
 *         -Dalgorithm.function=sphere \
 *         -cp coa-algorithm-jar-with-dependencies.jar algoritm.Optimizer
 *
 * 2) Local / CLI (positional args):
 *    java -jar coa-algorithm-jar-with-dependencies.jar 50 30 200 sphere
 *
 * Output always ends with a machine-readable line:
 *   RESULT_JSON={"iter":<n>,"fopt":<f>,"bestPos":[...]}
 * which the SPOT agent parses and forwards to the Coordinator.
 */
public class Optimizer {

    private final int    nAgents;
    private final int    dim;
    private final int    nIterations;
    private final String functionName;

    public Optimizer(int nAgents, int dim, int nIterations, String functionName) {
        this.nAgents       = nAgents;
        this.dim           = nIterations > 0 ? dim : 30; // guard
        this.nIterations   = nIterations;
        this.functionName  = functionName;
    }

    public void run() {
        FunctionLibrary.Function function = FunctionLibrary.getFunction(functionName);
        if (function == null) {
            System.out.println("❌ Unknown function: \"" + functionName
                    + "\". Available: " + FunctionLibrary.availableFunctions());
            System.exit(1);
        }

        // Initialise agents
        List<COA.Agent> agents = new ArrayList<>(nAgents);
        for (int i = 0; i < nAgents; i++) {
            COA.Agent a = new COA.Agent(dim);
            a.fitness = function.evaluate(a.position);
            agents.add(a);
        }

        int packCount = Math.max(1, nAgents / 10);
        COA coa = new COA(packCount);
        coa.compile(nAgents);

        System.out.println("▶ COA starting");
        System.out.println("  function   : " + functionName);
        System.out.println("  agents     : " + nAgents);
        System.out.println("  dimension  : " + dim);
        System.out.println("  iterations : " + nIterations);
        System.out.println("  packs      : " + packCount);

        long start = System.currentTimeMillis();

        double    bestFitness  = Double.MAX_VALUE;
        int       bestIteration = -1;
        COA.Agent bestAgent    = null;

        for (int iter = 0; iter < nIterations; iter++) {
            coa.update(agents, function);

            for (COA.Agent a : agents) {
                if (a.fitness < bestFitness) {
                    bestFitness   = a.fitness;
                    bestIteration = iter;
                    bestAgent     = new COA.Agent(a);
                }
            }

            // Progress log every 10 %
            if ((iter + 1) % Math.max(1, nIterations / 10) == 0) {
                System.out.printf("  iter %4d / %d  best=%.6e%n",
                        iter + 1, nIterations, bestFitness);
            }
        }

        long durationMs = System.currentTimeMillis() - start;

        if (bestAgent == null) {
            System.out.println("No solution found.");
            System.exit(2);
        }

        // ── Human-readable summary ──────────────────────────────────────────
        System.out.println();
        System.out.println("✅ Optimization completed.");
        System.out.println("   Function        : " + functionName);
        System.out.println("   Dimension       : " + dim);
        System.out.println("   Agents          : " + nAgents);
        System.out.println("   Iterations      : " + nIterations);
        System.out.printf( "   Best fitness    : %.6e%n", bestAgent.fitness);
        System.out.println("   Best iter       : " + bestIteration);
        System.out.printf( "   Execution time  : %.2f s%n", durationMs / 1000.0);

        System.out.print("   Best position   : [");
        for (int i = 0; i < bestAgent.position.length; i++) {
            if (i > 0) System.out.print(", ");
            System.out.printf("%.4e", bestAgent.position[i]);
        }
        System.out.println("]");

        // ── Machine-readable line parsed by the SPOT agent ──────────────────
        StringBuilder resultJson = new StringBuilder();
        resultJson.append("{\"iter\":").append(bestIteration)
                  .append(",\"fopt\":").append(bestAgent.fitness)
                  .append(",\"bestPos\":[");
        for (int i = 0; i < bestAgent.position.length; i++) {
            if (i > 0) resultJson.append(",");
            resultJson.append(bestAgent.position[i]);
        }
        resultJson.append("]}");

        System.out.println("RESULT_JSON=" + resultJson);
    }

    // ── Main ──────────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        int    nAgents;
        int    dim;
        int    nIter;
        String function;

        // Mode 1: Orhestra SPOT — parameters arrive as JVM system properties
        //   -Drun.agents=50  -Drun.dimension=30  -Drun.iterations=200  -Dalgorithm.function=sphere
        String propAgents = System.getProperty("run.agents");
        if (propAgents != null) {
            nAgents  = intProp("run.agents",         50);
            dim      = intProp("run.dimension",      30);
            nIter    = intProp("run.iterations",    100);
            function = System.getProperty("algorithm.function", "sphere");
            System.out.println("ℹ Mode: Orhestra SPOT (system properties)");

        // Mode 2: CLI args — java -jar coa.jar <agents> <dim> <iter> <function>
        } else if (args.length >= 4) {
            nAgents  = Integer.parseInt(args[0]);
            dim      = Integer.parseInt(args[1]);
            nIter    = Integer.parseInt(args[2]);
            function = args[3];
            System.out.println("ℹ Mode: CLI args");

        } else {
            System.out.println("Usage (SPOT):  java -Drun.agents=50 -Drun.dimension=30 "
                    + "-Drun.iterations=200 -Dalgorithm.function=sphere "
                    + "-cp coa-algorithm-jar-with-dependencies.jar algoritm.Optimizer");
            System.out.println("Usage (local): java -jar coa-algorithm-jar-with-dependencies.jar "
                    + "<agents> <dim> <iter> <function>");
            System.out.println("Functions: " + FunctionLibrary.availableFunctions());
            System.exit(1);
            return;
        }

        new Optimizer(nAgents, dim, nIter, function).run();
    }

    private static int intProp(String key, int def) {
        try {
            String v = System.getProperty(key);
            return v != null ? Integer.parseInt(v) : def;
        } catch (NumberFormatException e) {
            System.err.println("⚠ Invalid value for -D" + key + ", using default " + def);
            return def;
        }
    }
}
