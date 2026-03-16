package Data

case class VAttribute(name: String, size: Int)

case class VLayout(attributes: List[VAttribute]) {
  val stride: Int = attributes.map(_.size).sum

  def offsetOf(name: String): Int = {
    attributes.takeWhile(_.name != name).map(_.size).sum
  }
}

case class VBuffer(layout: VLayout, data: IArray[Vertex]) {
  val size = data.length / layout.stride
}
case class IBuffer(indices: IArray[Face])

opaque type Vertex = Int

object Vertex {
  def apply(index: Int): Vertex = index
}

extension (v: Vertex) {
  inline def _x(using data: IArray[Vertex])(posOffset: Int): Float = data(v + posOffset + 0)
  inline def _y(using data: IArray[Vertex])(posOffset: Int): Float = data(v + posOffset + 1)
  inline def _z(using data: IArray[Vertex])(posOffset: Int): Float = data(v + posOffset + 2)
}
