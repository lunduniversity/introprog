object personExample2:

  trait Person     { val name: String }
  trait Academic { val university: String }
  trait Graduated { val title: String }

  class Student(val name: String,
                val university: String,
                val program: String) extends Person, Academic

  class Researcher(val name: String,
                 val university: String,
                 val title: String) extends Person, Academic, Graduated

  @main def Test: Unit =
    val f = new Researcher("B. Regnell", "Lund University", "Professor")
    println(s"${f.title} ${f.name}, ${f.university}")