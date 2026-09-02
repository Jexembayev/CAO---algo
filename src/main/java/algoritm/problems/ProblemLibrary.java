package algoritm.problems;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Registry of constrained engineering problems, keyed by the short names used
 * in the HSE benchmark tables (ManagerCSV).
 */
public final class ProblemLibrary {

    private static final Map<String, Supplier<EngineeringProblem>> PROBLEMS = new LinkedHashMap<>();

    static {
        PROBLEMS.put("hp", Himmelblau::new);
        PROBLEMS.put("rc05", HaverlysPoolingProblem::new);
        PROBLEMS.put("rc03", OptimalOperationOfAlkylationUnit::new);
        PROBLEMS.put("rc10", ProcessFlowSheetingProblem::new);
        PROBLEMS.put("rc12", ProcessSynthesisProblem::new);
    }

    private ProblemLibrary() {
    }

    /** New instance per call — {@code penaltyFactor} is mutable per run. */
    public static EngineeringProblem getProblem(String name) {
        if (name == null) return null;
        Supplier<EngineeringProblem> supplier = PROBLEMS.get(name.toLowerCase());
        return supplier != null ? supplier.get() : null;
    }

    public static Set<String> availableProblems() {
        return PROBLEMS.keySet();
    }
}
