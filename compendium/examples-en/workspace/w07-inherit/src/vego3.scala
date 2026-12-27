object exampleVego3:

  trait Vegetable:
    val peelingMethod: String      // abstract 
    val peelFactor = 0.99           // concrete
    var weight: Double                // abstract
    var isPeeled: Boolean = false   // concrete

    def peel(): Unit = if !isPeeled then
      println(peelingMethod)
      weight = peelFactor * weight
      isPeeled = true

  class Cucumber(var weight: Double) extends Vegetable:
//The keyword override is not needed if an abstract member in the supertype
    val peelingMethod = "Peeled with a peeler."

  class Tomato(var weight: Double) extends Vegetable:
//The keyword override is not required if the abstract member in the supertype but is allowed:
    override val peelingMethod = "Blanched."
//  override val peelingMetod = "Blanched." //the compiler finds the spelling error!
    override val peelFactor = 0.95  // override must be specified when modified impl.
