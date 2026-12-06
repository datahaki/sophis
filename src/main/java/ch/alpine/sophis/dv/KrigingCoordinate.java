// code by jph
package ch.alpine.sophis.dv;

import ch.alpine.sophus.api.Manifold;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;

public record KrigingCoordinate(Manifold manifold, Kriging kriging, Tensor sequence) implements Sedarim {
  public static Sedarim barycentric(Manifold manifold, Sedarim sedarim, Tensor sequence) {
    return new KrigingCoordinate(manifold, Kriging.barycentric(sedarim, sequence), sequence);
  }

  @Override
  public Tensor sunder(Tensor point) {
    Tensor levers = TensorMap.of(manifold.tangentSpace(point).log(), sequence);
    return WeightingToCoordinate.of(levers).apply(kriging.estimate(point));
  }
}
