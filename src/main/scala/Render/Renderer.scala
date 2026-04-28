import Vector._
import Matrix._
import Data._
import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.paint.Color


object Renderer {
  // pre-allocation
  private val xBuf = new Array[Double](3)
  private val yBuf = new Array[Double](3)

  private var spX = new Array[Double](1024)
  private var spY = new Array[Double](1024)

  val camera = CameraController
  val settings = SettingsController

  // similar resizing logic as ArrayBuffer
  private def ensureCapacity(size: Int): Unit = {
    if (spX.length < size) {
      spX = new Array[Double](size)
      spY = new Array[Double](size)
    }
  }

  def render(mesh: Mesh, draw: (Array[Double], Array[Double]) => Unit, width: Float, height: Float) = {
    val vBuffer = mesh.vBuffer
    val vData: IArray[Float] = vBuffer.data
    val vStride: Int = vBuffer.layout.stride
    val vAmount: Int = vBuffer.size

    val posOffset: Int = mesh.vBuffer.layout.offsetOf("position")

    val fBuffer = mesh.fBuffer
    val fData: IArray[Int] = fBuffer.data
    val fStride: Int = fBuffer.layout.stride
    val fAmount: Int = fBuffer.size

    ensureCapacity(vAmount)

    // mega matrix
    val modelMatrix = Matrix4.identity
    val viewMatrix = Matrix4.lookAt(camera.cameraPos, camera.pivot, camera.worldUp)
    val projMatrix = Matrix4.perspective(Math.toRadians(45).toFloat, width/height, 0.1f, 100f)

    val mvpMatrix = projMatrix * viewMatrix * modelMatrix

    // projection
    given IArray[Float] = vData

    var i = 0
    while (i < vAmount) {
      val vertex: Vertex = Vertex(i * vStride)

      val vx: Float = vertex.vx(posOffset)
      val vy: Float = vertex.vy(posOffset)
      val vz: Float = vertex.vz(posOffset)

      val pos = mvpMatrix.project(vx, vy, vz)

      spX(i) = ((pos.x + 1.0f) * width / 2.0f)
      spY(i) = ((1.0f - pos.y) * height / 2.0f)

      i += 1
    }
    
    // draw
    given IArray[Int] = fData

    var f = 0
    while (f < fAmount) {
      val face: Face = Face(f * fStride)

      val i1 = face.v1
      val i2 = face.v2
      val i3 = face.v3

      // backface culling
      val visible = !settings.backface || (spX(i2) - spX(i1)) * (spY(i3) - spY(i1)) - (spY(i2) - spY(i1)) * (spX(i3) - spX(i1)) < 0

      if visible then
        xBuf(0) = spX(i1)
        yBuf(0) = spY(i1)
        xBuf(1) = spX(i2)
        yBuf(1) = spY(i2)
        xBuf(2) = spX(i3)
        yBuf(2) = spY(i3)

        // using the method given as param, this is replaceable 
        draw(xBuf, yBuf)
      f += 1
    }
  }
}
