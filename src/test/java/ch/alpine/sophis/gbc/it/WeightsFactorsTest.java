// code by jph
package ch.alpine.sophis.gbc.it;

import org.junit.jupiter.api.Test;

import ch.alpine.extern.Serialization;
import ch.alpine.tensor.Tensors;

class WeightsFactorsTest {
  @Test
  void test() {
    WeightsFactors weightsFactors = new WeightsFactors(Tensors.empty(), Tensors.empty());
    Serialization.copy(weightsFactors);
  }
}
