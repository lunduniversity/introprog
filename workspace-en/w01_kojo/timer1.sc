// paste into kojo or REPL or in REPL type `:load timer1.sc`


object timer {
  def now: Long = System.currentTimeMillis
  var saved: Long = now
  def elapsedMillis: Long = now - saved
  def elapsedSeconds: Double = elapsedMillis / 1000.0
  def reset(): Unit = { saved = now }
}

// MAIN PROGRAM:
  
timer.reset()
var i = 0L
while (i < 1e8.toLong) { i += 1 }
val t = timer.elapsedSeconds
println(s"Counted to $i in $t seconds.")
