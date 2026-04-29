import Vector._
import Matrix._
import Data._
import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.paint.Color
import scala.collection.parallel.CollectionConverters._
import java.util.concurrent.atomic.AtomicInteger


object Renderer {
  // pre-allocation
  val size = 1024
  private val xBuf = new Array[Double](3)
  private val yBuf = new Array[Double](3)

  private var spX = new Array[Double](size)
  private var spY = new Array[Double](size)
  private var spZ = new Array[Double](size)

  private var wpX = new Array[Float](size)
  private var wpY = new Array[Float](size)
  private var wpZ = new Array[Float](size)

  private var indices   = new Array[java.lang.Integer](size)
  private var resultBuf = new Array[Double](size * 12)

  val camera = CameraController
  val settings = SettingsController

  // similar resizing logic as ArrayBuffer, we pre-allocate and resize only when needed.
  private def ensureCapacity(vertexCount: Int, faceCount: Int): Unit =
    if (spX.length < vertexCount) {
      spX = new Array[Double](vertexCount)
      spY = new Array[Double](vertexCount)
      spZ = new Array[Double](vertexCount)
      wpX = new Array[Float](vertexCount)
      wpY = new Array[Float](vertexCount)
      wpZ = new Array[Float](vertexCount)
    }
    val resultSize = faceCount * 12
    if (resultBuf.length < resultSize) {
      resultBuf = new Array[Double](resultSize)
      indices   = new Array[java.lang.Integer](faceCount)
    }

  def render(mesh: Mesh, draw: (Array[Double], Array[Double], Vector3) => Unit, width: Float, height: Float) =
    val vBuffer = mesh.vBuffer
    val fBuffer = mesh.fBuffer

    val posOffset: Int = vBuffer.layout.offsetOf("position")
    val vertexOffset: Int = fBuffer.layout.offsetOf("vertex")

    ensureCapacity(vBuffer.size, fBuffer.size)

    // mega matrix
    val modelMatrix = Matrix4.identity
    val viewMatrix = Matrix4.lookAt(camera.cameraPos, camera.pivot, camera.worldUp)
    val projMatrix = Matrix4.perspective(Math.toRadians(45).toFloat, width/height, 0.1f, 100f)

    val mvpMatrix = projMatrix * viewMatrix * modelMatrix

    // translation
    given IArray[Float] = vBuffer.data

    (0 until vBuffer.size).toArray.par.foreach {i => // parallelism
      val vertex: Vertex = Vertex(i * vBuffer.layout.stride)

      val vx: Float = vertex.vx(posOffset)
      val vy: Float = vertex.vy(posOffset)
      val vz: Float = vertex.vz(posOffset)

      val pos = mvpMatrix.project(vx, vy, vz)

      // screen space
      spX(i) = ((pos.x + 1.0f) * width / 2.0f)
      spY(i) = ((1.0f - pos.y) * height / 2.0f)
      spZ(i) = pos.z // this is depth (later used in sorting)

      // world space
      val world = modelMatrix.project(vx, vy, vz)
      wpX(i) = world.x
      wpY(i) = world.y
      wpZ(i) = world.z
    }

    // projection
    given IArray[Int] = fBuffer.data

    // we flat pack per visible face: x0,x1,x2, y0,y1,y2, z0,z1,z2, nx,ny,nz
    val stride    = 12
    val count     = new AtomicInteger(0)

    (0 until fBuffer.size).toArray.par.foreach { f => // same thing here
      val face = Face(f * fBuffer.layout.stride)
      val i1 = face.v1(vertexOffset)
      val i2 = face.v2(vertexOffset)
      val i3 = face.v3(vertexOffset)

      // calculate the face (average) normal
      val ax = wpX(i2) - wpX(i1); val ay = wpY(i2) - wpY(i1); val az = wpZ(i2) - wpZ(i1)
      val bx = wpX(i3) - wpX(i1); val by = wpY(i3) - wpY(i1); val bz = wpZ(i3) - wpZ(i1)
      val nx = ay * bz - az * by
      val ny = az * bx - ax * bz
      val nz = ax * by - ay * bx
      val len = Math.sqrt(nx * nx + ny * ny + nz * nz).toFloat
      val fnx = if len > 0f then nx / len else 0f
      val fny = if len > 0f then ny / len else 1f
      val fnz = if len > 0f then nz / len else 0f

      // backface culling
      val visible = !settings.backface ||
        (spX(i2) - spX(i1)) * (spY(i3) - spY(i1)) -
        (spY(i2) - spY(i1)) * (spX(i3) - spX(i1)) < 0

      if (visible) { // only add the ones that we render
        val slot = count.getAndIncrement() * stride // 
        resultBuf(slot + 0) = spX(i1); resultBuf(slot + 1) = spX(i2); resultBuf(slot + 2) = spX(i3)
        resultBuf(slot + 3) = spY(i1); resultBuf(slot + 4) = spY(i2); resultBuf(slot + 5) = spY(i3)
        resultBuf(slot + 6) = spZ(i1); resultBuf(slot + 7) = spZ(i2); resultBuf(slot + 8) = spZ(i3)
        resultBuf(slot + 9) = fnx;     resultBuf(slot + 10) = fny;    resultBuf(slot + 11) = fnz
      }
    }

    val faceCount = count.get()

    // sort an index array since resultBuf is flat packed
    // here we reset
    java.util.Arrays.setAll(indices, identity(_))  // fills indices(i) = i

    // sort them by average z of each face (painters algorithm)
    // we use java's sort since scala doesnt have a "in-place" implementation of sort that gives the option to choose a range (.sortInPlaceWith doesnt)
    // this is also why our indices array's type is java.lang.Integer
    java.util.Arrays.sort(indices, 0, faceCount, (a: java.lang.Integer, b: java.lang.Integer) =>
      val zA = (resultBuf(a * stride + 6) + resultBuf(a * stride + 7) + resultBuf(a * stride + 8)) / 3.0
      val zB = (resultBuf(b * stride + 6) + resultBuf(b * stride + 7) + resultBuf(b * stride + 8)) / 3.0
      java.lang.Double.compare(zB, zA)
    )

    // draw in sorted order
    var i = 0
    while i < faceCount do
      val base = indices(i) * stride
      xBuf(0) = resultBuf(base);     xBuf(1) = resultBuf(base + 1); xBuf(2) = resultBuf(base + 2)
      yBuf(0) = resultBuf(base + 3); yBuf(1) = resultBuf(base + 4); yBuf(2) = resultBuf(base + 5)
      val fn = Vector3(resultBuf(base + 9).toFloat, resultBuf(base + 10).toFloat, resultBuf(base + 11).toFloat)
      draw(xBuf, yBuf, fn)
      i += 1
}
