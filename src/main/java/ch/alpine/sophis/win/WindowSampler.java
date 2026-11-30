// code by jph
package ch.alpine.sophis.win;

import java.io.Serializable;
import java.util.function.Function;

import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.ext.Integers;
import ch.alpine.tensor.io.MathematicaFormat;
import ch.alpine.tensor.nrm.NormalizeTotal;
import ch.alpine.tensor.sca.Chop;

public abstract class WindowSampler implements Function<Integer, Tensor>, Serializable {
  private final ScalarUnaryOperator windowFunction;
  private final boolean skipHalf;

  /** @param windowFunction for evaluation in the interval [-1/2, +1/2] */
  protected WindowSampler(ScalarUnaryOperator windowFunction) {
    this.windowFunction = windowFunction;
    skipHalf = Chop._03.isZero(windowFunction.apply(Rational.HALF));
  }

  @Override // from IntegerTensorFunction
  public final Tensor apply(Integer length) {
    return 1 == Integers.requirePositive(length) //
        ? Tensors.of(RealScalar.ONE).unmodifiable()
        : NormalizeTotal.FUNCTION.apply(samples(length)).unmodifiable();
  }

  public final boolean skipHalf() {
    return skipHalf;
  }

  public abstract Tensor domain(int length);

  /** @param length 2 or greater
   * @return vector of weights of given length, not normalized */
  protected final Tensor samples(int length) {
    return domain(length).maps(windowFunction);
  }

  protected abstract String title();

  @Override
  public final String toString() {
    return MathematicaFormat.concise("WindowSampler", title(), windowFunction, skipHalf());
  }
}
