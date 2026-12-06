// code by jph
package ch.alpine.sophis.fit;

import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.VectorQ;
import ch.alpine.tensor.ext.ResourceData;
import ch.alpine.tensor.img.ImageResize;
import ch.alpine.tensor.io.ImageFormat;
import ch.alpine.tensor.mat.MatrixQ;

class DominantColorsTest {
  @Test
  void test() {
    BufferedImage bufferedImage = ResourceData.bufferedImage("ch/alpine/sophis/fit/gemini_nature.png");
    bufferedImage = ImageResize.DEGREE_0.of(bufferedImage, 10, 10);
    Tensor tensor = ImageFormat.from(bufferedImage);
    Tensor seeds = DominantColors.of(tensor, 5);
    MatrixQ.requireSize(seeds, 5, 4);
  }

  @Test
  void testGrayscale() {
    BufferedImage bufferedImage = ResourceData.bufferedImage("ch/alpine/sophis/fit/gemini_nature.png");
    bufferedImage = ImageResize.DEGREE_0.of(bufferedImage, 10, 10);
    Tensor tensor = ImageFormat.from(bufferedImage);
    Tensor redux = Tensors.vector(0.33, 0.33, 0.33, 0.);
    Tensor image = TensorMap.of(redux::dot, tensor, 2);
    Tensor seeds = DominantColors.of(image, 5);
    VectorQ.requireLength(seeds, 5);
  }
}
