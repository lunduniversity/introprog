/** Option B: translate PROSE inside Scala/Java example code — comments (all) and string literals
  * (only Swedish-ish ones) — while leaving ALL code (identifiers, keywords, operators) verbatim, so
  * the mirror still compiles. A small hand-rolled lexer (NOT a parser): it walks the source and only
  * ever hands the TEXT of a comment or string to `tr`; everything else is copied byte-for-byte.
  *
  * Identifiers (e.g. `Grönsak`, `vikt`) stay Swedish — that is Option D's job. This is the safe,
  * compile-preserving first step. See notes/at-code-examples-swedish-investigation.md. */
object Code:
  // Detect Swedish prose in a STRING literal. åäö is a sure sign, but many Swedish strings have none
  // ("Du klarade det!"), so also look for unambiguous Swedish function words (chosen to avoid English
  // collisions — e.g. NOT "men"/"in"/"om"/"man"). Comments are always translated, so this is strings-only.
  // public (pure, immutable) so tooling — e.g. scratch/pdf-swedish.scala — can reuse the SAME notion of
  // "looks Swedish" the translator uses, instead of a divergent ad-hoc copy.
  val swedishWords = Set(
    // function words / pronouns / connectors (unambiguous — avoid English collisions like men/in/om/man)
    "och", "att", "inte", "jag", "han", "hon", "det", "den", "som", "eller", "hej", "tack", "nej",
    "vad", "vem", "vilken", "vilket", "vilka", "hur", "varför", "ingen", "inget", "inga", "alla", "allt",
    "denna", "detta", "dessa", "mycket", "ditt", "din", "dina", "mitt", "sitt", "deras", "ett", "flera",
    // verbs (no åäö)
    "skriv", "skriver", "skrev", "ange", "anger", "angav", "mata", "matar", "valde", "valt", "spara",
    "sparar", "sparade", "sluta", "slutar", "slut", "slutet", "avsluta", "starta", "startar", "skapa",
    "skapar", "skapade", "skapad", "satte", "drog", "lade", "radera", "raderar", "raderade", "raderad",
    "visa", "visar", "visade", "anropa", "anropar", "klarade", "blev", "finns", "duger", "gissa", "gissar",
    // domain nouns
    "talet", "antal", "antalet", "tal", "heltal", "decimaltal", "siffra", "siffror", "bokstav", "ordet",
    "raden", "kolumn", "namnet", "summan", "medel", "konto", "konton", "kontot", "kontonummer", "saldo",
    "belopp", "summa", "kronor", "krona", "uttag", "pengar", "betala", "medlem", "nummer", "gissning",
    // NB: "monster" removed — it is an English homograph (violates this list's "avoid English collisions"
    // principle) and false-flagged pure-English prose (the snake-game lab specs) as Swedish.
    "spelet", "spelare", "vinst", "vinner",
    // lab-domain verbs/nouns (no åäö) for comments
    "rita", "ritar", "returnera", "returnerar", "loopa", "loopar", "kvadrat", "rektangel", "cirkel",
    "linje", "punkt", "bredd", "ruta", "rutor", "plats", "byter", "flytta", "flyttar", "kontrollera",
    "kontrollerar", "funktion", "funktionen", "metoden", "klassen", "variabeln", "listan", "slingan",
    "villkor", "annars", "medan", "sedan", "skapar", "loopen", "anropas", "objektet", "metod",
    // colloquial/slang in code COMMENTS (no åäö, no English collision) — caught a leak where a B0+D
    // unit's English branch kept a Swedish comment ("funkar utan case men vill ha najs toString").
    "funkar", "najs", "vill", "utan",
    // more diacritic-free comment words missed by the HD2 hybrid on lect-w06-matching ("definierar likhet",
    // "ger alltid referenslikhet"); all unambiguous Swedish, no English collision:
    "definierar", "definieras", "likhet", "olikhet", "ger", "alltid", "samma", "referens", "referenslikhet",
    "referenslikheten", "heltal", "heltalet")
  def swedishish(s: String): Boolean =
    s.exists("åäöÅÄÖ".contains) ||
      s.toLowerCase.split("[^a-zåäö]+").exists(swedishWords.contains)

  // A line comment that is actually a scala-cli directive (`//> using …`) or a commented-out one
  // (`//using scala …`) must be kept byte-for-byte — translating it would corrupt the build config.
  private val directiveRe = raw"using\s+(scala|dep|option|options|platform|jvm|resourceDir|file|files|test|mainClass|java|javaOpt|repository|toolkit)\b.*".r
  private def isDirective(content: String): Boolean =
    val t = content.stripLeading
    t.startsWith(">") || directiveRe.matches(t)

  /** Translate comments + Swedish-ish string content in `src` via `tr`; keep all code verbatim.
    * `tr` should be effect-free w.r.t. code safety: it must NOT introduce a `"` or newline (the caller
    * — Translate.translatePlain — guarantees this), so string/line-comment delimiters stay intact.
    *
    * `skipTexComments` (opt-in, only the code-ENV hybrid `translateCodeEnvBodies` sets it): when a code
    * environment body comes from a DISABLED / `%`-commented `.tex` block, every line is a LaTeX comment.
    * Routing those to the model is wasteful and was the w04-objects flaky-bug source — the model hallucinated
    * a math env from a commented `texttt` path with a `src` glob (whose slash-star sequence even trips this
    * scanner's own block-comment branch) and dropped a `%`, breaking `compendium-en` non-deterministically
    * (the AT-B "introduced LaTeX environment"
    * guard now makes that build-SAFE, so this is the quality/efficiency half: don't send disabled blocks at
    * all, and stop the per-`--all` cache churn). So skip any line whose first non-space char is `%` — copied
    * verbatim, never translated. Default false: a real `.scala` line never starts with `%` (it's modulo, an
    * infix op: `a % b`), so the raw-source path (`--codetest` / workspace) is unaffected. */
  /** End offset (exclusive) of a REAL Scala char literal starting at `i`, or 0 if `src(i)` is just an
    * apostrophe. A char literal is one character, or an escape -- `'x'`, `'\n'`, `'A'` -- and
    * nothing longer.
    *
    * The old scanner treated ANY `'` as opening a char literal and skipped to the next one, copying
    * everything between them verbatim. That is right for `'A'` and wrong for apostrophes in prose
    * output, which this corpus has: `w01-intro-exercise:1358` prints
    *
    *     Namnet 'Kim Finkodare' har 12 bokstäver.
    *
    * so `'Kim Finkodare'` was copied verbatim and no rename could reach the surname -- while the same
    * name in the string literal three lines above, and in the bare echo below, both renamed fine. That
    * is a half-rename, which in this corpus is reliably worse than no rename: the page then shows one
    * person under two names. Making the test exact lets identifier renames into apostrophe-quoted
    * output, where they belong, and still copies genuine char literals untouched.
    *
    * Unpaired apostrophes get better too: `don't` previously opened a span that swallowed text up to
    * the next `'` anywhere later in the block. */
  def charLiteralEnd(src: String, i: Int): Int =
    val n = src.length
    def at(k: Int) = if k < n then src(k) else '\u0000'
    if at(i) != '\'' then 0
    else if at(i + 1) == '\\' then
      if at(i + 2) == 'u' then
        val hex = (i + 3 until math.min(i + 7, n)).forall(k => "0123456789abcdefABCDEF".contains(src(k)))
        if hex && at(i + 7) == '\'' then i + 8 else 0
      else if at(i + 3) == '\'' then i + 4 else 0            // '\n', '\t', '\\', '\'' ...
    else if at(i + 1) != '\'' && at(i + 2) == '\'' then i + 3 // 'x'
    else 0

  def translate(src: String, tr: String => String, skipTexComments: Boolean = false,
      alsoTranslate: String => Boolean = _ => false): String =
    val sb = StringBuilder(); val n = src.length; var i = 0
    // translate inner text of a comment OR string only if it looks Swedish — this skips already-English
    // library comments AND commented-out code (e.g. `//val w = new LifeWindow(20, 20)`), which must NOT
    // be sent to the model (wasteful + a source of masking-leak corruption).
    // `alsoTranslate` opens a second gate for exact human knowledge: a no-åäö Swedish string the swedishish
    // heuristic misses (e.g. "Skalas med skalare.") still routes to `tr` if it's a known Override key, so the
    // Override resolves it. English strings aren't Override keys, so they still never reach the model.
    def piece(s: String): String =
      if s.exists(_.isLetter) && (swedishish(s) || alsoTranslate(s.trim)) then tr(s) else s
    def texCommentLine(k: Int): Boolean = // first non-space char of the line at k is a LaTeX `%`
      var w = k
      while w < n && (src(w) == ' ' || src(w) == '\t') do w += 1
      w < n && src(w) == '%'
    while i < n do
      val c = src(i)
      if skipTexComments && (i == 0 || src(i - 1) == '\n') && texCommentLine(i) then
        val e = src.indexOf('\n', i); val end = if e < 0 then n else e  // copy the whole %-line verbatim
        sb ++= src.substring(i, end); i = end
      else if c == '/' && i + 1 < n && src(i + 1) == '/' then            // line comment
        val e = src.indexOf('\n', i); val end = if e < 0 then n else e
        val content = src.substring(i + 2, end)
        sb ++= "//"; sb ++= (if isDirective(content) then content else piece(content)); i = end
      else if c == '/' && i + 1 < n && src(i + 1) == '*' then       // block comment
        val cl = src.indexOf("*/", i + 2); val inner = src.substring(i + 2, if cl < 0 then n else cl)
        sb ++= "/*"; sb ++= piece(inner); if cl >= 0 then sb ++= "*/"
        i = if cl < 0 then n else cl + 2
      else if c == '"' && i + 2 < n && src(i + 1) == '"' && src(i + 2) == '"' then  // raw string """..."""
        val cl = src.indexOf("\"\"\"", i + 3); val inner = src.substring(i + 3, if cl < 0 then n else cl)
        sb ++= "\"\"\""; sb ++= piece(inner); if cl >= 0 then sb ++= "\"\"\""
        i = if cl < 0 then n else cl + 3
      else if c == '"' then                                         // string "..."
        var j = i + 1
        while j < n && src(j) != '"' do { if src(j) == '\\' then j += 1; j += 1 }
        sb ++= "\""; sb ++= piece(src.substring(i + 1, math.min(j, n))); if j < n then sb ++= "\""
        i = math.min(j + 1, n)
      else if c == '\'' then                                        // char literal — skip verbatim
        // NB this scanner has the same over-match `charLiteralEnd` was written for: a bare
        // apostrophe opens a span that runs to the next one. Deliberately NOT changed here. Nothing
        // currently needs it, and altering what Code.translate offers the translator could add or
        // drop cache keys and move the cache-only fallback gate -- unmeasured risk for no present
        // benefit. The rename side (CodeGlossary.renderCodeIds) is where the defect actually bit.
        var j = i + 1
        while j < n && src(j) != '\'' do { if src(j) == '\\' then j += 1; j += 1 }
        sb ++= src.substring(i, math.min(j + 1, n)); i = math.min(j + 1, n)
      else { sb += c; i += 1 }
    sb.toString
