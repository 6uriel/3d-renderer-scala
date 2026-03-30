package Camera

import Vector3._

// opaque type Camera = Vector3
//
// object Camera {
//   def apply(pos: Vector3): Camera = pos
// }
//
// extension (c: Camera) {
//   inline def pos: Vector3 = c
// }

case class Camera(pos: Vector3)
