// code by gemini, jph
package ch.alpine.sophis.fit;

import java.util.Objects;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;

import ch.alpine.sophis.dv.Sedarim;
import ch.alpine.sophus.bm.BiinvariantMean;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Array;
import ch.alpine.tensor.alg.Transpose;
import ch.alpine.tensor.ext.ArgMin;
import ch.alpine.tensor.ext.Int;
import ch.alpine.tensor.nrm.NormalizeTotal;

public class WeightedKMeans {
  private static final int MAX_ITERATIONS = 200;
  // ---
  private final Sedarim sedarim;
  private final BiinvariantMean biinvariantMean;
  private final Tensor sequence;
  private final Tensor weights;
  private final RandomGenerator randomGenerator;
  // ---
  private Tensor seeds = null;
  private Integer[] labels;

  //
  public WeightedKMeans(Sedarim sedarim, BiinvariantMean biinvariantMean, Tensor sequence, Tensor weights) {
    this(sedarim, biinvariantMean, sequence, weights, RandomGenerator.getDefault());
  }

  public WeightedKMeans(Sedarim sedarim, BiinvariantMean biinvariantMean, Tensor sequence, Tensor weights, RandomGenerator randomGenerator) {
    this.sedarim = sedarim;
    this.biinvariantMean = biinvariantMean;
    this.sequence = sequence;
    this.weights = weights;
    this.randomGenerator = randomGenerator;
  }

  public void setSeeds(Tensor seeds) {
    this.seeds = seeds;
  }

  public void setSeeds(int k) {
    setSeeds(randomChoice(k));
  }

  private Tensor randomChoice(int k) {
    Tensor unique = Tensor.of(sequence.stream().distinct());
    return Tensor.of(IntStream.generate(() -> randomGenerator.nextInt(unique.length())).distinct().limit(Math.min(k, unique.length())).mapToObj(unique::get));
  }

  public void iterate() {
    Tensor tensor = Transpose.of(TensorMap.of(sedarim.sunder(), seeds));
    labels = tensor.stream().map(ArgMin::of).toArray(Integer[]::new);
    Tensor pointPartition = partitionBy(sequence);
    Tensor weightPartition = partitionBy(weights);
    Tensor nextSeeds = Tensors.empty();
    for (int c = 0; c < pointPartition.length(); ++c) {
      Tensor subset = pointPartition.get(c); // TODO use ref;
      if (0 < subset.length())
        nextSeeds.append(biinvariantMean.mean(subset, NormalizeTotal.FUNCTION.apply(weightPartition.get(c))));
    }
    randomChoice(seeds.length() - nextSeeds.length()).forEach(nextSeeds::append);
    seeds = nextSeeds;
  }

  public int complete() {
    int count = 0;
    if (Objects.isNull(labels)) {
      iterate();
      ++count;
    }
    Tensor prev;
    Tensor next = Tensors.vector(labels);
    int iter = 0;
    while (iter < MAX_ITERATIONS) {
      prev = next;
      iterate();
      ++count;
      next = Tensors.vector(labels);
      if (prev.equals(next)) {
        return count;
      }
      ++iter;
    }
    System.err.println("kmeans max iter");
    return count;
  }

  public Tensor partition() {
    return partitionBy(sequence);
  }

  private Tensor partitionBy(Tensor source) {
    Tensor partition = Array.of(_ -> Tensors.empty(), seeds.length());
    Int i = new Int();
    source.forEach(entry -> partition.set(cluster -> cluster.append(entry), labels[i.getAndIncrement()]));
    return partition;
  }

  public Integer[] labels() {
    return labels;
  }

  public Tensor seeds() {
    return seeds.unmodifiable();
  }
}
