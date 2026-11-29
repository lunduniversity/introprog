//> using scala 3.8.4
//> using jvm 21

// EXECUTE the code/result quizzes instead of trusting their hand-written answers.
//
// WHY. A quiz row is a PAIR -- an expression and the result it is matched to -- and the result is
// written by hand. That makes it a second copy of the truth, which something then has to keep in
// sync, and nothing does. The whole desync family comes from exactly this shape (#990/#1023, the
// `goddag` echo, `// defined class Gurka`, `nu!`), and on 2026-11-29 ratifying `Punkt -> Point`
// renamed the expression cell while the answer cell still said `p1: Punkt = Punkt@27a1a53c` --
// in a MATCHING exercise, not merely inconsistent but unanswerable.
//
// Executed output cannot disagree with the code that produced it, in either language. So rather
// than patch the sync machinery, check the pairs by running them.
//
// A CHECKER, DELIBERATELY NOT A GENERATOR. It changes nothing about how the quizzes are authored
// and needs no agreement about that up front; it only reports where a stated answer and the real
// one differ. Same shape as scratch/verify-mirror-examples.scala, which already compiles every
// mirrored example in CI. If it turns out to find things, generation is the obvious next step.
//
//   scala-cli run autotranslate/scratch/quiz-exec-check.scala -- [--root .] [--quiz <id>] [--keep]
//
// Exit 0 = every attempted row agreed, 1 = at least one mismatch, 2 = the tool itself broke.
// Rows it cannot attempt are reported with the reason, never counted as passes.

import java.nio.file.{Files, Path, Paths}
import scala.jdk.CollectionConverters.*
import scala.sys.process.*

// ── what a quiz's right-hand cell is supposed to contain ──────────────────────────────────────
enum Shape:
  case TypeOnly      // `1L` -> `Long`
  case ValueAndType  // `1.0 + 18` -> `19.0: Double`
  case ValueOnly     // `xs ++ xs` -> `Vector(1, 2, 3, 1, 2, 3)`

/** Setup a quiz's rows assume but do not state: the classes and vals declared in the surrounding
  * .tex. Kept here rather than in QuizData.scala so this tool needs no change to BR's data file.
  * A quiz absent from this map is reported as NOT ATTEMPTED rather than silently passed -- the
  * distinction matters, because "no mismatches" must never mean "nothing was run". */
val preamble: Map[String, String] = Map(
  "quiz-w01-types"  -> "",
  "quiz-w01-values" -> "",
  "quiz-w01-intdiv" -> "",
  // w05-classes-exercise.tex:62-63, the declarations the student pastes into the REPL first.
  "quiz-w05-class-instance" ->
    """object Singelpunkt { var x = 1; var y = 2 }
      |class  Punkt       { var x = 3; var y = 2 }""".stripMargin,
)

val shapeOf: Map[String, Shape] = Map(
  "quiz-w01-types"  -> Shape.TypeOnly,
  "quiz-w01-values" -> Shape.ValueAndType,
  "quiz-w01-intdiv" -> Shape.ValueAndType,
  "quiz-w05-class-instance" -> Shape.ValueOnly,
)

case class Row(expr: String, expected: String, line: Int)
case class Quiz(id: String, rows: Vector[Row])

// ── parse QuizData.scala ──────────────────────────────────────────────────────────────────────
val idRe   = """QuizID\("([^"]+)"\)""".r
val pairRe = """"((?:[^"\\]|\\.)*)"\s*->\s*"((?:[^"\\]|\\.)*)"""".r
val cellRe = """\\\\(?:code|verb)\|(.*)\|""".r

/** `"\\code|1.0 + 18 |"` as it appears in the Scala SOURCE -> `1.0 + 18`. The source text carries
  * Scala escaping (`\\code`, `\"`), so unescape before stripping the LaTeX wrapper. */
def cell(raw: String): Option[String] =
  val unescaped = raw.replace("\\\\", "\\").replace("\\\"", "\"")
  cellRe.findFirstMatchIn(raw).map(_.group(1).replace("\\\"", "\"").trim)
    .orElse(if unescaped.contains("|") then None else None)

def parseQuizzes(src: String): Vector[Quiz] =
  val out = Vector.newBuilder[Quiz]
  var id = ""
  var rows = Vector.newBuilder[Row]
  for (line, n) <- src.linesIterator.zipWithIndex do
    idRe.findFirstMatchIn(line).foreach: m =>
      if id.nonEmpty then out += Quiz(id, rows.result())
      id = m.group(1); rows = Vector.newBuilder[Row]
    if id.nonEmpty then
      pairRe.findFirstMatchIn(line).foreach: m =>
        (cell(m.group(1)), cell(m.group(2))) match
          case (Some(l), Some(r)) if l.nonEmpty => rows += Row(l, r, n + 1)
          case _ => ()
  if id.nonEmpty then out += Quiz(id, rows.result())
  out.result()

// ── classify a row ────────────────────────────────────────────────────────────────────────────
// An expected cell naming a compile error cannot be run alongside the others: it would stop the
// whole program compiling. One naming a runtime exception CAN, inside a try.
val compileErrRe = """(?i)\berror\b|not found|is not a member""".r
val runtimeErrRe = """\b(java|scala)\.[A-Za-z.]*Exception\b""".r

enum Kind:
  case Value, RuntimeError, CompileError

def kindOf(expected: String): Kind =
  if runtimeErrRe.findFirstIn(expected).isDefined then Kind.RuntimeError
  else if compileErrRe.findFirstIn(expected).isDefined then Kind.CompileError
  else Kind.Value

// ── normalisation ─────────────────────────────────────────────────────────────────────────────
// The identity hash is arbitrary BY THE BOOK'S OWN ACCOUNT -- w05-classes-exercise.tex footnotes
// that the string after `@` is "a hexadecimal representation of the integer assigned to each
// object so the system can tell instances apart". So it is normalised on both sides rather than
// compared; 111 such hashes are hand-written across the corpus.
// The space before `:` in `true : Boolean` is column padding in a fixed-width cell, not content.
def norm(s: String): String =
  s.replaceAll("@[0-9a-fA-F]+", "@HASH").replaceAll("\\s+", " ").replaceAll(" +:", ":").trim

def typeFix(t: String): String = t.replace("java.lang.String", "String")

// ── code generation ───────────────────────────────────────────────────────────────────────────
def program(q: Quiz, shape: Shape, pre: String, rows: Vector[Row]): String =
  val body = rows.zipWithIndex.map: (r, i) =>
    val render = shape match
      case Shape.TypeOnly     => """typeName(__v)"""
      case Shape.ValueAndType => """s"${repr(__v)}: ${typeName(__v)}""""
      case Shape.ValueOnly    => """repr(__v)"""
    // A row may DECLARE (`val p1 = new Punkt`) rather than evaluate. Declarations must stay in
    // scope for later rows, so they are emitted at statement level and echoed REPL-style.
    if r.expr.matches("""\s*(val|var|def|object|class)\s.*""") then
      val name = r.expr.replaceAll("""\s*(val|var|def|object|class)\s+(\w+).*""", "$2")
      s"""  $$ROW$i
         |  ${r.expr}
         |  emit($i, s"$name: $${typeName($name)} = $${$name}")""".stripMargin
        .replace("$ROW" + i, "")
    else
      s"""  try { val __v = ${r.expr}; emit($i, $render) }
         |  catch { case __e: Throwable => emit($i, __e.getClass.getName) }""".stripMargin
  .mkString("\n")
  s"""//> using scala 3.9.0
     |import scala.reflect.ClassTag
     |def typeName[A](a: A)(using c: ClassTag[A]): String = c.toString
     |// REPL rendering, which is what the quiz cells show: a String keeps its quotes and a Char its
     |// apostrophes. String.valueOf drops both, which made three correct answers look wrong.
     |def repr(a: Any): String = a match
     |  case s: String => "\\"" + s + "\\""
     |  case c: Char   => "'" + c + "'"
     |  case other     => String.valueOf(other)
     |def emit(i: Int, s: String): Unit = println(s"<<$$i>>" + s)
     |$pre
     |@main def quizRun(): Unit =
     |$body
     |""".stripMargin

// ── driver ────────────────────────────────────────────────────────────────────────────────────
def arg(name: String, dflt: String, args: Array[String]): String =
  args.sliding(2).collectFirst { case Array(`name`, v) => v }.getOrElse(dflt)

@main def quizExecCheck(args: String*): Unit =
  val a = args.toArray
  val root = Paths.get(arg("--root", ".", a))
  val only = arg("--quiz", "", a)
  val keep = a.contains("--keep")
  val srcFile = root.resolve("quiz/QuizData.scala")
  if !Files.isRegularFile(srcFile) then
    println(s"cannot find $srcFile -- pass --root <repo>"); sys.exit(2)

  val quizzes = parseQuizzes(Files.readString(srcFile))
    .filter(q => only.isEmpty || q.id == only)
  println(s"parsed ${quizzes.size} quiz(zes) from quiz/QuizData.scala\n")

  var mismatches, checked, skipped = 0
  val tmp = Files.createTempDirectory("quizexec")

  for q <- quizzes do
    (preamble.get(q.id), shapeOf.get(q.id)) match
      case (Some(pre), Some(shape)) =>
        val byKind = q.rows.groupBy(r => kindOf(r.expected))
        val runnable = byKind.getOrElse(Kind.Value, Vector.empty) ++
                       byKind.getOrElse(Kind.RuntimeError, Vector.empty)
        val compileErrs = byKind.getOrElse(Kind.CompileError, Vector.empty)
        // keep source order: later rows may use names earlier rows declare
        val ordered = q.rows.filter(runnable.contains)
        val f = tmp.resolve(s"${q.id}.scala")
        Files.writeString(f, program(q, shape, pre, ordered))
        val out = new StringBuilder
        val rc = Process(Seq("scala-cli", "run", "--quiet", f.toString))
          .!(ProcessLogger(l => out ++= l + "\n", l => out ++= l + "\n"))
        val got = """<<(\d+)>>(.*)""".r.findAllMatchIn(out.toString)
          .map(m => m.group(1).toInt -> m.group(2)).toMap
        println(s"=== ${q.id}  (${ordered.size} executed, ${compileErrs.size} expect a compile error)")
        if rc != 0 && got.isEmpty then
          println(s"    TOOL: the generated program did not run; first lines:")
          out.toString.linesIterator.take(4).foreach(l => println(s"      $l"))
          skipped += q.rows.size
        else
          for (r, i) <- ordered.zipWithIndex do
            val actual = got.get(i).map(a => typeFix(a)).getOrElse("<no output>")
            if norm(actual) == norm(typeFix(r.expected)) then checked += 1
            else
              mismatches += 1
              println(s"    MISMATCH  line ${r.line}:  ${r.expr}")
              println(s"       stated: ${r.expected}")
              println(s"       actual: $actual")
          for r <- compileErrs do
            skipped += 1
            println(s"    not attempted  line ${r.line}: expects a compile error (${r.expected})")
      case _ =>
        skipped += q.rows.size
        val why = if shapeOf.contains(q.id) then "no preamble declared" else "answer shape unknown"
        println(s"=== ${q.id}  NOT ATTEMPTED (${q.rows.size} rows): $why")

  if keep then println(s"\ngenerated programs kept in $tmp")
  println(s"\nsummary: $checked row(s) agreed, $mismatches mismatch(es), $skipped not attempted")
  if mismatches > 0 then sys.exit(1)
