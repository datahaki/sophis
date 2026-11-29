// code by gjoel, jph
package ch.alpine.sophis.itp;

import java.io.Serializable;
import java.util.Objects;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.VectorQ;
import ch.alpine.tensor.itp.AbstractInterpolation;
import ch.alpine.tensor.itp.BinaryAverage;
import ch.alpine.tensor.itp.Interpolation;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.Floor;

/** univariate geodesic interpolation
 * 
 * for bivariate or higher interpolation use {@link BiinvariantMeanInterpolation} */
public class GeodesicInterpolation extends AbstractInterpolation implements Serializable {
  /** @param binaryAverage
   * @param tensor
   * @return interpolation function for scalars from the interval [0, tensor.length() - 1] */
  public static Interpolation of(BinaryAverage binaryAverage, Tensor tensor) {
    return new GeodesicInterpolation( //
        Objects.requireNonNull(binaryAverage), //
        Objects.requireNonNull(tensor));
  }

  // ---
  private final BinaryAverage binaryAverage;
  private final Tensor tensor;
  private final CoordinateBoundingBox cbb;

  private GeodesicInterpolation(BinaryAverage binaryAverage, Tensor tensor) {
    this.binaryAverage = binaryAverage;
    this.tensor = tensor;
    Clip clip = Clips.positive(tensor.length() - 1);
    cbb = CoordinateBoundingBox.of(clip);
  }

  @Override // from Interpolation
  public Tensor get(Tensor index) {
    return at(VectorQ.requireLength(index, 1).Get(0));
  }

  @Override // from Interpolation
  public Tensor at(Scalar index) {
    Scalar floor = Floor.FUNCTION.apply(index);
    Scalar remain = index.subtract(floor);
    int below = floor.number().intValue();
    if (Scalars.isZero(remain))
      return tensor.get(below);
    return binaryAverage.split( //
        tensor.get(below), //
        tensor.get(below + 1), //
        remain);
  }

  @Override
  public CoordinateBoundingBox domain() {
    return cbb;
  }
}
