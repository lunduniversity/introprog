object exampleVego1:

  trait Vegetable:
    var weight: Double              // abstract member, lacks implementation
    var isPeeled: Boolean = false // concrete member, has implementation

    def peel(): Unit             // abstract member, lacks implementation

  class Cucumber(var weight: Double) extends Vegetable:
    def peel(): Unit =           // implementation specific for C0
      if !isPeeled then 
        println("Peeled with a peeler.")
        weight = 0.99 * weight
        isPeeled = true

  class Tomato(var weight: Double) extends Vegetable:
    def peel(): Unit =           // implementation specific for Tomato
      if !isPeeled then 
        println("Blanched.")
        weight = 0.99 * weight
        isPeeled = true
