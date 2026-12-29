// code by jph
package ch.alpine.sophis.api;

import org.junit.jupiter.api.Test;

import ch.alpine.sophus.hs.s.Sphere;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.api.TensorUnaryOperator;
import ch.alpine.tensor.mat.Tolerance;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.opt.nd.BoxRandomSample;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.pdf.RandomSample;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.NormalDistribution;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.qty.UnitSystem;
import ch.alpine.tensor.sca.Clips;

class GeoPositionTest {
  @Test
  void testSimple() {
    UnitSystem.SI().apply(Quantity.of(180, "deg"));
    Tensor vec = GeoPosition.of(Tensors.fromString("{23[deg], -126[deg]}"));
    new Sphere(2).isPointQ().require(vec);
  }

  @Test
  void testRandom() {
    Tensor ps = RandomVariate.of(NormalDistribution.standard(), 30, 2);
    TensorUnaryOperator op = GeoPosition::of;
    TensorMap.of(op, ps);
  }

  @Test
  void testRandomXYZ() {
    CoordinateBoundingBox cbb = CoordinateBoundingBox.of( //
        Clips.absolute(Pi.VALUE), //
        Clips.absolute(Pi.HALF));
    BoxRandomSample boxRandomSample = new BoxRandomSample(cbb);
    int n = 30;
    Tensor lls = RandomSample.of(boxRandomSample, n);
    Tensor s2 = TensorMap.of(GeoPosition::of, lls);
    Tensor llb = TensorMap.of(GeoPosition::toLonLat, s2);
    Tolerance.CHOP.requireClose(lls, llb);
  }
}
