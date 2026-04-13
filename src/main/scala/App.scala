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

    var frameCount = 0
    var lastFpsUpdate = 0L
    var currentFps = 0

    val targetFramerate = 120
    val frameInterval = 1_000_000_000L / targetFramerate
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

    val mesh = ObjParser.parse(Source.fromFile("obj/male.obj"))
    val meshStats = s"Vertices: ${mesh.vBuffer.size} | Faces: ${mesh.fBuffer.size}"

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

        frameCount += 1
        // update fps counter
        if (now - lastFpsUpdate >= 1_000_000_000L) {
          currentFps = frameCount
          frameCount = 0
          lastFpsUpdate = now
        }

        gc.font = Font.font("Monospaced", 16)
        gc.fill = Color.Black

        val fpsText = s"FPS: $currentFps"
        gc.fillText(fpsText, 20, 30)
        gc.fillText(meshStats, 20, 50)

        lastUpdate = now
    }
    timer.start()

  // because java
  override def stopApp(): Unit = {
    Platform.exit()
    sys.exit(0)
  }
end App
