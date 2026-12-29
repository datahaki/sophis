// code by jph
package ch.alpine.sophis.api;

import java.util.List;

import ch.alpine.extern.Integers;
import ch.alpine.sophus.lie.so.So3Exponential;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.VectorQ;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.qty.UnitSystem;
import ch.alpine.tensor.sca.Mod;
import ch.alpine.tensor.sca.tri.ArcSin;
import ch.alpine.tensor.sca.tri.ArcTan;

/** Careful: not consistent with Mathematica
 * 
 * inspired by
 * <a href="https://reference.wolfram.com/language/ref/GeoPosition.html">GeoPosition</a> */
public enum GeoPosition {
  ;
  public static final Scalar EARTH_RADIUS = Quantity.of(6_378_137, "m");
  private static final Mod MOD_LON = Mod.function(Pi.TWO, Pi.VALUE.negate());
  /** @param string for example "38°20′44″N 00°46′8″W"
   * @return */
  // public static Scalar fromString(String string) {
  // throw new UnsupportedOperationException();
  // }

  /** right hand system
   * (0,0) maps to (0,0,1)
   * 
   * @param lon_lat for example {-153.55[deg], 38.2543[deg]}
   * @return vector of length 3 as point on unit sphere S^2 */
  public static Tensor of(Tensor lon_lat) {
    VectorQ.requireLength(lon_lat, 2);
    List<Tensor> list = rotationPair(lon_lat.Get(0), lon_lat.Get(1));
    return list.get(0).dot(list.get(1).get(Tensor.ALL, 2));
  }

  private static final Scalar N_ZERO = RealScalar.of(0.0);

  private static List<Tensor> rotationPair(Scalar lon, Scalar lat) {
    lon = UnitSystem.SI().apply(lon);
    Tensor rot2 = So3Exponential.vectorExp(Tensors.of(N_ZERO, lon, N_ZERO));
    lat = UnitSystem.SI().apply(lat);
    Tensor rot1 = So3Exponential.vectorExp(Tensors.of(lat.negate(), N_ZERO, N_ZERO));
    return List.of(rot2, rot1);
  }

  /** @param lon
   * @param lat
   * @return */
  public static Tensor rotation(Scalar lon, Scalar lat) {
    List<Tensor> list = rotationPair(lon, lat);
    return list.get(0).dot(list.get(1));
  }

  /** Careful:
   * function does not check input to have valid norm
   * 
   * @param xyz on S^2, i.e. 2-norm(xyz) == 1
   * @return */
  public static Tensor toLonLat(Tensor xyz) {
    Integers.requireEquals(xyz.length(), 3);
    Scalar x = xyz.Get(0);
    Scalar y = xyz.Get(1);
    Scalar z = xyz.Get(2);
    Scalar lon = MOD_LON.apply(ArcTan.of(z, x));
    Scalar lat = ArcSin.FUNCTION.apply(y);
    return Tensor.wrap(List.of(lon, lat));
  }
}
