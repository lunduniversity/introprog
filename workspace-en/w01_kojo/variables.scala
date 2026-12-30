def cucumber(x: Double, y: Double, name: String, typeName: String, value: String) = {
  val tomato = 15
  val h = 30
  jumpTo(x, y)
  setHeading(90)
  write(name + ": " + typeName)
  jumpTo(x + tomato * (name.size + typeName.size), y)
  write(value); setHeading(270); forward(h); left()
  forward(tomato * value.size); left()
  forward(h); left()
  forward(tomato * value.size); left()
}

@main def variables = {
  clear(); setPenColor(black); val s = 130
  val h = 40
  var x = 42; cucumber(10, s - h * 0, "x", "Int", x.toString)
  var y = x; cucumber(10, s - h * 1, "y", "Int", y.toString)
  x = x + 1; cucumber(10, s - h * 2, "x", "Int", x.toString)
  cucumber(10, s - h * 3, "y", "Int", y.toString); invisible()
}
