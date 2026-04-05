import scala.io.Source
import scala.util.Try
import Data._
import scala.collection.mutable.ArrayBuffer

object ObjParser:
  def parse(source: Source): Mesh = {
    val vertices = ArrayBuffer[Float]()
    val faces = ArrayBuffer[Int]()
    val rawFaces = ArrayBuffer[Seq[String]]()

    // first pass
    for line <- source.getLines() do
      val trimmed = line.trim
      if trimmed.nonEmpty && !trimmed.startsWith("#") then
        val parts = trimmed.split("\\s+").toSeq
        parts match
          case "v"  +: coords => parseVertex(coords, vertices)
          case "vn" +: coords => //TODO
          case "f"  +: refs   => rawFaces += refs
          case _ =>

    // check for vt/vn
    val (hasVt, hasVn) =
      if (rawFaces.isEmpty) (false, false)
      else detectFaceFormat(rawFaces(0).head)

    val fLayout: Layout = {
      val attrs = ArrayBuffer(Attribute("v", 3))
      if (hasVt) attrs += Attribute("vt", 3)
      if (hasVn) attrs += Attribute("vn", 3)
      Layout(attrs.toList)
    }

    // second pass
    rawFaces.map(triangulate).flatten.map { face =>
      val split = face.map(string => string.split("/").flatMap(s => Try(s.toInt - 1).toOption))
      val part0 = split.flatMap(_.lift(0))
      val part1 = split.flatMap(_.lift(1))
      val part2 = split.flatMap(_.lift(2))
      faces ++= (part0 ++ part1 ++ part2)
    }

    val vLayout = Layout(List[Attribute](Attribute("position", 3)))

    val vBuffer = VBuffer(vLayout, IArray.unsafeFromArray(vertices.toArray))
    val fBuffer = FBuffer(fLayout, IArray.unsafeFromArray(faces.toArray))

    Mesh(vBuffer, fBuffer)
  }
  
  private def triangulate(face: Seq[String]): Seq[Seq[String]] =
    if (face.length < 3) Seq.empty
      else (1 until face.length - 1).map(i => Seq(face(0), face(i), face(i + 1)))

  private def parseVertex(args: Seq[String], vertices: ArrayBuffer[Float]): Unit =
    args.flatMap(s => Try(s.toFloat).toOption) match
      case Seq(x, y, z, w) => vertices ++= Seq(x, y, z)
      case s @ Seq(x, y, z)  => vertices ++= s
      case _ =>

  private def detectFaceFormat(token: String): (Boolean, Boolean) = {
    val slashCount = token.count(_ == '/')
    if (slashCount == 0) (false, false)
    else if (slashCount == 1) (true, false)
    else 
      val dblSlash = token.contains("//")
      if (dblSlash) (false, true) else (true, true)
  }

