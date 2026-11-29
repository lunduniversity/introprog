//> using scala 3.8.4
//> using jvm 21
//> using file ../Latex.scala

// TEST for Latex.realignPlaceholders (the `\Emph { x }` artifact repair).
//
// Each case masks a real Swedish fragment with Latex.mask, applies a hand-written "model output"
// transform to the MASKED text (reproducing the whitespace damage the model actually produces),
// realigns, restores, and compares with the expected LaTeX. The NEGATIVE cases are the point:
// whitespace BR wrote, text-carrying spans, newlines and reflowed words must all survive untouched.
//   scala-cli run autotranslate/scratch/realign-test.scala

/** the model's habit: a space on both sides of every placeholder */
def loosen(m: String): String = m.replaceAll("(__C\\d+__)", " $1 ").replaceAll("  +", " ").trim

case class Case(name: String, sv: String, model: String => String, expect: String)

val cases = Seq(
  // ── the reported defect (slides/body/lect-w05-classes.tex:737) ────────────────────────────────
  Case("emph braces, model loosened everything",
    "Nu bereder vi inte plats i varenda \\Emph{dynamiskt} allokerade instans:",
    m => loosen(m.replace("dynamiskt", "dynamically")),
    "Nu bereder vi inte plats i varenda \\Emph{dynamically} allokerade instans:"),

  // The braces tighten; the space the model put BEFORE the control word is deliberately NOT removed.
  // Dropping that one is the same move as gluing `the Int value` back into `the Int-value`: the model
  // is free to reflow words around a span, and `publika\Alert{inte}` → `public \Alert{not}` is correct
  // English. A space before a control word is invisible in the output anyway; a space inside the
  // braces is not, and that is the whole point of this repair.
  Case("no space in the source on either side of the emphasis",
    "publika\\Alert{inte} instansprivata",
    m => loosen(m.replace("inte", "not")),
    "publika \\Alert{not} instansprivata"),

  // ── negative: whitespace the SOURCE has must survive ──────────────────────────────────────────
  Case("source already spaced after the control word — left alone",
    "ett \\code {x} exempel",
    m => m.replace("exempel", "example"),
    "ett \\code {x} example"),

  Case("source space just inside the closing brace — left alone",
    "\\Emph{ett ord } och mer",
    m => m.replace("ett ord", "a word").replace("och mer", "and more"),
    "\\Emph{a word } and more"),

  // ── negative: a TEXT-CARRYING span must never be glued to a reflowed word ─────────────────────
  Case("compound \\code{Int}-värdet reflowed to `the Int value`",
    "\\code{Int}-värdet ökar",
    m => "the " + m.replace("-värdet ökar", " value increases"),
    "the \\code{Int} value increases"),

  // ── negative: newlines are line structure, not model noise ────────────────────────────────────
  Case("newline before a closing brace is kept",
    "\\Emph{rad ett} slut",
    m => m.replace("rad ett", "line one\n").replace("slut", "end"),
    "\\Emph{line one\n} end"),

  // ── negative: a dropped placeholder must not disturb the others ───────────────────────────────
  // masked form is `__C0____C1__ett__C2__ och __C3____C4__två__C5__` (\Emph { } \Alert { })
  Case("model lost the whole \\Alert span; the \\Emph one is still repaired",
    "\\Emph{ett} och \\Alert{två}",
    _ => "__C0__ __C1__ one __C2__ och two",
    "\\Emph{one} och two"),
)

@main def main(): Unit =
  var fails = 0
  for c <- cases do
    val (masked, spans, _) = Latex.mask(c.sv, stripEng = true)
    val got = Latex.restore(Latex.realignPlaceholders(masked, c.model(masked), spans), spans)
    if got == c.expect then println(s"  ok   ${c.name}")
    else
      fails += 1
      println(s"  FAIL ${c.name}" +
        s"\n       expect: ${c.expect.replace("\n", "\\n")}" +
        s"\n       got:    ${got.replace("\n", "\\n")}")
  println(if fails == 0 then s"\n${cases.size} cases, all pass" else s"\n$fails of ${cases.size} FAILED")
  if fails > 0 then sys.exit(1)
