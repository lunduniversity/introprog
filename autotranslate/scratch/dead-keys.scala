//> using scala 3.8.4
//> using jvm 21
//> using file ../Overrides.scala

// Report Overrides keys whose SWEDISH TEXT does not occur in the sources at all, i.e. keys that
// cannot possibly match and are pure dead weight.
//
// WHY, given the override-orphan gate already counts them: the gate prints "first 10 of 46" and
// never names the rest, and naming them needs a full autotranslate run. This needs no run, no
// model and no mirror, so it answers "WHICH key is dead?" directly -- and it says why, which the
// gate cannot. A dead key is not harmless: it changes nothing while reading exactly like a fix
// that works, which is the whole reason the gate exists.
//
// What it can and cannot see. A key is reported DEAD only if its text is absent from every source
// file, which is conclusive. A key whose text IS present may still be an orphan for a reason only
// the splitter knows -- the unit boundary falls elsewhere (the trap behind the dead key in #1056:
// two sentences fused into one key, where the splitter breaks between them), or a trailing space,
// or the text sits inside an \ifswedish branch. So:
//     reported dead  => certainly an orphan
//     not reported   => NOT a clearance; probe it with scratch/unit-probe.scala
// Whitespace is collapsed on both sides before comparing, because a key may span a newline or open
// and close mid-macro and will then never appear verbatim on a single source line.
//
//   scala-cli run autotranslate/scratch/dead-keys.scala

import java.nio.file.{Files, Paths, Path}
import scala.jdk.CollectionConverters.*

val roots = Seq("compendium", "slides", "plan", "quiz", "glossary", "workspace")
val exts  = Set(".tex", ".scala", ".java")

def sources: Seq[Path] =
  roots.flatMap { r =>
    val p = Paths.get(r)
    if !Files.exists(p) then Nil
    else Files.walk(p).iterator.asScala
      .filter(Files.isRegularFile(_))
      .filter(f => exts.exists(f.toString.endsWith))
      .filter(f => !f.toString.contains("-en/"))   // the mirror is output, not a source
      .toSeq
  }

/** collapse whitespace so a key spanning a newline still matches the file's text */
def flat(s: String): String = s.replaceAll("\\s+", " ").trim

/** Drop `\Eng{...}` the way Latex.mask does with stripEng = true.
  *
  * Without this the check reports FALSE DEAD keys, which is the one failure mode it promises not to
  * have. An override key comes from unit-probe's `clean:` line, i.e. from the EN side, where the gloss
  * is already stripped; the source still carries it. So
  *
  *   key     I Scala kan man skapa ... en så kallad \Emph{hjälpkonstruktor} genom att ...
  *   source  I Scala kan man skapa ... en så kallad \Emph{hjälpkonstruktor} \Eng{auxilliary
  *           constructor} genom att ...
  *
  * never matched, and lect-w05-classes:883 was reported dead while being perfectly live. BR caught
  * this on #1057. Nesting is not handled because `\Eng{}` arguments are plain glosses -- a brace
  * inside one would be a source defect of its own.
  *
  * NB when auditing this tool's output: a reported-dead key whose first words you can still grep in
  * the source is usually a TRUE positive, not a false one. The common cause is a clamp added after
  * the key was written --
  *   key     ... \code{vikt} får namnet \code{v} ...
  *   source  ... \ifswedish\code{vikt}\else\code{weight}\fi{} får namnet \code{v} ...
  * -- which changes the unit out from under the key, i.e. precisely what this reports. Grepping a
  * PREFIX distinguishes nothing; only the whole key does. */
val engRe = """\\Eng\{[^}]*\}""".r
def stripEng(s: String): String = engRe.replaceAllIn(s, "")

@main def deadKeys(): Unit =
  val files = sources
  val hay = files.map(f => flat(stripEng(Files.readString(f)))).mkString("\n")
  println(s"scanned ${files.size} source files, ${hay.length} chars")

  val keys = Overrides.overridingTranslations.keys.toVector.sorted
  val dead = keys.filterNot(k => hay.contains(flat(k)))

  println(s"${keys.size} override keys, ${dead.size} whose Swedish is ABSENT from every source:\n")
  dead.foreach { k =>
    val one = flat(k)
    println(s"  DEAD  ${one.take(100)}${if one.length > 100 then " ..." else ""}")
  }
  if dead.isEmpty then
    println("  (none -- every key's text exists somewhere. Any remaining orphan is a UNIT-BOUNDARY")
    println("   mismatch rather than missing text; probe it with scratch/unit-probe.scala.)")
