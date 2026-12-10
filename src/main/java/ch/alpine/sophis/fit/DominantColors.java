// code by jph
package ch.alpine.sophis.fit;

import java.util.Map;

import ch.alpine.sophis.dv.Biinvariant;
import ch.alpine.sophis.dv.Biinvariants;
import ch.alpine.sophus.bm.LinearBiinvariantMean;
import ch.alpine.sophus.lie.rn.RGroup;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Flatten;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.red.Tally;
import ch.alpine.tensor.sca.N;
import ch.alpine.tensor.sca.Round;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/DominantColors.html">DominantColors</a> */
public enum DominantColors {
  ;
  /** @param image
   * @param k
   * @return */
  public static Tensor of(Tensor image, int k) {
    return of(image, k, 32);
  }

  /** @param image
   * @param k
   * @param quantize
   * @return */
  public static Tensor of(Tensor image, int k, int quantize) {
    Biinvariant biinvariant = Biinvariants.METRIC.ofSafe(RGroup.INSTANCE);
    Scalar increment = RealScalar.of(quantize);
    ScalarUnaryOperator suo = Round.toMultipleOf(increment);
    Tensor sequence = Tensor.of(Flatten.stream(image, 1).map(rgba -> rgba.maps(suo)));
    Map<Tensor, Long> map = Tally.of(sequence);
    Tensor keys = Tensors.reserve(map.size());
    Tensor values = Tensors.reserve(map.size());
    map.entrySet().forEach(e -> {
      keys.append(e.getKey());
      values.append(RealScalar.of(e.getValue()));
    });
    WeightedKMeans kMeans = new WeightedKMeans( //
        biinvariant.relative_distances(keys), //
        LinearBiinvariantMean.INSTANCE, //
        keys.maps(N.DOUBLE), values.maps(N.DOUBLE));
    kMeans.setSeeds(k);
    kMeans.complete();
    return kMeans.seeds();
  }
}
