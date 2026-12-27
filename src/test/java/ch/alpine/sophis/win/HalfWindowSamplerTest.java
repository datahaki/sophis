// code by jph
package ch.alpine.sophis.win;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.function.Function;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.chq.AffineVectorQ;
import ch.alpine.tensor.sca.win.BartlettWindow;
import ch.alpine.tensor.sca.win.HannWindow;
import ch.alpine.tensor.sca.win.WindowFunctions;

class HalfWindowSamplerTest {
  @ParameterizedTest
  @EnumSource
  void testSimple(WindowFunctions smoothingKernel) {
    Function<Integer, Tensor> function = HalfWindowSampler.of(smoothingKernel.get());
    for (int count = 1; count <= 10; ++count) {
      Tensor tensor = function.apply(count);
      assertEquals(tensor.length(), count);
      AffineVectorQ.INSTANCE.require(tensor); // , Chop._08);
    }
  }

  @Test
  void testSpecific() {
    Function<Integer, Tensor> function = HalfWindowSampler.of(BartlettWindow.FUNCTION);
    assertEquals(function.apply(1), Tensors.fromString("{1}"));
    assertEquals(function.apply(2), Tensors.fromString("{1/3, 2/3}"));
    assertEquals(function.apply(3), Tensors.fromString("{1/6, 1/3, 1/2}"));
  }

  @ParameterizedTest
  @EnumSource
  void testMemo(WindowFunctions smoothingKernel) {
    Function<Integer, Tensor> function = HalfWindowSampler.of(smoothingKernel.get());
    for (int count = 1; count <= 5; ++count) {
      Tensor val1 = function.apply(count);
      Tensor val2 = function.apply(count);
      assertTrue(val1 == val2); // equal by reference
      assertThrows(Exception.class, () -> val1.set(RealScalar.ZERO, 0));
    }
  }

  @Test
  void testZeroFail() {
    Function<Integer, Tensor> function = HalfWindowSampler.of(HannWindow.FUNCTION);
    assertThrows(Exception.class, () -> function.apply(0));
  }
}
