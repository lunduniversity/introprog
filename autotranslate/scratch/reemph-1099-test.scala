//> using scala 3.8.4
//> using jvm 21
//> using file ../Latex.scala

// TEST for issue #1099: the tier-2 retry masks a unit that ends INSIDE an unclosed emphasis group
// (`... \Emph{egna program`, the `}` is in the unit's trailing placeholder run) as one span, and
// Latex.reEmphArg must then child-translate the WHOLE argument and re-append nothing.
// Before the fix the child key was a stump (`egna progra`) and the last Swedish letter came back
// after the English ("own programsm"). Pure: no model, no cache; `tr` records the child keys.
//   scala-cli run autotranslate/scratch/reemph-1099-test.scala

// the eight units' clean keys (= the #1099 stopgap Override keys) and the child key the retry must ask for
val units: Seq[(String, String)] = Seq(
  """Börja skriva dina \Emph{egna program""" -> "egna program",
  """Träna på att dela upp din kod i \Alert{många små funktioner""" -> "många små funktioner",
  """får gärna vara \Alert{orimligt} irriterande om man \Alert{inte läser koden""" -> "inte läser koden",
  """Semantik: operatornotation med operatorer som \Emph{slutar med kolon} är \Alert{högerassociativa""" -> "högerassociativa",
  """Fortlevnad}: en levande cell med 2 eller 3 grannar \Emph{lever vidare""" -> "lever vidare",
  """Död}: en levande cell med färre än 2 eller fler än 3 grannar \Alert{dör""" -> "dör",
  """Evaluera uttryck} där du ska \Alert{ange typ och värde""" -> "ange typ och värde",
  """Omfattande stöd för \Emph{funktionsprogrammering""" -> "funktionsprogrammering",
)

@main def reemph1099Test(): Unit =
  var fail = 0
  def check(name: String, ok: Boolean, detail: => String): Unit =
    if !ok then { fail += 1; println(s"FAIL $name: $detail") } else println(s"ok   $name")

  // 1. pure reEmphArg on closed and unclosed groups
  val tr: String => String = s => s"<$s>"
  check("closed", Latex.reEmphArg("""\Emph{egna program}""", tr) == """\Emph{<egna program>}""",
    Latex.reEmphArg("""\Emph{egna program}""", tr))
  check("closed nested", Latex.reEmphArg("""\Alert{a \code{b} c}""", tr) == """\Alert{<a \code{b} c>}""",
    Latex.reEmphArg("""\Alert{a \code{b} c}""", tr))
  check("unclosed", Latex.reEmphArg("""\Emph{egna program""", tr) == """\Emph{<egna program>""",
    Latex.reEmphArg("""\Emph{egna program""", tr))
  check("unclosed ends in nested }", Latex.reEmphArg("""\Alert{a \code{b}""", tr) == """\Alert{<a \code{b}>""",
    Latex.reEmphArg("""\Alert{a \code{b}""", tr))
  check("not emph", Latex.reEmphArg("""\foo{x}""", tr) == """\foo{x}""", Latex.reEmphArg("""\foo{x}""", tr))

  // 2. the eight #1099 units, masked exactly as the tier-2 retry masks them (collapseEmph = true)
  for (clean, wantChild) <- units do
    val (_, spans, _) = Latex.mask(clean, stripEng = true, collapseEmph = true)
    val children = collection.mutable.ArrayBuffer[String]()
    val out = spans.map(sp => Latex.reEmphArg(sp, c => { children += c; s"<$c>" }))
    val last = out.lastOption.getOrElse("")
    check(s"unit '$wantChild'", children.lastOption.contains(wantChild) && last.endsWith(s"<$wantChild>"),
      s"children=${children.mkString("[", " | ", "]")} lastSpan=$last")
  println(s"reemph-1099-test: ${if fail == 0 then "PASS" else s"$fail FAIL"}")
  if fail != 0 then sys.exit(1)
