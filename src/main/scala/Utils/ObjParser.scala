import scala.io.Source
import scala.util.Try
import Data._
import scala.collection.mutable.ArrayBuffer

class ObjParser:
  def parse(source: Source): Mesh =
    val vertices = ArrayBuffer[Float]()
    val faces = ArrayBuffer[Int]()

    def parseVertex(args: Seq[String]): Unit =
      args.flatMap(s => Try(s.toFloat).toOption) match
        // case Seq(x, y, z, w) => addVertex(x, y, z, w)
        case s @ Seq(vx, vy, vz)    => vertices ++= s
        case _ =>

    def parseFace(args: Seq[String]): Unit =
      args.flatMap(s => Try(s.toInt).toOption) match
        // case Seq(x, y, z, w) => addVertex(x, y, z, w)
        case s @ Seq(v1, v2, v3)    => faces ++= Seq(v1 - 1, v2 - 1, v3 - 1)
        case _ =>

    for line <- source.getLines() do
      val trimmed = line.trim
      if trimmed.nonEmpty && !trimmed.startsWith("#") then
        val parts = trimmed.split("\\s+").toSeq // regex for all white spaces
        parts match
          case "v"  +: coords => parseVertex(coords)
          case "vn" +: coords => //TODO
          case "f"  +: refs   => parseFace(refs)
          case _ =>

    val vLayout = Layout(List[Attribute](
      Attribute("position", 3)
    ))
    val vBuffer = VBuffer(vLayout, IArray.unsafeFromArray(vertices.toArray))

    val fLayout = Layout(List[Attribute](
      Attribute("face", 3)
    ))
    val fBuffer = FBuffer(fLayout, IArray.unsafeFromArray(faces.toArray))

    Mesh(vBuffer, fBuffer)

