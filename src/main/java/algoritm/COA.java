package algoritm;

import java.util.*;

/**
 * Coyote Optimization Algorithm (COA)
 *
 * Inspired by the social behaviour of coyotes in packs.
 * Each pack evolves independently; packs occasionally swap members.
 */
public class COA {

    private final int nPacks;
    private int coyotesPerPack;
    private final double transitionProbability = 0.005;
    private final Random rand;

    public COA(int nPacks, Random rand) {
        if (nPacks <= 0)
            throw new IllegalArgumentException("Количество стай должно быть больше 0");
        if (rand == null)
            throw new IllegalArgumentException("Random must not be null");
        this.nPacks = nPacks;
        this.rand = rand;
    }

    public void compile(int totalCoyotes) {
        this.coyotesPerPack = totalCoyotes / nPacks;
    }

    public List<List<Agent>> getPacks(List<Agent> agents) {
        List<List<Agent>> packs = new ArrayList<>();
        for (int i = 0; i < nPacks; i++) {
            int start = i * coyotesPerPack;
            int end = (i == nPacks - 1) ? agents.size() : (i + 1) * coyotesPerPack;
            List<Agent> pack = agents.subList(start, end);
            pack.sort(Comparator.comparingDouble(a -> a.fitness));
            packs.add(new ArrayList<>(pack));
        }
        return packs;
    }

    public void update(List<Agent> agents, FunctionLibrary.Function function) {
        List<List<Agent>> packs = getPacks(agents);

        for (List<Agent> pack : packs) {
            Agent alpha = pack.get(0);

            // Tendency = median position across the pack per dimension
            double[] tendency = new double[alpha.position.length];
            for (int dim = 0; dim < tendency.length; dim++) {
                final int d = dim;
                double[] positions = pack.stream()
                        .mapToDouble(a -> a.position[d])
                        .toArray();
                Arrays.sort(positions);
                tendency[dim] = positions[positions.length / 2];
            }

            for (Agent agent : pack) {
                Agent newAgent = agent.clone();

                Agent rand1 = pack.get(rand.nextInt(pack.size()));
                Agent rand2 = pack.get(rand.nextInt(pack.size()));

                double r1 = rand.nextDouble();
                double r2 = rand.nextDouble();

                for (int d = 0; d < agent.position.length; d++) {
                    double lambda1 = alpha.position[d] - rand1.position[d];
                    double lambda2 = tendency[d] - rand2.position[d];
                    newAgent.position[d] += r1 * lambda1 + r2 * lambda2;
                }

                newAgent.clipBounds();
                newAgent.fitness = function.evaluate(newAgent.position);

                if (newAgent.fitness < agent.fitness) {
                    agent.position = Arrays.copyOf(newAgent.position, newAgent.position.length);
                    agent.fitness = newAgent.fitness;
                }
            }
        }

        transitionPacks(agents);
    }

    public void transitionPacks(List<Agent> agents) {
        if (rand.nextDouble() < transitionProbability) {
            int p1 = rand.nextInt(nPacks);
            int p2 = rand.nextInt(nPacks);
            int c1 = rand.nextInt(coyotesPerPack);
            int c2 = rand.nextInt(coyotesPerPack);
            int idx1 = p1 * coyotesPerPack + c1;
            int idx2 = p2 * coyotesPerPack + c2;
            Collections.swap(agents, idx1, idx2);
        }
    }

    // ── Agent ─────────────────────────────────────────────────────────────────

    public static class Agent implements Cloneable {
        public double[] position;
        public double fitness;
        double[] lowerBounds;
        double[] upperBounds;

        public Agent(Random rand, double[] lowerBounds, double[] upperBounds) {
            this.lowerBounds = lowerBounds;
            this.upperBounds = upperBounds;
            position = new double[lowerBounds.length];
            for (int i = 0; i < position.length; i++) {
                position[i] = lowerBounds[i] + (upperBounds[i] - lowerBounds[i]) * rand.nextDouble();
            }
            fitness = Double.MAX_VALUE;
        }

        public Agent(Agent other) {
            this.position = Arrays.copyOf(other.position, other.position.length);
            this.fitness = other.fitness;
            this.lowerBounds = other.lowerBounds;
            this.upperBounds = other.upperBounds;
        }

        public void clipBounds() {
            for (int i = 0; i < position.length; i++) {
                position[i] = Math.max(lowerBounds[i], Math.min(upperBounds[i], position[i]));
            }
        }

        @Override
        protected Agent clone() {
            return new Agent(this);
        }
    }
}
