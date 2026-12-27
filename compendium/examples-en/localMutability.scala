object localMutability:
  def rollDieUntilAllOutcomesExceptOne(sides: Int = 6): (Int, Set[Int]) =
    import scala.collection.mutable
    val s = mutable.Set.empty[Int]
    var n = 0
    while s.size < sides - 1 do
      s += (math.random() * sides + 1).toInt
      n += 1
    (n, s.toSet)

  def rollImmutable(sides: Int = 6): (Int, Set[Int]) =
    var s = Set.empty[Int]
    var n = 0
    while s.size < sides - 1 do
      s += (math.random() * sides + 1).toInt
      n += 1
    (n, s)
