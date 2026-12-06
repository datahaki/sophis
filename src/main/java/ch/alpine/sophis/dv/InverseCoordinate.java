// code by jph
package ch.alpine.sophis.dv;

import ch.alpine.sophus.api.Manifold;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.mat.SymmetricMatrixQ;
import ch.alpine.tensor.mat.re.Inverse;

public class InverseCoordinate implements Sedarim {
  private final Manifold manifold;
  private final Sedarim sedarim;
  private final Tensor weights;
  private final Tensor sequence;

  /** @param hsDesign
   * @param sedarim
   * @param sequence */
  public InverseCoordinate(Manifold manifold, Sedarim sedarim, Tensor sequence) {
    this.manifold = manifold;
    this.sedarim = sedarim;
    Tensor vardst = SymmetricMatrixQ.INSTANCE.require(TensorMap.of(sedarim.sunder(), sequence));
    weights = Inverse.of(vardst);
    this.sequence = sequence;
  }

  @Override
  public Tensor sunder(Tensor point) {
    Tensor levers = TensorMap.of(manifold.tangentSpace(point).vectorLog(), sequence);
    return WeightingToCoordinate.of(levers).apply(sedarim.sunder(point).dot(weights));
  }
}
