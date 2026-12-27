// code by jph
package ch.alpine.sophis.dv;

import ch.alpine.sophis.api.Genesis;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.Unprotect;
import ch.alpine.tensor.alg.UnitVector;
import ch.alpine.tensor.chq.AffineVectorQ;
import ch.alpine.tensor.jet.AffineAppend;
import ch.alpine.tensor.mat.MatrixQ;
import ch.alpine.tensor.mat.TransposeMatrixDot;
import ch.alpine.tensor.mat.cd.LDLDecomposition;
import ch.alpine.tensor.nrm.NormalizeTotal;
import ch.alpine.tensor.sca.Chop;

/** Reference:
 * "Affine generalised barycentric coordinates"
 * by S. Waldron, Jaen Journal on Approximation, 3(2):209-226, 2011
 * 
 * Our implementation makes use of the fact that the n weights are an
 * affine linear combination (encoded by the coefficient vector z of
 * length d+1) in the lever coordinates:
 * weights == [levers | ones] . z */
public enum AffineCoordinate implements Genesis {
  INSTANCE;

  @Override // from Genesis
  public Tensor origin(Tensor levers) {
    MatrixQ.require(levers);
    Tensor x = TensorMap.of(AffineAppend.M1, levers);
    int d = Unprotect.dimension1Hint(levers);
    Tensor u = UnitVector.of(d + 1, d);
    Tensor matrix = TransposeMatrixDot.self(x);
    Tensor z = LDLDecomposition.of(matrix).solve(u);
    Tensor weights = x.dot(z);
    // typically the sum of the weights is already quite close to 1
    // because the system of equations was setup that way
    new AffineVectorQ(Chop._08).require(weights);
    return NormalizeTotal.FUNCTION.apply(weights);
  }
}
