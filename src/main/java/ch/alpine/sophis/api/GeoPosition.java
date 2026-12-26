// code by jph
package ch.alpine.sophis.api;

import ch.alpine.sophus.lie.so.So3Exponential;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.UnitVector;
import ch.alpine.tensor.alg.VectorQ;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.qty.UnitSystem;

/** Careful: not consistent with Mathematica
 * 
 * inspired by
 * <a href="https://reference.wolfram.com/language/ref/GeoPosition.html">GeoPosition</a> */
public enum GeoPosition {
  ;
  public static final Scalar EARTH_RADIUS = Quantity.of(6_378_137, "m");

  /** @param string for example "38°20′44″N 00°46′8″W"
   * @return */
  public static Scalar fromString(String string) {
    throw new UnsupportedOperationException();
  }

  /** right hand system
   * (0,0) maps to (0,0,1)
   * 
   * @param lon_lat for example {-153.55[deg], 38.2543[deg]}
   * @return vector of length 3 as point on unit sphere S^2 */
  public static Tensor of(Tensor lon_lat) {
    VectorQ.requireLength(lon_lat, 2);
    return rotation(lon_lat.Get(0), lon_lat.Get(1)).dot(UnitVector.of(3, 2));
  }

  /** @param lon
   * @param lat
   * @return */
  public static Tensor rotation(Scalar lon, Scalar lat) {
    lon = UnitSystem.SI().apply(lon);
    Tensor rot2 = So3Exponential.vectorExp(Tensors.of(lon.zero(), lon, lon.zero()));
    lat = UnitSystem.SI().apply(lat);
    Tensor rot1 = So3Exponential.vectorExp(Tensors.of(lat.negate(), lat.zero(), lat.zero()));
    return rot2.dot(rot1);
  }
}
