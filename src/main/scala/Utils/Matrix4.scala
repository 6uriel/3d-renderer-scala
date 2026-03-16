package Matrix4

import Vector3._
import scala.annotation.targetName

opaque type Matrix4 = Array[Float]

object Matrix4 {
  def apply(
    m00: Float, m01: Float, m02: Float, m03: Float,
    m10: Float, m11: Float, m12: Float, m13: Float,
    m20: Float, m21: Float, m22: Float, m23: Float,
    m30: Float, m31: Float, m32: Float, m33: Float
  ): Matrix4 = 
    Array(
      m00, m01, m02, m03,
      m10, m11, m12, m13,
      m20, m21, m22, m23,
      m30, m31, m32, m33
    )

  inline def set(m: Matrix4, a: Int, b: Int, x: Float) =
    m(a * 4 + b) = x

  inline def identity: Matrix4 = Matrix4(
    1, 0, 0, 0,
    0, 1, 0, 0,
    0, 0, 1, 0,
    0, 0, 0, 1
  )

  inline def translation(x: Float, y: Float, z: Float): Matrix4 =
    Matrix4(
      1, 0, 0, x,
      0, 1, 0, y,
      0, 0, 1, z,
      0, 0, 0, 1
    )

  def lookAt(eye: Vector3, target: Vector3, up: Vector3): Matrix4 =
    val f = (target - eye).normalize
    val r = f.cross(up).normalize
    val u = r.cross(f)

    val res = Array.fill(16)(0.0f)

    res(0) = r.x; res(4) = r.y; res(8) = r.z
    res(1) = u.x; res(5) = u.y; res(9) = u.z
    res(2) = -f.x; res(6) = -f.y; res(10) = -f.z

    res(12) = -r.dot(eye)
    res(13) = -u.dot(eye)
    res(14) = f.dot(eye)
    res(15) = 1.0f
    res
}

extension (m: Matrix4) {
  inline def apply(r: Int, c: Int): Float = m(r * 4 + c)
  
  inline def update(r: Int, c: Int, value: Float): Unit = m(r * 4 + c) = value

  @targetName("dotMat") // this is needed since both Mat4 and Vec3 are Array[Float] at compile-time and has the same JVM signature.
  inline def *(other: Matrix4): Matrix4 =
    val res = new Array[Float](16)
    var r = 0
    while r < 4 do
      var c = 0
      while c < 4 do
        var sum = 0.0f
        var k = 0
        while k < 4 do
          sum += m(r, k) * other(k, c)
          k += 1
        res(r * 4 + c) = sum
        c += 1
      r += 1
    res
  
  @targetName("dotVec")
  inline def *(other: Vector3): Vector3 =
    val x = m(0) * other.x + m(4) * other.y + m(8)  * other.z + m(12)
    val y = m(1) * other.x + m(5) * other.y + m(9)  * other.z + m(13)
    val z = m(2) * other.x + m(6) * other.y + m(10) * other.z + m(14)
    Vector3(x, y, z)
}
