//> using scala 3.8.4
//> using jvm 21
//> using dep com.lihaoyi::os-lib:0.11.8

// Merge the open-PR branches into a THROWAWAY consolidated branch, for building a readable pdf of
// everything at once. Ported from the Python original at BR's request on #1057 so scratch/ stays
// all Scala.
//
// It resolves the ONE conflict shape these branches produce -- both sides appended entries to the
// same Map literal in Overrides.scala / CodeGlossary.scala -- and REFUSES everything else rather
// than guessing. Each hunk must pass three guards before "keep both sides" is applied:
//
//   1. the conflicted file is one of the two glossary files,
//   2. neither side of the hunk is empty (an empty side is a delete/modify, not an append),
//   3. the two sides share no identical line AND no MAP KEY.
//
// Guard 3's key half is the one that earns its keep. Comparing whole lines is not enough:
//     "lect-w04-objects" -> Map("grön" -> "green")
//     "lect-w04-objects" -> Map("grön" -> "green", "exempel" -> "example", ...)
// are different lines but the same key, so the right resolution is take-the-superset, not keep
// both. Keeping both compiles AND behaves correctly -- a Map literal keeps the last pair, which
// happens to be the superset -- so the duplicate is invisible until dup-keys.scala names it. That
// is exactly why it has to stop here rather than be noticed later.
//
// ALWAYS run scratch/dup-keys.scala afterwards regardless: these guards are a pre-check, not a
// proof. A duplicate can also arise with NO conflict at all, when two branches define the same
// scope key in different places in the file and git merges them cleanly.
//
//   scala-cli run autotranslate/scratch/merge-consolidated.scala -- <branch>...
//
// Exit 0 = all merged, 1 = stopped on a hunk a human must look at, 2 = refused to start.

import java.nio.charset.StandardCharsets.UTF_8

val allowed = Set("autotranslate/Overrides.scala", "autotranslate/CodeGlossary.scala")

/** Explicit UTF-8 both ways (BR, #1057). The corpus is full of åäö, and a JVM started with a
  * non-UTF-8 default charset would silently mangle every entry this tool copies. */
def read(p: os.Path): String  = String(os.read.bytes(p), UTF_8)
def write(p: os.Path, s: String): Unit = os.write.over(p, s.getBytes(UTF_8))

def git(args: String*): (Int, String) =
  val r = os.proc("git" +: args).call(cwd = os.pwd, check = false, mergeErrIntoOut = true)
  (r.exitCode, r.out.text(UTF_8).trim)

/** non-blank, non-comment payload lines of one conflict side */
def body(lines: Seq[String]): Seq[String] =
  lines.map(_.trim).filter(l => l.nonEmpty && !l.startsWith("//"))

val mapKeyRe = """^\s*(\"\"\".*?\"\"\"|"(?:[^"\\]|\\.)*")\s*->""".r

/** the map keys a conflict side defines, so an extended entry is not mistaken for a new one */
def keysOf(lines: Seq[String]): Set[String] =
  lines.flatMap(l => mapKeyRe.findFirstMatchIn(l).map(_.group(1))).toSet

/** Resolve every conflict hunk in `path`, or None if any hunk fails a guard. */
def resolve(path: os.Path): Option[(String, Int)] =
  val out = StringBuilder()
  var hunks = 0
  val it = read(path).split("\n", -1).iterator
  while it.hasNext do
    val line = it.next()
    if !line.startsWith("<<<<<<<") then { out ++= line; if it.hasNext then out ++= "\n" }
    else
      val ours, theirs = collection.mutable.ArrayBuffer.empty[String]
      var cur = ours
      var closed = false
      while it.hasNext && !closed do
        val l = it.next()
        if l.startsWith("=======") then cur = theirs
        else if l.startsWith(">>>>>>>") then closed = true
        else cur += l
      val (a, b) = (body(ours.toSeq), body(theirs.toSeq))
      if a.isEmpty || b.isEmpty then
        println(s"  STOP $path: one side of a hunk is empty (delete/modify, not append)")
        return None
      val shared = a.toSet & b.toSet
      if shared.nonEmpty then
        println(s"  STOP $path: both sides carry the same line(s): ${shared.toSeq.sorted.take(3).mkString(", ")}")
        return None
      val dupKeys = keysOf(a) & keysOf(b)
      if dupKeys.nonEmpty then
        println(s"  STOP $path: both sides define the same map key(s): ${dupKeys.toSeq.sorted.take(3).mkString(", ")}")
        println( "       -> take the SUPERSET side, or union the inner maps; do not keep both")
        return None
      for l <- ours do { out ++= l; out ++= "\n" }
      for l <- theirs do { out ++= l; out ++= "\n" }
      hunks += 1
  Some((out.toString, hunks))

@main def mergeConsolidated(branches: String*): Unit =
  if branches.isEmpty then
    println("usage: merge-consolidated <branch>..."); sys.exit(2)

  // REFUSE TO RUN OUTSIDE A THROWAWAY BRANCH (BR, #1057). The python original would happily have
  // committed onto master if run there by mistake, and these merges are not review-quality history:
  // the whole point of a consolidated branch is that it is thrown away after the pdf is read.
  val (_, branch) = git("rev-parse", "--abbrev-ref", "HEAD")
  if !branch.startsWith("consolidated-") then
    println(s"refusing to run on '$branch': this rewrites history in ways meant for a throwaway branch.")
    println("check out a branch named consolidated-<date> first, e.g.")
    println("    git checkout -b consolidated-2026-12-02 upstream/master")
    sys.exit(2)

  val (dirtyRc, dirty) = git("status", "--porcelain", "--untracked-files=no")
  if dirty.nonEmpty then
    println(s"refusing to run with uncommitted changes:\n$dirty"); sys.exit(2)

  for b <- branches do
    val (rc, _) = git("merge", "--no-edit", b)
    if rc == 0 then println(s"$b :: ok")
    else
      val (_, names) = git("diff", "--name-only", "--diff-filter=U")
      val files = names.split("\n").map(_.trim).filter(_.nonEmpty).toSeq
      val bad = files.filterNot(allowed.contains)
      if files.isEmpty || bad.nonEmpty then
        println(s"$b :: STOP, unexpected conflict in ${if bad.nonEmpty then bad.mkString(", ") else "nothing"}")
        sys.exit(1)
      var total = 0
      for f <- files do
        resolve(os.pwd / os.RelPath(f)) match
          case None => sys.exit(1)
          case Some((text, n)) =>
            write(os.pwd / os.RelPath(f), text); total += n
            git("add", f)
      val (crc, cout) = git("commit", "--no-edit")
      if crc != 0 then { println(s"$b :: STOP, commit failed: ${cout.take(200)}"); sys.exit(1) }
      println(s"$b :: merged, $total append hunk(s) kept both sides in ${files.size} file(s)")
  println("all merged -- now run scratch/dup-keys.scala")
