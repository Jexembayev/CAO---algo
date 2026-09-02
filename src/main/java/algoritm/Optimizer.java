package algoritm;

import algoritm.problems.EngineeringProblem;
import algoritm.problems.ProblemLibrary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Entry point for the Coyote Optimization Algorithm.
 *
 * Two kinds of objectives:
 *   -Dalgorithm.function=f1       BBOB / classic function, unconstrained
 *   -Dalgorithm.problem=HP        constrained engineering problem (objective + penalty)
 *
 * Supports two parameter input modes:
 *
 * 1) Orhestra SPOT (system properties — set by the SPOT agent via -D flags):
 *    java -Drun.agents=50 -Drun.dimension=30 -Drun.budget=10050 \
 *         -Dalgorithm.function=f1 -Drun.seed=1 \
 *         -cp coa-algorithm-jar-with-dependencies.jar algoritm.Optimizer
 *
 * 2) Local / CLI (positional args):
 *    java -jar coa-algorithm-jar-with-dependencies.jar 50 30 200 sphere [budget]
 *
 * Output always ends with a machine-readable line:
 *   RESULT_JSON={"iter":..,"completedIterations":..,"nfe":..,"fopt":..,"bestPos":[..]}
 * plus "objective", "penalty", "penaltyFactor", "violatedConstraints" for
 * engineering problems. The SPOT agent parses it and forwards it to the Coordinator.
 */
public class Optimizer {

    private static final double CLASSIC_BOUND = 10.0;
    private static final double BBOB_BOUND = 5.0;

    private final int    nAgents;
    private final int    dim;
    private final int    nIterations;
    private final long   budget;
    private final String objectiveName;
    private final Long   seed;
    private final EngineeringProblem problem;
    private final double[] lowerBounds;
    private final double[] upperBounds;

    /** Unconstrained function from {@link FunctionLibrary}. */
    public Optimizer(int nAgents, int dim, int nIterations, long budget,
                     String functionName, Long seed,
                     Double lowerBound, Double upperBound) {
        if (nAgents <= 0)
            throw new IllegalArgumentException("run.agents must be > 0");
        if (dim <= 0)
            throw new IllegalArgumentException("run.dimension must be > 0");
        this.nAgents       = nAgents;
        this.dim           = dim;
        this.nIterations   = nIterations;
        this.budget        = budget;
        this.objectiveName = functionName;
        this.seed          = seed;
        this.problem       = null;

        boolean bbob = FunctionLibrary.isBbob(functionName);
        double lo = lowerBound != null ? lowerBound : (bbob ? -BBOB_BOUND : -CLASSIC_BOUND);
        double hi = upperBound != null ? upperBound : (bbob ?  BBOB_BOUND :  CLASSIC_BOUND);
        this.lowerBounds = new double[dim];
        this.upperBounds = new double[dim];
        Arrays.fill(this.lowerBounds, lo);
        Arrays.fill(this.upperBounds, hi);
    }

    /** Constrained engineering problem — dimension and bounds come from the problem. */
    public Optimizer(int nAgents, int nIterations, long budget,
                     EngineeringProblem problem, String problemName, Long seed) {
        if (nAgents <= 0)
            throw new IllegalArgumentException("run.agents must be > 0");
        this.nAgents       = nAgents;
        this.dim           = problem.dim;
        this.nIterations   = nIterations;
        this.budget        = budget;
        this.objectiveName = problemName;
        this.seed          = seed;
        this.problem       = problem;
        this.lowerBounds   = problem.lowerBounds();
        this.upperBounds   = problem.upperBounds();
    }

    public void run() {
        FunctionLibrary.Function raw;
        if (problem != null) {
            raw = problem::calculateFitness;
        } else {
            raw = FunctionLibrary.getFunction(objectiveName);
            if (raw == null) {
                System.out.println("❌ Unknown function: \"" + objectiveName
                        + "\". Available: " + FunctionLibrary.availableFunctions());
                System.exit(1);
                return;
            }
        }

        BudgetedFunction function = new BudgetedFunction(raw, budget);
        Random rng = (seed != null) ? new Random(seed) : new Random();

        int packCount = Math.max(1, nAgents / 10);
        COA coa = new COA(packCount, rng);
        coa.compile(nAgents);

        System.out.println("▶ COA starting");
        if (problem != null) {
            System.out.println("  problem       : " + problem.name);
            System.out.println("  penaltyFactor : " + problem.penaltyFactor);
        } else {
            System.out.println("  function   : " + objectiveName);
        }
        System.out.println("  agents     : " + nAgents);
        System.out.println("  dimension  : " + dim);
        if (nIterations < Integer.MAX_VALUE)
            System.out.println("  iterations : " + nIterations);
        if (budget < Long.MAX_VALUE)
            System.out.println("  budget     : " + budget);
        if (seed != null)
            System.out.println("  seed       : " + seed);
        System.out.println("  packs      : " + packCount);

        long start = System.currentTimeMillis();

        List<COA.Agent> agents = new ArrayList<>(nAgents);
        double    bestFitness   = Double.MAX_VALUE;
        int       bestIteration = -1;
        int       completedIterations = 0;
        COA.Agent bestAgent     = null;

        try {
            for (int i = 0; i < nAgents; i++) {
                COA.Agent a = new COA.Agent(rng, lowerBounds, upperBounds);
                a.fitness = function.evaluate(a.position);
                agents.add(a);
                if (a.fitness < bestFitness) {
                    bestFitness = a.fitness;
                    bestAgent = new COA.Agent(a);
                    bestIteration = -1;
                }
            }

            for (int iter = 0; iter < nIterations; iter++) {
                if (function.nfe() >= budget) break;
                coa.update(agents, function);
                completedIterations = iter + 1;

                for (COA.Agent a : agents) {
                    if (a.fitness < bestFitness) {
                        bestFitness   = a.fitness;
                        bestIteration = iter;
                        bestAgent     = new COA.Agent(a);
                    }
                }

                logProgress(iter, function.nfe(), bestFitness);
            }
        } catch (BudgetExhausted e) {
            System.out.println("  budget exhausted  nfe=" + e.nfe()
                    + "  completedIterations=" + completedIterations);
            for (COA.Agent a : agents) {
                if (a.fitness < bestFitness) {
                    bestFitness = a.fitness;
                    bestAgent = new COA.Agent(a);
                    bestIteration = completedIterations;
                }
            }
        }

        long durationMs = System.currentTimeMillis() - start;
        long nfe = function.nfe();

        if (bestAgent == null) {
            System.out.println("No solution found.");
            System.exit(2);
            return;
        }

        // Objective and penalty of the best point — outside the budget, it is bookkeeping.
        Double objective = null;
        Double penalty = null;
        Integer violated = null;
        if (problem != null) {
            objective = problem.calculateObjective(bestAgent.position);
            penalty = problem.calculatePenalty(bestAgent.position);
            violated = problem.getNumberOfViolatedConstraints();
        }

        // ── Human-readable summary ──────────────────────────────────────────
        System.out.println();
        System.out.println("✅ Optimization completed.");
        System.out.println("   Objective name        : " + objectiveName);
        System.out.println("   Dimension             : " + dim);
        System.out.println("   Agents                : " + nAgents);
        System.out.println("   Completed iterations  : " + completedIterations);
        System.out.println("   NFE                   : " + nfe);
        System.out.println("   Best iter             : " + bestIteration);
        System.out.printf( "   Best fitness          : %.6e%n", bestAgent.fitness);
        if (problem != null) {
            System.out.printf( "   Objective             : %.6e%n", objective);
            System.out.printf( "   Penalty               : %.6e%n", penalty);
            System.out.println("   Violated constraints  : " + violated
                    + " / " + problem.getNumberOfConstraints());
        }
        System.out.printf( "   Execution time        : %.2f s%n", durationMs / 1000.0);

        System.out.print("   Best position         : [");
        for (int i = 0; i < bestAgent.position.length; i++) {
            if (i > 0) System.out.print(", ");
            System.out.printf("%.4e", bestAgent.position[i]);
        }
        System.out.println("]");

        // ── Machine-readable line parsed by the SPOT agent ──────────────────
        StringBuilder resultJson = new StringBuilder();
        resultJson.append("{\"iter\":").append(bestIteration)
                  .append(",\"completedIterations\":").append(completedIterations)
                  .append(",\"nfe\":").append(nfe)
                  .append(",\"fopt\":").append(bestAgent.fitness);
        if (problem != null) {
            resultJson.append(",\"objective\":").append(objective)
                      .append(",\"penalty\":").append(penalty)
                      .append(",\"penaltyFactor\":").append(problem.penaltyFactor)
                      .append(",\"violatedConstraints\":").append(violated);
        }
        resultJson.append(",\"bestPos\":[");
        for (int i = 0; i < bestAgent.position.length; i++) {
            if (i > 0) resultJson.append(",");
            resultJson.append(bestAgent.position[i]);
        }
        resultJson.append("]}");

        System.out.println("RESULT_JSON=" + resultJson);
    }

    private void logProgress(int iter, long nfe, double bestFitness) {
        if (nIterations < Integer.MAX_VALUE) {
            if ((iter + 1) % Math.max(1, nIterations / 10) == 0) {
                if (budget < Long.MAX_VALUE) {
                    System.out.printf("  iter %4d  nfe=%d / %d  best=%.6e%n",
                            iter + 1, nfe, budget, bestFitness);
                } else {
                    System.out.printf("  iter %4d / %d  best=%.6e%n",
                            iter + 1, nIterations, bestFitness);
                }
            }
            return;
        }
        if (budget < Long.MAX_VALUE && budget > 0) {
            long step = Math.max(1, budget / 10);
            if (nfe % step < nAgents || nfe == budget) {
                System.out.printf("  iter %4d  nfe=%d / %d  best=%.6e%n",
                        iter + 1, nfe, budget, bestFitness);
            }
        }
    }

    // ── Main ──────────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        int    nAgents;
        int    dim;
        int    nIter;
        long   budget;
        String function;

        // Mode 1: Orhestra SPOT — parameters arrive as JVM system properties
        String propAgents = System.getProperty("run.agents");
        if (propAgents != null) {
            nAgents  = intProp("run.agents", 50);
            dim      = intProp("run.dimension", 30);
            function = System.getProperty("algorithm.function", "sphere");

            Integer iterProp = optionalIntProp("run.iterations");
            Long budgetProp  = optionalLongProp("run.budget");
            if (iterProp == null && budgetProp == null) {
                System.err.println("❌ Specify -Drun.budget and/or -Drun.iterations");
                System.exit(1);
                return;
            }
            nIter  = (iterProp != null && iterProp > 0) ? iterProp : Integer.MAX_VALUE;
            budget = (budgetProp != null && budgetProp > 0) ? budgetProp : Long.MAX_VALUE;
            System.out.println("ℹ Mode: Orhestra SPOT (system properties)");

        // Mode 2: CLI args — java -jar coa.jar <agents> <dim> <iter> <function> [budget]
        } else if (args.length >= 4) {
            nAgents  = Integer.parseInt(args[0]);
            dim      = Integer.parseInt(args[1]);
            int iterArg = Integer.parseInt(args[2]);
            function = args[3];
            Long budgetArg = (args.length >= 5) ? Long.parseLong(args[4]) : null;

            if (iterArg <= 0 && budgetArg == null) {
                System.err.println("❌ Specify iterations and/or budget");
                System.exit(1);
                return;
            }
            nIter  = iterArg > 0 ? iterArg : Integer.MAX_VALUE;
            budget = (budgetArg != null && budgetArg > 0) ? budgetArg : Long.MAX_VALUE;
            System.out.println("ℹ Mode: CLI args");

        } else {
            System.out.println("Usage (SPOT):  java -Drun.agents=50 -Drun.dimension=30 "
                    + "-Drun.budget=10050 -Dalgorithm.function=f1 "
                    + "-cp coa-algorithm-jar-with-dependencies.jar algoritm.Optimizer");
            System.out.println("Usage (local): java -jar coa-algorithm-jar-with-dependencies.jar "
                    + "<agents> <dim> <iter> <function> [budget]");
            System.out.println("Functions: " + FunctionLibrary.availableFunctions());
            System.out.println("Problems:  " + ProblemLibrary.availableProblems());
            System.exit(1);
            return;
        }

        Long seed = optionalLongProp("run.seed");

        // Engineering problem takes precedence; BBOB keeps working when it is absent.
        String problemName = System.getProperty("algorithm.problem");
        if (problemName != null && !problemName.isEmpty()) {
            EngineeringProblem problem = ProblemLibrary.getProblem(problemName);
            if (problem == null) {
                System.out.println("❌ Unknown problem: \"" + problemName
                        + "\". Available: " + ProblemLibrary.availableProblems());
                System.exit(1);
                return;
            }
            Double pf = optionalDoubleProp("algorithm.penaltyFactor");
            if (pf != null) problem.penaltyFactor = pf;

            new Optimizer(nAgents, nIter, budget, problem, problemName, seed).run();
            return;
        }

        Double lo = optionalDoubleProp("run.lowerBound");
        Double hi = optionalDoubleProp("run.upperBound");

        new Optimizer(nAgents, dim, nIter, budget, function, seed, lo, hi).run();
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

    private static Integer optionalIntProp(String key) {
        String v = System.getProperty(key);
        if (v == null || v.isEmpty()) return null;
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            System.err.println("⚠ Invalid value for -D" + key);
            return null;
        }
    }

    private static Long optionalLongProp(String key) {
        String v = System.getProperty(key);
        if (v == null || v.isEmpty()) return null;
        try {
            return Long.parseLong(v);
        } catch (NumberFormatException e) {
            System.err.println("⚠ Invalid value for -D" + key);
            return null;
        }
    }

    private static Double optionalDoubleProp(String key) {
        String v = System.getProperty(key);
        if (v == null || v.isEmpty()) return null;
        try {
            return Double.parseDouble(v);
        } catch (NumberFormatException e) {
            System.err.println("⚠ Invalid value for -D" + key);
            return null;
        }
    }
}
