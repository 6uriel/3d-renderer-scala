package Vector3

opaque type Vector3 = Array[Float]
object Vector3 {
  def apply(x: Float, y: Float, z: Float): Vector3 = Array(x, y, z)
}
extension (v: Vector3) {
  inline def x: Float = v(0)
  inline def y: Float = v(1)
  inline def z: Float = v(2)
  
  def normalize: Vector3 = 
    val mag = math.sqrt(v.x*v.x + v.y*v.y + v.z*v.z).toFloat
    Vector3(v.x/mag, v.y/mag, v.z/mag)
  def cross(b: Vector3): Vector3 = 
    Vector3(v.y * b.z - v.z * b.y, v.z * b.x - v.x * b.z, v.x * b.y - v.y * b.x)
  def dot(b: Vector3): Float = v.x * b.x + v.y * b.y + v.z * b.z
  def -(b: Vector3): Vector3 = Vector3(v.x - b.x, v.y - b.y, v.z - b.z)
}
