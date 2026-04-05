package Data

case class FBuffer(layout: Layout, data: IArray[Int]) {
  val size = data.length / layout.stride
}
opaque type Face = Int

object Face {
  def apply(index: Int): Face = index
}

extension (f: Face) {
  inline def v1(using indices: IArray[Face]): Int = indices(f + 0)
  inline def v2(using indices: IArray[Face]): Int = indices(f + 1)
  inline def v3(using indices: IArray[Face]): Int = indices(f + 2)
}
