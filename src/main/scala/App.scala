import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.canvas.Canvas
import scalafx.scene.paint.Color
import scalafx.animation.AnimationTimer
import scalafx.application.Platform
import Data._
import scala.io.Source
import scalafx.scene.text.Font
import scalafx.scene.text.Text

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

    val mesh = ObjParser.parse(Source.fromFile("obj/porsche.obj"))

    def draw(xBuf: Array[Double], yBuf: Array[Double]): Unit =
      gc.fill = Color.Black
      gc.fillPolygon(xBuf, yBuf, 3)

    val timer = AnimationTimer{now =>
      if (now - lastUpdate >= frameInterval) then
        val w = canvas.width.value.toFloat
        val h = canvas.height.value.toFloat

        gc.fill = Color.White
        gc.fillRect(0, 0, w, h)

        Renderer.render(mesh, draw, w, h)

        val text = "Vertices: " + mesh.vBuffer.data.size + "\nFaces: " + mesh.fBuffer.data.size
        gc.fill = Color.Black
        val textWidth = Text(text).layoutBounds.value.getWidth
        gc.fillText(text, w - textWidth - 26, 32)

        lastUpdate = now
    }
    timer.start()

  // because java
  override def stopApp(): Unit = {
    Platform.exit()
    sys.exit(0)
  }
end App
