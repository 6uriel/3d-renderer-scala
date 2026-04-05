package Data

case class Attribute(name: String, size: Int)

case class Layout(attributes: List[Attribute]) {
  val stride: Int = attributes.map(_.size).sum

  def offsetOf(name: String): Int = {
    attributes.takeWhile(_.name != name).map(_.size).sum
  }
}

case class VBuffer(layout: Layout, data: IArray[Float]) {
  val size = data.length / layout.stride
}

opaque type Vertex = Int

object Vertex {
  def apply(index: Int): Vertex = index
}

extension (v: Vertex) {
  inline def vx(using data: IArray[Float])(posOffset: Int): Float = data(v + posOffset + 0)
  inline def vy(using data: IArray[Float])(posOffset: Int): Float = data(v + posOffset + 1)
  inline def vz(using data: IArray[Float])(posOffset: Int): Float = data(v + posOffset + 2)
}
