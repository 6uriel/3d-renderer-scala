import Vector3._
import Matrix4._
import Camera._
import Data._
import scalafx.scene.canvas.GraphicsContext
import scalafx.scene.paint.Color


class Renderer {
  val camera: Camera = Camera(Vector3(3, 3, 10))
  val worldUp = Vector3(0, 1, 0)
  val lookAtVert = Vector3(0, 0, 0)

  private val xBuf = new Array[Double](3)
  private val yBuf = new Array[Double](3)

  def render(mesh: Mesh, gc: GraphicsContext) = {
    // camera.pos.x += 0.05f
    // if camera.pos.x > 40 then camera.pos.x = -40

    val data: IArray[Float] = mesh.vertices.data
    val indices: IArray[Int] = mesh.indices.indices
    val stride: Int = mesh.vertices.layout.stride
    val verticesAmount: Int = mesh.vertices.size
    val posOffset: Int = mesh.vertices.layout.offsetOf("position")

    val width = 1920f
    val height = 1080f

    val spX = new Array[Double](verticesAmount)
    val spY = new Array[Double](verticesAmount)

    val viewMatrix = Matrix4.lookAt(camera.pos, lookAtVert, worldUp)
    val projMatrix = Matrix4.perspective(Math.toRadians(45).toFloat, width/height, 0.1f, 100f)
    val modelMatrix = Matrix4.identity

    val mvpMatrix = projMatrix * viewMatrix * modelMatrix

    gc.fill = Color.Black

    var i = 0
    while (i < verticesAmount) {
      val vertex: Vertex = Vertex(stride * i)
      given IArray[Float] = data

      val vx: Float = vertex._x(posOffset)
      val vy: Float = vertex._y(posOffset)
      val vz: Float = vertex._z(posOffset)

      val pos = mvpMatrix.project(Vector3(vx, vy, vz))

      spX(i) = ((pos.x + 1.0) * width / 2.0)
      spY(i) = ((1.0 - pos.y) * height / 2.0)

      i += 1
    }
    
    var f = 0
    while (f <= indices.length - 3) {
      val face: Face = Face(f)
      given IArray[Int] = indices

      val i1 = face.v1
      val i2 = face.v2
      val i3 = face.v3

      // backface culling
      val area = (spX(i2) - spX(i1)) * (spY(i3) - spY(i1)) - (spY(i2) - spY(i1)) * (spX(i3) - spX(i1))

      if area < 0 then
        xBuf(0) = spX(i1)
        yBuf(0) = spY(i1)
        xBuf(1) = spX(i2)
        yBuf(1) = spY(i2)
        xBuf(2) = spX(i3)
        yBuf(2) = spY(i3)

        gc.strokePolygon(xBuf, yBuf, 3) // needs actual draw logic, will be changed TODO
      
      f += 3
    }
  }
}
