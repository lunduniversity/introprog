object RegisterToggleWinner:
  val chars: Vector[Char] = ('A' to 'Z').toVector   // Å+A -> A, Ö -> O
  def randomOrder(): String = scala.util.Random.shuffle(chars).mkString
  val reg = new Array[Int]('Z' - 'A' + 1)
  def table: Seq[(Char, Int)] = reg.indices.map(i => ((i + 'A').toChar, reg(i)))
  def winner = "\n\n*** EVERYONE SIT EXCEPT THE WINNER: " + (reg.indexOf(reg.max) + 'A').toChar
  def report = "Registreringsrapport:\n" + table.mkString("\n") + winner

  def toggle(n: Int, delayMillis: Int = 4000): String = if n <= 0 then report else
    val chars = randomOrder().take(n).sorted
    println(s"Sit down if your first name starts with: $chars")
    chars.foreach(ch => reg(ch - 'A') += 1);   Thread.sleep(delayMillis)
    println("EVERYONE STANDS UP!");                 Thread.sleep(delayMillis)
    toggle(n - 1)

  def main(args: Array[String]): Unit =
    scala.io.StdIn.readLine("EVERYONE STAND UP!\nPress ENTER!")
    if args.length == 2 then println(toggle(args(0).toInt, args(1).toInt))
    else println(toggle(5))
