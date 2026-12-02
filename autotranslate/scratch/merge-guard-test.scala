//> using scala 3.8.4
//> using jvm 21
//> using file merge-consolidated.scala

// TEST for merge-consolidated's conflict guards, by injection -- a guard that has only ever let
// good input through is untested, and the one that matters here (same map key on both sides) did
// not fire naturally on the branches that happened to be open when the Scala port was written.
//
//   scala-cli run autotranslate/scratch/merge-guard-test.scala --main-class mergeGuardTest

import java.nio.charset.StandardCharsets.UTF_8

def conflicted(ours: String, theirs: String): String =
  s"""    "keep" -> "me",
     |<<<<<<< HEAD
     |$ours
     |=======
     |$theirs
     |>>>>>>> some-branch
     |    "tail" -> "end",
     |""".stripMargin

case class Case(name: String, ours: String, theirs: String, expectResolved: Boolean)

val cases = Seq(
  // the real 2026-11-29 case: same scope key, different inner maps, neither a superset
  Case("same map key on both sides -- must STOP",
    """    "lect-w04-objects" -> Map("grön" -> "green"),""",
    """    "lect-w04-objects" -> Map("grön" -> "green", "exempel" -> "example"),""",
    false),
  Case("different keys -- plain append, keep both",
    """    "aaa" -> "A",""",
    """    "bbb" -> "B",""",
    true),
  Case("identical line on both sides -- must STOP",
    """    "same" -> "X",""",
    """    "same" -> "X",""",
    false),
  Case("empty side -- delete/modify, must STOP",
    """    "aaa" -> "A",""",
    """""",
    false),
  // triple-quoted keys are used for brace-unbalanced override keys; they must be seen as keys too
  Case("same triple-quoted key on both sides -- must STOP",
    "    \"\"\"Indirekt} access\"\"\" -> \"a\",",
    "    \"\"\"Indirekt} access\"\"\" -> \"b\",",
    false),
)

@main def mergeGuardTest(): Unit =
  val dir = os.temp.dir()
  var fails = 0
  for c <- cases do
    val f = dir / "T.scala"
    os.write.over(f, conflicted(c.ours, c.theirs).getBytes(UTF_8))
    val got = resolve(f).isDefined
    if got == c.expectResolved then println(s"  ok   ${c.name}")
    else
      fails += 1
      println(s"  FAIL ${c.name}: expected resolved=${c.expectResolved}, got $got")
  println(if fails == 0 then s"\n${cases.size} cases, all pass" else s"\n$fails of ${cases.size} FAILED")
  if fails > 0 then sys.exit(1)
