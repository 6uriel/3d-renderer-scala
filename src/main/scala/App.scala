import scalafx.application.JFXApp3
import scalafx.application.Platform
import scalafx.scene.Scene
import scalafx.scene.canvas.Canvas
import scalafx.scene.paint.Color
import scalafx.scene.control.CheckBox
import scalafx.animation.AnimationTimer
import Data._
import Vector._
import scala.io.Source
import scalafx.scene.text.Font
import scalafx.scene.layout.HBox
import scalafx.scene.control.Button
import scalafx.stage.FileChooser
import scalafx.stage.FileChooser.ExtensionFilter
import scalafx.scene.input.{MouseButton, MouseEvent, ScrollEvent, DragEvent, TransferMode}
import scalafx.Includes._
import scala.jdk.CollectionConverters._

object App extends JFXApp3:
  val bgColor = Color.web("#1a1a1a")
  val buttonStyle = """
        |-fx-background-color: #2c2c2c;
        |-fx-text-fill: white;
        |-fx-font-family: Monospaced;
        |-fx-font-size: 13px;
        |-fx-padding: 6 14 6 14;
        |-fx-background-radius: 4;
        |-fx-cursor: hand;
      """.stripMargin // oh my god i hate doing ui


  override def start(): Unit =
    val canvas = new Canvas(1920, 1080)
    val gc = canvas.graphicsContext2D

    var frameCount = 0
    var lastFpsUpdate = 0L
    var currentFps = 0

    val targetFramerate = 60
    val frameInterval = 1_000_000_000L / targetFramerate
    var lastUpdate = 0L

    var mesh: Mesh = ObjParser.parse(Source.fromFile("obj/cube.obj"))
    var meshStats: String = s"Vertices: ${mesh.vBuffer.size} | Faces: ${mesh.fBuffer.size}"

    // UI
    val fileButton = new Button("Load OBJ File") {
      style = buttonStyle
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
    
    val wireframeButton = new CheckBox("Wireframe") {
      style = buttonStyle
      onAction = _ => {
        SettingsController.wireframe = !SettingsController.wireframe
      }
    }

    val cullingButton = new CheckBox("Backface Culling") {
      style = buttonStyle
      selected = true
      onAction = _ => {
        SettingsController.backface = !SettingsController.backface
      }
    }

    val lightingButton = new CheckBox("Lighting") {
      style = buttonStyle
      selected = true
      onAction = _ => {
        SettingsController.ligthing = !SettingsController.ligthing
      }
    }

    val toolbar = new HBox {
      style = s"-fx-background-color: #1a1a1a; -fx-padding: 6 10 6 10;"
      children = Seq(fileButton, wireframeButton, cullingButton, lightingButton)
      spacing = 8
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

    // actual stage
    stage = new JFXApp3.PrimaryStage {
      title = "3D Renderer"
      scene = new Scene(400, 400) {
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

    // mouse listeners
    canvas.onMousePressed = (e: MouseEvent) =>
      if (e.button == MouseButton.PRIMARY) {
        isMDown  = true
        lastMouseX = e.x
        lastMouseY = e.y
      }

    canvas.onMouseReleased = (e: MouseEvent) =>
      if (e.button == MouseButton.PRIMARY) {
        isMDown = false
      }

    canvas.onMouseDragged = (e: MouseEvent) =>
      if (isMDown) {
        val dx = (e.x - lastMouseX).toFloat
        val dy = (e.y - lastMouseY).toFloat
        if (e.isShiftDown) {
          CameraController.pan(dx, dy)
        } else CameraController.orbit(dx, dy)
        lastMouseX = e.x
        lastMouseY = e.y
      }

    canvas.onScroll = (e: ScrollEvent) =>
      CameraController.zoom((-e.deltaY / 40.0).toFloat)

    // drag & drop listeners
    canvas.onDragOver = (e: DragEvent) =>
      if (e.dragboard.hasFiles && e.dragboard.files.exists(_.getName.endsWith(".obj"))) {
        // this is just to show the visual accepted cursor
        e.acceptTransferModes(TransferMode.Copy)
      }
      e.consume()

    canvas.onDragDropped = (e: DragEvent) =>
      val db = e.dragboard
      if (db.hasFiles) {
        db.files
          .find(_.getName.endsWith(".obj"))
          .foreach { file =>
            mesh      = ObjParser.parse(Source.fromFile(file))
            meshStats = s"Vertices: ${mesh.vBuffer.size} | Faces: ${mesh.fBuffer.size} | ${file.getName}"
          }
      }
      e.setDropCompleted(db.hasFiles)
      e.consume()

    // rendering
    val lightDir = Vector3(0.5f, 1f, -0.8f).normalize
    val ambient  = 0.15f

    def draw(xBuf: Array[Double], yBuf: Array[Double], fn: Vector3): Unit =
      if (SettingsController.ligthing) {
        val diffuse    = Math.max(0f, fn.dot(lightDir))
        val brightness = ambient + (1f - ambient) * diffuse
        val c          = brightness.toDouble
        gc.fill = Color.color(c, c, c)
      } else gc.fill = Color.web("#8f9092")
      if (SettingsController.wireframe) {
        gc.strokePolygon(xBuf, yBuf, 3)
      } else gc.fillPolygon(xBuf, yBuf, 3)

    // main loop
    val timer = AnimationTimer { now =>
      if (now - lastUpdate >= frameInterval) {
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
    }
    timer.start()

  // because java
  override def stopApp(): Unit = {
    Platform.exit()
    sys.exit(0)
  }
end App
