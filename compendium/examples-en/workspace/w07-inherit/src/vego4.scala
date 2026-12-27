object exampleVego4:

  trait Vegetable:
    val peelingMethod: String
    final val peelFactor = 0.99  // a final member cannot be overshadowed
    var weight: Double
    var isPeeled: Boolean = false

    def peel(): Unit = if !isPeeled then
      println(peelingMethod)
      weight = peelFactor * weight
      isPeeled = true

  class Cucumber(var weight: Double) extends Vegetable:
    val peelingMethod = "Peeled with a peeler."

  class Tomato(var weight: Double) extends Vegetable:
    val peelingMethod = "Blanched."
//  override val peelFactor = 0.95 
//  gives a COMPILE ERROR: "cannot override final member"
