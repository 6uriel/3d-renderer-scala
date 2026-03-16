import Vector3._
import Matrix4._
import Camera._
import Data._


class Renderer {
  val camera = Camera(Vector3(0, 5, 10))
  val worldUp = Vector3(0, 1, 0)
  val lookAtVert = Vector3(0, 0, 0)

  def render(mesh: Mesh, viewMatrix: Matrix4): Unit = {
    val data: IArray[Vertex] = mesh.vertices.data
    val indices: IArray[Face] = mesh.indices.indices
    val stride: Int = mesh.vertices.layout.stride

    val transformed: Array[Float] = new Array[Float](data.size)
    
    val posOffset: Int = mesh.vertices.layout.offsetOf("position")

    val viewMatrix = Matrix4.lookAt(camera.pos, worldUp, lookAtVert)

    var i = 0
    while (i < mesh.vertices.size) {
      val vertex: Vertex = Vertex(i)
      given IArray[Vertex] = data

      val x: Float = vertex._x(posOffset)
      val y: Float = vertex._y(posOffset)
      val z: Float = vertex._z(posOffset)

      val pos = Vector3(x, y, z)

      val transformed = viewMatrix * pos

      i += 1
    }
    
    var f = 0
    while (f < indices.length) {
      val face: Face = Face(f)
      given IArray[Face] = indices

      val v1: Int = face.v1
      val v2: Int = face.v2
      val v3: Int = face.v3

      
      f += 3
    }
  }
}
