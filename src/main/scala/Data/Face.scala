package Data

opaque type Face = Int

object Face {
  def apply(index: Int): Face = index
}

extension (f: Face) {
  inline def v1(using indices: IArray[Face])(using vertexOffset: Int): Int = indices(f + vertexOffset + 0)
  inline def v2(using indices: IArray[Face])(using vertexOffset: Int): Int = indices(f + vertexOffset + 1)
  inline def v3(using indices: IArray[Face])(using vertexOffset: Int): Int = indices(f + vertexOffset + 2)
}
