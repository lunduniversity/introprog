//> using scala 3.8.4
//> using jvm 21
//> using file ../Latex.scala

// TEST for the unbalanced-clamp gate: Latex.ifswedishRanges must RECORD (not merely print) a clamp
// range that ran to end of file over code environments, so Main can fail the run on it.
//
// Validated by INJECTION, per the discipline in scratch/invariants.scala: a detector that has only
// ever reported zero is untested. Case 1 replays the real 2026-11-29 defect -- a comment that merely
// NAMES the macro ahead of a well-formed clamp, which opens a bogus range because the scan is a plain
// indexOf that does not skip LaTeX comments.
//   scala-cli run autotranslate/scratch/clamp-gate-test.scala

val clamp = """\ifswedish
\begin{Code}
Deklarera heltalsvariabel temp.
\end{Code}
\else
\begin{Code}
Declare integer variable temp.
\end{Code}
\fi
"""

case class Case(name: String, text: String, expectRecorded: Boolean)

val cases = Seq(
  // NB the comment names the OPENING macro only. Naming the closing one too would close the bogus
  // range inside the comment and be harmless -- which is exactly what the real defect did not do.
  Case("comment NAMES the macro above a well-formed clamp (the real defect)",
    "% An \\ifswedish clamp is the mechanism for divergent text\n" + clamp + "\n\\begin{Code}\nval x = 1\n\\end{Code}\n",
    true),
  Case("well-formed clamp on its own",
    clamp + "\n\\begin{Code}\nval x = 1\n\\end{Code}\n",
    false),
  Case("unmatched clamp but NO code env swallowed (scaffolding, benign)",
    "\\ifswedish\nnågon text utan kodmiljö\n",
    false),
  Case("unmatched clamp that DOES swallow a code env",
    "\\ifswedish\n\\begin{Code}\nval x = 1\n\\end{Code}\n",
    true),
)

@main def clampGateTest(): Unit =
  var fails = 0
  for c <- cases do
    Latex.unbalancedClampsWithCode.clear()
    Latex.scanLabel = "test.tex"
    Latex.ifswedishRanges(c.text)
    val recorded = Latex.unbalancedClampsWithCode.nonEmpty
    if recorded == c.expectRecorded then println(s"  ok   ${c.name}")
    else
      fails += 1
      println(s"  FAIL ${c.name}: expected recorded=${c.expectRecorded}, got $recorded")
  println(if fails == 0 then s"\n${cases.size} cases, all pass" else s"\n$fails of ${cases.size} FAILED")
  if fails > 0 then sys.exit(1)
