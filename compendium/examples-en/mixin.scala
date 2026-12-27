object exempel1:
  // mixin and anonymous class subtyping

  class Bas(val i: Int){ def hello: String = "hi " + i }

  trait Sub1 extends Bas { override def hello = "goddag " + i }
  trait Sub2 extends Bas { override def hello = "tjena " + i }

  val b = new Bas(42)
  val b1 = new Bas(42) with Sub1 // anonym klass med inmixad trait
  val b2 = new Bas(42) with Sub2

object exempel2:
  // inheritance of a class with a parameter without mixin

  class Bas(val i: Int){ def hello: String = "hi " + i }

  class Sub1(n: Int) extends Bas(n) { override def hello: String = "goddag " + i }
  class Sub2(n: Int) extends Bas(n) { override def hello: String = "tjena " + i }
  // Or without a new n as above, but using the same i here:
  class Sub3(override val i: Int) extends Bas(i) // etc

  val b = new Bas(42)
  val b1 = new Sub1(42)
  val b2 = new Sub2(42)

object exempel3:
  // if you want an abstract base type, which is most common (?) and simplest (?):

  trait Bas:
    val i : Int
    def hello: String

  class Sub1(val i: Int) extends Bas { def hello: String = "goddag " + i }
  class Sub2(val i: Int) extends Bas { def hello: String = "tjena " + i }

  val b1 = new Sub1(42)
  val b2 = new Sub2(42)

  // one can treat a Base instance as an anonymous class
  val b = new Bas { val i = 42; val hello = "hejsan"} // anonym klass
