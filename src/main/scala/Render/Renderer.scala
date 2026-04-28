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

  private var wpX = new Array[Float](1024)
  private var wpY = new Array[Float](1024)
  private var wpZ = new Array[Float](1024)

  val camera = CameraController
  val settings = SettingsController

  // similar resizing logic as ArrayBuffer
  private def ensureCapacity(size: Int): Unit = {
    if (spX.length < size) {
      spX = new Array[Double](size)
      spY = new Array[Double](size)
      wpX = new Array[Float](size)
      wpY = new Array[Float](size)
      wpZ = new Array[Float](size)
    }
  }

  def render(mesh: Mesh, draw: (Array[Double], Array[Double], Vector3) => Unit, width: Float, height: Float) = {
    val vBuffer = mesh.vBuffer
    val fBuffer = mesh.fBuffer

    val posOffset: Int = vBuffer.layout.offsetOf("position")
    val vertexOffset: Int = fBuffer.layout.offsetOf("vertex")
    val normalOffset: Int = fBuffer.layout.offsetOf("normal")

    ensureCapacity(vBuffer.size)

    // mega matrix
    val modelMatrix = Matrix4.identity
    val viewMatrix = Matrix4.lookAt(camera.cameraPos, camera.pivot, camera.worldUp)
    val projMatrix = Matrix4.perspective(Math.toRadians(45).toFloat, width/height, 0.1f, 100f)

    val mvpMatrix = projMatrix * viewMatrix * modelMatrix

    // projection
    given IArray[Float] = vBuffer.data

    var i = 0
    while (i < vBuffer.size) {
      val vertex: Vertex = Vertex(i * vBuffer.layout.stride)

      val vx: Float = vertex.vx(posOffset)
      val vy: Float = vertex.vy(posOffset)
      val vz: Float = vertex.vz(posOffset)

      val pos = mvpMatrix.project(vx, vy, vz)

      // screen space
      spX(i) = ((pos.x + 1.0f) * width / 2.0f)
      spY(i) = ((1.0f - pos.y) * height / 2.0f)

      // world space
      val world = modelMatrix.project(vx, vy, vz)
      wpX(i) = world.x
      wpY(i) = world.y
      wpZ(i) = world.z

      i += 1
    }
    
    // draw
    given IArray[Int] = fBuffer.data

    var f = 0
    while (f < fBuffer.size) {
      val face: Face = Face(f * fBuffer.layout.stride)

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
      val fn  = if len > 0f then Vector3(nx / len, ny / len, nz / len) else Vector3(0f, 1f, 0f)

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
        draw(xBuf, yBuf, fn)
      f += 1
    }
  }
}
