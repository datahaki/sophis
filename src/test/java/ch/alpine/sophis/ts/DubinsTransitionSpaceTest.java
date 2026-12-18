// code by gjoel
package ch.alpine.sophis.ts;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import ch.alpine.extern.Serialization;
import ch.alpine.sophis.crv.dub.DubinsPathComparators;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Last;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.qty.Quantity;

class DubinsTransitionSpaceTest {
  @Test
  void testLengthUnitless() {
    Tensor start = Tensors.fromString("{1, 2}").append(Pi.HALF);
    Tensor end = Tensors.fromString("{2, 6, 0}");
    Transition transition = Serialization.copy(new DubinsTransitionSpace(RealScalar.ONE, DubinsPathComparators.LENGTH).connect(start, end));
    assertEquals(RealScalar.of(3).add(Pi.HALF), transition.length());
    assertEquals(start, transition.start());
    assertEquals(end, transition.end());
  }

  @Test
  void testLengthUnits() {
    Tensor start = Tensors.fromString("{1[m], 2[m]}").append(Pi.HALF);
    Tensor end = Tensors.fromString("{2[m], 6[m], 0}");
    Transition transition = new DubinsTransitionSpace(Quantity.of(1, "m"), DubinsPathComparators.LENGTH).connect(start, end);
    assertEquals(Quantity.of(3 + Math.PI / 2, "m"), transition.length());
    assertEquals(start, transition.start());
    assertEquals(end, transition.end());
  }

  @Test
  void testSamples() {
    Tensor start = Tensors.fromString("{2, 1, 0}");
    Tensor end = Tensors.fromString("{6, 1, 0}");
    TransitionSpace transitionSpace = new DubinsTransitionSpace(RealScalar.ONE, DubinsPathComparators.LENGTH);
    Transition transition = transitionSpace.connect(start, end);
    {
      Scalar res = Rational.HALF;
      Tensor samples = transition.sampled(res);
      assertEquals(8, samples.length());
      assertNotSame(start, samples.get(0));
      assertEquals(end, Last.of(samples));
    }
    // {
    // Tensor samples = transition.sampled(8);
    // assertEquals(8, samples.length());
    // assertNotSame(start, samples.get(0));
    // assertEquals(end, Last.of(samples));
    // }
  }

  @Test
  void testWrap() {
    Tensor start = Tensors.fromString("{2, 1, 0}");
    Tensor end = Tensors.fromString("{6, 1, 0}");
    TransitionSpace transitionSpace = new DubinsTransitionSpace(RealScalar.ONE, DubinsPathComparators.LENGTH);
    Transition transition = transitionSpace.connect(start, end);
    {
      Scalar res = Rational.HALF;
      TransitionWrap wrap = transition.wrapped(res);
      assertEquals(8, wrap.samples().length());
      assertNotSame(start, wrap.samples().get(0));
      assertEquals(end, Last.of(wrap.samples()));
      wrap.spacing().forEach(s -> assertEquals(res, s));
    }
    // {
    // TransitionWrap wrap = transition.wrapped(8);
    // assertEquals(8, wrap.samples().length());
    // assertNotSame(start, wrap.samples().get(0));
    // assertEquals(end, Last.of(wrap.samples()));
    // wrap.spacing().stream().forEach(s -> assertEquals(res, s));
    // }
  }

  @Test
  void testRadiusFail() {
    assertThrows(Exception.class, () -> new DubinsTransitionSpace(RealScalar.of(0.0), DubinsPathComparators.LENGTH));
    assertThrows(Exception.class, () -> new DubinsTransitionSpace(RealScalar.of(-0.1), DubinsPathComparators.LENGTH));
  }

  @Test
  void testComparatorFail() {
    assertDoesNotThrow(() -> new DubinsTransitionSpace(RealScalar.of(1.0), DubinsPathComparators.LENGTH));
    assertThrows(Exception.class, () -> new DubinsTransitionSpace(RealScalar.of(1.0), null));
  }
}
