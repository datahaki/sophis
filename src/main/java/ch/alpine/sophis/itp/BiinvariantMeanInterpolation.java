// code by jph
package ch.alpine.sophis.itp;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import ch.alpine.sophus.bm.BiinvariantMean;
import ch.alpine.sophus.bm.LinearBiinvariantMean;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Dimensions;
import ch.alpine.tensor.alg.Flatten;
import ch.alpine.tensor.io.Primitives;
import ch.alpine.tensor.itp.AbstractInterpolation;
import ch.alpine.tensor.itp.Interpolation;
import ch.alpine.tensor.itp.LinearInterpolation;
import ch.alpine.tensor.lie.TensorProduct;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.Floor;

/** In general, the function {@link #get(Tensor)} has to be called with exactly the number
 * of indices as correspond to the number of grid dimensions provided in given tensor.
 * 
 * Hint:
 * for {@link LinearBiinvariantMean} the interpolation is identical to {@link LinearInterpolation} */
class BiinvariantMeanInterpolation extends AbstractInterpolation implements Serializable {
  /** @param biinvariantMean
   * @param tensor
   * @return */
  public static Interpolation of(BiinvariantMean biinvariantMean, Tensor tensor) {
    return new BiinvariantMeanInterpolation(Objects.requireNonNull(biinvariantMean), tensor);
  }

  // ---
  private final BiinvariantMean biinvariantMean;
  private final Tensor tensor;
  private final CoordinateBoundingBox cbb;

  private BiinvariantMeanInterpolation(BiinvariantMean biinvariantMean, Tensor tensor) {
    this.biinvariantMean = biinvariantMean;
    this.tensor = tensor;
    cbb = CoordinateBoundingBox.of(Dimensions.of(tensor).stream() //
        .map(i -> i - 1) //
        .map(Clips::positive));
  }

  @Override // from Interpolation
  public Tensor get(Tensor index) {
    // TODO ALG implementation fails when any entry in index corresponds to exactly
    // the length of tensor in the respective dimensions
    int n = index.length();
    Tensor findex = index.maps(Floor.FUNCTION);
    Tensor weights = Flatten.of(index.subtract(findex).stream() //
        .map(scalar -> Tensors.of(RealScalar.ONE.subtract(scalar), scalar)) //
        .reduce(TensorProduct::of) //
        .orElseThrow(), n - 1);
    List<Integer> fromIndex = Primitives.toListInteger(findex);
    List<Integer> dimensions = Collections.nCopies(n, 2);
    Tensor sequence = Flatten.of(tensor.block(fromIndex, dimensions), n - 1);
    return biinvariantMean.mean(sequence, weights);
  }

  @Override // from Interpolation
  public Tensor at(Scalar index) {
    Scalar floor = Floor.FUNCTION.apply(index);
    Scalar remain = index.subtract(floor);
    int below = floor.number().intValue();
    if (Scalars.isZero(remain))
      return tensor.get(below);
    return biinvariantMean.mean( //
        tensor.block(List.of(below), List.of(2)), // sequence
        Tensors.of(RealScalar.ONE.subtract(remain), remain));
  }

  @Override
  public CoordinateBoundingBox domain() {
    return cbb;
  }
}
