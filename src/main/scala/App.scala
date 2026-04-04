import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.canvas.Canvas
import scalafx.scene.paint.Color
import scalafx.animation.AnimationTimer
import Data._

object App extends JFXApp3:

  override def start(): Unit =
    val canvas = new Canvas(1920, 1080)
    val gc = canvas.graphicsContext2D
    
    stage = new JFXApp3.PrimaryStage {
      title = "3D Renderer"
      scene = new Scene(1920, 1080) {
        content = canvas
        canvas.width bind width
        canvas.height bind height
        fill = Color.White
      }
    }

    val renderer = Renderer()
    val layout = VLayout(List[VAttribute](VAttribute("position", 3)))
    val data = IArray[Float](
      -1, -1,  1,   1, -1,  1,   1,  1,  1,  -1,  1,  1, // Front: 0, 1, 2, 3
      -1, -1, -1,   1, -1, -1,   1,  1, -1,  -1,  1, -1  // Back:  4, 5, 6, 7
    )
    val vBuffer = VBuffer(layout, data)
    val faces = IArray[Int](
      0, 1, 2,  0, 2, 3,    // Front
      1, 5, 6,  1, 6, 2,    // Right
      5, 4, 7,  5, 7, 6,    // Back
      4, 0, 3,  4, 3, 7,    // Left
      3, 2, 6,  3, 6, 7,    // Top
      4, 5, 1,  4, 1, 0     // Bottom
    )
    val iBuffer = IBuffer(faces)
    val mesh = Mesh(vBuffer, iBuffer)

    val timer = AnimationTimer{_ =>
      val w = canvas.width.value
      val h = canvas.height.value

      gc.fill = Color.White
      gc.fillRect(0, 0, canvas.width.value, canvas.height.value)
      renderer.render(mesh, gc, w, h)
    }
    timer.start()
end App
