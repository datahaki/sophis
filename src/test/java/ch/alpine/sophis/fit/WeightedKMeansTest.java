// code by jph
package ch.alpine.sophis.fit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ch.alpine.sophis.dv.Biinvariant;
import ch.alpine.sophis.dv.Biinvariants;
import ch.alpine.sophis.dv.Sedarim;
import ch.alpine.sophus.bm.LinearBiinvariantMean;
import ch.alpine.sophus.lie.rn.RGroup;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.sca.Chop;

class WeightedKMeansTest {
  @Test
  void testWeightedCentroidsShiftTowardHigherWeights() {
    Tensor sequence = Tensors.vector(1.0, 2.0, 10.0, 11.0);
    Tensor weights = Tensors.vector(1.0, 5.0, 4.0, 1.0);
    Tensor initialSeeds = Tensors.vector(1.5, 10.5);
    Biinvariant biinvariant = Biinvariants.METRIC.ofSafe(RGroup.INSTANCE);
    Sedarim sedarim = biinvariant.relative_distances(sequence);
    WeightedKMeans kmeans = new WeightedKMeans(sedarim, LinearBiinvariantMean.INSTANCE, sequence, weights);
    kmeans.setSeeds(initialSeeds);
    int iterations = kmeans.complete();
    assertTrue(0 < iterations);
    Integer[] labels = kmeans.labels();
    assertEquals(4, labels.length);
    assertEquals(labels[0], labels[1]);
    assertEquals(labels[2], labels[3]);
    assertNotEquals(labels[0], labels[2]);
    Tensor seeds = kmeans.seeds();
    Scalar expectedCluster0 = RealScalar.of(11.0 / 6.0);
    Scalar expectedCluster1 = RealScalar.of(10.2);
    assertTrue(Chop._12.isClose(seeds.get(labels[0]), expectedCluster0));
    assertTrue(Chop._12.isClose(seeds.get(labels[2]), expectedCluster1));
  }

  @Test
  void testRandomSeedsConvergeOnWellSeparatedClusters() {
    Tensor sequence = Tensors.vector(-5.0, -4.5, -4.0, 5.0, 5.5, 6.0);
    Tensor weights = Tensors.vector(2.0, 2.0, 2.0, 1.0, 3.0, 2.0);
    Biinvariant biinvariant = Biinvariants.METRIC.ofSafe(RGroup.INSTANCE);
    Sedarim sedarim = biinvariant.relative_distances(sequence);
    WeightedKMeans kmeans = new WeightedKMeans(sedarim, LinearBiinvariantMean.INSTANCE, sequence, weights);
    kmeans.setSeeds(2);
    kmeans.complete();
    Integer[] labels = kmeans.labels();
    assertEquals(labels[0], labels[1]);
    assertEquals(labels[1], labels[2]);
    assertEquals(labels[3], labels[4]);
    assertEquals(labels[4], labels[5]);
    assertNotEquals(labels[0], labels[3]);
    // Weighted mean of {-5.0, -4.5, -4.0} with weights {2, 2, 2} is -4.5
    // Weighted mean of {5.0, 5.5, 6.0} with weights {1, 3, 2} is (5.0 + 16.5 + 12.0) / 6 = 33.5 / 6
    Tensor seeds = kmeans.seeds();
    assertTrue(Chop._12.isClose(seeds.get(labels[0]), RealScalar.of(-4.5)));
    assertTrue(Chop._12.isClose(seeds.get(labels[3]), RealScalar.of(33.5 / 6.0)));
  }
}
