// code by jph
package ch.alpine.sophis.dv;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.Unprotect;
import ch.alpine.tensor.alg.UnitVector;
import ch.alpine.tensor.chq.AffineVectorQ;
import ch.alpine.tensor.jet.AffineAppend;
import ch.alpine.tensor.mat.MatrixQ;
import ch.alpine.tensor.mat.pi.LagrangeMultiplier;
import ch.alpine.tensor.nrm.NormalizeTotal;
import ch.alpine.tensor.sca.Chop;

enum LagrangeCoordinates {
  ;
  private static final AffineVectorQ AFFINE_Q_APPROX = new AffineVectorQ(Chop._08);

  /** @param levers
   * @param target
   * @return */
  public static Tensor of(Tensor levers, Tensor target) {
    MatrixQ.require(levers);
    Tensor eqs = TensorMap.of(AffineAppend.M1, levers);
    int d = Unprotect.dimension1Hint(levers) + 1;
    Tensor rhs = UnitVector.of(d, d - 1);
    /* least squares is required if eqs do not have max rank, which is the case
     * when the tangent space parameterization is not 1 to 1 */
    Tensor weights = LagrangeMultiplier.id_t(eqs).solve(target, rhs);
    AFFINE_Q_APPROX.require(weights); // conceptual check
    return NormalizeTotal.FUNCTION.apply(weights); // improve accuracy
  }
}
