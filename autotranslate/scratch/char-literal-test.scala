//> using scala 3.8.4
//> using jvm 21
//> using file ../Code.scala
//> using file ../CodeGlossary.scala

// TEST for Code.charLiteralEnd and the renames it lets through.
//
// The scanner used to treat ANY `'` as opening a char literal and copy everything up to the next one
// verbatim, so no rename could reach inside. A real Scala char literal is one character or an escape;
// an apostrophe in prose output is not. Cases below are the two sides of that: genuine char literals
// must still be copied untouched, and apostrophe-quoted text must now be scanned.
//
//   scala-cli run autotranslate/scratch/char-literal-test.scala

case class Lit(src: String, isCharLiteral: Boolean)

val literals = Seq(
  Lit("'x'", true), Lit("'A'", true), Lit("' '", true),
  Lit("'\\n'", true), Lit("'\\\\'", true), Lit("'\\''", true),
  Lit("'\\u0041'", true),
  Lit("'Kim Finkodare'", false),   // w01-intro-exercise:1358, the case this was written for
  Lit("'tomat'", false),
  Lit("'help'", false),
  Lit("''", false),                // LaTeX quotes, not a char
  Lit("'", false),                 // a lone apostrophe: don't
)

/** renames that must now reach inside apostrophes, and must still not reach inside a char literal */
val renameCases = Seq(
  ("Namnet 'Kim Finkodare' har 12 bokstäver.", "Finkodare", "Finecoder", true),
  ("val c = 'A'", "A", "ZZ", false),      // a char literal stays verbatim
)

@main def charLiteralTest(): Unit =
  var fails = 0
  for Lit(src, want) <- literals do
    val got = Code.charLiteralEnd(src, 0) > 0
    if got == want then println(f"  ok   ${if want then "char literal" else "not a literal"}%-15s $src")
    else { fails += 1; println(f"  FAIL $src: expected isCharLiteral=$want, got $got") }

  for (line, sv, en, shouldRename) <- renameCases do
    val out = CodeGlossary.renderCodeIds(line, Map(sv -> en), Map(sv -> en))
    val renamed = out != line
    if renamed == shouldRename then
      println(s"  ok   ${if shouldRename then "renamed inside apostrophes" else "char literal untouched"}")
    else
      fails += 1
      println(s"  FAIL $line -> $out (expected renamed=$shouldRename)")

  val total = literals.size + renameCases.size
  println(if fails == 0 then s"\n$total cases, all pass" else s"\n$fails of $total FAILED")
  if fails > 0 then sys.exit(1)
