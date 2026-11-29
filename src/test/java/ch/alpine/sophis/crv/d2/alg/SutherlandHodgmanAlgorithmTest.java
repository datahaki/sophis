// code by jph
package ch.alpine.sophis.crv.d2.alg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Random;
import java.util.random.RandomGenerator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ch.alpine.sophis.crv.d2.PolyclipResult;
import ch.alpine.sophis.hull.d2.ConvexHull2D;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Array;
import ch.alpine.tensor.alg.Reverse;
import ch.alpine.tensor.chq.ExactTensorQ;
import ch.alpine.tensor.lie.rot.CirclePoints;
import ch.alpine.tensor.lie.rot.RotationMatrix;
import ch.alpine.tensor.mat.HilbertMatrix;
import ch.alpine.tensor.pdf.Distribution;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.NormalDistribution;
import ch.alpine.tensor.pdf.c.UniformDistribution;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.red.EqualsReduce;
import ch.alpine.tensor.sca.Clips;

class SutherlandHodgmanAlgorithmTest {
  // the examples show that the algo is not symmetric A cap B != B cap A
  @Test
  void testSingle() {
    Tensor clip = Array.zeros(1, 2);
    PolyclipResult polyclipResult = SutherlandHodgmanAlgorithm.of(clip).apply(CirclePoints.of(4));
    assertEquals(polyclipResult.tensor(), Tensors.empty());
  }

  @Test
  void testSingle2() {
    Tensor clip = Array.zeros(1, 2);
    PolyclipResult polyclipResult = SutherlandHodgmanAlgorithm.of(CirclePoints.of(4)).apply(clip);
    assertEquals(polyclipResult.tensor(), clip);
  }

  @Test
  void testQuantity() {
    RandomGenerator randomGenerator = new Random(3);
    Distribution distribution = UniformDistribution.of(Clips.absolute(Quantity.of(2, "m")));
    for (int count = 0; count < 10; ++count) {
      Tensor tensor = RandomVariate.of(distribution, randomGenerator, 6, 2);
      PolyclipResult polyclipResult = //
          SutherlandHodgmanAlgorithm.of(CirclePoints.of(3 + count).maps(s -> Quantity.of(s, "m"))) //
              .apply(tensor);
      Tensor tensor2 = polyclipResult.tensor();
      EqualsReduce.A0.apply(tensor2);
    }
  }

  @Test
  void testFail() {
    assertThrows(Exception.class, () -> SutherlandHodgmanAlgorithm.of(HilbertMatrix.of(2, 3)));
  }

  @Test
  void testLine() {
    Tensor tensor = SutherlandHodgmanAlgorithm.intersection( //
        Tensors.vector(1, 0), //
        Tensors.vector(2, 0), //
        Tensors.vector(3, 3), //
        Tensors.vector(3, 2));
    assertEquals(tensor, Tensors.vector(3, 0));
    ExactTensorQ.require(tensor);
  }

  @Test
  void testSingular() {
    assertThrows(Exception.class, () -> SutherlandHodgmanAlgorithm.intersection( //
        Tensors.vector(1, 0), //
        Tensors.vector(2, 0), //
        Tensors.vector(4, 0), //
        Tensors.vector(9, 0)));
  }

  @ParameterizedTest
  @ValueSource(ints = { 20, 25, 30, 40 })
  void testNonConvexFail(int n) {
    Tensor poly = RandomVariate.of(NormalDistribution.standard(), n, 2);
    assertThrows(Exception.class, () -> SutherlandHodgmanAlgorithm.of(poly));
    Tensor conv = ConvexHull2D.of(poly.dot(RotationMatrix.of(0.1)));
    SutherlandHodgmanAlgorithm.of(conv).apply(poly);
    SutherlandHodgmanAlgorithm.of(Reverse.of(conv)).apply(poly);
  }
}
