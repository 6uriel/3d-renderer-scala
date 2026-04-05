import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.canvas.Canvas
import scalafx.scene.paint.Color
import scalafx.animation.AnimationTimer
import scalafx.application.Platform
import Data._
import scala.io.Source

object App extends JFXApp3:

  override def start(): Unit =
    val canvas = new Canvas(1920, 1080)
    val gc = canvas.graphicsContext2D

    val framerate = 120
    val frameInterval = 1_000_000_000L / framerate
    var lastUpdate = 0L
    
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
    val parser = ObjParser()

    // val vLayout = Layout(List[Attribute](
    //   Attribute("position", 3), Attribute("Color", 3) // color is just for testing
    // ))
    // val vData = IArray[Float](
    //   // Front: 0, 1, 2, 3
    //   -1f, -1f,  1f, 255f, 0f, 0f,
    //    1f, -1f,  1f, 0f, 255f, 0f,
    //    1f,  1f,  1f, 0f, 0f, 255f,
    //   -1f,  1f,  1f, 255f, 0f, 0f,
    //   // Back:  4, 5, 6, 7
    //   -1f, -1f, -1f, 0f, 255f, 0f,
    //    1f, -1f, -1f, 0f, 0f, 255f,
    //    1f,  1f, -1f, 255f, 0f, 0f,
    //   -1f,  1f, -1f, 0f, 255f, 0
    // )
    // val vBuffer = VBuffer(vLayout, vData)
    //
    // val fLayout = Layout(List[Attribute](
    //   Attribute("face", 3)
    // ))
    // val faces = IArray[Int](
    //   0, 1, 2,  0, 2, 3,    // Front
    //   1, 5, 6,  1, 6, 2,    // Right
    //   5, 4, 7,  5, 7, 6,    // Back
    //   4, 0, 3,  4, 3, 7,    // Left
    //   3, 2, 6,  3, 6, 7,    // Top
    //   4, 5, 1,  4, 1, 0     // Bottom
    // )
    // val fBuffer = FBuffer(fLayout, faces)
    // val mesh = Mesh(vBuffer, fBuffer)
    val mesh = parser.parse(Source.fromFile("obj/teapot.obj"))

    def draw(xBuf: Array[Double], yBuf: Array[Double]): Unit =
      gc.fill = Color.Black
      gc.fillPolygon(xBuf, yBuf, 3)

    val timer = AnimationTimer{now =>
      if (now - lastUpdate >= frameInterval) then
        val w = canvas.width.value.toFloat
        val h = canvas.height.value.toFloat

        gc.fill = Color.White
        gc.fillRect(0, 0, w, h)

        renderer.render(mesh, draw, w, h)

        lastUpdate = now
    }
    timer.start()

  // because java
  override def stopApp(): Unit = {
    Platform.exit()
    sys.exit(0)
  }
end App
