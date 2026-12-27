// code by jph
package ch.alpine.sophis.ref.d2;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.chq.AffineVectorQ;
import ch.alpine.tensor.sca.Chop;

class DooSabinWeightsTest {
  @Test
  void testSimple() {
    for (int n = 3; n <= 12; ++n) {
      Tensor w = DooSabinWeights.INSTANCE.apply(n);
      AffineVectorQ.INSTANCE.require(w);
      Chop._12.requireClose(w, DooSabinWeights.numeric(n));
    }
  }
}
