import Vector._

object CameraController {
  val worldUp = Vector3(0f, 1f, 0f)
  var pivot     = Vector3(0f, 1f, 0f)   // orbit target
  var distance  = 5f
  var azimuth   = 0f                    // horizontal angle (radians)
  var elevation = 0.4f                  // vertical angle (radians)

  private val orbitSens = 0.007f // sane defaults
  private val panSens   = 0.0015f

  def cameraPos: Vector3 =
    val cosEl = Math.cos(elevation).toFloat
    val sinEl = Math.sin(elevation).toFloat
    val cosAz = Math.cos(azimuth).toFloat
    val sinAz = Math.sin(azimuth).toFloat
    Vector3(
      pivot.x + distance * cosEl * sinAz,
      pivot.y + distance * sinEl,
      pivot.z + distance * cosEl * cosAz
    )

  def orbit(dx: Float, dy: Float): Unit =
    azimuth    -= dx * orbitSens
    elevation   = (elevation + dy * orbitSens)
      .max(-Math.PI.toFloat / 2 + 0.01f)
      .min( Math.PI.toFloat / 2 - 0.01f)

  def zoom(scrollDelta: Float): Unit =
    distance = (distance * Math.pow(0.92, scrollDelta.toDouble).toFloat)
      .max(0.1f).min(1000f)

  def pan(dx: Float, dy: Float): Unit =
    val cam   = cameraPos
    // forward vector from camera to pivot
    val fx = pivot.x - cam.x
    val fy = pivot.y - cam.y
    val fz = pivot.z - cam.z
    val fwd   = Vector3(fx, fy, fz).normalize
    val right = fwd.cross(worldUp).normalize
    val up    = right.cross(fwd).normalize
    val speed = distance * panSens
    pivot = Vector3(
      pivot.x + right.x * (-dx * speed) + up.x * (dy * speed),
      pivot.y + right.y * (-dx * speed) + up.y * (dy * speed),
      pivot.z + right.z * (-dx * speed) + up.z * (dy * speed)
    )
}
