//> using scala 3
//> using dep "net.kogics:kojo-lib:0.3.1,url=https://github.com/litan/kojo-lib/releases/download/v0.3.1/kojo-lib-assembly-0.3.1.jar"

export net.kogics.kojo.English.{builtins, CanvasAPI, TurtleAPI}
export builtins.{tCanvas as _, draw as _, *}, CanvasAPI.*, TurtleAPI.*

def selectColor(
  message: String = "Select a color",
  default: java.awt.Color = java.awt.Color.red
): java.awt.Color =
  import javax.swing.JColorChooser
  Option(JColorChooser.showDialog(null, message, default)).getOrElse(default)

def penIsDown: Boolean = style.down

def countTo(n: BigInt): Unit =
  val start = System.nanoTime
  var i = BigInt(0)
  while i < n do i += 1
  val ms = (System.nanoTime - start) / 1000000.0
  println(s"Counted to $n in $ms ms")
