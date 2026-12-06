// code by jph
package ch.alpine.sophis.dv;

import java.io.Serializable;
import java.util.Objects;

import ch.alpine.sophus.api.Manifold;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.nrm.NormalizeTotal;

/** use in
 * {@link MetricBiinvariant}
 * {@link UsanceBiinvariant}
 * {@link GardenBiinvariant}
 * {@link MatrixBiinvariant} */
public abstract class BiinvariantBase implements Biinvariant, Serializable {
  private final Manifold manifold;

  protected BiinvariantBase(Manifold manifold) {
    this.manifold = Objects.requireNonNull(manifold);
  }

  @Override // from Biinvariant
  public final Manifold manifold() {
    return manifold;
  }

  @Override // from Biinvariant
  public final Sedarim var_dist(ScalarUnaryOperator variogram, Tensor sequence) {
    Objects.requireNonNull(variogram);
    Sedarim sedarim = relative_distances(sequence);
    return point -> sedarim.sunder(point).maps(variogram);
  }

  @Override // from Biinvariant
  public final Sedarim weighting(ScalarUnaryOperator variogram, Tensor sequence) {
    Sedarim sedarim = var_dist(variogram, sequence);
    return point -> NormalizeTotal.FUNCTION.apply(sedarim.sunder(point));
  }

  @Override // from Biinvariant
  public Sedarim lagrainate(ScalarUnaryOperator variogram, Tensor sequence) {
    Sedarim sedarim = weighting(variogram, sequence);
    return point -> LagrangeCoordinates.of( //
        // TODO ALG levers are computed twice
        TensorMap.of(manifold.tangentSpace(point).vectorLog(), sequence), //
        sedarim.sunder(point)); // target
  }
}
