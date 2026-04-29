import scala.io.Source
import scala.util.Try
import Data._
import scala.collection.mutable.ArrayBuffer
import scalafx.scene.input.KeyCode.I

object ObjParser {
  def parse(source: Source): Mesh =
    val vertices = ArrayBuffer[Float]()
    val faces = ArrayBuffer[Int]()
    val rawFaces = ArrayBuffer[Seq[String]]()

    // first pass
    for (line <- source.getLines()) {
      val trimmed = line.trim
      if (trimmed.nonEmpty && !trimmed.startsWith("#")) {
        val parts = trimmed.split("\\s+").toSeq // remove all useless whitespaces with regex
        parts match
          case "v"  +: coords => parse3Float(coords, vertices)
          case "vn" +: coords => // we cant (or there is no point to) use this, since we dont have access to pixel shaders
          case "f"  +: refs   => rawFaces += refs
          case _ =>
      }
    }

    // second pass
    rawFaces.map(triangulate).flatten.map { face =>
      val split = face.map(string => string.split("/").flatMap(s => Try(s.toInt - 1).toOption)) // what even is this
      val part0 = split.flatMap(_.lift(0))
      val part1 = split.flatMap(_.lift(1))
      val part2 = split.flatMap(_.lift(2))
      faces ++= (part0 ++ part1 ++ part2)
    }

    // check for vt/vn
    val (hasVt, hasVn) =
      if (rawFaces.isEmpty) (false, false)
      else detectFaceFormat(rawFaces(0).head)

    val fLayout: Layout = {
      val attrs = ArrayBuffer(Attribute("vertex", 3))
      if (hasVt) attrs += Attribute("texture", 3) // we dont even use this lol
      if (hasVn) attrs += Attribute("normal", 3)
      Layout(attrs.toList)
    }

    val vLayout = Layout(List[Attribute](Attribute("position", 3)))
    val nLayout = Layout(List[Attribute](Attribute("normal", 3)))

    val fBuffer = Buffer(fLayout, IArray.unsafeFromArray(faces.toArray))
    val vBuffer = Buffer(vLayout, IArray.unsafeFromArray(vertices.toArray))

    Mesh(vBuffer, fBuffer)
  
  private def triangulate(face: Seq[String]): Seq[Seq[String]] =
    if (face.length < 3) Seq.empty
    else (1 until face.length - 1).map(i => Seq(face(0), face(i), face(i + 1)))

  private def parse3Float(args: Seq[String], buffer: ArrayBuffer[Float]): Unit =
    args.flatMap(s => Try(s.toFloat).toOption) match
      case Seq(x, y, z, w) => buffer ++= Seq(x, y, z)
      case s @ Seq(x, y, z)  => buffer ++= s
      case _ =>

  private def detectFaceFormat(token: String): (Boolean, Boolean) =
    val slashCount = token.count(_ == '/')
    if (slashCount == 0) (false, false)
    else if (slashCount == 1) (true, false)
    else {
      val dblSlash = token.contains("//")
      if (dblSlash) (false, true) else (true, true)
    }
}
