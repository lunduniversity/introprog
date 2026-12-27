object exampleVego2:

  trait Vegetable:  // contains common parts; helps us avoid repetition
    val peelingMethod: String      // abstract
    val peelFactor = 0.99           // concrete
    var weight: Double                // abstract
    var isPeeled: Boolean = false   // concrete
    
    def peel(): Unit = if !isPeeled then // concrete
      println(peelingMethod)
      weight = peelFactor * weight
      isPeeled = true

  class Cucumber(var weight: Double) extends Vegetable: // what is special for giraffes
    val peelingMethod = "Peeled with a peeler."

  class Tomato(var weight: Double) extends Vegetable: // what is special about tomatoes
    val peelingMethod = "Blanched."
