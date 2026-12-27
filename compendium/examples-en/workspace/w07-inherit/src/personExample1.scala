object personExample1:

  class Person(val name: String)

  class Academic(
    override val name: String,
    val university: String) extends Person(name)

  class Student(
    override val name: String,
    override val university: String,
    val program: String) extends Academic(name, university)

  class Researcher(
    override val name: String,
    override val university: String,
    val title: String) extends Academic(name, university)

  @main def Test: Unit =
    val kim = new Student("Kim Robinsson", "Lund", "Data")
    println(s"${kim.name} ${kim.university} ${kim.program}")

