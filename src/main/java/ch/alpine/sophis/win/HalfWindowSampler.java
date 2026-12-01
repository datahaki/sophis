// code by ob
package ch.alpine.sophis.win;

import java.util.function.Function;

import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Drop;
import ch.alpine.tensor.alg.Subdivide;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.ext.Cache;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

/** samples a given window function uniformly in the interval [-1/2, 0] */
public class HalfWindowSampler extends WindowSampler {
  private static final int CACHE_SIZE = 32;
  private static final Clip CLIP = Clips.interval(Rational.HALF.negate(), RealScalar.ZERO);

  /** @param windowFunction for evaluation in the interval [-1/2, 0] */
  public static Function<Integer, Tensor> of(ScalarUnaryOperator windowFunction) {
    return Cache.of(new HalfWindowSampler(windowFunction), CACHE_SIZE);
  }

  public HalfWindowSampler(ScalarUnaryOperator windowFunction) {
    super(windowFunction);
  }

  @Override
  public Tensor domain(int length) {
    return skipHalf() //
        ? Drop.HEAD.of(Subdivide.increasing(CLIP, length), 1)
        : Subdivide.increasing(CLIP, length - 1);
  }

  @Override
  protected String title() {
    return "HALF";
  }
}
