object personExample3:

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
    var p: Person = new Researcher("B. Regnell", "Lund University", "Professor")
    if p.isInstanceOf[Academic] then println(p.name + " is academic")
    p = new Student("Kim Robinson", "Lund", "Data")  // is it possible to do p.program?
    if p.isInstanceOf[Student] then println(p.asInstanceOf[Student].program)
  // Above is done with match
