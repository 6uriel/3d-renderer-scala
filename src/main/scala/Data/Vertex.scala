package Data

case class Attribute(name: String, size: Int)

case class Layout(attributes: List[Attribute]) {
  val stride: Int = attributes.map(_.size).sum

  // pre-calculate offsets once
  private val offsets: Map[String, Int] =
    var current = 0
    attributes.map { a =>
      val entry = a.name -> current
      current += a.size
      entry
    }.toMap

  def offsetOf(name: String): Int = offsets.getOrElse(name, -1)
}

case class Buffer[T](layout: Layout, data: IArray[T]) {
  val size = data.length / layout.stride
}

opaque type Vertex = Int

object Vertex {
  def apply(index: Int): Vertex = index
}

extension (v: Vertex) {
  inline def vx(using data: IArray[Float])(using posOffset: Int): Float = data(v + posOffset + 0)
  inline def vy(using data: IArray[Float])(using posOffset: Int): Float = data(v + posOffset + 1)
  inline def vz(using data: IArray[Float])(using posOffset: Int): Float = data(v + posOffset + 2)
}
