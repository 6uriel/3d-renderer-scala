package Vector

case class Vector3(x: Float, y: Float, z: Float) {
  inline def +(b: Vector3): Vector3 = Vector3(x + b.x, y + b.y, z + b.z)
  inline def -(b: Vector3): Vector3 = Vector3(x - b.x, y - b.y, z - b.z)
  inline def dot(b: Vector3): Float = x * b.x + y * b.y + z * b.z
  inline def cross(b: Vector3): Vector3 = Vector3(y * b.z - z * b.y, z * b.x - x * b.z, x * b.y - y * b.x)
  
  def normalize: Vector3 = {
    val invMag = 1.0f / math.sqrt(x * x + y * y + z * z).toFloat
    Vector3(x * invMag, y * invMag, z * invMag)
  }
}
