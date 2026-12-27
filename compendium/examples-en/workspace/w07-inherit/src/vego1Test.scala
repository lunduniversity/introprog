import exampleVego1.*

object vego1Test:
  def main(args: Array[String]): Unit =
    val g = new Cucumber(200)
    val t = new Tomato(70)
    println(g)
    println(t)
    val gs = Vector(g, t)
    println(gs)
    gs.foreach(_.peel())
    gs.foreach(println)
