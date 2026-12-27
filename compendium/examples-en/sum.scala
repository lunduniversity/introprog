@main def sum(args: String*): Unit =
  val n = 1000
  val sum = (1 to n).sum
  println(s"The sum of the first $n numbers is: $sum")
