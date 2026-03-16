package Data

opaque type Face = Int

object Face {
  def apply(index: Int): Face = index
}

extension (f: Face) {
  inline def v1(using indices: IArray[Face]): Int = indices(f * 3 + 0)
  inline def v2(using indices: IArray[Face]): Int = indices(f * 3 + 1)
  inline def v3(using indices: IArray[Face]): Int = indices(f * 3 + 2)
}
