package Matrix

import Vector._
import scala.annotation.targetName
import scala.math.*

opaque type Matrix4 = Array[Float]

object Matrix4 {
  def apply(
    m00: Float, m01: Float, m02: Float, m03: Float,
    m10: Float, m11: Float, m12: Float, m13: Float,
    m20: Float, m21: Float, m22: Float, m23: Float,
    m30: Float, m31: Float, m32: Float, m33: Float
  ): Matrix4 = 
    val arr = new Array[Float](16)
    arr(0) = m00; arr(4) = m01; arr(8) = m02; arr(12) = m03
    arr(1) = m10; arr(5) = m11; arr(9) = m12; arr(13) = m13
    arr(2) = m20; arr(6) = m21; arr(10) = m22; arr(14) = m23
    arr(3) = m30; arr(7) = m31; arr(11) = m32; arr(15) = m33
    arr

  inline def identity: Matrix4 = 
    val res = new Array[Float](16)
    res(0) = 1
    res(5) = 1
    res(10) = 1
    res(15) = 1
    res

  inline def translation(x: Float, y: Float, z: Float): Matrix4 =
    val res = identity
    res(12) = x
    res(13) = y
    res(14) = z
    res

  def perspective(fovYRadians: Float, aspect: Float, near: Float, far: Float): Matrix4 =
    val f = (1.0 / Math.tan(fovYRadians.toDouble / 2.0)).toFloat
    val rangeInv = 1.0f / (near - far)

    // this is faster than creating a new Matrix4 with 16 params apparently
    val res = new Array[Float](16)
    res(0) = f / aspect
    res(5) = f
    res(10) = (far + near) * rangeInv
    res(11) = -1f
    res(14) = (2.0f * far * near) * rangeInv
    res

  def lookAt(eye: Vector3, target: Vector3, up: Vector3): Matrix4 =
    val f = (target - eye).normalize
    val r = f.cross(up).normalize
    val u = r.cross(f)

    // same thing
    val res = new Array[Float](16)
    res(0) = r.x;  res(4) = r.y;  res(8) = r.z;  res(12) = -r.dot(eye)
    res(1) = u.x;  res(5) = u.y;  res(9) = u.z;  res(13) = -u.dot(eye)
    res(2) = -f.x; res(6) = -f.y; res(10) = -f.z; res(14) = f.dot(eye)
    res(15) = 1.0f
    res

  def rotation(angleRad: Double, axisX: Float, axisY: Float, axisZ: Float): Matrix4 =
    val c = cos(angleRad).toFloat
    val s = sin(angleRad).toFloat
    val t = 1 - c
    
    val len = sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ).toFloat
    val x = axisX / len
    val y = axisY / len
    val z = axisZ / len

    val res = new Array[Float](16)

    res(0) = t * x * x + c
    res(1) = t * x * y + z * s
    res(2) = t * x * z - y * s

    res(4) = t * x * y - z * s
    res(5) = t * y * y + c
    res(6) = t * y * z + x * s

    res(8) = t * x * z + y * s
    res(9) = t * y * z - x * s
    res(10) = t * z * z + c

    res(15) = 1
    res
}

extension (m: Matrix4) {
  inline def apply(r: Int, c: Int): Float = m(c * 4 + r)
  
  inline def update(r: Int, c: Int, value: Float): Unit = m(c * 4 + r) = value

  @targetName("dotMat") // this is needed since both Mat4 and Vec3 are Array[Float] at compile time and has the same JVM signature
  def *(o: Matrix4): Matrix4 =
    val res = new Array[Float](16)

    var c = 0
    while (c < 16) {
      val oc0 = o(c); val oc1 = o(c+1); val oc2 = o(c+2); val oc3 = o(c+3)
      res(c)   = m(0)*oc0 + m(4)*oc1 + m(8)*oc2  + m(12)*oc3
      res(c+1) = m(1)*oc0 + m(5)*oc1 + m(9)*oc2  + m(13)*oc3
      res(c+2) = m(2)*oc0 + m(6)*oc1 + m(10)*oc2 + m(14)*oc3
      res(c+3) = m(3)*oc0 + m(7)*oc1 + m(11)*oc2 + m(15)*oc3
      c += 4
    }
    res
  
  @targetName("dotVec")
  def *(o: Vector3): Vector3 =
    val x = m(0) * o.x + m(4) * o.y + m(8)  * o.z + m(12)
    val y = m(1) * o.x + m(5) * o.y + m(9)  * o.z + m(13)
    val z = m(2) * o.x + m(6) * o.y + m(10) * o.z + m(14)
    Vector3(x, y, z)

  def project(v: Vector3): Vector3 =
    val x = m(0, 0) * v.x + m(0, 1) * v.y + m(0, 2) * v.z + m(0, 3)
    val y = m(1, 0) * v.x + m(1, 1) * v.y + m(1, 2) * v.z + m(1, 3)
    val z = m(2, 0) * v.x + m(2, 1) * v.y + m(2, 2) * v.z + m(2, 3)
    val w = m(3, 0) * v.x + m(3, 1) * v.y + m(3, 2) * v.z + m(3, 3)

    if w != 1.0f && w != 0.0f then
      Vector3(x / w, y / w, z / w)
    else 
      Vector3(x, y, z)

  def project(vx: Float, vy: Float, vz: Float): Vector3 =
    val x = m(0, 0) * vx + m(0, 1) * vy + m(0, 2) * vz + m(0, 3)
    val y = m(1, 0) * vx + m(1, 1) * vy + m(1, 2) * vz + m(1, 3)
    val z = m(2, 0) * vx + m(2, 1) * vy + m(2, 2) * vz + m(2, 3)
    val w = m(3, 0) * vx + m(3, 1) * vy + m(3, 2) * vz + m(3, 3)

    if w != 1.0f && w != 0.0f then
      Vector3(x / w, y / w, z / w)
    else 
      Vector3(x, y, z)
}
