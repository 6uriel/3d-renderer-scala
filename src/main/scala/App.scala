import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.canvas.Canvas
import scalafx.scene.paint.Color
import scalafx.animation.AnimationTimer
import scalafx.application.Platform
import Data._
import scala.io.Source
import scalafx.scene.text.Font
import scalafx.scene.layout.VBox
import scalafx.scene.control.Button
import scalafx.stage.FileChooser
import scalafx.stage.FileChooser.ExtensionFilter
import scalafx.scene.input.{MouseButton, MouseEvent, ScrollEvent}
import scalafx.Includes._

object App extends JFXApp3:
  val bgColor = Color.web("#1a1a1a")

  override def start(): Unit =
    val canvas = new Canvas(1920, 1080)
    val gc = canvas.graphicsContext2D

    var frameCount = 0
    var lastFpsUpdate = 0L
    var currentFps = 0

    val targetFramerate = 120
    val frameInterval = 1_000_000_000L / targetFramerate
    var lastUpdate = 0L

    var mesh: Mesh = ObjParser.parse(Source.fromFile("obj/cube.obj"))
    var meshStats: String = s"Vertices: ${mesh.vBuffer.size} | Faces: ${mesh.fBuffer.size}"

    // UI
    val fileButton = new Button("Load OBJ File") {
      style = """
        |-fx-background-color: #2c2c2c;
        |-fx-text-fill: white;
        |-fx-font-family: Monospaced;
        |-fx-font-size: 13px;
        |-fx-padding: 6 14 6 14;
        |-fx-background-radius: 4;
        |-fx-cursor: hand;
      """.stripMargin // oh my god i hate doing uis
      onAction = _ => {
        val fc = new FileChooser {
          title = "Open OBJ File"
          extensionFilters.add(new ExtensionFilter("OBJ Files", "*.obj"))
        }
        val selected = fc.showOpenDialog(stage)
        if (selected != null) {
          mesh = ObjParser.parse(Source.fromFile(selected))
          meshStats = s"Vertices: ${mesh.vBuffer.size} | Faces: ${mesh.fBuffer.size} | ${selected.getName}"
        }
      }
    }

    val toolbar = new VBox {
      style = "-fx-background-color: #1a1a1a; -fx-padding: 6 10 6 10;"
      children = Seq(fileButton)
    }

    val rootr = new scalafx.scene.layout.BorderPane {
      top    = toolbar
      center = canvas
    }
    rootr.setTop(toolbar.delegate)
    rootr.setCenter(canvas.delegate)

    // bind canvas size to center area (fills remaining space below toolbar)
    canvas.width  <== rootr.width
    canvas.height <== rootr.height - toolbar.height

    stage = new JFXApp3.PrimaryStage {
      title = "3D Renderer"
      scene = new Scene(1920, 1080) {
        content = rootr
        fill = bgColor
        canvas.width  <== width
        canvas.height <== height - toolbar.height
      }
    }
    
    // mouse
    var lastMouseX = 0.0
    var lastMouseY = 0.0
    var isMDown  = false

    // listeners
    canvas.onMousePressed = (e: MouseEvent) =>
      if (e.button == MouseButton.PRIMARY) then
        isMDown  = true
        lastMouseX = e.x
        lastMouseY = e.y

    canvas.onMouseReleased = (e: MouseEvent) =>
      if (e.button == MouseButton.PRIMARY) then
        isMDown = false

    canvas.onMouseDragged = (e: MouseEvent) =>
      if isMDown then
        val dx = (e.x - lastMouseX).toFloat
        val dy = (e.y - lastMouseY).toFloat
        if e.isShiftDown then
          CameraController.pan(dx, dy)
        else
          CameraController.orbit(dx, dy)
        lastMouseX = e.x
        lastMouseY = e.y

    canvas.onScroll = (e: ScrollEvent) =>
      CameraController.zoom((-e.deltaY / 40.0).toFloat)

    // rendering
    def draw(xBuf: Array[Double], yBuf: Array[Double]): Unit =
      gc.fill = Color.Black
      gc.fillPolygon(xBuf, yBuf, 3)

    // main loop
    val timer = AnimationTimer { now =>
      if (now - lastUpdate >= frameInterval) then
        val w = canvas.width.value.toFloat
        val h = canvas.height.value.toFloat

        gc.fill = bgColor
        gc.fillRect(0, 0, w, h)

        Renderer.render(mesh, draw, w, h)

        frameCount += 1
        if (now - lastFpsUpdate >= 1_000_000_000L) {
          currentFps = frameCount
          frameCount = 0
          lastFpsUpdate = now
        }

        gc.font = Font.font("Monospaced", 16)
        gc.fill = Color.White
        gc.fillText(s"FPS: $currentFps", 20, 30)
        gc.fillText(meshStats, 20, 50)

        lastUpdate = now
    }
    timer.start()

  override def stopApp(): Unit = {
    Platform.exit()
    sys.exit(0)
  }
end App
