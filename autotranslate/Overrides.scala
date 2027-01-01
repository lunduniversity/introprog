/** Manual translation overrides — the HIGHEST-precedence layer of the autotranslator.
  *
  * An entry here beats BOTH the model cache AND a fresh model translation, so this is THE place to
  * correct bad English. Because it is ordinary Scala, the compiler validates every entry: a
  * malformed line fails the BUILD, not silently at run time (unlike a hand-edited .tsv where a
  * tab turned into spaces just vanishes).
  *
  * ── HOW TO ADD A FIX ────────────────────────────────────────────────────────────────────────
  *   1. Spot the bad English in compendium-en.pdf or slides-en.
  *   2. Find the matching Swedish in the SOURCE (compendium/ or slides/): the text of one
  *      translation unit — a paragraph, the text of a `\item` bullet, or a heading's text.
  *   3. Add a line to the map below:   swedishKey -> englishValue
  *   4. Rebuild:  sbt "autotranslateProject/run --all" ; sbt pdfCompendiumEn
  *      Your line now wins over the model.
  *
  * ── ⚠ A KEY THAT NEVER MATCHES FAILS SILENTLY ───────────────────────────────────────────────
  *   An entry whose key matches no unit does NOTHING: no error, no warning, no change. It looks
  *   exactly like a fix that works, which is why it is worth a paragraph. Two ways it bites,
  *   both hit on 2026-08-22 while correcting headings:
  *     1. Text read off the built PDF or a pdftk bookmark has ALREADY had its LaTeX stripped.
  *        The unit keeps it:  `Grenar (\emph{Branches})`, not `Grenar (Branches)`.
  *     2. A unit is SPLIT AT a code span. The unit for `Framkalla värde med \texttt{summon}` is
  *        just `Framkalla värde med`, and `Exempel på \textbf{funktionell nedbrytning` ends
  *        WITHOUT its closing brace.
  *   ⇒ DO NOT transcribe the key from the SOURCE .tex. That advice used to stand here and it is what
  *   caused two silent misses on 2026-09-06: a unit can BEGIN inside a macro, so its key opens with a
  *   dangling `}` (`Kontinuerlig Muntaträning}: verifiera …`), and another can END inside an unclosed
  *   one, so its key has no closing brace (`… du gjort \Emph{muntaträning`). Neither is guessable and
  *   both look wrong when correct. GET THE KEY FROM THE SPLITTER:
  *         scala-cli run autotranslate/scratch/unit-probe.scala -- <regex> <file.tex>
  *   and copy its `clean:` line verbatim — that IS the override key.
  *   Then VERIFY: the `overrides: N` figure in the run summary rises by one per APPLIED entry,
  *   so a count that does not move means your key missed. Since 2026-09-06 you do not have to
  *   remember to check: a FULL run now reports `N never matched` and FAILS the cache-only gate on
  *   any orphan key (Main.reportOverrideCoverage). A scoped `--only` run reports but never fails.
  *
  * ── STRINGS & BACKSLASHES (LaTeX!) ──────────────────────────────────────────────────────────
  *   Prefer PLAIN triple-quoted strings — backslashes are LITERAL, no escaping, and (verified on
  *   Scala 3.8) there is no `\u` gotcha, so even `\underline`/`\usepackage` are safe:
  *         """Se \Emph{rutan}""" -> """See the \Emph{box}"""
  *   A normal "..." string needs EVERY backslash doubled:        "\\Emph{x}"
  *   An s"""...""" interpolator ALSO needs doubled backslashes (the `s` processes escapes even in
  *   triple quotes) — so avoid `s"..."` here unless you genuinely need to inject a value.
  *
  * ── KEY / VALUE ─────────────────────────────────────────────────────────────────────────────
  *   KEY   = the CLEAN Swedish of ONE unit, exactly as in the source, trimmed. Plain Swedish —
  *           NOT the internal __C0__ placeholder form.
  *   VALUE = the English you want, used verbatim (may contain LaTeX commands).
  *   ⚠ DUPLICATE KEYS ARE NOT A COMPILE ERROR. This line used to claim they were; a Scala `Map`
  *           literal silently keeps the LAST pair, so a second entry for an existing key replaces the
  *           first with no warning from anywhere — including when the two disagree. Before adding a
  *           short key, check whether it is already in here:
  *                 scala-cli run autotranslate/scratch/dup-keys.scala -- autotranslate/Overrides.scala
  */
object Overrides:
  type Swedish = String
  type English = String

  val overridingTranslations: Map[Swedish, English] = Map(
    // ── week 1: standalone concept words the model mistranslated ────────────────────────────
    // vego example-file strings the model gets wrong (moved from CodeGlossary.str per #943 review): whole-unit
    // match via Code.translate/translatePlain — no substring misfire. Keys are the trimmed string content.
    "Skållas."                     -> "Blanched.",             // skålla = blanch, NOT scald
    "Skalas med skalare."          -> "Peeled with a peeler.", // skalare = peeler, NOT scaler
    "Antal skördade grönsaker:"    -> "Number of harvested vegetables:",
    "Antal ätvärda grönsaker:"     -> "Number of vegetables worth eating:",
    // the Scala comment heading Task 10's main program, w01-intro-lab.tex:449. This is exactly the
    // case `alsoTranslate` exists for: `Code.piece` gates a comment on `swedishish`, and
    // `HUVUDPROGRAM:` has no åäö and is not a stopword, so the heuristic never offers it and no
    // cache row for it could fire. Being an Override key opens that second gate (Translate.scala
    // passes `alsoTranslate = overrides.contains` to the code-env path), and then this entry
    // resolves it. Its sibling fifty lines down, `// HUVUDPROGRAM, mätningar:`, has always
    // translated through the ordinary cache purely because `mätningar` carries an ä.
    "HUVUDPROGRAM:"                -> "MAIN PROGRAM:",
    // w01-intro-exercise Task 6's "look it up in the Scaladoc" paragraph, which reached the reader
    // ENTIRELY in Swedish. It was not a cache miss: the cache holds TWO rows for it (and for an
    // older shape of it), and both store the Swedish as its own English -- give-up rows, which
    // every gate reads as a successful translation. Markup density is the likely cause: masking
    // turns `\textbf{\texttt{\small scala.math}}` into four adjacent placeholders and the unit
    // carries eleven in all, so a model answer that reorders or merges any of them is rejected and
    // the pipeline keeps the Swedish.
    // The key is the unit-probe `clean:` line, NOT retyped from the .tex: the splitter cuts here at
    // a paragraph boundary, and the two interior line breaks each carry a trailing space that is
    // part of the key. Written with explicit \n so those spaces stay visible and survive editing.
    // English is Hans's own wording from his reading notes, with his quotation marks mapped back to
    // the markup they stand for.
    "Om du surfar till \\url{http://www.scala-lang.org/api/current/} och skriver \\code{math} i sökrutan och sedan, efter att du klickat på \n" +
    "\\textbf{\\texttt{\\small scala.math}}, skriver \\textbf{\\texttt{\\small pow}} i rutan längre ner, så filtreras sidan och du hittar dokumentationen \n" +
    "av \\code{ def pow } som du kan klicka på och läsa mer om." ->
      ("If you browse to \\url{http://www.scala-lang.org/api/current/} and type \\code{math} in the search box, and then, " +
       "after you click on \\textbf{\\texttt{\\small scala.math}}, type \\textbf{\\texttt{\\small pow}} in the box further down; " +
       "this will filter the page, and you'll find the documentation for \\code{ def pow }, which you can click on to read more about."),
    "alternativ"          -> "selection",
    "repetition"          -> "repetition",
    "identifierare"       -> "identifier",
    // standalone concept-list items (\item topptyp / \item bottentyp in w10-chaphead): the model mangled these
    // compound words into camelCase pseudo-identifiers ("topptype"/"bottomType"). The CONTEXTUAL rows already
    // say "top type"/"bottom type"; override the standalone ones to match. (Wrong cache rows purged.)
    // (The former `inmixning supertyp` -> `mixin supertype` override was dropped once BR fixed the missing comma
    //  at plan/Plan.scala (53730d5, #952): that item is now two separate concepts, `inmixning`->mixin and
    //  `supertyp`->supertype, each translating on its own via existing cache rows.)
    "topptyp"             -> "top type",
    "bottentyp"           -> "bottom type",
    "slumptal"            -> "random number",
    "dod: operativsystem" -> "dod: operating system",
    "Denna kurs behandlar de tre första." -> "This course covers the first three.", // paradigms slide; model fallback kept Swedish
    // "How do you learn" slide (lect-w01-about): inline \Alert/\Emph split the text into a placeholder-
    // dense unit the model mangles (placeholder reorder/drop → Swedish fallback); override the clean unit.
    // NB: the trailing `}` (closing \Emph) is peeled as structure, so the matched unit ends at "göra!"
    // with an UNBALANCED \Emph{ — key + value omit the closing brace (auto-restored as trailing structure).
    """Genom praktiskt \Alert{eget arbete}: \Emph{Lära genom att göra!""" ->
      """Through practical \Alert{own work}: \Emph{Learning by doing!""",

    // ── slide titles: clear qwen errors (false friends, conflations, bad compounds) ──────────
    "Veckoöversikt"                 -> "Weekly overview",            // qwen: "WeekOverview"
    "Vem går pgk?"                  -> "Who takes pgk?",             // "gå en kurs" = take a course
    "Kursmoment --- varför?"        -> "Course components --- why?", // "moment" = component, not "moment"
    "Laborationer"                  -> "Labs",                       // qwen: "Exercises" (clashes w/ Övningar)
    "Grundtypernas omfång"          -> "Range of the basic types", // "omfång"=range (NOT scope); grundtyp=basic (NOT JVM "primitive")
    "Grundtyper i Scala och primitiva typer Java" -> "Basic types in Scala and primitive types in Java", // mixed unit: model swapped the two terms
    "Grundtyper i Scala"            -> "Basic types in Scala", // grundtyp = basic
    "Funktion, argument, parameter" -> "Function, argument, parameter", // qwen lower-cased "function"
    "Kommandotolk (shell, ''skal'') och terminal" -> "Command interpreter (shell) and terminal", // "skal"->"scal"
    """Historik förstaspråk på D \& C vid LTH""" -> """History of the first programming language at D \& C at LTH""",

    // ── slide titles w04–w13: false friends, a factual howler, bad compounds ────────────────
    "Bogo sort"                               -> "Bogo sort",                 // a REAL algorithm — qwen "fixed" it to "Bubble sort"!
    "Paket i REPL"                            -> "Packages in REPL",          // qwen typo "Pacakets"
    "Övning: en läskig mutant"                -> "Exercise: a scary mutant",  // läskig = scary, NOT "fizzy" (läsk=soda)
    "Exempel: ofärdig kod"                    -> "Example: unfinished code",  // ofärdig = unfinished, not "unreliable"
    "Matchning med eller-mönster"             -> "Matching with or-patterns", // qwen "the-or-pattern"
    "Hitta felorsaken: debugging (avlusning)" -> "Find the cause of the error: debugging", // felorsak = cause
    "Mergekonflikt"                           -> "Merge conflict",            // qwen "MergeConflict"
    "Binärsökning"                            -> "Binary search",             // qwen "BinarySearch"
    "Variansproblem -- tack kompilatorn!"     -> "Variance problem -- thanks to the compiler!", // varians = variance, not "variation"
    "Exempel: PolygonArray, ändring på plats" -> "Example: PolygonArray, in-place modification", // på plats = in place
    "Redovisning på schemalagd labbtid"   -> "Presentation at scheduled lab time",
    "Alla obl. labbar ska vara gk innan munta." -> "Pass all mandatory labs before oral exam.", // gk = godkänd = passed, munta = oral exam, not "meeting"; shortened 2026-12-21 so the lect-w09-assigments overview slide fits (with "the oral exam" the line ended at the edge and TeX added an empty line; dropping "the" is enough)
    // ── lect-w09-assigments overview slide (:9-38) ran ~3 lines off the bottom in English. It fits, as
    // in Swedish, with the shorter sentence above, these two one-line lecture items, and the
    // "Attend several help sessions if needed!" entry from the help-session PR (#1103); checked
    // with all three ("info about the mandatory project" wrapped by one word, hence "mandatory project info").
    // lect-w09-assigments:21, printed "Lecture Monday+Tuesday:" (wrapped to two lines)
    """Förel. mån+tis: Arv och komposition, info om obligatoriska projektet."""
      -> ("""Lecture Mon+Tue: Inheritance and composition, mandatory project info."""),
    // lect-w09-assigments:28, printed "Lecture Monday+Tuesday:" (wrapped to two lines)
    """Förel. mån+tis: Varians \& kontextparametrar, info om valfria tentan."""
      -> ("""Lecture Mon+Tue: Variance \& context parameters, optional exam info."""),
    // lect-w09-assigments:14, printed "Exercise lookup" (the "Prog:" was dropped)
    """Prog: Övning \texttt{lookup}."""
      -> ("""Prog: Exercise \texttt{lookup}."""),
    // lect-w09-assigments:23 and :30: the unit starts inside \Emph{...}; both stayed Swedish
    """Valfri} Lab \texttt{snake0} går över två veckor."""
      -> ("""Optional} Lab \texttt{snake0} runs over two weeks."""),
    """Valfri} Lab \texttt{snake1}  ."""
      -> ("""Optional} Lab \texttt{snake1}  ."""),
    // lect-w09-collections:397 and :409, code comments cut off at the slide edge
    // ("the number of even n", "with toSeq it becomes what we wa")
    "antalet jämna tal" -> "even numbers",
    "med toSeq blir det som vi ville" -> "with toSeq, as we wanted",
    // team-lab-prep-items:17 (in course-instructions, w10-inheritance-lab and the lect-w10 slides),
    // printed "a \textbf{extra large assignment}"
    """Grupplaborationen är en \textbf{extra stor uppgift} och grupparbetet behöver ledtid för att ni ska hinna koordinera er sinsemellan."""
      -> ("""The group project is an \textbf{extra large assignment} and teamwork needs time for you to coordinate with each other."""),

    // ── kojo-commands: paddan = Kojo's TURTLE (the model gave pad / paddle / padd / paddan, and twitch / Lage);
    //    keys from unit-probe, one unit per table row; "the turtle" as in the w01 overrides further down ──
    "Paddan går framåt 25 steg." -> "The turtle moves forward 25 steps.",
    "Paddan går framåt 100 steg." -> "The turtle moves forward 100 steps.",
    "Paddan vrider sig 90 grader åt höger." -> "The turtle turns 90 degrees to the right.",
    "Paddan vrider sig 45 grader åt höger." -> "The turtle turns 45 degrees to the right.",
    "Paddan vrider sig 90 grader åt vänster." -> "The turtle turns 90 degrees to the left.",
    "Paddan vrider sig 45 grader åt vänster." -> "The turtle turns 45 degrees to the left.",
    "Paddan hoppar 25 steg utan att rita." -> "The turtle jumps 25 steps without drawing.",
    "Paddan hoppar 100 steg utan att rita." -> "The turtle jumps 100 steps without drawing.",
    "Paddan hoppar till läget (100, 200) utan att rita." -> "The turtle jumps to the position (100, 200) without drawing.",
    "Paddan vrider sig och går till läget (100, 200)." -> "The turtle turns and moves to the position (100, 200).",
    "Paddan går tillbaka till utgångsläget (0, 0)." -> "The turtle goes back to the starting position (0, 0).",
    "Paddan vrider sig så att nosen pekar åt höger." -> "The turtle turns so that its nose points to the right.",
    "Paddan vrider sig så att nosen pekar åt vänster." -> "The turtle turns so that its nose points to the left.",
    "Paddan vrider sig så att nosen pekar uppåt." -> "The turtle turns so that its nose points up.",
    "Paddan vrider sig så att nosen pekar neråt." -> "The turtle turns so that its nose points down.",
    "Paddan vrider sig så att nosen pekar mot läget (100, 200)" -> "The turtle turns so that its nose points towards the position (100, 200)",
    "Paddan vrider nosen till vinkeln 90 grader." -> "The turtle turns its nose to the angle 90 degrees.",
    "Ger vinkelvärdet dit paddans nos pekar." -> "Gives the angle in which the turtle's nose points.",
    "Gör så att paddan ritar jättesakta." -> "Makes the turtle draw extremely slowly.",
    "Paddan skriver med jättestor text nästa gång du gör skriv." -> "The turtle writes with huge text the next time you write.",
    "Paddan ritar en båge med radie 100 och vinkel 90." -> "The turtle draws an arc with radius 100 and angle 90.",
    "Paddan ritar en cirkel med radie 100." -> "The turtle draws a circle with radius 100.",
    "Paddan blir synlig." -> "The turtle becomes visible.",
    "Paddan blir osynlig." -> "The turtle becomes invisible.",
    "Ger paddans x-läge" -> "Gives the turtle's x position",
    "Ger paddans y-läge" -> "Gives the turtle's y position",
    "Sätter ner paddans penna så att den ritar när den går." -> "Puts the turtle's pen down so that it draws when it moves.",
    "Lyfter upp paddans penna så att den INTE ritar när den går." -> "Lifts the turtle's pen so that it does NOT draw when it moves.",
    "Gör så att paddan inte fyller i något när den ritar." -> "Makes the turtle not fill in anything when it draws.",
    "Paddan går fram och svänger höger 4 gånger." -> "The turtle moves forward and turns right 4 times.", // redovisning = presentation, not "redemption"
    "Vad är fördelen med egentyper i stället för arv?" -> "What is the advantage of self-types instead of inheritance?", // egentyp = self-type, not "case class"
    // NB: a title's TRAILING inline \code{}/\texttt{} is peeled as structure, so the key is the PROSE
    // ONLY (the trailing command is restored automatically — and one key covers all \code{X} variants).
    "Exempel: Överskuggning och" -> "Example: Overriding and",      // överskuggning = overriding, not "overlapping"
    "Om veckans övning:"         -> "About this week's exercise:",  // Om = About here, not "If" (matrices/expressions/...)
    "Om veckans labb:"           -> "About this week's lab:",       // (kojo/life/...)
    "Om veckans övning"          -> "About this week's exercise",   // \Subsection form (no colon/\code)
    "Om veckans labb"            -> "About this week's lab",
    "Om kursen"                  -> "About the course",             // \part heading — model: "If the Course"
    "Om ditt lärande"            -> "About your learning",           // \section heading — model: "If your learning"

    // ── code-example prose the strict CODE guards can't keep build-safe ──────────────────────────
    // Swedish comments / string literals in compendium/examples/*.{scala,java}. The model's output
    // trips the code guards ($var / \n-escape / placeholder), so these become sv==sv code-cache
    // fallbacks that the code self-heal DROPS on every load (sv==sv with åäö) → a model call every
    // `--all` run. A verbatim override is the deterministic fix (and gives real English). KEY = the
    // exact comment/string body Code.translate hands to the translator (trimmed of outer whitespace).
    // NB: string-literal keys keep the source's LITERAL `\n` (use """…""" — no escape processing);
    // the block-comment key has a REAL newline+tab (use "…" so \n\t are interpreted).
    """Vilken dörr väljer du? V=vänster H=Höger\n""" -> """Which door do you choose? V=left H=Right\n""", // irritext.scala
    """\nUtökad for-sats fungerar även med primitiva vektorer:""" -> """\nEnhanced for-statement also works with primitive arrays:""", // TestGenerics.java
    // lect-w02-codestruct, N-FAKULTET slide: the cache has "What happens if $n$ is true?"
    "Vad händer om $n$ är ett?" -> "What happens if $n$ is one?",
    // Hangman.java, hangman1/2.scala and generics/TestPitfall3.java: the code cache holds model output with a
    // stray tail for the ":(" strings ("Hung! :(<-C0>", "(0,0) DOES NOT EXISTS :(<hrahsip>"), and the other
    // two have no å/ä/ö or known Swedish word, so they stayed Swedish
    "Hängd! :(" -> "Hanged! :(",
    "BRA! :)" -> "GOOD! :)",
    "(0,0) FINNS INTE :(" -> "(0,0) DOES NOT EXIST :(",
    "Problem med hasVertex()!!" -> "Problem with hasVertex()!!",
    """$msg\nRätt svar: $secret""" -> """$msg\nCorrect answer: $secret""", // hangman2.scala (keep $msg/$secret/\n)
    "*\n\t * Tar bort punkten på plats pos. Efterföljande element flyttas" ->
      "*\n\t * Removes the point at position pos. Subsequent elements are shifted", // vector/Polygon.java block comment
    """\n\n*** ALLA SITT UTOM VINNARE:""" -> """\n\n*** EVERYONE SIT EXCEPT THE WINNER:""", // RegisterToggleWinner.scala

    // ── slides/simple/intro + lect-w01-intro: emphasis-dense prose the model kept Swedish. Keys copied
    //    verbatim from --sweep-fallbacks; English hand-authored (beats gemma2 — e.g. restores "is" before
    //    \Emph{executed}). Kill-Swedish-first; wording is faithful but not fussed-over. ───────────────
    """Minnet innehåller endast \Alert{heltal} som \newline representerar \Emph{data} \Alert{och} \Emph{instruktioner}.""" ->
      """Memory contains only \Alert{integers} that \newline represent \Emph{data} \Alert{and} \Emph{instructions}.""",
    """Ett \Emph{programmeringsspråk} används av människor för att skriva \Emph{källkod} som kan översättas av en \Emph{kompilator} till \Emph{maskinspråk} som i sin tur \Emph{exekveras} av en dator.""" ->
      """A \Emph{programming language} is used by people to write \Emph{source code} that can be translated by a \Emph{compiler} into \Emph{machine language}, which in turn is \Emph{executed} by a computer.""",
    """När programmet tolkas sker \Emph{evaluering} av uttrycket, vilket ger ett resultat i form av ett \Emph{värde} som har en \Emph{typ}.""" ->
      """When the program is interpreted, \Emph{evaluation} of the expression takes place, producing a result in the form of a \Emph{value} that has a \Emph{type}.""",
    """Man kan \Emph{konkatenera} strängar med operatorn +""" -> """You can \Emph{concatenate} strings with the + operator""",
    """Man kan i Scala (men inte Java) få hjälp av kompilatorn att övervaka bygget av strängar med \Emph{stränginterpolatorn} \Alert{s}:""" ->
      """In Scala (but not Java) the compiler can help you oversee the building of strings with the \Emph{string interpolator} \Alert{s}:""",
    """Det finns \Alert{inte} oändligt antal decimaler vilket ger problem med \Alert{avvrundingsfel}:""" ->
      """There is \Alert{not} an infinite number of decimals, which causes problems with \Alert{rounding errors}:""",
    """En \Emph{funktion} räknar ut \Alert{resultat} baserat på indata som kallas \Emph{argument}.""" ->
      """A \Emph{function} computes a \Alert{result} based on input data called \Emph{arguments}.""",
    """Parametrarnas typ \Alert{måste} beskrivas efter \Emph{kolon}.""" ->
      """The parameters' type \Alert{must} be described after a \Emph{colon}.""",
    """En \Emph{variabeldeklaration} medför att \Alert{plats i datorns minne} reserveras så att värden av den typ som variabeln kan referera till får plats där.""" ->
      """A \Emph{variable declaration} causes \Alert{space in the computer's memory} to be reserved so that values of the type the variable can refer to fit there.""",
    """Tilldelningssatser är \emph{inte} matematisk likhet""" -> """Assignment statements are \emph{not} mathematical equality""",
    """Först beräknas \Emph{uttrycket till höger} om tilldelningstecknet.""" ->
      """First, \Emph{the expression to the right} of the assignment sign is computed.""",
    """Sedan \Emph{ersätts värdet} som variabelnamnet refererar till av det beräknade uttrycket.""" ->
      """Then \Emph{the value is replaced} that the variable name refers to, by the computed expression.""",

    // ── w01 learning goals (modules/w01-intro-exercise-goals.tex) — render in the slide overview AND
    //    compendium-en; clean prose bullets the model kept Swedish. Keys = the \item prose, verbatim. ──
    """Förstå vad som händer när satser exekveras och uttryck evalueras.""" ->
      """Understand what happens when statements are executed and expressions are evaluated.""",
    """Känna till betydelsen av begreppen sekvens, alternativ, repetition och abstraktion.""" ->
      """Know the meaning of the concepts sequence, selection, repetition and abstraction.""",
    """Känna till litteralerna för enkla värden, deras typer och omfång.""" ->
      """Know the literals for simple values, their types and range.""",
    """Kunna deklarera och använda variabler och tilldelning, samt kunna rita bilder av minnessituationen då variablers värden förändras.""" ->
      """Be able to declare and use variables and assignment, and to draw pictures of the memory situation as variables' values change.""",
    """Förstå skillnaden mellan olika numeriska typer, kunna omvandla mellan dessa och vara medveten om noggrannhetsproblem som kan uppstå.""" ->
      """Understand the difference between different numeric types, be able to convert between them, and be aware of precision problems that can arise.""",
    """Förstå booleska uttryck och värdena \code{true} och \code{false}, samt kunna förenkla booleska uttryck.""" ->
      """Understand boolean expressions and the values \code{true} and \code{false}, and be able to simplify boolean expressions.""",
    """Förstå skillnaden mellan heltalsdivision och flyttalsdivision, samt användning av rest vid heltalsdivision.""" ->
      """Understand the difference between integer division and floating-point division, and the use of the remainder in integer division.""",
    """Förstå precedensregler och användning av parenteser i uttryck.""" ->
      """Understand precedence rules and the use of parentheses in expressions.""",
    """Kunna använda \code{if}-satser och \code{if}-uttryck.""" -> """Be able to use \code{if} statements and \code{if} expressions.""",
    """Kunna använda \code{for}-satser och \code{while}-satser.""" -> """Be able to use \code{for} statements and \code{while} statements.""",
    """Kunna använda \code{math.random()} för att generera slumptal i olika intervaller.""" ->
      """Be able to use \code{math.random()} to generate random numbers in various intervals.""",
    """Kunna beskriva skillnader och likheter mellan en procedur och en funktion.""" ->
      """Be able to describe differences and similarities between a procedure and a function.""",

    // ── w01-intro-exercise: genuine prose the model kept Swedish (exact keys from --sweep-fallbacks) ──
    """Du behöver en dator med Scala och Kojo, se appendix~\ref{appendix:compile} och  \ref{appendix:kojo}.""" ->
      """You need a computer with Scala and Kojo, see appendix~\ref{appendix:compile} and  \ref{appendix:kojo}.""",
    """Vad har uttrycket \code{ "hej" * 3 } för typ och värde? Testa i REPL.""" ->
      """What type and value does the expression \code{ "hej" * 3 } have? Test it in REPL.""",
    """Gör så att paddan \emph{inte} fyller i något när den ritar.""" ->
      """Makes the turtle \emph{not} fill in anything when it draws.""",
    // w01-intro-exercise:739, the Swedish said Sänker (lowers); penUp lifts the pen
    """Lyfter upp paddans penna så att den \emph{inte} ritar när den går.""" ->
      """Lifts the turtle's pen so that it does \emph{not} draw when it moves.""",
    """En sats \emph{gör} något (t.ex. skriver ut något), men resulterat inte i något användbart värde.""" ->
      """A statement \emph{does} something (e.g. prints something), but does not result in any useful value.""",
    """Deklarera en procedur \code{updateHighscore} som tar en parameter \code{points} och tilldelar \code{highscore} ett nytt värde om \code{points} är större än \code{highscore} och skriver ut strängen \code{"REKORD!"}. Om inte \code{points} är större än \code{highscore} ska strängen \code{"GE INTE UPP!"} skrivas ut. Testa proceduren i REPL.""" ->
      """Declare a procedure \code{updateHighscore} that takes a parameter \code{points} and assigns \code{highscore} a new value if \code{points} is greater than \code{highscore}, and prints the string \code{"REKORD!"}. If \code{points} is not greater than \code{highscore}, the string \code{"GE INTE UPP!"} should be printed. Test the procedure in REPL.""",
    """Gör en ny variant av \code{updateHighscore}, som \emph{inte} är en procedur utan i stället är en funktion som ger en sträng för senare utskrift.""" ->
      """Make a new variant of \code{updateHighscore} that is \emph{not} a procedure but instead a function that returns a string for later printing.""",
    """Utskrift: \code{1:krona 2:klave 3:krona 4:krona 5:klave } eller liknande beroende på vilka slumptal \code{math.random()} ger.""" ->
      """Output: \code{1:krona 2:klave 3:krona 4:krona 5:klave } or similar, depending on which random numbers \code{math.random()} produces.""",
    """Antag att \code{poäng} och \code{highscore} är heltalsvariabler medan \code{klar} är av typen \code{Boolean}.""" ->
      """Assume that \code{poäng} and \code{highscore} are integer variables while \code{klar} is of type \code{Boolean}.""",
    """Du skapar ett \code{BigInt}-heltal med \code{BigInt(2)} och kan anropa funktionen \code{pow} på en \code{BigInt} med punktnotation.""" ->
      """You create a \code{BigInt} integer with \code{BigInt(2)} and can call the function \code{pow} on a \code{BigInt} using dot notation.""",
    """Sök upp dokumentationen för \code{java.lang.Integer}.\\Använd metoderna \code{toBinaryString} och \code{toHexString} för att fylla i tabellen nedan.""" ->
      """Look up the documentation for \code{java.lang.Integer}.\\Use the methods \code{toBinaryString} and \code{toHexString} to fill in the table below.""",
    """Sök upp dokumentationtionen för\\\code{java.lang.Math.multiplyExact} och läs om vad den metoden gör.""" ->
      """Look up the documentation for\\\code{java.lang.Math.multiplyExact} and read about what that method does.""",

    // ── w06-patterns-exercise: prose around Swedish domain-term \code{} identifiers (kept code) ──
    """En \textbf{förseglad typ} måste ha alla sina subtyper i en och samma kodfil.""" ->
      """A \textbf{sealed type} must have all its subtypes in one and the same source file.""",
    // Re-keyed 2026-12-10 (w06-en): the inline \ifswedish switches added for the Suit rename had
    // stranded these keys, so the cache printed "parallel color"; "same-colour suit" follows sameColourSuit.
    """Anropa \ifswedish\code{parafärg}\else\code{sameColourSuit}\fi{} med den ''glömda'' färgen. Hur lyder felmeddelandet? Är det ett kompileringsfel eller ett körtidsfel?""" ->
      """Call \code{sameColourSuit} with the ''forgotten'' suit. What does the error message say? Is it a compile-time error or a run-time error?""",
    """Tänk på att denna gången är \ifswedish\code{Färg}\else\code{Suit}\fi{} inget \code{sealed trait}, utan istället en enumeration (\code{enum}). Klistra in funktionen i REPL.""" ->
      """Note that this time \code{Suit} is not a \code{sealed trait}, but instead an enumeration (\code{enum}). Paste the function into the REPL.""",
    """Andra grenen passar med \code{Vector("hej")} och variablen \code{a} binds till \code{"hej"}.""" ->
      """The second branch matches \code{Vector("hej")} and the variable \code{a} is bound to \code{"hej"}.""",
    """Ett \code{Exception} kastas med felmeddelandet \textit{PANG!}.""" ->
      """An \code{Exception} is thrown with the error message \textit{PANG!}.""",
    """skapas som kastar ett \code{Exception} med felmeddelandet \textit{PANG!}.""" ->
      """is created that throws an \code{Exception} with the error message \textit{PANG!}.""",
    """Slutligen ändras \code{def slumpgrönsak} till följande:""" ->
      """Finally, \code{def slumpgrönsak} is changed to the following:""",
    """tilldelas en instans av \code{Gurka}-klassen med \code{vikt = 42} och \code{ärÄtbar = true}.""" ->
      """is assigned an instance of the \code{Gurka} class with \code{vikt = 42} and \code{ärÄtbar = true}.""",

    // ── lect-w02-codestruct: clean emphasis-dense slide prose (balanced \Emph/\Alert) ──
    """Man kan i REPL \Emph{deklarera} variabler och funktioner med \Emph{samma namn} \Alert{flera gånger} på samma nivå.""" ->
      """In the REPL you can \Emph{declare} variables and functions with the \Emph{same name} \Alert{multiple times} at the same level.""",
    """Om du får krona har du vunnit.""" -> """If you get heads, you have won.""",
    """Loopa genom en samling med en \texttt{while}-sats""" -> """Loop through a collection with a \texttt{while} statement""",
    """Är \Emph{oföränderlig}: du kan lita på att elementreferenserna aldrig någonsin kommer att ändras.""" ->
      """Is \Emph{immutable}: you can trust that the element references will never ever change.""",
    """Spara nedan Scala-kod i filen \code{hej.scala}:""" -> """Save the Scala code below in the file \code{hej.scala}:""",
    """En \href{https://sv.wikipedia.org/wiki/Algoritm}{algoritm} är en sekvens av instruktioner som beskriver hur man löser ett problem.""" ->
      """An \href{https://sv.wikipedia.org/wiki/Algoritm}{algorithm} is a sequence of instructions that describes how to solve a problem.""",
    """Denna bättre \code{isHighscore} är nu en \Emph{äkta funktion} som alltid ger samma svar för samma argument och \Alert{saknar sidoeffekter}; dessa funktioner är ofta lättare att förstå.""" ->
      """This better \code{isHighscore} is now a \Emph{pure function} that always gives the same answer for the same arguments and \Alert{has no side effects}; such functions are often easier to understand.""",
    """I Scala (till skillnad från många andra språk) har ett block ett \Emph{värde} och är alltså ett \Emph{uttryck}.""" ->
      """In Scala (unlike many other languages) a block has a \Emph{value} and is therefore an \Emph{expression}.""",
    """Du \Emph{deklarerar egna procedurer} genom att ange \texttt{\Alert{Unit}} som returvärdestyp.""" ->
      """You \Emph{declare your own procedures} by specifying \texttt{\Alert{Unit}} as the return type.""",
    """Det som \Alert{görs} kallas (sido)\Emph{effekt}. Ovan är utskriften själva effekten.""" ->
      """What is \Alert{done} is called a (side) \Emph{effect}. Above, the printout is the effect itself.""",
    """Java m.fl. har speciell syntax för procedurer med nyckelordet \jcode{void}, men \Alert{inte} Scala.""" ->
      """Java and others have special syntax for procedures with the keyword \jcode{void}, but Scala does \Alert{not}.""",
    """Genom de namn som definieras skapas \Emph{återanvändbara abstraktioner} som kapslar in det funktionen gör.""" ->
      """Through the names that are defined, \Emph{reusable abstractions} are created that encapsulate what the function does.""",
    """Abstraktioner som beräknar eller gör \Emph{en enda, väldefinierad sak} är enklare att använda, jämfört med de som gör många, helt olika saker.""" ->
      """Abstractions that compute or do \Emph{a single, well-defined thing} are easier to use than those that do many, completely different things.""",

    // ── lect-w01-intro "Examples of programming languages": language NAMES are proper nouns (identical
    //    in both languages). gemma2 hallucinated these tiny \item units (Java->Scala, C->Case, Go->Move on,
    //    C#->Case#). Identity overrides stop the model from touching them. ──
    """Java""" -> """Java""",
    """C""" -> """C""",
    """C++""" -> """C++""",
    """C\#""" -> """C\#""",
    """Python""" -> """Python""",
    """JavaScript""" -> """JavaScript""",
    """Rust""" -> """Rust""",
    """Go""" -> """Go""",
    """Kotlin""" -> """Kotlin""",

    // ── w01 mixed-fallback bullets the model mangled (BR-flagged) ──
    // gemma2 hallucinated a "J": "Med en VM" -> "With a JVM" (confusing, JVM is the NEXT bullet).
    """Med en VM blir källkoden \Emph{plattformsoberoende} och fungerar på många olika maskiner.""" ->
      """With a VM the source code becomes \Emph{platform-independent} and works on many different machines.""",
    """En \Emph{variabel} kan tilldelas värdet av ett enkelt eller sammansatt uttryck.""" ->
      """A \Emph{variable} can be assigned the value of a simple or compound expression.""",

    // ── w07-sequences-exercise: clean prose fallbacks ──
    """Fixa svensk sorteringsordning av ÄÅÖ.""" -> """Fix the Swedish sort order of Ä, Å, Ö.""",
    """En palindrom\footnote{\url{https://sv.wikipedia.org/wiki/Palindrom}} är ett ord som förblir oförändrat om man läser det baklänges.""" ->
      """A palindrome\footnote{\url{https://en.wikipedia.org/wiki/Palindrome}} is a word that stays unchanged when read backwards.""",
    """Den vanliga \code{.sorted} jämför på teckenkod och ger fel svensk ordning, medan en \code{Collator} för \code{Locale} \code{"sv"} ger rätt ordning där \code{å}, \code{ä}, \code{ö} kommer sist (efter \code{z}).""" ->
      """The usual \code{.sorted} compares by character code and gives the wrong Swedish order, whereas a \code{Collator} for \code{Locale} \code{"sv"} gives the correct order where \code{å}, \code{ä}, \code{ö} come last (after \code{z}).""",
    """Observera alltså att kopiering med \code{toArray}, \code{toVector}, \code{toBuffer}, etc. \emph{inte är djup}, d.v.s. det är bara instansreferenserna som kopieras och inte själva instanserna.""" ->
      """Note then that copying with \code{toArray}, \code{toVector}, \code{toBuffer}, etc. is \emph{not deep}, i.e. only the instance references are copied and not the instances themselves.""",
    """Implementera med hjälp av en \code{while}-sats funktionen \code{deepCopy} nedan som gör \emph{djup} kopiering, d.v.s skapar en ny array med nya, innehållskopierade mutanter.""" ->
      """Using a \code{while} statement, implement the function \code{deepCopy} below that does \emph{deep} copying, i.e. creates a new array with new, content-copied mutants.""",

    // ── lect-w01-intro: clean single-line prose fallbacks (some with Swedish trapped in masked \href) ──
    """Ha picknick i \href{http://kartor.lund.se/wiki/lundanamn/index.php/Ada_Lovelace-parken}{Ada Lovelace-parken} på Brunnshög!""" ->
      """Have a picnic in \href{http://kartor.lund.se/wiki/lundanamn/index.php/Ada_Lovelace-parken}{Ada Lovelace-parken} at Brunnshög!""",
    """En VM är en ''dator'' implementerad i mjukvara som kan tolka en abstrakt ''maskinkod'' som \Emph{översätts under körning} till den \Alert{verkliga} maskinens konkreta maskinkod.""" ->
      """A VM is a ''computer'' implemented in software that can interpret an abstract ''machine code'' that is \Emph{translated at run time} into the \Alert{real} machine's concrete machine code.""",
    """GitHub för kodlagring -- men \Alert{inte} av lösningar till labbar!""" ->
      """GitHub for code storage -- but \Alert{not} for solutions to labs!""",
    """Om du vill att REPL ska vänta att tolka raden du skrivit och istället ge dig \Emph{ännu en rad}, så tryck först ner ESC-tangenten och sedan ENTER.""" ->
      """If you want the REPL to wait before interpreting the line you typed and instead give you \Emph{another line}, first press the ESC key and then ENTER.""",
    """Scala-kompilatorn gör \href{https://en.wikipedia.org/wiki/Type_inference}{\Emph{typhärledning}}: man \Alert{slipper skriva typerna} om kompilatorn kan lista ut dem med hjälp av typerna hos deluttrycken.""" ->
      """The Scala compiler does \href{https://en.wikipedia.org/wiki/Type_inference}{\Emph{type inference}}: you \Alert{don't have to write the types} if the compiler can figure them out using the types of the subexpressions.""",
    """En identifierare får \Alert{inte} vara ett \Emph{reserverat ord}, se \href{https://github.com/lunduniversity/introprog/releases/latest/download/quickref.pdf}{snabbreferensen} för alla reserverade ord i Scala.""" ->
      """An identifier may \Alert{not} be a \Emph{reserved word}, see \href{https://github.com/lunduniversity/introprog/releases/latest/download/quickref.pdf}{the quick reference} for all reserved words in Scala.""",
    """Genom de namn som definieras skapas \Emph{återanvändbara abstraktioner} som kapslar in det funktionen gör till ett ''byggblock''.""" ->
      """Through the names that are defined, \Emph{reusable abstractions} are created that encapsulate what the function does into a ''building block''.""",
    """Abstraktioner med \Emph{välgenomtänkta namn} är enklare att använda, jämfört med kryptiska eller missvisande namn.""" ->
      """Abstractions with \Emph{well-thought-out names} are easier to use than cryptic or misleading ones.""",

    // ── w06-patterns-exercise: prose around Swedish domain-term \code{} identifiers (kept as code) ──
    """De angivna parametrarna tilldelas namn, \code{vikt} får namnet \code{v} och \code{ärRutten} namnet \code{rutten} och skrivs sedan ut. Byts namnen dessa ges skrivs de ut i den omvända ordningen.""" ->
      """The given parameters are assigned names: \code{vikt} gets the name \code{v} and \code{ärRutten} the name \code{rutten}, and are then printed. If the given names are swapped, they are printed in the reverse order.""",
    """Vi ska nu undersöka vad som händer om man glömmer en av case-grenarna i matchningen i \ifswedish\code{parafärg}\else\code{sameColourSuit}\fi. ''Glöm'' alltså avsiktligt en av case-grenarna och klistra in den nya \ifswedish\code{parafärg}\else\code{sameColourSuit}\fi{} med den ofullständiga matchningen.""" ->
      """We will now investigate what happens if you forget one of the case branches in the match in \code{sameColourSuit}. So deliberately ''forget'' one of the case branches and paste in the new \code{sameColourSuit} with the incomplete match.""",
    """Felmeddelandet fås av att REPL:en behandlar varje inmatning individuellt och tillåter därför inte att subtypen \ifswedish\code{Spader}\else\code{Spades}\fi{} ärver från  supertypen \ifswedish\code{Färg}\else\code{Suit}\fi{} eftersom denna var förseglad . Mer om detta senare i kursen...""" ->
      """The error message arises because the REPL treats each input individually and therefore does not allow the subtype \code{Spades} to inherit from the supertype \code{Suit}, since the latter was sealed. More on this later in the course...""",
    """Nu accepteras koden utan fel eftersom den förseglade typen \ifswedish\code{Färg}\else\code{Suit}\fi{} och alla dess subtyper (\ifswedish\code{Spader}\else\code{Spades}\fi, \ifswedish\code{Hjärter}\else\code{Hearts}\fi, \ifswedish\code{Ruter}\else\code{Diamonds}\fi, \ifswedish\code{Klöver}\else\code{Clubs}\fi) ligger i samma kodfil, inuti det yttre objektet \ifswedish\code{Kortlek}\else\code{Deck}\fi.""" ->
      """Now the code is accepted without error, because the sealed type \code{Suit} and all its subtypes (\code{Spades}, \code{Hearts}, \code{Diamonds}, \code{Clubs}) are in the same source file, inside the outer object \code{Deck}.""",
    """Likt uppgift \ref{task:match-sealedtrait}\ref{subtask:match-sealedtrait-function} så kan även här en \code{import}-sats skrivas för att nå medlemmarna i \ifswedish\code{Färg}\else\code{Suit}\fi{} utan punktnotation.""" ->
      """Like in task \ref{task:match-sealedtrait}\ref{subtask:match-sealedtrait-function}, here too an \code{import} statement can be written to reach the members of \code{Suit} without dot notation.""",
    """Om ett kanske saknat värde packas in i en \code{Option} , finns det i en speciell slags samling som bara kan innehålla \emph{inget} eller \emph{något} värde, och alltså har antingen storleken \code{0} eller \code{1}.""" ->
      """If a possibly-missing value is wrapped in an \code{Option}, it lives in a special kind of collection that can contain only \emph{no} or \emph{some} value, and thus has either size \code{0} or \code{1}.""",
    """applicerar \code{def öka} till det enda elementen i \code{kanske}, 42. Denna funktion returnerar en \code{Some} med värdet 43 som tilldelas \code{merKanske}.""" ->
      """applies \code{def öka} to the single element in \code{kanske}, 42. This function returns a \code{Some} with the value 43, which is assigned to \code{merKanske}.""",
    """Ta bort predikatet \code{ärÄtvärd} i objektet \code{Main} och inför i stället en abstrakt metod \code{def ärÄtbar: Boolean} i traiten \code{Grönsak}.""" ->
      """Remove the predicate \code{ärÄtvärd} in the object \code{Main} and instead introduce an abstract method \code{def ärÄtbar: Boolean} in the trait \code{Grönsak}.""",
    """Ändra i huvudprogrammet i enlighet med ovan ändringar så att \code{ärÄtvärd} anropas som en metod på de skördade grönsaksobjekten när de ätvärda ska filtreras ut.""" ->
      """Modify the main program in accordance with the changes above so that \code{ärÄtvärd} is called as a method on the harvested vegetable objects when the edible ones are to be filtered out.""",
    """Mönstret \code{namn @ delmönster} binder ett namn till hela det matchade värdet samtidigt som delmönstret plockar isär det:""" ->
      """The pattern \code{name @ subpattern} binds a name to the whole matched value, while the subpattern takes it apart:""",

    // ── w07-sequences-exercise: clean prose ──
    """Tyvärr så följer ordningen av ÄÅÖ inte svenska regler, men det ignorerar vi i fortsättningen för enkelhets skull; om du är intresserad av hur man kan fixa  detta, gör uppgift \ref{task:swedish-letter-ordering}.""" ->
      """Unfortunately the ordering of ÄÅÖ does not follow Swedish rules, but we ignore that in the following for simplicity; if you are interested in how to fix this, do task \ref{task:swedish-letter-ordering}.""",
    """Indata är en sekvens av booleska värden där krona kodas som \code{true} och klave kodas som \code{false}. För registreringen ska du använda en lokal \code{Array[Int]}. I resultatet ska antalet utfall av \code{krona} ligga på första platsen i 2-tupeln och på andra platsen ska antalet utfall av \code{klave} ligga.""" ->
      """The input is a sequence of boolean values where heads is coded as \code{true} and tails as \code{false}. For the registration, use a local \code{Array[Int]}. In the result, the count of \code{krona} outcomes should be in the first position of the 2-tuple and the count of \code{klave} outcomes in the second.""",
    """Antalet krona och klave blir ungefär lika (cirka 500 vardera); det exakta utfallet varierar mellan körningar eftersom \code{flips} singlar slumpmässigt.""" ->
      """The number of heads and tails becomes roughly equal (about 500 each); the exact outcome varies between runs because \code{flips} flips randomly.""",
    // code comments with no å/ä/ö: swedishish never offers them to the model, so only an Overrides
    // key reaches them (via alsoTranslate). The key is the TRIMMED comment text.
    "fylld med null-referenser" -> "filled with null references",
    "Array med 6 nollor" -> "Array with 6 zeros",
    "kopierar referenserna till ny Array" -> "copies the references into a new Array",
    "djupkopierar till ny Vector" -> "deep-copies into a new Vector",

    // ── w07-sequences-exercise-goals: two half-translated goals ──
    """Kunna sortera sekvenssamlingar innehållande objekt av grundtyper med hjälp av inbyggda och egendefinierade sorteringsordningar med metoderna \code{sorted}, \code{sortBy} och \code{sortWith}.""" ->
      """Be able to sort sequence collections containing objects of basic types using built-in and user-defined orderings with the methods \code{sorted}, \code{sortBy} and \code{sortWith}.""",
    """Kunna beskriva egenskaperna hos sekvenssamlingarna \code{Vector}, \code{List}, \code{Array}, \code{ArrayBuffer} och \code{ListBuffer}.""" ->
      """Be able to describe the properties of the sequence collections \code{Vector}, \code{List}, \code{Array}, \code{ArrayBuffer} and \code{ListBuffer}.""",

    // ── lect-w07-seq: "Properties of some sequence collections", "Immutable or mutable?", sequence algorithms ──
    // Keys may start with a closing brace: the opening \Emph{/\Alert{ is outside the unit.
    """Snabbt jobba \Emph{i början}, men \Alert{långsamt} jobba i \Alert{slutet} av listan.""" ->
      """Fast to work \Emph{at the beginning}, but \Alert{slow} to work at \Alert{the end} of the list.""",
    """Smidig \& snabb vid \Emph{rekursiva} algoritmer.""" ->
      """Convenient \& fast for \Emph{recursive} algorithms.""",
    """Föränderlig}: \Emph{snabb indexering \& uppdatering}.""" ->
      """Mutable}: \Emph{fast indexing \& updating}.""",
    """Kan \Emph{ändra storlek} efter allokering.""" ->
      """Can \Emph{change size} after allocation.""",
    """Kan \Alert{ej ändra storlek}; storlek ges vid allokering.""" ->
      """\Alert{Cannot change size}; the size is set at allocation.""",
    """Oföränderlig}:  Kan ej ändra elementreferenserna, men effektiv på att skapa kopia som är (delvis) förändrad \Emph{Vector} eller \Emph{List""" ->
      """Immutable}: cannot change the element references, but efficient at creating a (partially) changed copy: \Emph{Vector} or \Emph{List""",
    """Kan \Alert{ej ändra storlek} efter allokering:""" ->
      """\Alert{Cannot change size} after allocation:""",
    """Array} eller \Emph{ArraySeq}: indexera och uppdatera varsomhelst""" ->
      """Array} or \Emph{ArraySeq}: index and update anywhere""",
    """Ofta funkar oföränderlig sekvenssamling utmärkt}, men om man \Alert{efter prestandamätning} upptäcker en flaskhals kan man ändra från \Emph{Vector} till t.ex. \Emph{ArrayBuffer}.""" ->
      """Immutable sequence collections often work well}, but if you discover a bottleneck \Alert{after measuring performance}, you can change from \Emph{Vector} to e.g. \Emph{ArrayBuffer}.""",
    """ArrayBuffer} eller \Alert{ListBuffer""" ->
      """ArrayBuffer} or \Alert{ListBuffer""",
    """Kopiering} av alla element i en sekvens till en \Alert{ny} sekvens""" ->
      """Copying} all elements of a sequence into a \Alert{new} sequence""",
    "mer om sortering sen" -> "more on sorting later",
    "mer om registrering snart" -> "more on counting soon",
    "mer om Ordering sen" -> "more on Ordering later",

    // ── lect-w07-varargs: "Sequence collection as argument to repeated parameters" ──
    "Om du \\emph{redan har} en sekvenssamling så kan du applicera den på en funktion\n" +
    "som har repeterade parametrar med hjälp av en asterisk" ->
      ("If you \\emph{already have} a sequence collection, you can pass it to a function\n" +
       "that has repeated parameters by using an asterisk"),
    """Den ska skrivas direkt \Alert{efter} den sekvenssamling, som du vill att kompilatorn ska tolka som en sekvens av argument, så här:""" ->
      """It is written directly \Alert{after} the sequence collection that you want the compiler to treat as a sequence of arguments, like this:""",

    // ── lect-w08-generics: "Generic functions and classes" and "Example: Generic function" ──
    """En \emph{icke-generisk} datastruktur har inga obundna typparametrar; alla typer är \Emph{konkreta} (alltså specifika).""" ->
      """A \emph{non-generic} data structure has no unbound type parameters; all types are \Emph{concrete} (that is, specific).""",
    """Bindingen av typargument till typparametrar sker vid \Alert{kompileringstid}.""" ->
      """Type arguments are bound to type parameters at \Alert{compile time}.""",
    """En typparameter är \Emph{fri} om den \Alert{inte} fått något värde, annars \Emph{bunden}.""" ->
      """A type parameter is \Emph{free} if it has \Alert{not} been given a value, otherwise it is \Emph{bound}.""",
    """Skuggning kan förekomma}: Om \code{replaced} i \code{Cell} hade använt namnet A på sin typparameter hade den \Emph{skuggat} klassens typparameter, därav nytt namn \code{B} -- vore förvirrande att använda samma namn på olika typparametrar (jämför  namnöverskuggning vid \Emph{lokala} namn i nästlade block).""" ->
      """Shadowing can occur}: If \code{replaced} in \code{Cell} had used the name A for its type parameter, it would have \Emph{shadowed} the class's type parameter, hence the new name \code{B} -- it would be confusing to use the same name for different type parameters (compare name shadowing of \Emph{local} names in nested blocks).""",
    """Om ingen typparameter deklareras inom hakparenteser efter funktionens namn så vet inte kompilatorn vad \code{T} är för en typ.""" ->
      """If no type parameter is declared within square brackets after the function name, the compiler does not know what type \code{T} is.""",
    // the class Cell's comments; "vid anv." abbreviates "vid användning" (when used)
    "A är här fri men måste bindas vid användning" -> "A is free here but must be bound when used",
    "A är bunden vid användning av Cell" -> "A is bound when Cell is used",
    "A är även här bunden vid anv." -> "A is also bound here when used",

    // ── w08-matrices-exercise and its goals ──
    """Implementera \code{isYatzy} från uppgift \ref{matrices:task:yatzy}\ref{matrices:subtask:isyatzyforall} igen, men nu med ett imperativt angreppssätt som använder en \code{while}-sats i stället för funktionella \code{forall}. Ta hjälp av en variabel \code{i} som håller reda på index och en variabel \code{foundDiff} som håller reda på om ett avvikande värde upptäcks.""" ->
      """Implement \code{isYatzy} from task \ref{matrices:task:yatzy}\ref{matrices:subtask:isyatzyforall} again, but now with an imperative approach that uses a \code{while} statement instead of the functional \code{forall}. Use a variable \code{i} that keeps track of the index and a variable \code{foundDiff} that keeps track of whether a deviating value has been found.""",
    // ScalaSpec bodies are translated as PROSE units: comment + the next code line. The model
    // dropped the two-space indentation of `def apply`, which put it outside the class.
    "/** Ger ett par med antal rader och kolumner. */\n" +
    "  val dim: (Int, Int) = ???" ->
      ("/** Returns a pair with the number of rows and columns. */\n" +
       "  val dim: (Int, Int) = ???"),
    "/** Ger elementet på plats (row, col). */\n" +
    "  def apply(row: Int, col: Int): T = ???" ->
      ("/** Returns the element at position (row, col). */\n" +
       "  def apply(row: Int, col: Int): T = ???"),
    """Kunna iterera över elementen i en matris med nästlade \code{for}-satser och \code{for}-\code{yield}-uttryck, samt nästlad applicering av \code{map} respektive \code{foreach}.""" ->
      """Be able to iterate over the elements of a matrix with nested \code{for} statements and \code{for}-\code{yield} expressions, as well as nested application of \code{map} and \code{foreach}.""",

    // ── w08-matrices-lab ──
    """Gör övning {\tt \ExeWeekEIGHT} i kapitel \ref{chapter:W08}, speciellt uppgift \ref{exe:matrices:labprep}.""" ->
      """Do exercise {\tt \ExeWeekEIGHT} in chapter \ref{chapter:W08}, especially task \ref{exe:matrices:labprep}.""",
    // the suggested cell colours (w08-matrices-lab.tex:85-87). "snart levande" has no å/ä/ö, so only
    // this key reaches it; "rödklämd av trängsel" was cached as "crowded red with anger".
    "snart levande" -> "soon alive",
    "rödklämd av trängsel" -> "overcrowded red cell",

    // ── chapter 10 (w10), lines the Swedish gauge missed or the model garbled ─────────────────────
    // Code comments with no å/ä/ö (or whose cache row is missing). Code.translate reaches them through
    // `alsoTranslate`: in the slide/exercise Code envs, and in the mirrored example programs
    // compendium/examples/workspace/w07-inherit/src/vego2.scala..vego4.scala, personExample2/3.scala.
    "x ges en implementation" -> "x is given an implementation",                 // lect-w10-extends:653
    "x ges en annan implementation" -> "x is given another implementation",      // lect-w10-extends:654
    "fungerar!" -> "works!",                                                     // lect-w10-extends:1172
    "fungerar" -> "works",                                                       // w10-inheritance-exercise:81
    "abstrakt" -> "abstract",                                                    // vego2/vego3 member comments
    "konkret" -> "concrete",
    // vego3.scala:21, a commented-out line whose point is the misspelt member name (skalningmetod for
    // skalningsmetod); the English keeps a misspelling of the renamed member `peelingMethod`, and the
    // literal as the code above renders it ("Skållas." -> "Blanched.").
    "override val skalningmetod = \"Skållas.\" //kompilatorn hittar stavfelet!"
      -> "override val peelingMetod = \"Blanched.\" //the compiler finds the spelling error!",
    "override val skalfaktor = 0.95" -> "override val peelFactor = 0.95",         // vego4.scala:19
    "ger KOMPILERINGSFEL: \"cannot override final member\""                       // vego4.scala:20
      -> "gives a COMPILE ERROR: \"cannot override final member\"",
    "Lunds universitet" -> "Lund University",       // personExample2/3.scala:16, a string literal
    "case klass Dim beskriver en 2-dimensionell ytas storlek"                     // w10-inheritance-exercise:323
      -> "case class Dim describes the size of a 2-dimensional surface",
    "Tryck Tab" -> "Press Tab",                                                  // w10-inheritance-exercise:1521
    // lect-w10-override:61, left Swedish
    """Om M2 är \code{protected} måste även M1 vara det (man får vidga men inte begränsa synligheten)."""
      -> ("""If M2 is \code{protected}, M1 must be too (you may widen the visibility but not restrict it)."""),
    // lect-w10-override:79, "if you not write override"; the REPL is inside the unit
    """En abstrakt \code{var}-medlem får bytas ut mot en \code{var} om du \Alert{inte} skriver \code{override}:""" + "\n" + """\begin{REPLsmall}""" + "\n" + """scala> trait AbstractVar { var x: Int }""" + "\n" + """scala> trait Sub extends AbstractVar { override var x = 43 }""" + "\n" + """-- Error:""" + "\n" + """1 |trait Sub extends AbstractVar { override var x = 43 }""" + "\n" + """  |                                             ^""" + "\n" + """  |             error overriding variable x in trait AbstractVar of type Int;""" + "\n" + """  |               variable x of type Int cannot override a mutable variable""" + "\n" + """scala> trait Sub extends AbstractVar { var x = 43 }   // funkar utan override""" + "\n" + """// defined trait Sub""" + "\n" + """\end{REPLsmall}""" + "\n" + """\end{itemize}""" + "\n" + """Undvik abstrakta \code{var}-medlemmar -- oftast bättre med abstrakt \code{def}."""
      -> ("""An abstract \code{var} member can be replaced with a \code{var} if you do \Alert{not} write \code{override}:""" + "\n" + """\begin{REPLsmall}""" + "\n" + """scala> trait AbstractVar { var x: Int }""" + "\n" + """scala> trait Sub extends AbstractVar { override var x = 43 }""" + "\n" + """-- Error:""" + "\n" + """1 |trait Sub extends AbstractVar { override var x = 43 }""" + "\n" + """  |                                             ^""" + "\n" + """  |             error overriding variable x in trait AbstractVar of type Int;""" + "\n" + """  |               variable x of type Int cannot override a mutable variable""" + "\n" + """scala> trait Sub extends AbstractVar { var x = 43 }   // works without override""" + "\n" + """// defined trait Sub""" + "\n" + """\end{REPLsmall}""" + "\n" + """\end{itemize}""" + "\n" + """Avoid abstract \code{var} members -- an abstract \code{def} is usually better."""),
    // lect-w10-override:97, same shape as :79
    """En abstrakt \code{def}-medlem får bytas ut mot en \code{var} om du \Alert{inte} skriver \code{override}:""" + "\n" + """\begin{REPLsmall}""" + "\n" + """scala> trait Super { def x: Int }""" + "\n" + """scala> trait Sub extends Super { override var x = 43 }""" + "\n" + """-- Error:""" + "\n" + """1 |trait Sub extends Super { override var x = 43 }""" + "\n" + """  |                                       ^""" + "\n" + """  |                                       setter x_= overrides nothing""" + "\n" + """""" + "\n" + """scala> trait Sub extends Super { var x = 43 }   // funkar om ej override""" + "\n" + """\end{REPLsmall}""" + "\n" + """Den abstrakta \code{def}-medlemmen blir då implementerad av en konkret getter."""
      -> ("""An abstract \code{def} member can be replaced with a \code{var} if you do \Alert{not} write \code{override}:""" + "\n" + """\begin{REPLsmall}""" + "\n" + """scala> trait Super { def x: Int }""" + "\n" + """scala> trait Sub extends Super { override var x = 43 }""" + "\n" + """-- Error:""" + "\n" + """1 |trait Sub extends Super { override var x = 43 }""" + "\n" + """  |                                       ^""" + "\n" + """  |                                       setter x_= overrides nothing""" + "\n" + """""" + "\n" + """scala> trait Sub extends Super { var x = 43 }   // works without override""" + "\n" + """\end{REPLsmall}""" + "\n" + """The abstract \code{def} member is then implemented by a concrete getter."""),
    // lect-w10-extends:332, left Swedish ("Typerna Tomato och Cucumber är subtypes typen"); the renamer turns the \code names English afterwards
    """Typerna \code{Tomat} och \code{Gurka} är \Emph{subtyper} typen \code{Grönsak}."""
      -> ("""The types \code{Tomat} and \code{Gurka} are \Emph{subtypes} of the type \code{Grönsak}."""),
    // lect-w10-extends:917, half translated ("so must subtypen ge argument")
    """Om supertypen har parametrar så \Alert{måste} subtypen ge argument efter \code{extends}."""
      -> ("""If the supertype has parameters, the subtype \Alert{must} give arguments after \code{extends}."""),
    // lect-w10-extends:1174, the link text stayed Swedish ("It often goes precis lika bra med en trait")
    """Det går ofta \href{https://youtu.be/aFmIS5qeetA?t=221}{precis lika bra med en trait}.%""" + "\n" + """\label{slideW07:traitorclass}%""" + "\n" + """\begin{multicols}{2}""" + "\n" + """\noindent Använd en \Emph{trait} om..."""
      -> ("""It often works \href{https://youtu.be/aFmIS5qeetA?t=221}{just as well with a trait}.%""" + "\n" + """\label{slideW07:traitorclass}%""" + "\n" + """\begin{multicols}{2}""" + "\n" + """\noindent Use a \Emph{trait} if..."""),
    // w10-inheritance-lab:254, left Swedish
    """Filen \code{pairs.scala} ska enligt laborationsförberedelser i övningsuppgift   \ref{exe:inheritance:labprep-pair} på sidan \pageref{exe:inheritance:labprep-pair} innehålla""" + "\n" + """\code{Pair[T]}, \code{Dim}, \code{Pos}, \code{Dir}, \code{North}, \code{South}, \code{East}, \code{West}. Se workspace här:"""
      -> ("""According to the lab preparations in exercise task \ref{exe:inheritance:labprep-pair} on page \pageref{exe:inheritance:labprep-pair}, the file \code{pairs.scala} should contain""" + "\n" + """\code{Pair[T]}, \code{Dim}, \code{Pos}, \code{Dir}, \code{North}, \code{South}, \code{East}, \code{West}. See the workspace here:"""),
    // w10-inheritance-exercise:1543, footnote linked the Swedish Wikipedia
    """Gör så att metoden \code{reduce} i klassen \code{AbstractRational} använder algoritmen Greatest Common Divisor (GCD)\footnote{\url{https://sv.wikipedia.org/wiki/St\%C3\%B6rsta\_gemensamma\_delare}} så som beskrivs här:"""
      -> ("""Make the method \code{reduce} in the class \code{AbstractRational} use the Greatest Common Divisor (GCD) algorithm\footnote{\url{https://en.wikipedia.org/wiki/Greatest\_common\_divisor}} as described here:"""),

    // ── w10-inheritance-exercise: clean prose around Swedish domain-term \code{} (Grönsak/Gurka kept) ──
    """Om en samling innehåller objekt av flera olika typer försöker kompilatorn härleda den mest specifika typen som objekten har gemensamt. Vad blir det för typ på värdet \code{grönsaker} ovan?""" ->
      """If a collection contains objects of several different types, the compiler tries to infer the most specific type the objects have in common. What type does the value \code{grönsaker} above get?""",
    // Re-keyed 2026-12-10 to the current clean form: the source now clamps the three class names, so
    // the old key matched nothing (an orphan) and the page fell back to a cache row that printed
    // "Tomatoinherits" -- the clamp's `\fi \textbf` swallowed the space, in Swedish too. Re-keyed
    // 2026-12-19 after the source fix `\fi{} \textbf`.
    """Du ska nu göra så att du kan komma åt vikten på alla grönsaker genom att ge gurkor och tomater en gemensam bastyp som de olika konkreta grönsakstyperna utvidgar med nyckelordet \code{extends}. Det heter att subtyperna \ifswedish\code{Gurka}\else\code{Cucumber}\fi{} och \ifswedish\code{Tomat}\else\code{Tomato}\fi{} \textbf{ärver} egenskaperna hos supertypen \ifswedish\code{Grönsak}\else\code{Vegetable}\fi.""" ->
      """You will now make it possible to access the weight of all vegetables by giving cucumbers and tomatoes a common base type that the different concrete vegetable types extend with the keyword \code{extends}. We say that the subtypes \code{Cucumber} and \code{Tomato} \textbf{inherit} the properties of the supertype \code{Vegetable}.""",
    """Skapa en bastyp \code{Grönsak} med ett abstrakt attribut \code{vikt}. Låt sedan de konkreta grönsakerna ärva bastypen:""" ->
      """Create a base type \code{Grönsak} with an abstract attribute \code{vikt}. Then let the concrete vegetables inherit the base type:""",
    """Vad blir det nu för typ på variabeln \code{grönsaker} ovan?""" ->
      """What type does the variable \code{grönsaker} above now get?""",
    """Går det nu att summera vikterna i \code{grönsaker} med uttrycket nedan?""" ->
      """Is it now possible to sum the weights in \code{grönsaker} with the expression below?""",
    """Traiten \code{Grönsak} har en abstrakt medlem \code{vikt}. Den sägs vara abstrakt eftersom den saknar implementation -- medlemmen har bara ett namn och en typ men inget värde.""" ->
      """The trait \code{Grönsak} has an abstract member \code{vikt}. It is said to be abstract because it lacks an implementation -- the member has only a name and a type but no value.""",
    """Du kan instansiera den abstrakta traiten \code{Grönsak} om du fyller i det som ''fattas'', nämligen ett värde på \code{vikt}. Man kan fylla på det som fattas i genom att ''hänga på'' ett block efter typens namn vid instansiering.""" ->
      """You can instantiate the abstract trait \code{Grönsak} if you fill in what is ''missing'', namely a value for \code{vikt}. You can fill in what is missing by ''attaching'' a block after the type's name at instantiation.""",
    """Vad får \code{anonymGrönsak} nedan för typ och strängrepresenation?""" ->
      """What type and string representation does \code{anonymGrönsak} below get?""",

    // ── lect-w02-codestruct: clean slide prose ──
    """Exempel på \Emph{färdiga samlingar} i Scalas standardbibliotek där elementen är organiserade  internt på \Alert{olika} vis så att samlingen får olika egenskaper som passar \Alert{olika användningsområden}:""" ->
      """Examples of \Emph{ready-made collections} in Scala's standard library where the elements are organised internally in \Alert{different} ways so that the collection gets different properties suited to \Alert{different use cases}:""",
    """speciella klasser som samlar data i element av \Alert{samma} typ""" ->
      """special classes that collect data in elements of the \Alert{same} type""",
    """har ofta \emph{många} färdiga \Emph{bra-att-ha-metoder}, \\ se snabbreferensen""" ->
      """often have \emph{many} ready-made \Emph{handy methods}, \\ see the quick reference""",
    """Med en \code{Range(start, slut)} kan du skapa ett \Emph{intervall}: \\ från och med \code{start} till (men inte med)""" ->
      """With a \code{Range(start, slut)} you can create an \Emph{interval}: \\ from \code{start} up to (but not including)""",
    """Paket kan vara \Emph{nästlade}: ofta finns paket i paket i paket.""" ->
      """Packages can be \Emph{nested}: there are often packages within packages within packages.""",
    """Mål: skapa \Emph{eget} program med \Emph{många små funktioner} och träna på de \Emph{begrepp} vi använt hittills.""" ->
      """Goal: create your \Emph{own} program with \Emph{many small functions} and practise the \Emph{concepts} we have used so far.""",
    // Re-keyed 2026-12-14: the old key was the whole line, but the splitter breaks the unit at the
    // `\\`, so it never matched (one of the counted orphans) and the slide printed "samarbetskontrakt
    // to the handler". The first half, "Om ni inte redan gjort det:", is translated by the cache.
    """Visa \href{https://github.com/bjornregnell/lth-eda016-2015/tree/master/assignments}{samarbetskontrakt} för handledare på resurstid.""" ->
      """Show the \href{https://github.com/bjornregnell/lth-eda016-2015/tree/master/assignments}{collaboration contract} to a teaching assistant at a help session.""",

    // ── lect-w10-override: clean slide prose (Färg/Röd/Svart/namn/ålder are example identifiers) ──
    // ⚠ RE-POINTED: the bullet at lect-w10-override:56 gained a trailing exception clause (de811d35,
    // "rules got stricter in Scala 3"), which moved the closing `)` and stranded the old key ending
    // `överskuggar något.)`. The unit now ENDS at `något.` because what follows is \Alert{Undantag:},
    // a masked span that splits the unit — so the key is SHORTER than the bullet, and the new clause
    // is separate units that translate on their own. Key from unit-probe block 36, `clean:` line.
    """Om en medlem i en supertyp är abstrakt \emph{behöver} man inte använda nyckelordet \code{override} i subtypen. (Men det är bra att göra det ändå så att kompilatorn hjälper dig att kolla att du verkligen överskuggar något.""" ->
      """If a member of a supertype is abstract you \emph{do not need} to use the keyword \code{override} in the subtype. (But it is good to do so anyway, so the compiler helps you check that you really are overriding something.""",
    """Om en medlem i en supertyp är konkret \emph{måste} man använda nyckelordet \code{override} i subtypen, annars ges kompileringsfel.""" ->
      """If a member of a supertype is concrete you \emph{must} use the keyword \code{override} in the subtype, otherwise you get a compile error.""",
    // ⚠ RE-POINTED: the bullet at lect-w10-override:69 was rewritten (the `-- inte ens en konkret
    // \code{var}` tail became a parenthetical `(t.ex. en konkret \code{var})` after the subject), which
    // stranded the old key. Key from unit-probe block 48, `clean:` line.
    """En konkret medlem (t.ex. en konkret \code{var}) får \Alert{inte} bytas ut mot en \code{var}:""" ->
      """A concrete member (e.g. a concrete \code{var}) may \Alert{not} be replaced by a \code{var}:""",
    """En produkt-typ är en ''och''-typ (ä.k. record, struct), exempel: \\ \code|case class Person(namn: String, ålder: Int)| \\består av attributen namn \Alert{OCH} ålder.""" ->
      """A product type is an ''and''-type (a.k.a. record, struct), example: \\ \code|case class Person(namn: String, ålder: Int)| \\consists of the attributes namn \Alert{AND} ålder.""",
    """Exempel: \code|enum Färg { case Röd, Svart}| \\Färg kan vara antingen Röd \Emph{ELLER} Svart.""" ->
      """Example: \code|enum Färg { case Röd, Svart}| \\Färg can be either Röd \Emph{OR} Svart.""",

    // ── lect-wjava-body: clean Scala-vs-Java slide prose ──
    """Samlingarna i Scalas standardbibliotek, speciellt de \Emph{oföränderliga} samlingarna \code{Vector}, \code{Map}, \code{Set}, \code{List}, etc.""" ->
      """The collections in Scala's standard library, especially the \Emph{immutable} collections \code{Vector}, \code{Map}, \code{Set}, \code{List}, etc.""",
    """Man \Alert{måste} skriva \code{return}.""" -> """You \Alert{must} write \code{return}.""",
    """Man \Alert{måste} ha semikolon efter varje sats.""" -> """You \Alert{must} have a semicolon after every statement.""",
    """Man kan \Alert{inte} deklarera explicita singelobjekt i Java och det finns inget nyckelord \code{object}.""" ->
      """You \Alert{cannot} declare explicit singleton objects in Java, and there is no keyword \code{object}.""",
    """I Java måste man skriva \Alert{tomma parentes-par} efter metodnamnet vid \Alert{anrop av parameterlösa metoder}.""" ->
      """In Java you must write \Alert{empty parenthesis pairs} after the method name when \Alert{calling parameterless methods}.""",
    """Med \code{new java.util.Scanner("hej 42")} kan man även scanna en sträng.""" ->
      // `hi 42`: the REPL below it renders `Scanner("hi 42 42.0   42 end")`.
      """With \code{new java.util.Scanner("hi 42")} you can also scan a string.""",
    """Scanna \code{Int} och \code{Double} med metoderna \code{nextInt} och \code{nextDouble}.\\Se doc:""" ->
      """Scan \code{Int} and \code{Double} with the methods \code{nextInt} and \code{nextDouble}.\\See the doc:""",
    """Fungerar \Alert{inte} rakt av med primitiva typer \code{int}, \code{double}, \code{char}, ... \\ (men det finns sätt komma runt detta, tack vare s.k. wrapper-klasser och autoboxning; mer om detta snart)""" ->
      """Does \Alert{not} work directly with the primitive types \code{int}, \code{double}, \code{char}, ... \\ (but there are ways around this, thanks to so-called wrapper classes and autoboxing; more on this soon)""",
    """Detta går tyvärr \Alert{INTE} i Java:""" -> """Unfortunately this does \Alert{NOT} work in Java:""",
    """Om ett \code{int}-värde förekommer där det behövs ett \code{Integer}-objekt, så lägger kompilatorn \Alert{automatiskt} ut kod som skapar ett \code{Integer}-objekt som packar in värdet.""" ->
      """If an \code{int} value appears where an \code{Integer} object is needed, the compiler \Alert{automatically} emits code that creates an \code{Integer} object wrapping the value.""",
    """metoden \code{ne} testar referens\textbf{o}likhet och \code{r1.ne(r2)} ger \code{true} om \code{r1} och \code{r2} refererar till \Alert{olika} instanser.""" ->
      """the method \code{ne} tests reference \textbf{in}equality and \code{r1.ne(r2)} gives \code{true} if \code{r1} and \code{r2} refer to \Alert{different} instances.""",
    """I Java kan man \Alert{inte} skapa en primitiv array av godtycklig typ enligt generisk typparameter:""" ->
      """In Java you \Alert{cannot} create a primitive array of arbitrary type according to a generic type parameter:""",
    """Ibland ger \code{"hej" == "hej"} förvånande nog värdet \code{true} i Java.""" ->
      """Sometimes \code{"hej" == "hej"} surprisingly gives the value \code{true} in Java.""",

    // ── lect-w01-about: course intro / academic integrity ──
    """Den \Alert{största förnyelsen} av den inledande programmeringskursen sedan vi införde \Emph{Java 1997}.""" ->
      """The \Alert{biggest renewal} of the introductory programming course since we introduced \Emph{Java in 1997}.""",
    """Kursmaterialet är \Emph{öppen källkod} och \Alert{fritt} tillgängligt.""" ->
      """The course material is \Emph{open source} and \Alert{freely} available.""",
    """Scala är \Emph{öppen källkod} + massor av fria kodbibliotek""" ->
      """Scala is \Emph{open source} + lots of free code libraries""",
    """Kompendiet och snabbreferens trycks här i E-huset och säljs av institutionen till \Emph{självkostnadspris}. För efterbeställning se Cavnvas.""" ->
      """The compendium and quick reference are printed here in the E-building and sold by the department at \Emph{cost price}. For back-orders see Canvas.""",
    """Säljs separat, se info i Canvas ''Efterbeställning snabbreferens''.""" ->
      """Sold separately, see info in Canvas ''Back-order quick reference''.""",
    """Ett studiesammanhang med \Alert{höga ambitioner} och \Alert{respektfull gemenskap} gör att \Emph{alla lär sig mer}.""" ->
      """A study environment with \Alert{high ambitions} and a \Alert{respectful community} means that \Emph{everyone learns more}.""",
    """Samarbete gör att man lär sig bättre, men man lär sig \Alert{inte} av att kopiera andras lösningar.""" ->
      """Collaboration helps you learn better, but you do \Alert{not} learn from copying others' solutions.""",
    """Du får \Alert{INTE} lägga ut laborationslösningar öppet på \Emph{\code{github}} eller på annan plats där någon annan kan komma åt dem!""" ->
      """You may \Alert{NOT} post lab solutions openly on \Emph{\code{github}} or anywhere else where someone else can access them!""",
    """Det är \Alert{inte} tillåtet att använda AI för att generera lösningar.""" ->
      """It is \Alert{not} allowed to use AI to generate solutions.""",
    """Det är \Alert{mycket viktigt} att du lär dig \Emph{koda självständigt}.""" ->
      """It is \Alert{very important} that you learn to \Emph{code independently}.""",
    """Fokusera på att \Emph{förstå} vad som händer när du kör din kod.""" ->
      """Focus on \Emph{understanding} what happens when you run your code.""",
    """Skapa en miljö för \Emph{koncentration} och lärande \Emph{på djupet}. Stäng telefon, be kompisar i datorsalen att inte prata för högt, etc.""" ->
      """Create an environment for \Emph{concentration} and \Emph{deep} learning. Turn off your phone, ask friends in the computer lab not to talk too loudly, etc.""",
    """På laborationerna \Emph{sammanför} du veckans koncept till en \Emph{helhet} i ett större program och kollar att du \Alert{kan grunderna} inför kommande veckor.""" ->
      """In the labs you \Emph{bring together} the week's concepts into a \Emph{whole} in a larger program and check that you \Alert{know the basics} for the coming weeks.""",
    """Gör \Emph{övningarna} och \Emph{labbförberedelserna} noga \Alert{innan} själva labben -- detta är ofta helt nödvändigt för att du ska hinna klart.""" ->
      """Do the \Emph{exercises} and \Emph{lab preparations} carefully \Alert{before} the lab itself -- this is often absolutely necessary for you to finish in time.""",

    // ── lect-w05-classes: OOP / classes / constructors ──
    // AT5 (lect-w05-assignments, blockbattle slide): the model kept this whole \Emph/\Alert-dense bullet as a
    // Swedish FALLBACK (uncached → it hit the model on every `--all`, and left Swedish in the EN mirror).
    // Authored EN here so `--all` needs zero model calls and the leak is gone.
    """Labbtider är \Emph{schemalagda som vanligt} under läsvecka 5. Om du mot förmodan hinner redovisa redan denna vecka så ska du \Alert{ändå närvara} och t.ex. jobba med \Emph{extrauppgifter}.""" ->
      """Lab sessions are \Emph{scheduled as usual} during study week 5. If against expectation you manage to present already this week, you must \Alert{still attend} and, for example, work on \Emph{extra assignments}.""",
    """Begreppet \Emph{klass} är en viktig abstraktionsmekanism inom \Emph{objekt-orienterad programmering} (OOP) för att modellera data i en applikationsdomän, t.ex. data om \emph{användare} och deras \emph{favoritmusik} i applikationsdomänen \emph{musikspelare}. Klasser används för att samla funktioner och data.""" ->
      """The concept of a \Emph{class} is an important abstraction mechanism in \Emph{object-oriented programming} (OOP) for modelling data in an application domain, e.g. data about \emph{users} and their \emph{favourite music} in the application domain \emph{music player}. Classes are used to gather functions and data.""",
    """Det går att skapa \Alert{många} objekt ur en och samma klass.""" ->
      """You can create \Alert{many} objects from one and the same class.""",
    """Ett objekt som skapats med klassen \code{Klassnamn} som mall kallas för en \Emph{instans} av klassen \code{Klassnamn}.""" ->
      """An object created with the class \code{Klassnamn} as a template is called an \Emph{instance} of the class \code{Klassnamn}.""",
    """Varje instans har sin \Alert{egen} uppsättning värden på attributen, som tillsammans utgör instansens \Emph{tillstånd}.""" ->
      """Each instance has its \Alert{own} set of values for the attributes, which together make up the instance's \Emph{state}.""",
    """Med en \Emph{klass} kan man skapa \Alert{godtyckligt många} \Emph{instanser av klassen} med hjälp av nyckelordet \code{new} följt av klassens namn:""" ->
      """With a \Emph{class} you can create \Alert{arbitrarily many} \Emph{instances of the class} using the keyword \code{new} followed by the class's name:""",
    """Parametrar som \Emph{inte} föregås av någon modifierare alls (t.ex. \code{val}, \code{var} etc.) blir medlemmar som är bara är synliga i \Alert{denna} instans.""" ->
      """Parameters that are \Emph{not} preceded by any modifier at all (e.g. \code{val}, \code{var} etc.) become members that are visible only in \Alert{this} instance.""",
    """Metoder som har \Emph{alfanumeriska namn}, alltså namn med bokstäver och ev. siffror ger en \Alert{varning} vid operatornotation om de \Alert{inte} är deklarerade med nyckelordet \code{infix}.""" ->
      """Methods that have \Emph{alphanumeric names}, i.e. names with letters and possibly digits, give a \Alert{warning} with operator notation if they are \Alert{not} declared with the keyword \code{infix}.""",
    """Eftersom klientkoden inte ser skillnad på metoder och variabler, kallas detta \Emph{principen om enhetlig access}. (Många andra språk har \Alert{inte} denna möjlighet, tex Java där metoder \emph{måste} ha parenteser.)""" ->
      """Since the client code sees no difference between methods and variables, this is called the \Emph{uniform access principle}. (Many other languages do \Alert{not} have this possibility, e.g. Java where methods \emph{must} have parentheses.)""",
    """Case-klasser är ett smidigt sätt att skapa \Emph{oföränderliga} datastrukturer.""" ->
      """Case classes are a convenient way to create \Emph{immutable} data structures.""",
    """... och \Alert{mer därtill} men mer om det senare...""" -> """... and \Alert{more besides}, but more on that later...""",
    """I Scala \Alert{genererar kompilatorn} en \Emph{primärkonstruktor} åt dig med maskinkod som initialiserar alla attribut baserat på klassparametrarna som du deklarerat.""" ->
      """In Scala the \Alert{compiler generates} a \Emph{primary constructor} for you with machine code that initialises all attributes based on the class parameters you declared.""",
    """I Scala \emph{kan} man också skriva egna s.k. \Emph{hjälpkonstruktorer} , men det är \Alert{ovanligt}, eftersom man har möjligheten med fabriksmetoder i kompanjonsobjekt och default-argument.""" ->
      """In Scala you \emph{can} also write your own so-called \Emph{auxiliary constructors}, but it is \Alert{uncommon}, since you have the option of factory methods in companion objects and default arguments.""",
    """I Scala kan man skapa ett alternativ till primärkonstruktorn, en så kallad \Emph{hjälpkonstruktor}  genom att deklarera en metod med det speciella namnet \code{this}.""" ->
      """In Scala you can create an alternative to the primary constructor, a so-called \Emph{auxiliary constructor}, by declaring a method with the special name \code{this}.""",
    """Hjälpkonstruktorer \Alert{måste} börja med att anropa en \Alert{annan} konstruktor som står \Alert{före} i koden, till exempel primärkonstruktorn.""" ->
      """Auxiliary constructors \Alert{must} begin by calling \Alert{another} constructor that appears \Alert{before} it in the code, for example the primary constructor.""",
    """Man kan åstadkomma \Emph{oföränderliga} datastrukturer där attributreferenserna inte förändras efter allokering om klassen \Alert{inte} erbjuder en \Alert{setter} för privata attribut.""" ->
      """You can achieve \Emph{immutable} data structures where the attribute references don't change after allocation if the class does \Alert{not} offer a \Alert{setter} for private attributes.""",

    // ── lect-w10-extends: inheritance / traits / composition ──
    // :573, wording decided by Björn 2026-12-27 (#993): explain the word in English
    // (the unit opens inside \Alert{, see scratch/unit-probe.scala)
    """Trait} betyder \Emph{egenskap}.""" -> """Trait} means \Emph{characteristic} or \Emph{property}.""",
    """Som alternativ till att klassen X ärver klassen Y kan man i stället använda \Emph{komposition} , som innebär att klassen X \Alert{har ett attribut} som \Emph{refererar} till klassen Y.""" ->
      """As an alternative to class X inheriting class Y, you can instead use \Emph{composition}, which means that class X \Alert{has an attribute} that \Emph{refers} to class Y.""",
    """det \emph{inte} finns en tydlig \Emph{X-är-en-Y}-relation""" -> """there is \emph{no} clear \Emph{X-is-a-Y} relationship""",
    """det \emph{inte} är önskvärt ärva och exponera \emph{alla} Y:s medlemmar via X""" ->
      """it is \emph{not} desirable to inherit and expose \emph{all} of Y's members via X""",
    """Typerna \code{Grönsak} och \code{Tomat} är \Alert{orelaterade}. (\code{AnyRef} saknar \code{vikt})""" ->
      """The types \code{Grönsak} and \code{Tomat} are \Alert{unrelated}. (\code{AnyRef} lacks \code{vikt})""",
    """Typen \textit{\textbf{\texttt{Grönsak}}} är en \Emph{bastyp} i nedan arvshierarki:""" ->
      """The type \textit{\textbf{\texttt{Grönsak}}} is a \Emph{base type} in the inheritance hierarchy below:""",
    """Det specifika värdet på vikten definieras \Alert{inte} i bastypen.""" ->
      """The specific value of the weight is \Alert{not} defined in the base type.""",
    """den \Emph{kan mixas} med flera andra traits så att olika koddelar kan kombineras på flexibla sätt.""" ->
      """it \Emph{can be mixed} with several other traits so that different parts of the code can be combined in flexible ways.""",
    """den \Alert{kan inte} instansieras direkt.""" -> """it \Alert{cannot} be instantiated directly.""",
    """den \Emph{kan} ha \Emph{parametrar}\footnote{I gamla Scala 2 kan traits ej ha parametrar} på samma sätt som klasser.""" ->
      """it \Emph{can} have \Emph{parameters}\footnote{In old Scala 2, traits cannot have parameters} in the same way as classes.""",
    """En \code{trait} kan användas för att skapa en bastyp som kan vara hemvist för gemensamma delar hos subtyper:""" ->
      """A \code{trait} can be used to create a base type that can be home to common parts of subtypes:""",
    """Det \emph{finns} tillfällen när \Alert{kodduplicering} \Emph{faktiskt är att föredra}: \pause t.ex. om man vill att olika delar av koden ska vara \Alert{helt oberoende} av varandra.""" ->
      """There \emph{are} occasions when \Alert{code duplication} \Emph{is actually preferable}: \pause e.g. if you want different parts of the code to be \Alert{completely independent} of each other.""",
    """I flera språk, t.ex. Java, gäller dessa regler (men \Alert{inte} i Scala):""" ->
      """In several languages, e.g. Java, these rules apply (but \Alert{not} in Scala):""",
    """Scala är \Emph{friare}:""" -> """Scala is \Emph{more permissive}:""",
    """I Scala får man ha \Emph{så många} icke-privata klasser/traits/singelobjekt i samma kodfil \Emph{som man vill}.""" ->
      """In Scala you may have \Emph{as many} non-private classes/traits/singleton objects in the same source file \Emph{as you want}.""",
    """Om en kodfil bara innehåller \Emph{en enda} klass/trait/singelobjekt ge filen samma namn som innehållet, t.ex.""" ->
      """If a source file contains only \Emph{a single} class/trait/singleton object, give the file the same name as the content, e.g.""",
    """Med ''statisk typ'' menas den typinformation som finns vid \Alert{kompileringstid}.""" ->
      """By ''static type'' we mean the type information available at \Alert{compile time}.""",
    """Man kan ärva \Alert{flera} traits.""" -> """You can inherit \Alert{several} traits.""",
    """Genom att skapa \Emph{öppna klasser} med nyckelordet \code{open} signalerar du att klassen är tänkt att vara en supertyp vid arv.""" ->
      """By creating \Emph{open classes} with the keyword \code{open}, you signal that the class is intended to be a supertype for inheritance.""",
    """krävs om du vill tysta varning vid \Alert{arv från en annan kodfil}.""" ->
      """is required if you want to silence the warning when \Alert{inheriting from another source file}.""",
    """...du vill korta ned tiden för omkompilering vid ändringar om \emph{mycket stor} kodbas.""" ->
      """...you want to shorten the recompilation time on changes for a \emph{very large} code base.""",

    // ── lect-w04-objects: objects / state / packages / lazy / jar ──
    """En \Alert{metod} är en \Emph{funktion} som finns i ett objekt.""" ->
      """A \Alert{method} is a \Emph{function} that lives in an object.""",
    """Privata medlemmar kan bara refereras \emph{inifrån} objektet.""" ->
      """Private members can only be referenced \emph{from inside} the object.""",
    """Ett objekts \Emph{tillstånd} är den samlade uppsättningen av värden av alla de attribut som finns i objektet.""" ->
      """An object's \Emph{state} is the combined set of values of all the attributes in the object.""",
    """När en variabel tilldelas ett nytt värde sker en \Emph{tillståndsändring}. Ett \Emph{förändringsbart objekt}  har ett \Emph{förändringsbart tillstånd} .""" ->
      """When a variable is assigned a new value, a \Emph{state change} occurs. A \Emph{mutable object} has a \Emph{mutable state}.""",
    """paket kan delas upp i \Emph{flera} kodfiler -- ett objekt måste vara i \Alert{en} kodfil""" ->
      """a package can be split into \Emph{several} source files -- an object must be in \Alert{one} source file""",
    """Med nyckelordet \code{lazy} före \code{val} sker \Alert{fördröjd} (ä.k. ''\Emph{lat}'') evaluering av initialiseringsuttrycket.""" ->
      """With the keyword \code{lazy} before \code{val}, \Alert{delayed} (a.k.a. ''\Emph{lazy}'') evaluation of the initialisation expression occurs.""",
    """Singelobjekt allokeras \Alert{inte} direkt vid deklaration; allokeringen sker först då objektet refereras första gången.""" ->
      """Singleton objects are \Alert{not} allocated immediately at declaration; the allocation happens only when the object is first referenced.""",
    """Notera att det \emph{inte} ska vara något kolon efter \code{extension}-deklarationens första rad.""" ->
      """Note that there should be \emph{no} colon after the first line of the \code{extension} declaration.""",
    """En \Emph{jar}-fil följer ett standardiserat filformat och används för att \Alert{paketera flera filer} i en och samma fil, exempelvis:""" ->
      """A \Emph{jar} file follows a standardised file format and is used to \Alert{package several files} into one and the same file, for example:""",

    // ── w04-objects-exercise: Underjorden/Mullvaden/Masken ──────────────────────────────────────
    // These three WERE kept Swedish in prose, on the rule that an example identifier stays as code.
    // That rule stopped holding when the names were ratified: CodeGlossary now renames the code to
    // `TheUnderground`, `TheMole`, `TheWorm` and `isMoleFood`, so the student reads `object TheMole`
    // and is then told to "Import Underjorden's members so that you see Mullvaden and Masken" --
    // instructions naming things their own file does not contain.
    //
    // Note WHY only some of it broke: a name inside `\code{}` is renamed by renderCodeIds even in an
    // override VALUE, so `\code{ärMullvadsmat}` became `isMoleFood` on its own, while the same name
    // bare in prose did not. That is why one unit of this task reads correctly and its neighbours do
    // not, and it is the rule to keep in mind when writing the values below.
    //
    // Convention here, following the entry that was already right: generic nouns in narrative prose
    // ("the mole", "the worm"), and the exact `\code{}` name wherever the student has to type or
    // recognise the identifier.
    """Skapa ovan kod i filen \code{Underjorden.scala} med en editor och implementera predikatet  \code{ärMullvadsmat} så att det blir sant om mullvadens koordinater är samma som maskens.""" ->
      """Create the code above in the file \code{Underjorden.scala} with an editor and implement the predicate \code{ärMullvadsmat} so that it becomes true if the mole's coordinates are the same as the worm's.""",
    """Testa livet i Underjorden genom att klistra in din modul i REPL. Importera Underjordens medlemmar med asterisk så att du ser Mullvaden och Masken. Flytta med hjälp av tilldelning Maskens y-koordinat så att Masken hamnar på samma plats som Mullvaden. Kontrollera att predikatet \code{ärMullvadsmat} fungerar som tänkt.""" ->
      """Test life in \code{Underjorden} by pasting your module into the REPL. Import the members of \code{Underjorden} with an asterisk so that you see \code{Mullvaden} and \code{Masken}. Using assignment, move the worm's y-coordinate so that it ends up in the same place as the mole. Check that the predicate \code{ärMullvadsmat} works as intended.""",
    """Predikatet \code{ärMullvadsmat} ska vara sant om Masken finns på samma plats som Mullvaden.""" ->
      """The predicate \code{ärMullvadsmat} should be true if \code{Masken} is in the same place as \code{Mullvaden}.""",
    // The rest of the same task. Written with the Swedish names inside `\code{}` on purpose: that is
    // the form renderCodeIds renames, so these values stay correct if the ratified English ever changes.
    """I den tvådimensionella Underjorden bor Mullvaden och Masken."""
      -> """In the two-dimensional underground live the mole and the worm.""",
    """Masken har gömt sig för Mullvaden och befinner sig på en plats långt bort."""
      -> """The worm has hidden from the mole and is in a place far away.""",
    """Masken har även gjort delar av sin position osynlig för omvärlden:"""
      -> """The worm has also made parts of its position invisible to the outside world:""",
    """Importera därefter allt i Mullvaden och sedan allt i Masken och tilldela \code{x} ett nytt värde enligt raderna 1--3 nedan. Vad ger uttrycken på raderna 4--6 nedan för värde? Förklara vad som händer i termer av namnöverskuggning och synlighet?"""
      -> """Then import everything in \code{Mullvaden} and then everything in \code{Masken} and assign \code{x} a new value according to rows 1--3 below. What values do the expressions on rows 4--6 below give? Explain what happens in terms of name shadowing and visibility?""",
    // ⚠ brace-unbalanced BY DESIGN: the unit starts inside \textbf{...}, so the key opens after the
    // macro and carries its closing brace, which the value must supply too.
    """Förklaring:} När importen av Maskens alla synliga medlemmar sker kommer de som ej är privata att överskugga andra medlemmar med samma namn."""
      -> """Explanation:} When all visible members of \code{Masken} are imported, those that are not private will shadow other members with the same name.""",
    """Det är Mullvadens \code{x}-variabel som tilldelas \code{-1} eftersom Maskens \code{x} är privat och ej syns utåt."""
      -> """It is the \code{x} variable of \code{Mullvaden} that is assigned \code{-1}, because the \code{x} of \code{Masken} is private and not visible from outside.""",
    """Underjordens medlemmar blir överskuggade av Maskens \code{y} och Mullvadens \code{x} men man kan komma åt dem genom att använda punktnotation."""
      -> """The members of \code{Underjorden} are shadowed by the \code{y} of \code{Masken} and the \code{x} of \code{Mullvaden}, but you can reach them by using dot notation.""",
    """Nedan används tupler för att representera en 3D-punkt i underjorden med koordinater \code{(x, y, z)} av typen \code{(Int, Int, Double)}, där $z$-koordinaten anger hur djupt ner i underjorden punkten ligger."""
      -> """Below, tuples are used to represent a 3D point in the underground with coordinates \code{(x, y, z)} of type \code{(Int, Int, Double)}, where the $z$-coordinate states how deep down in the underground the point lies.""",
    """Funktionen \code{djup} ska ge $z$-koordinaten för Mullvaden."""
      -> """The function \code{djup} should give the $z$-coordinate of \code{Mullvaden}.""",
    // the blockbattle lab, named from chapter 4: same two-word prose form as PR #1038 uses
    """På veckans laboration ska du implementera ett enkelt spel där användaren kan styra en blockmullvad med tangentbordet."""
      -> """In this week's lab you will implement a simple game where the user can control a block mole with the keyboard.""",

    // ── w04-objects-lab: the program skeleton in 4.3.2 Task 2 ───────────────────────────────────
    // Three defects in one ten-line Code block, all from its code-cache rows:
    //   `blockmullvad` became a SNAIL (translate-code-cache.tsv:588)
    //   `introprog` -- the course's own package -- was split into "introductory prog" (:503), so the
    //     comment pointed at a package that does not exist. NB this is the ONLY place that split is
    //     wrong: "an introductory programming course" in the preface and w09 is ordinary English, so
    //     a term-level rule for it would corrupt those. Hence a unit override, not enforceTerms.
    //   `Ska rita ut underjorden!` became "To print underground!" -- rita is DRAW, not print (:608)
    """Representerar en blockmullvad som kan gräva""" -> """Represents a block mole that can dig""",
    """Har ett introprog.PixelWindow och ritar blockgrafik"""
      -> """Has an introprog.PixelWindow and draws block graphics""",
    """Ska rita ut underjorden!""" -> """Going to draw the underground!""",

    // ── w04-objects-lab prose: the chapter-4 half of the blockbattle naming ─────────────────────
    // Same defect as #1038 and worse. Across this one lab the model rendered `blockmullvad` as block
    // marmot, blockmiller, blockmullvaders, mudslide, block mudwall, block sediment, Mullvad,
    // Mullvads and snail, and `blockmask` as "block mask" -- reading Swedish `mask` (= WORM) as the
    // English word. Nine names for the animal the whole lab is about.
    //
    // NOT fixed by sweeping the cache rows, which was tried and abandoned: a replacement table
    // produced "the block block mole", "since block mole cannot read it" (the Swedish is plural) and
    // "two Lundensisk block mole". Articles and number need deciding per sentence, so these are
    // whole-unit overrides with the English written from the SWEDISH, not patched onto the model's.
    //
    // Wording follows #1038 and BR's own caption: "block mole" / "block worm", two words, and
    // `underjorden` as "the underground" to agree with the ratified `Underjorden -> TheUnderground`.
    //
    // ⚠ Why I9 never reported this file: the mirror is 422 lines to the source's 423, and the check
    // requires equal line counts before it will compare anything. A one-line drift silences it for a
    // whole file.
    """Nu har du skrivit ett program som uppmanar en blockmullvad att fortsätta gräva."""
      -> """Now you have written a program that urges a block mole to keep digging.""",
    """Det programmet är inte så användbart, eftersom mullvadar inte kan läsa."""
      -> """That program is not very useful, since moles cannot read.""",
    // ⚠ brace-unbalanced BY DESIGN: the unit opens inside \emph{...}, so the key carries the closing
    // brace and the value must supply it too.
    """Skapa rektangelprocedur och underjorden.} Du ska nu skriva en procedur med namnet \code{rectangle} som ritar en rektangel med hjälp av proceduren \code{block}. Sen ska du använda \code{rectangle} i \code{Main.drawWorld} för att rita upp mullvadens underjordiska värld."""
      -> """Create a rectangle procedure and the underground.} You will now write a procedure named \code{rectangle} that draws a rectangle using the procedure \code{block}. Then you will use \code{rectangle} in \code{Main.drawWorld} to draw the mole's underground world.""",
    """Mullvaden kan för tillfället gräva sig utanför fönstret."""
      -> """The mole can currently dig its way outside the window.""",
    // 4.3.1 Task 5 (w04-objects-lab.tex:148). Missed by the sweep above: the model rendered
    // `blockmullvadens` as "Block Mullvard's", a capitalized misspelling read as a name.
    // "the mole's" rather than "the block mole's", which would read "block mole's block world".
    """Det är dags att skapa koordinatsystemet i blockmullvadens blockvärld."""
      -> """It's time to create the coordinate system in the mole's block world.""",
    // w04-objects-lab.tex:267. The model wrote "Add a call TO Mole.dig", which tells the student to
    // call dig; the Swedish `i` means the call goes INSIDE dig's loop, between waitForKey and the
    // ifs (:248-254). Also "a bit tunnel" (calque of `en bit tunnel`) and the missing "the".
    """Lägg till ett anrop i \code{Mole.dig} som ritar ut en bit tunnel på position $(x, y)$ efter anropet till \code{BlockWindow.waitForKey} men innan \code{if}-satserna."""
      -> """Add a call in \code{Mole.dig} that draws a piece of tunnel at position $(x, y)$ after the call to \code{BlockWindow.waitForKey} but before the \code{if} statements.""",
    // ── the rest of the lab's mole names, found by a census of the English build (2026-12-09) ──
    // The model had also rendered `blockmullvad`/`mullvaden` as block maul, block robot, the wind,
    // the mullet, the cow, block mule and plain "the block". Keys from unit-probe `clean:`.
    // ⚠ brace-unbalanced BY DESIGN and spans a line break: the unit opens inside the task's \emph{...}.
    "Skapa katalog och kodfil.}\nDu ska, steg för steg, skapa ett program som låter användaren interagera med en levande blockmullvad." ->
      "Create directory and code file.}\nYou will, step by step, create a program that lets the user interact with a living block mole.",
    // `underjorden` as "the underground", per the header of this section; `ritar ut` is just "draws".
    """Lägg följande kod i \code{Main.drawWorld} så att programmet ritar ut underjorden (det vill säga en massa jord där blockmullvaden kan gräva sina tunnlar) och även lite gräs."""
      -> """Put the following code in \code{Main.drawWorld} so that the program draws the underground (that is, a lot of soil where the block mole can dig its tunnels) and also some grass.""",
    """Du ska använda de funktionerna för att styra en blockmullvad."""
      -> """You will use those functions to control a block mole.""",
    """Fyll i alla \code{???} så att \code{'w'} styr mullvaden ett steg uppåt, \code{'a'} ett steg åt vänster, \code{'s'} ett steg nedåt och \code{'d'} ett steg åt höger."""
      -> """Fill in all \code{???} so that \code{'w'} moves the mole one step up, \code{'a'} one step left, \code{'s'} one step down and \code{'d'} one step right.""",
    """Hur ändras mullvadens koordinater när den rör sig uppåt på skärmen?"""
      -> """How do the mole's coordinates change when it moves upwards on the screen?""",
    // Two source lines, one unit.
    "Lägg till en himmelsfärg i objektet \\code{Color} och rita ut himmel ovanför gräset i \\code{Mole.drawWorld}.\nJustera också det du gjorde i föregående uppgift, så att mullvaden håller sig på marken." ->
      "Add a sky color to the object \\code{Color} and draw the sky above the grass in \\code{Mole.drawWorld}.\nAlso adjust what you did in the previous task so that the mole stays on the ground.",
    """Låt mullvaden fortsätta gräva även om man inte trycker ned någon tangent. Tangenttryckning ska ändra riktningen."""
      -> """Let the mole keep digging even if no key is pressed. A key press should change the direction.""",
    """Lägg till en ny metod \code{BlockWindow.delay} som ska göra det möjligt att hindra blockmullvaden från att springa alltför fort:"""
      -> """Add a new method \code{BlockWindow.delay} that makes it possible to keep the block mole from running too fast:""",
    """Fyll i de saknade delarna så att blockmullvaden rör sig ett steg i rätt riktning i varje looprunda."""
      -> """Fill in the missing parts so that the block mole moves one step in the right direction in each loop iteration.""",
    // w05-classes-exercise.tex:300, the lab prep for the two-player block mole game: "their wheeled
    // robot" for `sin mullvad`, and "make sure the case class is clear" for `Gör klart` (= finish).
    """Under laborationen är det smidigt att kunna representera vilka tangenter som motsvarar de olika riktningar som en användare kan styra sin mullvad i. Gör klart case-klassen \code{KeyControl} enligt nedan så att den fungerar enligt efterföljande REPL-tester."""
      -> """During the lab, it is convenient to be able to represent which keys correspond to the different directions in which a user can steer their mole. Finish the case class \code{KeyControl} below so that it works according to the REPL tests that follow.""",
    // slides/body/lect-w05-assignments.tex:21-22 -- rendered "A arcade game" and "Now with TWO block heaters!"
    """Ett arkadspel för TVÅ spelare.""" -> """An arcade game for TWO players.""",
    """Nu med TVÅ blockmullvader!""" -> """Now with TWO block moles!""",
    """Mullvadar är inte så intresserade av livet ovanför jord, men det kan vara trevligt att se hur långt ner mullvaden grävt sig."""
      -> """Moles are not very interested in life above ground, but it can be nice to see how far down the mole has dug.""",
    """Fånga blockmasken.""" -> """Catch the block worm.""",
    """Gör så att texten \code{"WORM CAUGHT!"} skrivs ut i terminalen om blockmullvaden är på samma plats som blockmasken."""
      -> """Make the text \code{"WORM CAUGHT!"} print in the terminal if the block mole is in the same place as the block worm.""",
    """Använd parametern \code{notHere} till att förhindra att blockmasken teleporterar sig till samma plats som blockmullvaden."""
      -> """Use the parameter \code{notHere} to prevent the block worm from teleporting to the same place as the block mole.""",
    """Gör så att blockmullvaden får $1000$ poäng varje gång den fångar blockmasken."""
      -> """Make the block mole get $1000$ points every time it catches the block worm.""",
    """Gör så att spelet varar en bestämd, lagom lång tid, innan \code{Game Over}. Använd \code{System.currentTimeMillis} som ger aktuella antalet millisekunder sedan den förste januari 1970. När spelet är slut ska den totala poängen som blockmullvaden samlat skrivas ut i terminalen."""
      -> """Make the game last a definite, reasonable length of time before \code{Game Over}. Use \code{System.currentTimeMillis}, which gives the current number of milliseconds since the first of January 1970. When the game is over, the total score the block mole has collected should be printed in the terminal.""",
    """Gör så att spelets hastighet ökar (d.v.s. att fördröjningen i spel-loopen minskar) efter en viss tid. I samband med det ska sannolikheten för att blockmasken teleporterar sig öka."""
      -> """Make the game's speed increase (i.e. the delay in the game loop decreases) after a certain time. Along with that, the probability of the block worm teleporting should increase.""",
    """Predikatet  \code{ärRaktUnderUppgången} ska vara sant om $x$- och $y$-koordinaterna sammanfaller med den hemliga uppgången till överjorden.""" ->
      """The predicate \code{ärRaktUnderUppgången} should be true if the $x$ and $y$ coordinates coincide with the secret entrance to the overworld.""",
    """Undersök i REPL vad uttrycket \code{"päronisglass".split('i')} har för värde.""" ->
      // `banana split` rather than the Swedish literal: the English edition translates the dessert,
      // spelled as in the same task's `s2` string, and the solution's REPL block (a source clamp in
      // w04-objects-exercise) splits the same string.
      """Investigate in the REPL what value the expression \code{"banana split".split('i')} has.""",
    // w04-objects-exercise:1050, Task 15, the bare <villkor> stayed Swedish (compendium-todo); the \code spans follow perFileId
    """I många språk finns en konstruktion med följande syntax: \code{do <satser> while <villkor>} där \code{<satser>} görs minst en gång innan sanningsvärdet för <villkor> testas.""" ->
      """Many languages have a construct with the following syntax: \code{do <satser> while <villkor>}, where \code{<satser>} are executed at least once before the truth value of <condition> is tested.""",
    """Vad händer om du trycker \Button{Ok} efter att du valt en grön färg?""" ->
      """What happens if you press \Button{Ok} after choosing a green colour?""",
    """Vad händer om du trycker \Button{Cancel}~?""" -> """What happens if you press \Button{Cancel}~?""",
    """Använda färdigt paket: användardialoger.""" -> """Using a ready-made package: user dialogs.""",
    """Använd funktionen \code{introprog.Dialog.input} för att visa frågan \code{"Vad heter du?"} och ta reda på användarens namn.""" ->
      """Use the function \code{introprog.Dialog.input} to show the question \code{"Vad heter du?"} and find out the user's name.""",

    // ── w03-functions-exercise: clean prose (Swedish \code identifiers öka/görDettaTvåGånger kept) ──
    """Definiera funktionen \code{öka} som har en heltalsparameter \code{x} och vars returvärde är argumentet plus 1. Defaultargument ska vara 1. Ange returtypen explicit.""" ->
      """Define the function \code{öka} which has an integer parameter \code{x} and whose return value is the argument plus 1. The default argument should be 1. Specify the return type explicitly.""",
    """Vad har uttrycket \code{öka(öka(öka(öka())))} för värde?""" ->
      """What value does the expression \code{öka(öka(öka(öka())))} have?""",
    """Det finns ett \emph{ännu} kortare sätt att skriva en anonym funktion \emph{om} typen kan härledas \emph{och} den bara använder sin parameter \emph{en enda gång}; då går funktionslitteraler att skriva med s.k. \emph{platshållarsyntax} som använder understreck, till exempel \code{ _ + 1} och som automatiskt expanderas av kompilatorn till \code{ngtnamn => ngtnamn + 1} (namnet på parametern spelar ingen roll; kompilatorn väljer något eget, internt namn).""" ->
      """There is an \emph{even} shorter way to write an anonymous function \emph{if} the type can be inferred \emph{and} it uses its parameter only \emph{once}; then function literals can be written with so-called \emph{placeholder syntax} that uses an underscore, for example \code{ _ + 1}, which the compiler automatically expands to \code{ngtnamn => ngtnamn + 1} (the parameter's name doesn't matter; the compiler chooses its own internal name).""",
    // w03-functions-exercise:328, Task 7: öka -> increase as in the glossary, and the link goes to en.wikipedia
    """Funktionslitteraler kallas \textit{anonyma funktioner}, eftersom de inte har något namn, till skillnad från t.ex. \code{def öka(i: Int): Int = i + 1}, som ju heter \code{öka}. Ett annat vanligt namn är \textit{lambda-uttryck} efter det datalogiska matematikverktyget \href{https://sv.wikipedia.org/wiki/Lambdakalkyl}{lambdakalkyl}.""" ->
      """Function literals are called \textit{anonymous functions}, because they have no name, unlike e.g. \code{def increase(i: Int): Int = i + 1}, which is named \code{increase}. Another common name is \textit{lambda expression}, after the mathematical tool of computer science \href{https://en.wikipedia.org/wiki/Lambda_calculus}{lambda calculus}.""",
    // w03-functions-exercise:395, Task 9, fel.scala -> error.scala (Hans 2026-12-10); the solution's stack trace follows via perFileId
    """Skriv ett program i filen \texttt{fel.scala} som orsakar ett \emph{körtidsfel} och kör igång det i terminalen med \code{scala run fel.scala}. Studera den stack trace som skrivs ut. Vad innehåller en \code{stack trace}?""" ->
      """Write a program in the file \texttt{error.scala} that causes a \emph{runtime error} and run it in the terminal with \code{scala run error.scala}. Study the stack trace that is printed. What does a \code{stack trace} contain?""",
    """Funktioner som tar funktioner som argument kallas \emph{högre ordningens funktioner}.""" ->
      """Functions that take functions as arguments are called \emph{higher-order functions}.""",
    """Anropa \code{görDettaTvåGånger} med ett block som parameter. Blocket ska innehålla en utskriftssats. Förklara vad som händer.""" ->
      """Call \code{görDettaTvåGånger} with a block as a parameter. The block should contain a print statement. Explain what happens.""",
    """Normalt sker i Scala (och i Java) s.k. \emph{värdeanrop} vid anrop av funktioner, vilket innebär att argumentuttrycket evalueras \emph{före} bindningen till parameternamnet sker.""" ->
      """Normally in Scala (and in Java) so-called \emph{call-by-value} occurs when calling functions, which means that the argument expression is evaluated \emph{before} the binding to the parameter name happens.""",
    """Om vi placerar \code{1/x} \emph{före} det rekursiva anropet, så når vi detta uttryck direkt och det kastas ett undantag p.g.a. division med noll.""" ->
      """If we place \code{1/x} \emph{before} the recursive call, we reach this expression immediately and an exception is thrown due to division by zero.""",

    // ── lect-w09-collections: clean slide prose (sets, maps, StringOps) ──
    """Detta gör att \Alert{alla samlingsmetoder på \texttt{Seq} även funkar på strängar} och även flera andra smidiga strängmetoder erbjuds \Alert{utöver} de som finns i \href{https://www.scala-lang.org/api/current/scala/collection/StringOps.html}{\code{java.lang.String}} genom klassen \href{http://www.scala-lang.org/api/current/scala/collection/immutable/StringOps.html}{\code{StringOps}}.""" ->
      """This means that \Alert{all collection methods on \texttt{Seq} also work on strings}, and several other convenient string methods are offered \Alert{beyond} those in \href{https://www.scala-lang.org/api/current/scala/collection/StringOps.html}{\code{java.lang.String}}, through the class \href{http://www.scala-lang.org/api/current/scala/collection/immutable/StringOps.html}{\code{StringOps}}.""",
    """En mängd är \Alert{inte}  en sekvens: du kan \Alert{inte} utgå från att elementen ligger i någon viss ordning, t.ex. den ordning som de ges vid konstruktion; en mängd har ej längd, men en \Emph{storlek}; metoden \code{size} ger antalet element men metoden \code{length} saknas.""" ->
      """A set is \Alert{not} a sequence: you \Alert{cannot} assume that the elements are in any particular order, e.g. the order they were given at construction; a set has no length, but a \Emph{size}; the method \code{size} gives the number of elements but the method \code{length} is missing.""",
    """Med en \Alert{förändringsbar} mängd kan man stegvis utöka på plats.""" ->
      """With a \Alert{mutable} set you can extend incrementally in place.""",
    """En \Emph{nyckel-värde-tabell}  är en slags generaliserad vektor där man kan ''indexera'' med godtycklig typ.""" ->
      """A \Emph{key-value table} is a kind of generalised vector where you can ''index'' with an arbitrary type.""",
    // Slide title at lect-w09-collections.tex:748, rendered "methods zipWithIndex, groupBy" (lowercase).
    """Metoderna zipWithIndex, groupBy""" -> """The methods zipWithIndex and groupBy""",
    // "Method sliding" -> "The method sliding", like its neighbours 9.1.2 and 9.1.29. The slide title
    // (lect-w09-collections.tex:727, `Metoden \texttt{sliding}`) splits into the bare unit `Metoden`;
    // unit-probe over every .tex under slides/ and compendium/ finds no other unit that is exactly
    // this word. The two \WHAT task titles (and their appendix-L solution headings) are
    // w09-setmap-exercise.tex:390 and w06-patterns-exercise.tex:1050.
    "Metoden" -> "The method",
    """Metoden \code{sliding}.""" -> """The method \code{sliding}.""",
    """Metoden \code{equals}.""" -> """The method \code{equals}.""",
    // lect-w09-serialize.tex:10. The \Alert argument is translated as a unit of its own, so the model
    // capitalized it mid-sentence: "…from a file, and Recreate objects in memory".
    """återskapa objekt""" -> """recreate objects""",
    // Slide "Några användbara metoder på samlingar" (lect-w09-collections.tex:170-196, study guide
    // 9.1.5). Four units were IDENTITY rows in the cache -- the model gave up and the Swedish was
    // stored as the English -- so the English slide kept them in Swedish.
    """ny samling med de första n elementet""" -> """new collection with the first n elements""",
    """ny samling utan de första n elementet""" -> """new collection without the first n elements""",
    // zipWithIndex gives a collection of pairs (`.toMap` makes the Map, as slide 9.1.29 does). The
    // Swedish said "ger en Map" until 2026-12-19; now both are worded like the zip row above it.
    """ny samling med par (x, index för x)""" -> """new collection with pairs (x, index of x)""",
    // lect-w09-serialize.tex:19, the Swedish said "Universal Resource Locator" until 2026-12-19
    """för läsning från URL (Uniform Resource Locator)""" -> """for reading from URL (Uniform Resource Locator)""",
    """Prova fler samlingsmetoder ur snabbreferensen.""" -> """Try more collection methods from the quick reference.""",
    // :195. ⚠ brace-unbalanced BY DESIGN: the unit opens inside \Emph{...} and ends inside \Alert{...}.
    // "Memory rule" -> "Mnemonic", as the other Minnesregel rows in the cache already render it.
    """Minnesregel} för \code{+:} och \code{:+  } \Alert{Colon on the collection side""" ->
      """Mnemonic} for \code{+:} and \code{:+  } \Alert{Colon on the collection side""",
    // `Digga` is slang for "enjoy/dig"; it was rendered "Dive into this:".
    """Digga denna:""" -> """Check this out:""",

    // ── w02-programs-exercise: clean prose ──
    """Hämta given kod via \href{https://github.com/lunduniversity/introprog/tree/master/workspace/}{kursen github-plats}.""" ->
      """Get the given code from \href{https://github.com/lunduniversity/introprog/tree/master/workspace/}{the course's GitHub site}.""",
    """Om du tar bort indenteringen på den sista raden med utskrift-satsen så tolkar kompilatorn detta som att denna ligger \emph{utanför} main-funktionen och du får ett felmeddelande eftersom det inte är tillåtet att ha ensamma satser på toppnivå. (Det går dock bra att ha ensamma satser i ett skript med \code{.sc} i slutet av namnet på kodfilen. )""" ->
      """If you remove the indentation on the last line with the print statement, the compiler interprets this as it being \emph{outside} the main function, and you get an error message because lone statements at the top level are not allowed. (It is, however, fine to have lone statements in a script with \code{.sc} at the end of the source file's name. )""",
    """Bygg vidare på koden nedan och gör ett Sten-Sax-Påse-spel\footnote{\url{https://sv.wikipedia.org/wiki/Sten,_sax,_påse}}. Koden fungerar som den ska, förutom funktionen \code{winner} som fuskar till datorns fördel.""" ->
      """Build on the code below and make a Rock-Paper-Scissors game\footnote{\url{https://en.wikipedia.org/wiki/Rock_paper_scissors}}. The code works as it should, except the function \code{winner} which cheats in the computer's favour.""",

    // ── w01-intro-lab: clean prose (Kojo lab abstractions kvadrat/stapel/rutnät kept as code) ──
    // The next two entries exist because the key-name sweep invalidated their cache rows and the
    // model then damaged both: this one came back as VERBATIM SWEDISH, and the Ctrl+C one below came
    // back as `\commandchar { Ctrl+C }`, padded inside the braces. Neither is a fallback — a model
    // result that happens to be Swedish is cached as a success — so the cache-only gate stayed green
    // at 9 while the English mirror got worse. Only the rising `swedish-left` figure caught it.
    """Skriv \code{less r} och tryck på \commandchar{Tab}. Datorn fyller i tecken i filnamnet så länge de är unika (nu står det \code{less report} på kommando\-raden). Det finns mer än en fil vars namn börjar med \file{report}. Tryck på \commandchar{Tab} en gång till (ibland behövs det två extra tryckningar) så får du en lista över dessa filer.""" ->
      """Write \code{less r} and press \commandchar{Tab}. The computer fills in characters in the filename as long as they are unique (now it says \code{less report} on the command\- line). There is more than one file whose name starts with \file{report}. Press the \commandchar{Tab} key once more (sometimes it takes two extra presses) to get a list of these files.""",
    """Skriv \commandchar{Ctrl+C} i kommandofönstret för att avbryta \code{xeyes}-programmet.""" ->
      """Type \commandchar{Ctrl+C} in the command prompt to interrupt the \code{xeyes} program.""",
    """Skriv \code{_f} och tryck på \commandchar{Tab} igen; datorn fyller i till det unika filnamnet \file{report\_final.txt}. Tryck på \commandchar{Enter} för att titta på filen.""" ->
      """Type \code{_f} and press \commandchar{Tab} again; the computer fills in the unique file name \file{report\_final.txt}. Press \commandchar{Enter} to look at the file.""",
    """Man kan tillfälligt avbryta exekveringen av ett program med \commandchar{Ctrl+Z}. Skriv \code{xeyes} och sedan \commandchar{Ctrl+Z}. Notera att programmet nu inte är aktivt (ögonen följer inte musmarkören). Med kommandot \code{fg} (foreground) återupptar man exekveringen igen.""" ->
      """You can temporarily pause the execution of a program with \commandchar{Ctrl+Z}. Type \code{xeyes} and then \commandchar{Ctrl+Z}. Note that the program is now not active (the eyes don't follow the mouse cursor). With the command \code{fg} (foreground) you resume execution again.""",
    """Definiera en egen procedur som heter \code{kvadrat} med hjälp av nyckelordet \code{def} som vid anrop ritar en kvadrat med hjälp av en \code{for}-loop.""" ->
      """Define your own procedure named \code{kvadrat} using the keyword \code{def} which, when called, draws a square using a \code{for} loop.""",
    """Studera hur anrop av proceduren \code{kvadrat} påverkar exekveringssekvensen av dina satser genom att göra lämpliga utskrifter så att du kan se när olika delar av koden exekveras.""" ->
      """Study how calling the procedure \code{kvadrat} affects the execution sequence of your statements by making suitable printouts so that you can see when different parts of the code are executed.""",
    """Rita samma bild med 10 staplade kvadrater (se bild \ref{fig:kojo-lab:column} på sidan \pageref{fig:kojo-lab:column}), men nu \emph{utan} att använda abstraktionen \code{kvadrat} -- använd i stället en nästlad repetition (alltså en upprepning inuti en upprepning). Vilket av de två sätten (med och utan abstraktionen \code{kvadrat}) är lättast att läsa?""" ->
      """Draw the same picture with 10 stacked squares (see figure \ref{fig:kojo-lab:column} on page \pageref{fig:kojo-lab:column}), but now \emph{without} using the abstraction \code{kvadrat} -- use instead a nested repetition (i.e. a repetition inside a repetition). Which of the two ways (with and without the abstraction \code{kvadrat}) is easiest to read?""",
    """Generalisera din abstraktion \code{kvadrat} genom att ge den en parameter \code{sida: Double} som anger kvadratens storlek.""" ->
      """Generalise your abstraction \code{kvadrat} by giving it a parameter \code{sida: Double} that specifies the square's size.""",
    """Skapa en abstraktion \code{def stapel = ???} som använder din abstraktion \code{kvadrat}.""" ->
      """Create an abstraction \code{def stapel() = ???} that uses your abstraction \code{kvadrat}.""",
    """Generalisera dina abstraktioner \code{kvadrat} och \code{stapel} så att man kan påverka storleken på kvadraterna som ritas ut.""" ->
      """Generalise your abstractions \code{kvadrat} and \code{stapel} so that you can affect the size of the squares that are drawn.""",
    """Skapa en abstraktion \code{rutnät} med lämpliga parametrar som gör att man kan rita rutnät med olika stora kvadrater och olika många kvadrater i både x- och y-led.""" ->
      """Create an abstraction \code{rutnät} with suitable parameters that lets you draw grids with squares of different sizes and different numbers of squares in both the x and y directions.""",
    """Generalisera dina abstraktioner \code{kvadrat} och \code{stapel} så att man kan påverka fyllfärgen och pennfärgen för kvadraterna som ritas ut.""" ->
      """Generalise your abstractions \code{kvadrat} and \code{stapel} so that you can affect the fill colour and pen colour of the squares that are drawn.""",
    """Skriv \code{räknaSnabbt} terminalen för att köra huvudprogrammet.""" ->
      """Type \code{räknaSnabbt} in the terminal to run the main program.""",

    // ── w09-setmap-lab: the nano hat-notation sentence ──
    // Kept pinned rather than left to the model. The key-name sweep changed this unit's Swedish,
    // so its cache row died and an unpinned unit would have been re-translated from scratch; a
    // fresh attempt can come back worse than a reviewed one, so the safe move is to pin it.
    // \commandchar names a key CAP: Tab, Enter, Ctrl+<LETTER>. Both sides use the same spelling
    // now, so nothing here forces a translation of the key name any more.
    """Där används tecknet \texttt{\^{}} (den lilla \enquote{hatten} vid sidan om \commandchar{Enter}) för att betyda Ctrl-knappen.""" ->
      """There, the symbol \texttt{\^{}} (the small \enquote{hat} next to \commandchar{Enter}) is used to mean the Ctrl button.""",
    // ── lect-w01-dod-os: the first dod lecture ──
    // :99, printed "Tell me (dead)": dod is the course part's abbreviation, not död; "Tell me" is
    // parallel with the next line's "Tell Björn (prog)", as the two "Meddela" lines are in Swedish
    "Meddela mig (dod)" -> "Tell me (dod)",
    // :187, printed "Elbow measurement or handspan": handuppräckning = a show of hands
    "Mentimeter eller handuppräckning" -> "Mentimeter or a show of hands",
    // :306, printed "Top-level directory (checkpoint)": `..` is the parent directory, punktpunkt = dotdot
    "Överordnad katalog (punktpunkt)" -> "Parent directory (dotdot)",
    // ── w02-programs-lab-dod: the c3pu machine-code lab ──
    // :81-82, printed "Notation in the documentation" / "In the tutorial": handledningen = these lab instructions
    "Notation i handledningen" -> "Notation in these instructions",
    "I handledningen behöver vi ibland kunna referera till register och minnesplatser." ->
      "In these instructions, we sometimes need to refer to registers and memory locations.",
    // :82, stayed Swedish (the cache row is an identity row)
    """Registerna i \CPUprogname{} har index 0--7, men refereras typiskt till med sina namn:""" ->
      """The registers in \CPUprogname{} have indices 0--7, but are typically referred to by their names:""",
    // ── w09-setmap-lab-dod: the rest of the Git/SSH lab (the nano entry above is in the same file) ──
    // `Retur` is the Swedish key name; the English edition says Enter.
    """Om du råkat öppna texteditorn \code{vim} (t.ex. genom att göra en git commit utan att ha ställt in en annan editor) kan du stänga den genom att skriva \code{:q} (kolon följt av \code{q}) och sedan trycka \code{Retur}. Om du redan provat annat kan du ha kommit in i något av Vims olika lägen.""" ->
      """If you have accidentally opened the text editor \code{vim} (e.g. by doing a git commit without having set another editor), you can close it by typing \code{:q} (colon followed by \code{q}) and then pressing \code{Enter}. If you have already tried other things, you may have entered one of Vim's various modes.""",
    // two trailing spaces in the key are in the source (line ends after "t.ex." and after the path)
    "Varning}: Om du väljer att döpa filen till något annat än default-namnet, så måste du inkludera sökvägen i namnet, för att den ska hamna på rätt plats, t.ex. \n" +
    "\\code{~/.ssh/min-nyckel}. \n" +
    "Om du inte använder default-namnet måste du också konfigurera git att använda rätt nyckel." ->
      ("Warning}: If you choose to name the file something other than the default name, you must include the path in the name so that it ends up in the right place, e.g. \n" +
       "\\code{~/.ssh/my-key}. \n" +
       "If you do not use the default name, you must also configure git to use the right key."),
    """Följande guide beskriver de sista stegen under rubriken \enquote{Adding a new SSH key to your account}:""" ->
      """The following guide describes the final steps under the heading \enquote{Adding a new SSH key to your account}:""",
    """En av de stora vinsterna med att använda Git är att det underlättar mycket när flera personer arbetar tillsammans på samma projekt, eller om en och samma person vill arbeta med olika saker på projektet parallellt -- på en och samma eller flera datorer. Om man samarbetar med en annan person behöver man ge den personen rättighet att arbeta med projektet på GitHub. För att bjuda in en annan person till projektet så klicka på ''Settings'' på projektets webbsida och välj därefter ''Manage access'' i menyn till vänster. Här har du möjlighet att bjuda in en annan GitHub-användare till projektet. Klicka dig dit för att se hur sidan ser ut.""" ->
      """One of the big advantages of using Git is that it makes things much easier when several people work together on the same project, or when one person wants to work on different parts of the project in parallel -- on one or several computers. If you collaborate with another person, you need to give that person permission to work on the project on GitHub. To invite another person to the project, click ''Settings'' on the project's web page and then choose ''Manage access'' in the menu on the left. There you can invite another GitHub user to the project. Click your way there to see what the page looks like.""",
    """Starta editorn i terminalen genom att skriva:""" ->
      """Start the editor in the terminal by typing:""",
    // The splitter ends a unit at the abbreviation "eng.", so this sentence is two units with
    // `\emph{` between them. Together they read "... downloaded and \emph{merged} with the ones we
    // have made locally." -- the "(eng. merge)" gloss says nothing in English, so it is dropped.
    """De senaste ändringarna från GitHub-repositoriet laddas nu ner och sammanfogas (eng.""" ->
      """The latest changes from the GitHub repository are now downloaded and""",
    """merge}) med de vi gjort lokalt.""" ->
      """merged} with the ones we have made locally.""",
    """Ta gärna hjälp av en \enquote{cheat sheet}.""" ->
      """Feel free to use a \enquote{cheat sheet}.""",

    // ── lect-w09-collections: iterators, mutable collections, sets, maps ──
    // Keys may start with a closing brace: the opening \Emph{ is outside the unit.
    """Normalt} behöver man \Alert{inte} använda \code{iterator}: det finns oftast färdiga metoder som gör det man vill, till exempel \code{foreach}, \code{map}, \code{sum}, \code{min} etc.""" ->
      """Normally} you do \Alert{not} need to use \code{iterator}: there are usually ready-made methods that do what you want, for example \code{foreach}, \code{map}, \code{sum}, \code{min} etc.""",
    """filtrerar genom att ta bort i befintlig samling""" ->
      """filters by removing elements from the existing collection""",
    """Skapa}:""" -> """Create}:""",
    """Läsa}: avgöra medlemskap""" -> """Read}: determine membership""",
    """Kallas även \href{https://sv.wikipedia.org/wiki/Hashtabell}{\Emph{hashtabell}} , \Emph{lexikon}  eller \Emph{mapp}  (det blir lätt sammanblandning med metoden \code{map}).""" ->
      """Also called \href{https://en.wikipedia.org/wiki/Hash_table}{\Emph{hash table}}, \Emph{dictionary} or \Emph{map} (easily confused with the method \code{map}).""",
    // Code comment at lect-w09-collections.tex:809, printed "parameter unpacking": keep the Scala 3
    // feature name the Swedish uses (the slide links dotty's parameter-untupling page).
    """samma som ovan men utnyttjar "parameter untupling":""" ->
      """the same as above but uses "parameter untupling":""",

    // ── lect-w09-dod-git: version control with Git ──
    // The slide's `block` titles are not units; they are clamped in the .tex instead.
    """Ger full kontroll över historik, branchning, och sammanslagning av ändringar (\emph{merging}).""" ->
      """Gives full control over history, branching, and \emph{merging} of changes.""",
    // `def` is a typo for `det` in the Swedish. The unit runs into the next item's "Testa:".
    "Klona def officiella Git repot: \\code{git clone git@github.com:git/git.git}}\n" +
    "    \\ti{Testa:" ->
      ("Clone the official Git repo: \\code{git clone git@github.com:git/git.git}}\n" +
       "    \\ti{Try:"),
    """Staging Area}: En \enquote{kopia} av workspace där du förbereder ändringar inför nästa sparning.""" ->
      """Staging Area}: A \enquote{copy} of the workspace where you prepare changes for the next save.""",
    """En \emph{commit} är en \enquote{ögonblicksbild} (\emph{snapshot}) av projektet vid ett specifikt tillfälle.""" ->
      """A \emph{commit} is a \emph{snapshot} of the project at a specific point in time.""",

    // ── w09-setmap-exercise and w09-setmap-lab ──
    // w09-setmap-lab, wrong in the cache: "Inför" read as "before", and the isLetter condition was reversed
    """Testa noga så att din \code{FreqMapBuilder} fungerar korrekt.""" ->
      """Test thoroughly to make sure that your \code{FreqMapBuilder} works correctly.""",
    """byta ut alla tecken i \code{source} för vilka \code{isLetter} är falskt mot""" ->
      """replace all characters in \code{source} for which \code{isLetter} is false with""",
    "Näst vanligast?" -> "Second most common?",
    // the lab's words are all lowercase, so "He" and "She" (in the cache) would not be found
    """Vilka ord brukar följa efter \emph{han} respektive \emph{hon} i Stevensons ''Skattkammarön''?""" ->
      """What words usually follow \emph{he} and \emph{she} in Stevenson's ``Treasure Island''?""",
    """Vilka ord brukar följa efter \emph{he} respektive \emph{she} i Austens ''Pride and Prejudice''?""" ->
      """What words usually follow \emph{he} and \emph{she} in Austen's ``Pride and Prejudice''?""",
    // inferno.txt is the Swedish original, so "he" and "she" cannot be looked up in it
    """Vilka ord brukar följa efter \emph{han} respektive \emph{hon} i Strindbergs ''Inferno''?""" ->
      """What words usually follow \emph{han} (he) and \emph{hon} (she) in Strindberg's ``Inferno'', which is in Swedish?""",
    """Inför värdet \code{lazy val wordFreq2}. Den ska ge samma resultat som \code{wordFreq} men men implementeras med hjälp av \code{groupBy} och \code{map} i stället för \code{FreqMapBuilder}.""" ->
      """Introduce the value \code{lazy val wordFreq2}. It should give the same result as \code{wordFreq} but be implemented using \code{groupBy} and \code{map} instead of \code{FreqMapBuilder}.""",
    """Inför värdet \code{lazy val followsFreq2}. Den ska ge samma resultat som \code{followsFreq} men implementeras med hjälp av \code{groupBy} och \code{map} i stället för \code{FreqMapBuilder}.
Denna uppgift är ganska knepig.""" ->
      """Introduce the value \code{lazy val followsFreq2}. It should give the same result as \code{followsFreq} but be implemented using \code{groupBy} and \code{map} instead of \code{FreqMapBuilder}.
This task is quite tricky.""",
    """Inför en typparameter \code{A} inom hakparenteser efter klassnamnet och använd sedan \code{A} i stället för \code{String} i alla metoder.""" ->
      """Introduce a type parameter \code{A} in square brackets after the class name, and then use \code{A} instead of \code{String} in all methods.""",
    """I Scala heter nyckelvärdetabeller \code{Map} med stort M och är praktiska att använda i många olika sammanhang.""" ->
      """In Scala, key-value tables are called \code{Map}, with a capital M, and they are practical to use in many different contexts.""",
    """Det går med metoder på formen \code{toXXX} lätt att omvandla mellan en \code{Map} och en sekvens av par av typen \code{XXX[(Nyckeltyp, Värdetyp)]}.""" ->
      """With methods of the form \code{toXXX} it is easy to convert between a \code{Map} and a sequence of pairs of type \code{XXX[(KeyType, ValueType)]}.""",
    // no å/ä/ö, so only this key reaches the comment (w09-setmap-exercise.tex:134)
    "operatornotation med ->" -> "operator notation with ->",
    // comment in lect-w09-collections.tex:426, follows `mängd` -> `numbers` in CodeGlossary
    "samma som mängd(-1) eller mängd.apply(-1)" -> "the same as numbers(-1) or numbers.apply(-1)",
    """Hämta och läs given kod via \href{https://github.com/lunduniversity/introprog/tree/master/workspace/w09_words}{kursen github-plats}.""" ->
      """Fetch and read the given code via \href{https://github.com/lunduniversity/introprog/tree/master/workspace/w09_words}{the course's GitHub site}.""",

    // ── w10-inheritance-lab: snake-game group lab ──
    // :31-33, the game's introduction. The Swedish calls the snake `mask` (worm) here, but `orm`
    // (snake) everywhere else in the lab, and the class is `Snake`; the English had rendered `mask`
    // as "robot", "mask" and "masked pit", and garbled the one-player sentence into "the player's head
    // apple approaches the machine's main apple". English uses "snake" throughout (pending BR, #993).
    // The footnote keeps the Swedish nickname, which is its point, and the model's stray ". " is gone.
    """Spelet \emph{Snake}\footnote{Även kallat ''masken''. \url{https://sv.wikipedia.org/wiki/Snake}} blev mäkta populärt i Sverige redan på 1980-talet, ofta spelat på den legendariska datorn ABC80. Spelet finns i flera varianter, både för en spelare och som duell mellan två spelare.""" ->
      """The game \emph{Snake}\footnote{In Swedish also called ''masken'' (the worm). \url{https://sv.wikipedia.org/wiki/Snake}} became hugely popular in Sweden as early as the 1980s, often played on the legendary ABC80 computer. The game exists in several variants, both for one player and as a duel between two players.""",
    """Varje spelare styr en mask med huvud och svans som hela tiden rör sig framåt.""" ->
      """Each player controls a snake with a head and a tail that keeps moving forward.""",
    """Det gäller att undvika att köra in i en masksvans och att samla poäng t.ex. genom att äta äpple.""" ->
      """You have to avoid running into a snake's tail and collect points, for example by eating apples.""",
    """I varianten för en spelare närmar sig maskens huvud äpplet och lyckas kanske äta det om spelaren styr rätt.""" ->
      """In the one-player variant, the snake's head approaches the apple and may manage to eat it if the player steers correctly.""",
    """I varianten för två spelare vinner grön mask eftersom den blåa masken råkade köra in i den gröna maskens svans.""" ->
      """In the two-player variant, the green snake wins because the blue snake happened to run into the green snake's tail.""",
    // :61 "In the player variant" dropped the "one" that names the variant.
    """I varianten med en spelare finns en orm och minst ett äpple (och ev. även bananer och monster). Varje gång användarens orm lyckas äta en frukt får användaren poäng.""" ->
      """In the one-player variant there is one snake and at least one apple (and possibly also bananas and monsters). Each time the user's snake manages to eat a fruit, the user scores points.""",
    // :63 "play two and two". The unit starts after the \textbf{} requirement name, so key and value
    // both carry its leading ". ".
    """. Det ska gå att spela två och två.""" ->
      """. It should be possible for two players to play against each other.""",
    // :285 SelfTailCrash. The Swedish emphasizes `får` (= MAY): an unimplemented requirement means
    // driving through your own tail is allowed. The English emphasized "one" instead, and dropped the
    // ". " after the requirement name.
    """. Om en spelare kör in i sin egen orms svans så är spelet förlorat. (Om detta krav ej implementeras så \emph{får} man köra igenom sin egen svans utan att något händer.)""" ->
      """. If a player runs into their own snake's tail, the game is lost. (If this requirement is not implemented, you \emph{may} drive through your own tail without anything happening.)""",
    """Gör övning {\tt \ExeWeekNINE} i kapitel \ref{exe:W10}, speciellt uppgift \ref{exe:inheritance:labprep-pair}.""" ->
      """Do exercise {\tt \ExeWeekNINE} in chapter \ref{exe:W10}, especially task \ref{exe:inheritance:labprep-pair}.""",
    """Ett monster består av fem rosa block i kryssform.""" ->
      """A monster consists of five pink blocks in a cross shape.""",
    """Ett monster föds på en slumpvis position och rör sig i en riktning som bestäms vid monstrets födelse.""" ->
      """A monster is born at a random position and moves in a direction determined at the monster's birth.""",
    """Ett monster blir uppätet och dör om ormens huvud nuddar ett monsterblock.""" ->
      """A monster gets eaten and dies if the snake's head touches a monster block.""",
    """När ormen ätit ett visst antal äpplen, eller om ormen blivit uppäten av ett monster, är spelet slut och poängen visas.""" ->
      """When the snake has eaten a certain number of apples, or if the snake has been eaten by a monster, the game is over and the score is shown.""",
    """Varje person i gruppen ska implementera \emph{minst ett} (gärna flera) av kraven nedan.""" ->
      """Each person in the group should implement \emph{at least one} (preferably several) of the requirements below.""",

    // ── w12-extra-exercise: concurrency / threads / atomicity (Swedish \code identifiers kept) ──
    """Observera att om samlingen inte är sorterad är resultatet ''odefinierat'', d.v.s. något returneras men det är \emph{inte} att lita på; man måste alltså först sortera samlingen eller vara helt säker på att den är sorterad.""" ->
      """Note that if the collection is not sorted, the result is ''undefined'', i.e. something is returned but it is \emph{not} to be relied on; so you must first sort the collection or be completely sure that it is sorted.""",
    """Om man anropar \code{run} direkt blir det \emph{inte} jämlöpande exekvering.""" ->
      """If you call \code{run} directly, you do \emph{not} get concurrent execution.""",
    """Alltså kommer det skrivas ut \code{zzz snark hej!} i de flesta fall, men det är inte garanterat.""" ->
      // `hello!`, not `hej!`: the task's code is `println("hej!")`, which the string-literal cache
      // (translate-code-cache.tsv) renders `"hello!"`, so the answer has to name what the code prints.
      """So \code{zzz snark hello!} will be printed in most cases, but it is not guaranteed.""",
    """I \code{slösaSpara} hämtas saldot, ändras och placeras tillbaka i minnet -  fördröjs -  upprepas.""" ->
      """In \code{slösaSpara} the balance is fetched, changed and placed back in memory -  delayed -  repeated.""",
    """En operation som inte kan avbrytas kallas \textbf{atomär} . Studera dokumentationen för \code{AtomicInteger}\footnote{\href{https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/atomic/AtomicInteger.html}{docs.oracle.com/javase/8/docs/api/java/util/concurrent/atomic/AtomicInteger.html}} och prova nedan kod.""" ->
      """An operation that cannot be interrupted is called \textbf{atomic} . Study the documentation for \code{AtomicInteger}\footnote{\href{https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/atomic/AtomicInteger.html}{docs.oracle.com/javase/8/docs/api/java/util/concurrent/atomic/AtomicInteger.html}} and try the code below.""",
    """I \code{slösaSpara} pausas tråden i en millisekund så \code{vargen}-tråden kan hinna ta ut pengar innan \code{farmor}-sätter hinner sätta in pengar igen och saldot blir negativt.""" ->
      """In \code{slösaSpara} the thread is paused for a millisecond so the \code{vargen} thread can withdraw money before the \code{farmor} depositor can deposit money again and the balance becomes negative.""",
    """Akka erbjuder automatisk  multitrådning med s.k. trådpooler och möjliggör avancerad parallellprogrammering på en hög  abstraktionsnivå, där man själv slipper skapa instanser av klassen \code{Thread}. I stället kan man helt enkelt placera sin kod inramad med \code|Future{ "körs parallellt" }| efter att man importerat det som behövs.""" ->
      """Akka offers automatic multithreading with so-called thread pools and enables advanced parallel programming at a high abstraction level, where you don't have to create instances of the class \code{Thread} yourself. Instead you can simply place your code wrapped in \code|Future{ "runs in parallel" }| after importing what is needed.""",

    // ── w06-patterns-exercise: remaining clean prose (Färg/Gurka kept as code) ──
    // 6.2.1 Task 4. The sentence clamps EIGHT card terms and leaves the ninth bare, so the English
    // read "the outer object Kortlek" above a block declaring `object Deck`. Done here and NOT by
    // clamping `\textbf{Kortlek}` in the source: this sentence is its own 130-character unit, so
    // editing it kills its cache key, and the first attempt did exactly that -- the whole sentence
    // came back Swedish, which is worse than the one Swedish word it set out to fix.
    // `Deck` is not coined: `:284` already reads \ifswedish\code{Kortlek}\else\code{Deck}\fi.
    """Passa även på att skriva en \code{import}-sats för det yttre objektet \textbf{Kortlek}, så medlemmarna av objektet kan nås enkelt.""" ->
      """Also make sure to write an \code{import} statement for the outer object \textbf{Deck}, so that the members of the object can be accessed easily.""",
    // 6.2.1 Task 6's solution, in two units. The guard letter is the whole point of the task and it
    // is wrong in English: the demo matches on `startsWith`, and the English value is `cucumber`,
    // so the sentence must say $c$. The `\else` branch of the binding is corrected with it.
    // An override rather than a clamp for the same reason as above -- these are live units with
    // cache rows, and changing the Swedish text in place would strand them.
    """har dock en gard att strängen måste börja med $g$ vilket gör så endast \ifswedish\code{val g = "gurka"}\else\code{val g = "cucumber"}\fi{} matchar med denna.""" ->
      """has however a guard that the string must start with $c$ which makes only \ifswedish\code{val g = "gurka"}\else\code{val c = "cucumber"}\fi{} match it.""",
    """plockas dock upp av \code{vadsomhelst} som är utan gard.""" ->
      """is however picked up by \code{anything}, which has no guard.""",
    // 6.2.1 Task 8's SOLUTION, which quotes the literal this branch renames. The code now prints
    // `missing`, and this sentence still said `saknas` -- a desync introduced by that rename.
    // Missed on the first pass because the solution is typeset in APPENDIX L, hundreds of pages
    // from the task, so grepping the module's own mirror for prose mentions found nothing. Search
    // the whole pdf, not the module, when checking whether a literal is named in prose.
    // "is executed" is restored while here: the build's English dropped the Swedish `utförs` and
    // left the sentence without a main verb.
    // w06-en: the prose named ejMening while the code says notTheMeaning.
    """appliceras ännu en gång på \code{ejMening} men denna gång inkluderas metoden \code{orElse}. Om ett värde inte existerar hos en \code{Option}, alltså är av typen \code{None}, så utförs koden i \code{orElse}-metoden som i detta fall skriver ut \textit{saknas} för värdet som saknas.""" ->
      """is applied once more to \code{notTheMeaning}, but this time includes the method \code{orElse}. If a value does not exist for an \code{Option}, that is, it is of type \code{None}, then the code in the \code{orElse} method is executed, which in this case prints \textit{missing} for the missing value.""",
    // 6.2.1 Task 13's footnote, and the sentence it hangs off. One give-up row (identity, sv == en)
    // covers both, which is why this unit stayed Swedish while the two sentences before it, in a
    // different unit, translated fine.
    // The key ends mid-construct -- it carries the trailing `%` line-continuation and the OPENING
    // `\footnote{` with no closing brace, because the \href inside the footnote is masked and the
    // splitter cuts there. The value has to carry both verbatim or the footnote loses its brace.
    // The cache row is left in place: the override wins over it, and deleting a row whose unit I
    // have not re-keyed is what pushed the fallback count up earlier today.
    """I Scala får man ett objekts hash-kod med metoden \code{##}.%
\footnote{Om du är nyfiken på hash-koder, läs mer här:""" ->
      """In Scala, an object's hash code is obtained with the method \code{##}.%
\footnote{If you are curious about hash codes, read more here:""",
    // 6.2.1 Task 2's TASK text names the branch too: "replace the case branch for \code{'g'}
    // matching". In English the branch is `case 'c'`, so the instruction pointed at a branch the
    // reader's program does not have.
    // The whole 561-character unit has to be the key, because the splitter swallows the clamp and
    // both Code blocks into it -- so the value carries them verbatim. It is the build's own output
    // with one character changed; the two Code blocks are byte-identical to what it already emits.
    // Not reachable any other way: `\code{'g'}` is inline code, but a scoped `g` rename would also
    // hit `val g = Cucumber(100, true)` and `g match` in unrelated demos in this same file.
    """Utgå från koden i uppgift \ref{task:vegomatch}\ref{subtask:vegomatch} och byt ut case-grenen för \code{'g'}-matchning till nedan variant med en gard med nyckelordet \code{if} (notera att det inte behövs parenteser runt villkoret):
\ifswedish
\begin{Code}
    case 'g' if math.random() > 0.5 => "gurka är gott ibland..."
\end{Code}
\else
\begin{Code}
    case 'c' if math.random() > 0.5 => "cucumber is tasty sometimes..."
\end{Code}
\fi
Kompilera om och kör programmet upprepade gånger med olika indata tills alla grenar i \code{match}-uttrycket har exekverats.""" ->
      """Starting from the code in task \ref{task:vegomatch} \ref{subtask:vegomatch}, replace the case branch for \code{'c'} matching with the following variant with a guard using the keyword \code{if} (note that parentheses are not needed around the condition):
\ifswedish
\begin{Code}
    case 'g' if math.random() > 0.5 => "gurka är gott ibland..."
\end{Code}
\else
\begin{Code}
    case 'c' if math.random() > 0.5 => "cucumber is tasty sometimes..."
\end{Code}
\fi
Compile and run the program repeatedly with different input until all branches in the \code{match} expression have been executed.""",
    // 6.2.1 Task 2's solution names the branch it is talking about. The branch is `case 'c'` in
    // English -- the guard letter is the first letter of the vegetable -- so the prose has to say
    // so too. An override, not a clamp: the sentence is a live unit with a cache row, and editing
    // it in place would strand that row and bring the whole sentence back in Swedish.
    """Garden som införts vid \code{case 'g'} slumpar fram ett tal mellan 0 och 1 och om talet inte är större än $0.5$ så blir det ingen matchning med \code{case 'g'} och programmet testar vidare tills default-caset.""" ->
      """The guard introduced at \code{case 'c'} generates a random number between 0 and 1, and if the number is not greater than $0.5$, there is no match with \code{case 'c'} and the program continues to test further until the default case.""",
    // 6.2.1 Task 10. The string the bomb demo returns when nothing blows up is `tyst`, and the
    // solution text names it four times. THREE of those four kept the Swedish word while the
    // fourth already said "silent" -- so the page contradicted itself as well as the code.
    // The literal is handled in perFileCodeStr; these are the prose mentions, which sit in
    // \textit{} and are therefore out of every code mechanism's reach.
    // Each value is the build's own English with the one word changed, so nothing else moves.
    """skapas som har lika stor chans att returnera strängen \textit{tyst} såsom anropa \code{def pang}.""" ->
      """is created to have an equal chance of returning the string \textit{silent} as calling \code{def bang}.""",
    """Metoden \code{getOrElse} anropas på den \code{Success} som finns i \code{goodOpt}. Eftersom detta är en \code{Success} med en normal sträng sparad i sig returneras denna sträng, \textit{tyst}.""" ->
      """The method \code{getOrElse} is called on the \code{Success} that exists in \code{goodOpt}. Since this is a \code{Success} with a normal string saved in it, this string is returned, \textit{silent}.""",
    """Metoden \code{toOption} appliceras på alla \code{Success} och \code{Failure} i \code{xs}. De med ett exception, alltså \code{Failure}, blir en \code{None} medan de med värden i \code{Success} ger en \code{Some} med strängen \textit{tyst} i sig.""" ->
      """The method \code{toOption} is applied to all \code{Success} and \code{Failure} in \code{xs}. Those with an exception, that is \code{Failure}, become a \code{None} while those with values in \code{Success} give a \code{Some} containing the string \textit{silent}.""",
    // 6.2.1 Task 3's opening paragraph, which reached the reader entirely in Swedish. Not a cache
    // miss: the cache holds TWO rows for it, 317 and 345 masked characters, and BOTH store the
    // Swedish as its own English -- give-up rows, which every gate reads as a success.
    // The key is the unit-probe `clean:` line, 388 characters, NOT retyped from the .tex: the
    // splitter cuts after "Vad skrivs ut nedan?" and before "Varför?", so the unit ends
    // mid-paragraph, and the interior line break carries a trailing space that is part of the key.
    // Written with explicit \n so that space stays visible and survives editing.
    // The `\ifswedish\code{rutten}\else\code{rotten}\fi{}` is copied through rather than resolved:
    // an override value is used verbatim, and leaving the clamp intact keeps this entry correct if
    // it is ever applied to the Swedish side.
    "Scalas \\code{match}-uttryck är extra kraftfulla om de används tillsammans med \\code{case}-klasser: då kan attribut extraheras automatiskt och bindas till lokala variabler direkt i case-grenen som nedan exempel visar (notera att \\code{v} och \\ifswedish\\code{rutten}\\else\\code{rotten}\\fi{} inte behöver deklareras explicit). Detta kallas för \\textbf{mönstermatchning}. \n" +
    "Vad skrivs ut nedan?" ->
      ("Scala's \\code{match} expressions are especially powerful when used with \\code{case} classes: " +
       "attributes can then be extracted automatically and bound to local variables directly in the " +
       "case branch, as the example below shows (note that \\code{v} and " +
       "\\ifswedish\\code{rutten}\\else\\code{rotten}\\fi{} do not need to be declared explicitly). " +
       "This is called \\textbf{pattern matching}. \nWhat is printed below?"),
    """Skapa med hjälp av en editor igen en funktion \ifswedish\code{def parafärg(f: Färg): Färg}\else\code{def sameColourSuit(f: Suit): Suit}\fi, nästintill likadan som den som vi skapade i deluppgift \ref{task:match-sealedtrait}\ref{subtask:match-sealedtrait-function}. Funktionen ska återigen utnyttja match-uttryck för att returnera paralellfärgen till argumentet som ges.""" ->
      """Using an editor again, create a function \code{def sameColourSuit(f: Suit): Suit}, almost identical to the one we created in subtask \ref{task:match-sealedtrait}\ref{subtask:match-sealedtrait-function}. The function should again use a match expression to return the same-colour suit of the given argument.""",
    """Tredje grenen matchar \code{Vector("på", "dej")} där första värdet binds inte till någon variabel eftersom understreck finns på motsvarande plats, medan andra värdet binds till \code{b}.""" ->
      """The third branch matches \code{Vector("to", "you")} where the first value is not bound to any variable because an underscore is in the corresponding place, while the second value is bound to \code{b}.""",

    // ── w01-intro-exercise: remaining clean prose ──
    // `hi`, not `hej`: the code above it is `println(println("hej"))`, whose literal the global
    // codeStr renders `"hi"`, so the answer has to name what the code prints.
    """Skriver först ut hej med det innersta anropet och sen \code{()} med det yttre anropet""" ->
      """First prints hi with the innermost call and then \code{()} with the outer call""",
    """Om du \emph{verkligen} vill ha sådana operatorer är det \emph{mycket} lämpligt att också erbjuda varianter i klartext:""" ->
      """If you \emph{really} want such operators, it is \emph{very} appropriate to also offer plain-text variants:""",

    // ── HEADINGS: wrong English found by reviewing all 778 sv->en heading pairs (2026-08-22) ──
    // These became worth fixing when muntabot started DISPLAYING this exact text: introprog is now
    // the single source of the English heading labels, so a bad heading here is a bad label there.
    // Every key below was verified to occur verbatim in a Swedish .tex source before being added --
    // an Overrides entry whose key never matches fails SILENTLY, doing nothing at all.
    // Straight mistranslations (the English says something the Swedish does not):
    "Valfria uppgifter"                     -> "Optional tasks",           // valfri = optional, NOT random
    "Algoritmexempel: N-FAKULTET"           -> "Algorithm example: N-FACTORIAL", // fakultet = factorial
    "Citationstecken (1/2)"                 -> "Quotation marks (1/2)",    // NOT punctuation
    "Citationstecken (2/2)"                 -> "Quotation marks (2/2)",
    "Typjoker: gränslösa typer" -> "Type wildcard: unbounded types", // joker = wildcard
    // re-keyed 2026-10-27 (#1005): the w11 chapter was retitled in the plan update, so the old key
    // ("Varians och kontextparametrar") matched nothing and the heading shipped in Swedish.
    "Fördjupning: Varians, kontextparametrar, info om valfri tenta" ->
      "Deep dive: Variance, context parameters, info about the optional exam", // varians = variance
    "Kompilera om det som ändrats vid varje sparning" -> "Recompile what has changed at each save", // sparning = save
    "Ändra på plats i förändringsbar samling" -> "Modify in place in a mutable collection", // på plats = in place
    "Java-exempel: Klassen JPerson"         -> "Java example: The class JPerson", // said "Scala example"
    "Hur hittas felorsaken?"                -> "How is the cause of the error found?",
    "Om ArrayList i Java"                   -> "About ArrayList in Java",  // Om = about, not if
    "Om din avslutande projektuppgift"      -> "About your final project assignment",
    "MUNTLIGT PROV"                         -> "ORAL EXAM",                // said "PRACTICAL TEST"
    "Kontrollstrukturer: alternativ och repetition" -> "Control structures: alternatives and repetition",
    "Medlemmar som bara behövs i en enda upplaga" -> "Members that are needed in only a single copy",
    "Vad rymmer sköldpaddan i Kojo i sitt tillstånd?" -> "What does the turtle in Kojo hold in its state?",
    "Anpassa Git"                           -> "Configure Git",            // anpassa = configure
    "Grundläggande byggfunktioner i Scala CLI" -> "Basic build features in Scala CLI",
    // for-uttryck is an EXPRESSION, and the course deliberately contrasts it with for-sats:
    "Nästlade for-uttryck"                  -> "Nested for-expressions",
    "Använda for-uttryck för filtrering med hjälp av gard" -> "Using for-expressions for filtering with a guard",
    // consistency with the rest of the book:
    "En final medlem kan ej överskuggas"    -> "A final member cannot be overridden",
    "Valbara krav -- välj minst ett"        -> "Optional requirements -- choose at least one",
    "Valbara krav -- varje person ska välja minst ett" -> "Optional requirements -- each person must choose at least one",
    "Insättningssortering på plats -- implementation" -> "In-place insertion sorting -- implementation",
    "Båda samtidigt!? -- push"              -> "Both at the same time!? -- push",
    "Vad är matchning?"                     -> "What is matching?",
    "Typunioner med eller-operator"         -> "Union types with or-operator",
    // information the English silently dropped:
    "Lata variabler med fördröjd initialisering" -> "Lazy variables with delayed initialization",
    "Ett minimalt fristående program i Scala" -> "A minimal standalone program in Scala",
    "Klassdiagram med UML (Unified Modeling Language)" -> "Class diagram with UML (Unified Modeling Language)",
    "Några viktiga operationer på ArrayList<E>" -> "Some important operations on ArrayList<E>", // keep Java syntax
    // Same review, but these keys KEEP their LaTeX: the unit is the heading source, and the
    // bookmark title I first read them from had already stripped the markup, so the plain-text
    // versions matched nothing and would have failed silently.
    // ⚠ A heading containing a code span is split into units AT the span: the unit is the text
    // BEFORE it, with no trailing brace. Confirmed in translate-cache.tsv, not guessed -- the
    // full-heading forms were tried first and matched nothing, silently.
    "Förseglade typer med"                            -> "Sealed types with",   // was "Predefined"; förseglad = sealed
    "Framkalla värde med"                             -> "Summon a value with", // was "Predefine"
    """Egentyp + anonym klass för att ''injektera'' beroenden"""
      -> """Self type + anonymous class for ''injecting'' dependencies""", // egentyp = self type
    """Stegade funktioner, ''Curry-funktioner''"""    -> """Curried functions""", // was "Stepped functions"; the source glosses \Eng{curried functions}
    """Exempel på \textbf{funktionell nedbrytning"""  -> """Examples of \textbf{functional decomposition""", // no closing brace: unit ends there
    // the Swedish glosses the English term in parentheses; English does not need to gloss itself
    """Grenar (\emph{Branches})"""                    -> """Branches""",
    """Varför grenar (\emph{branches})?"""            -> """Why branches?""",

    // ── Swedish source typos fixed by BR in 6500795a: the KEY changed, so the reviewed English
    // went with it. Correcting Swedish silently orphans its cache row and the unit falls back to
    // Swedish -- measured here as fallbacks 9 -> 14, which the cache-only gate caught. English
    // below is the text that was already reviewed under the OLD key, recovered from the cache,
    // so this restores the previous output exactly rather than re-translating anything.
    "Api-design med Scala"                  -> "API Design with Scala",
    "Distribuerad versionshantering"        -> "Distributed version control",
    "Köra program + kodbibliotek med Scala CLI" -> "Run programs + libraries with Scala CLI",
    "Attribut i kompanjonsobjekt används för sådant som är gemensamt för alla instanser"
      -> "Attributes in the companion object are used for what is shared among all instances",
    // this one's MEANING changed too (…användningammering -> …användning), so the English must
    // follow: it is no longer about programming.
    "Teori datorer och datoranvändning: typsättning" -> "Theory computers and computer usage: typesetting",

    // ── "Fördjupning" as a heading prefix: ONE spelling, "Deep dive" ────────────────────────────
    // BR's call 2026-08-22: sentence case, and change ONLY the prefix -- the tails stay as they
    // are, because book-wide title casing is a separate question (pinned as its own AT task).
    // The family was inconsistent THREE ways, not one: "Deep Dive", "Deepening", and a single
    // "Focusing on:" outlier. Keys are the real translation units, read from translate-cache.tsv:
    // a heading is split AT each code span, which is why several of these end mid-sentence.
    "Fördjupning"                             -> "Deep dive",
    "Fördjupning:"                            -> "Deep dive:",
    "Fördjupning för den intresserade:"       -> "Deep dive for the Interested:",
    "Fördjupning för kännedom:"               -> "Deep dive for understanding:",
    // re-keyed 2026-10-27 (#1005): the w12 chapter is now just "PROJEKT". Capitalised in the source, so
    // capitalised here -- the chaphead is set in caps deliberately.
    "PROJEKT"                                 -> "PROJECT",
    // BR's call 2026-11-01: "repetition" in the course sense (rehearse, recall before the exam) is
    // REVIEW in English. Not "Revision", which American readers take as editing a text, and not
    // "Repetition", which in English only means doing something again. The w13 module name is set
    // in caps like PROJEKT; the chapter heading uses the same word so module and chapter agree.
    "REPETITION"                              -> "REVIEW",
    "Repetition och tentatips"                -> "Review and Exam Tips",
    // typsättning is TYPESETTING (the w08 LaTeX lab), as everywhere else in this file; the model read
    // it as "type system", which is a different subject the chapter does not cover.
    "Sekvenser och enumerationer, typsättning" -> "Sequences and enumerations, typesetting",
    // The compound was glued rather than split: the w05 chaphead and overview rendered "accessrules".
    // The longer unit in w10 ("accessregler vid arv") came out correctly as "access rules for
    // inheritance", so this is the bare compound alone. Key from unit-probe on
    // compendium/generated/w05-chaphead-generated.tex, block 13, `clean: accessregler`.
    // CODE COMMENTS, unreachable until the .tex code-env path passes `alsoTranslate` (this PR).
    // None of these has åäö or a Swedish stopword, so `swedishish` is false, `Code.piece` never
    // offers them to the translator, and no cache row for them can ever fire. `codeStr` covers
    // string literals, not comments. One key per CAPITALISATION: translatePlain trims the comment,
    // so `//tryck X` and `// tryck X` share a key, but `tryck` and `Tryck` do not.
    "absolutbeloppet" -> "the absolute value",
    "vinkeln i radianer" -> "the angle in radians",
    "resultatet av addition" -> "the result of addition",
    "konstruktion av instans av Complex" -> "construction of an instance of Complex",
    "anrop med namngivet argument" -> "call with named argument",
    "instansen allokeras" -> "the instance is allocated",
    "klassparametrar" -> "class parameters",
    "Koden kommer fastna i en evig loop." -> "The code will get stuck in an infinite loop.",
    "lika storlek" -> "same size",
    "olika storlek" -> "different size",
    "olika objekt" -> "different objects",
    "olika instanser" -> "different instances",
    "s1 har sidan 1" -> "s1 has side 1",
    "y syns i X" -> "y is visible in X",
    "flatMap ignorerar None" -> "flatMap ignores None",
    "tryck TAB en gång" -> "press TAB once",
    "tryck TAB och se alla publika medlemmar" -> "press TAB and see all public members",
    "Tryck TAB direkt efter punkten och betrakta listan" -> "Press TAB right after the dot and look at the list",
    "tryck TAB 2 gånger" -> "press TAB 2 times",
    "tryck TAB" -> "press TAB",
    "tryck TAB efter punkten" -> "press TAB after the dot",
    "Tryck TAB efter punkten" -> "Press TAB after the dot",
    // w12-extra-exercise: the two thread helpers. Found by reading the 2026-11-24 build, and a clean
    // demonstration of why this gate exists -- neither comment has åäö or a stopword, so `swedishish`
    // never offered them and NO cache row for them exists at all. They are not stale translations; the
    // translator was never asked. Without the gate these two entries would simply be dead keys.
    // chapters 4-5, same story: no cache row exists for any of these four, because none has åäö or a
    // stopword, so swedishish never offered them. Only this PR's gate makes them reachable.
    // three more, from Appendix J and chapter 3. Same test as the rest: no åäö, no stopword, no cache
    // row, so swedishish never offered them and only this PR's gate reaches them.
    "Program i filen bmi.scala" -> "Program in the file bmi.scala",
    "ser du buggen?" -> "do you see the bug?",
    "indexera med [i]" -> "index with [i]",
    "1-baserad access" -> "1-based access",
    "0-baserad indexering, implicit apply" -> "0-based indexing, implicit apply",
    "klassbeskrivning" -> "class description",
    "referenslikhetstest: olika instanser" -> "reference equality test: different instances",
    "varje millisekund" -> "every millisecond",
    "varje 600 ms" -> "every 600 ms",
    // w01 dod-os slide (needs no gate -- it has åäö). The model rendered `skal` as "shall", so the
    // English edition explained a command interpreter with a modal verb. The trailing clause is
    // DROPPED rather than translated: ", skal på svenska" exists to tell a SWEDISH reader which
    // word maps to English "shell". An English reader has no use for the Swedish word.
    "Hemkatalog (tilde)" -> "Home directory (tilde)",
    """Shell}: {Engelska för kommandotolk}, \textit{skal} på svenska""" ->
      """Shell}: {a command-line interpreter}""",
    "accessregler"                            -> "access rules",
    // Two defects in one sentence. The model turned `en kugghjulsdator` into "Analytical Engine" --
    // historically apt, Lovelace did write for Babbage's engine -- and then glued the article's
    // translation onto it, giving "intended for aAnalytical Engine." The Swedish DESCRIBES the machine
    // rather than naming it, so the description is kept faithful here; naming it is BR's call.
    // "published ... already in the 1800s" is also a Swedish construction (`redan på`), hence "as early
    // as". Key from unit-probe on slides/body/lect-w01-intro.tex; core == clean, no placeholders.
    "Ada Lovelace publicerade det första programmet redan på 1800-talet ämnat för en kugghjulsdator." ->
      "Ada Lovelace published the first program as early as the 1800s, intended for a cogwheel computer.",
    // Three semantic defects found by auditing the caches for CORRECTNESS rather than for leftover
    // Swedish: each of these was translated confidently into something that means another thing, so it
    // reads as finished work and no gate can see it.
    //
    // 1. `oföränderlig` is IMMUTABLE. The prose in the same lecture (lect-w05-classes:403) already says
    //    "public immutable attribute"; only the code comment on :281 said "final", which in Scala is a
    //    different property -- `val` is immutable, `final` is about overriding.
    "publikt oföränderligt attribut"          -> "public immutable attribute",
    // 2 and 3. `datavetenskap` is COMPUTER science, not data science -- a different field, and in w12 it
    //    names the course a student is told to enrol on. The w12 unit also loses a stray period the
    //    translation introduced after `\emph{...}`.
    """viktiga datavetenskapliga idéer\\namnrymd, datatyp, samling, uppdelning i delproblem, ...""" ->
      """important computer science ideas\\namespace, data type, collection, decomposition into subproblems, ...""",
    """Linjärsökning med find.} Teknologen Oddput Clementina vill gå första bästa datavetenskapskurs som är på G2-nivå.""" ->
      """Linear search with find.} The technologist Oddput Clementina wants to take the first available computer science course at G2-level.""",
    "Fördjupning: Använda Java-samlingar i Scala med" -> "Deep dive: Using Java Collections in Scala with",
    "Fördjupning: Detaljerade regler för override" -> "Deep dive: Detailed Rules for Override",
    "Fördjupning: En översikt av samlingarna i Scalas standardbibliotek:"
      -> "Deep dive: An Overview of Collections in Scala's Standard Library:",
    "Fördjupning: Implementera"               -> "Deep dive: Implement",
    "Fördjupning: Kontrollerade undantag"     -> "Deep dive: Checked Exceptions",
    "Fördjupning: Recept i 8 steg för arvssäker" -> "Deep dive: 8-Step Recipe for Inheritance Safety",
    "Fördjupning: Skapa generisk Array"       -> "Deep dive: Create a Generic Array",
    "Fördjupning: Sortera samlingar av godtycklig typ" -> "Deep dive: Sorting Collections of Arbitrary Types",
    "Fördjupning: Studera samlingars prestanda-egenskaper här:"
      -> "Deep dive: Study the performance characteristics of collections here:",
    "Fördjupning: Styra synlighet med"        -> "Deep dive: Controlling visibility with", // was "Focusing on:"
    "Fördjupning: Säkrare likhetstest i Scala 3" -> "Deep dive: Safer Equality Tests in Scala 3",
    "Fördjupning: metoden"                    -> "Deep dive: the method",
    "Fördjupning: groupMap, groupMapReduce"   -> "Deep dive: groupMap, groupMapReduce",
    // A heading whose code span sits mid-phrase is ONE unit carrying __Cn__ placeholders, which no
    // plain-Swedish key can address, so the split-unit keys above cannot reach it. This one CAN be
    // keyed because its span is leading; four siblings cannot and still read "Deep Dive":
    //   Fördjupning: Implementera \texttt{equals} med \texttt{match}
    //   Fördjupning: Unionstyper och typen \text{Matchable}
    //   Fördjupning: override av \texttt{var} med \texttt{var}
    //   Fördjupning: override av \texttt{def} med \texttt{var}
    // Their keys were TRIED and measured as no-ops, then removed rather than left in as silent
    // dead entries. Tracked with the book-wide casing review.
    """Fördjupning: \texttt{equals} som fungerar för finala klasser"""
      -> """Deep dive: \texttt{equals} that works for final classes""",

    // ── the genuinely untranslated headings, found by the residue gauge ─────────────────────────
    // Of the 24 headings whose English equalled their Swedish, 20 are CORRECTLY identical (Kojo,
    // Rebase, sbt, Tips ...) and are listed in autotranslate/heading-residue-keep.txt. These four
    // were real Swedish leaking into the English book.
    // "Grupplaboration" -> "Group lab assignment" is RULED (BR 2026-08-23), reachable since the
    // splitter fix (segment boundary at a heading's START in Latex.mask -- it used to fuse
    // backward into the \end{oframed} tail above it, so no key could reach it). The
    // \renewcommand{\Teamlab} \chapter title in labs.tex is a DIFFERENT cause (prose inside a
    // masked macro body) and is fixed by an \ifswedish clamp there, worded consistently.
    "Grupplaboration"                       -> "Group lab assignment",
    "Repeterade parametrar blir sekvens"    -> "Repeated parameters become a sequence",
    "bash-finesser 1"                       -> "bash tricks 1",
    "bash-finesser 2"                       -> "bash tricks 2",

    // ── full-heading keys, reachable since the SM286c splitter fix (2026-08-23) ─────────────────
    // A heading that ENDS in a code span keeps that span in the unit's TRAILING placeholder run,
    // so its plain-Swedish key could never match the peeled core. Translate.translateBlock now
    // ALSO tries the full restored form (core + trailing run), which these keys match. Values
    // apply the ratified minimal rule: prefix `Fördjupning:` -> `Deep dive:`, tails kept from the
    // cached model English. Tail casing/wording is SM285's held book-wide decision -- revisit
    // these values when that lands. Two tails could NOT be kept verbatim and carry new wording:
    // the `arvssäker \texttt{equals}` one (the cached tail was translated blind to the peeled
    // span and composes to broken English) -- flagged for review.
    """Fördjupning: Implementera \texttt{equals}"""
      -> """Deep dive: Implement \texttt{equals}""",
    """Fördjupning: Implementera \texttt{equals} med \texttt{match}"""
      -> """Deep dive: Implement \texttt{equals} with \texttt{match}""",
    """Fördjupning: Recept i 8 steg för arvssäker \texttt{equals}"""
      -> """Deep dive: 8-step recipe for inheritance-safe \texttt{equals}""",
    """Fördjupning: Unionstyper och typen \text{Matchable}"""
      -> """Deep dive: Union Types and the Type \text{Matchable}""",
    """Fördjupning: metoden \texttt{unapply}"""
      -> """Deep dive: the method \texttt{unapply}""",
    """Fördjupning: override av \texttt{var} med \texttt{var}"""
      -> """Deep dive: overriding \texttt{var} with \texttt{var}""",
    """Fördjupning: override av \texttt{def} med \texttt{var}"""
      -> """Deep dive: overriding \texttt{def} with \texttt{var}""",

    // ── info-week00 dense-emphasis units the model mangled (2026-08-23 clearing run) ────────────
    // Full-unit overrides bypass the tier-2 isolated-emphasis retry whose child translations
    // produced the slop ("sink large", "deept", "self-contained ability", "requirement handling").
    // ⚠ The Motivation key looks brace-unbalanced BY DESIGN: that unit STARTS inside \Emph{...},
    // so the leading \Emph{ is peeled into the unit's lead — the key is the full restored form
    // and the value must supply the matching closing brace (see translateBlock).
    """Om \Alert{priset} på själva kodskrivandet \Alert{sjunker stort} så kommer \Emph{efterfrågan} på kod att \Emph{öka stort} (givet att grundläggande ekonomiska samband gäller)"""
      -> """If \Alert{the price} of writing code itself \Alert{drops sharply}, then \Emph{demand} for code will \Emph{increase sharply} (given that basic economic relationships hold)""",
    """I fokus: \Emph{kravhantering}, verifiering, design, arkitektur"""
      -> """In focus: \Emph{requirements engineering}, verification, design, architecture""",
    """Motivation} att lära på \Alert{djupet}"""
      -> """Motivation} to learn \Alert{in depth}""",
    """Fokus på \Emph{självständig förmåga} att kunna skapa och förstå kod utan att vara beroende av hjälpmedel"""
      -> """Focus on the \Emph{independent ability} to create and understand code without depending on tools""",
    "djupet"                -> "the depth",          // poisoned child entry: the model minted "deept"
    "självständig förmåga"  -> "independent ability", // child entry said "self-contained ability"

    // ── 2026-09-06: the w01/w02 + info-week00 prose added at semester start ─────────────────────
    // gemma2:9b translated these; the wrong ones are corrected here rather than by re-rolling the
    // model, because a re-roll is not reproducible and these are student-facing.
    //
    // WORST CLASS — `muntabot` is a PROPER NOUN (BR's own tool, live at fileadmin.cs.lth.se/pgk/
    // muntabot) and the model rendered it FOUR different ways in one deck: "the documentation",
    // "a code snippet", "the chatbot" and "the interactive tutorial". A student reading the English
    // slides would not learn that these are all the same tool they are told to run every week.
    "Kolla sen i muntabot." -> "Then check in muntabot.",
    "Välj: från vecka 1 till vecka 2 i muntabot och verifiera att du kan förklara och kontrastera veckans begrepp (grön och gul knapp i muntabot)"
      -> "Choose: from week 1 to week 2 in muntabot and verify that you can explain and contrast the week's concepts (green and yellow buttons in muntabot)",
    """Kör muntabot \Alert{efter} att du gjort \Emph{grundövningarna} för vecka 1 \& 2"""
      -> """Run muntabot \Alert{after} you have done the \Emph{basic exercises} for weeks 1 \& 2""",
    """Muntabot ska \Alert{inte} ersätta övningsuppgifterna; använd muntabot som stickprov för verifiering av dina kunskaper."""
      -> """Muntabot is \Alert{not} meant to replace the exercises; use muntabot as a spot check to verify your knowledge.""",
    // the button label is the one the student sees in the tool: muntabot's English texts call it
    // "Write code" (muntabot src/main/scala/texts.scala, codeTitle), the Swedish ones "Skriv kod"
    """När du har koll på begreppen: Skriv kod \Alert{självständigt} på \Emph{papper} genom att trycka på den röda ''Skriv kod''-knappen i muntabot"""
      -> """When you have a grasp of the concepts: write code \Alert{independently} on \Emph{paper} by pressing the red ''Write code'' button in muntabot""",

    // FALSE FRIENDS AND LOST MEANING — each of these changed what the sentence tells a student to do
    "Alla dagar kl 12-13 läsvecka 1--2 i E:2116."
      -> "Every day 12-13 during study weeks 1--2 in E:2116.",          // läsvecka = study week, not "read week"
    "Enkla/snabba individuella frågor på rasten i samband med föreläsningarna."
      -> "Simple/quick individual questions during the break in connection with the lectures.", // rasten = the break, model said "on the chat"
    "Swischa vid uthämtning enl. instruktioner i Canvas."
      -> "Pay by Swish on collection, per the instructions in Canvas.", // Swish is a payment app; the model dropped paying entirely
    "UTHÄMTNING av beställda men ej uthämtade bokpaket sker på CS expedition 2:a vån E:2179 (ovanför E:B) på föreläsningsraster."
      -> "COLLECTION of ordered but uncollected book packages takes place at the CS office, 2nd floor E:2179 (above E:B), during lecture breaks.", // raster = breaks, not "hours"
    // lect-w03-course-ombudsmen.tex:5, slide title, printed "Fetch ordered book packages, quick delivery!":
    // snabbref is the quick reference card that comes with the study guide, not a delivery
    "Hämta beställda bokpaket, snabbref!"
      -> "Pick up your ordered book package and quick reference!",
    // lect-w03-course-ombudsmen.tex:7, printed "your ordered print": trycksak = printed matter
    """Du som \Alert{ännu inte} hämtat beställd trycksak:"""
      -> """You who have \Alert{not yet} picked up your ordered printed matter:""",
    // lect-w03-course-ombudsmen.tex:9, printed "Retrieved from Birger at the Computer Science expedition ...
    // in the E-house": expedition = the department office; E-building as elsewhere in Overrides
    """Hämtas hos Birger vid Datavetenskaps \Emph{expedition} på andra våningen i E-huset trapphus A"""
      -> """Pick up from Birger at the Computer Science \Emph{department office} on the second floor of the E-building, stairwell A""",
    "Studievägledare finns också till er hjälp, alla ska delta i schemalagd ''Workshop'' med Tobias Björklund och Joakim Cao, se anslag i Canvas."
      -> "Study advisors are also there to help you; everyone should attend the scheduled ''Workshop'' with Tobias Björklund and Joakim Cao, see the notice in Canvas.", // studievägledare are advisors, not "tutors"
    "När: Tisdagar lunchtid 12:15-12:45" -> "When: Tuesdays at lunchtime 12:15-12:45", // the model dropped "När:"
    "Var: Samling utanför Björn Regnells kontor kl. 12:15 här:"
      -> "Where: Meet outside Björn Regnell's office at 12:15 here:",   // Var = Where; Samling = meet, not "Collection"

    // COURSE VOCABULARY — one English term per Swedish term, corpus-wide
    "pluggkvällar" -> "study evenings",
    "Kom till studierådets pluggkväll!" -> "Come to the study council's study evening!",
    "få hjälp på resurstid och redovisa helst på resurstid (eller labbtid, om handledaren har tid över)"
      -> "get help during help sessions and preferably present during help sessions (or lab time, if the teaching assistant has time to spare)",
    "Du får individuell hjälp på resurtider och labbar. Du ska gå på all schemalagd undervisning för att klara kursen och lära till max!"
      -> "You get individual help at help sessions and labs. You should attend all scheduled teaching in order to pass the course and learn as much as possible!",
    "Övningsuppgifterna i kompendiet är mer helteckande, med utförligare uppgiftsbeskrivningar och förklaringar i facit etc. Plugga i kompendiet!"
      -> "The exercises in the compendium are more comprehensive, with fuller task descriptions and explanations in the solutions, etc. Study the compendium!", // kompendiet = compendium, not "textbook"

    // `muntaträning` is the other half of the same problem, and it is worse because ONE of the three
    // renderings is not merely inconsistent but meaningless: the w01 deck said "console practice".
    // The three units below now all say ORAL PRACTICE — it is the training for the muntliga provet,
    // so the word has to survive as the same term wherever a student meets it.
    """Gör \Emph{muntaträning} med veckans begrepp och kodskrivningsuppgifter i dialog med handledare."""
      -> """Do \Emph{oral practice} with this week's concepts and code-writing tasks in dialogue with a teaching assistant.""", // was "console practice"
    // NB the DANGLING closing brace: the unit starts INSIDE \Emph{...}, so the key begins after the
    // opening brace and carries the closing one — confirmed with scratch/unit-probe.scala rather than
    // guessed. My first attempt keyed it as \Emph{Kontinuerlig Muntaträning}: ... and silently missed.
    """Kontinuerlig Muntaträning}: verifiera din individuella kodningsförmåga, konceptförståelse och utvecklingen av din pluggteknik."""
      -> """Continuous Oral Practice}: verify your individual coding ability, concept understanding and the development of your study technique.""", // was "Continuous Coding Practice"
    // ⚠ this unit ENDS INSIDE an unclosed \Emph{ — unit-probe reports the clean form with NO closing
    // brace, and keying it with one silently missed. Copy keys from unit-probe, never from the source.
    """I vecka 4 \& vecka 8: \Alert{obligatorisk kontroll} av att du gjort \Emph{muntaträning"""
      -> """In week 4 \& week 8: \Alert{mandatory check} that you have done \Emph{oral practice""",

    // ── lect-w11-context: code COMMENTS kept in step with the clamped identifiers ────────────────
    // The "lect-w11-context" perFileId cluster (CodeGlossary) renames identifiers in CODE regions only, so
    // this comment still named the Swedish type and described code that no longer exists in the
    // English listing: "samma Bur" above `Cage[Animal]`. (Its sibling "av typen ÄrDennaTyp" is now
    // carried by the whole-unit override for lect-w11-context:46-54 in the chapter 11 block at the end,
    // since that Code block sits inside a prose unit.) Here and not in CodeGlossary.str: str is deliberately kept OUT of renderCodeIds so it
    // can never half-translate a span, and comments in inline .tex code envs resolve through the code-cache,
    // which Overrides beats. Not fixed in the cache either — the covariance comment's code-cache row is an
    // IDENTITY row (sv == en, i.e. a give-up entry the loader drops on every load), and the full-line row in
    // translate-cache.tsv rewrites the prompt `ejscala>` (which marks deliberately-BROKEN code) to `scala>`,
    // so it is guard-rejected. Proposed 2026-08-30, pending BR ratification.
    "en kovariant referens till samma Bur"
      -> "a covariant reference to the same Cage",
    // Moved here from a hand-fix to the translate-code-cache.tsv cell (2026-08-30). The cached translation
    // carried a leaked mask placeholder — `... :(<-C0>` — which rendered literally in the English w11 deck,
    // and read the typ-osäkert pun as "definitely". An override is the durable home: the cache cell had to be
    // re-applied by hand after every model-less run rewrote the file, and a `--clean` + `--all` would
    // re-translate the row and could reintroduce the leak. Pending BR ratification.
    "KAOS! typosäkert hundkatt-monster :("
      -> "CHAOS! type-unsafe cat-dog monster :(",
    // (The import comment "importerar alla givna värden i EnAnnanNamnrymd" (#968) had an entry here. The
    // summon REPL it sits in, lect-w11-context:707-717, is now clamped, because its output line
    // `val res0: String = tagen för givet` is not a string literal and nothing else reaches it.)
    // lect-w11-context:181, the one prose item in that lecture still rendering Swedish in the compendium.
    // Its cache row (translate-cache.tsv, "Oföränderliga__C0__ samlingar är ofta kovarianta...") is an
    // IDENTITY row, sv == en, so it is a cache HIT and renders Swedish with or without a backend, and neither
    // gate sees it: not a fallback, not an orphan. That is the hole described on #983.
    // ⚠ The key is brace-unbalanced BY DESIGN, like the Motivation entry above: the unit STARTS inside
    // \Emph{...}, so the leading \Emph{ is peeled into the lead and the key carries the closing brace, which
    // the value must therefore supply too. Key taken verbatim from the `clean:` line of
    // scratch/unit-probe.scala rather than from the .tex, per override-orphans-baseline.txt.
    """Oföränderliga} samlingar är ofta kovarianta, t.ex Vector, Option, List."""
      -> """Immutable} collections are often covariant, e.g. Vector, Option, List.""",
    // w01-intro-exercise:1607, the solution naming the backticked variable. Its model translation read
    // 'alphanumeric valued', which contradicts the code once #991 renamed bokstavlig -> literal, so the
    // English now names `literal val` as the code does. The DOUBLE space in the key is where \Eng{backticks}
    // is masked out; key taken from the `clean:` line of scratch/unit-probe.scala, not from the .tex.
    "Variabeln får namnet 'bokstavlig val', bakåt-apostrofer  gör att man kan namnge variabler till annars otillåtna namn, t.ex. med mellanrum eller nyckelord i sig."
      -> "The variable gets the name 'literal val'; backticks make it possible to give variables otherwise disallowed names, e.g. with spaces or keywords in them.",
    // The PREFACE -- the first page a reader meets -- was half translated. Its long paragraph splits
    // into several units and this one FELL BACK to Swedish, so the page opened in English, switched to
    // Swedish for two sentences, then closed in English again with "Welcome to the fascinating world of
    // computer science!". It is NOT a fallback: translate-cache.tsv:10913 is an IDENTITY row, sv == en,
    // so it is a cache HIT that renders Swedish with or without a backend — the #983 hole, same shape as
    // the `Oföränderliga} samlingar` entry above. Not a fallback, not an orphan, so no gate can see it,
    // and the fallback count does NOT drop when this override lands. 681 rows in that cache are identity
    // rows whose key contains åäö; this is one of them.
    // ⚠ Key taken from the MIRROR, not from unit-probe: a fallback writes the source verbatim, so the
    // Swedish run in compendium-en/prechapters/preface-en.tex IS the key, character for character.
    // unit-probe truncates its display, which would have produced a dead key that looked right.
    """Ta vara på det och prova dig fram genom att koda egna idéer -- det är kul när det funkar, men minst lika lärorikt är felsökning, buggrättande och alla misslyckade försök som, ibland efter hårt arbete vänds till lyckade lösningar och bestående lärdomar."""
      -> """Make the most of that and experiment by coding your own ideas -- it is fun when it works, but just as instructive are the debugging, the bug-fixing and all the failed attempts that, sometimes after hard work, turn into successful solutions and lasting insights.""",

    // ── the progress log on page ii, the first table a student meets ───────────────────────────
    // Two labels in compendium/prechapters/progress-forms.tex, each broken a different way, and both
    // invisible to the gates because they are one word with no åäö.
    //
    // `Grund` had a cache row that rendered it "Bas" -- the model answered a Swedish word with another
    // SWEDISH word, so the English table printed a column header no English reader can use. "Basic"
    // matches enforceTerms, which already rewrites `grundtyp` to "basic" and never "primitive".
    //
    // `Namn:` had an IDENTITY row, sv == en (translate-cache.tsv:8248): a cache HIT that renders
    // Swedish deterministically and shows up as neither a fallback nor an orphan -- the #983 class.
    // w12-assignment-music: a sentence and the footnote hanging off it, on one give-up row, so the
    // paragraph switches to Swedish mid-way while the text around it is English.
    // The key ends MID-CONSTRUCT: it carries the opening `\footnote{` with no closing brace,
    // because the \href inside the footnote is masked and the splitter cuts there. The value
    // carries it verbatim or the footnote loses its brace. Same shape as the `Namn: \textbf{<name>`
    // keys, and as the hash-code footnote in w06-patterns-exercise.
    """Metoden \code{playBlocking} har följande parametrar, default-argument och returtyp:
\footnote{Om du är nyfiken kan du studera implementationen av \code{Synth}-modulen här:""" ->
      """The method \code{playBlocking} has the following parameters, default arguments and return type:
\footnote{If you are curious, you can study the implementation of the \code{Synth} module here:""",
    "Grund" -> "Basic",
    "Namn:" -> "Name:",
    // info-week00.tex:175, the Swish message line. Before the #1099 fix this unit printed
    // "YourLastNamen" (the stray-letter bug); with the fix the model drops the placeholders and the
    // unit falls back to Swedish. The key ends inside `\textbf{`, the splitter's cut.
    """*** Ange meddelande: \textbf{pgk DittFörnamn DittEfternamn""" ->
      """*** Enter message: \textbf{pgk YourFirstName YourLastName""",
    // The fourth project checkbox (progress-forms.tex:77), next to bank, music and photo: a project of
    // the student's OWN choosing. The cache rendered `egendefinerad` as "defined", which says nothing.
    // "custom" matches the label beside it, `Om egendef., ge kort beskrivning här:` = "If custom, ...".
    // The key ends inside `\textit{` (the splitter cuts before the closing brace), as in #1099.
    """[0.5em] %\addlinespace
{\Large$\square$}\texttt{~~~}\textit{egendefinerad""" ->
      """[0.5em] %\addlinespace
{\Large$\square$}\texttt{~~~}\textit{custom""",
    // The LAB SIGN-OFF ROW of the same form (progress-forms.tex:60-61), which #1042 did not reach.
    // Two separate defects on one line.
    //
    // `gk` is the abbreviation of `godkänd`, and the cache row translated the words around it and
    // left the abbreviation itself: `kompl+datum,gk+datum` became `compl+date,gk+date`. An English
    // reader is asked to write `gk` in a column and has nothing telling them what it stands for.
    // `ap` for approved, matching how the surrounding prose already renders `godkänd`.
    //
    // `Handl.` is `handledare`, the SUPERVISOR who signs the lab off -- the prose two lines above
    // says so: "Se till att handledaren noterar nedan när du har blivit godkänd". The model read it
    // as "Handwritten", and `namnförtydligande` -- a name printed in block letters beside a
    // signature -- as "name clarification". So the English form asked for a handwritten signature
    // and a clarification, where the Swedish asks the supervisor to sign and print their name.
    // Fluent English, wrong instruction, and no gate can see it: both rows are cache HITS.
    "kompl+datum,gk+datum" -> "compl+date,ap+date",
    "Handl. underskr. + namnförtydl." -> "Teaching assistant signature + printed name",
    // The bank-statement forms in w12-assignment-bank carry the same label, but NOT the same unit:
    // each one opens inside \textbf, so the key is `Namn: \textbf{<name>` with an unbalanced brace
    // and the name inside it. The bare `Namn:` entry above does not reach them -- checked, rather
    // than assumed, after it turned out two of the five were already English for an unrelated reason.
    // Keys from unit-probe; the personal names are left alone.
    """Namn: \textbf{Adam Asson""" -> """Name: \textbf{Adam Asson""",
    """Namn: \textbf{adam"""       -> """Name: \textbf{adam""",
    """Namn: \textbf{erit"""       -> """Name: \textbf{erit""",

    // ── chapters 4-5 prose, from reading the built pdf ─────────────────────────────────────────
    // Two of these lose the SEPARATOR after an emphasis span, which the reader meets as a run-on
    // word: lect-w05-classes printed "\Emph{methods}are also called operations" and the equality
    // slide "same instance\Emph {in memory}". The second also MOVED the emphasis -- the Swedish
    // stresses `samma instans`, the English stressed `in memory` -- so the slide highlighted the
    // wrong half of its own definition.
    // ⚠ Three of the four keys are brace-unbalanced BY DESIGN: the unit opens inside \Emph{...}, so
    // it carries the closing brace and the value must supply it too.
    """metoder}, kallas även operationer:"""
      -> """methods} are also called operations:""",
    """Referenslikhet} : två referenser anses lika om de refererar till \Emph{samma instans} i minnet."""
      -> """Reference equality}: two references are considered equal if they refer to the \Emph{same instance} in memory.""",
    // The sibling bullet came through almost entirely Swedish, with only \Emph{samma innehåll}
    // translated. "equality", not "similarity": the Swedish source glosses it itself as
    // \Eng{structural equality}, so the English term is already settled in the source.
    """Innehållslikhet}, ä.k. strukturlikhet : två referenser anses lika om de refererar till objekt med \Emph{samma innehåll}."""
      -> """Content equality}, also known as structural equality: two references are considered equal if they refer to objects with the \Emph{same content}.""",
    // (The `förena` -> "merge" entry that stood here is gone: lect-w04-objects:723 is now clamped,
    // because the unit split at \Eng{unify} \\ and broke the sentence across two lines.)

    // ── Appendix J: comments in the mirrored .java examples ───────────────────────────────────
    // These four already HAVE correct code-cache rows -- and the rows are dead. `Code.piece` only
    // offers a string when `swedishish` holds, and every comment in JComplex.java that translates has
    // åäö in it while these have none and no stopword the list knows. So the translator was never
    // asked, the rows can never fire, and the English sitting in the cache is unreachable.
    // The values below are exactly what those rows say, lifted to a layer that can actually apply.
    // No gate needed here: Main.scala already passes `alsoTranslate = Translate.overrides.contains`
    // for mirrored .scala/.java, which is the same hole #1033 closes for .tex code environments.
    "man kan ej deklarera klassparametrar i Java" -> "one cannot declare class parameters in Java",
    "initialiseras i konstruktorn nedan" -> "initialized in the constructor below",
    "motsvarar: list.add(Integer.valueOf(nbr));" -> "corresponds to: list.add(Integer.valueOf(nbr));",
    "motsvarar: int nbr = list.get(i).intValue();" -> "corresponds to: int nbr = list.get(i).intValue();",

    // ── front matter and chapters 1-2: sentences a reader meets early and that stayed Swedish ──
    // Four of these are the emphasis-only failure again (#1044/#1046): the \Alert{} and \Emph{} spans
    // translated, the sentence around them did not, so the reader sees "Träffas regelbundet i working
    // group" and "Namnet före pilen ... refers till ett new värde". English supplied by Hans.
    // ⚠ Several keys are brace-unbalanced BY DESIGN -- the unit opens inside \Alert{ or \Emph{ -- so
    // the key carries the closing brace and the value must supply it too.
    """Träffas} regelbundet i \Emph{samarbetsgruppen} och hjälp varandra att förstå mer och fördjupa lärandet, förslagsvis på återkommande tider varje vecka då alla i gruppen kan."""
      -> """Meet} regularly in the \Emph{working group} and help each other understand more and deepen your learning, ideally at recurring times each week when everyone in the group can.""",
    """Diskutera gärna olika lösningsvarianter med dina kursare och handledare -- att prova många olika sätt att lösa en uppgift fördjupar ditt lärande avsevärt!"""
      -> """Feel free to discuss different solution approaches with your fellow students and teaching assistants -- trying out many different ways to solve a task deepens your learning considerably!""",
    """När jag fixat problemet gjorde jag \texttt{git add} på filen och sedan"""
      -> """Once I had fixed the problem I ran \texttt{git add} on the file and then""",
    // the slide title and its body are one unit here; `Kommandotolken` is the command interpreter,
    // the same term #1033 settled for `kommandotolk`.
    """Vanliga program}{~Kommandotolken söker efter programfiler i \texttt{PATH}."""
      -> """Common programs}{~The command interpreter searches for program files in \texttt{PATH}.""",
    """Namnet} före pilen (här \code{g}) \Alert{refererar} till ett \Emph{nytt} värde för varje runda i loopen."""
      -> """The name} before the arrow (here \code{g}) \Alert{refers} to a \Emph{new} value for each round of the loop.""",
    """Läs igenom kompendiet  \emph{Introduktion till LTH:s Linuxdatorer}\footnote{Ladda ner kompendiet här:"""
      -> """Read through the handbook  \emph{Introduction to LTH's Linux Computers}\footnote{Download the handbook here:""",

    // ── lect-wjava-body: one unit spanning both branches of an \ifkompendium ───────────────────
    // The exercise statement in Appendix J is written twice, once per MEDIUM -- `\ifkompendium` for
    // the compendium and `\else` for the slides -- and the splitter does not treat that as a
    // boundary, so BOTH branches are one translation unit. Hence the `\else` sitting inside this key.
    // The source is NOT touched: this is a medium conditional, not a language clamp, so both branches
    // are Swedish by design and clamping would be the #1035 mistake again.
    //
    // Each branch failed differently, which is why the whole thing had to be read before fixing:
    //   compendium  only \Alert{förändringsbara} translated, rest left Swedish
    //   slides      rest translated, but the emphasis came out "mutablea" -- a non-word, the model
    //               carrying the Swedish plural -a across, same shape as "mergea" in #1046
    // ⚠ The key ENDS inside \Alert{ with no closing brace, because the `\\` after it splits the unit.
    """Gör \code{Person} + \code{JPerson} \Alert{förändringsbara} så att namnet och åldern går att uppdatera och följande krav uppfylls:
\else
Gör \code{Person} + \code{JPerson} \Alert{förändringsbara"""
      -> """Make \code{Person} + \code{JPerson} \Alert{mutable} so that the name and the age can be updated and the following requirements are met:
\else
Make \code{Person} + \code{JPerson} \Alert{mutable""",

    // ── lect-wjava-body: the autoboxing slides (J.1.50, J.1.55) ────────────────────────────────
    // Two units, each swallowing the \end{itemize} and spacing lines between the sentences it spans,
    // so the values have to reproduce that structure verbatim.
    //
    // The second one is the mirror image of the bullet directly above it, which DID translate:
    //   1608  "If an int value appears where an Integer object is needed, the compiler
    //          \Alert{automatically} emits code that creates an Integer object wrapping the value."
    //   1609  "Om ett Integer-objekt forekommer dar det behovs ett int-varde, lagger kompilatorn
    //          \Alert{automatic} ut kod ..."
    // So one direction of autoboxing was explained in English and the other in Swedish, on adjacent
    // lines, with the emphasis rendered "automatic" rather than "automatically". The English below
    // follows 1608 word for word so the pair reads as the pair it is.
    """Speciella regler för implicita konverteringar, s.k. ''auto-boxing'' 
\end{itemize}
\end{itemize}
\SlideFontTiny\vspace{1em}
Ofta fungerar det fint, men det finns fallgropar."""
      -> """Special rules for implicit conversions, so-called ''auto-boxing'' 
\end{itemize}
\end{itemize}
\SlideFontTiny\vspace{1em}
It often works fine, but there are pitfalls.""",
    """Om ett \code{Integer}-objekt förekommer där det behövs ett \code{int}-värde, lägger kompilatorn \Alert{automatiskt} ut kod som anropar metoden \code{intValue()}.
\end{itemize}
Samma gäller mellan alla primitiva typer och dess wrapper-klasser:"""
      -> """If an \code{Integer} object appears where an \code{int} value is needed, the compiler \Alert{automatically} emits code that calls the method \code{intValue()}.
\end{itemize}
The same applies between all primitive types and their wrapper classes:""",

    // The REPL echo in w05-classes-exercise.tex:827-828, inside a \begin{REPL} env:
    //     scala> class Gurka(val vikt: Int)
    //          | class Bil(val typ: String)
    //     // defined class Gurka
    //     // defined class Bil
    // The declarations above render English -- `Gurka`/`Bil` are ratified in CodeGlossary.id, and
    // renderCodeIds reaches code regions -- but renderCodeIds does NOT enter comments, so the two
    // echo lines kept the Swedish class names and the transcript contradicted its own input.
    // These belong in THIS pr and not with the chapter-5 prose batch: `defined class Gurka` has no
    // åäö and no Swedish stopword, so `Code.swedishish` is false and no cache row can exist for it.
    // Only the `alsoTranslate` gate added here reaches it. Added to the chapter-5 batch instead, the
    // keys would have matched nothing and counted as two fresh override orphans.
    "defined class Gurka" -> "defined class Cucumber",
    "defined class Bil" -> "defined class Car",

    // ── module-plan concept terms the glossary has no Concept for ───────────────────────────────
    // The course's concept list lives in plan/Plan.scala and surfaces in THREE places: the module-plan
    // table (plan/module-plan-generated.tex), each week's overview checklist (slides/generated/
    // wNN-overview-generated.tex) and each chapter head (compendium/generated/wNN-chaphead-generated.tex).
    // `plan.Main` translates the table through the AUTHORITATIVE glossary; 210 of the 277 terms have no
    // Concept and stayed Swedish. About 120 of those are Scala CODE (`val`, `flatMap`, `private[this]`,
    // `java.nio.file`) and verbatim IS the English, so only the prose terms below need an entry.
    //
    // They are here rather than in the glossary on purpose: a Concept carries four explanation fields that
    // students read, and a concept LIST needs a NAME, not an explanation. Consulted only AFTER the glossary
    // (Main.enConcepts), so a term that later earns a real Concept stops reaching this map on its own.
    //
    // Because these are ordinary override keys they ALSO match the standalone `\item <term>` units in the
    // two generated checklists above, which is what keeps the three renderings of one term identical --
    // the divergence a plan-local table could not have prevented.
    //
    // ⚠ SEVEN of these terms were ALREADY overridden higher up in this file and are deliberately absent
    // here: alternativ, repetition, identifierare, topptyp, bottentyp, slumptal, dod: operativsystem (and
    // accessregler). Re-adding one is not a compile error -- the header of this file says duplicate keys
    // are, and that is WRONG: a Scala Map literal silently keeps the LAST pair. The first draft of this
    // list re-added all seven, and `"alternativ" -> "selection"` -- the right term in the
    // sekvens/alternativ/repetition triad -- became "alternative" with every gate still green.
    // Check with: scala-cli run autotranslate/scratch/dup-keys.scala -- autotranslate/Overrides.scala
    //
    // ⚠ The keys must match plan/Plan.scala EXACTLY. Two in the first draft of this list did not and were
    // silent no-ops: a composite `Nästlade och generiska strukturer & matris` (the module name is a
    // different column, and `matris` is a real glossary Concept) and `jämförlse`, a typo since corrected in
    // the Swedish source. scratch/concept-gap.scala reports both halves -- dead keys and uncovered terms.
    "abstraktion"                       -> "abstraction",
    // "for", not "in": the cache row for this term already says "access rules for inheritance",
    // and the bare `accessregler` override sits higher up in this file.
    "accessregler vid arv"              -> "access rules for inheritance",
    "ad hoc polymorfism"                -> "ad hoc polymorphism",
    "aktiveringspost"                   -> "activation record",
    "algoritm: LINEAR-SEARCH"           -> "algorithm: LINEAR-SEARCH",
    "algoritm: SEQ-COPY"                -> "algorithm: SEQ-COPY",
    "algoritm: SEQ-REGISTER"            -> "algorithm: SEQ-REGISTER",
    "algoritm: SEQ-REVERSE"             -> "algorithm: SEQ-REVERSE",
    "algoritmexempel: SWAP"             -> "algorithm example: SWAP",
    "alternativ konstruktor"            -> "alternative constructor",
    "anonyma funktioner"                -> "anonymous functions",
    "anropsstacken"                     -> "call stack",
    "applicera funktion på alla element i en samling"
                                        -> "apply function to all elements in a collection",
    "applikationsdomän"                 -> "application domain",
    "aritmetik"                         -> "arithmetic",
    "bokstavliga mönster"               -> "literal patterns",
    "datamodell"                        -> "data model",
    "datorns delar"                     -> "parts of the computer",
    "de Morgans lagar"                  -> "De Morgan's laws",
    "definiera och anropa funktion"     -> "define and call function",
    // `dod` is the companion course Datorer och datoranvändning -- a course code, kept as-is.
    "dod: maskinkod"                    -> "dod: machine code",
    "dod: typsättning"                  -> "dod: typesetting",
    "dod: versionshantering"            -> "dod: version control",
    "dokumentation"                     -> "documentation",
    "editera"                           -> "edit",
    "egentyp"                           -> "self type",
    "enhetsvärdet ()"                   -> "unit value ()",
    "exekvera"                          -> "execute",
    "filstruktur"                       -> "file structure",
    "for-uttryck"                       -> "for-expression",
    "fri och bunden typparameter"       -> "free and bound type parameter",
    "funktioner är objekt med apply-metod"
                                        -> "functions are objects with apply method",
    "funktionstyp"                      -> "function type",
    "funktionsvärde"                    -> "function value",
    "förändringsbar"                    -> "mutable",
    "generisk funktion"                 -> "generic function",
    "generisk klass"                    -> "generic class",
    "generiska datastrukturer"          -> "generic data structures",
    "generiska samlingar i Scala"       -> "generic collections in Scala",
    "getter och setter"                 -> "getter and setter",
    "givet värde (given)"               -> "given value (given)",
    "huvudprogram"                      -> "main program",
    "implementera equals"               -> "implement equals",
    "inbyggda grundtyper"               -> "built-in basic types", // never "primitive": see enforceTerms
    "inbyggda sorteringsmetoder"        -> "built-in sorting methods",
    "inbyggda sökmetoder"               -> "built-in search methods",
    "indata"                            -> "input",
    "indexering"                        -> "indexing",
    "info om projektet"                 -> "info about the project",
    "info om valfri tentan"             -> "info about the optional exam",
    "ingen föreläsning denna vecka"     -> "no lecture this week",
    "initialisering"                    -> "initialization",
    "inkapsling"                        -> "encapsulation",
    "innehållstest"                     -> "membership test",
    "intervall"                         -> "range",
    "iterera över element i samling"    -> "iterate over elements in collection",
    "klammerparentes och kolon vid ensam parameter"
                                        -> "curly braces and colon for single parameter",
    "klasshierarkin i scala.collection" -> "class hierarchy in scala.collection",
    "kodläsbarhet"                      -> "code readability",
    "komposition"                       -> "composition",
    "kontextgräns"                      -> "context bound",
    "kontextparameter (using)"          -> "context parameter (using)",
    "kontravarians"                     -> "contravariance",
    "kovarians"                         -> "covariance",
    "logiska uttryck"                   -> "logical expressions",
    "lokal funktion"                    -> "local function",
    "lokal variabel"                    -> "local variable",
    "multipla returvärden"              -> "multiple return values",
    "mönstermatchning"                  -> "pattern matching",
    "namn"                              -> "name",
    "namnbyte vid import"               -> "renaming on import",
    "nästlad for-sats"                  -> "nested for-statement",
    "nästlad samling"                   -> "nested collection",
    "objektheapen"                      -> "object heap",
    "objektorientering"                 -> "object orientation",
    "oföränderlig"                      -> "immutable",
    "partiella funktioner"              -> "partial functions",
    "primär konstruktor"                -> "primary constructor",
    "principen om enhetlig access"      -> "uniform access principle",
    "privat medlem"                     -> "private member",
    "program-argument"                  -> "program argument",
    "pseudokod"                         -> "pseudocode",
    "påbörja projekt"                   -> "start project",
    "referenstyper"                     -> "reference types",
    "rekursion"                         -> "recursion",
    "redovisa projekt"                  -> "report project",
    "repeterade parametrar"             -> "repeated parameters",
    "returtyp"                          -> "return type",
    "Scalas typhierarki"                -> "Scala type hierarchy",
    "sekvens"                           -> "sequence",
    "sekvens-wildcard"                  -> "sequence wildcard",
    "selektiv import"                   -> "selective import",
    "serialisering"                     -> "serialization",
    "skapa egen kontrollstruktur"       -> "define own control structure",
    "skuggning"                         -> "shadowing",
    // lect-w03-functions:813 glosses it in the source: \Emph{stegade funktioner} \Eng{curried functions}.
    "stegad funktion"                   -> "curried function",
    "stränginterpolatorn s"             -> "string interpolator s",
    "synlighet"                         -> "visibility",
    "textfiler"                         -> "text files",
    "tillstånd"                         -> "state",
    "tupel"                             -> "tuple",
    "typen Unit"                        -> "the type Unit",
    "typjoker"                          -> "type wildcard",
    "typklass"                          -> "type class",
    "typkonstruktor"                    -> "type constructor",
    "typparameter"                      -> "type parameter",
    // the parameter list is SPLIT (multipla parameterlistor); currying is what that enables, and
    // `stegad funktion` above already carries "curried" -- so the two terms stay distinguishable.
    "uppdelad parameterlista"           -> "split parameter list",
    "valfri grupplabb snake"            -> "optional group lab snake",
    "valfri övning: jämförelse Scala-Java"
                                        -> "optional exercise: comparison Scala-Java",
    "variabelbindning i mönster"        -> "variable binding in patterns",
    "varians"                           -> "variance",
    "virtuell maskin"                   -> "virtual machine",
    "välj valfritt fördjupningsområde"  -> "choose any advanced topic",
    "värde"                             -> "value",
    "värdetyper"                        -> "value types",
    "wildcard-mönster"                  -> "wildcard patterns",
    "träna inför muntligt prov"         -> "prepare for oral exam",
    "träna på extentor"                 -> "practice on old exams", // extentor = gamla tentor
    "överlagring av metoder"            -> "method overloading",
    "översikt av Scalas samlingsbibliotek och samlingsmetoder"
                                        -> "overview of Scala's collection library and collection methods",
    "översikt strängmetoder"            -> "overview of string methods",
    "övre- och undre typgräns"          -> "upper and lower type bound",

    // ── w05-classes: chapter-5 prose and comments, from reading the 2026-11-23 build ────────────
    // This unit fell back with only its EMPHASIS translated, so it reads as a half-finished sentence
    // rather than as missing work: \Emph{primärkonstruktor} came out as "primary constructor" sitting
    // inside an otherwise untouched Swedish sentence.
    """(Kompilatorn skapar \Emph{primärkonstruktor}: kod som allokerar \& initialiserar alla attribut.)"""
      -> """(The compiler creates a \Emph{primary constructor}: code that allocates \& initialises all attributes.)""",
    // `oföränderlig` rendered "immutable" on one bullet and "unchanging" on the very next one, and
    // `förnamn` became the IDENTIFIER firstName in a prose bullet that is not code.
    """oföränderligt förnamn"""   -> """immutable first name""",
    """oföränderligt efternamn""" -> """immutable last name""",
    // najs = nice, slang. BR ratified the English himself in the clamp at lect-w05-case-classes:40;
    // these are the PROSE halves, the code halves are the CodeGlossary pair.
    """Skapa egen najs toString""" -> """Write your own nice toString""",
    """En najs \code{toString}-metod med klassens namn och dess attributvärden."""
      -> """A nice \code{toString} method with the class name and its attribute values.""",
    // the model translated around \Emph{} and left `smidigt` inside it in Swedish
    """En \code{copy}-metod med alla attribut som parametrar och instansens attributvärden som default-argument: det blir då \Emph{smidigt att skapa} \Alert{delvis förändrade kopior} där några attribut ändrats med namngivna argument och andra förblir som innan."""
      -> """A \code{copy} method with all attributes as parameters and the instance's attribute values as default arguments: it then becomes \Emph{convenient to create} \Alert{partially changed copies} where some attributes are changed with named arguments and the others stay as before.""",

    // w04-objects-lab 4.3.2: the SWEDISH source was missing a space -- `\texttt{.class}i underkataloger`
    // -- so BOTH editions printed ".classi". Fixed at the source, which changes the unit's text and
    // therefore its cache key, so the unit would fall back to Swedish without this entry. Key is the
    // post-fix text from unit-probe; it ends mid-sentence because the unit splits at the next \texttt.
    """Kompilera ditt program med \texttt{scala compile .} och leta efter filer som slutar på \texttt{.class} i underkataloger till"""
      -> """Compile your program with \texttt{scala compile .} and look for files ending in \texttt{.class} in subdirectories of""",

    // ── lect-wjava-body: two comments inside \begin{Code} ─────────────────────────────────────
    """* Tar reda på elementet på plats index""" -> """* Finds the element at position index""",
    // JMutablePoint3D.java:14 and :33, found by reading the solutions appendix. Same dead-row shape as
    // the entries above, with one extra twist worth recording: BOTH already HAVE code-cache rows
    //   565  Motsv. default-argument.                    -> Default argument.
    //   567  Nyckelordet void liknar Unit i Scala, men   -> The keyword void resembles Unit in Scala, but
    // and both still print Swedish, because `Code.swedishish` is false for each (no åäö, no stopword)
    // so `Code.piece` never offers the comment and the row is never consulted. A cache row is not
    // evidence that a string is reachable -- these rows predate the current gate and have been dead
    // ever since. The English below is taken FROM those rows rather than rewritten, so the cache and
    // the override agree if the gate ever changes; `Motsv.` is an abbreviation of `motsvarar`, so it
    // reads as the neighbouring entries do rather than as the row's terser "Default argument."
    "Motsv. default-argument." -> "Corresponds to a default argument.",
    "Nyckelordet void liknar Unit i Scala, men" -> "The keyword void resembles Unit in Scala, but",

    // ── course-admin jargon: obl., munta, tenta (2026-11-29, BR's review of the --all rows) ──────
    // The model inverted meaning here: `obl.` (obligatorisk) became "optional", `munta` (muntligt
    // prov) became "presentation" / "mistakes" / "mountain", `tenta` became "thesis". BR's terms:
    // obl. = mandatory; munta = the oral exam (as in the entry for "Alla obl. labbar ska vara gk innan
    // munta." above); tenta = the (optional) WRITTEN exam; extenta = a past exam.
    // Keys copied from the `clean:` lines of scratch/unit-probe.scala, not from the .tex.
    "Obligatorisk munta, valfri tenta" -> "Mandatory oral exam, optional written exam",
    """Det är ok att redovisa projekt och göra munta tidigare i mån av plats. \\Men PLUGGA NOGA inför muntan!!! (Se nästa slajd.)"""
      -> """It is OK to present your project and take the oral exam earlier if there is room. \\But STUDY HARD for the oral exam!!! (See the next slide.)""",
    "Alla obl. labbar klara innan du muntar. OK munta under projektarbetet."
      -> "All mandatory labs done before you take the oral exam. OK to take the oral exam during the project work.",
    // the unit STARTS inside \Alert{...}, so the key and the value both carry the closing brace
    """Alla obl. labbar måste vara godkända} innan du får göra  provet."""
      -> """All mandatory labs must be approved} before you may take the oral exam.""",
    """Gör klart och redovisa \Alert{alla} obl. labbar och projektet."""
      -> """Complete and present \Alert{all} mandatory labs and the project.""",
    "OK att göra munta medan du jobbar med projektet." -> "OK to take the oral exam while you work on the project.",
    // these two units start inside \Emph{...} and end inside an unclosed \Alert{
    """Utvärdering av programvarusystem}, obl. för D1, studerar detta \Alert{empiriskt"""
      -> """Evaluation of Software Systems}, mandatory for D1, studies this \Alert{empirically""",
    """Algoritmer, datastrukturer och komplexitet}, obl. för D2, studerar detta \Alert{analytiskt"""
      -> """Algorithms, Data Structures and Complexity}, mandatory for D2, studies this \Alert{analytically""",
    """. Om inte redan ingår bland obl. krav enl.~ \ref{lab:snak:table-reqt}."""
      -> """. Unless already among the mandatory requirements in~ \ref{lab:snak:table-reqt}.""",
    ". Om inte redan ingår bland obl. krav enl." -> ". Unless already among the mandatory requirements according to",
    "Kontextparameter i snake-labben" -> "Context parameters in the snake lab",
    "Läs om muntan i kompendiet." -> "Read about the oral exam in the compendium.",
    """Gör minst en extenta som om det vore \Alert{skarpt läge}:"""
      -> """Do at least one past exam as if it were \Alert{for real}:""",
    "Tentaperiod januari: Valfri tentamen för överbetyg." -> "January exam period: optional written exam for a higher grade.",
    // överskugga is used by BR both for name SHADOWING and member OVERRIDING; here it is overriding
    // (lect-w10-override, the rules for M1 in a supertype and M2 in a subtype), not "shadowed".
    """M2 får inte vara \code{private}. (En privat M1 ärvs inte alls, så den kan inte överskuggas.) Om M2 är \code{private[Y]} måste M1 vara \code{private[X]} där X är Y eller ligger inuti Y."""
      -> """M2 may not be \code{private}. (A private M1 is not inherited at all, so it cannot be overridden.) If M2 is \code{private[Y]}, M1 must be \code{private[X]} where X is Y or lies inside Y.""",

    // ── course-admin jargon, second sweep: the live units the first batch did not reach ─────────
    // Found by pairing every live sv line containing munta/tenta/extenta/obligatorisk with the same
    // line in the regenerated en mirror. Model renderings fixed here: "Mount" (munta), "Extend it"
    // (extenta), "verbal presentation", "sample in spoken word" (stickprov i muntabot), "Optional
    // registration" and "\textbf{Optional}. The labs are mandatory" (obligatorisk), "bonus points",
    // "cheat sheet" (snabbreferensen), "not for advanced courses" (överkurs), and Mon-Thu for ons-tors.
    // muntaträning is "oral practice" throughout, as in the three entries further up; resurstid is a
    // "help session", as in the resurtider entry further up. Keys from scratch/unit-probe.scala.
    "Obligatorisk muntaträning w04" -> "Mandatory oral practice w04",
    "Obligatorisk muntaträning w08--w10" -> "Mandatory oral practice w08--w10",
    "Denna vecka är det obligatoriskt att göra muntaträning" -> "This week oral practice is mandatory",
    "Verifiera att du förstått med stickprov i muntabot:" -> "Verify your understanding with spot checks in muntabot:",
    """Redovisning av din muntaträning \Alert{på resurstid}:"""
      -> """Present your oral practice \Alert{at a help session}:""",
    "Någon gång på resurstid vecka w08--w10 ska du göra minst en muntaträning på samma sätt som i lp1:"
      -> "At a help session some time in weeks w08--w10 you must do at least one oral practice, in the same way as in study period 1:",
    "Om du redovisar muntaträning i läsvecka N ska redovisningen omfatta minst till och med läsvecka N-1"
      -> "If you present oral practice in week N, it must cover at least up to and including week N-1",
    // the unit starts inside \Alert{...}; the model left it half Swedish
    """Obligatorisk} närvaro på alla \Alert{labbtider} tills alla obligatoriska moment är avklarade!"""
      -> """Mandatory} attendance at all \Alert{lab sessions} until all mandatory parts are completed!""",
    """Obligatorisk} \textbf{Muntaträning} ska vara genomförd senast denna vecka."""
      -> """Mandatory} \textbf{oral practice} must be completed by this week at the latest.""",
    """Med anledning av AI-genombrottet vintern 2026: Ökat fokus på din \Emph{individuella förmåga} och \Alert{kontinuerlig verifiering} av din utveckling. ''Muntaträning'' (erbjuds varje vecka, formell uppföljn. w04, w08)"""
      -> """Due to the AI breakthrough in winter 2026: increased focus on your \Emph{individual ability} and \Alert{continuous verification} of your progress. ''Oral practice'' (offered every week, formal follow-up w04, w08)""",
    """W14: Munta \hfill På schematider endast ons-tors."""
      -> """W14: Oral exam \hfill At scheduled times, Wed--Thu only.""",
    "Du ber handledare att få göra muntligt prov på samma sätt som du tidigare bett om att få redovisa labbar. Munta sker på plats i datorsal."
      -> "You ask a teaching assistant to take the oral exam, in the same way as you previously asked to present labs. The oral exam takes place on site in the computer lab.",
    "Gör den valfria tentan!" -> "Take the optional written exam!",
    """Alla} som kan \& vill uppmuntras göra den valfria tentan!"""
      -> """Everyone} who can \& wants to is encouraged to take the optional written exam!""",
    "Tentan liknar de extentor som finns på kurshemsidan." -> "The exam is similar to the past exams on the course web page.",
    "Tentan är på plats och skrivs med papper och penna." -> "The exam is held on site and written with pen and paper.",
    """Läs igenom \Alert{hela} tentan först.""" -> """Read through the \Alert{whole} exam first.""",
    "Du måste träna mycket på denna del i förväg för att ha god chans att plocka många poäng, se extentor."
      -> "You must practise this part a lot in advance to have a good chance of scoring many points, see the past exams.",
    """Ny examination} från 2021: muntligt prov + valfri tenta"""
      -> """New examination} from 2021: oral exam + optional written exam""",
    """Tentamen}: Valfri för överbetyg.""" -> """Written exam}: Optional, for a higher grade.""",
    "Du måste vara godkänd på alla obligaotriska moment för att få tenta." -> "You must have passed all mandatory parts to take the exam.",
    "Du måste vara godkänd på obligatoriska moment för att få tentera." -> "You must have passed the mandatory parts to take the exam.",
    "Tentan görs med papper, penna och snabbreferensen som enda hjälpmedel."
      -> "The exam is written with pen and paper, with the quick reference as the only aid.",
    """Därför ska du visa dina kodkunskaper på munta och tenta med \Alert{penna och papper}."""
      -> """Therefore you show your coding skills in the oral exam and the written exam with \Alert{pen and paper}.""",
    "Gör en extenta." -> "Do a past exam.",
    // the splitter ends a unit at the abbreviation "enl.", so this sentence arrives as two units
    "Anmälan enl." -> "Register according to",
    "LTH:s normala rutiner." -> "LTH's normal procedures.",
    "OBS!" -> "NOTE!", // the model said "WARNING!"
    """Obligatorisk anmälan} i LTH:s ordinarie tentasystem."""
      -> """Mandatory registration} in LTH's regular exam system.""",
    """Obligatorium}. Laborationerna är obligatoriska och en viktig del av kursens examination."""
      -> """Mandatory}. The labs are mandatory and an important part of the course examination.""",
    "Denna symbol visar att uppgiften är allmänbildande, men överkurs och kommer ej på tentamen."
      -> "This symbol shows that the exercise is good general knowledge, but beyond the course, and will not be on the exam.",
    "I muntaträningen för varje vecka ingår att i dialog med handledare visa att du självständigt med papper och penna kan skriva kod, t.ex. med en funktion eller algoritm, som illustrerar veckans grundläggande koncept. Om det år något du tycker är speciellt svårt så får du hjälp på resurtid att göra en plan för vilka övningar du behöver träna mer på."
      -> "In the oral practice each week you show a teaching assistant, in dialogue, that you can independently write code with pen and paper, e.g. a function or an algorithm, that illustrates the week's basic concepts. If there is something you find particularly hard, you get help at a help session to make a plan for which exercises you need to practise more.",
    """I \textbf{muntaträningen} för varje vecka ingår att i dialog med handledare visa att du självständigt med papper och penna kan skriva kod, t.ex. med en funktion eller algoritm, som illustrerar veckans grundläggande koncept."""
      -> """In the \textbf{oral practice} each week you show a teaching assistant, in dialogue, that you can independently write code with pen and paper, e.g. a function or an algorithm, that illustrates the week's basic concepts.""",

    // ── överskugga by context: member OVERRIDING vs name SHADOWING (2026-11-29) ────────────────
    // BR uses överskugga for both. The model mostly got overriding right, but rendered it as
    // "overshadow" or "overload" around equals/hashCode/run, called the overriding rules "shadowing
    // rules", and INVERTED the Any comment ("får överskuggas" = may be overridden, it said "should not
    // be overshadowed"). Name shadowing (w02 local names) is "shadow", not "overshadow". The w04
    // Mullvad/Mask shadowing units are left to Hans's open mullvad PRs, which rework that text.
    """Du kan i dina egna klasser överskugga \code{equals} med en din egna definition av vad likhet ska innebära."""
      -> """You can override \code{equals} in your own classes with your own definition of what equality should mean.""",
    // "också om" = "also if"; the model said "even if"
    """Du \Alert{måste} alltid överskugga \code{hashCode} också om du överskuggar \code{equals} annars funkar inte gurksamlingar (lång story ...)"""
      -> """You \Alert{must} always override \code{hashCode} too if you override \code{equals}, otherwise collections of cucumbers do not work (long story ...)""",
    "Om du överskuggar equals vill du nog börja med" -> "If you override equals, you probably want to start with",
    "När man konstruerar ett objektorienterat språk gäller det att man definierar sunda överskuggningsregler vid arv. Detta är förvånansvärt knepigt."
      -> "When designing an object-oriented language, it is important to define sound overriding rules for inheritance. This is surprisingly tricky.",
    "metoder som får överskuggas" -> "methods that may be overridden", // code comment in lect-w06-matching
    "Överskugga equals vid arv." -> "Override equals with inheritance.",
    "Känna till reglerna som gäller vid överskuggning av olika sorters medlemmar."
      -> "Know the rules that apply when overriding different kinds of members.",
    """Vill man att tråden ska göra något vettigt får man överskugga \code{run} med det man vill ska göras."""
      -> """If you want the thread to do something useful, you override \code{run} with what you want done.""",
    """Om man överskuggar den befintliga metoden \code{equals} så kommer metoden \code{==} att fungera annorlunda."""
      -> """If you override the existing method \code{equals}, the method \code{==} will behave differently.""",
    """Till exempel måste man även överskugga en metod vid namn \code{hashCode} om man överskuggar \code{equals}, eftersom dessa båda används gemensamt av effektivitetsskäl för att skapa den interna lagringen av objekten i vissa samlingar."""
      -> """For example, you must also override a method named \code{hashCode} if you override \code{equals}, since the two are used together, for efficiency, to build the internal storage of the objects in some collections.""",
    """Hur märker man ovan att den överskuggade \code{equals} medför att \code{==} nu ger innehållslikhet?"""
      -> """How can you tell above that the overridden \code{equals} makes \code{==} test structural equality?""",
    """I uppgift \ref{task:equals:Complex} får du prova på att följa det fullständiga receptet i 8 steg för att överskugga en \code{equals} enligt konstens alla regler."""
      -> """In task \ref{task:equals:Complex} you get to try following the complete 8-step recipe for overriding \code{equals} by the book.""",
    // the model said "You need to override \code{override}"
    """Det krävs \code{override} om du vill ge en ärvd medlem en \emph{annan} implementation i subtypen, om denna medlemmen redan \emph{har} en implementation i supertypen."""
      -> """You need \code{override} if you want to give an inherited member a \emph{different} implementation in the subtype, when that member already \emph{has} an implementation in the supertype.""",
    // this solution text stayed entirely Swedish in the English edition
    """I de första 3 raderna sker samma som i deluppgift \textit{a}. När nu dessa jämförelser görs mellan \ifswedish\code{Gurka}\else\code{Cucumber}\fi-objekten så överskuggas \code{Any.equals} av den \code{equals} som är specificerad för just \ifswedish\code{Gurka}\else\code{Cucumber}\fi. Eftersom båda objekten \code{g1} jämförs med också är av typen \ifswedish\code{Gurka}\else\code{Cucumber}\fi{} så matchar den med \ifswedish\code{case that: Gurka}\else\code{case that: Cucumber}\fi. Denna i sin tur jämför vikterna hos de båda gurkorna och returnerar en \code{Boolean} huruvida de är lika eller inte, vilket de i båda fallen är."""
      -> """In the first 3 lines the same happens as in subtask \textit{a}. When these comparisons are now made between the \ifswedish\code{Gurka}\else\code{Cucumber}\fi{} objects, \code{Any.equals} is overridden by the \code{equals} specified for \ifswedish\code{Gurka}\else\code{Cucumber}\fi. Since both objects that \code{g1} is compared with are also of type \ifswedish\code{Gurka}\else\code{Cucumber}\fi{}, it matches \ifswedish\code{case that: Gurka}\else\code{case that: Cucumber}\fi. This in turn compares the weights of the two cucumbers and returns a \code{Boolean} telling whether they are equal or not, which they are in both cases.""",
    // name SHADOWING, not overriding
    """Lokala namn \Alert{överskuggar} namn i yttre block om samma."""
      -> """Local names \Alert{shadow} names in outer blocks with the same name.""",
    // ── w06-patterns-lab: the blockbattle lab called its two creatures six different things ──────
    // `blockmullvad` and `blockmask` are the whole subject of this lab, and the model renamed them
    // per unit: block mole, blockmole, snail, block comment, block sediment, and bare block. `mask`
    // is Swedish for WORM and was read as the English word, giving "block masks". Nothing caught it:
    // every rendering is fluent English and none is Swedish, so neither the fallback count nor the
    // orphan count nor the Swedish percentage can move. Found by invariants.scala I9 (#1030), which
    // compares prose against the terms CodeGlossary ratifies -- here Mullvaden -> TheMole.
    //
    // The English is NOT invented here: line 37 of this file is BR's own hand-clamped caption, and it
    // says "block worms" and "block moles". The lab and label names he already anglicised in the
    // SWEDISH source (`\code{blockmole}`, `\ref{lab:blockmole:task:blockworm}`) fix the solid form for
    // identifiers; prose uses the two-word form, as the caption does.
    //
    // Whole-unit keys from scratch/unit-probe.scala blocks 21-99, `clean:` lines verbatim. Two are
    // worth a second look when editing: the `blockmaskar` item ENDS mid-sentence at `uppg.` because
    // the unit splits at the following \ref, and the picture unit spans TWO source lines, so its key
    // carries a real newline.
    """Du ska utveckla ett spel för två spelare som sitter vid samma tangentbord, där den vänstra spelaren styr en blockmullvad med tangenterna A,S,D,W, och den högra spelaren styr en annan blockmullvad med piltangenterna."""
      -> """You are to develop a game for two players sitting at the same keyboard, where the left player controls one block mole with the keys A,S,D,W, and the right player controls another block mole with the arrow keys.""",
    """I bilden till vänster ser du hur spelet kan se ut. Det finns en ljusbrun och en mörkbrun mullvad. Poängräkningen visas överst i himlen. Det finns fyra rosa blockmaskar (se uppgift \ref{lab:blockmole:task:blockworm} i laboration \code{blockmole}) som mullvadarna tävlar om att försöka fånga. När en blockmask teleporterar sig till en ny slumpmässig position lämnar den jord efter sig. När en mullvad gräver sig upp till gräsytan blir det hål i gräset.
Det ger poäng att gräva tunnlar och att fånga blockmaskar."""
      -> """In the picture on the left you see what the game can look like. There is a light brown and a dark brown mole. The score is shown at the top of the sky. There are four pink block worms (see task \ref{lab:blockmole:task:blockworm} in lab \code{blockmole}) that the moles compete to catch. When a block worm teleports to a new random position it leaves soil behind it. When a mole digs its way up to the grass surface, holes appear in the grass.
Digging tunnels and catching block worms give points.""",
    """Varje mullvad rör sig i sin aktuella riktning tills användaren ändrar riktning genom att trycka på ''sin'' motsvarande knapp, t.ex. W eller pil-upp."""
      -> """Each mole moves in its current direction until the user changes direction by pressing ''its'' corresponding key, e.g. W or arrow-up.""",
    """Då en mullvad går i mörkbrun jord ska ljusbruna tunnlar grävas."""
      -> """When a mole moves through dark brown soil, light brown tunnels should be dug.""",
    """Då en blockmullvad når fönstrets kant eller himlen ska dess riktning reverseras."""
      -> """When a block mole reaches the edge of the window or the sky, its direction should be reversed.""",
    """Det ska finnas lagom många blockmaskar (se labb \code{blockmole} uppg."""
      -> """There should be a reasonable number of block worms (see lab \code{blockmole} task""",
    """Blockmullvadarna ska även ha ett attribut som representerar hälsan, t.ex. ett numeriskt värde mellan 0 och 100. Hälsan ska försvagas något när man gräver tunnlar. Hälsan ska synas i spelfönstret, t.ex. som en sekvens med röda block i himlen som indikerar andelen av maxhälsan för resp. spelare."""
      -> """The block moles should also have an attribute representing health, e.g. a numeric value between 0 and 100. Health should weaken somewhat when digging tunnels. Health should be visible in the game window, e.g. as a sequence of red blocks in the sky indicating the proportion of maximum health for each player.""",
    """Att fånga blockmask ska påverka poäng och/eller hälsa."""
      -> """Catching a block worm should affect points and/or health.""",
    """Det ska vid spelstart gå att välja namn på respektive blockmullvad och namnet ska synas i spelet vid poängutskriften."""
      -> """At the start of the game it should be possible to choose a name for each block mole, and the name should be visible in the game beside the score.""",
    """Om en blockmullvad fångar en blockmask ska dess grävhastighet öka."""
      -> """If a block mole catches a block worm, its digging speed should increase.""",
    """Om en blockmullvad krockar med en annan blockmullvad ska något hända, t.ex. att dess riktning reverseras."""
      -> """If a block mole collides with another block mole, something should happen, e.g. that its direction is reversed.""",
    """Nedan finns exempelvis en funktion som ger bakgrundsfärgen för en viss y-koordinat, vilken är användbar när du ska återställa bakgrunden efter att en mullvad har flyttat sig."""
      -> """Below there is, for example, a function that gives the background colour for a given y-coordinate, which is useful when you need to restore the background after a mole has moved.""",
    """För att slippa mullvadsflimmer kan du ''\emph{rita först -- sudda sen}'' enligt nedan.\footnote{Inom spelutveckling använder man oftast istället så kallad \emph{double buffering} (eller till och med \emph{triple buffering}) för att få helt flimmerfri grafik."""
      -> """To avoid mole flicker you can ''\emph{draw first -- erase afterwards}'' as below.\footnote{In game development one usually instead uses so-called \emph{double buffering} (or even \emph{triple buffering}) to get completely flicker-free graphics.""",
    // The last one, and the only CODE comment among them: lect sketch at :191. Its code-cache row
    // (translate-code-cache.tsv:1356) translated the sentence but left the noun -- "change direction
    // for resp. mullvad" -- so the creature stayed Swedish inside a comment while the prose around it
    // became English. `resp.` is the Swedish abbreviation for `respektive`, which is "each" here, not
    // an English "resp.". An override beats the cache row, so no cache edit is needed.
    """ändra riktning på resp. mullvad""" -> """change direction for each mole""",
    // ── lect-w03-functions: sentences translated ONLY inside their emphasis ────────────────────
    // A recognisable failure, and the same one that hit the w05 primärkonstruktor slide: a unit dense
    // with inline \Alert{}/\Emph{} falls back, but the emphasis children are translated on their own,
    // so the slide prints a SWEDISH sentence with English words in the highlighted spots --
    //   "Om en funktion \Emph{declared} \Alert{with} tom parameterlista så \emph{shall} den ..."
    // It reads as a typesetting accident rather than as missing translation, and no gate sees it: the
    // unit is a fallback, which the ratchet counts but never names, and the result is not an orphan.
    // English supplied by Hans from the built pdf; the emphasis structure is preserved span for span.
    """Namngivna argument går fint att \Alert{kombinera} med defaultargument."""
      -> """Named arguments can be easily \Alert{combined} with default arguments.""",
    """Om en funktion \Emph{deklareras} \Alert{med} tom parameterlista \code{()} så \emph{ska} den \Emph{anropas} \Alert{med} tom parameterlista."""
      -> """If a function is \Emph{declared} \Alert{with} an empty parameter list \code{()} then it \emph{must} be \Emph{called} \Alert{with} an empty parameter list.""",
    """En äkta funktion har \Alert{inga sidoeffekter}, t.ex. utskrift, skriva/läsa filer,  eller uppdateringar av variabler \Alert{synliga utanför} funktionen."""
      -> """A pure function has \Alert{no side effects}, e.g. printing, writing/reading files,  or updates of variables \Alert{visible outside} the function.""",
    // "pure", not "true": the slide two bullets above this one glosses the term itself as
    // \Emph{äkta} \Eng{pure}, and the mirror says "pure function" in nine other places. The first
    // version of this entry said "true function" and so contradicted its own slide.
    // NB `äkta` carries a second sense in w03 that is NOT purity -- `äkta värden` below means
    // functions are first-class VALUES -- so the two are deliberately rendered differently.
    """Funktioner är \emph{äkta värden} i Scala%\footnote{I likhet med t.ex. Javascript, men till skillnad från t.ex. Java.}
. Det betyder att variabler kan ha funktioner som värden och funktionsvärden kan vara argument till funktioner som har funktionsparametrar."""
      -> """Functions are \emph{first-class values} in Scala%\footnote{Like e.g. Javascript, but unlike e.g. Java.}
. This means that variables can have functions as values and function values can be arguments to functions that have function parameters.""",

    // ── chapter 2, the same emphasis-only failure in two more places ───────────────────────────
    // lect-w02-codestruct:125 printed "stores data in variables, so-called \Emph{attributet}" -- the
    // sentence translated and the emphasised word did not, the mirror image of the w03 slides above.
    // ⚠ brace-unbalanced BY DESIGN: the unit ENDS inside \Emph{...}, so the key has no closing brace
    // and the value must not add one.
    """sparar data i variabler, s.k. \Emph{attribut"""
      -> """stores data in variables, so-called \Emph{attributes""",
    // w02-programs-exercise-goals:5 had only the verb translated: "Kunna create the collections ...".
    """Kunna skapa samlingarna Range, Array och Vector med heltal och strängar."""
      -> """Be able to create the collections Range, Array and Vector with integers and strings.""",

    // w01-intro-exercise:1765, 1773. The model had translated the surname afresh in each unit, giving
    // "Kim Code magician" -- two English words, and a different rendering per unit.
    // ANGLICISED to `Kim Codemagician` (BR on #993): invented surnames are anglicised and gender
    // neutral, which SUPERSEDES the keep-it-Swedish precedent I argued from `Finkodare` on #1032. The
    // name is coined and descriptive rather than a real Swedish surname, so it translates like the
    // rest of the invented vocabulary; `Finkodare` itself is now `Finecoder` in #1061.
    // TWO keys because `\\\code{Math.multiplyExact}` splits the first sentence: the unit ends at `att`.
    // Both taken from scratch/unit-probe.scala's `clean:` line.
    "Kim Kodmagiker tycker att"
      -> "Kim Codemagician thinks that",
    "Hjälp Kim Kodmagiker att lägga till fler operatorer på värden av typen \\code{Int}, som gör att det även går att använda \\code{Math.subtractExact} och \\code{Math.addExact} smidigt."
      -> "Help Kim Codemagician add more operators to values of type \\code{Int}, so that \\code{Math.subtractExact} and \\code{Math.addExact} can also be used conveniently.",

    // ── `äkta värden` is FIRST-CLASS VALUES (BR on #993) ────────────────────────────────────────
    // The sense here is not purity -- `äkta funktion` is the pure one, rendered "pure function" --
    // but that functions ARE values: assignable, passable, returnable. The glossary already pairs
    // the English with `förstklassiga värden`, so this follows the term that exists rather than a
    // new one. The four units below are every remaining site BR listed.
    //
    // Two of them were not merely off-term. `lect-w03-functions:395` rendered "A function is a
    //   \Alert{actual value}." -- wrong article, and a double space where \Alert{} was restored.
    // `w03-functions-exercise-goals:9` rendered "functions that RETURN actual values", which is a
    //   different claim from "functions AS values" and would teach the wrong thing.
    "Funktioner är äkta värden i Scala"
      -> "Functions are first-class values in Scala",
    "En funktion är ett \\Alert{äkta värde}."
      -> "A function is a \\Alert{first-class value}.",
    // one key, three files: lect-w03-functions:61 and :858, and lect-wjava-body:390
    "funktioner som äkta värden"
      -> "functions as first-class values",
    "Kunna använda funktioner som äkta värden."
      -> "Be able to use functions as first-class values.",
    // ── Match.scala / Switch.java must print the same thing ───────────────────────────────────
    // The Java appendix sets these two side by side, a Scala `match` against a Java `switch`, as a
    // direct comparison. Their default branches hold the same Swedish, `är mindre gott...`, and the
    // cache translated it twice, differently:
    //   translate-code-cache.tsv:7     $favorite är mindre gott...  -> "$favorite is not so great..."
    //   translate-code-cache.tsv:1362  är mindre gott...            -> "is not as good..."
    // So the comparison showed two programs printing different text for identical code. Unified on
    // TASTY (BR on #993: `gott` is food), with the matching Switch.java cache rows (`är gott!`,
    // `är mindre gott...`, `mycket gott!`) moved from good to tasty in translate-code-cache.tsv.
    """$favorite är mindre gott...""" -> """$favorite is less tasty...""",
    // ── chapter 5 (w05 classes), read off the 2026-11-27 pdf ─────────────────────────────────────
    // 5.1.23. "With \Emph{Default argument} we can offer ..." — the emphasised term was translated as
    // an isolated fragment and came back capitalised like a heading, mid-sentence. Also pluralised:
    // the Swedish compound `default-argument` is generic, and English needs the plural to read.
    "Med \\Emph{default-argument} kan vi erbjuda \\Emph{alternativa} sätt att direktinstansiera."
      -> "With \\Emph{default arguments} we can offer \\Emph{alternative} ways to instantiate directly.",

    // 5.1.29 + 5.1.30 are ONE unit: `oföränderliga attribut` was capitalised mid-sentence (same
    // isolated-fragment effect as above, "Immutable attributes"), and the footnote lost BOTH
    // separators around \Alert{inte} — the reader met "so\Alert{not}instance-private" as one word.
    // The footnote is part of the unit (it is masked whole only when it has no prose of its own).
    "Klassparametrar blir automatiskt publika\\footnote{alltså \\Alert{inte} instansprivata som i vanliga klasser.} oföränderliga attribut och du slipper alltså skriva \\code{val}."
      -> "Class parameters automatically become public\\footnote{so \\Alert{not} instance-private as in ordinary classes.} immutable attributes, so you do not have to write \\code{val}.",

    // 5.1.34, two bullets on the same slide. `ett \Alert{undantag}` got the wrong article because the
    // article sits outside the emphasis span and the noun inside it ("a \Alert{exception}"), and
    // `\Alert{buggar}` lost its plural the same way ("a common cause of \Alert{bug}"). Both are the
    // exposed-emphasis tier translating the span's inner text without the surrounding grammar.
    "Om du försöker referera till instansmedlemmar med punktnotation genom en referens som är \\code{null} kastas ett \\Alert{undantag} \\code{NullPointerException}."
      -> "If you try to refer to instance members with dot notation through a reference that is \\code{null}, an \\Alert{exception} \\code{NullPointerException} is thrown.",
    "Oförsiktig användning av \\code{null} är en vanlig källa till \\Alert{buggar}, som kan vara svåra att hitta och fixa."
      -> "Careless use of \\code{null} is a common source of \\Alert{bugs}, which can be hard to find and fix.",

    // 5.1.44, the JPerson slide heading. Rendered fully Swedish: its cache row is an IDENTITY row
    // (sv == en), so it is a cache HIT and neither ratchet sees it — the #983 hole. The key is
    // brace-unbalanced BY DESIGN: the unit STARTS inside \Emph{...}, so the opening \Emph{ is peeled
    // into the lead and the key carries the closing brace, which the value must supply too. Taken
    // verbatim from the `clean:` line of scratch/unit-probe.scala, not from the .tex.
    """Indirekt} access av \Alert{privata} attribut:"""
      -> """Indirect} access to \Alert{private} attributes:""",

    // 5.2.2 Task 8. Whole unit Swedish. The key spans a REAL NEWLINE (between `polära koordinater`
    // and its \footnote), which is why it is triple-quoted here — unit-probe prints that newline as ⏎.
    // The English edition now links the English Wikipedia articles (w05-classes-exercise:500; this
    // entry used to keep the sv.wikipedia targets and leave that choice open).
    """Du ska skapa en oföränderlig case-klass \code{Point} som kan representera en koordinat både med ''vanliga'' kartesiska koordinater\footnote{\url{https://sv.wikipedia.org/wiki/Kartesiskt_koordinatsystem}} och med polära koordinater
\footnote{\url{https://sv.wikipedia.org/wiki/Pol\%C3\%A4ra\_koordinater}}. Sedan ska du använda denna klass för att skapa regelbundna polygoner med en oföränderlig case-klass \code{Polygon}."""
      -> """You will create an immutable case class \code{Point} that can represent a coordinate using both ''ordinary'' Cartesian coordinates\footnote{\url{https://en.wikipedia.org/wiki/Cartesian_coordinate_system}} and polar coordinates
\footnote{\url{https://en.wikipedia.org/wiki/Polar_coordinate_system}}. You will then use this class to create regular polygons with an immutable case class \code{Polygon}.""",

    // ── 5.2.3 Task 12: one person, four names ────────────────────────────────────────────────────
    // ANGLICISED to `Kim Codesavvy` (BR on #993: invented surnames are anglicised and gender
    // neutral). This SUPERSEDES the earlier reasoning here, which argued the surname should stay
    // Swedish from the `Finkodare` precedent I set on #1032 -- `Finkodare` itself is now `Finecoder`.
    // The defect being fixed is unchanged, and it is the reason a single ratified spelling matters:
    // the model translated the surname afresh in each of the four units, giving the reader four
    // different people: Kim Codecraft, Kim Kodkunnigs, Kim Code, Kim Coding. The third is worse than
    // inconsistent — `använder Kim Kodkunnig` came back as
    // "does Kim Codeuse a companion object", i.e. the VERB was absorbed into the surname and the
    // sentence lost its predicate. Per-unit drift of a coined name is the #1038 pattern.
    // All four keys hit compendium/modules/{w05,old}-classes-exercise.tex, which carry the same prose.
    "Kim Kodkunnig skapade för länge sedan denna klass som används på många ställen i befintlig kod:"
      -> "Kim Codesavvy created this class long ago, and it is used in many places in existing code:",
    "Vad händer om du försöker instansiera Kim Kodkunnigs klass direkt med nyckelordet \\code{new}?"
      -> "What happens if you try to instantiate Kim Codesavvy's class directly with the keyword \\code{new}?",
    "Varför använder Kim Kodkunnig ett kompanjonsobjekt med en fabriksmetod? Vilka accessregler gäller mellan ett kompanjonsobjekt och klassen med samma namn?"
      -> "Why does Kim Codesavvy use a companion object with a factory method? What access rules apply between a companion object and the class with the same name?",
    // TWO keys, not one: the splitter breaks this \Subtask at the sentence boundary (the
    // placeholder-dense sentence split), so an override fusing both sentences matches nothing. Caught
    // as a +1 orphan; the lesson is the one already written at the top of this file -- copy the key
    // from unit-probe's `clean:` line and do not extend it from the .tex.
    "Hjälp Kim Kodkunnig att ändra attributrepresentationen så att det oföränderliga tillståndet utgörs av en 2-tupel \\code{val p: (Int, Int)} i stället."
      -> "Help Kim Codesavvy change the attribute representation so that the immutable state consists of a 2-tuple \\code{val p: (Int, Int)} instead.",
    // The second sentence also DROPPED the quotes around ''utsidan'' ("from the outside just as
    // before"), which are BR's own scare quotes on an informal term.
    "Befintlig kod ska inte behöva ändras och klassen \\code{Point} ska bete sig från ''utsidan'' precis som innan."
      -> "Existing code must not need to change, and the class \\code{Point} must behave from the ''outside'' exactly as before.",

    // 5.2.3 Task 11. `Sedan` is the car BODY STYLE (`Bil("Sedan")`), spelled the same as the Swedish
    // adverb `sedan` ("then", or "since" in a time phrase). Translated out of context it was cached as
    // `Sedan -> Since` (translate-code-cache.tsv:602) and the English reads `Car("Since")`. Which
    // adverb the cache picked is beside the point: this occurrence is not an adverb at all, and the
    // English of the datum IS the Swedish. So the override is deliberately an IDENTITY one — it pins
    // the literal against that cache row, which Overrides outrank. The `mask` -> "mask" false-friend
    // class. Only occurrence of the literal in the corpus (w05-classes-exercise.tex, four REPL lines).
    "Sedan" -> "Sedan",

    // 5.1.44, the comment in compendium/examples/JPerson.java. No åäö and no Swedish stopword, so
    // Code.swedishish never offered it and NO cache row can exist for it — it is reachable only
    // through `alsoTranslate = Translate.overrides.contains`, which Main.scala already passes for
    // mirrored .scala/.java. That gate is why this is an Overrides entry and not a cache fix.
    "namnkrock fixas med this" -> "name clash is fixed with this",

    // 5.2.2 Task 3. `Punkt` is a CLASS NAME, and the model translated it in prose: "The class Point
    // from the previous task". No `Point` exists at that point in the chapter -- the previous task
    // declares `class Punkt`, and `case class Point` only arrives five tasks later -- so the cross
    // reference dangles. Same defect as Kim Kodkunnig above: a proper noun translated in prose while
    // the code keeps the Swedish spelling.
    // The entry still exists because the model translating a class name in prose is a defect whichever
    // spelling is right -- an untracked rendering drifts again the next time the cache is refreshed.
    // Its VALUE is now `Pt` (BR on #993, 2026-12-09; was `Coord` from 2026-12-06), matching the
    // `Punkt` -> `Pt` glossary entry, which reaches the pipe-delimited quiz rows (`\code|Punkt.x|`)
    // since #1024. The two
    // MUST move together: a renamed class under prose still saying `Punkt`, or the reverse, is the same
    // dangling cross-reference pointing the other way.
    "Klassen Punkt i föregående uppgift är inte så smidig att använda eftersom man först \\emph{efter} instansiering kan ge attributen \\code{x} och \\code{y} de koordinatvärden man önskar och detta måste ske med explicita tilldelningssatser."
      -> "The class Pt in the previous task is not very convenient to use, because only \\emph{after} instantiation can you give the attributes \\code{x} and \\code{y} the coordinate values you want, and that has to be done with explicit assignment statements.",

    // ── chapter 2 (w02), lines the Swedish gauge missed or the model garbled ──────────────────────
    // lect-w02-codestruct:100-105, the collection list. Each item is `\texttt{...}` + a unit that
    // starts with the comma, and the model dropped the comma and the article: the page read
    // "immutable.Vectora sequence" and "scala.Arraya mutable sequence that not can change size".
    """, sekvens med snabb access \Alert{överallt}."""
      -> """, a sequence with fast access \Alert{everywhere}.""",
    """, sekvens med snabb access \Alert{i början}."""
      -> """, a sequence with fast access \Alert{at the beginning}.""",
    """, \texttt{scala.collection.\Alert{mutable}.\Emph{Set}}, mängd med unika element; ej i sekvens men snabb innehållstest."""
      -> """, \texttt{scala.collection.\Alert{mutable}.\Emph{Set}}, a set of unique elements; not a sequence, but fast membership test.""",
    """, \texttt{scala.collection.\Alert{mutable}.\Emph{Map}}, mängd med par av nyckel \& tillhörande värde, snabb access via nyckel."""
      -> """, \texttt{scala.collection.\Alert{mutable}.\Emph{Map}}, a set of pairs of a key \& its associated value, fast access via the key.""",
    """, förändringsbar sekvens kan ändra storlek."""
      -> """, a mutable sequence that can change size.""",
    """, förändringsbar sekvens som \Alert{inte} kan ändra storlek."""
      -> """, a mutable sequence that \Alert{cannot} change size.""",
    // lect-w02-codestruct:116 and :254, both left Swedish
    """elementen kan vara av \Alert{olika} typ"""
      -> """the elements can be of \Alert{different} types""",
    """I Scala kan man definiera \Alert{egna} kontrollstrukturer."""
      -> """In Scala you can define your \Alert{own} control structures.""",
    // lect-w02-codestruct:165, the comment on the indexing REPL; `platsnummer` itself is the
    // inline placeholder renamed to `index` in CodeGlossary (perFileId).
    "platsnummer räknas från noll"
      -> "index counts from zero",
    // lect-w02-codestruct:976-980, the abstraction mechanisms. The link TEXTS Klasser/Metoder/Paket
    // are href arguments, not units, so they are clamped in the .tex; these are the predicates,
    // which read "Klasser is 'building block' ... create objekt" (singular verb, Swedish link text).
    """är ''byggblock'' med kod som används för att skapa \href{https://sv.wikipedia.org/wiki/Objektorienterad_programmering\#Objekt}{objekt}, innehållande delar som hör ihop."""
      -> """are ''building blocks'' of code used to create \href{https://en.wikipedia.org/wiki/Object_\%28computer_science\%29}{objects}, containing parts that belong together.""",
    """är funktioner som finns i klasser/objekt och används för att lösa specifika uppgifter."""
      -> """are functions that live in classes/objects and are used to solve specific tasks.""",
    """används för att skapa namnrymder och organisera maskinkod i en hierarkisk katalogstruktur."""
      -> """are used to create namespaces and to organise machine code in a hierarchical directory structure.""",
    // lect-w02-codestruct:1020. The Swedish lacks a verb after "och"; the English says what it means.
    """Paket  skapar namnrymder och i en hierarkisk struktur."""
      -> """Packages create namespaces in a hierarchical structure.""",
    // lect-w02-codestruct:578-586. The REPL sits INSIDE this unit, so the model saw it and left its
    // output Swedish ("Hej Scala!") under an input it had rendered "Hello Scala!". Code identifiers
    // stay Swedish in the value: the per-file renamer turns `hej.scala` into `hi.scala` afterwards,
    // as it already did. Key keeps the source's trailing spaces after `hej.scala` and `Hej Scala!`.
    """Kompilera och kör i terminalen:""" + "\n" + """\begin{REPL}""" + "\n" +
    """> scala run hej.scala """ + "\n" + """Compiling project (Scala 3.8.3, JVM (21))""" + "\n" +
    """Compiled project (Scala 3.8.3, JVM (21))""" + "\n" + """Hej Scala! """ + "\n" + """\end{REPL}""" + "\n" +
    """Samkör \Alert{alla} \code{.scala}-filer i \Emph{aktuell} katalog och \Alert{alla} underkataloger:"""
      -> ("""Compile and run in the terminal:""" + "\n" + """\begin{REPL}""" + "\n" +
          """> scala run hej.scala""" + "\n" + """Compiling project (Scala 3.8.3, JVM (21))""" + "\n" +
          """Compiled project (Scala 3.8.3, JVM (21))""" + "\n" + """Hello Scala!""" + "\n" + """\end{REPL}""" + "\n" +
          """Run \Alert{all} \code{.scala} files in the \Emph{current} directory and \Alert{all} its subdirectories:"""),
    // lect-w02-codestruct:609-613, same shape: the Code block is inside the unit and its no-åäö
    // comment `// notera * efter String` stayed Swedish (and gained 19 spaces of padding).
    """Skriv och spara nedan kod i filen \texttt{helloargs2.scala}""" + "\n" + """\begin{Code}""" + "\n" +
    """@main def hej(heltal: Int, resten: String*): Unit =  // notera * efter String""" + "\n" +
    """  for i <- 0 until heltal do println(resten(i))""" + "\n" + """\end{Code}""" + "\n" +
    """Kompilera och kör med programargument efter"""
      -> ("""Write and save the code below in the file \texttt{helloargs2.scala}""" + "\n" + """\begin{Code}""" + "\n" +
          """@main def hej(heltal: Int, resten: String*): Unit =  // note the * after String""" + "\n" +
          """  for i <- 0 until heltal do println(resten(i))""" + "\n" + """\end{Code}""" + "\n" +
          """Compile and run with program arguments after"""),
    // w02-programs-exercise-goals:6 and w02-programs-exercise:15 and :178, all left Swedish
    """Kunna indexera i en indexerbar samling, t.ex. Array och Vector."""
      -> """Be able to index into an indexable collection, e.g. Array and Vector.""",
    """Bekanta dig med VS Code, se appendix~\ref{appendix:compile}."""
      -> """Get familiar with VS Code, see appendix~\ref{appendix:compile}.""",
    """Ovan kod kan skrivas:"""
      -> """The code above can be written:""",
    // lect-w02-codestruct:66, the link text stayed Swedish: "A datastruktur is a structure ..."
    """En \href{https://sv.wikipedia.org/wiki/Datastruktur}{datastruktur} är en struktur för organisering av data som..."""
      -> """A \href{https://en.wikipedia.org/wiki/Data_structure}{data structure} is a structure for organising data that...""",
    // lect-w02-codestruct:69, half translated: "kan referred to till som en Whole, och"
    """kan \Emph{refereras} till som en \Alert{helhet}, och"""
      -> """can be \Emph{referred} to as a \Alert{whole}, and""",
    // w02-programs-exercise:535, the sumn subtask, left Swedish. `\code{sumn.scala}` and `\code{sumn}`
    // are the file and method names the reader types, so they stay as they are.
    """Skapa med hjälp av en editor filen \code{sumn.scala}. Implementera algoritmen SUM enligt den rättade pseudokoden och placera implementationen i en \code{@main}-annoterad metod med namnet \code{sumn}. Du kan skapa indata \code{n} till algoritmen med denna deklaration i början av din metod:"""
      -> """Using an editor, create the file \code{sumn.scala}. Implement the algorithm SUM according to the corrected pseudocode and put the implementation in a \code{@main}-annotated method named \code{sumn}. You can create the input \code{n} to the algorithm with this declaration at the beginning of your method:""",
    // w02-programs-lab-dod:28, :55, :58, :92 -- whole sentences the model returned untranslated
    // inside otherwise English paragraphs.
    """Svårighetsgraden är en uppskattning av hur svår varje uppgift är, på en skala från \diffinline{1} (enkel) till \diffinline{5} (mer komplicerad). Den påverkar inte om en uppgift är obligatorisk eller inte -- det framgår alltid av uppgiftsindelningen."""
      -> """The difficulty level is an estimate of how hard each task is, on a scale from \diffinline{1} (simple) to \diffinline{5} (more complex). It does not decide whether a task is mandatory or not -- that is always stated in the task breakdown.""",
    """Gör också uppgifterna i avsnittet \enquote{Förberedelser} \emph{innan} laborationen."""
      -> """Also do the tasks in the section \enquote{Preparations} \emph{before} the lab session.""",
    """De är begränsade i antal men erbjuder extremt snabb dataåtkomst -- upp till 100 gånger snabbare än arbetsminnet."""
      -> """They are few in number but offer extremely fast data access -- up to 100 times faster than the working memory.""",
    """För att skilja mellan när ett värde används direkt eller som en adress för att referera till ett annat värde, använder vi en asterisk (eller \enquote{stjärna}, \texttt{*}). Denna notation är inspirerad av programspråket C, där asterisk används för att hantera pekare."""
      -> """To distinguish between a value used directly and a value used as an address that refers to another value, we use an asterisk (or \enquote{star}, \texttt{*}). This notation is inspired by the programming language C, where the asterisk is used to handle pointers.""",

    // ── chapter 1 (w01), lines the Swedish gauge missed or the model garbled ──────────────────────
    // Keys copied from autotranslate/scratch/unit-probe.scala `clean:` output by a script.
    // lect-w01-intro:284, the link text stayed Swedish
    """Det finns många olika \href{https://en.wikipedia.org/wiki/Programming_paradigm}{programmeringsparadigm} (sätt att programmera på), till exempel:"""
      -> ("""There are many different \href{https://en.wikipedia.org/wiki/Programming_paradigm}{programming paradigms} (ways to program), for example:"""),
    // lect-w01-intro:433, the link text stayed Swedish
    """Alla värden, uttryck och variabler har en \href{https://sv.wikipedia.org/wiki/Datatyp}{\Emph{datatyp}}, t.ex.:"""
      -> ("""All values, expressions and variables have a \href{https://en.wikipedia.org/wiki/Data_type}{\Emph{data type}}, e.g.:"""),
    // lect-w01-intro:442, whole sentence and footnote left Swedish (brace-unbalanced by design: the unit ends inside \footnote)
    """Scala och Java är s.k. \href{https://sv.wikipedia.org/wiki/Typsystem}{\Emph{statiskt typade}} språk, vilket innebär att kontroll av typinformation sker vid kompilering \footnote{Andra språk, t.ex. Python och Javascript är \Emph{dynamiskt typade} och där skjuts typkontrollen upp till körningsdags"""
      -> ("""Scala and Java are so-called \href{https://en.wikipedia.org/wiki/Type_system}{\Emph{statically typed}} languages, which means that type information is checked at compile time \footnote{Other languages, e.g. Python and Javascript, are \Emph{dynamically typed}, and there the type check is postponed until run time"""),
    // lect-w01-intro:590, link to the Swedish Wikipedia
    """De fyra räknesätten skrivs ungefär som i matematiken, med samma evalueringsordning (\href{https://sv.wikipedia.org/wiki/Operatorprioritet}{wikipedia.org/wiki/operatorprioritet}):"""
      -> ("""The four arithmetic operations are written roughly as in mathematics, with the same order of evaluation (\href{https://en.wikipedia.org/wiki/Order_of_operations}{wikipedia.org/wiki/Order\_of\_operations}):"""),
    // lect-w01-intro:536, printed "Simpleidentifier"
    """Enkel} identifierare: t.ex."""
      -> ("""Simple} identifier: e.g."""),
    // lect-w01-intro:543
    """Operator}-identifierare, t.ex."""
      -> ("""Operator} identifier, e.g."""),
    // lect-w01-intro:552, printed "Alphabeticidentifierator"
    """Bokstavlig} identifierare:"""
      -> ("""Literal} identifier:"""),
    // lect-w01-intro:830, identity cache row
    """En sats har en \Alert{effekt}."""
      -> ("""A statement has an \Alert{effect}."""),
    // lect-w01-intro:906, "I andra språk is used"
    """I \href{https://en.wikipedia.org/wiki/Assignment_(computer_science)}{andra språk} används  t.ex."""
      -> ("""\href{https://en.wikipedia.org/wiki/Assignment_(computer_science)}{Other languages} use, for example:"""),
    // lect-w01-intro:1035, printed "whilestatements are good"
    """-sats: bra när man \Alert{inte vet hur många gånger} det kan bli."""
      -> (""" statement: good when you \Alert{do not know how many times} it will repeat."""),
    // lect-w01-intro:1040-1043, the Code block sits inside the unit; the quoted output now matches the code's English literal
    """-sats: bra när man \Alert{vill ange antalet repetitioner}:""" + "\n" + """\begin{Code}""" + "\n" + """for i <- 1 to 10 do println(s"gurka nr $i")""" + "\n" + """\end{Code}""" + "\n" + """Utläses: \textbf{för varje} $i$ som går från 1 till-och-med 10 skriv ''gurka nr $i$''"""
      -> (""" statement: good when you \Alert{want to give the number of repetitions}:""" + "\n" + """\begin{Code}""" + "\n" + """for i <- 1 to 10 do println(s"gurka nr $i")""" + "\n" + """\end{Code}""" + "\n" + """Reads as: \textbf{for each} $i$ that goes from 1 up to and including 10, write ''cucumber nr $i$''"""),
    // lect-w01-intro:1059 and :1064, "while-statement: parentheses but none do"
    """-sats: parenteser men inget"""
      -> (""" statement: parentheses but no"""),
    // lect-w01-dod-os:487, the placeholder names are clamped in the first column
    """Kopiera filen \texttt{orig} till \texttt{kopia}."""
      -> ("""Copy the file \texttt{orig} to \texttt{copy}."""),
    // lect-w01-dod-os:488
    """Skriv ut \texttt{fil} på skärmen, en sida i taget."""
      -> ("""Print \texttt{file} on the screen, one page at a time."""),
    // lect-w01-dod-os:489
    """Skriv ut en innehållsförteckning över katalogen \texttt{kat} (aktuell katalog om ingen katalog ges). \texttt{-l} skriv i ett längre format, \texttt{-a} skriv också ut punktfiler."""
      -> ("""Print a listing of the directory \texttt{dir} (the current directory if none is given). \texttt{-l} prints a longer format, \texttt{-a} also prints dot files."""),
    // lect-w01-dod-os:489, printed "Parentheses indicate"
    """Hakparenteserna indikerar att optionerna är valfria."""
      -> ("""The square brackets indicate that the options are optional."""),
    // lect-w01-dod-os:490
    """Döp om \texttt{fil1} till \texttt{fil2}. Om \texttt{fil2} är en katalog så flyttas filen till den katalogen."""
      -> ("""Rename \texttt{file1} to \texttt{file2}. If \texttt{file2} is a directory, the file is moved into that directory."""),
    // lect-w01-dod-os:500
    """Ändra aktuell katalog till \texttt{kat}. Utan argument blir det hemkatalogen (samma som \texttt{cd} \url{~})."""
      -> ("""Change the current directory to \texttt{dir}. Without an argument it becomes the home directory (same as \texttt{cd} \url{~})."""),
    // lect-w01-dod-os:501
    """Skapa underkatalogen \texttt{kat} i den aktuella katalogen."""
      -> ("""Create the subdirectory \texttt{dir} in the current directory."""),
    // lect-w01-dod-os:503
    """Tag bort \texttt{kat}. Man måste först ta bort alla filerna i katalogen."""
      -> ("""Remove \texttt{dir}. You must first remove all the files in the directory."""),
    // lect-w01-dod-os:566, printed "As which has three different rights"
    """Som vars har tre olika rättigheter:"""
      -> ("""Each of them has three different permissions:"""),
    // lect-w01-dod-os:569, printed "state to read"
    """(read) tillstånd att läsa"""
      -> ("""(read) permission to read"""),
    // lect-w01-dod-os:570, printed "write to state"
    """(write) tillstånd att skriva"""
      -> ("""(write) permission to write"""),
    // lect-w01-dod-os:571
    """(execute) tillstånd att exekvera program (för kataloger betyder \texttt{x} tillstånd att titta på innehållet i katalogen)"""
      -> ("""(execute) permission to execute programs (for directories, \texttt{x} means permission to look at the contents of the directory)"""),
    // lect-w01-dod-os:741-745, the Code block is inside the unit
    """Köra egna program:}""" + "\n" + """\begin{Code}[language=]""" + "\n" + """./programnamn""" + "\n" + """\end{Code}""" + "\n" + """{\SlideFontSmall Använd \texttt{./} för program i den aktuella katalogen, eftersom \texttt{.} inte ingår i \texttt{PATH}."""
      -> ("""Running your own programs:}""" + "\n" + """\begin{Code}[language=]""" + "\n" + """./programname""" + "\n" + """\end{Code}""" + "\n" + """{\SlideFontSmall Use \texttt{./} for programs in the current directory, since \texttt{.} is not in \texttt{PATH}."""),
    // w01-intro-exercise:465, task title printed "ifstatement."
    """Alternativ med \code{if}-sats och \code{if}-uttryck."""
      -> ("""Alternatives with \code{if} statements and \code{if} expressions."""),
    // w01-intro-exercise:1335-1336 (string interpolator task): printed s"Hej $name" and "placed in parentheses" for klammer (braces)
    """Variablernas namn ska föregås med ett dollartecken , t.ex. \code{s"Hej $namn"}.""" + "\n" + """Om man vill evaluera ett uttryck placeras detta inom klammer direkt efter dollartecknet, t.ex."""
      -> ("""The names of the variables must be preceded by a dollar sign, e.g. \code{s"Hello $name"}.""" + "\n" + """If you want to evaluate an expression, it is placed within curly braces directly after the dollar sign, e.g."""),
    // w01-intro-exercise:1624, task title printed "java.lang.Integerhexadecimal literals"
    """, hexadecimala litteraler, BigDecimal."""
      -> (""", hexadecimal literals, BigDecimal."""),
    // w01-intro-exercise:1709-1710, SOLUTION of task 33 (typeset in the solutions appendix), left Swedish
    """(Om du tycker att \code{$g%1.3f}""" + "\n" + """ser kryptiskt ut, så kan du trösta dig med att du nu får chansen att föra vidare ett anrikt arv från det urgamla språket C och den sägenomspunna funktionen \code{printf} till kommande generationer av invigda kodmagiker.)"""
      -> ("""(If you think that \code{$g%1.3f}""" + "\n" + """looks cryptic, you can console yourself that you now get the chance to pass on a rich heritage from the ancient language C and the legendary function \code{printf} to coming generations of initiated code wizards.)"""),
    // w01-intro-lab-dod:13, second half (starts inside the footnote, closes it)
    """Källkoden finns här: \url{https://github.com/lunduniversity/introprog-linux/}}, fortsättningsvis benämnt ILL."""
      -> ("""The source code is here: \url{https://github.com/lunduniversity/introprog-linux/}}, hereafter called ILL."""),
    // w01-intro-lab-dod:18
    """Vad menas med att \enquote{gå till} en katalog?"""
      -> ("""What does it mean to \enquote{go to} a directory?"""),
    // w01-intro-lab-dod:19
    """Att \enquote{gå till} en sökväg innebär att ändra ditt \texttt{working directory}. (ILL~1.7)"""
      -> ("""\enquote{Going to} a path means changing your \texttt{working directory}. (ILL~1.7)"""),
    // w01-intro-lab-dod:130
    """Tips}: I \code{nano} betyder~~\code{^} (den lilla \enquote{hatten}) Control-knappen (\code{CTRL}) på tangentbordet."""
      -> ("""Tip}: In \code{nano},~~\code{^} (the little \enquote{hat}) means the Control key (\code{CTRL}) on the keyboard."""),
    // w01-intro-lab-dod:147
    """Hantering av processer (ILL 3.3, 3.8)."""
      -> ("""Process management (ILL 3.3, 3.8)."""),

    // ── chapter 12 (w12), lines the Swedish gauge missed or the model garbled ─────────────────────
    // Prose keys copied from autotranslate/scratch/unit-probe.scala `clean:` output by a script;
    // the code comment/string keys are the trimmed literal content that Code.translate looks up.
    // w12-extra-exercise:229, the subtask and its footnote stayed Swedish
    """Klistra in objektet \code{courses} på sidan \pageref{lth-courses} i REPL.\footnote{Du kan ladda ner koden från:"""
      -> ("""Paste the object \code{courses} on page \pageref{lth-courses} into the REPL.\footnote{You can download the code from:"""),
    // w12-extra-exercise:613, left Swedish (the link after it is clamped)
    """Lösningsidé:} För alla index $i$: sök $minIndex$ för ''minsta'' strängen från plats $i$ till sista plats och byt plats mellan strängarna på plats $i$ och plats $minIndex$. Se även animering här:"""
      -> ("""Solution idea:} For every index $i$: find $minIndex$ of the ''smallest'' string from position $i$ to the last position, and swap the strings at position $i$ and position $minIndex$. See also the animation here:"""),
    // w12-extra-exercise:1089 (task title, also the solution heading), printed "Echoing execution"
    """Jämlöpande exekvering med \code{scala.concurrent.Future}."""
      -> ("""Concurrent execution with \code{scala.concurrent.Future}."""),
    // w12-extra-exercise:1097, printed "a coexisting execution"
    """Med en \code{Future} skapas jämlöpande exekvering som ''under huven'' använder ett ramverk som heter Akka\footnote{\url{http://akka.io/}}, skrivet i Scala och Java."""
      -> ("""A \code{Future} creates concurrent execution that ''under the hood'' uses a framework called Akka\footnote{\url{http://akka.io/}}, written in Scala and Java."""),
    // w12-extra-exercise:1100, printed "thread-pool compatible execution"
    """För att skapa jämlöpande exekvering med \code{Future} behöver man först göra import enligt nedan; då skapas ett exekveringssammanhang med trådpooler redo för användning."""
      -> ("""To create concurrent execution with \code{Future}, you first need to import as below; this creates an execution context with thread pools ready for use."""),
    // w12-extra-exercise:1173, printed "failing web servers" for slöa (slow)
    """För att simulera slöa webbservrar kan man ladda ner en sida via sajten"""
      -> ("""To simulate slow web servers, you can download a page via the site"""),
    // w12-extra-exercise:1176, \code{laddningar} is renamed to loads (CodeGlossary, this file only)
    """Försök, med ledning av hur \code{delay} beräknas, uppskatta hur lång tid du måste vänta i medeltal, i bästa fall, respektive värsta fall, innan du kan se första webbsidan i vektorn \code{laddningar} nedan?"""
      -> ("""Try, guided by how \code{delay} is computed, to estimate how long you have to wait on average, in the best case and in the worst case, before you can see the first web page in the vector \code{loads} below."""),
    // w12-extra-exercise:1252, SOLUTION of the Future download task (typeset in the solutions appendix): `seg` is renamed to slow (CodeGlossary, this file only)
    """Ladda data parallellt så att nedladdningen sker samtidigt, men det går olika snabbt pga metoden seg."""
      -> ("""Load the data in parallel so that the downloads happen at the same time, but at different speeds because of the method \code{slow}."""),
    // w12-assignment-photo:140, left Swedish
    """Tips:} Du har nytta av metoden \code{getBlue} i klassen \code{java.awt.Color}."""
      -> ("""Tip:} The method \code{getBlue} in the class \code{java.awt.Color} is useful here."""),
    // w12-assignment-photo:147, left Swedish
    """Kryptering.} Skapa ett filter \code{XOrCrypto} som krypterar bilden med xor-operatorn ˆ. Denna operator gör binär xor mellan bitarna i ett heltal."""
      -> ("""Encryption.} Create a filter \code{XOrCrypto} that encrypts the image with the xor operator ˆ. This operator does a binary xor between the bits of an integer."""),
    // w12-assignment-photo:180, printed "folding core"
    """För att åstadkomma detta utnyttjar man en så kallad \emph{faltningskärna} K som är en liten kvadratisk heltalsmatris."""
      -> ("""To do this, you use a so-called \emph{convolution kernel} K, which is a small square integer matrix."""),
    // w12-assignment-photo:180-181, left Swedish
    """Man summerar produkterna och dividerar summan med summan av elementen i K för att få det nya värdet på intensiteten i punkten (alltså ett slags medelvärde). Divisionen görs för att den nya intensiteten ska hamna i rätt intervall (0 -- 255).""" + "\n" + """Exempel:"""
      -> ("""You sum the products and divide the sum by the sum of the elements in K to get the new value of the intensity at that point (a kind of mean value). The division is done so that the new intensity ends up in the right interval (0 -- 255).""" + "\n" + """Example:"""),
    // w12-assignment-photo:243, Gauss task, printed "folding matrix"
    """Det kan vara intressant att prova med andra värden än 4 i mitten av faltningsmatrisen."""
      -> ("""It can be interesting to try values other than 4 in the middle of the convolution matrix."""),
    // w12-assignment-music:10, a longer form of the other labs' `Hämta given kod via ... kursen github-plats` entry, plus the website (its heading is Swedish)
    """Hämta given kod via \href{https://github.com/lunduniversity/introprog/tree/master/workspace/}{kursen github-plats} eller via kurshemsidan under \href{https://lunduniversity.github.io/pgk/#l%C3%A4nkar}{Länkar}."""
      -> ("""Get the given code from the \href{https://github.com/lunduniversity/introprog/tree/master/workspace/}{course's GitHub site} or from the course website under \href{https://lunduniversity.github.io/pgk/#l%C3%A4nkar}{Länkar} (Links)."""),
    // w12-extra-exercise:166, SOLUTION REPL (typeset in the solutions appendix) comment, the first of three lines; the other two were translated
    // `udda` -> `odd` (CodeGlossary.id) renames the code but cannot enter a comment, so these comments
    // must name `odd` themselves; I12 found the three that still said `udda` (2026-12-28)
    """Search kan inte hitta udda.last + 1 eftersom det inte existerar i samlingen"""
      -> ("""Search cannot find odd.last + 1 because it does not exist in the collection"""),
    // :168 and :187, the same block
    """Vårt element udda.last + 1 hade alltså legat på plats 500000 om det funnits."""
      -> ("""Our element odd.last + 1 would have been at position 500000 if it had existed."""),
    """För att hitta udda.last = 499999 med linjärsökning tog det ca 42ms."""
      -> ("""Finding odd.last = 499999 with linear search took about 42 ms."""),
    // :172-173 and :180-181, the same block: each comment line is its own key. The cache gave
    // "ascending order / ordering", and read the `i` that ends "positionen / i" as "in", with a full
    // stop before it
    """Som förklarat innan så förutsätter search att listan är sorterad i stigande"""
      -> ("""As explained before, search assumes that the list is sorted in ascending"""),
    """ordning, så den kan inte hitta elementet udda(0) = 1 när listan är inverterad."""
      -> ("""order, so it cannot find the element odd(0) = 1 when the list is reversed."""),
    """Den ser sedan till med hjälp av "pattern matching" att bara returnera positionen"""
      -> ("""It then uses pattern matching to return only the position"""),
    """i, och inte ett objekt av typen Found eller InsertionPoint."""
      -> ("""i, and not an object of type Found or InsertionPoint."""),
    // w12-extra-exercise:1102 and :1105, string literal (no å/ä/ö)
    """En sekund senare!"""
      -> ("""One second later!"""),
    // w12-extra-exercise:1203, REPL comment (no å/ä/ö)
    """kolla igen senare om ej klar"""
      -> ("""check again later if not ready"""),
    // w12-extra-exercise:915, the string " VAKEN!" (translatePlain keeps the leading space)
    """VAKEN!"""
      -> ("""AWAKE!"""),
    // w12-assignment-music:191, Code comment (no å/ä/ö); the next line says "before the first tone"
    """millisekunder mellan tonerna"""
      -> ("""milliseconds between the tones"""),
    // w12-extra-exercise:1436 and examples/simple-web-server/fibserver*.scala, the placeholder in the hint
    """Error: $uri </br> use /fib/heltal"""
      -> ("""Error: $uri </br> use /fib/number"""),
    // w12-extra-exercise:1471 and examples/simple-web-server/*.scala; any path works (the server echoes it reversed), and no text quotes the reply
    """http://localhost:${server.getLocalPort}/hej"""
      -> ("""http://localhost:${server.getLocalPort}/hello"""),

    // ── appendices A-K, lines the Swedish gauge missed or the model garbled ─────────────────────
    // Prose keys copied from autotranslate/scratch/unit-probe.scala `clean:` output by a script;
    // the code comment key is the trimmed comment that Code.translate looks up.
    // kojo-commands:21, printed "Writes the text hej" next to println("hi")
    """Skriver texten \texttt{hej}."""
      -> ("""Writes the text \texttt{hi}."""),
    // kojo-commands:41, printed "Sets over time."
    """Sätter på siktet."""
      -> ("""Turns on the crosshairs."""),
    // ── Appendix A (Kojo) in English Kojo: the code cells and blocks are clamped in kojo.tex and
    //    kojo-commands.tex, and the English kojo.scala is workspace-en/w01_kojo/kojo.scala ──
    // kojo:12, printed "Kodo" twice
    """Kojo är öppen källkod och utvecklingsgemenskapen leds av Lalit Pant från Indien. I Kojo finns även lättillgängliga bibliotek som gör tröskeln lägre att programmera rörlig grafik och enkla spel."""
      -> ("""Kojo is open source, and its development community is led by Lalit Pant from India. Kojo also has easy-to-use libraries that make it easier to program moving graphics and simple games."""),
    // kojo:20, the screenshot is Kojo Desktop set to Swedish
    """Den nybörjarvänliga utvecklingsmiljön Kojo för Scala på svenska."""
      -> ("""The beginner-friendly development environment Kojo for Scala, here set to Swedish."""),
    // kojo:26, valfri = of your choice, printed "a streak of random color"
    """När sköldpaddan rör sig bildas ett streck av valfri färg på skärmen."""
      -> ("""When the turtle moves, it leaves a line on the screen in a color of your choice."""),
    // kojo:28, the English kojo.scala lives in workspace-en
    """Under kursens första laboration ska du använda grafikbiblioteket i Kojo tillsammans med editorn VS \code{code} och \code{scala repl} i terminalen (se appendix \ref{appendix:terminal} och \ref{appendix:compile}). Ladda ner filen \texttt{kojo.scala} från \url{https://lunduniversity.github.io/pgk/data/kojo.scala} och spara i en ny katalog med hjälp av din webbläsare, eller via dessa kommandon (notera att det är stora bokstaven \code{O} och inte en nolla i optionen \code{-sLO}):"""
      -> ("""During the first lab of the course, you will use the graphics library in Kojo together with the editor VS \code{code} and \code{scala repl} in the terminal (see appendix \ref{appendix:terminal} and \ref{appendix:compile}). Download the file \texttt{kojo.scala} from \url{https://raw.githubusercontent.com/lunduniversity/introprog/master/workspace-en/w01_kojo/kojo.scala} and save it in a new directory using your web browser, or with these commands (note that it is the capital letter \code{O} and not a zero in the option \code{-sLO}):"""),
    // kojo:47, bibliotek = directory here, printed "library"
    """Du kan starta VS \code{code} i aktuellt bibliotek så här:"""
      -> ("""You can start VS \code{code} in the current directory like this:"""),
    // kojo:52, the English program is draw.scala
    """Skriv nedan progam i VS \code{code} och spara det i samma katalog som den tidigare nedladdade filen, under ett nytt valfritt filnamn, t.ex. \code{rita.scala}:"""
      -> ("""Write the program below in VS \code{code} and save it in the same directory as the downloaded file, under a new file name of your choice, e.g. \code{draw.scala}:"""),
    // kojo:81, klammerparenteser = curly braces, printed "bracket parentheses"
    """Kojo finns som fristående skrivbordsapplikation, kallad Kojo Desktop. Kojo Desktop innehåller en egen editor med syntaxfärgning för Scala, men fungerar ännu så länge bara för Scala 2. En av de synligaste skillnaderna mellan Scala 2 och Scala 3 är att klammerparenteser vid flerradiga funktioner är nödvändiga i Scala 2, medan Scala 3 har valfria klammerparenteser. Så om du använder Kojo Desktop behöver du komma ihåg att omgärda sekvenser av rader som hör ihop med \code|{| och \code|}|."""
      -> ("""Kojo is also available as a standalone desktop application, called Kojo Desktop. Kojo Desktop has its own editor with syntax highlighting for Scala, but so far it only works with Scala 2. One of the most visible differences between Scala 2 and Scala 3 is that curly braces around multi-line functions are required in Scala 2, while they are optional in Scala 3. So if you use Kojo Desktop, you need to remember to enclose sequences of lines that belong together in \code|{| and \code|}|."""),
    // kojo:85, the English edition uses Kojo in English
    """När du startar Kojo första gången, välj ''Svenska'' i språkmenyn och starta om Kojo."""
      -> ("""When you start Kojo for the first time, choose ''English'' in the language menu if it is not already selected, and restart Kojo."""),
    """Därefter fungerar grafikfunktionerna på svenska enligt tabell \ref{table:kojo:functions} på sidan \pageref{table:kojo:functions}. När du startat om Kojo inställt på svenska ser programmet ut ungefär som i figur \ref{fig:appendix:ide:kojo} på sidan \pageref{fig:appendix:ide:kojo}."""
      -> ("""After that, the commands in table \ref{table:kojo:functions} work in Kojo Desktop too, except \code{penIsDown} and \code{countTo}, which are defined in \code{kojo.scala}. Figure \ref{fig:appendix:ide:kojo} shows Kojo set to Swedish, with the Swedish commands \code{sudda} and \code{fram} in the editor; set to English, the menus and windows are in English and you write \code{clear()} and \code{forward()} instead."""),
    // kojo:101 and :108, the English table has one command column
    """I tabell \ref{table:kojo:functions}, som fortsätter på efterföljande sidor, finns ett urval av kommando i Kojo på svenska och engelska."""
      -> ("""Table \ref{table:kojo:functions}, which continues on the following pages, shows a selection of commands in Kojo."""),
    """Svenska/Engelska""" -> ("""Command"""),
    // kojo-commands, descriptions the model garbled
    """Sätter ifyllnadsfärgen till lila.""" -> ("""Sets the fill color to purple."""),
    """Gör så att pennan får bredden 20.""" -> ("""Sets the pen width to 20."""),
    """Laddar tidigare sparad färg, bredd och fyllfärg.""" -> ("""Restores the previously saved color, width and fill color."""),
    """Sparar pennans läge och riktning""" -> ("""Saves the turtle's position and heading"""),
    """Laddar tidigare sparad riktning och läge""" -> ("""Restores the previously saved position and heading"""),
    """Stänger av siktet.""" -> ("""Turns off the crosshairs."""),
    // kojo-commands:46, the example was avrunda(3.99, 2), which gives 3.99, not 4.0
    """Avrundar 3.999 till två decimaler, alltså 4.0""" -> ("""Rounds 3.999 to two decimals, that is, 4.0"""),
    """Ger ett slumptal mellan 0 och 99.""" -> ("""Gives a random integer between 0 and 99."""),
    """Ger ett slumptal mellan 0 och 99.99999999""" -> ("""Gives a random decimal number between 0 and 99.99999999"""),
    // kojo-commands:49, epochTime counts from 1 January 1970
    """Ger nuvarande systemklocka i sekunder.""" -> ("""Gives the current time in seconds since 1 January 1970."""),
    """Kollar hur lång tid det tar för din dator att räkna till 5000.""" -> ("""Measures how long it takes your computer to count to 5000."""),
    // ── w01-intro-exercise Task 15 (Turtle graphics with Kojo) in English Kojo: the code is
    //    clamped in the .tex, so \code{sudda} in the prose becomes \code{clear()} here ──
    // :701, klammerparenteser = curly braces, printed "bracket parentheses"
    """Om du använder Kojo som ett grafikbibliotek (rekommenderas) och kör med \texttt{scala run} (se Appendix \ref{appendix:kojo}) så kan du använda Scala 3. Men kör du Kojo Desktop så är det Scala 2 som gäller och även om det mesta i veckans labb fungerar lika i Scala 2 och Scala 3 så kräver Scala 2 den gamla syntaxen för kontrollstrukturer med nödvändiga parenteser runt villkorsuttryck, utan varken \code{do} eller \code{then}, och varken valfria klammerparenteser eller indenteringssyntax."""
      -> ("""If you use Kojo as a graphics library (recommended) and run with \texttt{scala run} (see Appendix \ref{appendix:kojo}), you can use Scala 3. But if you run Kojo Desktop, Scala 2 applies, and even though most of this week's lab works the same in Scala 2 and Scala 3, Scala 2 requires the old syntax for control structures, with mandatory parentheses around conditions, with neither \code{do} nor \code{then}, and with neither optional curly braces nor indentation syntax."""),
    // :703, ritfönstret = the drawing window, printed "the console"
    """Skriv in och kör nedan program med valfri metod enligt Appendix \ref{appendix:kojo}. Notera kopplingen mellan satsernas ordning och vad som händer i ritfönstret."""
      -> ("""Type in and run the program below with any of the methods in Appendix \ref{appendix:kojo}. Note the connection between the order of the statements and what happens in the drawing window."""),
    // :711, printed "the paddle's state" and "the cursor pointing up"
    """Om du kör Kojo Desktop är det bra att börjar programmet med \code{sudda} (varför det?\footnote{När du trycker på playknappen i Kojo Desktop så nollställs varken canvas i ritfönstret eller paddans tillstånd."""
      -> ("""If you run Kojo Desktop, it is a good idea to start the program with \code{clear()} (why?\footnote{When you press the play button in Kojo Desktop, neither the canvas in the drawing window nor the turtle's state is reset."""),
    """Genom att börja dina Kojo Desktop-program med \code{sudda} så startar du exekveringen i exakt samma utgångsläge: en tom canvas där paddan pekar uppåt, pennan är nere och pennans färg är röd.})."""
      -> ("""By starting your Kojo Desktop programs with \code{clear()}, you start the execution in exactly the same initial state: an empty canvas where the turtle points up, the pen is down and the pen color is red.})."""),
    // :716, printed "\emph{without}changing" (no space)
    """Prova gärna olika sätt att skriva din kod \emph{utan} att resultatet ändras: skriv satser i sekvens på flera rader eller satser i sekvens på samma rad med semikolon emellan; använd blanktecken och blanka rader i koden."""
      -> ("""Try different ways of writing your code \emph{without} changing the result: write statements in sequence on several lines, or on the same line with semicolons in between; use spaces and blank lines in the code."""),
    // :730, printed "The pad goes forward"
    """Paddan går framåt 100 steg (25 om argument saknas).""" -> ("""The turtle moves forward 100 steps (25 if the argument is left out)."""),
    // :767, solution
    """Genom att börja din Kojo-program med \code{sudda} så startar du exekveringen i samma utgångsläge: en tom rityta  där paddan pekar uppåt, pennan är nere och pennans färg är röd.  Då blir det lättare att resonera om vad programmet gör från början till slut, jämfört med om exekveringen beror på resultatet av tidigare exekveringar."""
      -> ("""By starting your Kojo programs with \code{clear()}, you start the execution in the same initial state: an empty canvas where the turtle points up, the pen is down and the pen color is red. This makes it easier to reason about what the program does from start to finish than if the execution depended on the results of earlier executions."""),
    // ── w01-intro-lab (the Kojo lab) in English Kojo: code with argument-less Kojo calls is clamped
    //    in the .tex; the lab's own names and argument-taking commands are perFileId renames ──
    // :20, redovisningen = the presentation, printed "the submission"
    """Du ska skriva program i en editor (vscode) som använder kojo som ett grafikbibliotek, enligt instruktioner i \ref{appendix:kojo} och köra med \code{scala run}. Om det förekommer en penna i marginalen ska du anteckna något inför redovisningen."""
      -> ("""You will write programs in an editor (vscode) that use Kojo as a graphics library, following the instructions in Appendix \ref{appendix:kojo}, and run them with \code{scala run}. If there is a pen in the margin, you should make a note of something before the presentation."""),
    // :131, the perFileId renames do not reach \code+...+, so upprepa is written out here
    """Sekvens och repetition}. Rita en kvadrat med hjälp av \code+upprepa(n){ ??? }+ där du ersätter \code{n} med antalet repetitioner och \code{???} med de satser som ska repeteras."""
      -> ("""Sequences and Repetition}. Draw a square using \code+repeat(n){ ??? }+ where you replace \code{n} with the number of repetitions and \code{???} with the statements to be repeated."""),
    // :363, the English kojo.scala has no `export java.awt.Color`: Color comes with builtins.*
    """Färgerna i Kojo är av typen \code{java.awt.Color}. Typen är tillgänglig under namnet \code{Color} eftersom namnet gjorts direkt tillgängligt med \code{export java.awt.Color} i filen \code{kojo.scala} (mer om nyckelorden \code{export} och \code{import} i läsvecka 4)."""
      -> ("""The colors in Kojo are of type \code{java.awt.Color}. The type is available under the name \code{Color} because the file \code{kojo.scala} makes Kojo's names directly available with \code{export} (more about the keywords \code{export} and \code{import} in study week 4)."""),
    // :387, paddan = the turtle, printed "the frog"
    """som gör så att paddan tar \code{n} steg av slumpmässig längd mellan \code{0} och \code{maxStep}, samt efter varje steg vrider sig åt vänster en slumpmässig vinkel mellan \code{0} och \code{maxAngle}. Anropa din procedur med olika argument och undersök hur dess värden påverkar bildens utseende."""
      -> ("""that makes the turtle take \code{n} steps of random length between \code{0} and \code{maxStep}, and after each step turn left by a random angle between \code{0} and \code{maxAngle}. Call your procedure with different arguments and investigate how they affect the picture."""),
    // the last optional tasks: Kojo's own e-books, in both editions
    """Ladda ner en av Kojos e-böcker (på engelska) från \href{https://www.kogics.net/kojo-ebooks}{kogics.net/kojo-ebooks} och gör några uppgifter som du tycker verkar intressanta."""
      -> ("""Download one of the Kojo e-books from \href{https://www.kogics.net/kojo-ebooks}{kogics.net/kojo-ebooks} and do some tasks that you find interesting."""),
    // w01-intro-lab, more lines the model garbled (read in the built PDF, 2026-12-30)
    // :156, kvadratvarv = square laps (as the code prints), paddan = the turtle, printed "square frames" and "the paddle"
    """Anteckna ungefär hur många kvadratvarv per sekund som paddan kan rita när den är som snabbast. Kör flera gånger eftersom den virtuella maskinen behöver ''värmas upp'' för att maskinkoden ska optimeras. Vissa körningar kan gå långsammare om skräpsamlaren behöver lägga tid på att frigöra minne."""
      -> ("""Note roughly how many square laps per second the turtle can draw at its fastest. Run several times, since the virtual machine needs to ''warm up'' for the machine code to be optimized. Some runs may be slower if the garbage collector needs to spend time freeing memory."""),
    // :171, printed "declared with val respectively var"
    """Vad är det för skillnad på variabler som deklareras med \code{val} respektive \code{var}?"""
      -> ("""What is the difference between variables declared with \code{val} and with \code{var}?"""),
    // :217, the student executes the call, printed "after it has been declared and executed"
    """Anropa din abstraktion efter att den deklarerats och efter att du exekverat:"""
      -> ("""Call your abstraction after it has been declared and after you have executed:"""),
    // :220, printed "the paddle draws a stack"
    """Anropa din abstraktion inuti en \code{for}-loop så att paddan ritar en stapel som är 10 kvadrater hög enligt bilden nedan."""
      -> ("""Call your abstraction inside a \code{for} loop so that the turtle draws a column 10 squares high, as in the figure below."""),
    // :239, caption, printed "A square stack."
    """En kvadratstapel."""
      -> ("""A column of squares."""),
    // :243, hinna studera = have time to study, printed "so that you can manage the execution"
    """Använd lämpligt argument till \code{sakta} för att du ska hinna studera exekveringen."""
      -> ("""Use a suitable argument to \code{sakta} so that you have time to study the execution."""),
    // :252, caption, printed "Different large squares."
    """Olika stora kvadrater."""
      -> ("""Squares of different sizes."""),
    // :273, task title, alternativ = alternatives (selection), printed "Options."
    """Alternativ."""
      -> ("""Alternatives."""),
    // :289, printed "control the cursor"
    """Notera \code{activateCanvas()} för att du ska slippa klicka i ritfönstret innan du kan styra paddan."""
      -> ("""Note \code{activateCanvas()}, which saves you from clicking in the drawing window before you can steer the turtle."""),
    // :368, printed "exactly en procedure" (Swedish left in)
    """Lägg även till kod som gör så att om man trycker på tangenten G så sätts rutnätet omväxlande på och av. Observera att det är exakt \emph{en} procedur som anropas vid \code{onKeyPress}."""
      -> ("""Also add code so that pressing the G key turns the grid alternately on and off. Note that exactly \emph{one} procedure is called by \code{onKeyPress}."""),
    // :430, printed "Change search-replace of cucumber to a better name."
    """Gör sök-ersätt av \code{gurka} till ett bättre namn."""
      -> ("""Search and replace \code{gurka} with a better name."""),
    // :472, printed "count to a Long-respectively Int-variable"
    """Lägg till koden nedan i ditt program och försök ta reda på ungefär hur långt din dator hinner räkna till på en sekund för \code{Long}- respektive \code{Int}-variabler."""
      -> ("""Add the code below to your program and try to find out roughly how far your computer can count in one second with \code{Long} and with \code{Int} variables."""),
    // terminal:101, sentence and footnote left Swedish (the unit ends inside the footnote)
    """Du kan se var ett program ligger i Linux med hjälp av kommandot \texttt{which} enligt nedan.\footnote{Skriv \texttt{ gcm ls } i Windows Powershell för motsvarighet till"""
      -> ("""You can see where a program is located in Linux with the command \texttt{which}, as below.\footnote{Type \texttt{ gcm ls } in Windows Powershell for the equivalent of"""),
    // terminal:142
    """lista filer i katalogen  \textit{p"""
      -> ("""list files in the directory  \textit{p"""),
    // terminal:147
    """''copy'', kopiera filen med path \textit{p1} till en ny fil kallad \textit{p2"""
      -> ("""''copy'', copy the file with path \textit{p1} to a new file called \textit{p2"""),
    // terminal:148, printed "rename" for ''move''
    """''move'', byt namn på filen \textit{p1} till \textit{p2"""
      -> ("""''move'', rename the file \textit{p1} to \textit{p2"""),
    // terminal:149
    """''remove'', ta bort filen \textit{p"""
      -> ("""''remove'', delete the file \textit{p"""),
    // terminal:154
    """ladda ner \textit{url}, t.ex."""
      -> ("""download \textit{url}, e.g."""),
    // debug:101, the footnote linked the Swedish Wikipedia
    """Användbarhetskrav}\footnote{\href{https://sv.wikipedia.org/wiki/Anv\%C3\%A4ndbarhet}{sv.wikipedia.org/wiki/Användbarhet}}  avser krav på hur lättanvänt systemet ska vara för en given användarkategori."""
      -> ("""Usability requirements}\footnote{\href{https://en.wikipedia.org/wiki/Usability}{en.wikipedia.org/wiki/Usability}}  concern how easy the system should be to use for a given category of users."""),
    // document:58, left Swedish
    """Dokumentationen av Scalas standardbiliotek är genererad med \scaladoc\ och att navigera i denna ger bra träning i hur man använder avancerad api-dokumentation."""
      -> ("""The documentation of Scala's standard library is generated with \scaladoc\ and navigating it is good practice in using advanced API documentation."""),
    // build:228-233, the unit contains the REPLnonum block, copied byte for byte
    """Med \sbt\ installerat, är det bara att köra igång \sbt och skriva \texttt{run} enligt nedan""" + "\n" + """\begin{REPLnonum}""" + "\n" + """> sbt""" + "\n" + """sbt> run""" + "\n" + """\end{REPLnonum}""" + "\n" + """i terminalen i den katalog där dina kodfiler ligger."""
      -> ("""With \sbt\ installed, you can simply get started by running \sbt\ and typing \texttt{run}, as shown below""" + "\n" + """\begin{REPLnonum}""" + "\n" + """> sbt""" + "\n" + """sbt> run""" + "\n" + """\end{REPLnonum}""" + "\n" + """in the terminal, in the directory where your code files are."""),
    // build:324, the sbt reference sentence
    """Du kan läsa mer om alla möjligheter med \sbt\ och hur man skapar mer avancerade byggkonfigurationsfiler här:"""
      -> ("""You can read more about the full capabilities of \sbt\ and how to create more advanced build configuration files here:"""),
    // build:315, build.sbt comment (no å/ä/ö)
    """mer info vid kompilering"""
      -> ("""more info when compiling"""),
    // version-control:26-27
    """Det finns många olika versionshanteringsverktyg\footnote{\href{https://en.wikipedia.org/wiki/List_of_version_control_software}{https://en.wikipedia.org/wiki/List\_of\_version\_control\_software}}""" + "\n" + """ som använder olika modeller för kodlagring; lokal, centraliserad, distribuerad eller kombinationer därav."""
      -> ("""There are many different version control tools\footnote{\href{https://en.wikipedia.org/wiki/List_of_version_control_software}{https://en.wikipedia.org/wiki/List\_of\_version\_control\_software}}""" + "\n" + """ that use various models for code storage: local, centralized, distributed, or combinations thereof."""),
    // version-control:32-34: the footnote explains the Swedish word for commit, so the English drops it (Hans 2026-12-17)
    """Varje ny version av koden lagras som en avgränsad mängd ändringar sedan förra versionen, en s.k. \textbf{commit}%""" + "\n" + """\footnote{På svenska kan t.ex. ''inlämning'' användas, men låneordet commit är redan etablerat.}%""" + "\n" + """, och hanteras internt av Git i en lokal databas i katalogen \code{.git} som ligger överst i din projektkatalog."""
      -> ("""Each new version of the code is stored as a discrete set of changes since the previous version, a so-called \textbf{commit}, and is managed internally by Git in a local database in the directory \code{.git} at the top of your project directory."""),
    // version-control:48
    """repo} (\textit{substantiv}: ett repositorium, \textit{eng. a repository}) En koddatabas med ändringshistorik."""
      -> ("""repo} (\textit{noun}: a repository) A code database with a change history."""),
    // version-control:50-51, Hans's wording
    """commit}{en inlämning}{att lämna in} """ + "\n" + """  En avgränsad mängd nya ändringar lämnas in i det lokala repot."""
      -> ("""commit}{a submission}{to submit} """ + "\n" + """  A discrete set of new changes is submitted to the local repo."""),
    // version-control:51, printed "Reports change history"
    """Repots ändringshistorik utgörs av sekvensen av alla inlämningar."""
      -> ("""The repo's change history consists of the sequence of all submissions."""),
    // version-control:53, printed "that to push up"
    """push}{en leverans}{att leverera, att trycka upp} En eller flera inlämningar trycks upp till ett annat repo."""
      -> ("""push}{a delivery}{to deliver, to push up} One or more submissions are pushed up to another repo."""),
    // version-control:55
    """pull}{en hämtning}{att hämta, att dra ner} En eller flera inlämningar dras ner från ett annat repo."""
      -> ("""pull}{a fetch}{to fetch, to pull down} One or more submissions are pulled down from another repo."""),
    // version-control:57, printed "a concatenation"
    """merge}{en sammanfogning}{att sammanfoga} En eller flera inlämningar slås samman till en ny inlämning."""
      -> ("""merge}{a merge}{to merge} One or more submissions are merged into a new submission."""),
    // version-control:59, printed "a merge conflicteng. a merge conflict"
    """merge conflict} (\textit{substantiv}: en sammanfogningskonflikt, \textit{eng. a merge conflict}) Problem vid sammanfogning; ändringar kan inte enkelt sammanfogas på ett entydigt sätt."""
      -> ("""merge conflict} (\textit{noun}: a merge conflict) A problem during merging; the changes cannot easily be merged in an unambiguous way."""),
    // version-control:61, printed "fork." for förk. (abbreviation)
    """pull request} (förk."""
      -> ("""pull request} (abbr."""),
    // version-control:61
    """PR, \textit{substantiv}: en hämtningsbegäran, \textit{verb}: att begära en hämtning). Utvecklare A ber en annan utvecklare B att hämta en eller flera inlämningar från A:s repo och sammanfoga med B:s repo."""
      -> ("""PR, \textit{noun}: a fetch request, \textit{verb}: to request a fetch). Developer A asks another developer B to fetch one or more submissions from A's repo and merge them with B's repo."""),
    // version-control:80, the placeholders match the clamped command below it
    """Innan du börjar använda git, konfigurera ditt namn och din email med nedan terminalkommando, där du anger ditt namn i stället för \code{Förnamn Efternamn} och din mejladress i stället för \code{mejladr@plats.se}. Namnet och mejladressen kommer lagras i varje commit som du gör så att det går att se vem som har gjort en given ändring."""
      -> ("""Before you start using git, configure your name and your email with the terminal command below, where you give your name instead of \code{Firstname Lastname} and your email address instead of \code{name@example.com}. The name and the email address will be stored in every commit you make, so that it is possible to see who made a given change."""),
    // version-control:73, printed "eller" (the GitKraken link is nested inside the GitHub Desktop link text in the source)
    """Det finns även många andra grafiska användargränssnitt till git, t.ex. \href{https://desktop.github.com/}{GitHub Desktop (Windows/Mac) eller \href{https://www.gitkraken.com/}{GitKraken (Linux/Windows/Mac)}}. Se fler exempel här:"""
      -> ("""There are also many other graphical user interfaces for git, e.g. \href{https://desktop.github.com/}{GitHub Desktop (Windows/Mac) or \href{https://www.gitkraken.com/}{GitKraken (Linux/Windows/Mac)}}. See more examples here:"""),
    // version-control:171, left Swedish
    """GitHub köptes \href{https://computersweden.idg.se/2.2683/1.703485/microsoft-kop-github}{2018} av Microsoft för 65 miljarder kronor."""
      -> ("""GitHub was bought by Microsoft in \href{https://computersweden.idg.se/2.2683/1.703485/microsoft-kop-github}{2018} for SEK 65 billion."""),
    // version-control:192, printed "a branch of a full repo"
    """fork}{en förgrening av ett helt repo}{att förgrena ett repo, att ''forka''} Genom att förgrena ett repo skapar du en kopia, normalt även den nätlagrad på en kodlagringsplats, som du kan utveckla separat från originalet."""
      -> ("""fork}{a fork of a whole repo}{to fork a repo} By forking a repo you create a copy, normally also hosted on a code hosting site, which you can develop separately from the original."""),
    // version-control:192, printed "submit changes and print them"
    """Det blir då möjligt för dig att lämna in ändringar och trycka upp dem, även om du inte har rättigheter att leverera (''pusha'') till originalet."""
      -> ("""You can then submit changes and push them, even if you do not have the rights to deliver (''push'') to the original."""),
    // ide-vscode:21, left Swedish
    """Här finns en sammanfattning av de viktigaste kortkommandona för VS Code för Linux:"""
      -> ("""Here is a summary of the most important keyboard shortcuts for VS Code on Linux:"""),
    // lect-wjava-body:565, printed "In Scala, it is preferred to uses.indices!" (Hans); the unit holds the whole Java listing, whose comments are copied as the build already printed them
    """Java}""" + "\n" + """\begin{CodeSmall}[language=Java,basicstyle=\ttfamily\SlideFontSize{6}{8},backgroundcolor=\color{white},""" + "\n" + """  frame=none]""" + "\n" + """String s = "Abbasillen";""" + "\n" + """""" + "\n" + """// Loopa över index framlänges:""" + "\n" + """""" + "\n" + """for (int i = 0; i < s.length(); i++) {""" + "\n" + """    System.out.println(s.charAt(i));""" + "\n" + """}""" + "\n" + """""" + "\n" + """// Loopa över index baklänges:""" + "\n" + """""" + "\n" + """for (int i = s.length()-1; i >= 0; i--) {""" + "\n" + """    System.out.println(s.charAt(i));""" + "\n" + """}""" + "\n" + """\end{CodeSmall}""" + "\n" + """\end{multicols}""" + "\n" + """I Scala är \code{s.indices} att föredra!"""
      -> ("""Java}""" + "\n" + """\begin{CodeSmall}[language=Java,basicstyle=\ttfamily\SlideFontSize{6}{8},backgroundcolor=\color{white},""" + "\n" + """  frame=none]""" + "\n" + """String s = "Abbasillen";""" + "\n" + """""" + "\n" + """// Loop over indices forward:""" + "\n" + """""" + "\n" + """for (int i = 0; i < s.length(); i++) {""" + "\n" + """    System.out.println(s.charAt(i));""" + "\n" + """}""" + "\n" + """""" + "\n" + """// Loop over indices backwards:""" + "\n" + """""" + "\n" + """for (int i = s.length()-1; i >= 0; i--) {""" + "\n" + """    System.out.println(s.charAt(i));""" + "\n" + """}""" + "\n" + """\end{CodeSmall}""" + "\n" + """\end{multicols}""" + "\n" + """In Scala, use \code{s.indices} instead of counting the indices yourself, as shown in the next section!"""),
    // lect-wjava-body:617-630, the for-statement template kept initialisering/slutvillkor/inkrementering/sats1 (Hans); the unit holds both listings, the rest copied as the build already printed it
    """En for-sats i Java har följande struktur:""" + "\n" + """\begin{Code}[language=Java, basicstyle=\fontsize{10}{12}\ttfamily\selectfont]""" + "\n" + """for (initialisering; slutvillkor; inkrementering) {""" + "\n" + """    sats1;""" + "\n" + """    sats2;""" + "\n" + """    ...""" + "\n" + """}""" + "\n" + """\end{Code}""" + "\n" + """En primitiv heltals-array deklareras så här i Java:""" + "\n" + """\begin{Code}[language=Java, basicstyle=\fontsize{9}{11}\ttfamily\selectfont]""" + "\n" + """int[] xs = new int[42];  // rymmer 42 st heltal, init 0:or""" + "\n" + """int[] ys = {10, 42, -1}; // initera med 3 st heltal""" + "\n" + """\end{Code}""" + "\n" + """Exempel på for-sats: fyll en array med 1:or"""
      -> ("""A for statement in Java has the following structure:""" + "\n" + """\begin{Code}[language=Java, basicstyle=\fontsize{10}{12}\ttfamily\selectfont]""" + "\n" + """for (initialization; condition; increment) {""" + "\n" + """    statement1;""" + "\n" + """    statement2;""" + "\n" + """    ...""" + "\n" + """}""" + "\n" + """\end{Code}""" + "\n" + """A primitive integer array is declared like this in Java:""" + "\n" + """\begin{Code}[language=Java, basicstyle=\fontsize{9}{11}\ttfamily\selectfont]""" + "\n" + """int[] xs = new int[42];  // holds 42 integers, initialized to 0""" + "\n" + """int[] ys = {10, 42, -1}; // initialize with 3 integers""" + "\n" + """\end{Code}""" + "\n" + """Example of a for statement: fill an array with ones"""),
    // lect-wjava-body:712, printed "Typical “ anatomy”"; the listing below it is clamped (ClassName)
    """Typisk ''anatomi'' hos en Java-klass:"""
      -> ("""Typical ''anatomy'' of a Java class:"""),
    // lect-wjava-body:1314, \code{Klassnamn<Typ>}; ClassName as in the clamped class template
    """Generiska klasser i Java känns igen med syntaxen \code{Klassnamn<Typ>}, till exempel"""
      -> ("""Generic classes in Java are recognized by the syntax \code{ClassName<Type>}, for example"""),
    // lect-wjava-body:324, the code after it is clamped (def name_=)
    """Egna setters med"""
      -> ("""Custom setters with"""),
    // lect-wjava-body:1051, printed "(men there just aren't …"; shortened, the slide overflowed (Hans)
    """(men det finns ju inte namngivna parametrar och default-argument så denna blir osmidig)"""
      -> ("""(but clumsy without named and default arguments)"""),
    // lect-wjava-body:1052, printed "(men there is no pattern matching …"; shortened, the slide overflowed (Hans)
    """(men det finns ju inte mönstermatchning så denna struntar man nog i)"""
      -> ("""(but there is no pattern matching, so skip it)"""),
    // lect-wjava-body:1022-1049, the case-class slide overflowed both columns (Hans)
    """En oföränderlig datatyp implementeras i \Emph{Scala} helst som en \pause\code{case}-klass:"""
      -> ("""In \Emph{Scala}, an immutable data type is best implemented as a \pause\code{case} class:"""),
    """I java finns numera records som liknar case-klasser:"""
      -> ("""Java now has records, similar to case classes:"""),
    """Konstruktor, getters och equals + hashcode genereras."""
      -> ("""Constructor, getters, equals and hashcode are generated."""),
    """(förklaras i forts.kurs)"""
      -> ("""(see the follow-up course)"""),
    """(men man kallar nog den \code{create} el. likn.; namnet måste ju skrivas)"""
      -> ("""(but probably named \code{create} or similar)"""),
    // lect-wjava-body:149, printed "AnyValInstances"; the unit starts after \code{AnyVal} and ends inside \Emph{ (brace-unbalanced like the key)
    """-instanser är äkta objekt men representeras ändå effektivt, normalt \Emph{utan boxning"""
      -> ("""~instances are real objects, yet represented efficiently, normally \Emph{without boxing"""),
    // lect-wjava-body:639-659, the title wrapped and pushed the exercise bullet off the slide (Hans)
    """Implementation av SEQ-COPY i Java med \texttt{for}-sats"""
      -> ("""SEQ-COPY in Java with a \texttt{for} statement"""),
    // lect-wjava-body:655, printed "Method name must is followed by parentheses"; \code{()} follows the unit
    """Metodnamn \Alert{måste} följas av parenteser; om inga parametrar finns används"""
      -> ("""Method names \Alert{must} be followed by parentheses; with no parameters, use"""),
    // lect-wjava-body:834, link label before the JComplex.java URL; the cache row says "Scala:"
    """Java:"""
      -> ("""Java:"""),
    // lect-wjava-body:813-815, the exercise overlapped "Learn this pattern" in the right column (Hans)
    """namnet ska ges vid konstruktion,"""
      -> ("""name given at construction,"""),
    """åldern ska initieras till 0 vid konstr.,"""
      -> ("""age initialized to 0 at constr.,"""),
    """åldern ska aldrig kunna bli negativ."""
      -> ("""age can never be negative."""),
    // lect-wjava-body:1541-1542, link text Javaspecifikationen
    """(Om du är nyfiken på alla intrikata detaljer, se""" + "\n" + """\href{https://docs.oracle.com/javase/tutorial/java/data/autoboxing.html}{Java tutorial} och   \href{https://docs.oracle.com/javase/specs/jls/se8/html/jls-5.html#jls-5.1.7}{Javaspecifikationen}.)"""
      -> ("""(If you are curious about all the intricate details, see""" + "\n" + """\href{https://docs.oracle.com/javase/tutorial/java/data/autoboxing.html}{Java tutorial} and   \href{https://docs.oracle.com/javase/specs/jls/se8/html/jls-5.html#jls-5.1.7}{the Java specification}.)"""),
    // lect-wjava-body:1895, left Swedish; the unit ends inside \Alert{ (brace-unbalanced by design)
    """Dessutom ger operatorerna \code{==} och \code{!=} \emph{inte} innehålls(o)likhet utan \Alert{referens(o)likhet"""
      -> ("""Moreover, the operators \code{==} and \code{!=} do \emph{not} test content (in)equality but \Alert{reference (in)equality"""),
    // lect-wjava-body:1916, link text stränginternalisering (Hans)
    """Detta beror på en minnesoptimering som kallas \href{https://stackoverflow.com/questions/10578984/what-is-java-string-interning}{stränginternalisering} (eng."""
      -> ("""This is due to a memory optimization called \href{https://stackoverflow.com/questions/10578984/what-is-java-string-interning}{string interning}"""),
    // lect-wjava-body:1916, second half
    """string interning}) som ofta sker, men inte alltid."""
      -> ("""}(which happens often, but not always)."""),
    // java-exercise:75-76, left Swedish (Hans's wording)
    """Du kan ladda ner Java-koden till \code{Hangman}-klassen nedan från kursens repo%""" + "\n" + """\footnote{\href{https://github.com/lunduniversity/introprog/blob/master/compendium/examples/scalajava/Hangman.java}{github.com/lunduniversity/introprog/blob/master/compendium/examples/scalajava/Hangman.java}}. I samma bibliotek ligger även lösningarna till översättningen i Scala, men kolla \emph{inte} på dessa förrän du gjort klart översättningarna och fått dem att kompilera och köra felfritt!"""
      -> ("""You can download the Java code for the \code{Hangman} class below from the course repository%""" + "\n" + """\footnote{\href{https://github.com/lunduniversity/introprog/blob/master/compendium/examples/scalajava/Hangman.java}{github.com/lunduniversity/introprog/blob/master/compendium/examples/scalajava/Hangman.java}}. The solutions for the translation into Scala are also in the same directory, but do \emph{not} look at them until you have finished the translations and made sure they compile and run without errors!"""),
    // java-exercise:746-747, left Swedish (Hans's wording)
    """Till vilka typer konverteras Scalasamlingarna""" + "\n" + """\code{Vector[Int]}, \code{Set[Char]} och"""
      -> ("""To which types are the Scala collections""" + "\n" + """\code{Vector[Int]}, \code{Set[Char]} and"""),
    // java-exercise:755-756, left Swedish (Hans's wording)
    """Läs mer i dokumentationen om CollectionConverters\footnote{\href{https://docs.scala-lang.org/overviews/collections-2.13/conversions-between-java-and-scala-collections.html}{docs.scala-lang.org/overviews/collections-2.13/conversions-between-java-and-scala-collections.html}}""" + "\n" + """och prova några fler konverteringar."""
      -> ("""Read more in the documentation about CollectionConverters\footnote{\href{https://docs.scala-lang.org/overviews/collections-2.13/conversions-between-java-and-scala-collections.html}{docs.scala-lang.org/overviews/collections-2.13/conversions-between-java-and-scala-collections.html}}""" + "\n" + """and try a few more conversions."""),
    // java-exercise:913-919, the unit holds the Code block (Hans's wording)
    """Implementera nedan metod \code{fillRnd} inuti klassen \code{JavaArrayTest}. Skriv kod som fyller matrisen \code{m} med slumptal mellan \code{1} och \code{n}.""" + "\n" + """\begin{Code}[language=Java]""" + "\n" + """    public static void fillRnd(int[][] m, int n){""" + "\n" + """        /* ??? */""" + "\n" + """    }""" + "\n" + """\end{Code}""" + "\n" + """\noindent \emph{Tips:} med detta uttryck skapas ett slumptal mellan 1 och 42 i Java:"""
      -> ("""Implement the method \code{fillRnd} below inside the class \code{JavaArrayTest}. Write code that fills the matrix \code{m} with random numbers between \code{1} and \code{n}.""" + "\n" + """\begin{Code}[language=Java]""" + "\n" + """    public static void fillRnd(int[][] m, int n){""" + "\n" + """        /* ??? */""" + "\n" + """    }""" + "\n" + """\end{Code}""" + "\n" + """\noindent \emph{Tip:} in Java, this expression creates a random number between 1 and 42:"""),
    // java-lab:27, left Swedish (Hans's wording)
    """För varje spelomgång ska programmet komma ihåg spelarens namn\footnote{eller spelar\emph{nas} namn om det är ett spel för två eller flera personer} med tillhörande resultat."""
      -> ("""For each game session, the program must remember the player's name\footnote{or the \emph{players'} names if it is a game for two or more people} with the associated result."""),
    // examples/JComplex.java:20, comment (no å/ä/ö)
    """Math med stort M i Java"""
      -> ("""Math with a capital M in Java"""),
    // lect-wjava-body:1136, comment (no å/ä/ö)
    """EJ length()"""
      -> ("""NOT length()"""),
    // examples/scalajava/Test.java:48, comment (no å/ä/ö)
    """OBS! EJ length()"""
      -> ("""NOTE! NOT length()"""),
    // lect-wjava-body:1180 and examples/scalajava/vector/Polygon.java:18, comment (no å/ä/ö)
    """kopiera"""
      -> ("""copy"""),
    // lect-wjava-body:1909, REPL comment (no å/ä/ö)
    """motsvarar == i Java"""
      -> ("""corresponds to == in Java"""),
    // examples/scalajava/JShowInt.java:32, string "Tecken: " (no å/ä/ö)
    """Tecken:"""
      -> ("""Char:"""),
    // examples/scalajava/JShowInt.java:35, string "Oktalt: "
    """Oktalt:"""
      -> ("""Octal:"""),
    // java-exercise:1045, Scala solution string "Tecken : "
    """Tecken :"""
      -> ("""Char   :"""),
    // java-exercise:1048, Scala solution string "Oktal  : "
    """Oktal  :"""
      -> ("""Octal  :"""),
    // (two vbox appendix entries removed 2026-12-19: the appendix moved to old/vbox.tex)

    // ── chapter 11 (w11), lines the Swedish gauge missed or the model garbled ──────────────────────
    // Prose keys copied from autotranslate/scratch/unit-probe.scala `clean:` output by a script;
    // a code comment/string key is the trimmed text that Code.translate looks up.
    // lect-w11-context:12, printed "within parentheses"
    """Typparametrar skrivs inom hakparenteser, exempelvis:"""
      -> ("""Type parameters are written within square brackets, for example:"""),
    // lect-w11-context:45, printed "Exactype"; brace-unbalanced like the key (the unit starts inside \Emph{)
    """Egentyp}  begränsar hur du kan mixa in en trait."""
      -> ("""Self type} limits how you can mix in a trait."""),
    // lect-w11-context:46-54, printed "a random name ... and a method" (raket = the arrow); the unit carries the Code block
    """Ge ett godtyckligt namn följt av en typanotering och en raket i klasskroppen:""" + "\n" + """  \begin{Code}""" + "\n" + """  trait MinTrait:""" + "\n" + """    self: ÄrDennaTyp =>""" + "\n" + """""" + "\n" + """    // Kod här kan utgå från att denna instans är av typen ÄrDennaTyp """ + "\n" + """    // namnet, här self, är valfritt, men self är vanligaste valet  """ + "\n" + """  \end{Code}""" + "\n" + """  Kompilatorn kontrollerar att inmixing sker med \code{ÄrDennaTyp}."""
      -> ("""Give an arbitrary name followed by a type annotation and an arrow in the class body:""" + "\n" + """  \begin{Code}""" + "\n" + """  trait MyTrait:""" + "\n" + """    self: IsThisType =>""" + "\n" + """""" + "\n" + """    // Code here can assume that this instance is of type IsThisType""" + "\n" + """    // the name, here self, is optional, but self is the most common choice""" + "\n" + """  \end{Code}""" + "\n" + """  The compiler checks that the mixin happens with \code{IsThisType}."""),
    // lect-w11-context:142-151, printed "The buffer above" (buren = the cage); the unit carries the REPL block
    """Buren ovan är \Emph{invariant} (oflexibel i sin typparameter).""" + "\n" + """\begin{REPLsmall}[numbers=none]""" + "\n" + """-- Error:""" + "\n" + """1 |val djurbur: Bur[Djur] = Bur[Katt](Katt())""" + "\n" + """  |                   ^^^^^^^^^^^^^^^^^""" + "\n" + """  |                   Found:    Bur[Katt]""" + "\n" + """  |                   Required: Bur[Djur]""" + "\n" + """\end{REPLsmall}""" + "\n" + """\pause""" + "\n" + """Varför fungerar detta??"""
      -> ("""The cage above is \Emph{invariant} (inflexible in its type parameter).""" + "\n" + """\begin{REPLsmall}[numbers=none]""" + "\n" + """-- Error:""" + "\n" + """1 |val animalCage: Cage[Animal] = Cage[Cat](Cat())""" + "\n" + """  |                   ^^^^^^^^^^^^^^^^^""" + "\n" + """  |                   Found:    Cage[Cat]""" + "\n" + """  |                   Required: Cage[Animal]""" + "\n" + """\end{REPLsmall}""" + "\n" + """\pause""" + "\n" + """Why does this work??"""),
    // lect-w11-context:164, printed "on the same terms"
    """om} \code{ T <: U } \textbf{så} \code{ F[T] <: F[U] }~(subtypsflexibel ''på samma håll'')"""
      -> ("""if} \code{ T <: U } \textbf{then} \code{ F[T] <: F[U] }~(subtype-flexible ''in the same direction'')"""),
    // lect-w11-context:217, printed "For a covariant type constructor"
    """För en \Emph{kontravariant} typkonstruktor \code{F} gäller att:"""
      -> ("""For a \Emph{contravariant} type constructor \code{F} it holds that:"""),
    // lect-w11-context:218, printed "(subtypsflexibel 'on the wrong track')"
    """om} \code{ T <: U } \textbf{så} \code{ F[U] <: F[T] }~(subtypsflexibel ''på fel håll'')"""
      -> ("""if} \code{ T <: U } \textbf{then} \code{ F[U] <: F[T] }~(subtype-flexible ''in the opposite direction'')"""),
    // lect-w11-context:266, printed "an lower bound"
    """Här måste typen tillåtas variera ''uppåt'' med hjälp av en \Emph{undre gräns}:"""
      -> ("""Here the type must be allowed to vary ''upwards'' with the help of a \Emph{lower bound}:"""),
    // lect-w11-context:281, printed "can be covariant, e.g. class Vet[-T]"
    """En typkonstruktor av \code{T}, som har metoder som är \Alert{konsumenter} av \code{T}, kan vara \Emph{kontravariant}, t.ex."""
      -> ("""A type constructor of \code{T} that has methods that are \Alert{consumers} of \code{T} can be \Emph{contravariant}, e.g."""),
    // lect-w11-context:282
    """Den kan också vara \Emph{kovariant} om konsumerande metoder \Alert{vidgar} inparametertypen till \code{B} där"""
      -> ("""It can also be \Emph{covariant} if consuming methods \Alert{widen} the input parameter type to \code{B} where"""),
    // lect-w11-context:294, printed "Mutable can only be invariant"; brace-unbalanced like the key
    """Förändringsbara} kan bara vara \Emph{invarianta}, annars vore det \Alert{kaos}!"""
      -> ("""Mutable classes} can only be \Emph{invariant}, otherwise there would be \Alert{chaos}!"""),
    // lect-w11-context:312, printed "Invariance classes"; brace-unbalanced like the key
    """Invarianta} klasser har oflexibel typparameter, vilket begränsar användningen."""
      -> ("""Invariant} classes have an inflexible type parameter, which limits their use."""),
    // lect-w11-context:356, printed "Note that if even is CanBePeeled not then extends so yet"
    """Notera att \emph{även} om \code{KanSkalas} \emph{inte} gör \code{extends} så är \emph{ändå} \code{vikt} tillgänglig i dess kropp, eftersom vi med egentypen kräver att \code{KanSkalas} är en \code{Grönsak}."""
      -> ("""Note that \emph{even} though \code{CanBePeeled} does \emph{not} use \code{extends}, \code{weight} is \emph{still} available in its body, since the self type requires that \code{CanBePeeled} is a \code{Vegetable}."""),
    // lect-w11-context:372
    """Arv tillåter \Alert{inte} ömsesidiga (cykliska) beroenden..."""
      -> ("""Inheritance does \Alert{not} allow mutual (cyclic) dependencies..."""),
    // lect-w11-context:383, printed "while primitive types"
    """...medan egentyper \emph{kan} vara \Emph{ömsesidigt beroende}:"""
      -> ("""...while self types \emph{can} be \Emph{mutually dependent}:"""),
    // lect-w11-context:491, printed What's "bra"?
    """Vadå ''bra''?"""
      -> ("""What does ''good'' mean?"""),
    // lect-w11-context:544, printed "Context, therefore the context,"; brace-unbalanced like the key
    """Kontexten}, alltså sammanhanget, styr vilka namn som syns var."""
      -> ("""Context}, that is, the setting you are in, decides which names are visible where."""),
    // lect-w11-context:607, printed "detach declare the function from with the given value"
    """Kan vi ta detta ett steg till och \Alert{frikoppla} deklarationen av funktionen \Emph{från} det givna värdet, och ge detta på annan plats baserat på typen?"""
      -> ("""Can we take this one step further and \Alert{decouple} the declaration of the function \Emph{from} the given value, and provide that value elsewhere, based on its type?"""),
    // lect-w11-context:609, printed "the key words given respectively. using"; \code{using} follows the unit
    """I Scala 3 görs detta med \Emph{givna} värden och \Emph{kontextparametrar}, som skapas med nyckelorden \code{given} respektive"""
      -> ("""In Scala 3 this is done with \Emph{given} values and \Emph{context parameters}, which are created with the keywords \code{given} and"""),
    // lect-w11-context:659, printed "not genuine"
    """Funktionen \code{f} är ej äkta!"""
      -> ("""The function \code{f} is not pure!"""),
    // lect-w11-context:660; brace-unbalanced like the key
    """Buggrisk}!"""
      -> ("""Bug risk}!"""),
    // lect-w11-context:752 and w11-context-exercise:304 (same key); left Swedish (compendium-todo)
    """Explicita} argument till kontextparametrar märkta med"""
      -> ("""Explicit} arguments to context parameters marked with"""),
    // lect-w11-context:759, printed "Calling functions with given values"
    """Framkallning av givna värden har flera namn på engelska:"""
      -> ("""Summoning given values goes by several names in English:"""),
    // lect-w11-context:840 slide title, printed "Context boundary"
    """Kontextgräns"""
      -> ("""Context bound"""),
    // lect-w11-context:978, printed "Remaining moments"
    """Återstående moment:"""
      -> ("""What remains:"""),
    // lect-w11-context:18, comment, printed "A and B bound then swap lacks []"
    """A och B bundna då swap saknar []"""
      -> ("""A and B are bound, since swap has no []"""),
    // lect-w11-context:225, comment (no å/ä/ö; Hans's wording)
    """kontravariant med -"""
      -> ("""contravariant with -"""),
    // lect-w11-context:256, comment (no å/ä/ö)
    """fel!"""
      -> ("""error!"""),
    // lect-w11-context:303, comment, printed "change place"
    """ändra på plats"""
      -> ("""change in place"""),
    // lect-w11-context:112 and :245 section titles, printed "Variants" (varians = variance)
    """Varians: flexibla typparametrar"""
      -> ("""Variance: flexible type parameters"""),
    """Varians: fallgropar och specialfall"""
      -> ("""Variance: pitfalls and special cases"""),
    // lect-w11-context:587, comment, printed "then the default argument is used" and ran off the slide
    """då används default-argumentet"""
      -> ("""the default argument is used"""),
    // lect-w11-context:670, comment, ran off the code box (Hans: three characters shorter)
    """kontextparametrar märks med using"""
      -> ("""context parameters marked with using"""),
    // lect-w11-context:662, the sentence ran off the bottom of the slide
    """Givna värden med \code{given} härleds istället vid \Emph{kompileringstid} ur en speciell \Emph{implicit namnrymd}  enligt speciella regler."""
      -> ("""\code{given} values are instead resolved at \Emph{compile time} from an \Emph{implicit scope}."""),
    // lect-w11-context:660, printed "use \Alert{one} a globally mutable value"
    """Denna lösning kan \Alert{inte} erbjuda \Alert{olika} kontextberoende default-värden; alla funktionsanrop använder \Alert{ett} globalt föränderliga värde."""
      -> ("""This solution can\Alert{not} offer \Alert{different} context-dependent default values; all function calls share \Alert{one} global mutable value."""),
    // w11-context-exercise:35, printed "an given"
    """Skapa även en \code{given}-deklaration som erbjuder det givna heltalsvärdet noll:"""
      -> ("""Also create a \code{given} declaration that offers the given integer value zero:"""),
    // w11-context-exercise:104 (solution), printed "in a own parameter list"
    """Det givna värdet \code{0} binds till motsvarande kontextparameter, som ska vara deklarerad i en egen parameterlista som börjar med \code{using}."""
      -> ("""The given value \code{0} is bound to the corresponding context parameter, which must be declared in its own parameter list starting with \code{using}."""),
    // w11-context-exercise:207, printed "instantiate a given value"
    """Vad händer om du försöker framkalla ett givet värde för en typ som inte har något sådant?"""
      -> ("""What happens if you try to summon a given value for a type that has none?"""),
    // w11-context-exercise:250 (solution), printed "at each an individual call"
    """Här sker ingen tillståndsförändring och default-användning är enkel, men det går inte enkelt att göra avsteg från default som  gäller i en lokal kontext; vid \emph{varje} enskilt anrop behöver du explicit ange alla de argument som inte ska vara default, så som visas på rad 4 ovan."""
      -> ("""Here there is no state change and default usage is simple, but it is not easy to deviate from the default within a local context; at \emph{every} single call you need to explicitly specify all the arguments that should not be default, as shown on line 4 above."""),
    // w11-context-exercise:250-257 (solution); the unit carries the REPL block, whose output said "Godmorgon världen!"
    """Om alla argument ska följa default, så gäller det att inte glömma anropa med tomt parentespar: \code{greetMsg()}. (Vad händer annars?)""" + "\n" + """\begin{REPL}""" + "\n" + """scala> testDefaultArgs(); testDefaultArgs(false); testDefaultArgs()""" + "\n" + """Hello World!""" + "\n" + """Godmorgon världen!""" + "\n" + """Hello World!""" + "\n" + """\end{REPL}""" + "\n" + """Med kontextparametrar är flexibiliteten större; \code{using}-parametrar låter användaren själv styra vad som gäller i olika sammanhang och själva anropet blir enkelt oavsett om det är default-värdet eller andra, i den lokala kontexten, givna värden som önskas."""
      -> ("""If all arguments should follow the default, remember to call with an empty pair of parentheses: \code{greetMsg()}. (What happens otherwise?)""" + "\n" + """\begin{REPL}""" + "\n" + """scala> testDefaultArgs(); testDefaultArgs(false); testDefaultArgs()""" + "\n" + """Hello World!""" + "\n" + """Good morning world!""" + "\n" + """Hello World!""" + "\n" + """\end{REPL}""" + "\n" + """With context parameters, flexibility is greater; \code{using} parameters let the user control what applies in different contexts, and the call itself stays simple whether the default value or other values, given in the local context, are wanted."""),
    // w11-context-exercise:257 (solution), left Swedish
    """Ändring av default har bara lokal påverkan, men den har påverkan på godtyckligt många anrop i den lokala kontexten --  argument som skiljer sig kan alltså vara givna en gång utan att behöva upprepas vid varje anrop."""
      -> ("""Changing the default only has a local effect, but it affects arbitrarily many calls in the local context -- so arguments that differ can be given once, without being repeated at every call."""),
    // w11-context-exercise:257 (solution), printed "instantiate given values"
    """Vid anrop där man vill låta kompilatorn framkallar givna värden för kontextparametern ska inga parenteser användas, och anropen bli därmed korta och enkla."""
      -> ("""When calling where you want the compiler to summon given values for the context parameter, no parentheses should be used, so the calls become short and simple."""),
    // w11-context-exercise:322-337 (solution), left Swedish; the unit carries the REPL block
    """Det får \emph{inte} vara tvetydigt vilket givet värde som ska framkallas:""" + "\n" + """\begin{REPL}""" + "\n" + """scala> def tvetydigt =""" + "\n" + """     |   given a: Int = 42""" + "\n" + """     |   given b: Int = 43""" + "\n" + """     |   summon[Int]""" + "\n" + """     | """ + "\n" + """-- Error: ------------------------------------------------------------------""" + "\n" + """4 |  summon[Int]""" + "\n" + """  |             ^""" + "\n" + """  |ambiguous given instances: both given instance b and given instance a """ + "\n" + """  |match type Int of parameter x of method summon in object Predef""" + "\n" + """1 error found""" + "\n" + """""" + "\n" + """\end{REPL}""" + "\n" + """Läs mer om kontexuella abstraktioner här:"""
      -> ("""It must \emph{not} be ambiguous which given value is to be summoned:""" + "\n" + """\begin{REPL}""" + "\n" + """scala> def ambiguous =""" + "\n" + """     |   given a: Int = 42""" + "\n" + """     |   given b: Int = 43""" + "\n" + """     |   summon[Int]""" + "\n" + """     | """ + "\n" + """-- Error: ------------------------------------------------------------------""" + "\n" + """4 |  summon[Int]""" + "\n" + """  |             ^""" + "\n" + """  |ambiguous given instances: both given instance b and given instance a """ + "\n" + """  |match type Int of parameter x of method summon in object Predef""" + "\n" + """1 error found""" + "\n" + """""" + "\n" + """\end{REPL}""" + "\n" + """Read more about contextual abstractions here:"""),
    // w11-context-exercise:388 task title, printed "Variants and type boundaries"
    """Varians och typgränser."""
      -> ("""Variance and type bounds."""),
    // w11-context-exercise:392, printed "are born in a normal birth healthy"
    """Koden nedan är en modell av husdjur med följande innebörd: Husdjur kan vara friska eller sjuka och föds i normalfallet friska."""
      -> ("""The code below models pets as follows: pets can be healthy or sick, and are normally born healthy."""),
    // w11-context-exercise:401, printed "statement not causes"
    """Förändra koden nedan så att efterföljande REPL-sats \emph{inte} ger kompileringsfel?"""
      -> ("""Change the code below so that the subsequent REPL statement does \emph{not} give a compile error."""),
    // w11-context-exercise:419, printed "Guideline:"; brace-unbalanced like the key
    """Ledtråd:} I Scalas standardbibliotek så är ärver \code{Set[T]} funktionstypen \code{T => Boolean} som är deklarerad kontravariant i sin inparameter."""
      -> ("""Hint:} In Scala's standard library, \code{Set[T]} inherits the function type \code{T => Boolean}, which is declared contravariant in its input parameter."""),
    // w11-context-exercise:428, printed "Before a type boundary" (inför = introduce)
    """Inför en typgräns i veterinärens typparametern som åtgärdar felet."""
      -> ("""Introduce a type bound in the vet's type parameter that fixes the error."""),
    // w11-context-exercise:430, printed "veterinarians" for kattveterinärer, which loses the point of the task
    """Skriv valfri kod som visar 1) att kompilatorn tillåter kattveterinärer att behandla katter men 2) förhindrar att kattveterinärer får behandla godtyckliga husdjur och att 3) en veterinär som har komptens att behandla godtyckliga husdjur kan behandla både katter och hundar. Förklara varför kompilatorn tillåter/förhindrar detta."""
      -> ("""Write any code that shows 1) that the compiler allows cat vets to treat cats, but 2) prevents cat vets from treating arbitrary pets, and that 3) a vet with the expertise to treat arbitrary pets can treat both cats and dogs. Explain why the compiler allows/prevents this."""),
    // w11-context-exercise:437 (solution), printed "Make the drawer flexible"
    """Gör lådan flexibel i sin typparameter med ett \code{+} före typparametern enligt nedan."""
      -> ("""Make the box flexible in its type parameter with a \code{+} before the type parameter, as below."""),
    // w11-context-exercise:603-607, printed "the specific type parameter"; the unit carries the Code block
    """Detta kan göras med nedan funktion där den speciella typparametern \code{[T:Ordering]} betyder att \code{isSorted} är definierad för alla samlingar där typen \code{T} har en given ordning \code{Ordering[T]}. Speciellt gäller detta för alla grundtyperna \code{Int}, \code{Double}, \code{String}, etc., som alla har specifika implementationer av typklassen \code{Ordering}.""" + "\n" + """\begin{Code}""" + "\n" + """def isSorted[T:Ordering](xs: Seq[T]): Boolean = xs == xs.sorted""" + "\n" + """\end{Code}""" + "\n" + """Testa metoden ovan i REPL enligt nedan."""
      -> ("""This can be done with the function below, where the special type parameter \code{[T:Ordering]} means that \code{isSorted} is defined for all collections where the type \code{T} has a given ordering \code{Ordering[T]}. In particular, this applies to all the basic types \code{Int}, \code{Double}, \code{String}, etc., which all have specific implementations of the type class \code{Ordering}.""" + "\n" + """\begin{Code}""" + "\n" + """def isSorted[T:Ordering](xs: Seq[T]): Boolean = xs == xs.sorted""" + "\n" + """\end{Code}""" + "\n" + """Test the method above in the REPL as below."""),
    // w11-context-exercise:620, printed "the context limit"
    """I stället för att använda \code{[T:Ordering]} kan vi själva lägga till en kontextparameter som motsvarar kontextgränsen."""
      -> ("""Instead of using \code{[T:Ordering]}, we can add a context parameter ourselves that corresponds to the context bound."""),
    // w11-context-exercise:627, printed "(for. less than or equal)"; the unit ends at the abbreviation
    """Objekt av typen \code{Ordering} har jämförelsemetoder som t.ex. \code{lteq} (förk."""
      -> ("""Objects of type \code{Ordering} have comparison methods such as \code{lteq} (short for"""),
    // w11-context-exercise:627, printed "and gt (continued) greater than"; brace-unbalanced like the key
    """less than or equal}) och \code{gt} (förk."""
      -> ("""less than or equal}) and \code{gt} (short for"""),
    // w11-context-exercise:627, the sentence's last unit: an IDENTITY entry on purpose. Without it the
    // English dropped the closing parenthesis, `(short for \emph{greater than}.`
    """greater than})."""
      -> ("""greater than})."""),
    // w11-context-exercise:630, printed "in exercise 8"
    """Kontrollera även enligt nedan att det fortfarande blir problem för egendefinierade klasser, t.ex. \code{Person}  (detta ska vi råda bot på i uppgift \ref{task:custom-ordering})."""
      -> ("""Also check, as below, that there are still problems for user-defined classes, e.g. \code{Person} (we will fix this in task \ref{task:custom-ordering})."""),
    // w11-context-exercise:829-831 (solution), printed "See exercise 7e"; the \\ starts the import on a new line, it ran off the page (Hans 2026-12-17)
    """Precis som kompilatorn säger är \code{<} inte en metod definierad för \code{Team}.""" + "\n" + """Däremot, efter \code{import Team.highestRankFirst.given} importeras även de implicita konverteringar som finns definierade för \code{highestRankFirst: Ordering[Team]} (eftersom det är ett objekt av typen \code{Ordering}).""" + "\n" + """Därmed fungerar \code{<}. Se uppgift 7e för mer bakgrund."""
      -> ("""As the compiler says, \code{<} is not a method defined for \code{Team}.\\ However, after \code{import Team.highestRankFirst.given}, the implicit conversions defined for \code{highestRankFirst: Ordering[Team]} are imported too (because it is an object of type \code{Ordering}). Therefore, \code{<} works. See task 7e for more background."""),
    // w11-context-exercise:845, left Swedish (Hans's wording, with the source's \emph{en} kept as \emph{one})
    """Om det finns \emph{en} väldefinierad, specifik ordning som man vill ska gälla för sina case-klass-instanser kan man göra den ordnad genom att låta case-klassen mixa in traiten \code{Ordered} och implementera den abstrakta metoden \code{compare}. (Detta illustrerar användning av subtypspolymorfism (d.v.s arv) i stället för ad hoc polymorfism med typklasser.)"""
      -> ("""If there is \emph{one} well-defined, specific ordering that one wishes to apply to instances of a case class, one can make it ordered by having the case class mix in the \code{Ordered} trait and implement the abstract \code{compare} method. (This illustrates the use of subtype polymorphism---i.e., inheritance---rather than ad hoc polymorphism via type classes.)"""),
    // w11-context-exercise:863, printed "well-organized"
    """Testa att  din case-klass nu uppfyller det som krävs för att vara ordnad."""
      -> ("""Test that your case class now meets the requirements for being ordered."""),
    // w11-context-exercise:224, 248, string (no å/ä/ö); "världen" already renders "world" via the code cache
    """Godmorgon"""
      -> ("""Good morning"""),
    // w11-context-exercise:739, comment (no å/ä/ö)
    """explicit ordning"""
      -> ("""explicit ordering"""),
    // w11-context-exercise:614, string (no å/ä/ö); invented surname, the partner of Finkodare -> Finecoder;
    // fulhack = a quick and dirty kludge (BR 2026-12-19)
    """Fulhackare"""
      -> ("""Kludgehacker"""),
    // w11-context-exercise:637, string (no å/ä/ö); same
    """Fulhack"""
      -> ("""Kludgehack"""),

    // ── w09-setmap-exercise and the place names it shares with lect-w06-option ──────────────────
    // Prose keys copied from autotranslate/scratch/unit-probe.scala `clean:` output by a script;
    // a code string key is the trimmed text that Code.translate looks up. The identifier half of
    // these renames is the w09-setmap-exercise entry in CodeGlossary.perFileId.
    // w09-setmap-exercise:207, printed "Skåne's capital city" while the code looks up "Scania"
    """Testa din funktion i REPL genom att slå upp index för Skånes huvudstad i sekvensen \code{huvudstad} från föregående uppgift."""
      -> ("""Test your function in the REPL by looking up the index of Scania's capital in the sequence \code{capitals} from the previous task."""),
    // w09-setmap-exercise:315 (solution), printed "No key-value pairs are stored in any specific order", and linked the Swedish Wikipedia
    """Nej nyckel-värde-paren lagras i någon speciell ordning som bestäms av en intern, smart lagringsprincip enligt en s.k. hashfunktion\footnote{\url{https://sv.wikipedia.org/wiki/Hashfunktion}}, för att åstadkomma snabba uppslagningar av värden från nycklar och vilket normalt inte sammanfaller med ordningen i den sekvens som de skapades ur."""
      -> ("""No, the key-value pairs are stored in a particular order determined by an internal, smart storage principle based on a so-called hash function\footnote{\url{https://en.wikipedia.org/wiki/Hash_function}}, to achieve fast lookups of values from keys, and that order normally does not coincide with the order of the sequence they were created from."""),
    // w09-setmap-exercise:572, printed "a real list trick" (listigt = clever)
    """Vi ska nu utnyttja ett riktigt listigt trick för att via en enda kodrad implementera registrering med hjälp av samlingsmetoderna \code{groupBy} och \code{map}."""
      -> ("""We will now use a really clever trick to implement counting in a single line of code with the collection methods \code{groupBy} and \code{map}."""),
    // w09-setmap-exercise:599 (solution), printed "Fun fact:"; brace-unbalanced like the key
    """Listigt trick:} Om man låter funktionen \code{f} vara enhetsfunktionen som avbildar varje element på sig själv, alltså \code{x => x}, så grupperas värdena i samma sekvens om de är lika."""
      -> ("""Clever trick:} If you let the function \code{f} be the identity function that maps each element to itself, i.e. \code{x => x}, then the values are grouped in the same sequence if they are equal."""),
    // w09-setmap-exercise:636 task title, printed "Iterate with a sweep over groupMap och groupMapReduce"
    """Iterera i ett svep med \code{groupMap och groupMapReduce}."""
      -> ("""Iterate in one sweep with \code{groupMap and groupMapReduce}."""),
    // w09-setmap-exercise:640, printed "A student at Linköping University"
    """En LTH-student har skapat följande inköpslista:"""
      -> ("""A student at LTH has created the following shopping list:"""),
    // w09-setmap-exercise:178, 237 and lect-w06-option:150, 179, strings (no å/ä/ö); task 11's are clamped, its data file is Swedish
    """Sverige"""
      -> ("""Sweden"""),
    // w09-setmap-exercise:179 and lect-w06-option:155, 184, strings (no å/ä/ö)
    """Danmark"""
      -> ("""Denmark"""),
    // w09-setmap-exercise:104, 115, string; was "hey hey really a lot hey", 4 unique words where the solution prints 3
    """hej hej hemskt mycket hej"""
      -> ("""hi hi very much hi"""),
    // w09-setmap-exercise:650, string, printed "emergency fare"
    """nötfärs"""
      -> ("""minced beef"""),
    // w09-setmap-exercise:654, string (no å/ä/ö)
    """korv"""
      -> ("""sausage"""),
    // w09-setmap-exercise:656, string (no å/ä/ö)
    """apelsin"""
      -> ("""orange"""),
    // ── w10-inheritance-exercise, solution to task 5 (typeset in appendix L.10) ──
    // w10-inheritance-exercise:571, printed "It works not just as well with a trait"; the error
    // messages on the lines around it are clamped (\texttt is outside every unit)
    """Det går \emph{inte} lika bra med en \code{trait} i det speciella fallet \code{Akademiker}, eftersom en trait inte får skicka vidare parametrar till en supertyp."""
      -> ("""It does \emph{not} work as well with a \code{trait} in the special case of \code{Academic}, because a trait may not pass parameters on to a supertype."""),
    // ── chapter 3: lect-w03-functions, w03-functions-exercise(-goals), w03-functions-lab ──────────
    // Prose keys copied from autotranslate/scratch/unit-probe.scala `clean:` output by a script.
    // Units that embed a Code/REPL block are written out whole, in English, because an Override
    // value is used verbatim. The identifier half (repeat, label, error, diceRoll, ...) is the
    // lect-w03-functions and w03-functions-exercise entries in CodeGlossary.perFileId.
    // lect-w03-functions:24, printed "new concept that give us"
    """Vi ''hittar på'' nya \Emph{begrepp} som ger oss återanvändbara ''byggblock'' för våra tankar och vår kommunikation"""
      -> ("""We ''invent'' new \Emph{concepts} that give us reusable ''building blocks'' for our thoughts and our communication"""),
    // lect-w03-functions:26, printed "its Usage (invocation)"
    """Skilj på abstraktionens \Emph{namn} (begrepp, koncept), dess \Emph{användning} (anrop) och dess detaljerade \Emph{beskrivning} (definition, implementation)"""
      -> ("""Distinguish between an abstraction's \Emph{name} (term, concept), its \Emph{use} (call) and its detailed \Emph{description} (definition, implementation)"""),
    // lect-w03-functions:39, list item, printed "object" between Functions and Classes; same list item at lect-w01-about:92
    """Objekt"""
      -> ("""Objects"""),
    // lect-w03-functions:84, syntax template after \code{def}; was copied through in Swedish
    """funktionsnamn(parameterdeklarationer): returtyp = uttryck"""
      -> ("""functionName(parameterDeclarations): returnType = expression"""),
    // lect-w03-functions:92, printed "A function has a main" (huvud = head/header)
    """En funktion har ett \Emph{huvud} och efter \code{=} kommer dess \Emph{kropp}."""
      -> ("""A function has a \Emph{header}, and after \code{=} comes its \Emph{body}."""),
    // lect-w03-functions:93, printed "A given name function declared with the keyword"
    """En \Alert{namngiven} funktion \Emph{deklareras} med nyckelordet"""
      -> ("""A \Alert{named} function is \Emph{declared} with the keyword"""),
    // lect-w03-functions:96, printed "Parameters bind to arguments at call"; brace-unbalanced like the key
    """Parametrar} binds till \Emph{argument} vid \Alert{anrop}."""
      -> ("""Parameters} are bound to \Emph{arguments} at a \Alert{call}."""),
    // lect-w03-functions:97, was Swedish
    """Uttrycket i funktionens kropp \Emph{evalueras} vid \Alert{varje anrop}."""
      -> ("""The expression in the function body is \Emph{evaluated} at \Alert{every call}."""),
    // lect-w03-functions:117, printed "Overridden functions"; the slide is about overloading
    """Överlagrade funktioner i samma namnrymd:"""
      -> ("""Overloaded functions in the same namespace:"""),
    // lect-w03-functions:130, printed "they are various functions"
    """Trots att de har \Emph{samma namn} är de \Alert{olika funktioner}; kompilatorn kan skilja dem åt med hjälp av de \Alert{olika parameterlistorna}."""
      -> ("""Even though they have the \Emph{same name}, they are \Alert{different functions}; the compiler can tell them apart by their \Alert{different parameter lists}."""),
    // lect-w03-functions:220, printed "a activation record" and "Local variables"
    """På anropsstacken läggs en \Emph{aktiveringspost}  för varje funktionsanrop med plats för \Alert{parametrar} och \Alert{lokala variabler}."""
      -> ("""On the call stack, an \Emph{activation record} is pushed for each function call, with space for \Alert{parameters} and \Alert{local variables}."""),
    // lect-w03-functions:221, printed "Activation post are deleted"
    """Aktiveringsposten \Alert{raderas} när \Emph{returvärdet} har levererats."""
      -> ("""The activation record is \Alert{removed} when the \Emph{return value} has been delivered."""),
    // lect-w03-functions:224, the footnote linked sv.wikipedia and read "heapsv.wikipedia.org"; brace-unbalanced like the key
    """Objektheapen}: I objektheapen\footnote{\href{https://en.wikipedia.org/wiki/Memory_management}{en.wikipedia.org/wiki/Memory\_management}}$^{,}$\footnote{Ej att förväxlas med datastrukturen heap  \href{https://sv.wikipedia.org/wiki/Heap}{sv.wikipedia.org/wiki/Heap}} sparas alla objekt (data) som allokeras under körning."""
      -> ("""Object heap}: In the object heap\footnote{\href{https://en.wikipedia.org/wiki/Memory_management}{en.wikipedia.org/wiki/Memory\_management}}$^{,}$\footnote{Not to be confused with the data structure heap: \href{https://en.wikipedia.org/wiki/Heap_(data_structure)}{en.wikipedia.org/wiki/Heap\_(data\_structure)}} all objects (data) allocated at runtime are stored."""),
    // lect-w03-functions:274, printed "Stacken contains"; brace-unbalanced like the key
    """Stacken} med 3 aktiveringsposter då f anropar g som anropar h:"""
      -> ("""The stack} with 3 activation records when f calls g, which calls h:"""),
    // lect-w03-functions:306, printed "Study carefully The printing of the call stack"
    """När du letar buggar vid körtidsfel har du nytta av att \Alert{noga studera} \Emph{utskriften av anropsstacken} :"""
      -> ("""When you hunt for bugs after a runtime error, it pays to \Alert{study carefully} the \Emph{stack trace}, the printout of the call stack:"""),
    // lect-w03-functions:359, dropped "Java" from "Java-klass"
    """Singelobjekt i Scala kodas som en Java-klass med dollar-tecken efter namnet, eftersom det inte finns singelobjekt i JVM."""
      -> ("""Singleton objects in Scala are compiled to a Java class with a dollar sign after the name, since the JVM has no singleton objects."""),
    // lect-w03-functions:404, printed "With help only the function name we get the function that has a value"
    """Med hjälp \Alert{enbart} \Emph{funktionsnamnet} får vi funktionen som har ett \Alert{värde} (inga argument har applicerats än):"""
      -> ("""Using \Alert{only} the \Emph{function name}, we get the function as a \Alert{value} (no arguments have been applied yet):"""),
    // lect-w03-functions:451, second map slide, printed "takes a function that takes an argument"; the unit embeds the REPL, written out in English
    """Metoden \Emph{\texttt{map}} fungerar på alla Scala-samlingar och tar \Emph{en funktion som argument} och applicerar denna funktion på alla element och \Alert{skapar en ny samling} med resultaten:""" + "\n" + """\begin{REPL}""" + "\n" + """scala> xs.map(öka)""" + "\n" + """val res0: scala.collection.immutable.Vector[Int] = Vector(2, 3, 4)""" + "\n" + """""" + "\n" + """scala> xs.map(minska)""" + "\n" + """val res1: scala.collection.immutable.Vector[Int] = Vector(0, 1, 2)""" + "\n" + """\end{REPL}""" + "\n" + """Metoden \Emph{\texttt{map}} är en smidig och ofta använd \Alert{högre ordningens funktion}."""
      -> ("""The method \Emph{\texttt{map}} works on all Scala collections; it takes \Emph{a function as an argument}, applies this function to all elements and \Alert{creates a new collection} with the results:""" + "\n" + """\begin{REPL}""" + "\n" + """scala> xs.map(increase)""" + "\n" + """val res0: scala.collection.immutable.Vector[Int] = Vector(2, 3, 4)""" + "\n" + """""" + "\n" + """scala> xs.map(decrease)""" + "\n" + """val res1: scala.collection.immutable.Vector[Int] = Vector(0, 1, 2)""" + "\n" + """\end{REPL}""" + "\n" + """The method \Emph{\texttt{map}} is a handy and frequently used \Alert{higher-order function}."""),
    // lect-w03-functions:485, printed "A real function"; the \Eng{pure} gloss says pure
    """En \Emph{äkta}  funktion är en funktion som ger ett resultat som \Alert{enbart} beror av dess argument."""
      -> ("""A \Emph{pure} function is a function whose result depends \Alert{only} on its arguments."""),
    // lect-w03-functions:485, printed "Therefore, like"
    """Alltså som funktioner i matematiken."""
      -> ("""Just like functions in mathematics."""),
    // lect-w03-functions:486, printed "A true (mathematical) function"
    """En äkta (matematisk) funktion är \Emph{referentiellt transparent} . Det innebär att \Alert{varje anrop} \Emph{kan bytas ut} mot \Alert{värdet av} \Emph{funktionskroppen} där parametrarna ersatts med motsvarande argument före evaluering."""
      -> ("""A pure (mathematical) function is \Emph{referentially transparent}. This means that \Alert{every call} \Emph{can be replaced} with \Alert{the value of} the \Emph{function body}, with the parameters replaced by the corresponding arguments before evaluation."""),
    // lect-w03-functions:495, printed "the same each time when the function"
    """Resultatet av \code{add(41, 1)} blir \Emph{samma varje gång} funktionen appliceras med dessa argument"""
      -> ("""The result of \code{add(41, 1)} is \Emph{the same every time} the function is applied to these arguments"""),
    // lect-w03-functions:496, printed "not reference transparent"
    """Alltså: \emph{ej referentiellt transparent}."""
      -> ("""So: \emph{not referentially transparent}."""),
    // lect-w03-functions:501, slide title, printed "random"
    """Exempel på oäkta funktioner: slumptal"""
      -> ("""Examples of impure functions: random numbers"""),
    // lect-w03-functions:516, printed "placeholder random number sequences"
    """Med klassen \code{scala.util.Random} kan man skapa \Emph{pseudo}-slumptalssekvenser."""
      -> ("""With the class \code{scala.util.Random} you can create \Emph{pseudo}-random number sequences."""),
    // lect-w03-functions:526, printed "If one not gives a seed"
    """Om man \Alert{inte} ger ett \Emph{frö} så sätts fröet till ''\emph{a value very likely to be distinct from any other invocation of this constructor}''. Då vet vi inte vilket fröet blir och det blir olika varje gång man kör programmet."""
      -> ("""If you do \Alert{not} give a \Emph{seed}, the seed is set to ''\emph{a value very likely to be distinct from any other invocation of this constructor}''. Then we do not know which seed it will be, and it will be different every time the program runs."""),
    // lect-w03-functions:558, printed "since the reserved symbol combination" (sedan = then)
    """sedan den reserverade teckenkombinationen"""
      -> ("""then the reserved character combination"""),
    // lect-w03-functions:601, printed "are called placeholder and provide a concise way"; the unit embeds a Code block
    """Understreck i funktionslitteraler kallas \Emph{platshållare}  och medger ett förkortat skrivsätt \Alert{om} den parameter som understrecket representerar används \Alert{endast en gång}.""" + "\n" + """\begin{Code}[basicstyle=\ttfamily\fontsize{10}{12}\selectfont]""" + "\n" + """_ + 1""" + "\n" + """\end{Code}""" + "\n" + """Ovan expanderas av kompilatorn till följande funktionslitteral"""
      -> ("""Underscores in function literals are called \Emph{placeholders} and allow a shorter notation \Alert{if} the parameter that the underscore represents is used \Alert{only once}.""" + "\n" + """\begin{Code}[basicstyle=\ttfamily\fontsize{10}{12}\selectfont]""" + "\n" + """_ + 1""" + "\n" + """\end{Code}""" + "\n" + """The compiler expands the above into the following function literal"""),
    // lect-w03-functions:605, printed "(d where the name"; the unit embeds two Code blocks
    """(där namnet på parametern är godtyckligt):""" + "\n" + """\begin{Code}[basicstyle=\ttfamily\fontsize{10}{12}\selectfont]""" + "\n" + """x => x + 1""" + "\n" + """\end{Code}""" + "\n" + """\pause""" + "\n" + """Det kan förekomma flera understreck; det första avser första parametern, det andra avser andra parametern etc.""" + "\n" + """\begin{Code}[basicstyle=\ttfamily\fontsize{10}{12}\selectfont]""" + "\n" + """_ + _""" + "\n" + """\end{Code}""" + "\n" + """\pause""" + "\n" + """... expanderas till:"""
      -> ("""(where the name of the parameter is arbitrary):""" + "\n" + """\begin{Code}[basicstyle=\ttfamily\fontsize{10}{12}\selectfont]""" + "\n" + """x => x + 1""" + "\n" + """\end{Code}""" + "\n" + """\pause""" + "\n" + """There can be several underscores; the first refers to the first parameter, the second to the second parameter, etc.""" + "\n" + """\begin{Code}[basicstyle=\ttfamily\fontsize{10}{12}\selectfont]""" + "\n" + """_ + _""" + "\n" + """\end{Code}""" + "\n" + """\pause""" + "\n" + """... expands to:"""),
    // lect-w03-functions:671, printed "Do you want the function as value – Write only your name"
    """Vill du ha funktionen som värde -- \Emph{skriv bara namnet} och inte parameterlistan:"""
      -> ("""If you want the function as a value -- \Emph{write only its name}, not the parameter list:"""),
    // lect-w03-functions:677, printed "At empty parameter list an anonymous function is needed"
    """MEN: Vid \Alert{tom parameterlista} behövs anonym funktion som \Emph{fördröjer anrop} för att få motsvarande funktionsvärde:"""
      -> ("""BUT: with an \Alert{empty parameter list}, you need an anonymous function that \Emph{delays the call} to get the corresponding function value:"""),
    // lect-w03-functions:689, printed "an thunk"; brace-unbalanced like the key
    """Notera typen: \code{() => Int} ~~Ett sådant funktionsvärde kallas \Alert{thunk"""
      -> ("""Note the type: \code{() => Int} ~~Such a function value is called a \Alert{thunk"""),
    // lect-w03-functions:690, printed "Suggested Swedish name: think (because thunk is a pun on think = think)" -- a Swedish coinage has no English counterpart
    """Förslag på svenskt namn: \Emph{tånk}   (eftersom thunk är en ordvits på \emph{think} = tänk)"""
      -> ("""The name is a pun: \emph{thunk} is a playful past tense of \emph{think}."""),
    // lect-w03-functions:698, slide title; the code below it says repeat (perFileId)
    """Hur fungerar egentligen \texttt{upprepa} i Kojo?"""
      -> ("""How does \texttt{repeat} actually work in Kojo?"""),
    // lect-w03-functions:739, Kluring printed "Why is hej printed" above output that says hi; the unit embeds both REPL blocks, written out in English
    """Det vi sett hittills är \Emph{värdeanrop}: argumentet evalueras \Alert{först} innan dess \Alert{värde} \emph{sedan} appliceras:""" + "\n" + """\begin{REPL}""" + "\n" + """scala> def byValue(n: Int): Unit = for i <- 1 to n do print(" " + n)""" + "\n" + """""" + "\n" + """scala> byValue(21 + 21)""" + "\n" + """ 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42""" + "\n" + """""" + "\n" + """scala> byValue({print(" hej"); 21 + 21})""" + "\n" + """ hej 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42""" + "\n" + """\end{REPL}""" + "\n" + """\pause""" + "\n" + """Men man kan med \code{=>} före parametertypen åstadkomma \Emph{namnanrop}: argumentet \Alert{''klistras in''} i stället för \Alert{namnet} och evalueras \Alert{varje gång} (kallas även \Emph{fördröjd evaluering}):""" + "\n" + """\begin{REPL}""" + "\n" + """scala> def byName(n: => Int): Unit = for i <- 1 to n do print(" " + n)""" + "\n" + """""" + "\n" + """scala> byName({print(" hej"); 21 + 21})""" + "\n" + """ hej hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42 hej 42""" + "\n" + """\end{REPL}""" + "\n" + """\Alert{Kluring}: Varför skrivs ''hej'' ut en extra gång i början?"""
      -> ("""What we have seen so far is \Emph{call by value}: the argument is evaluated \Alert{first}, and its \Alert{value} is \emph{then} applied:""" + "\n" + """\begin{REPL}""" + "\n" + """scala> def byValue(n: Int): Unit = for i <- 1 to n do print(" " + n)""" + "\n" + """""" + "\n" + """scala> byValue(21 + 21)""" + "\n" + """ 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42""" + "\n" + """""" + "\n" + """scala> byValue({print(" hi"); 21 + 21})""" + "\n" + """ hi 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42 42""" + "\n" + """\end{REPL}""" + "\n" + """\pause""" + "\n" + """But with \code{=>} before the parameter type you get \Emph{call by name}: the argument is \Alert{''pasted in''} in place of the \Alert{name} and evaluated \Alert{every time} (also called \Emph{delayed evaluation}):""" + "\n" + """\begin{REPL}""" + "\n" + """scala> def byName(n: => Int): Unit = for i <- 1 to n do print(" " + n)""" + "\n" + """""" + "\n" + """scala> byName({print(" hi"); 21 + 21})""" + "\n" + """ hi hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42 hi 42""" + "\n" + """\end{REPL}""" + "\n" + """\Alert{Puzzle}: Why is ''hi'' printed an extra time at the beginning?"""),
    // lect-w03-functions:757, printed "handout:"
    """ledtråd:"""
      -> ("""hint:"""),
    // lect-w03-functions:762, printed "So here we have seen how to do:"
    """Så här har vi sett nyss att man man göra:"""
      -> ("""Here is what we just saw you can do:"""),
    // lect-w03-functions:771, was Swedish; brace-unbalanced like the key
    """om} parameterlistan har \Alert{exakt en} parameter."""
      -> ("""if} the parameter list has \Alert{exactly one} parameter."""),
    // lect-w03-functions:761, slide title, printed "Parentheses around single parameter" (klammerparentes = curly brace)
    """Klammerparenteser vid ensam parameter"""
      -> ("""Curly braces around a single parameter"""),
    // lect-w03-functions:65, list item, printed "single parameter parentheses"
    """klammerparentes vid ensam paramenter"""
      -> ("""curly braces around a single parameter"""),
    // lect-w03-functions:783, printed "By combine multiple parameter lists"; the unit embeds the Code block, written out in English
    """Genom att \Alert{kombinera} \Emph{multipla parameterlistor} med \Emph{namnanrop} med \Emph{klammerparentes vid ensam parameter} kan vi skapa vår egen kontrollstruktur: \code{upprepa} \pause""" + "\n" + """\begin{Code}""" + "\n" + """upprepa(42){""" + "\n" + """  if math.random() < 0.5 then print(" gurka")""" + "\n" + """  else print(" tomat")""" + "\n" + """}""" + "\n" + """\end{Code}""" + "\n" + """Hur då?"""
      -> ("""By \Alert{combining} \Emph{multiple parameter lists} with \Emph{call by name} and \Emph{curly braces around a single parameter}, we can create our own control structure: \code{repeat} \pause""" + "\n" + """\begin{Code}""" + "\n" + """repeat(42){""" + "\n" + """  if math.random() < 0.5 then print(" cucumber")""" + "\n" + """  else print(" tomato")""" + "\n" + """}""" + "\n" + """\end{Code}""" + "\n" + """How?"""),
    // lect-w03-functions:813, printed "instead of parentheses for a single parameter"; the unit embeds the Code block, written out in English
    """Du kan i Scala 3 i stället för klammerparentes vid ensam parameter använda kolon för att få färre ''krullisar'' .""" + "\n" + """\begin{Code}""" + "\n" + """  upprepa(42):""" + "\n" + """    if math.random() < 0.5 """ + "\n" + """    then print(" gurka")""" + "\n" + """    else print(" tomat")""" + "\n" + """\end{Code}""" + "\n" + """Denna förenklade syntax föregicks av långa diskussioner innan den till slut accepterades.\footnote{""" + "\n" + """Den nyfikne kan läsa förslaget före omröstning här:"""
      -> ("""In Scala 3 you can use a colon instead of curly braces around a single parameter, to get ''fewer braces''.""" + "\n" + """\begin{Code}""" + "\n" + """  repeat(42):""" + "\n" + """    if math.random() < 0.5 """ + "\n" + """    then print(" cucumber")""" + "\n" + """    else print(" tomato")""" + "\n" + """\end{Code}""" + "\n" + """This simplified syntax was preceded by long discussions before it was finally accepted.\footnote{""" + "\n" + """The curious can read the proposal as it stood before the vote here:"""),
    // lect-w03-functions:69, list item
    """stegade funktioner (''Curry-funktioner'')"""
      -> ("""curried functions"""),
    // lect-w03-functions:825, printed "stepped functions"
    """Om en funktion har multipla parameterlistor kan man skapa \Emph{stegade funktioner} , även kallat \Emph{partiellt applicerade} funktioner  eller \Emph{''Curry''-funktioner}."""
      -> ("""If a function has multiple parameter lists, you can create \Emph{curried functions}, also called \Emph{partially applied} functions."""),
    // lect-w03-functions:848, printed "in a functions object"
    """Funktionen \code{g} \Alert{fångar} den lokala variabeln \code{a} i ett funktionsobjekt."""
      -> ("""The function \code{g} \Alert{captures} the local variable \code{a} in a function object."""),
    // lect-w03-functions:901, printed "In the activation post"
    """I aktiveringsposten sparas varje returvärde som gör att \code{5 * (4 * (3 * (2 * 1)))} kan beräknas."""
      -> ("""Each activation record keeps its return value, which is what allows \code{5 * (4 * (3 * (2 * 1)))} to be computed."""),
    // lect-w03-functions:942, printed "processed with advantage"
    """Dessa datastrukturer bearbetas med fördel med rekursiva algoritmer."""
      -> ("""These data structures are well suited to processing with recursive algorithms."""),
    // lect-w03-functions:958, printed "compiler output that occurs first when you save" (först = only)
    """Ändringar bevakas och du kan tydligt se ev. felmeddelande i en kompilator-utskrift som sker först när du sparar din ändring med Ctrl+S."""
      -> ("""Changes are watched, and any error messages show up clearly in the compiler output, which appears only when you save your change with Ctrl+S."""),
    // lect-w03-functions:959, printed "You misses an error message"
    """Du \Alert{slipper} felmeddelande som beror på att du ännu inte skrivit klart..."""
      -> ("""You \Alert{avoid} error messages caused by code you have not finished writing yet..."""),
    // lect-w03-functions:52, slide-only title, printed "If this week's topic"
    """Om veckans tema: Funktioner"""
      -> ("""About this week's topic: Functions"""),
    // w03-functions-exercise-goals:6, printed "true and false functions"
    """Kunna förklara skillnaden mellan äkta och ''oäkta'' funktioner."""
      -> ("""Be able to explain the difference between pure and ''impure'' functions."""),
    // w03-functions-exercise-goals:13, printed "staged functions (also known as curried functions)"
    """Känna till att det går att partiellt applicera argument på funktioner med uppdelad parameterlista för att skapa s.k. stegade funktioner (ä.k. curry-funktioner)."""
      -> ("""Know that arguments can be partially applied to functions with a split parameter list, to create so-called curried functions."""),
    // w03-functions-exercise-goals:18, printed "using namnanrop"
    """Känna till att det går att skapa egna kontrollstrukturer med hjälp av namnanrop."""
      -> ("""Know that you can create your own control structures using call by name."""),
    // w03-functions-exercise:161, Task 4, was Swedish
    """Ladda ner spelet nedan \footnote{""" + "\n" + """\url{https://raw.githubusercontent.com/lunduniversity/introprog/master/compendium/examples/AliensOnEarth.scala}} och studera koden."""
      -> ("""Download the game below\footnote{""" + "\n" + """\url{https://raw.githubusercontent.com/lunduniversity/introprog/master/compendium/examples/AliensOnEarth.scala}} and study the code."""),
    // w03-functions-exercise:209, Task 4 tips, printed "in one own terminal window"
    """När jag kodar har jag REPL igång i ett eget terminalfönster och min kodeditor i ett annat fönster."""
      -> ("""When I code, I have the REPL running in a terminal window of its own and my code editor in another window."""),
    // w03-functions-exercise:241, Task 5, footnote printed "Purified functions adhere by definition"
    """En äkta funktion%""" + "\n" + """\footnote{Äkta funktioner uppfyller per definition  \textit{referentiell transparens}  som du kan läsa mer om här:  \href{https://simple.wikipedia.org/wiki/Referential_transparency}{simple.wikipedia.org/wiki/Referential\_transparency}}""" + "\n" + """ ger alltid samma resultat med samma argument (så som vi är vana vid inom matematiken) och har inga externt observerbara sidoeffekter (till exempel utskrifter)."""
      -> ("""A pure function%""" + "\n" + """\footnote{Pure functions are by definition \textit{referentially transparent}; you can read more about this here: \href{https://simple.wikipedia.org/wiki/Referential_transparency}{simple.wikipedia.org/wiki/Referential\_transparency}}""" + "\n" + """ always returns the same result for the same arguments (as we are used to in mathematics) and has no externally observable side effects (for example, printing)."""),
    // w03-functions-exercise:274, Task 5 solution, printed "are actual"
    """Funktionerna  \code{inc}, \code{addY} och \code{isPalindrome} är äkta."""
      -> ("""The functions \code{inc}, \code{addY} and \code{isPalindrome} are pure."""),
    // w03-functions-exercise:316, Task 7, printed "instead a colon => is used" (likhetstecken = equals sign)
    """Syntaxen \code{(i: Int) => i + 1} är en litteral för att skapa ett \emph{funktionsvärde} (kallas även \emph{anonym funktion} eller \emph{lambda-uttryck}). Syntaxen liknar den för funktionsdeklarationer, men nyckelordet \code{def} saknas i funktionshuvudet och i stället för likhetstecken används \code{=>} för att avskilja parameterlistan från funktionskroppen."""
      -> ("""The syntax \code{(i: Int) => i + 1} is a literal for creating a \emph{function value} (also called an \emph{anonymous function} or a \emph{lambda expression}). The syntax resembles that of function declarations, but the keyword \code{def} is missing from the function header, and instead of an equals sign, \code{=>} separates the parameter list from the function body."""),
    // w03-functions-exercise:347, Task 8, printed "evaluated each time it is called"
    """Namnanrop skrivs med en raket efter kolon före parametertypen och innebär att argumentet evalueras på plats varje gång."""
      -> ("""Call by name is written with a rocket \code{=>} after the colon, before the parameter type, and means that the argument is evaluated in place every time it is used."""),
    // w03-functions-exercise:349, Task 8; brace-unbalanced like the key (the footnote closes outside it)
    """Använd namnanrop i kombination med en uppdelad parameterlista och skapa din egen kontrollstruktur enligt nedan.\footnote{Det är så loopen \code{upprepa} i Kojo är definierad."""
      -> ("""Use call by name in combination with a split parameter list to create your own control structure as below.\footnote{This is how the loop \code{upprepa} is defined in Kojo."""),
    // w03-functions-exercise:359, Task 8, printed "fewer parentheses by employing colons"
    """Testa din kontrollstruktur i REPL. Låt upprepa 100 gånger att ett slumptal mellan 1 och 6 dras och sedan skrivs ut. Prova även att använda färre klammerparenteser med hjälp av kolon."""
      -> ("""Test your control structure in the REPL. Use it to draw and print a random number between 1 and 6, 100 times. Also try using fewer curly braces with the help of a colon."""),
    // w03-functions-exercise:407, Task 9 solution, printed "eventually the error might occur"
    """eventuellt kan felet inträffa i standardbibliotekets funktioner och då är din egen funktion tidigare i anropskedjan"""
      -> ("""the error may occur in a function of the standard library, in which case your own function is earlier in the call chain"""),
    // w03-functions-exercise:97, Task 2 solution, printed "Further, more exact explanation: An parameter"; brace-unbalanced like the key
    """Längre, mer exakt förklaring:} En \textbf{parameter} är en deklaration av en oföränderlig variabel i ett funktionshuvud vars namn finns tillgängligt lokalt i funktionskroppen."""
      -> ("""Longer, more exact explanation:} A \textbf{parameter} is a declaration of an immutable variable in a function header, whose name is available locally in the function body."""),
    // w03-functions-exercise:97, Task 2 solution, printed "An parameter is an expression" -- the definition of argument named the wrong term
    """Ett \textbf{argument} är ett uttryck som  appliceras på en funktion vid anrop."""
      -> ("""An \textbf{argument} is an expression that is applied to a function at a call."""),
    // w03-functions-exercise:466, Task 10 solution, printed "It becomes -100 thereafter"
    """Det blir \code{-100} efter som"""
      -> ("""It is \code{-100} since"""),
    // w03-functions-exercise:468, Task 10 solution
    """Det blir \code{15} eftersom det nästlade anropet motsvarar"""
      -> ("""It is \code{15}, because the nested call corresponds to"""),
    // w03-functions-exercise:470, Task 10 solution
    """Det blir \code{185} eftersom det nästlade anropet motsvarar"""
      -> ("""It is \code{185}, because the nested call corresponds to"""),
    // w03-functions-exercise:472, Task 10 solution; printed "codeByte.MinValue" from a `\  code` typo in the Swedish source (also visible in the Swedish pdf)
    """Det blir \code{256} eftersom \code{Byte.MaxValue == 127} och \  code{Byte.MinValue == -128} och"""
      -> ("""It is \code{256}, because \code{Byte.MaxValue == 127} and \code{Byte.MinValue == -128} and"""),
    // w03-functions-exercise:535, Task 13 title, printed "Function that returns a value"
    """Funktion som äkta värde."""
      -> ("""Function as a first-class value."""),
    // w03-functions-exercise:580, Task 13 solution, printed "f1 and f3 is of type"
    """och \code{f3} är av typen \code{() => Unit} och \code{f2} av typen \code{String => Unit}."""
      -> ("""and \code{f3} are of type \code{() => Unit}, and \code{f2} is of type \code{String => Unit}."""),
    // w03-functions-exercise:582, Task 13 solution, printed "is of two different"
    """och \code{f2} är av två olika funktionstyper."""
      -> ("""and \code{f2} have two different function types."""),
    // w03-functions-exercise:584, Task 13 solution, printed "Yes, it's going well."
    """Ja, det går fint."""
      -> ("""Yes, that works fine."""),
    // w03-functions-exercise:703, Task 17, printed "declare that => call by name will occur, using the syntax before the parameter type"
    """Man kan också i Scala (men inte i Java) med syntaxen \code{=>} framför parametertypen deklarera att \emph{namnanrop} ska ske, vilket innebär att evalueringen av argumentuttrycket \emph{fördröjs} och sker \emph{varje gång} namnet används i metodkroppen."""
      -> ("""In Scala (but not in Java) you can also declare, with the syntax \code{=>} before the parameter type, that \emph{call by name} should occur, which means that the evaluation of the argument expression is \emph{delayed} and happens \emph{every time} the name is used in the method body."""),
    // w03-functions-exercise:746, Task 17 solution, printed "because the val variables are assigned"
    """Utskriften sker en gång eftersom \code{val}-variabler tilldelas sitt värde en gång för alla vid den fördröjda initialiseringen."""
      -> ("""The output occurs only once, because a \code{val} is assigned its value once and for all, at the delayed initialization."""),
    // w03-functions-exercise:762, Task 18 (the \ref prints 7, not 8, in both languages: the \label sits before \Task)
    """Fördelen med \code{upprepa} i uppgift \ref{func:upprepa} är att den är koncis och lättanvänd."""
      -> ("""The advantage of \code{upprepa} in task \ref{func:upprepa} is that it is concise and easy to use."""),
    // w03-functions-exercise:811, Task 19 title, printed "stepped functions"
    """Uppdelad parameterlista och stegade funktioner."""
      -> ("""Split parameter list and curried functions."""),
    // w03-functions-exercise:823, Task 19, printed "stepped functions" and "Also known as Curry functions"
    """En fördel med uppdelade parameterlistor är att man kan skapa s.k. \emph{stegade funktioner}\footnote{Kallas även Curry-funktioner efter matematikern och logikern Haskell Brooks Curry.} där argumenten är partiellt applicerade."""
      -> ("""One advantage of split parameter lists is that you can create so-called \emph{curried functions}\footnote{Named after the mathematician and logician Haskell Brooks Curry.} where the arguments are partially applied."""),
    // w03-functions-exercise:912, Task 20 solution, printed "a final repetition"
    """Resultatet blir en ändlig  repetition."""
      -> ("""The result is a finite repetition."""),
    // w03-functions-exercise:913, Task 20 solution, printed "If the delay decreases to"
    """Vid -128 blir det \emph{overflow} eftersom bitarna inte räcker till för större negativa tal och räkningen börjar om på 127. (Om minskar fördröjningen till \code{Thread.sleep(1)} blir det ganska snabbt \emph{stack overflow})"""
      -> ("""At -128 there is an \emph{overflow}, because the bits are not enough for more negative numbers, and the count starts over at 127. (If you reduce the delay to \code{Thread.sleep(1)}, you quite soon get a \emph{stack overflow})"""),
    // w03-functions-exercise:919, Task 20 solution, printed "as both the base case and the recursive call are constructed. Please include"
    """Den sista raden leder till många fler rekursiva anrop, så som basvillkoret och det rekursiva anropet är konstruerade. Lägg gärna in en \code{println}-sats före det rekursiva anropet och undersök i detalj vad som sker."""
      -> ("""The last line leads to many more recursive calls, given how the base condition and the recursive call are constructed. Feel free to add a \code{println} statement before the recursive call and examine in detail what happens."""),
    // w03-functions-exercise:948, Task 21 solution, printed "an expression efter that recurses" (efter was in \code{})
    """är inte svansrekursiv eftersom den har ett uttryck \code{efter} det rekursiva anropet."""
      -> ("""is not tail-recursive, because it has an expression \emph{after} the recursive call."""),
    // w03-functions-exercise:948, Task 21 solution, printed "When condition countdown2(10000) is not met"
    """Vid \code{countdown2(10000)} uppfylls inte basvillkoret innan det blir \code{StackOverflowError}."""
      -> ("""With \code{countdown2(10000)}, the base condition is not reached before a \code{StackOverflowError} occurs."""),
    // w03-functions-exercise:958, Task 22, printed "risk of a full stack"
    """Detta kan användas i de fall man vill vara helt säker på att kompilatorn kan optimera koden och det inte kan finnas risk för en överfull stack  på grund av för djup anropsnästling."""
      -> ("""This can be used when you want to be completely sure that the compiler can optimize the code, so that there is no risk of a stack overflow from too deeply nested calls."""),
    // w03-functions-exercise:978, Task 22 solution, printed "And heaven's sake, it goes fast!!"
    """Och himla snabbt går det!!"""
      -> ("""And it is blazingly fast!!"""),
    // w03-functions-lab:56, printed "a lively fantasy location" and "Chemcentrum" (Kemicentrum is the building's name)
    """Beskriv en läskig fantasiplats där användaren befinner sig, till exempel en grotta | en källare | ett rymdskepp | Kemicentrum."""
      -> ("""Describe a spooky fantasy place where the user is, for example a cave | a basement | a spaceship | Kemicentrum."""),
    // w03-functions-lab:57, printed "fancy weapons ... ornamental top | fool's hat | poisoned candy"
    """Låt användaren välja mellan fåniga vapen, till exempel golvmopp | örontops | foliehatt | förgiftad kexchoklad."""
      -> ("""Let the user choose between silly weapons, for example a floor mop | a cotton bud | a tinfoil hat | a poisoned chocolate wafer."""),
    // w03-functions-lab:59, printed "For some kind of points"
    """Inför någon slags poäng som redovisas under spelets gång och i slutet."""
      -> ("""Keep some kind of score that is shown during the game and at the end."""),
    // w03-functions-lab:60, printed "For various types of points"
    """Inför olika sorters poäng för hälsa, stridskraft, uppnådd skicklighetsnivå, etc."""
      -> ("""Keep different kinds of points for health, combat strength, skill level reached, etc."""),
    // w03-functions-lab:61, printed "Include cute comments" (knasiga = silly)
    """Fråga användaren om mer eller mindre relevanta detaljer: namn | skonummer | favorithusdjur. Ge knasiga kommentarer där dessa detaljer ingår som delsträngar."""
      -> ("""Ask the user for more or less relevant details: name | shoe size | favorite pet. Make silly comments that include these details as substrings."""),
    // w03-functions-lab:64, printed "give points thereafter"
    """Mät hur lång tid det tar för användaren att klara ditt spel och ge poäng därefter."""
      -> ("""Measure how long it takes the user to complete your game and award points accordingly."""),
    // w03-functions-lab:65, printed \code{"NU!"}
    """Kolla reaktionstiden hos användaren genom att mäta tiden det tar att trycka Enter efter att man fått vänta en slumpmässig tid på att strängen \code{"NU!"} skrivs ut. Om man trycker Enter innan startutskriften ges blir den uppmätta tiden 0 och på så sätt kan ditt program detektera att användaren har tryckt för tidigt. Mät reaktionstiden upprepade gånger och ge poäng efter medelvärdet."""
      -> ("""Check the user's reaction time by measuring how long it takes to press Enter after waiting a random amount of time for the string \code{"NOW!"} to be printed. If Enter is pressed before the start output is given, the measured time is 0, so your program can detect that the user pressed too early. Measure the reaction time repeatedly and award points based on the average."""),
    // w03-functions-lab:70, printed "fuskcode"
    """Gör det möjligt att ge ett extra argument med en ''fuskkod'' som ger användaren speciella förmågor eller på annat sätt underlättar för användaren under spelets gång."""
      -> ("""Make it possible to give an extra argument with a ''cheat code'' that gives the user special powers or otherwise makes things easier for the user during the game."""),
    // w03 chaphead item, printed "parameter" (the item above it IS parameter); identity, argument is English
    """argument"""
      -> ("""argument"""),
    // lect-w03-functions:282 table cell (variable n), printed "new"; identity
    """n"""
      -> ("""n"""),
    // ── chapter 7: lect-w07-*, w07-sequences-exercise(-goals), w07-sequences-lab ──
    // Prose keys copied from autotranslate/scratch/unit-probe.scala `clean:` output by a script.
    // Units that embed a Code/REPL block are written out whole, in English, because an Override
    // value is used verbatim. A value that starts with a space continues a unit that opens right
    // after a masked \code{}: the splice is verbatim.
    // w07 chaphead item, printed "List" (so the list read List, List); identity, Seq is the type
    """Seq"""
      -> ("""Seq"""),
    // w07 chaphead item, printed "sortBy" (so the list read sortBy, sortBy); identity
    """sortWith"""
      -> ("""sortWith"""),
    // w07 chaphead item, printed "indexOfFirst"; identity
    """indexOf"""
      -> ("""indexOf"""),
    // w07 chaphead item, printed "indexOfFirst"; identity
    """indexWhere"""
      -> ("""indexWhere"""),
    // w07 chaphead item, printed "search"; identity
    """find"""
      -> ("""find"""),
    // w07 chaphead item, printed "BufferedArray"; identity
    """ArrayBuffer"""
      -> ("""ArrayBuffer"""),
    // lect-w07-seq:263-267, the seven CUTFSSR problems, all in the -ing form so the letters spell the
    // mnemonic; CUTFSSR keeps the rhyme on "Back in the USSR" (BR 2026-12-19)
    """Transformering}: applicera en \Alert{funktion} på \Emph{alla} element"""
      -> ("""Transforming}: apply a \Alert{function} to \Emph{all} elements"""),
    """Sökning} efter ett element som uppfyller ett \Alert{sökkriterium"""
      -> ("""Searching} for an element that meets a \Alert{search criterion"""),
    """Registrering} kategorisera eller \Alert{räkna element} med vissa egenskaper"""
      -> ("""Registering}: categorize or \Alert{count elements} with certain properties"""),
    // registrering = "registering" everywhere it names the algorithm pattern (glossary concept
    // Registration, BR 2026-12-19); plain prose about counting occurrences stays "counting".
    // lect-w07-register:6, :8 (section and slide title)
    """Registrering"""
      -> ("""Registering"""),
    // lect-w07-register:10
    """Registrering} innefattar algoritmer för att kategorisera eller räkna antalet förekomster av element med vissa specifika egenskaper."""
      -> ("""Registering} includes algorithms for categorizing or counting the number of occurrences of elements with certain specific properties."""),
    // lect-w07-register:27, :50 (slide titles)
    """Registrering av tärningskast i"""
      -> ("""Registering dice rolls in"""),
    // lect-w12-algorithms:9
    """Exempel: SWAP, MIN, Registrering, Sökning, Sortering"""
      -> ("""Example: SWAP, MIN, registering, searching, sorting"""),
    // the bare concept word in the generated w07 chapter head and concept quiz rows
    """registrering"""
      -> ("""registering"""),
    // w07-sequences-exercise-goals
    """Kunna implementera heltalsregistrering i en heltalsarray."""
      -> ("""Be able to implement registering of integers in an integer array."""),
    // w07-sequences-exercise:575, :579
    """Labbförberedelse: Implementera heltalsregistrering i Array."""
      -> ("""Lab preparation: Implement registering of integers in Array."""),
    """Registrering innebär att man räknar antalet förekomster av olika värden."""
      -> ("""Registering means that you count the number of occurrences of different values."""),
    // w09-setmap-exercise:349, :568 (task titles)
    """Registrering i förändringsbar nyckel-värde-tabell."""
      -> ("""Registering in a mutable key-value table."""),
    """Registrering med \code{groupBy}."""
      -> ("""Registering with \code{groupBy}."""),
    // lect-w07-seq:427, printed "How implement these"
    """Övning: Hur implementera dessa med \code{map} och \code{filter} eller andra färdiga samlingsmetoder?"""
      -> ("""Exercise: How can these be implemented with \code{map} and \code{filter} or other ready-made collection methods?"""),
    // lect-w07-seq:356, printed "you can have a garden" (gard = guard)
    """I ett for-uttryck kan man ha en \Emph{gard}  i form av ett booleskt uttryck efter nyckelordet \code{if}. Då kommer uttrycket efter \code{yield} bara göras om gard-uttrycket är sant."""
      -> ("""In a for expression you can have a \Emph{guard} in the form of a boolean expression after the keyword \code{if}. Then the expression after \code{yield} is only evaluated if the guard expression is true."""),
    // lect-w07-seq:335, the patch slide's first bullet, printed "swap"; the \Eng gloss says replaced
    """utbytta"""
      -> ("""replaced"""),
    // lect-w07-seq:557, printed "can one smoothly Interoperability with Java"
    """får man smidig \Emph{interoperabilitet} med Java och dess standardbibliotek,"""
      -> ("""you get smooth \Emph{interoperability} with Java and its standard library,"""),
    // lect-w07-seq:585, printed "it unfortunately not to create"
    """I JVM bytekod går det tyvärr \Alert{inte} att skapa en primitiv generisk array."""
      -> ("""In JVM bytecode it is unfortunately \Alert{not} possible to create a primitive generic array."""),
    // lect-w07-seq:587, printed "and then type test and type conversion at runtime" (no verb)
    """Maskinkoden måste istället skapa en array av den mest generella referenstypen \code{Object} """ + "\n" + """och sedan \Alert{typtesta och typkonvertera under körtid}."""
      -> ("""The machine code must instead create an array of the most general reference type \code{Object} """ + "\n" + """and then \Alert{type-test and type-cast at runtime}."""),
    // lect-w07-seq:590, printed "But it goes that you can create" (det går = it is possible)
    """Men det \Emph{\emph{går}} att skapa en generisk array i Scala (men inte i Java). Då behövs en \code{reflect.ClassTag} som möjliggör typinformation vid körtid för arrayer."""
      -> ("""But it \Emph{\emph{is}} possible to create a generic array in Scala (but not in Java). This requires a \code{reflect.ClassTag}, which makes type information available at runtime for arrays."""),
    // lect-w07-enums:9, printed "A list of colors in a deck of cards" (färg = suit); the unit embeds the Code block, kept as is
    """Exempel: \fi""" + "\n" + """En uppräkning av färger i en kortlek med \code{enum}:""" + "\n" + """\begin{Code}""" + "\n" + """enum Suit:""" + "\n" + """  case Spade, Heart, Club, Diamond """ + "\n" + """\end{Code}""" + "\n" + """\Alert{Viktiga enum-metoder} för att hantera elementens \Emph{ordning}:"""
      -> ("""Example: \fi""" + "\n" + """An enumeration of the suits in a deck of cards with \code{enum}:""" + "\n" + """\begin{Code}""" + "\n" + """enum Suit:""" + "\n" + """  case Spade, Heart, Club, Diamond """ + "\n" + """\end{Code}""" + "\n" + """\Alert{Important enum methods} for handling the elements' \Emph{order}:"""),
    // lect-w07-enums:80, the REPL echoed `najs` for the input "nice", and `// notera typen` stayed Swedish
    """Med parametrar på varje fall och en abstrakt medlem för varje attribut... """ + "\n" + """\begin{Code}""" + "\n" + """enum Veg:""" + "\n" + """  def taste: String""" + "\n" + """  case Tomato(taste: String)""" + "\n" + """  case Banana(taste: String)""" + "\n" + """\end{Code}""" + "\n" + """...så gör den automatiska expansionen till case-klasser att detta fungerar fint: """ + "\n" + """\begin{REPLsmall}""" + "\n" + """scala> val v = Veg.Tomato("nice") """ + "\n" + """val v: Veg = Tomato(nice)             // notera typen : Veg""" + "\n" + """""" + "\n" + """scala> v.taste  // funkar eftersom Veg har en taste""" + "\n" + """val res0: String = najs""" + "\n" + """""" + "\n" + """scala> val dontLikeBananas = v match:""" + "\n" + """           case Veg.Tomato(t) => t """ + "\n" + """           case Veg.Banana(_) => "always bad!" """ + "\n" + """\end{REPLsmall}""" + "\n" + """Den abstrakta medlemmen \code{def taste: String} behövs för att attributet ska synas via referenser som är av den mindre specifika typen \code{Veg}."""
      -> ("""With parameters in each case and an abstract member for every attribute... """ + "\n" + """\begin{Code}""" + "\n" + """enum Veg:""" + "\n" + """  def taste: String""" + "\n" + """  case Tomato(taste: String)""" + "\n" + """  case Banana(taste: String)""" + "\n" + """\end{Code}""" + "\n" + """...the automatic expansion to case classes makes this work nicely: """ + "\n" + """\begin{REPLsmall}""" + "\n" + """scala> val v = Veg.Tomato("nice") """ + "\n" + """val v: Veg = Tomato(nice)             // note the type: Veg""" + "\n" + """""" + "\n" + """scala> v.taste  // works because Veg has a taste""" + "\n" + """val res0: String = nice""" + "\n" + """""" + "\n" + """scala> val dontLikeBananas = v match:""" + "\n" + """           case Veg.Tomato(t) => t """ + "\n" + """           case Veg.Banana(_) => "always bad!" """ + "\n" + """\end{REPLsmall}""" + "\n" + """The abstract member \code{def taste: String} is needed so that the attribute can be seen via references of the less specific type \code{Veg}."""),
    // lect-w07-register:60 code comment, was Swedish (no åäö, so no cache row)
    """eller: reg(i) += 1"""
      -> ("""or: reg(i) += 1"""),
    // lect-w07-seq-while:15, KUTFSSR -> CUTFSSR (BR 2026-12-19: Copying, Updating, Transforming, Filtering, Searching, Sorting, Registering); ~ keeps each number on the line of its first word (Hans 2026-12-17)
    """För problem av typen KUTFSSR ingår det i kursen att kunna 1) lösa dessa med färdiga samlingsmetoder, och 2) implementera egna lösningar med hjälp av sekvens, alternativ, repetition, abstraktion (\textbf{SARA})."""
      -> ("""For problems of type CUTFSSR, the course includes being able to 1)~solve them with ready-made collection methods, and 2)~implement your own solutions using sequence, alternative, repetition, abstraction (\textbf{SARA})."""),
    // lect-w07-seq-while:23, printed "Change on site in mutable sequence"
    """Ändra \Emph{på plats}  i \Alert{förändringsbar} sekvens""" + "\n" + """\end{itemize}""" + "\n" + """\pause""" + "\n" + """\vspace{1em}""" + "\n" + """Välja mellan att skapa ny sekvens eller ändra på plats?"""
      -> ("""Change \Emph{in place}  in a \Alert{mutable} sequence""" + "\n" + """\end{itemize}""" + "\n" + """\pause""" + "\n" + """\vspace{1em}""" + "\n" + """Should you create a new sequence or change it in place?"""),
    // lect-w07-seq-while:30, printed "one may need to change the place for optimization in terms of time/memorize"
    """Om man har mycket stora samlingar kan man behöva ändra på plats för att spara tid/minne."""
      -> ("""With very large collections, you may need to change in place to save time/memory."""),
    // lect-w07-seq-while:54, printed "xs.sameElements(ys) then == on a Array"; the unit opens after \code{xs.sameElements(ys)}
    """behövs då \code{==} på en \code{Array} ger referenslikhet."""
      -> (""" is needed because \code{==} on an \code{Array} gives reference equality."""),
    // lect-w07-seq-insert-remove-copy:38, printed "implement deposit and removal"
    """Nu ska vi ''uppfinna hjulet'' och som träning implementera \Emph{insättning} och \Emph{borttagning} till en \Alert{ny} sekvens utan användning av sekvenssamlingsmetoder (förutom \code{length} och \code{apply}):"""
      -> ("""Now we will ''reinvent the wheel'' and, as an exercise, implement \Emph{insertion} and \Emph{removal} into a \Alert{new} sequence without using sequence collection methods (except for \code{length} and \code{apply}):"""),
    // lect-w07-seq-insert-remove-copy:87, printed "We handle very easy to make mistakes on boundaries"
    """Man gör \Alert{mycket lätt fel} på gränser/specialfall: +-1, to/until, tom sekvens etc."""
      -> ("""It is \Alert{very easy to make mistakes} at boundaries/special cases: +-1, to/until, empty sequence, etc."""),
    // lect-w07-seq-append-insert-remove:14, printed "PolygonWindow Below is a window"; the unit opens after \code{PolygonWindow}
    """nedan är ett fönster som kan rita en polygon."""
      -> (""" below is a window that can draw a polygon."""),
    // lect-w07-seq-append-insert-remove:39, five bullets, printed "With dots in a" (punkter = points)
    """Med punkterna i en"""
      -> ("""With the points in a"""),
    // lect-w07-seq-string-compare:9, printed the Swedish ”mindre” and linked sv.wikipedia
    """Teckenstandard \href{https://sv.wikipedia.org/wiki/UTF-8}{UTF-8}: Alla stora bokstäver är \href{https://www.youtube.com/watch?v=MijmeoH9LT4}{''mindre''} än alla små:"""
      -> ("""Character standard \href{https://en.wikipedia.org/wiki/UTF-8}{UTF-8}: All uppercase letters are \href{https://www.youtube.com/watch?v=MijmeoH9LT4}{''less''} than all lowercase ones:"""),
    // lect-w07-seq-string-compare:48, printed "Solve the problem of determine"
    """Lös problemet att \emph{avgöra om två strängar är lika}."""
      -> ("""Solve the problem of \emph{deciding whether two strings are equal}."""),
    // lect-w07-seq-string-compare:135, printed "Solve the problem of determine"
    """Lös problemet att \emph{avgöra om en sträng är ''mindre'' än en annan}."""
      -> ("""Solve the problem of \emph{deciding whether a string is ''less'' than another}."""),
    // lect-w07-seq-string-compare:58 code comment, printed "marks in are different"
    """tecken på plats i är olika"""
      -> ("""characters at index i differ"""),
    // lect-w07-seq-seek-sort:32, printed "Indata: en sekvens och ett search criteriam"
    """Indata: en sekvens och ett \Emph{sökkriterium"""
      -> ("""Input: a sequence and a \Emph{search criterion"""),
    // lect-w07-seq-seek-sort:184, was Swedish
    """En \emph{generalisering} av problement:"""
      -> ("""A \emph{generalization} of the problem:"""),
    // lect-w07-seq-seek-sort:230, printed "at median for n element"
    """Antal jämförelser i medeltal vid $n$ element:"""
      -> ("""Average number of comparisons for $n$ elements:"""),
    // lect-w07-seq-seek-sort:244 code comment, was Swedish (no åäö, so no cache row)
    """tom ArrayBuffer"""
      -> ("""empty ArrayBuffer"""),
    // lect-w07-seq-seek-sort:245 code comment, printed "all element in xs"
    """alla element i xs"""
      -> ("""all elements in xs"""),
    // lect-w07-seq-seek-sort:304, :324 code comment, printed "from OTHER to last"
    """från ANDRA till sista"""
      -> ("""from the SECOND to the last"""),
    // w07-sequences-exercise-goals:8, printed "linear search algorithm in, and sorting"
    """Kunna använda inbyggda metoder för uppdatering av, linjärsökning i, och sortering av sekvenssamlingar."""
      -> ("""Be able to use built-in methods for updating, linear searching in, and sorting sequence collections."""),
    // w07-sequences-exercise:122, printed "overview (by Prof.) Martin Odersky" -- a stray parenthesis
    """översikt (av Prof."""
      -> ("""overview (by Prof."""),
    // w07-sequences-exercise:166, Task 4 footnote, printed "had been used to create mutable instances would have resulted in"
    """Klassen \code{Mutant} nedan kan användas för att skapa förändringsbara instanser med heltal.\footnote{Om den inbyggda grundtypen Int, i likhet med \code{Mutant}, knasigt nog  kunnat användas för att skapa förändringsbara instanser hade heltalsmatematiken i Scala omvandlats till ett skrämmande kaos."""
      -> ("""The class \code{Mutant} below can be used to create mutable instances with integers.\footnote{If the built-in basic type Int, like \code{Mutant}, could weirdly enough be used to create mutable instances, integer arithmetic in Scala would turn into a frightening chaos."""),
    // w07-sequences-exercise:222, Task 4, printed "Test that your function and ensure"
    """Testa att din funktion och kolla så att inga läskiga muteringar genom delade referenser går att göra, så som med \code|xs| och \code|ys| i första deluppgiften."""
      -> ("""Test your function and check that no scary mutations through shared references can be made, as with \code|xs| and \code|ys| in the first subtask."""),
    // w07-sequences-exercise:471, Task 7 title, printed "Linear search algorithm according to"
    """Linjärsökning enligt olika sökkriterier."""
      -> ("""Linear search according to different search criteria."""),
    // w07-sequences-exercise:475, Task 7, printed "Linear search algorithm involves searching"
    """Linjärsökning innebär att man letar tills man hittar det man söker efter i en sekvens."""
      -> ("""Linear search means searching through a sequence until you find what you are looking for."""),
    // w07-sequences-exercise:487, Task 7, printed "Implement the linear search algorithm in string vector"
    """Implementera linjärsökning i strängvektor med strängpredikat."""
      -> ("""Implement linear search in a string vector with a string predicate."""),
    // w07-sequences-exercise:624, Task 9, printed "a separate ordning" and "The ordination"
    """Tips:} Stora bokstäver sorteras före små bokstäver i den inbyggda ordningen för grundtyperna \code{String} och \code{Char}. Dessutom har svenska tecken knasig ordning.\footnote{Ordningen kommer ursprungligen från föråldrade teckenkodningsstandarder:"""
      -> ("""Tips:} Capital letters are sorted before lowercase letters in the built-in ordering for the basic types \code{String} and \code{Char}. In addition, Swedish characters have an odd ordering.\footnote{The ordering originally comes from outdated character encoding standards:"""),
    // w07-sequences-exercise:651, Task 10, printed "an embedded method shuffle"
    """Det finns redan en inbygg metod \code{shuffle} i singelobjektet \code{Random} i paketet \code{scala.util}."""
      -> ("""There is already a built-in method \code{shuffle} in the singleton object \code{Random} in the package \code{scala.util}."""),
    // w07-sequences-exercise:655, Task 10, printed "in-place mixing or mixing to a new collection"
    """Klicka på \code{shuffle}-dokumentationen så att du ser hela texten. Vad säger dokumentationen om resultatet? Är det blandning på plats eller blandning till ny samling?"""
      -> ("""Click on the \code{shuffle} documentation so that you see the full text. What does the documentation say about the result? Is it shuffling in place or shuffling into a new collection?"""),
    // w07-sequences-exercise:657, Task 10, printed "repeated mixtures"
    """Prova upprepade blandningar av olika typer av sekvenser med olika typer av element i REPL."""
      -> ("""Try shuffling different types of sequences with different types of elements repeatedly in the REPL."""),
    // w07-sequences-exercise:789, Task 12 title and its solution, printed "Boolean value registration. Singla slant."
    """Registrering av booleska värden. Singla slant."""
      -> ("""Registering boolean values. Flipping a coin."""),
    // w07-sequences-exercise:795, Task 12, printed "registers many skittles"
    """Implementera en funktion som registrerar många slantsinglingar enligt nedan funktionshuvud."""
      -> ("""Implement a function that counts many coin flips according to the function header below."""),
    // w07-sequences-exercise:1288, Task 21, footnote linked sv.wikipedia; the unit embeds the REPL block, kept as is
    """Samlingen \code{ListBuffer} är en förändringsbar sekvens som är snabb och minnessnål vid tillägg i början . Undersök vad som händer här:""" + "\n" + """\begin{REPL}""" + "\n" + """scala> val xs = scala.collection.mutable.ListBuffer.empty[Int]""" + "\n" + """scala> xs.prependAll(Vector(1, 1))""" + "\n" + """scala> while xs.head < 100 do {xs.prepend(xs.take(2).sum); println(xs)}""" + "\n" + """scala> xs.reverse.toList""" + "\n" + """\end{REPL}""" + "\n" + """Talen i sekvensen som produceras på rad 4 ovan kallas Fibonacci-tal  \footnote{\href{https://sv.wikipedia.org/wiki/Fibonaccital}{sv.wikipedia.org/wiki/Fibonaccital}} och blir snabbt mycket stora."""
      -> ("""The collection \code{ListBuffer} is a mutable sequence that is fast and memory-efficient for additions at the beginning. Examine what happens here:""" + "\n" + """\begin{REPL}""" + "\n" + """scala> val xs = scala.collection.mutable.ListBuffer.empty[Int]""" + "\n" + """scala> xs.prependAll(Vector(1, 1))""" + "\n" + """scala> while xs.head < 100 do {xs.prepend(xs.take(2).sum); println(xs)}""" + "\n" + """scala> xs.reverse.toList""" + "\n" + """\end{REPL}""" + "\n" + """The numbers in the sequence produced on line 4 above are called Fibonacci numbers\footnote{\href{https://en.wikipedia.org/wiki/Fibonacci_sequence}{en.wikipedia.org/wiki/Fibonacci\_sequence}} and quickly become very large."""),
    // w07-sequences-exercise:1409, Task 23, Swedish palindromes (Hans 2026-12-10)
    """Exempel på palindromer: kajak, dallassallad."""
      -> ("""Examples of palindromes: kayak, racecar."""),
    // w07-sequences-exercise:240, Task 4 solution, printed "x(0).int became null" (noll = zero); the Swedish names x(0) where it means xs(0)
    """eftersom den ej djupkopierade kopian av typen \code|ArrayBuffer| refererar samma instans på första platsen som både \code|ys| och \code|xs| och \code|x(0).int| blev noll i en tilldelning på rad 5 i REPL-körningen"""
      -> ("""since the non-deep-copied copy of type \code|ArrayBuffer| refers to the same instance at the first position as both \code|ys| and \code|xs|, and \code|xs(0).int| became 0 in an assignment on line 5 of the REPL session"""),
    // w07-sequences-exercise:286, Task 4 solution, printed "it is commonly (often time-consuming) to make"
    """Nej, eftersom elementen inte kan förändras kan man utan problem dela referenser mellan samlingar. Det finns inte någon möjlighet att det kan ske förändringar som påverkar flera samlingar samtidigt.""" + "\n" + """Dock gör man vanligen (ofta tidsödande) djupkopieringar av samlingar med förändringsbara element för att kunna vara säker på att den ursprungliga samlingen inte förändras."""
      -> ("""No: since the elements cannot change, references can be shared between collections without problems. There is no way for a change to affect several collections at once.""" + "\n" + """However, deep copies of collections with mutable elements are usually made (often time-consuming) to be sure that the original collection does not change."""),
    // w07-sequences-exercise:535, Task 7 solution, printed "it does not not meet the requirement"
    """Eller utan \code{found}:""" + "\n" + """\begin{Code}""" + "\n" + """def indexOf(xs: Vector[String], p: String => Boolean): Int = """ + "\n" + """  var i = 0""" + "\n" + """  while i < xs.length && !p(xs(i)) do i += 1""" + "\n" + """  if i == xs.length then -1 else i""" + "\n" + """\end{Code}""" + "\n" + """Eller så kanske man vill börja bakifrån; lösningen nedan är nog enklare att fatta (?) och definitivt mer koncis, men uppfyller \emph{inte} kravet att returnera index för \emph{första} förekomsten som det står i uppgiften."""
      -> ("""Or without \code{found}:""" + "\n" + """\begin{Code}""" + "\n" + """def indexOf(xs: Vector[String], p: String => Boolean): Int = """ + "\n" + """  var i = 0""" + "\n" + """  while i < xs.length && !p(xs(i)) do i += 1""" + "\n" + """  if i == xs.length then -1 else i""" + "\n" + """\end{Code}""" + "\n" + """Or perhaps you want to start from the back; the solution below is probably easier to understand (?) and definitely more concise, but it does \emph{not} meet the requirement of returning the index of the \emph{first} occurrence, as the task states."""),
    // w07-sequences-exercise:542, Task 7 solution, printed "return something index"
    """Men om sammanhanget tillåter att vi returnerar \emph{något} index för vilket predikatet gäller, eller om man faktiskt har kravet att leta bakifrån, så funkar detta:""" + "\n" + """\begin{Code}""" + "\n" + """def indexOf(xs: Vector[String], p: String => Boolean): Int = """ + "\n" + """  var i = xs.length - 1""" + "\n" + """  while i >= 0 && !p(xs(i)) do i -= 1""" + "\n" + """  i""" + "\n" + """\end{Code}""" + "\n" + """Eller så kan man göra på flera andra sätt."""
      -> ("""But if the context allows us to return \emph{any} index for which the predicate holds, or if you actually are required to search from the back, then this works:""" + "\n" + """\begin{Code}""" + "\n" + """def indexOf(xs: Vector[String], p: String => Boolean): Int = """ + "\n" + """  var i = xs.length - 1""" + "\n" + """  while i >= 0 && !p(xs(i)) do i -= 1""" + "\n" + """  i""" + "\n" + """\end{Code}""" + "\n" + """Or you can do it in several other ways."""),
    // w07-sequences-exercise:663, Task 10 solution, printed "a new mixed sequence collection"; the unit opens after \code{Random.shuffle}
    """returnerar en ny blandad sekvenssamling av samma typ. Ordningen i den ursprungliga samlingen påverkas inte."""
      -> (""" returns a new shuffled sequence collection of the same type. The order in the original collection is not affected."""),
    // w07-sequences-exercise:665, Task 10 solution; the Swedish writes random.shuffle, the object is Random
    """Exempel på användning av \code{random.shuffle}:"""
      -> ("""Example of using \code{Random.shuffle}:"""),
    // w07-sequences-exercise:1273, Task 20 solution, textfil.txt -> textfile.txt with the clamped program (Hans 2026-12-10)
    """Programmet körs med \code{scala sorted -sv textfil.txt} och skriver ut filens rader i korrekt svensk sorteringsordning."""
      -> ("""The program runs with \code{scala sorted -sv textfile.txt} and prints the file's lines in correct Swedish sorting order."""),
    // w07-sequences-lab:46, printed "straight flush (straight flush), four of a kind (four of a kind), ...": the Swedish names with their English glosses
    """De vanliga pokerhänderna är, i fallande värde, färgstege (\emph{straight flush}), fyrtal (\emph{four of a kind}), kåk (\emph{full house}), färg (\emph{flush}), stege (\emph{straight}), triss (\emph{three of a kind}), tvåpar (\emph{two pair}) och par (\emph{pair}). Dessa finns illustrerade i avsnitt \ref{shuffle:hands}.""" + "\n" + """Det finns ytterligare en hand, s.k. \emph{royal (straight) flush} som betecknar en färgstege med ess som högsta kort, men dess sannolikhet är för låg för att man vid simulering kan förväntas påträffa den inom rimlig tid."""
      -> ("""The common poker hands, in decreasing value, are \emph{straight flush}, \emph{four of a kind}, \emph{full house}, \emph{flush}, \emph{straight}, \emph{three of a kind}, \emph{two pair} and \emph{pair}. These are illustrated in section \ref{shuffle:hands}.""" + "\n" + """There is one more hand, the so-called \emph{royal (straight) flush}, which is a straight flush with an ace as the highest card, but its probability is too low to expect to encounter it within reasonable time in a simulation."""),
    // w07-sequences-lab:71, printed "the implemented case-klass Card" and "suit (color)"; the unit opens after \code{Card.scala}
    """i fig. \ref{shuffle:fig-card} på sidan \pageref{shuffle:fig-card} innehåller den färdigimplementerade case-klassen \code{Card} som representerar ett kort och har en koncis \code{toString} med valör  och svit (färg) ."""
      -> (""" in fig. \ref{shuffle:fig-card} on page \pageref{shuffle:fig-card} is the finished case class \code{Card}, which represents a card and has a concise \code{toString} with rank and suit."""),
    // w07-sequences-lab:73, printed "the changeable class Deck"; the unit opens after \code{Deck.scala}
    """i fig. \ref{shuffle:fig-deck} på sidan \pageref{shuffle:fig-deck} innehåller den förändringsbara klassen \code{Deck}, där du ska implementera kortblandning i metoden \code{shuffle}. Kompanjonsobjektet har metoder för att skapa kortlekar."""
      -> (""" in fig. \ref{shuffle:fig-deck} on page \pageref{shuffle:fig-deck} is the mutable class \code{Deck}, where you will implement shuffling in the method \code{shuffle}. The companion object has methods for creating decks of cards."""),
    // w07-sequences-lab:85, Figure 7.3 caption, printed "The unmodified class Deck"
    """Den ofärdiga klassen \code{Deck} med förändringsbar kortlek."""
      -> ("""The unfinished class \code{Deck} with a mutable deck of cards."""),
    // w07-sequences-lab:93, Figure 7.4 caption, printed "The immutable, unchangeable class Hand"
    """Den ofärdiga, oföränderliga klassen \code{Hand} som representerar en pokerhand."""
      -> ("""The unfinished, immutable class \code{Hand}, which represents a poker hand."""),
    // w07-sequences-lab:99, Figure 7.5 caption, printed "The imprecise singleton object"
    """Det ofärdiga singelobjektet \code{PokerProbability} som tar reda på sannolikheter för olika pokerhänder."""
      -> ("""The unfinished singleton object \code{PokerProbability}, which determines the probabilities of different poker hands."""),
    // w07-sequences-lab:109, Task 1, printed "in piece 7.3.1"
    """Skapa din egen implementation av metoden \code{shuffle} i klassen \code{Deck}. Följ den givna algoritmen i stycke \ref{knuth-shuffle} noga."""
      -> ("""Create your own implementation of the method \code{shuffle} in the class \code{Deck}. Follow the given algorithm in section \ref{knuth-shuffle} carefully."""),
    // w07-sequences-lab:109, Task 1, printed "the length of the short circuit" (kortleken = the deck)
    """Du kan använda \code{cards.length} för att få fram längden på kortleken, men du kan gärna istället använda \code{cards.indices.reverse}. Implementera och använd metoden  \code{swap}."""
      -> ("""You can use \code{cards.length} to get the length of the deck, but you are welcome to use \code{cards.indices.reverse} instead. Implement and use the method  \code{swap}."""),
    // w07-sequences-lab:111, Task 1, printed "check if the mixing is evenly distributed by mixing"
    """Kör \code{testShuffle} i \code{Test} som kontrollerar att blandningen är jämnt fördelad genom att blanda en kortlek med tre kort och räkna hur ofta varje möjlig permutation dyker upp."""
      -> ("""Run \code{testShuffle} in \code{Test}, which checks that the shuffling is evenly distributed by shuffling a deck of three cards and counting how often each possible permutation appears."""),
    // w07-sequences-lab:116, Task 2, printed "Use the Range values"; Card has the enums Rank and Suit, no Range
    """Använd \code{Range}-värdena i kompanjonsobjektet \code{Card}."""
      -> ("""Use the \code{values} of the enums \code{Rank} and \code{Suit} in the companion object \code{Card}."""),
    // w07-sequences-lab:123, Task 3, printed "Ess is considered the lowest"
    """Implementera \code{tally} som ska ge en indexerbar sekvens med 13 platser där varje index representerar antalet av respektive valör. Ess räknas som lägst."""
      -> ("""Implement \code{tally} so that it gives an indexable sequence with 13 positions, where each index holds the count of the corresponding rank. Aces count as the lowest."""),
    // w07-sequences-lab:131, Task 4; its key ran into the table, which is now clamped, so the old cache row no longer matches
    """Du bör få ungefär dessa sannolikheter\footnote{\url{https://en.wikipedia.org/wiki/Poker_probability}}:"""
      -> ("""You should get approximately these probabilities\footnote{\url{https://en.wikipedia.org/wiki/Poker_probability}}:"""),
    // w07-sequences-lab:79, printed "Repeated mixtures are performed"
    """Upprepade blandningar görs och förekomsten av varje möjlig permutation  registreras."""
      -> ("""The deck is shuffled repeatedly and the occurrence of each possible permutation  is counted."""),
    // w07-sequences-lab:159, printed "Voluntary extra assignments"
    """Frivilliga extrauppgifter"""
      -> ("""Optional extra tasks"""),
    // w07-sequences-lab:206, Figure 7.9 caption, printed "Step : ... an ace (ess)"
    """Stege : kortens valörer bildar en följd, ess kan vara antingen 1 eller 14."""
      -> ("""Straight: the ranks of the cards form a sequence; an ace can be either 1 or 14."""),
    // w07-sequences-lab:224, Figure 7.11 caption, printed "Kak : both triple and pair"
    """Kåk : både triss och par."""
      -> ("""Full house: both three of a kind and a pair."""),
    // w07-sequences-lab:197, Figure 7.8 caption, printed without its name
    """Triss : tre kort har samma valör."""
      -> ("""Three of a kind: three cards have the same rank."""),
    // w07-sequences-lab:242, Figure 7.13 caption, printed "both straight and suit"
    """Färgstege : både stege och färg."""
      -> ("""Straight flush: both straight and flush."""),

    // ── slides-todo week 7, second batch (2026-12-17) ──
    // lect-w07-seq:475 and lect-w09-collections:61 (same unit), printed "Mapa pair of (key, value)": the cache row dropped the leading colon; plural to match "Seq: ordered in sequence", "Set: unique elements"
    """: par av (nyckel, värde)"""
      -> (""": pairs of (key, value)"""),
    // lect-w07-seq:537-552, printed "a Array can become a ArrayBuffer"; the unit spans the Code block, so the value carries it, with the comment in English as before
    """Genom att generalisera funktionshuvudena blir våra lösningar användbara för \Alert{alla} sekvenser av typen \code{Seq[T]}, där den obundna \Emph{typparametern} \code{T} vid anrop kan bindas till godtycklig typ. (Mer om typparametrar senare.)""" + "\n" + """\begin{Code}""" + "\n" + """def copy[T](xs: Seq[T]): Seq[T] = xs.map(x => x)""" + "\n" + """""" + "\n" + """def filter[T](xs: Seq[T], p: T => Boolean): Seq[T] = xs.filter(p)""" + "\n" + """""" + "\n" + """def findIndices[T](xs: Seq[T], p: T => Boolean): Seq[Int] =""" + "\n" + """  xs.indices.filter(i => p(xs(i))).toVector""" + "\n" + """""" + "\n" + """def sort[T: Ordering](xs: Seq[T]): Seq[T] = xs.sorted // mer om Ordering sen""" + "\n" + """""" + "\n" + """def freq[T](xs: Seq[T]): Seq[(T, Int)] =""" + "\n" + """  xs.distinct.map(x => x -> xs.count(_ == x))""" + "\n" + """\end{Code}""" + "\n" + """\pause""" + "\n" + """Standardbibliotekets metoder försöker ordna så att det blir samma konkreta typ in som ut, men ibland väljs annan lämplig konkret samling, t.ex. kan en \code{Array} bli en \code{ArrayBuffer}."""
      -> ("""By generalizing the function headers, our solutions become useful for \Alert{all} sequences of type \code{Seq[T]}, where the unbound \Emph{type parameter} \code{T} can be bound to any type at the call. (More about type parameters later.)""" + "\n" + """\begin{Code}""" + "\n" + """def copy[T](xs: Seq[T]): Seq[T] = xs.map(x => x)""" + "\n" + """""" + "\n" + """def filter[T](xs: Seq[T], p: T => Boolean): Seq[T] = xs.filter(p)""" + "\n" + """""" + "\n" + """def findIndices[T](xs: Seq[T], p: T => Boolean): Seq[Int] =""" + "\n" + """  xs.indices.filter(i => p(xs(i))).toVector""" + "\n" + """""" + "\n" + """def sort[T: Ordering](xs: Seq[T]): Seq[T] = xs.sorted // more on Ordering later""" + "\n" + """""" + "\n" + """def freq[T](xs: Seq[T]): Seq[(T, Int)] =""" + "\n" + """  xs.distinct.map(x => x -> xs.count(_ == x))""" + "\n" + """\end{Code}""" + "\n" + """\pause""" + "\n" + """The standard library methods try to give the same concrete type out as in, but sometimes another suitable concrete collection is chosen; for example, an \code{Array} can become an \code{ArrayBuffer}."""),
    // lect-w07-seq-seek-sort:186 and lect-w12-sort:16 (same unit), printed "a ordering relation"
    """Vi har många element av godtycklig typ och en \Emph{ordningsrelation} som säger vad vi menar med att ett element är \emph{mindre än} eller \emph{större än eller lika med} ett annat element."""
      -> ("""We have many elements of arbitrary type and an \Emph{ordering relation} that tells us what we mean by one element being \emph{less than} or \emph{greater than or equal to} another element."""),
    // a/an slips elsewhere in the week 7 deck (Hans 2026-12-17)
    // lect-w07-seq:16, printed "A sequence is a ordered list of elements"
    """En sekvens är en \Emph{följd av element} som"""
      -> ("""A sequence is an \Emph{ordered list of elements} that"""),
    // lect-w07-seq:18, printed "has a ordering number"
    """har \Alert{ordningsnummer} (t.ex. numrerade från noll)"""
      -> ("""has an \Alert{ordering number} (e.g., numbered from zero)"""),
    // lect-w07-seq:481, printed "a Seq that is a Iterable"
    """Samlingen \Emph{\texttt{Vector}} är en \code{Seq} som är en \code{Iterable}."""
      -> ("""The collection \Emph{\texttt{Vector}} is a \code{Seq} that is an \code{Iterable}."""),
    // lect-w07-varargs:9-26, printed "are a ArraySeq"; the unit spans the Code and REPL blocks, so the value carries them
    """Med en asterisk efter parametertypen kan antalet argument variera:""" + "\n" + """\begin{Code}[basicstyle=\fontsize{10}{12}\selectfont\ttfamily]""" + "\n" + """def sumSizes(xs: String*): Int = xs.map(_.length).sum""" + "\n" + """\end{Code}""" + "\n" + """\begin{REPLnonum}""" + "\n" + """scala> sumSizes("Zaphod")""" + "\n" + """res0: Int = 6""" + "\n" + """""" + "\n" + """scala> sumSizes("Zaphod","Beeblebrox")""" + "\n" + """res1: Int = 16""" + "\n" + """""" + "\n" + """scala> sumSizes("Zaphod","Beeblebrox","Ford","Prefect")""" + "\n" + """res3: Int = 27""" + "\n" + """""" + "\n" + """scala> sumSizes()""" + "\n" + """res4: Int = 0""" + "\n" + """\end{REPLnonum}""" + "\n" + """Repeterade parametrar  blir en sekvens av typen \code{Seq} och som mer specifikt är en"""
      -> ("""With an asterisk after the parameter type, the number of arguments can vary:""" + "\n" + """\begin{Code}[basicstyle=\fontsize{10}{12}\selectfont\ttfamily]""" + "\n" + """def sumSizes(xs: String*): Int = xs.map(_.length).sum""" + "\n" + """\end{Code}""" + "\n" + """\begin{REPLnonum}""" + "\n" + """scala> sumSizes("Zaphod")""" + "\n" + """res0: Int = 6""" + "\n" + """""" + "\n" + """scala> sumSizes("Zaphod","Beeblebrox")""" + "\n" + """res1: Int = 16""" + "\n" + """""" + "\n" + """scala> sumSizes("Zaphod","Beeblebrox","Ford","Prefect")""" + "\n" + """res3: Int = 27""" + "\n" + """""" + "\n" + """scala> sumSizes()""" + "\n" + """res4: Int = 0""" + "\n" + """\end{REPLnonum}""" + "\n" + """Repeated parameters become a sequence of type \code{Seq}, more specifically an"""),
    // lect-w07-enums:36, printed "A enum can have parameters"
    """En \code{enum} kan ha parametrar."""
      -> ("""An \code{enum} can have parameters."""),
    // ── slides-only units (\ifkompendium\else) and slide titles, weeks 1-10 ──
    // Prose keys copied from autotranslate/scratch/unit-probe.scala `clean:` output by a script.
    // lect-w01-about:672, samarbetskontrakt was left Swedish (the English file in study-groups/ is collaboration-contract)
    """Gör ett skriftligt \href{https://github.com/lunduniversity/introprog/tree/master/study-groups}{\Emph{samarbetskontrakt}} gärna med dessa och ev. andra punkter som ni också tycker bör ingå:"""
      -> ("""Write a \href{https://github.com/lunduniversity/introprog/tree/master/study-groups}{\Emph{collaboration contract}}, preferably including these and any other points you think should be in it:"""),
    // lect-w01-about:682, printed "before everyone starts writing" (skriver på = signs)
    """Diskutera hur ni ska uppfylla dessa innan alla skriver på."""
      -> ("""Discuss how you will meet these before everyone signs."""),
    // lect-w01-about:682, printed half Swedish: "Var och en tar med en egen print ... all written on och visar"
    """Var och en tar med en egen \Emph{pappersutskrift} av samarbetskontraktet där \Alert{alla skrivit på} och visar för handledare på första labben."""
      -> ("""Each of you brings your own \Emph{printed copy} of the contract that \Alert{everyone has signed} and shows it to a teaching assistant at the first lab."""),
    // lect-w01-about:724, identity cache row (Swedish); the unit ends inside the footnote, so the value does too
    """Du ska stänga av AI-tillägg (Copilot etc.) i VS Code  när du arbetar med denna kurs -- fråga handledare hur.\footnote{Disable AI/Copilot:"""
      -> ("""You must turn off AI extensions (Copilot etc.) in VS Code when you work on this course -- ask a teaching assistant how.\footnote{Disable AI/Copilot:"""),
    // lect-w01-about:756, identity cache row (Swedish)
    """Det finns ofta många olika sätt att åstadkomma samma sak, och din lösningsvariant kan vara lika bra som den i facit -- använd REPL för att verifiera att din lösning fungerar."""
      -> ("""There are often many different ways to achieve the same thing, and your solution may be just as good as the one in the solutions -- use the REPL to verify that your solution works."""),
    // lect-w01-about:769, printed "Anmäl det as soon as possible till ... eller"
    """Anmäl det \Alert{snarast} till \url{bjorn.regnell@cs.lth.se} (prog) eller \url{mattias.nordahl@cs.lth.se} (dod),"""
      -> ("""Report it \Alert{as soon as possible} to \url{bjorn.regnell@cs.lth.se} (prog) or \url{mattias.nordahl@cs.lth.se} (dod),"""),
    // lect-w01-about:271, printed "Adjunct" (universitetsadjunkt = lecturer); the address is kept as in the Swedish
    """Adjunkt Mattias Nordahl, mattias.nordal@cs.lth.se, E:21??"""
      -> ("""Lecturer Mattias Nordahl, mattias.nordal@cs.lth.se, E:21??"""),
    // lect-w01-about:272, printed "engineers employed as so-called manuscripts" (teknologer = students, amanuenser = teaching assistants)
    """teknologer} anställda som s.k. \Alert{amanuenser}, %""" + "\n" + """% I kaptenalloc sbt console: """ + "\n" + """%scala> Tutor.personGrid.mapRows(rm => rm("förnamn") + " " + rm("efternamn")).size""" + "\n" + """%scala> Tutor.personGrid.mapRows(rm => rm("förnamn") + " " + rm("efternamn")).mkString(", ")""" + "\n" + """2026 (28 st)"""
      -> ("""students} employed as \Alert{teaching assistants}, %""" + "\n" + """% I kaptenalloc sbt console: """ + "\n" + """%scala> Tutor.personGrid.mapRows(rm => rm("förnamn") + " " + rm("efternamn")).size""" + "\n" + """%scala> Tutor.personGrid.mapRows(rm => rm("förnamn") + " " + rm("efternamn")).mkString(", ")""" + "\n" + """2026 (28)"""),
    // lect-w01-about:771, printed "Make sure the handler notes that 'completes', and continue on tutorial and any
    // additional collection times" (handledare = teaching assistant, uppsamlingstider = catch-up sessions)
    """Se till att handledaren noterar \Alert{''kompletteras''}, och fortsätt på resurstid och ev. uppsamlingstider."""
      -> ("""Make sure the teaching assistant records \Alert{''to be completed''}, and continue at help sessions and any catch-up sessions."""),
    // lect-w04-objects:15 and lect-w08-reboot-camp:164 (same unit, Swedish typo "Kotakta" kept in the key),
    // printed "Contact handlers who choose code assignments"
    """Kotakta handledare som väljer koduppgift"""
      -> ("""Contact a teaching assistant, who chooses a coding task"""),
    // lect-w11-project-assignment:293, printed "... to all handlers who have worked hard"
    """... till alla \Emph{handledare} som jobbat hårt för att ni ska lära er så mycket som möjligt!"""
      -> ("""... to all the \Emph{teaching assistants} who have worked hard so that you can learn as much as possible!"""),
    // lect-w01-intro:739, printed "s.k. booelsk algebra after"
    """s.k. \href{https://en.wikipedia.org/wiki/Boolean_algebra}{booelsk algebra} efter"""
      -> ("""so-called \href{https://en.wikipedia.org/wiki/Boolean_algebra}{Boolean algebra} after"""),
    // lect-w01-intro:1197, slide title; identity cache row (Swedish)
    """Frågestunder vid behov utöver resurstid/labbar"""
      -> ("""Question sessions when needed, in addition to help sessions and labs"""),
    // lect-w02-how-to-study:59, subsection title; identity cache row (no åäö, the gauge missed it)
    """Studieteknik"""
      -> ("""Study skills"""),
    // lect-w02-how-to-study:91, printed "Gör basic exercises before du börjar med labben"
    """Gör \Emph{grundövningarna} \Alert{innan} du börjar med labben."""
      -> ("""Do the \Emph{basic exercises} \Alert{before} you start the lab."""),
    // lect-w02-codestruct:27, printed "The game rules: Signal slant." (singla slant = flip a coin); the rest of
    // the line is master's "Om du får krona har du vunnit." entry, the code below is clamped
    """Spelets regler:} Singla slant."""
      -> ("""The rules of the game:} Flip a coin."""),
    // lect-w02-codestruct:680, highscore pseudocode, printed 'Grattis!'; now matches the Scala version's "CONGRATULATIONS!"
    """Skriv ''Grattis!''""" + "\n" + """\end{enumerate}""" + "\n" + """\end{enumerate}""" + "\n" + """\pause""" + "\n" + """\scriptsize \Alert{Hittar du buggen?"""
      -> ("""Write ''CONGRATULATIONS!''""" + "\n" + """\end{enumerate}""" + "\n" + """\end{enumerate}""" + "\n" + """\pause""" + "\n" + """\scriptsize \Alert{Can you find the bug?"""),
    // lect-w03-functions code comment, was Swedish (no åäö, so no cache row)
    """klamrar ${} vid evaluering av uttryck"""
      -> ("""braces ${} when an expression is evaluated"""),
    // lect-w05-assignments:25, printed "The normal is counting 'started' in SAM"; SAM glossed for English readers (Hans 2026-12-17; the sources never expand the acronym)
    """Det normala är registrering ''påbörjad'' i SAM på \code{blockbattle0} under w05."""
      -> ("""Normally, \code{blockbattle0} is ''started'' in SAM (the online lab system) during w05."""),
    // lect-w09-inspections:15, identity cache row (Swedish)
    """Studera \Emph{beroenden}:"""
      -> ("""Study the \Emph{dependencies}:"""),
    // lect-w10-override code comment (// produkt), was Swedish (no åäö, so no cache row); // summa already prints sum
    """produkt"""
      -> ("""product"""),
    // lect-w02-codestruct:1144 (week 3 lab slide), printed "Focus on the you need to practice most."
    // The model dropped "what" and kept only the \Alert word (Hans 2026-12-17). "practise" as in the
    // sentence before it on the same slide.
    """Fokusera på det \Alert{du} behöver träna mest på."""
      -> ("""Focus on what \Alert{you} need to practise most."""),
    // lect-w02-codestruct:1157, the sign-off of the "To do this week" slide, printed "Everyone codes loose!":
    // "koda loss" = get going with coding (Hans 2026-12-17)
    """Alla kodar loss!"""
      -> ("""Everyone, start coding!"""),

    // ── fixes2: compendium_todo2 (ch9-12, appendices), slides-todo weeks 6-8, #1099 stopgap ──
    // Prose keys copied from autotranslate/scratch/unit-probe.scala `clean:` output by a script.
    // lect-w02-how-to-study:37, issue #1099 stopgap: the unit ends inside an unclosed group, the retry translated a stump and re-appended its last letter (printed "programsm")
    """Börja skriva dina \Emph{egna program"""
      -> ("""Start writing your own \Emph{programs"""),
    // lect-w02-how-to-study:38, same (printed "functionsr")
    """Träna på att dela upp din kod i \Alert{många små funktioner"""
      -> ("""Practice breaking down your code into \Alert{many small functions"""),
    // lect-w02-codestruct:1140, same (printed "coden"); an eighth unit, not listed in #1099
    """får gärna vara \Alert{orimligt} irriterande om man \Alert{inte läser koden"""
      -> ("""can be \Alert{unreasonably} irritating if one \Alert{does not read the code"""),
    // lect-w07-seq:101, same (printed "right associativea", and "operators as ends with")
    """Semantik: operatornotation med operatorer som \Emph{slutar med kolon} är \Alert{högerassociativa"""
      -> ("""Semantics: operator notation with operators that \Emph{end with a colon} is \Alert{right associative"""),
    // lect-w08-matrices:17, same (printed "lives furthere")
    """Fortlevnad}: en levande cell med 2 eller 3 grannar \Emph{lever vidare"""
      -> ("""Survival}: a living cell with 2 or 3 neighbors \Emph{lives on"""),
    // lect-w08-matrices:18, same (printed "Dead: ... dier")
    """Död}: en levande cell med färre än 2 eller fler än 3 grannar \Alert{dör"""
      -> ("""Death}: a living cell with fewer than 2 or more than 3 neighbors \Alert{dies"""),
    // lect-w11-project-assignment:218, same (printed "valuee")
    """Evaluera uttryck} där du ska \Alert{ange typ och värde"""
      -> ("""Evaluate expressions} where you should \Alert{enter type and value"""),
    // lect-wjava-body:151, same (printed "programmingg")
    """Omfattande stöd för \Emph{funktionsprogrammering"""
      -> ("""Comprehensive support for \Emph{functional programming"""),
    // lect-wjava-body:136, printed "Support for function programming", next to the Scala column's "functional"
    """Visst stöd för \Emph{funktionsprogrammering"""
      -> ("""Some support for \Emph{functional programming"""),
    // lect-w02-codestruct:401, printed "With the method indices on you can get" (a stray "på" in the Swedish)
    """Du kan skapa en \code{Range} med \code{until} efter ett heltal:""" + "\n" + """\begin{REPLsmall}""" + "\n" + """scala> 1 until 7""" + "\n" + """val res1: Range =""" + "\n" + """  Range(1, 2, 3, 4, 5, 6)""" + "\n" + """""" + "\n" + """scala> for i <- 1 until 7 do print(s" tomat $i")""" + "\n" + """ tomat 1 tomat 2 tomat 3 tomat 4 tomat 5 tomat 6""" + "\n" + """""" + "\n" + """\end{REPLsmall}""" + "\n" + """Med metoden \code{indices} på kan du få en \code{Range} med alla index:"""
      -> ("""You can create a \code{Range} with \code{until} after an integer:""" + "\n" + """\begin{REPLsmall}""" + "\n" + """scala> 1 until 7""" + "\n" + """val res1: Range =""" + "\n" + """  Range(1, 2, 3, 4, 5, 6)""" + "\n" + """""" + "\n" + """scala> for i <- 1 until 7 do print(s" tomato $i")""" + "\n" + """ tomato 1 tomato 2 tomato 3 tomato 4 tomato 5 tomato 6""" + "\n" + """""" + "\n" + """\end{REPLsmall}""" + "\n" + """With the method \code{indices} you can get a \code{Range} of all indices:"""),
    // lect-w08-reboot-camp:182, lp1 = läsperiod 1, unknown to English readers
    """Identifiera övningar från lp1 om det du behöver träna på."""
      -> ("""Identify exercises from study period 1 on what you need to practice."""),
    // lect-w10-override:258, printed "Color" one line below \code{enum Colour}
    """Färg kan vara antingen Röd \Emph{ELLER} Svart."""
      -> ("""Colour can be either Red \Emph{OR} Black."""),
    // lect-w10-override:259, printed "OR en Tomato"
    """En \ifswedish\code{Grönsak}\else\code{Vegetable}\fi{} är antingen en \ifswedish\code{Gurka}\else\code{Cucumber}\fi{} \Emph{ELLER} en"""
      -> ("""A \code{Vegetable} is either a \code{Cucumber} \Emph{OR} a"""),
    // lect-w06-option.tex:150,179 string literal; Sthlm is unknown to English readers
    """Sthlm"""
      -> ("""Stockholm"""),
    // lect-w06-equals.tex:96 comment, ran off the slide ("...perform the equality tes")
    """men kompilatorn låter dig göra likhetstestet"""
      -> ("""but the compiler allows it"""),
    // lect-w03-functions.tex:1026 comment, was Swedish (no åäö, so no cache row)
    """true i 80% av fallen"""
      -> ("""true in 80% of cases"""),
    // w09-setmap-lab:34, the bigrams were still the Swedish sentence's words; the unit ends inside the footnote, so the value does too
    """Exempel på några 2-gram (kallas även \emph{bigram}) som finns i föregående mening: (för, att), (att, kunna), (kunna, svara), (svara, på), (på, sådana), och så vidare.\footnote{Du kan undersöka olika n-gram i en stor mängd böcker med hjälp av Googles n-gram-viewer:"""
      -> ("""Examples of some 2-grams (also called \emph{bigrams}) that occur in the previous sentence: (to, be), (be, able), (able, to), (to, answer), (answer, such), (such, questions), and so on.\footnote{You can explore different n-grams in a large collection of books using Google's n-gram viewer:"""),
    // w09-setmap-lab-dod:185, printed "OBS!"; the unit ends inside the \emph group
    """Prova att kompilera och testköra programmet för att verifiera att det fungerar (\emph{OBS!"""
      -> ("""Try to compile and run the program to verify that it works (\emph{NOTE!"""),
    // w09-setmap-lab-dod:368, matches the clamped Code block below; \code{fornamnefternamn} is renamed by the file's perFileId entry
    """Byt ut \code{fornamnefternamn} och \code{mejladr@plats.se} nedan mot ditt GitHub användarnamn eller ditt namn (''Förnamn Efternamn''). Om du föredrar att använda en annan texteditor än \code{nano} byter du även ut \code{nano} mot namnet på den editor du vill använda, t.ex."""
      -> ("""Replace \code{fornamnefternamn} and \code{name@example.com} below with your GitHub username or your name (''Firstname Lastname''). If you prefer a text editor other than \code{nano}, also replace \code{nano} with the name of the editor you want to use, e.g."""),
    // w10-inheritance-exercise-goals:5, printed "Can you declare" in a list of "Being able to" goals
    """Kunna deklarera och använda en arvshierarki i flera nivåer med nyckelordet \code{extends}."""
      -> ("""Being able to declare and use a multi-level inheritance hierarchy with the keyword \code{extends}."""),
    // w10-inheritance-exercise-goals:11, same
    """Kunna deklarera och använda överskuggade medlemmar och nyckelordet \code{override}."""
      -> ("""Being able to declare and use overridden members and the keyword \code{override}."""),
    // w12-assignment-photo:11, printed "so-called filter"
    """Bilder kan manipuleras genom applicering av olika s.k. \emph{filter}, som förändrar bildens pixlar på ett intressanta sätt."""
      -> ("""Images can be manipulated by applying various so-called \emph{filters}, which change the pixels of the image in interesting ways."""),
    // w12-assignment-photo:39, printed "MatrixIn the given" (the unit starts with the period) and "as well as for saving memory"
    """.""" + "\n" + """I den givna kodfilen \code{Matrix.scala} finns hjälp-funktioner för att skapa och uppdatera matriser med värden av typen \code{Short}, för att spara minne vid stora bilder."""
      -> (""".""" + "\n" + """In the given code file \code{Matrix.scala}, there are helper functions for creating and updating matrices with values of type \code{Short}, to save memory for large images."""),
    // ── the lab sign-off sheet, progress-forms.tex:41-61 (Hans 2026-12-17) ──
    // :50 printed "Name:" twice: the cache row rendered Namnteckning (signature) as "Name:".
    "Namnteckning:" -> "Signature:",
    // ── chapters 4-5: lect-w04-objects, w04-objects-exercise/lab, lect-w05-*, w05-classes-exercise ──
    // Prose keys copied from autotranslate/scratch/unit-probe.scala `clean:` output by a script.
    // Units that embed a Code/REPL block are written out whole, in English, because an Override
    // value is used verbatim. Inline \code{} in a value still passes through the file's
    // CodeGlossary.perFileId entry, which is why some values keep the Swedish name inside \code{}.
    // lect-w04-objects:50, printed "as do something or gives a hoste"; brace-unbalanced like the key
    """kan erbjuda \Emph{operationer} som \emph{gör} något eller ger ett \emph{värde"""
      -> ("""can offer \Emph{operations} that \emph{do} something or give a \emph{value"""),
    // lect-w04-objects:72, printed "the object's presenced" (tillstånd = state); brace-unbalanced like the key
    """alla variablers \Emph{värden} utgör tillsammans objektets \Alert{tillstånd"""
      -> ("""the \Emph{values} of all variables together make up the object's \Alert{state"""),
    // lect-w04-objects:74, was Swedish; brace-unbalanced like the key
    """objektets \Emph{delar} (attribut, metoder, etc.) kallas \Alert{medlemmar"""
      -> ("""the object's \Emph{parts} (attributes, methods, etc.) are called \Alert{members"""),
    // lect-w04-objects:102, printed "Using a finished function" and "is called factory method ."; the unit embeds the Code block
    """Använda en \Emph{färdig funktion} som skapar ett objekt åt oss, t.ex. \code{apply}:""" + "\n" + """\begin{Code}""" + "\n" + """Vector(1,2,3)  // skapa Vector-objekt med apply-metod""" + "\n" + """Vector.apply(1,2,3)  // explicit apply""" + "\n" + """\end{Code}""" + "\n" + """{\SlideFontTiny En funktion som skapar objekt kallas \Alert{fabriksmetod} ."""
      -> ("""Use a \Emph{ready-made function} that creates an object for us, e.g. \code{apply}:""" + "\n" + """\begin{Code}""" + "\n" + """Vector(1,2,3)  // create a Vector object with the apply method""" + "\n" + """Vector.apply(1,2,3)  // explicit apply""" + "\n" + """\end{Code}""" + "\n" + """{\SlideFontTiny A function that creates objects is called a \Alert{factory method}."""),
    // lect-w04-objects:109, printed "Make new on a class" and "many editions of the same type of objekt"; the unit embeds the Code block
    """Göra \code{new} på en klass (mer om klasser senare):""" + "\n" + """\begin{Code}""" + "\n" + """new introprog.PixelWindow() // skapa ett fönsterobjekt""" + "\n" + """\end{Code}""" + "\n" + """{""" + "\n" + """\SlideFontSmall Med \code{new} kan man skapa \Alert{många upplagor} av samma typ av objekt."""
      -> ("""Use \code{new} on a class (more about classes later):""" + "\n" + """\begin{Code}""" + "\n" + """new introprog.PixelWindow() // create a window object""" + "\n" + """\end{Code}""" + "\n" + """{""" + "\n" + """\SlideFontSmall With \code{new} you can create \Alert{many copies} of the same type of object."""),
    // lect-w04-objects:121, printed "Allocates automatic for the first time"
    """Allokeras \Alert{automatiskt} första gången man refererar objektet;"""
      -> ("""Allocated \Alert{automatically} the first time the object is referenced;"""),
    // lect-w04-objects:122, printed "man does not need to"
    """man behöver inte, och kan inte, skriva \code{new}."""
      -> ("""you do not need to, and cannot, write \code{new}."""),
    // lect-w04-objects:146, printed "Parentheses are optional"
    """Krullparenteser är valfria i Scala 3:"""
      -> ("""Curly braces are optional in Scala 3:"""),
    // lect-w04-objects:218, printed "infix Operator notation"
    """kan även skrivas med infix \Emph{operatornotation}:"""
      -> ("""can also be written with infix \Emph{operator notation}:"""),
    // lect-w04-objects:227, printed "Methods whose names begins with letters issues a warning"
    """Metoder vars namn \Emph{börjar med bokstäver} \Alert{ger varning} vid anrop med operatornotation om ej deklarerad med \code{infix} före \code{def}, detta för att uppmuntra konsekvent användning av punktnotation."""
      -> ("""Methods whose names \Emph{begin with letters} \Alert{give a warning} when called with operator notation unless declared with \code{infix} before \code{def}; this is to encourage consistent use of dot notation."""),
    // lect-w04-objects:234, the footnote linked sv.wikipedia Namnrymd
    """En \Emph{namnrymd}\footnote{\url{https://sv.wikipedia.org/wiki/Namnrymd}}   är en omgivning (kontext) i vilken alla namn är unika."""
      -> ("""A \Emph{namespace}\footnote{\url{https://en.wikipedia.org/wiki/Namespace}} is an environment (context) in which all names are unique."""),
    // lect-w04-objects:234, printed "avoid conflicts with collides between"
    """Genom att skapa flera olika namnrymder""" + "\n" + """  kan man undvika ''\Alert{krockar}'' mellan lika namn med olika betydelser (homonymer)."""
      -> ("""By creating several different namespaces""" + "\n" + """  you can avoid ''\Alert{clashes}'' between equal names with different meanings (homonyms)."""),
    // lect-w04-objects:239, printed "it can occur shadowing"
    """Dock kan det förekomma \Alert{skuggning} :"""
      -> ("""However, \Alert{shadowing} can occur:"""),
    // lect-w04-objects:437, printed "This code lies in the file" while f2 says "is in file"
    """Denna kod ligger i filen \texttt{f1.scala}:"""
      -> ("""This code is in the file \texttt{f1.scala}:"""),
    // lect-w04-objects:445, printed "The singelobjects" and "hejsan"; the unit embeds the Code block
    """Denna kod ligger i filen \texttt{f2.scala}:""" + "\n" + """\begin{Code}""" + "\n" + """package mittpaket""" + "\n" + """""" + "\n" + """object B:""" + "\n" + """  def hälsning: String = "hejsan"""" + "\n" + """\end{Code}""" + "\n" + """Singelobjekten \code{A} och \code{B} finns båda i namnrymden \code{mittpaket}."""
      -> ("""This code is in the file \texttt{f2.scala}:""" + "\n" + """\begin{Code}""" + "\n" + """package mypackage""" + "\n" + """""" + "\n" + """object B:""" + "\n" + """  def greeting: String = "hi there"""" + "\n" + """\end{Code}""" + "\n" + """The singleton objects \code{A} and \code{B} both reside in the namespace \code{mypackage}."""),
    // lect-w04-objects:456, the REPL comment was Swedish and the ls output said mittpaket under ls .../mypackage; the unit embeds the REPL
    """Paketdeklarationer medför att kompilatorn placerar bytekodfiler i en katalog med samma namn som paketet:""" + "\n" + """\begin{REPL}""" + "\n" + """> scala compile . // samkompilering av filer i aktuell katalog""" + "\n" + """> ls .scala-build/*/classes/main/""" + "\n" + """mittpaket""" + "\n" + """> ls .scala-build/*/classes/main/mittpaket""" + "\n" + """'A$.class'   A.class   A.tasty  'B$.class'   B.class   B.tasty """ + "\n" + """\end{REPL}""" + "\n" + """\pause""" + "\n" + """Idiom, syntax och semantik:"""
      -> ("""Package declarations make the compiler place bytecode files in a directory with the same name as the package:""" + "\n" + """\begin{REPL}""" + "\n" + """> scala compile . // compile all files in the current directory together""" + "\n" + """> ls .scala-build/*/classes/main/""" + "\n" + """mypackage""" + "\n" + """> ls .scala-build/*/classes/main/mypackage""" + "\n" + """'A$.class'   A.class   A.tasty  'B$.class'   B.class   B.tasty """ + "\n" + """\end{REPL}""" + "\n" + """\pause""" + "\n" + """Idiom, syntax and semantics:"""),
    // lect-w04-objects:682, printed "Evaluation is an important principle" (Lat = lazy was dropped)
    """Lat evaluering är en viktig princip inom funktionsprogrammering som möjliggör effektiva, oföränderliga datastrukturer där element allokeras först när de behövs."""
      -> ("""Lazy evaluation is an important principle in functional programming that enables efficient, immutable data structures where elements are allocated only when they are needed."""),
    // lect-w04-objects:733, printed "has a apply-method"
    """En funktion är ett objekt som har en \code{apply}-metod."""
      -> ("""A function is an object that has an \code{apply} method."""),
    // lect-w04-objects:749, slide title, printed "Pure functions are of functional type"
    """Fördjupning: Äkta funktionsobjekt är av funktionstyp"""
      -> ("""Deep dive: Genuine function objects have a function type"""),
    // lect-w04-objects:751, printed "has a apply-method"; the unit embeds the REPL, written out in English
    """En funktion är ett objekt \Alert{av funktionstyp} som har en \code{apply}-metod.}""" + "\n" + """\pause""" + "\n" + """\begin{REPLnonum}""" + "\n" + """scala> object öka extends (Int => Int):""" + "\n" + """         def apply(x: Int) = x + 1""" + "\n" + """ """ + "\n" + """scala> öka(1)""" + "\n" + """res2: Int = 2""" + "\n" + """""" + "\n" + """scala> Vector(1,2,3).map(öka)""" + "\n" + """res3: scala.collection.immutable.Vector[Int] = Vector(2, 3, 4)""" + "\n" + """""" + "\n" + """scala> öka.   // tryck TAB""" + "\n" + """... andThen   apply   compose ... toString ...""" + "\n" + """\end{REPLnonum}""" + "\n" + """Mer om \code{extends} senare i kursen..."""
      -> ("""A function is an object \Alert{of function type} that has an \code{apply} method.}""" + "\n" + """\pause""" + "\n" + """\begin{REPLnonum}""" + "\n" + """scala> object increase extends (Int => Int):""" + "\n" + """         def apply(x: Int) = x + 1""" + "\n" + """ """ + "\n" + """scala> increase(1)""" + "\n" + """res2: Int = 2""" + "\n" + """""" + "\n" + """scala> Vector(1,2,3).map(increase)""" + "\n" + """res3: scala.collection.immutable.Vector[Int] = Vector(2, 3, 4)""" + "\n" + """""" + "\n" + """scala> increase.   // press TAB""" + "\n" + """... andThen   apply   compose ... toString ...""" + "\n" + """\end{REPLnonum}""" + "\n" + """More about \code{extends} later in the course..."""),
    // lect-w04-objects:887, printed "We can slip importing each individual name"
    """Slipper skriva import på varje enskilt namn."""
      -> ("""No need to write an import for each individual name."""),
    // lect-w04-objects:900, slide title, printed "Name change during import"
    """Namnbyte vid import"""
      -> ("""Renaming on import"""),
    // lect-w04-objects:902, printed "avoid naming conflicts with name clashes during import"
    """Man kan undvika namnkrockar med \Emph{namnbyte vid import}."""
      -> ("""You can avoid name clashes by \Emph{renaming on import}."""),
    // lect-w04-objects:948, printed "make opposite an import"
    """Med \code{export} kan du göra \emph{motsatsen} till import:"""
      -> ("""With \code{export} you can do the \emph{opposite} of import:"""),
    // lect-w04-objects:1056, printed "a classpathlist of file paths called classpath"
    """Kompilatorerna \code{scalac} och \code{javac} och programmen \code{scala} och \code{java} som kör igång JVM använder \Alert{en lista med filsökvägar} kallad \Emph{classpath} när de söker efter kompilerad kod."""
      -> ("""The compilers \code{scalac} and \code{javac}, and the programs \code{scala} and \code{java} that start the JVM, use \Alert{a list of file paths} called \Emph{classpath} when they search for compiled code."""),
    // lect-w04-objects:591 REPL comment `// typalias`; no åäö, so no cache row was ever made
    """typalias"""
      -> ("""type alias"""),
    // lect-w04-objects:784 REPL comment; no åäö, so no cache row was ever made
    """instansiera en klass"""
      -> ("""instantiate a class"""),
    // w04-objects-exercise:404, Task 7, was Swedish (compendium-todo)
    """Ladda ner senaste utgåvan av jar-filen med \code{introprog}-paketet här:"""
      -> ("""Download the latest release of the jar file with the \code{introprog} package here:"""),
    // w04-objects-exercise:405, Task 7, was Swedish (compendium-todo)
    """Spara filen som heter \LibJar~(eller senare version) på lämplig plats."""
      -> ("""Save the file called \LibJar~(or a later version) in a suitable place."""),
    // w04-objects-exercise:583, Task 8, printed "using name mangling for imports"
    """Skriv om koden ovan med hjälp av namnbyte vid import så att färgerna kan skapas med \code{new JColor(...)}. Gör importen lokalt i singelobjektet \code{Color}."""
      -> ("""Rewrite the code above using renaming on import, so that the colors can be created with \code{new JColor(...)}. Do the import locally in the singleton object \code{Color}."""),
    // w04-objects-exercise:588, Task 8, printed "tre overlapping" (compendium-todo)
    """Inspireras av REPL-experimenten nedan och ändra ditt program i \code{hello-window.scala} så att \emph{tre} överlappande färgfyllda kvadrater ritas enligt den övre bilden till höger."""
      -> ("""Take inspiration from the REPL experiments below and change your program in \code{hello-window.scala} so that \emph{three} overlapping color-filled squares are drawn as in the upper picture on the right."""),
    // w04-objects-exercise:694, Task 9, printed "in the main program of main-method"
    """Vilken rad i huvudprogrammet i \code{main}-metoden tar hand om fallet att en knappnedtryckningshändelse har inträffat?"""
      -> ("""Which line in the main program, in the \code{main} method, handles the case where a key-press event has occurred?"""),
    // w04-objects-exercise:702, Task 9, printed "each muscle button press"
    """Med inspiration från implementationen av \code{TestPixelWindow}, skriv ett program som ritar gröna linjer mellan positionerna för varje musknapp-nedtryck och musknapp-uppsläpp som användaren gör."""
      -> ("""Inspired by the implementation of \code{TestPixelWindow}, write a program that draws green lines between the positions of each mouse-button press and mouse-button release that the user makes."""),
    // w04-objects-exercise:750, Task 10 title, printed "a apply-method"
    """Funktioner är objekt med en \code{apply}-metod."""
      -> ("""Functions are objects with an \code{apply} method."""),
    // w04-objects-exercise:755, Task 10, printed "is specific"
    """Metoden \code{apply} är speciell."""
      -> ("""The method \code{apply} is special."""),
    // w04-objects-exercise:781, Task 10, printed "a apply-method"
    """Vad skrivs ut om du med \code{Test()} anropar \code{apply}-metoden nedan?"""
      -> ("""What is printed if you call the \code{apply} method below with \code{Test()}?"""),
    // w04-objects-exercise:812, Task 11, printed "has permissions" (tillstånd = state)
    """Vilket av objekten i modulen \code{stringUtils} har tillstånd? Är det förändringsbart?"""
      -> ("""Which of the objects in the module \code{stringUtils} has state? Is it mutable?"""),
    // w04-objects-exercise:941, Task 14, printed "in the current library" (bibliotek = directory here); paket.scala -> packages.scala via perFileId
    """Koden nedan ligger i filen \code{paket.scala}. Rita en bild av katalogstrukturen som skapas i aktuellt bibliotek i underkatalogen \code{main} i \code{.scala-build} när nedan kod kompileras med:"""
      -> ("""The code below is in the file \code{paket.scala}. Draw a picture of the directory structure that is created in the current directory, in the subdirectory \code{main} of \code{.scala-build}, when the code below is compiled with:"""),
    // w04-objects-exercise:1052, Task 15 (compendium-todo); the \code spans follow perFileId
    """Denna konstruktion finns i Scala 2 men inte i Scala 3 eftersom nyckelordet \code{do} i Scala 3 används vid valfria klammerparenteser och indenteringssyntax i ''vanliga while''. Ett skäl att det kan anses ok att ta bort \code{do <satser> while <villkor>} är att en ''bakvänd while'' ändå i Scala 3 går att skriva om till en ''vanlig while'' genom att inkludera satserna som ska göras minst en gång i ett block på villkorets plats och låta satserna i loopen vara tomma värdet, alltså:"""
      -> ("""This construct exists in Scala 2 but not in Scala 3, because in Scala 3 the keyword \code{do} is used with optional braces and indentation syntax in ''ordinary while''. One reason why it can be considered OK to remove \code{do <satser> while <villkor>} is that in Scala 3 a ''backward while'' can still be rewritten as an ''ordinary while'' by putting the statements that must run at least once in a block in the place of the condition, and letting the loop body be the empty value, that is:"""),
    // w04-objects-exercise:1272, Task 19, paketnamn.objektnamn.metodnamn was Swedish (compendium-todo)
    """Anropa din \code{main}-funktion i REPL genom att ange sökvägen \textit{\texttt{paketnamn.objektnamn.metodnamn}} med en tom array som argument."""
      -> ("""Call your \code{main} function in the REPL by giving the path \textit{\texttt{packagename.objectname.methodname}} with an empty array as argument."""),
    // w04-objects-exercise:168, Task 3 solution, printed "Equivalence:"
    """Likhet: Både \code{import} och \code{export} styr synlighet."""
      -> ("""Similarity: Both \code{import} and \code{export} control visibility."""),
    // w04-objects-exercise:170, Task 3 solution, printed "One can attach export"
    """Man kan med \code{export} på ett smidigt sätt plocka ihop medlemmar från andra objekt och göra dem synliga från mitt eget objekt."""
      -> ("""With \code{export} you can conveniently gather members from other objects and make them visible from your own object."""),
    // w04-objects-exercise:490, Task 7 solution: the Swedish says bakgrundsfärg for foreground too (w04-objects-exercise:490)
    """anger bakgrundsfärg, defaultargument \code{java.awt.Color.green}""" + "\n" + """\end{itemize}""" + "\n" + """Man kan skapa nya fönsterinstanser till exempel så här:"""
      -> ("""sets the foreground color, default argument \code{java.awt.Color.green}""" + "\n" + """\end{itemize}""" + "\n" + """For example, you can create new window instances like this:"""),
    // w04-objects-exercise:318 REPL comment (typo unviker in the Swedish); no åäö, so no cache row was ever made
    """med lazy val unviker vi problemet"""
      -> ("""with lazy val we avoid the problem"""),
    // w04-objects-lab:132, Task 4, printed "since it only allows the object PixelWindow to access this"
    """Importera \code{introprog.PixelWindow} lokalt i \code{BlockWindow}. (En lokal import-deklaration är bra här eftersom det bara är detta objekt som behöver tillgång till \code{PixelWindow}.)"""
      -> ("""Import \code{introprog.PixelWindow} locally in \code{BlockWindow}. (A local import declaration is good here, since this is the only object that needs access to \code{PixelWindow}.)"""),
    // w04-objects-lab:139, Task 4, printed "add a simple print statement" and ran into the margin; the unit embeds the Code block
    """För att testa fönstret, lägg till en enkel testritning genom att i proceduren \code{drawWorld} använda \code{BlockWindow.window}, till exempel:""" + "\n" + """\begin{Code}""" + "\n" + """  def drawWorld(): Unit = """ + "\n" + """    BlockWindow.window.line(100, 10, 200, 20)""" + "\n" + """\end{Code}""" + "\n" + """Kompilera och kör och säkerställ att allt fungerar som förväntat."""
      -> ("""To test the window, add a simple test drawing in the procedure \code{drawWorld} using \code{BlockWindow.window}, for example:""" + "\n" + """\begin{Code}""" + "\n" + """  def drawWorld(): Unit = """ + "\n" + """    BlockWindow.window.line(100, 10, 200, 20)""" + "\n" + """\end{Code}""" + "\n" + """Compile and run, and make sure that everything works as expected."""),
    // w04-objects-lab:161, Task 5, printed "square, sized pixels"
    """Koordinatsystem i \code{BlockWindow} ska ha kvadratiska, \emph{stora} bildpunkter som består av många fönsterpixlar."""
      -> ("""The coordinate system in \code{BlockWindow} should have square, \emph{large} pixels that consist of many window pixels."""),
    // w04-objects-lab:167, Task 5, printed "coordinate (x, y) in block BlockWindow"
    """Om blockstorleken är $b$, så ligger koordinaten $(x, y)$ i \code{BlockWindow} på koordinaten $(bx, by)$ i \code{PixelWindow}."""
      -> ("""If the block size is $b$, then the coordinate $(x, y)$ in \code{BlockWindow} lies at the coordinate $(bx, by)$ in \code{PixelWindow}."""),
    // w04-objects-lab:171, Task 5; the Swedish says windows.fill, but the object's field is window (w04-objects-lab, BlockWindow skeleton)
    """Typ-alias-deklarationen av \code{Pos} ger ett beskrivande typnamn för en 2-tupel av heltal, som vi kan använda i parameterlistor för att betecknande positioner i ett \code{BlockWindow}. Se dokumentationen av \code{fill}-metoden i \code{PixelWindow}. Observera att du behöver räkna om block-koordinaterna i \code{pos} till fönsterkoordinater i \code{windows.fill}. Fyll i det som saknas nedan."""
      -> ("""The type alias declaration of \code{Pos} gives a descriptive type name for a 2-tuple of integers, which we can use in parameter lists to denote positions in a \code{BlockWindow}. See the documentation of the \code{fill} method in \code{PixelWindow}. Note that you need to convert the block coordinates in \code{pos} to window coordinates in \code{window.fill}. Fill in what is missing below."""),
    // w04-objects-lab:230, Task 7, printed "an PixelWindow"; the unit embeds the Code block
    """Lägg till denna funktion i \code{BlockWindow}:""" + "\n" + """\begin{Code}""" + "\n" + """  val maxWaitMillis = 10""" + "\n" + """""" + "\n" + """  def waitForKey(): String = """ + "\n" + """    window.awaitEvent(maxWaitMillis)""" + "\n" + """    while window.lastEventType != PixelWindow.Event.KeyPressed do""" + "\n" + """      window.awaitEvent(maxWaitMillis) // skip other events""" + "\n" + """    println(s"KeyPressed: ${window.lastKey}")""" + "\n" + """    window.lastKey""" + "\n" + """\end{Code}""" + "\n" + """\noindent Det finns olika sorters händelser som ett \code{PixelWindow} kan reagera på, till exempel tangenttryckningar och musklick."""
      -> ("""Add this function to \code{BlockWindow}:""" + "\n" + """\begin{Code}""" + "\n" + """  val maxWaitMillis = 10""" + "\n" + """""" + "\n" + """  def waitForKey(): String = """ + "\n" + """    window.awaitEvent(maxWaitMillis)""" + "\n" + """    while window.lastEventType != PixelWindow.Event.KeyPressed do""" + "\n" + """      window.awaitEvent(maxWaitMillis) // skip other events""" + "\n" + """    println(s"KeyPressed: ${window.lastKey}")""" + "\n" + """    window.lastKey""" + "\n" + """\end{Code}""" + "\n" + """\noindent There are different kinds of events that a \code{PixelWindow} can react to, for example key presses and mouse clicks."""),
    // w04-objects-lab:280, oral-check question, printed "so-called moduler" (the Swedish \code{moduler} is not code)
    """Vi använde flera singelobjekt som olika s.k. \code{moduler} i denna laboration. Vad är fördelen med att att dela upp koden i moduler?"""
      -> ("""We used several singleton objects as so-called \code{modules} in this lab. What is the advantage of dividing the code into modules?"""),
    // w04-objects-lab:413, Task 13, printed "the window's upper 7 block"
    """Koden i \code{Worm} förutsätter att himmel finns i fönstrets översta $7$ block."""
      -> ("""The code in \code{Worm} assumes that the sky is in the window's top $7$ blocks."""),
    // w04-objects-lab:413, Task 13, printed "How many blocks in the sky can actually be a constant"
    """Hur många block som är himmel kan egentligen med fördel vara en konstant med ett bra namn på en bra plats."""
      -> ("""The number of sky blocks should really be a constant with a good name in a good place."""),
    // w04-objects-lab-goals:9, printed "name mangling during import"
    """Kunna ge exempel på en situation där man har nytta av namnbyte vid import."""
      -> ("""Be able to give an example of a situation where renaming on import is useful."""),
    // lect-w05-classes:35, printed "a in-stance"
    """Då skapas \Alert{avbildningar} av stämpeln -- motsvarar \Emph{allokering av ett objekt} som är en \Emph{instans} av klassen."""
      -> ("""Then \Alert{imprints} of the stamp are created -- corresponding to \Emph{allocation of an object} that is an \Emph{instance} of the class."""),
    // lect-w05-classes:287, printed "become attribute initialized"; brace-unbalanced like the key
    """Klass-parametrar} blir \Alert{attribut} som initialiseras med de argument som ges vid \code{new}."""
      -> ("""Class parameters} become \Alert{attributes} that are initialized with the arguments given at \code{new}."""),
    // lect-w05-classes:616, printed "do indirectly instantiation"
    """Instansiera \Alert{inte direkt}, utan \Emph{indirekt} genom användning av \Emph{fabriksmetoder}:"""
      -> ("""Do \Alert{not} instantiate \Alert{directly}, but \Emph{indirectly}, using \Emph{factory methods}:"""),
    // lect-w05-classes:651, printed "and can new."
    """Medlemmar i ett kompanjonsobjekt \Alert{får accessa privata} medlemmar i kompanjonsklassen (och vice versa) och kompanjonsobjektet får därför accessa privat konstruktor och kan göra \code{new}."""
      -> ("""Members of a companion object \Alert{may access private} members of the companion class (and vice versa), so the companion object can access the private constructor and use \code{new}."""),
    // lect-w05-classes:800, printed "refer to an same"; fem1/fem2 -> five1/five2 via perFileId
    """Deklarera två \code{val}-variabler som kallas \code{fem1} och \code{fem2} och som båda refererar till \Alert{samma} \code{Mutant}-instans."""
      -> ("""Declare two \code{val} variables called \code{fem1} and \code{fem2} that both refer to the \Alert{same} \code{Mutant} instance."""),
    // lect-w05-classes:880, slide title, printed "Helper Constructors" while the text says auxiliary constructor
    """Fördjupning: Hjälpkonstruktorer i Scala (ovanliga)"""
      -> ("""Deep dive: Auxiliary constructors in Scala (uncommon)"""),
    // lect-w05-classes:900, slide title, printed "Usage of Helper Constructor"
    """Fördjupning: Användning av hjälpkonstruktor"""
      -> ("""Deep dive: Using auxiliary constructors"""),
    // lect-w05-classes:891 code comment, printed "call helper constructor"
    """anropa hjälpkonstruktor"""
      -> ("""call auxiliary constructor"""),
    // lect-w05-classes:919, printed "or overridden" (överlagrade = overloaded)
    """fabriksmetoder i kompanjonsobjekt, antingen med default-argument eller överlagrade."""
      -> ("""factory methods in the companion object, either with default arguments or overloaded."""),
    // lect-w05-classes:947, printed "an value is missing"
    """I Java och många andra språk använder man ofta nyckelordet \code{null} för att representera att ett \Alert{värde saknas}."""
      -> ("""In Java and many other languages, the keyword \code{null} is often used to represent that a \Alert{value is missing}."""),
    // lect-w05-classes:1062, the comment // glöm ej kolla null printed "don't forget to check f" (cut off at the margin); the unit embeds the Code block, so a comment-only key never matched
    """Använd denna kompilatoroption för att få hjälp med varningar vid risk för initialiseringsproblem: \code{-Wsafe-init}""" + "\n" + """\end{itemize}""" + "\n" + """\pause""" + "\n" + """Om du \Alert{verkligen} behöver ha ett oinitialiserat värde:""" + "\n" + """\begin{Code}""" + "\n" + """class Box:""" + "\n" + """  private var x: String = scala.compiletime.uninitialized // tydliggör null-risk""" + "\n" + """  def get: String = if x != null then x else ""           // glöm ej kolla null""" + "\n" + """  def getOrElse(alt: String): String = if x != null then x else alt  """ + "\n" + """  def set(value: String): Unit = x = value""" + "\n" + """\end{Code}""" + "\n" + """Försök att \Alert{undvika} \code{null} om det går eftersom det ger stor risk för buggar!"""
      -> ("""Use this compiler option to get help with warnings about initialization risks: \code{-Wsafe-init}""" + "\n" + """\end{itemize}""" + "\n" + """\pause""" + "\n" + """If you \Alert{really} need an uninitialized value:""" + "\n" + """\begin{Code}""" + "\n" + """class Box:""" + "\n" + """  private var x: String = scala.compiletime.uninitialized // explicit null risk""" + "\n" + """  def get: String = if x != null then x else ""           // check for null""" + "\n" + """  def getOrElse(alt: String): String = if x != null then x else alt  """ + "\n" + """  def set(value: String): Unit = x = value""" + "\n" + """\end{Code}""" + "\n" + """Try to \Alert{avoid} \code{null} if you can, since it carries a high risk of bugs!"""),
    // lect-w05-classes:282 code comment, printed "is not visible from out" (cut off at the margin)
    """privat medlem syns inte utåt"""
      -> ("""private: not visible outside"""),
    // lect-w05-classes:283 code comment, printed "is called a me" (cut off at the margin)
    """funktion i objekt kallas metod"""
      -> ("""function in object = method"""),
    // lect-w05-classes:1106, table cell, printed "Multiple warnings for several cases of uncertain code"
    """Extra varningar vid flera fall av osäker kod."""
      -> ("""Extra warnings for several cases of unsafe code."""),
    // lect-w05-classes:1107, table cell, printed "Explanation of using external functions"
    """Förklaring vid användning av utgående funktioner."""
      -> ("""Explanation when deprecated features are used."""),
    // lect-w05-classes:1110, table cell, printed "Beware of using"
    """Varna vid användning av ännu ej initialiserade attribut."""
      -> ("""Warn when attributes are used before they have been initialized."""),
    // lect-w05-classes:1162, printed "almost all attributes private are made private"
    """Därför gör man i dessa språk nästan alltid alla attribut \Alert{privata} för att förhindra att de ändras på ett okontrollerat sätt."""
      -> ("""Therefore, in these languages, attributes are almost always made \Alert{private}, to prevent them from being changed in an uncontrolled way."""),
    // lect-w05-classes:1168, printed "(But no common in Scala.)"
    """Dessa metoder känns i många språk igen genom konventionen att de heter något som börjar med \Emph{get} respektive \Emph{set}. (Men \Alert{ej} vanligt i Scala.)"""
      -> ("""In many languages, these methods are recognized by the convention that their names start with \Emph{get} and \Emph{set}, respectively. (But this is \Alert{not} common in Scala.)"""),
    // lect-w05-classes:1235, printed "but regret us"; the unit embeds the Code block
    """Antag att vi började med nedan variant, men \Alert{ångrar} oss och sedan vill införa funktionalitet som förhindrat negativ ålder \Emph{utan att ändra i klientkod}:""" + "\n" + """\begin{Code}""" + "\n" + """class Person(val name: String):""" + "\n" + """  var age = 0""" + "\n" + """\end{Code}""" + "\n" + """Om vi inför en ny metod \code{setAge} och gör attributet \code{age} privat så funkar det \Alert{inte} längre att skriva  \code{ p.age = 42 } och vi ''kvaddar'' klientkoden!"""
      -> ("""Suppose we started with the variant below, but \Alert{change our minds} and now want to add functionality that prevents a negative age \Emph{without changing client code}:""" + "\n" + """\begin{Code}""" + "\n" + """class Person(val name: String):""" + "\n" + """  var age = 0""" + "\n" + """\end{Code}""" + "\n" + """If we add a new method \code{setAge} and make the attribute \code{age} private, it \Alert{no} longer works to write \code{ p.age = 42 }, and we ''wreck'' the client code!"""),
    // lect-w05-classes:1251, printed "ends with med _="; brace-unbalanced like the key
    """En \Emph{setter} kan i Scala skapas med en procedur vars \Alert{namn slutar med"""
      -> ("""In Scala, a \Emph{setter} can be created with a procedure whose \Alert{name ends with"""),
    // lect-w05-equality:35, printed stray backticks: ‘equals‘ ‘==‘ ‘structural equality‘
    """I Scalas standardbibliotek har man överskuggat \code{equals} så att metoden \code{==} ger test av \Emph{innehållslikhet} mellan instanser:"""
      -> ("""In Scala's standard library, \code{equals} has been overridden so that the method \code{==} tests \Emph{structural equality} between instances:"""),
    // lect-w05-case-classes:36, slide title, printed "Summary case-class-candy"
    """Sammanfattning case-klass-godis"""
      -> ("""Summary of case-class candy"""),
    // lect-w05-case-classes:37, printed "Remember-to-list"
    """Kom-ihåg-lista med ''godis'' i \code{case}-klasser så här långt:"""
      -> ("""A checklist of the ''candy'' in \code{case} classes so far:"""),
    // w05-classes-exercise:57, Task 2, printed "have permissions (attributes)" (tillstånd = state)
    """Du har i övning \texttt{\ExeWeekFOUR}~sett hur singelobjekt i en egen namnrymd  kan samla funktioner (metoder) och ha tillstånd (attribut). Men singelobjekt finns bara i en upplaga."""
      -> ("""In exercise \texttt{\ExeWeekFOUR}~you saw how singleton objects in a namespace of their own can collect functions (methods) and have state (attributes). But a singleton object exists in only one copy."""),
    // w05-classes-exercise:162, Task 4, the footnote printed "it is instead val inherent visibility"
    """Om inget anges framför en klassparameter är det den allra mest restriktiva synligheten \code{private[this] val} som gäller, vilket innebär att namnet bara syns i den aktuella instansen\footnote{För case-klasser, som vi ska se snart, är det i stället \code{val} medförande synlighet och oföränderlighet som gäller (alltså inte \code{private[this] val}).}."""
      -> ("""If nothing is given in front of a class parameter, the most restrictive visibility \code{private[this] val} applies, which means that the name is visible only in the current instance\footnote{For case classes, as we will soon see, it is instead \code{val}, with its visibility and immutability, that applies (that is, not \code{private[this] val}).}."""),
    // w05-classes-exercise:220, Task 5, printed "generic apply methods"; Scala 3 calls them universal apply methods, as the solution says
    """Vad är skillnaden mellan instansiering med universella apply-metoder och instansiering med \code|new|?"""
      -> ("""What is the difference between instantiating with universal apply methods and instantiating with \code|new|?"""),
    // w05-classes-exercise:269, Task 6, printed "their own own instance"
    """I nästa laboration ska du bygga vidare på \code{blockmole}-labben och göra ett spel för två spelare där varje spelare styr sin \emph{egen} instans av en \code{blockmole}. Vi måste då göra om \code{Mole} så att den blir en klass i stället för ett singelobjekt."""
      -> ("""In the next lab, you will build on the \code{blockmole} lab and make a game for two players, where each player controls their \emph{own} instance of a \code{blockmole}. We must then turn \code{Mole} into a class instead of a singleton object."""),
    // w05-classes-exercise:300, Task 6, tangent = key
    """Metoden \code{direction} ska ge ett delta-steg i rätt \code{(x, y)}-riktning för ett givet tangentnamn."""
      -> ("""The method \code{direction} should give a delta step in the right \code{(x, y)} direction for a given key name."""),
    // w05-classes-exercise:300, Task 6, printed "if the tangent name exists in any of the four direction tangents"
    """Metoden \code{has} ska ge \code{true} om tangentnamnet finns i någon av de fyra riktningstangenterna i denna denna \code{KeyControl}-instans, annars \code{false}."""
      -> ("""The method \code{has} should return \code{true} if the key name is one of the four direction keys in this \code{KeyControl} instance, otherwise \code{false}."""),
    // w05-classes-exercise:344, Task 6, printed "control the fan"
    """Varje instans har även oföränderliga attribut som håller reda på dess namn, dess färg och vilka tangenter som kan användas för att styra mullvaden."""
      -> ("""Each instance also has immutable attributes that keep track of its name, its color, and which keys can be used to control the mole."""),
    // w05-classes-exercise:464, Task 7, printed "Man creates instances"
    """Man skapar instanser av klasser med \code{new}. Då anropas konstruktorn och plats reserveras i datorns minne för objektet."""
      -> ("""Instances of classes are created with \code{new}. The constructor is then called, and space is reserved in the computer's memory for the object."""),
    // w05-classes-exercise:1126, Task 15, printed "a bouncing ball"
    """Du ska implementera en modell av en hoppande groda som uppfyller följande krav:"""
      -> ("""You will implement a model of a jumping frog that meets the following requirements:"""),
    // w05-classes-exercise:1128, Task 15, printed "Each object"
    """Varje grodobjekt ska hålla reda på var den är."""
      -> ("""Each frog object should keep track of where it is."""),
    // w05-classes-exercise:1129, Task 15, printed "Each jump object ... how far the jump has jumped"
    """Varje grodobjekt ska hålla reda på hur långt grodan hoppat totalt."""
      -> ("""Each frog object should keep track of how far the frog has jumped in total."""),
    // w05-classes-exercise:1130, Task 15, printed "Each particle object"
    """Varje grodobjekt ska kunna beräkna hur långt det är mellan grodans nuvarande position och utgångsläget."""
      -> ("""Each frog object should be able to calculate the distance between the frog's current position and its starting position."""),
    // w05-classes-exercise:1131, Task 15, printed "All nodes"
    """Alla grodor börjar sitt hoppande i origo."""
      -> ("""All frogs start their jumping at the origin."""),
    // w05-classes-exercise:1132, Task 15, printed "A particle can jump"
    """En groda kan hoppa enligt två metoder:"""
      -> ("""A frog can jump according to two methods:"""),
    // w05-classes-exercise:1159, Task 15 tips, printed "paste the new code snippet"
    """Inför en metod i taget och klistra in den nya grodan i REPL efter varje utvidgning och testa."""
      -> ("""Introduce one method at a time, and paste the new frog into the REPL after each extension and test it."""),
    // w05-classes-exercise:1164, Task 15, printed "If no control fails"
    """Om ingen kontroll går fel ska \code{"Test Ok!"} skrivas ut, annars ska exekveringen avbrytas."""
      -> ("""If no check fails, \code{"Test Ok!"} should be printed; otherwise the execution should be aborted."""),
    // w05-classes-exercise:1168, Task 15, printed "Before setting the attributes"
    """Inför setters för attributen som håller reda på x- och y-postitionen. Förändringar av positionen i x- eller y-led ska räknas som ett hopp och alltså registreras i det attribut som håller reda på det ackumulerade hoppavståndet."""
      -> ("""Introduce setters for the attributes that keep track of the x and y positions. Changes of the position in the x or y direction should count as a jump and thus be registered in the attribute that keeps track of the accumulated jump distance."""),
    // w05-classes-exercise:1170, Task 15, printed "a massive crop collision ... 100 crops"
    """Simulera ett massivt grodhoppande med krockdetektering genom att skapa 100 grodor som till att börja med är placerade på x-axeln med avståndet $8$ längdenheter mellan sig."""
      -> ("""Simulate massive frog jumping with collision detection by creating 100 frogs that are initially placed on the x-axis with a distance of $8$ length units between them."""),
    // w05-classes-exercise:1170, Task 15, printed "a randomly selected grain"
    """För varje runda i en \code{while}-sats, låt en slumpässigt vald groda göra ett \code{randomJump} tills någon groda befinner sig närmare än $0.5$ längdenheter, vilket är definitionen på att de har krockat."""
      -> ("""For each round of a \code{while} loop, let a randomly chosen frog make a \code{randomJump} until some frog is closer than $0.5$ length units to another, which is the definition of a collision."""),
    // w05-classes-exercise:1170, Task 15, printed "before anything collides"
    """Räkna hur många looprundor som behövs innan något grodpar krockar och skriv ut antalet."""
      -> ("""Count how many loop rounds are needed before some pair of frogs collides, and print that number."""),
    // w05-classes-exercise:1170, Task 15; the Swedish sentence stops at "det totala antalet" (w05-classes-exercise:1170), completed from the solution's second println
    """Skriv även ut det totala antalet"""
      -> ("""Also print the total distance jumped by all frogs."""),
    // w05-classes-exercise:1170, Task 15 tip, printed "Use a dense vector"
    """Använd en grodvektor."""
      -> ("""Use a vector of frogs."""),
    // w05-classes-exercise:1305, Task 16, printed "charging per migration"
    """I affärsmodellen ingår att ta betalt per förflyttning."""
      -> ("""The business model includes charging per move."""),
    // w05-classes-exercise:1316, Task 16, printed "the current size of the square at the time of its construction"
    """UberSquare är oroliga för att kvadraterna flyttas för långt bort och bestämmer därför att för varje förflyttning ska den ackumulerade kvadratkostnaden ökas med den nya positionens avstånd till ursprungsläget vid kvadratens konstruktion multiplicerat med aktuell storlek på kvadraten."""
      -> ("""UberSquare is worried that the squares are moved too far away, and therefore decides that for each move, the accumulated square cost is increased by the distance from the new position to the square's original position at construction, multiplied by the current size of the square."""),
    // w05-classes-exercise:1448, Task 17 title, printed "Help constructor"
    """Hjälpkonstruktor."""
      -> ("""Auxiliary constructor."""),
    // w05-classes-exercise:1454, Task 17, printed "helper constructor" (lect-w05-classes and the slides say auxiliary)
    """I Scala kallas en sådan extra konstruktor för \textbf{hjälpkonstruktor} ."""
      -> ("""In Scala, such an extra constructor is called an \textbf{auxiliary constructor}."""),
    // w05-classes-exercise:1456, Task 17, printed "helper constructor"
    """En hjälpkonstruktor skapar man i Scala genom att definiera en metod som har det speciella namnet \code{this}, alltså en deklaration \code{def this(...) = ...} Hjälpkonstruktorer måste börja med att anropa en annan konstruktor, antingen den primära konstruktorn (d.v.s. den som klasshuvudet definierar) eller en tidigare definierad  hjälpkonstruktor."""
      -> ("""An auxiliary constructor is created in Scala by defining a method with the special name \code{this}, that is, a declaration \code{def this(...) = ...} Auxiliary constructors must begin by calling another constructor, either the primary constructor (that is, the one the class header defines) or a previously defined auxiliary constructor."""),
    // w05-classes-exercise:1458, Task 17
    """Läs mer om hjälpkonstruktorer här:"""
      -> ("""Read more about auxiliary constructors here:"""),
    // w05-classes-exercise:1460, Task 17
    """Hitta på en egen uppgift med hjälpkonstruktorer, baserat på någon av klasserna i tidigare övningar."""
      -> ("""Come up with your own task using auxiliary constructors, based on one of the classes in the earlier exercises."""),
    // w05-classes-exercise:700, Task 9 solution, printed "snakelike" (skallig = bald)
    """Vi skapar två rymdvarelser, \code{alien} och \code{predator}, med vardera två ben och två armar, samt vardera två huvuden (där det ena är skalligt och det andra har hår). Efter det är varken \code{alien} eller \code{predator} skallig eftersom båda har ett huvud med hår."""
      -> ("""We create two space creatures, \code{alien} and \code{predator}, each with two legs and two arms, and two heads each (one bald and the other with hair). After that, neither \code{alien} nor \code{predator} is bald, since both have a head with hair."""),
    // w05-classes-exercise:700, Task 9 solution
    """Sen låter man referensen till \code{predator}s huvud med hår referera till aliens huvud utan hår."""
      -> ("""Then the reference to \code{predator}'s head with hair is made to refer to the alien's head without hair."""),
    // w05-classes-exercise:700, Task 9 solution, printed "fully classed"
    """Nu är predator helt skallig och delar huvud med alien."""
      -> ("""Now predator is completely bald and shares a head with alien."""),
    // ── chapter 6: lect-w06-matching/-exceptions/-equals, w06-patterns-exercise, w06-patterns-lab ──
    // Prose keys copied from autotranslate/scratch/unit-probe.scala `clean:` output by a script.
    // Units that embed a Code/REPL block are written out whole, in English, because an Override
    // value is used verbatim. A value that starts with a space continues a unit that opens right
    // after a masked \code{} (`\code{lift}-metoden ...`): the splice is verbatim.
    // w06 chaphead item, printed "try" (so the list read try, try); identity, catch is the keyword
    """catch"""
      -> ("""catch"""),
    // w06 chaphead item, printed "gather"; identity, collect is the method name
    """collect"""
      -> ("""collect"""),
    // lect-w06-matching:10, printed "is fully :" (the \Alert word was lost)
    """Scalas typsystem är \Alert{fullständigt}:"""
      -> ("""Scala's type system is \Alert{unified}:"""),
    // lect-w06-matching:14, printed "more specific" (mindre = less)
    """Inget värde har enbart typen \code{Nothing}; alla objekttyper är mindre specifika än så."""
      -> ("""No value has only the type \code{Nothing}; all object types are less specific than that."""),
    // lect-w06-matching:22 code comment, printed "will give"; it states the hashCode contract
    """ska ge samma heltal om equals true"""
      -> ("""must give the same integer if equals is true"""),
    // lect-w06-matching:30 code comment, printed "runtime type casting uncertainty"
    """osäker typkonvertering vid körtid"""
      -> ("""unsafe type cast at runtime"""),
    // lect-w06-matching:84 code comment; no åäö, so no cache row was ever made
    """en annan subtyp"""
      -> ("""another subtype"""),
    // lect-w06-matching:116, was Swedish (compendium-todo 6.1.3)
    """Med match-uttryck kan man också göra \Emph{mönstermatchning} mot case-klass-instanser, t.ex. för att på ett smidigt sätt undersöka om attribut har speciella värden."""
      -> ("""With match expressions you can also do \Emph{pattern matching} on case class instances, e.g. to conveniently check whether attributes have particular values."""),
    // lect-w06-matching:139 code comment, printed "split on a dot" (punkt = Point here)
    """plocka isär en punkt"""
      -> ("""take a point apart"""),
    // lect-w06-matching:143, printed "a Constructor patterns"
    """kallas ett \Emph{konstruktormönster}."""
      -> ("""is called a \Emph{constructor pattern}."""),
    // lect-w06-matching:187, slide title, printed "Check if it matches match-expression"
    """Kolla om det passar med \texttt{match}-uttryck"""
      -> ("""Checking for a match with \texttt{match} expressions"""),
    // lect-w06-matching:234, printed "Parentheses after match optional on a new line case."
    """Klammerparenteser efter \code{match} valfria om \code{case} på ny rad."""
      -> ("""Curly braces after \code{match} are optional if \code{case} is on a new line."""),
    // lect-w06-matching:236, printed "Klammernessers are not needed" (compendium-todo 6.1.7)
    """Klammerparenteser behövs ej efter \code{=>} vid många rader."""
      -> ("""Curly braces are not needed after \code{=>} for several lines."""),
    // lect-w06-matching:247, printed "a so-called garden"; the unit embeds a clamped Code block, kept as is
    """Man kan stoppa in en s.k \Emph{gard}  innan pilen \code{=>} för att villkora matchningen: (notera \code{if} utan \code{then})""" + "\n" + """\ifswedish""" + "\n" + """\begin{Code}""" + "\n" + """val g = scala.io.StdIn.readLine("Ange en grönsak: ")""" + "\n" + """val smak = g match """ + "\n" + """  case "gurka" if math.random() > 0.5 => "gott ibland!"""" + "\n" + """  case "tomat" => "jättegott!"""" + "\n" + """  case "broccoli" => "ganska gott..."""" + "\n" + """  case _ => "mindre gott..."""" + "\n" + """\end{Code}""" + "\n" + """\else""" + "\n" + """\begin{Code}""" + "\n" + """val g = scala.io.StdIn.readLine("Enter a vegetable: ")""" + "\n" + """val taste = g match """ + "\n" + """  case "cucumber" if math.random() > 0.5 => "tasty sometimes!"""" + "\n" + """  case "tomato" => "very tasty!"""" + "\n" + """  case "broccoli" => "quite tasty..."""" + "\n" + """  case _ => "less tasty..."""" + "\n" + """\end{Code}""" + "\n" + """\fi{}""" + "\n" + """\code{case}-grenen med gard ger bara en lyckad matchning"""
      -> ("""You can put a so-called \Emph{guard} before the arrow \code{=>} to make the match conditional: (note \code{if} without \code{then})""" + "\n" + """\ifswedish""" + "\n" + """\begin{Code}""" + "\n" + """val g = scala.io.StdIn.readLine("Ange en grönsak: ")""" + "\n" + """val smak = g match """ + "\n" + """  case "gurka" if math.random() > 0.5 => "gott ibland!"""" + "\n" + """  case "tomat" => "jättegott!"""" + "\n" + """  case "broccoli" => "ganska gott..."""" + "\n" + """  case _ => "mindre gott..."""" + "\n" + """\end{Code}""" + "\n" + """\else""" + "\n" + """\begin{Code}""" + "\n" + """val g = scala.io.StdIn.readLine("Enter a vegetable: ")""" + "\n" + """val taste = g match """ + "\n" + """  case "cucumber" if math.random() > 0.5 => "tasty sometimes!"""" + "\n" + """  case "tomato" => "very tasty!"""" + "\n" + """  case "broccoli" => "quite tasty..."""" + "\n" + """  case _ => "less tasty..."""" + "\n" + """\end{Code}""" + "\n" + """\fi{}""" + "\n" + """The \code{case} branch with a guard only gives a successful match"""),
    // lect-w06-matching:347, printed "Upon successful matching transformed the value"; the unit embeds a clamped Code block, kept as is
    """Antag att vi har nedan oäkta funktion \code{f} som vi vill matcha på:""" + "\n" + """\ifswedish""" + "\n" + """\begin{Code}""" + "\n" + """def f() =   // Vilken returtyp härleds av kompilatorn? """ + "\n" + """  if math.random() < 0.5 then 42 + math.random() """ + "\n" + """  else s"gurka ${math.random()}"""" + "\n" + """\end{Code}""" + "\n" + """\else""" + "\n" + """\begin{Code}""" + "\n" + """def f() =   // Which return type does the compiler infer?""" + "\n" + """  if math.random() < 0.5 then 42 + math.random() """ + "\n" + """  else s"cucumber ${math.random()}"""" + "\n" + """\end{Code}""" + "\n" + """\fi{}""" + "\n" + """\pause """ + "\n" + """Med en typannotering efter en variabel får man ett \Emph{typat mönster} . Vid lyckad matchning \Alert{omvandlas} värdet till den specifika typen och binds till variabeln."""
      -> ("""Suppose we have the impure function \code{f} below, which we want to match on:""" + "\n" + """\ifswedish""" + "\n" + """\begin{Code}""" + "\n" + """def f() =   // Vilken returtyp härleds av kompilatorn? """ + "\n" + """  if math.random() < 0.5 then 42 + math.random() """ + "\n" + """  else s"gurka ${math.random()}"""" + "\n" + """\end{Code}""" + "\n" + """\else""" + "\n" + """\begin{Code}""" + "\n" + """def f() =   // Which return type does the compiler infer?""" + "\n" + """  if math.random() < 0.5 then 42 + math.random() """ + "\n" + """  else s"cucumber ${math.random()}"""" + "\n" + """\end{Code}""" + "\n" + """\fi{}""" + "\n" + """\pause """ + "\n" + """With a type annotation after a variable you get a \Emph{typed pattern}. On a successful match, the value is \Alert{converted} to the specific type and bound to the variable."""),
    // lect-w06-matching:411, printed "Matchable introduced in Scala 3 with opaque type alias as guaranteed never boxed"; the unit opens after \code{Matchable}
    """infördes i Scala 3 med \Emph{opaka typalias} som garanterat aldrig boxas men inte kan mönstermatchas. (Ingår ej i denna kurs.)"""
      -> (""" was introduced in Scala 3 together with \Emph{opaque type aliases}, which are guaranteed never to be boxed but cannot be pattern matched. (Not part of this course.)"""),
    // lect-w06-matching:664, printed "Fallgrop"; brace-unbalanced like the key
    """Fallgrop}: matcha \Alert{värde} som börjar med \Alert{liten} bokstav."""
      -> ("""Pitfall}: matching a \Alert{value} that starts with a \Alert{lowercase} letter."""),
    // lect-w06-matching:795, printed "_ confirms" (kvittar = does not matter)
    """matchar om 3 element, \_ kvittar"""
      -> ("""matches if 3 elements, \_ does not matter"""),
    // lect-w06-matching:797, printed "tail receipt"
    """intresserad av första, svans kvittar"""
      -> ("""interested in the first, the tail does not matter"""),
    // lect-w06-matching:826, printed "curly braces are neededcase when using match" -- the meaning was reversed
    """Notera att \Alert{krullparentes behövs} vid \code{case} utan \code{match}."""
      -> ("""Note that \Alert{curly braces are needed} for \code{case} without \code{match}."""),
    // lect-w06-exceptions:41, printed "Memory is lost."
    """Minnet är slut."""
      -> ("""Out of memory."""),
    // lect-w06-exceptions:55, printed "With the function require(b), a IllegalArgumentException" -- no verb
    """Med funktionen \code{require(b)} skapas ett"""
      -> ("""The function \code{require(b)} creates an"""),
    // lect-w06-exceptions:57, printed "With the function assert(b), a AssertionError" -- no verb
    """Med funktionen \code{assert(b)} skapas ett"""
      -> ("""The function \code{assert(b)} creates an"""),
    // lect-w06-exceptions:69, slide title, printed "with primitives throw"
    """Kasta undantag direkt med primitiva"""
      -> ("""Throw exceptions directly with the primitive"""),
    // lect-w06-exceptions:87, printed "encloses code ... in."; brace-unbalanced like the key
    """kapslar in} kod som kan ge undantag."""
      -> ("""encapsulates} code that can throw exceptions."""),
    // lect-w06-equals:17, printed "Överskugga equals" and "Shadowing equals" (överskugga = override)
    """Svårare: Gör fördjupningsuppgifterna  \textit{''Överskugga \code{equals}''} och \textit{''Överskugga equals vid arv''} om du vill se hur en \Emph{komplett} \code{equals} ska se ut som fungerar \Alert{i alla lägen}."""
      -> ("""Harder: Do the deep-dive tasks \textit{''Override \code{equals}''} and \textit{''Override equals in inheritance''} if you want to see what a \Emph{complete} \code{equals} that works \Alert{in all situations} looks like."""),
    // lect-w06-equals:29, printed "for types like not have no subtypes"
    """Recept för implementation av \code{equals} som fungerar för typer som \Alert{inte} har några subtyper:"""
      -> ("""A recipe for implementing \code{equals} that works for types that have \Alert{no} subtypes:"""),
    // lect-w06-equals:45, printed "A type-safe ... test that guarantees only compares"
    """Ett \Alert{typsäkrare} innehållslikhetstest som \Emph{garanterat} bara jämför en gurka med en gurka och inget annat:"""
      -> ("""A \Alert{more type-safe} structural equality test that is \Emph{guaranteed} to compare a cucumber only with a cucumber and nothing else:"""),
    // lect-w06-equals:58, printed "Before this method:" (inför = introduce)
    """Inför denna metod:"""
      -> ("""Introduce this method:"""),
    // lect-w06-equals:58, printed "If a subclass is needed, override."
    """Observera att typen på parametern ska vara \code{Any}. Om subklass behövs \code{override}."""
      -> ("""Note that the parameter type must be \code{Any}. In a subclass, \code{override} is needed."""),
    // lect-w06-equals:62, printed "Before the method equals"
    """Inför metoden \code{equals} och var noga med att parametern har typen \code{Any}:"""
      -> ("""Introduce the method \code{equals}, and make sure that the parameter has the type \code{Any}:"""),
    // lect-w06-equals:100, printed "universal equality" twice on one slide
    """Detta kalla \Emph{multiversell likhet}."""
      -> ("""This is called \Emph{multiversal equality}."""),
    // lect-w06-equals:110, printed "You misses write" (compendium-todo 6.1.32)
    """Du \Emph{slipper} skriva \code{derives CanEqual} om du gör:"""
      -> ("""You \Emph{do not need to} write \code{derives CanEqual} if you do:"""),
    // w06-patterns-exercise:250, Task 4, printed "the parallel color to a color" (färg = suit here)
    """Skapa en funktion \ifswedish\code{def parafärg(f: Färg): Färg}\else\code{def sameColourSuit(f: Suit): Suit}\fi{} i en editor, som med hjälp av ett match-uttryck returnerar parallellfärgen till en färg."""
      -> ("""In an editor, create a function \ifswedish\code{def parafärg(f: Färg): Färg}\else\code{def sameColourSuit(f: Suit): Suit}\fi{} that uses a match expression to return the suit of the same colour as a given suit."""),
    // w06-patterns-exercise:250, Task 4, printed "parallel color"
    """Parallellfärgen till \ifswedish\code{Hjärter}\else\code{Hearts}\fi{} är \ifswedish\code{Ruter}\else\code{Diamonds}\fi{} och vice versa, medan parallellfärgen till \ifswedish\code{Klöver}\else\code{Clubs}\fi{} är \ifswedish\code{Spader}\else\code{Spades}\fi{} och vice versa."""
      -> ("""The same-colour suit of \ifswedish\code{Hjärter}\else\code{Hearts}\fi{} is \ifswedish\code{Ruter}\else\code{Diamonds}\fi{} and vice versa, while the same-colour suit of \ifswedish\code{Klöver}\else\code{Clubs}\fi{} is \ifswedish\code{Spader}\else\code{Spades}\fi{} and vice versa."""),
    // w06-patterns-exercise:558, Task 8, printed "In Java3 uses the value null"
    """I Java\footnote{Scala har också \code{null} men det behövs bara vid samverkan med Java-kod.} används värdet \code{null} för att indikera att en referens saknar värde."""
      -> ("""In Java\footnote{Scala also has \code{null}, but it is only needed when interacting with Java code.} the value \code{null} is used to indicate that a reference has no value."""),
    // w06-patterns-exercise:747, Task 10, printed "with a large T"
    """I paketet \code{scala.util} finns typen \code{Try} med stort T som är som en slags samling som kan innehålla antingen ett ''lyckat'' eller ''misslyckat'' värde."""
      -> ("""The package \code{scala.util} has the type \code{Try}, with a capital T, which is a kind of collection that can contain either a ''successful'' or a ''failed'' value."""),
    // w06-patterns-exercise:954, Task 11; the Swedish names the predicate the previous item removes (w06-patterns-exercise:954), and the solution calls isEdible
    """Ändra i huvudprogrammet i enlighet med ovan ändringar så att \ifswedish\code{ärÄtvärd}\else\code{isWorthEating}\fi{} anropas som en metod på de skördade grönsaksobjekten när de ätvärda ska filtreras ut."""
      -> ("""Change the main program in line with the changes above, so that \ifswedish\code{ärÄtvärd}\else\code{isEdible}\fi{} is called as a method on the harvested vegetable objects when the edible ones are filtered out."""),
    // w06-patterns-exercise:1331, Task 17, printed "Before the abstract method"
    """Inför nedan abstrakta metod \code{===} i traiten \code{polynomial.Term} i uppgift \ref{task:polynomial} på sidan \pageref{task:polynomial} och överskugga den sedan i alla subklasser till Term."""
      -> ("""Introduce the abstract method \code{===} below in the trait \code{polynomial.Term} in task \ref{task:polynomial} on page \pageref{task:polynomial}, and then override it in all subclasses of Term."""),
    // w06-patterns-exercise:1352, Task 18 title and its solution, printed "Shadow equals"
    """Överskugga \code{equals} med innehållslikhet även för icke-finala klasser."""
      -> ("""Override \code{equals} with structural equality for non-final classes too."""),
    // w06-patterns-exercise:1386, Task 18, printed "If you override a other equals method"
    """Om du överskuggar en \textit{annan} equals än den standard-equals som finns i \code{AnyRef}, vill du förmodligen börja det logiska uttrycket med att anropa superklassens equals-metod:""" + "\n" + """ \code{super.equals(that) && } men du får fundera noga på vad likhet av underklasser egentligen ska innebära i ditt speciella fall."""
      -> ("""If you override an equals \textit{other} than the standard equals in \code{AnyRef}, you probably want to start the logical expression by calling the superclass's equals method:""" + "\n" + """ \code{super.equals(that) && }, but you have to think carefully about what equality of subclasses should really mean in your particular case."""),
    // w06-patterns-exercise:1069, Task 12, överskugga = override
    """Överskugga metoderna \code{equals} och \code{hashCode}."""
      -> ("""Override the methods \code{equals} and \code{hashCode}."""),
    // w06-patterns-exercise:126, Task 1 solution, printed "Gardens requirements"
    """Gardens krav måste uppfyllas för att det ska matcha som vanligt."""
      -> ("""The guard's condition must be satisfied for the branch to match as usual."""),
    // w06-patterns-exercise:342, Task 5 solution, printed "A sealed supertyp"
    """En förseglad supertyp innebär att programmeraren redan vid kompileringstid får en varning om ett fall inte täcks och i sånt fall vilket av undertyperna, liksom annan hjälp av kompilatorn."""
      -> ("""A sealed supertype means that the programmer gets a warning already at compile time if a case is not covered, and which of the subtypes it is, as well as other help from the compiler."""),
    // w06-patterns-exercise:620, Task 8 solution, printed "but is worthless"
    """blir en \code{Option} som håller \code{Int} men är utan något värde, kallas då \code{None}."""
      -> ("""becomes an \code{Option} that holds \code{Int} but has no value; this is called \code{None}."""),
    // w06-patterns-exercise:641, Task 8 solution, named ejMening while the code says notTheMeaning
    """appliceras på \code{ejMening} men eftersom inget värde existerar fortsätter denna vara \code{None}."""
      -> ("""is applied to \code{notTheMeaning}, but since no value exists, it remains \code{None}."""),
    // w06-patterns-exercise:652, Task 8 solution, was Swedish
    """Som i föregående rad men denna gång används \code{getOrElse} som om den \code{Option} som returneras saknar ett värde, alltså är av typen \code{None}, returnerar 0 istället."""
      -> ("""As in the previous line, but this time \code{getOrElse} is used, so that if the returned \code{Option} has no value, that is, is \code{None}, 0 is returned instead."""),
    // w06-patterns-exercise:653, Task 8 solution, was Swedish (the second sentence of the item above)
    """Eftersom \code{xs} har minst ett värde så är den \code{Option} som returneras inte \code{None} och ger samma värde som i föregående, 42."""
      -> ("""Since \code{xs} has at least one value, the returned \code{Option} is not \code{None}, and it gives the same value as before, 42."""),
    // w06-patterns-exercise:659, Task 8 solution, printed "returns a e empty vector a None"
    """Liksom föregående rad returnerar \code{headOption} på den tomma vektorn \code{e} en \code{None}. När  \code{get}-metoden försöker hämta ett värde från en \code{None} som saknar värde ger detta upphov till ett körtidsfel."""
      -> ("""Like the previous line, \code{headOption} on the empty vector \code{e} returns a \code{None}. When the \code{get} method tries to fetch a value from a \code{None}, which has no value, this causes a runtime error."""),
    // w06-patterns-exercise:665, Task 8 solution, printed "lift-the method"; the unit opens after \code{lift}
    """-metoden hämtar det eventuella värdet på plats 0  i \code{xs} och returnerar den i en \code{Option} som blir \code{Some(42)}."""
      -> (""" method fetches the value, if any, at index 0 in \code{xs} and returns it in an \code{Option}, which becomes \code{Some(42)}."""),
    // w06-patterns-exercise:666, Task 8 solution, printed "lift-the method"
    """-metoden försöker hämta elementet på plats 1000 i \code{xs}, eftersom detta inte existerar returneras \code{None}."""
      -> (""" method tries to fetch the element at index 1000 in \code{xs}; since it does not exist, \code{None} is returned."""),
    // w06-patterns-exercise:668, Task 8 solution, printed "find-the method is called" (two identical units)
    """-metoden anropas på \code{xs}-vektorn."""
      -> (""" method is called on the vector \code{xs}."""),
    // w06-patterns-exercise:670, Task 8 solution, printed "findThe method is called"
    """-metoden anropas på \code{e}-vektorn och skriver ut \textit{HITTAT!} om ett element under 42 hittas."""
      -> (""" method is called on the vector \code{e} and prints \textit{FOUND!} if an element below 42 is found."""),
    // w06-patterns-exercise:673, Task 8 solution, printed "uses a getOrElse-expression or similar so the program will not crash either"
    """har inte samma problem som dessa, används ett \code{getOrElse}-uttryck eller dylikt så kraschar inte heller programmet."""
      -> ("""does not have the same problem as these: if a \code{getOrElse} expression or similar is used, the program does not crash either."""),
    // w06-patterns-exercise:718, Task 9 solution, was Swedish; the task throws "error error error"
    """En typ av \code{Exception}, \code{IllegalArgumentException}, kastas med felmeddelandet \textit{fel fel fel}."""
      -> ("""A kind of \code{Exception}, \code{IllegalArgumentException}, is thrown with the error message \textit{error error error}."""),
    // w06-patterns-exercise:723, Task 9 solution, printed "OutOfMemoryErrorif the program"
    """, om programmet får slut på minne."""
      -> (""", if the program runs out of memory."""),
    // w06-patterns-exercise:812, Task 10 solution, printed "instead of trying to catch the exception"
    """Metoden \code{getOrElse} anropas på den \code{Failure} som finns i \code{badOpt}. Eftersom detta är en \code{Exception} utförs \code{orElse}-biten istället för att undantaget försöker hämtas."""
      -> ("""The method \code{getOrElse} is called on the \code{Failure} in \code{badOpt}. Since this is an \code{Exception}, the \code{orElse} part runs instead of an attempt to fetch the value."""),
    // w06-patterns-exercise:822, Task 10 solution, printed "and therefore the return type is."
    """Detta innebär att den även är en subtyp av \code{String} vilket implicerar att \code{String} inkluderar både strängar och \code{Nothing} och därav blir returtypen."""
      -> ("""This means that it is also a subtype of \code{String}, which implies that \code{String} includes both strings and \code{Nothing}, and so \code{String} becomes the return type."""),
    // w06-patterns-exercise:1040, Task 11 solution, printed "rather depend on the availability of vegetables, then the polyvariant alternative"
    """Fördelarna med \code{match}-versionen, och mönstermatchning i sig, är att det är väldigt lätt att göra ändringar på hur matchningen sker. Detta innebär att det skulle vara väldigt lätt att ändra definitionen för ätbarheten. Skulle dock dessa inte ändras ofta utan snarare grönsaksutbudet så kan det polyformistiska alternativet vara att föredra. Detta eftersom det skulle implementeras och ändras lättare än mönstermatchningen vid byte av grönsaker."""
      -> ("""The advantage of the \code{match} version, and of pattern matching in itself, is that it is very easy to change how the matching is done. This means that it would be very easy to change the definition of edibility. If, however, that rarely changes, but the range of vegetables does, the polymorphic alternative may be preferable, since it would be easier to implement and change than the pattern matching when vegetables are swapped."""),
    // w06-patterns-exercise:1119, Task 12 solution; the Swedish has a bare ärÄtbar outside \ifswedish (w06-patterns-exercise:1119), so the English lost the name
    """En klass \ifswedish\code{Gurka}\else\code{Cucumber}\fi{} skapas med parametrarna \ifswedish\code{vikt}\else\code{weight}\fi{} av typen \code{Int} och ärÄtbar av typen \code{Boolean}."""
      -> ("""A class \ifswedish\code{Gurka}\else\code{Cucumber}\fi{} is created with the parameters \ifswedish\code{vikt}\else\code{weight}\fi{} of type \code{Int} and \code{isEdible} of type \code{Boolean}."""),
    // w06-patterns-exercise:1123, Task 12 solution, printed "==The equals-method"; the source already prints \code{==} before the unit, so the value starts at (\code{equals})
    """(\code{equals})-metoden jämför g1 med g2 och returnerar \code{true}."""
      -> ("""(\code{equals}) method compares g1 with g2 and returns \code{true}."""),
    // w06-patterns-exercise:1124, Task 12 solution, printed "==The equals-method"; the source already prints \code{==} before the unit, so the value starts at (\code{equals})
    """(\code{equals})-metoden jämför g1 med g3 och returnerar \code{false}."""
      -> ("""(\code{equals}) method compares g1 with g3 and returns \code{false}."""),
    // w06-patterns-exercise:1167, Task 12 solution, printed "g1 == g3 false gave structural equality despite content similarity"
    """I deluppgift a gav \code{g1 == g3 false} trots innehållslikhet."""
      -> ("""In subtask a, \code{g1 == g3} gave \code{false} despite equal content."""),
    // w06-patterns-exercise:1211, Task 17 solution, printed "(e.g., gives Const(1) * x the term x)"
    """Metoden \code{*} multiplicerar termer (t.ex. ger \code{Const(1) * x} termen \code{x}) och upphöjningsmetoden ger en ny term med uppdaterad exponent."""
      -> ("""The method \code{*} multiplies terms (e.g. \code{Const(1) * x} gives the term \code{x}), and the power method gives a new term with an updated exponent."""),
    // w06-patterns-exercise:1252, Task 15 title
    """Fånga undantag med \code{catch} i Java och Scala."""
      -> ("""Catch exceptions with \code{catch} in Java and Scala."""),
    // w06-patterns-exercise:1263, Task 15 solution, was Swedish; the unit embeds the Code block, written out in English
    """I Scala är \code{try}-\code{catch} ett \textbf{uttryck} som ger ett värde, så \code{input} och \code{output} kan bindas med \code{val} direkt från resultatet i stället för att (som i Java) först deklarera oinitialiserade variabler:""" + "\n" + """\begin{Code}""" + "\n" + """@main def TryCatch(args: String*): Unit =""" + "\n" + """  val (input, output) =""" + "\n" + """    if args(0) == "safe" then""" + "\n" + """      try""" + "\n" + """        val in = args(1).toInt""" + "\n" + """        println("Skyddad division!")""" + "\n" + """        (in, 42 / in)""" + "\n" + """      catch""" + "\n" + """        case e: Exception =>""" + "\n" + """          println("Undantag fångat: " + e)""" + "\n" + """          println("Dividerar ändå med säker default!")""" + "\n" + """          (1, 42 / 1)""" + "\n" + """    else""" + "\n" + """      val in = args(0).toInt""" + "\n" + """      println("Oskyddad division!")""" + "\n" + """      (in, 42 / in)""" + "\n" + """  println(s"42 / $input == $output")""" + "\n" + """\end{Code}""" + "\n" + """Programmet beter sig precis som Java-versionen."""
      -> ("""In Scala, \code{try}-\code{catch} is an \textbf{expression} that gives a value, so \code{input} and \code{output} can be bound with \code{val} directly from the result, instead of (as in Java) first declaring uninitialized variables:""" + "\n" + """\begin{Code}""" + "\n" + """@main def TryCatch(args: String*): Unit =""" + "\n" + """  val (input, output) =""" + "\n" + """    if args(0) == "safe" then""" + "\n" + """      try""" + "\n" + """        val in = args(1).toInt""" + "\n" + """        println("Protected division!")""" + "\n" + """        (in, 42 / in)""" + "\n" + """      catch""" + "\n" + """        case e: Exception =>""" + "\n" + """          println("Exception caught: " + e)""" + "\n" + """          println("Dividing anyway with a safe default!")""" + "\n" + """          (1, 42 / 1)""" + "\n" + """    else""" + "\n" + """      val in = args(0).toInt""" + "\n" + """      println("Unprotected division!")""" + "\n" + """      (in, 42 / in)""" + "\n" + """  println(s"42 / $input == $output")""" + "\n" + """\end{Code}""" + "\n" + """The program behaves exactly like the Java version."""),
    // w06-patterns-exercise:1283, Task 15 solution, printed "Scalas try-"
    """De viktigaste skillnaderna: Scalas \code{try}-\code{catch} returnerar ett värde (här en tupel), \code{catch} använder mönstermatchning (\code{case e: Exception =>}), och Scala kräver varken att undantag fångas eller deklareras."""
      -> ("""The main differences: Scala's \code{try}-\code{catch} returns a value (here a tuple), \code{catch} uses pattern matching (\code{case e: Exception =>}), and Scala requires neither that exceptions are caught nor that they are declared."""),
    // w06-patterns-exercise:1256, Task 15, printed "Scalas try-catch"
    """Gör motsvarande program i Scala som visas i uppgift \ref{task:javatry}, men utnyttja att Scalas \code{try}-\code{catch} är ett uttryck."""
      -> ("""Write the corresponding program in Scala to the one shown in task \ref{task:javatry}, but make use of the fact that Scala's \code{try}-\code{catch} is an expression."""),
    // w06-patterns-exercise:1527, Task 22 solution, printed "value and path" (värd = host)
    """Här plockas värd och sökväg ut ur en http-adress:"""
      -> ("""Here the host and the path are extracted from an http address:"""),
    // w06-patterns-exercise:1562, Task 21, printed "as if sitting at a table" (liggande stol = long division)
    """Ledtråd.} Polynomdivision är en öppen och klurig uppgift: gör som vid liggande stol --- dividera upprepat den ledande termen i resten med den ledande termen i nämnaren, multiplicera och subtrahera tills restens grad är mindre än nämnarens."""
      -> ("""Hint.} Polynomial division is an open and tricky task: do it as in long division -- repeatedly divide the leading term of the remainder by the leading term of the divisor, multiply and subtract until the degree of the remainder is less than that of the divisor."""),
    // w06-patterns-lab:65, printed "Required Requirements"
    """Obligatoriska krav"""
      -> ("""Mandatory requirements"""),
    // w06-patterns-lab:73, printed "It will score points to dig tunnels."
    """Det ska ge poäng att gräva tunnlar."""
      -> ("""Digging tunnels should give points."""),
    // w06-patterns-lab:99, printed "It will be much faster to get started compared to digging in the ground"
    """Det ska gå fortare att gå i gångar jämfört med att gräva i jord."""
      -> ("""Moving through existing tunnels should be faster than digging through soil."""),
    // w06-patterns-lab:108, printed "describe them in your submission" (redovisning = the lab presentation)
    """Studera någon annans spel och ge din kamrat minst ett tips om hur kodens läsbarhet kan förbättras. Skriv ner dina tips och beskriv dem vid redovisningen."""
      -> ("""Study someone else's game and give your classmate at least one tip on how the readability of the code could be improved. Write down your tips and describe them when you present your lab."""),
    // w06-patterns-lab:118, printed "Run compilation with --watch under change tracking"
    """Många små steg.} Kör kompilering under ändringsbevakning med \code{--watch} i ett eget terminalfönster, så att du vid varje ändring kan rätta ev. kompileringsfel."""
      -> ("""Many small steps.} Run the compiler in watch mode with \code{--watch} in a terminal window of its own, so that you can fix any compile errors after each change."""),
    // w06-patterns-lab:120, printed "Before good names."
    """Inför bra namn}. Din kod blir lättare att läsa och ändra i om du hittar på bra namn på medlemmar och lägger dem på lämpligt ställe."""
      -> ("""Introduce good names}. Your code becomes easier to read and change if you come up with good names for members and put them in suitable places."""),
    // w06-patterns-lab:163, printed "with your mentor"
    """Diskutera gärna med handledare om du är osäker på hur de koddelar du utvecklat i föregående veckas övning \ref{exe:classes:labprep}, klasserna \code{Pos}, \code{KeyControl}, \code{Mole} och \code{BlockWindow}, är tänkta att samverka."""
      -> ("""Feel free to discuss with a teaching assistant if you are unsure how the code parts you developed in last week's exercise \ref{exe:classes:labprep}, the classes \code{Pos}, \code{KeyControl}, \code{Mole} and \code{BlockWindow}, are meant to work together."""),
    // w06-patterns-lab:183, printed "If no events are to be handled, return Undefined."
    """Om ingen händelse finns att behandla returneras \code{Undefined}. Använd en loop som betar av alla händelser tills \code{Undefined} påträffas, enligt nedan:"""
      -> ("""If there is no event to handle, \code{Undefined} is returned. Use a loop that works through all events until \code{Undefined} is encountered, as below:"""),
    // w06-patterns-lab:201, printed "Flame-free graphics."
    """Flimmerfri grafik.} För att minska mängden flimmer  är det bäst att i varje iteration i spel-loopen (1) bara rita om det som ändrats för att minimera tiden som spenderas på att rita, och (2) vid ändringar rita nya delar före att gamla delar raderas."""
      -> ("""Flicker-free graphics.} To reduce flicker, it is best in each iteration of the game loop to (1) redraw only what has changed, to minimize the time spent drawing, and (2) when something changes, draw new parts before erasing old ones."""),
    // w06-patterns-lab:155 code comment, printed "fills" (sudda = erase)
    """flyttar, ritar, suddar, etc."""
      -> ("""moves, draws, erases, etc."""),

    // ── lect-w06-assignments:12-16, the week's exercise overview slide (Hans 2026-12-17) ──
    // Printed "Upg. 1–7", "Exercises 8-10", "Furth. 11", "Deep Dive 12": four renderings of two
    // Swedish abbreviations. Uppg. = task, Fördjupn. = the study guide's "Advanced tasks" level.
    """Uppg. 1--7: Matchning, \code{Option}"""
      -> ("""Tasks 1--7: Matching, \code{Option}"""),
    """Uppg. 8--10: Undantag, \code{Try}"""
      -> ("""Tasks 8--10: Exceptions, \code{Try}"""),
    """Fördjupn. 11: Matchning eller dynamisk bindning?"""
      -> ("""Advanced task 11: Matching or dynamic binding?"""),
    """Fördjupn. 12: avgöra likhet med matchning, \code{equals} utan arv"""
      -> ("""Advanced task 12: deciding equality with matching, \code{equals} without inheritance"""),
    """Fördjupn. 13--23: diverse fördjupningsuppgifter om matchning, undantag, hash-koder, likhet vid arvshierarki"""
      -> ("""Advanced tasks 13--23: various advanced tasks on matching, exceptions, hash codes, equality in inheritance hierarchies"""),

    // ── handledare / amanuens = "teaching assistant" (BR on #993, 2026-12-19) ───────────────────────
    // The English edition rendered handledare as mentor, instructor, supervisor, lab assistant,
    // lab instructor, tutor, advisor and handler. Keys from the pipeline's own splitter; values are the
    // English the build printed, with only the rendering changed unless the comment says "also".
    // w03-functions-lab:24, printed "instructor"
    """Under redovisningen av laborationen ska du redogöra för vilka programmeringskoncept du tränat på under utvecklingen av ditt textspel. Du ska också för handledaren beskriva hur du har förbättrat din kod genom den återkoppling du fått från någon som spelat ditt spel och läst koden."""
      -> ("""In the report of the lab, you should explain which programming concepts you have practiced during the development of your text game. You should also describe to the teaching assistant how you have improved your code through feedback received from someone who has played your game and read the code."""),
    // w08-matrices-lab-dod:74, printed "lab instructor"
    """Om du kör fast, fråga labbhandledaren om hjälp."""
      -> ("""If you get stuck, ask the lab teaching assistant for help."""),
    // w09-setmap-lab:256, printed "mentor"
    """Para ihop dig med en annan student och planera hur ni tillsammans kan med hjälp av \url{https://lunduniversity.github.io/pgk/muntabot/} kan träna inför det muntliga provet där ni ömsesidigt agerar ''låtsasexaminator''. Gör en plan för när ni ska testa varandra på vilka veckor. Visa er plan för handledare och diskutera vad det innebär att vara en bra ''låtsasexaminator''."""
      -> ("""Pair up with another student and plan how you can together, using \url{https://lunduniversity.github.io/pgk/muntabot/}, practice for the oral exam where you will take turns acting as 'mock examiner'. Make a schedule for when you will test each other in which weeks. Show your plan to the teaching assistant and discuss what it means to be a good 'mock examiner'."""),
    // w11-context-exercise:869, printed "mentor"
    """Diskutera med handledare eller kursare skillnader och likheter mellan gränssnitt och typklasser, med ledning av denna och föregående uppgifter."""
      -> ("""Discuss the differences and similarities between interfaces and type classes with your teaching assistant or fellow students, guided by this and previous assignments."""),
    // kojo:10, printed "mentors"
    """Kojo används i LTH:s Science Center Vattenhallen för utbildning av grundskolelärare i programmering och vid skolbesök och annan besöksverksamhet, i vilken lärare och studenter vid LTH arbetar som handledare."""
      -> ("""Kojo is used in LTH's Science Center Vattenhallen for training primary school teachers in programming and during school visits and other outreach activities, where teachers and students from LTH work as teaching assistants."""),
    // oral-test:1, printed "tutor"; also "the last week of December in the previous semester"
    """På schemalagd tid senast sista läsveckan i december ska du avlägga ett obligatoriskt muntligt prov för handledare eller kursansvarig. Du måste vara godkänt på alla laborationer för att få göra det muntliga provet. Syftet med provet är att kontrollera att du har godkänd förståelse för de begrepp som ingår i kursen. Du rekommenderas att förbereda dig noga inför provet, t.ex. genom att gå igenom grundläggande begrepp för varje kursmodul och repetera grundövningar och laborationer."""
      -> ("""At a scheduled time no later than the last study week in December, you will take a mandatory oral exam for a teaching assistant or the course coordinator. You must have passed all laboratory sessions to be allowed to take the oral exam. The purpose of the exam is to ensure that you have a good understanding of the concepts included in the course. It is recommended that you prepare thoroughly for the exam, for example, by reviewing fundamental concepts for each course module and practicing basic exercises and laboratory work."""),
    // oral-test:3, printed "instructor"
    """Provet sker som ett stickprov ur kursens innehåll. Handledare (eller kursansvarig) börjar med att ge dig några slumpvis valda frågor där du ombeds förklara några av de begrepp som ingår i kursen. Du får även uppdrag att skriva kod som liknar kursens övningar och förklara hur koden fungerar. Vid osäkerheter eller kunskapsluckor kan handledare/kursansvarig ställa utvalda följdfrågor för att identifiera områden som kräver att du tränar mer."""
      -> ("""The exam is a sampling from the course content. The teaching assistant (or the course coordinator) starts by giving you some randomly selected questions where you are asked to explain some of the concepts included in the course. You will also be given assignments to write code similar to the exercises in the course and explain how the code works. In case of uncertainties or knowledge gaps, the teaching assistant/course coordinator may pose selected follow-up questions to identify areas that require more practice."""),
    // progress-forms:12, printed "mentor"; also "Submit which exercises" (Kryssa för = tick)
    """Kryssa för nedan vilka övningar du har gjort, så blir det lättare för din handledare att anpassa dialogen till de kunskaper du förvärvat hittills."""
      -> ("""Tick below which exercises you have done, so that it is easier for your teaching assistant to adapt the dialogue to the knowledge you have acquired so far."""),
    // progress-forms:44, printed "supervisor"
    """För att bli godkänd på laborationsuppgifterna och projektuppgiften måste du lösa deluppgifterna och diskutera dina lösningar med en handledare. Denna diskussion är din möjlighet att få feedback på dina lösningar. Ta vara på den!""" + "\n" + """Se till att handledaren noterar nedan när du har blivit godkänd på respektive obligatoriska moment. Spara detta blad tills du fått slutbetyg i kursen."""
      -> ("""To be approved on the laboratory tasks and project task, you must solve the subtasks and discuss your solutions with a teaching assistant. This discussion is your opportunity to get feedback on your solutions. Take advantage of it!""" + "\n" + """Make sure the teaching assistant notes down below when you have been approved on each respective mandatory milestone. Save this sheet until you have received your final grade in the course."""),
    // team-lab-prep-items:16, printed "mentor"
    """Vid första redovisningen ska du redogöra för handledaren hur ni delat upp koden och vem som är huvudansvarig för vad och vad ditt ansvar omfattar, samt hur ni jobbar praktiskt med att synkronisera er utveckling."""
      -> ("""At the first submission, you should explain to the teaching assistant how you have divided the code and who is responsible for what, and what your responsibilities entail, as well as how you practically synchronize your development."""),
    // lect-w02-codestruct:73, printed "instructor"
    """Diskutera med handledare vad du tycker är knepigt och be om pluggråd"""
      -> ("""Discuss with your teaching assistant what you find tricky and ask for study tips"""),
    // lect-w02-how-to-study:18, printed "lab instructor's"
    """Glöm inte} att du ska få labbhandledarens \Alert{underskrift} i protokollet i början av kompendiet när du är \Emph{närvarande} (godkänd eller kompletteras)."""
      -> ("""Don't forget} to get the lab teaching assistant's \Alert{signature} in the protocol at the beginning of the compendium when you are \Emph{current} (approved or completed)."""),
    // lect-w10-assignments:136, printed "mentor"
    """Prata med handledare: slå ihop två små grupper till en med max 6 st."""
      -> ("""Talk to your teaching assistant: combine two small groups into one with a maximum of 6 people."""),
    // lect-w10-assignments:157, printed "mentor"
    """Jobba vidare med \code{snake} och få hjälp av handledare om du kör fast."""
      -> ("""Work further with \code{snake} and get help from your teaching assistant if you run into trouble."""),
    // lect-w11-context:986, printed "tutor"
    """Prata med handledare om din pluggplan."""
      -> ("""Discuss your study plan with your teaching assistant."""),
    // w01-intro-lab-dod:51, printed "instructor"
    """Kom ihåg att laborationen är ett inlärningsmoment. Ta hjälp av materialet och labbledaren, och anteckna gärna frågor som du vill diskutera med handledaren under din redovisning."""
      -> ("""Remember that the lab is a learning moment. Use the material and the lab assistant, and feel free to note down questions you want to discuss with the teaching assistant during your submission."""),
    // w01-intro-lab:432, printed "instructor"
    """Gör automatisk formatering av koden med hjälp av lämpligt kortkommando. Notera skillnaderna. Vilka autoformateringar gör programmet lättare att läsa? Vilka manuella formateringar tycker du bör göras för att öka läsbarheten? Ge funktionen \code{gurka} ett bättre namn.  Diskutera läsbarheten med en handledare."""
      -> ("""Perform automatic code formatting using appropriate shortcuts. Note the differences. What autoformatting features make the program easier to read? What manual formatting changes do you think should be made to improve readability? Give function \code{gurka} a better name. Discuss readability with a teaching assistant."""),
    // w01-intro-lab:506, printed "mentor"
    """Diskutera gärna svaret med en handledare."""
      -> ("""Discuss your answer with a teaching assistant."""),
    // w01-intro-lab:541, printed "mentor"
    """Om du vill jobba med att hjälpa skolbarn att lära sig programmera med Kojo, kontakta \url{https://www.vattenhallen.lu.se/} och anmäl ditt intresse att vara handledare."""
      -> ("""If you want to work on helping schoolchildren learn programming with Kojo, contact \url{https://www.vattenhallen.lu.se/} and express your interest in being a teaching assistant."""),
    // w02-programs-lab-dod:171, printed "instructor"
    """Nedanstående uppgifter krävs inte för att bli godkänd på laborationen, utan finns för dig som vill ha en extra utmaning. Kika gärna på dem och se om någon verkar intressant! I annat fall är du klar med laborationen och kan redovisa den för handledaren."""
      -> ("""The following exercises are not required to pass the lab, but are provided for those who want an extra challenge. Please feel free to take a look at them and see if any seem interesting! Otherwise, you are done with the lab and can present it to the teaching assistant."""),
    // w03-functions-exercise:209, printed "instructor"
    """I ett tredje fönster har jag en terminal med kompilering i \textit{watch mode}, se appendix \ref{appendix:build-scala-cli-watch-mode}. Fråga en handledare om hur du kan arbeta effektivt med stegvisa experimentering i REPL för att bygga upp ett allt större program i små steg."""
      -> ("""In a third window, I have a terminal with compilation in \textit{watch mode}, see appendix \ref{appendix:build-scala-cli-watch-mode}. Ask a teaching assistant about how you can work effectively with step-by-step experimentation in REPL to build up a larger program in small steps."""),
    // w03-functions-exercise:395, printed "mentor"
    """Diskutera med handledare hur du kan ha nytta av en stack trace när du felsöker."""
      -> ("""Discuss with your teaching assistant how you can benefit from a stack trace when debugging."""),
    // w07-sequences-lab:154, printed "mentor"
    """Diskutera med handledare vid redovisningen vilka fördelarna med att använda specifika uppräknade värden med \code{enum} i stället för allmänna heltal och strängar."""
      -> ("""Discuss with your teaching assistant during the presentation the advantages of using specific enumerated values with \code{enum} instead of general integers and strings."""),
    // w07-sequences-lab:156, printed "mentor"
    """Diskutera med handledare vid redovisningen fördelar och nackdelar med att använda \code{lazy val} i stället för \code{val} eller \code{def} i en oföränderlig klass."""
      -> ("""Discuss with your teaching assistant during the presentation the advantages and disadvantages of using \code{lazy val} instead of \code{val} or \code{def} in an immutable class."""),
    // w09-setmap-lab-dod:159, printed "mentor"
    """När alla stegen är gjorda på hemsidan ska det vara fritt fram att börja använda git och arbeta mot GitHub utan att behöva uppge användarnamn och lösenord. Var inte rädd att fråga din handledare om du fastnar vid något av stegen."""
      -> ("""When all the steps on the website are completed, it should be free to start using git and working against GitHub without having to provide usernames and passwords. Don't hesitate to ask your teaching assistant if you get stuck at any of the steps."""),
    // course-instructions:28, printed "mentor"
    """Ni ska upprätta ett samarbetskontrakt redan under första veckan och visa för en handledare. Alla gruppmedlemmarna ska skriva under kontraktet. Handledaren ska också skriva under som bekräftelse på att ni visat kontraktet."""
      -> ("""You should establish a cooperation agreement during the first week and show it to a teaching assistant. All group members should sign the contract. The teaching assistant should also sign as confirmation that you have shown the agreement."""),
    // course-instructions:107, printed "handler"
    """Under varje läsperiodsvecka finns ett flertal resurstider i schemat. Det finns minst en tid som passar din schemagrupp, men du får gärna gå på andra och/eller flera tider i mån av plats. Resurstiderna är schemalagda i datorsal med Linuxdatorer och i varje sal finns en handledare som är redo att svara på dina frågor."""
      -> ("""During each reading period week, there are several help sessions in the schedule. There is at least one time that fits your schedule group, but you may attend other and/or multiple times as space allows. The help sessions are scheduled in computer rooms with Linux computers, and a teaching assistant is present in each room ready to answer your questions."""),
    // course-instructions:112, printed "advisor"
    """Syfte}. Resurstiderna är primärt till för att hjälpa dig vidare om du kör fast med övningarna eller laborationsförberedelserna, men du får fråga om vad som helst som rör kursen i den mån handledaren kan svara och hinner med."""
      -> ("""Purpose}. The help sessions are primarily intended to help you if you get stuck with the exercises or lab preparations, but you may ask about anything related to the course as long as the teaching assistant can answer and has time."""),
    // course-instructions:119, printed "instructor"; also "on a make-up day" (resurstid)
    """Men om du varit sjuk eller ej blivit godkänd på någon enstaka laboration kan du, om handledaren så hinner, be att få redovisa din restlaboration på en resurstid."""
      -> ("""But if you have been sick or not passed any single lab, you can, if the teaching assistant has time, ask to present your remaining lab at a help session."""),
    // course-instructions:121, printed "instructor"
    """Håll detta uppdaterat allteftersom du genomför övningarna och visa protokollet när du frågar om hjälp av handledare."""
      -> ("""Keep this updated as you perform the exercises and show the log when asking for help from the teaching assistant."""),
    // course-instructions:121, printed "instructor"
    """Då blir det lättare för handledaren att se vilka kunskaper du förvärvat hittills och anpassa dialogen därefter."""
      -> ("""It becomes easier for the teaching assistant to see what skills you have acquired so far and adapt the dialogue thereafter."""),
    // course-instructions:139, printed "handler's"; also "for the handler's request" (på begäran = on request)
    """Under redovisningen ska du för handledare på begäran ingående förklara din individuella lösning och de begrepp som ingår i lärandemålen."""
      -> ("""During the presentation, you must, at the teaching assistant's request, explain in detail your individual solution and the concepts that are part of the learning objectives."""),
    // course-instructions:142, printed "mentor"
    """Du ska därför stänga av tillägget Copilot i VS Code \footnote{\url{https://stackoverflow.com/questions/75377406}} -- fråga gärna en handledare om hjälp om hur detta går till."""
      -> ("""You should therefore turn off the Copilot extension in VS Code \footnote{\url{https://stackoverflow.com/questions/75377406}} -- feel free to ask a teaching assistant for help with how this is done."""),
    // course-instructions:147, printed "mentor"
    """Ta hjälp av en kamrat eller en handledare under resurstiderna om det dyker upp några frågor under ditt förberedelsearbete."""
      -> ("""Seek help from a peer or teaching assistant during the help sessions if you encounter any questions during your preparation work."""),
    // course-instructions:158, printed "mentor"
    """Om du behöver hjälp att komma ikapp efter sjukdom, kom till en eller flera resurstider och prata med en handledare."""
      -> ("""If you need help to keep up after illness, come to one or more help sessions and talk with a teaching assistant."""),
    // course-instructions:160, printed "lab instructor"
    """Denna symbol indikerar att du ska skriva ner och spara ett resultat som du behöver senare, och/eller som du ska visa upp för labbhandledaren vid en efterföljande kontrollpunkt eller vid den avslutande redovisningen."""
      -> ("""This symbol indicates that you should write down and save a result that you will need later, and/or that you should show to the lab teaching assistant at a subsequent checkpoint or during the final presentation."""),
    // course-instructions:162, printed "supervisor"
    """Detta innebär att du nått en kontrollpunkt där du ska diskutera dina resultat med en handledare."""
      -> ("""This means that you have reached a checkpoint where you should discuss your results with a teaching assistant."""),
    // course-instructions:162, printed "supervisor"
    """Om det är lång väntan innan  handledaren kan komma så är det ok att ändå gå vidare, men glöm inte att senare diskutera med handledaren så att ni gemensamt säkerställer att du förstått alla delresultat."""
      -> ("""If there is a long wait before the teaching assistant can come, it's okay to proceed for now, but don't forget to later discuss with the teaching assistant so that you and they collectively ensure you have understood all the partial results."""),
    // course-instructions:162, printed "mentor"
    """Dialogen med din handledare är en viktig chans till återkoppling på din kod -- ta vara på den!"""
      -> ("""The dialogue with your teaching assistant is an important chance for feedback on your code -- seize it!"""),
    // course-instructions:172, printed "supervisor"
    """Du kan också i samråd med en handledare definiera en egen projektuppgift, men innan du börjar på en egendefinierad projektuppgift ska en skriftlig beskrivning av uppgiften godkännas av handledare i god tid innan redovisningstillfället."""
      -> ("""You can also, in consultation with a teaching assistant, define your own project task, but before you start on a self-defined project task, a written description of the task should be approved by the teaching assistant well in advance of the submission deadline."""),
    // course-instructions:175, printed "advisor"
    """Anvisningarna 1 och 2 för laborationer (se avsnitt \ref{section:labs}) gäller också för projektuppgiften: den är \textbf{obligatorisk} och arbetet ska ske \textbf{individuellt}.""" + "\n" + """Du får diskutera din projektuppgift på ett övergripande plan med andra och du kan be om hjälp av handledare på resurstid med enskilda detaljer om du kör fast, men lösningen ska vara \emph{din} och du ska ha skrivit hela programmet själv."""
      -> ("""Instructions 1 and 2 for labs (see section \ref{section:labs}) also apply to the project assignment: it is \textbf{obligatory} and the work should be done \textbf{individually}.""" + "\n" + """You may discuss your project assignment on a general level with others, and you can ask for help from a teaching assistant at a help session with individual details if you are stuck, but the solution should be \emph{your own} and you should have written the entire program yourself."""),
    // course-instructions:180, printed "mentor"
    """Det är viktigt att du tänker igenom omfattningen noga, i förhållande till ditt val av projektuppgift, gärna utifrån din självinsikt om vad du behöver träna på. Diskutera gärna med en handledare hur du använder projektuppgiften på bästa sätt för ditt lärande."""
      -> ("""Discuss how you can best utilize the project assignment for your learning with a teaching assistant."""),
    // course-instructions:186, printed "mentor"; also "Reduction" (redovisning = presentation)
    """Redovisning}.""" + "\n" + """Vid redovisningen använder du tiden med handledaren till att gå igenom din lösning, redogöra för hur din kod fungerar samt diskutera för- och nackdelar med ditt angreppssätt."""
      -> ("""Presentation}.""" + "\n" + """At the presentation, use the time with the teaching assistant to go through your solution, explain how your code works, and discuss the pros and cons of your approach."""),
    // lect-w01-about:513, printed "instructors"
    """Laborationer}: \Alert{obligatoriska}, sätta samman teorins delar i ett större program; lösningar redovisas för handledare; gk på alla för att få munta."""
      -> ("""Laboratory Sessions}: \Alert{mandatory}, combining the parts of the theory into a larger program; solutions are presented to teaching assistants; gk (grade) on all to pass."""),
    // lect-w01-about:515, printed "instructor"
    """Resurstider}: få hjälp med övningar och laborationsförberedelser av handledare, fråga vad du vill."""
      -> ("""Help Sessions}: get help with exercises and lab preparations from a teaching assistant, ask what you want."""),
    // lect-w01-about:522, printed "supervisor"
    """Individuell projektuppgift}: \Alert{obligatorisk}, du visar att du kan skapa ett större program självständigt; redovisas för handledare."""
      -> ("""Individual project assignment}: \Alert{mandatory}, you demonstrate your ability to create a larger program independently; report to the teaching assistant."""),
    // lect-w01-about:739, printed "instructors"
    """Kom till \Emph{resurstiderna} och få hjälp och tips av handledare och kurskamrater på \Alert{onsdag--torsdag}."""
      -> ("""Come to the \Emph{help sessions} and get help and tips from teaching assistants and coursemates at \Alert{Wednesday--Thursday}."""),
    // lect-w01-about:756, printed "instructor"
    """Lärare (föreläsare, handledare) och kursmaterialet är bästa källan."""
      -> ("""The teacher (lecturer, teaching assistant) and the course materials are the best source."""),
    // lect-w01-about:767, printed "instructor"
    """Dina labbförberedelser kontrolleras av handledare under labben."""
      -> ("""Your lab preparations are checked by the teaching assistant during the lab."""),
    // lect-w01-about:774, printed "supervisor"
    """Håll ditt \Emph{framstegsprotokoll} uppdaterat på \Alert{papper} med handledarunsderskrifter."""
      -> ("""Keep your \Emph{progress log} updated on \Alert{paper} with teaching assistant signatures."""),
    // lect-w01-intro:377, printed "instructor"; also "about tutorial"
    """Fråga handledare på resurstid."""
      -> ("""Ask a teaching assistant at a help session."""),
    // lect-w11-project-assignment:74, printed "instructor", "mentor", "mentors"
    """Diskutera med en handledare och dokumentera egna uppgiften och dess omfattning och relation till lärandemålen i kursen så att andra handledare och kursansvarig kan förstå varför projektet passar i kursen."""
      -> ("""Discuss your task with a teaching assistant and document the task, its scope, and its relationship to the learning objectives of the course so that other teaching assistants and the course coordinator can understand why the project fits in the course."""),
    // lect-w11-project-assignment:75, printed "supervisor"
    """Du måste få OK från en handledare innan du startar egendefinierat projekt."""
      -> ("""You must get an OK from a teaching assistant before you start self-defined project."""),
    // lect-w11-project-assignment:159, printed "supervisor"
    """Det muntliga provet tar mellan 10 och 30 min beroende på hur många frågor handledare behöver ställa för att kunna kan avgöra om du har tillräcklig förståelse. Vid osäkerheter tar kursansvarig över."""
      -> ("""The oral exam takes between 10 and 30 minutes depending on how many questions the teaching assistant needs to ask to be able to determine if you have sufficient understanding. In case of uncertainty, the course coordinator takes over."""),
    // lect-w11-project-assignment:160, printed "instructor"
    """Enda tillåtna hjälpmedel: snabbref, och på anmodan av handledare även REPL. Medtag papper och penna!"""
      -> ("""Allowed aids: cheat sheet, and upon request from the teaching assistant also REPL. Bring paper and pen!"""),

    // ── resurstid = "help session(s)", kursansvarig = "course coordinator" (BR on #1102, 2026-12-20) ──
    // Most resurstid units are fixed by the "resource time" term rule in Main.scala (enChrome); these
    // are the units the model rendered some other way, or where the rule's output reads badly.
    // w10-inheritance-lab:70 (table caption), printed "course responsible"
    """Om du har särskilda skäl kan du efter godkännande från kursansvarig göra labben enskilt."""
      -> ("""If you have special reasons, you can do the lab individually after approval from the course coordinator."""),
    // oral-test:5, printed "course responsible"
    """Om det visar sig oklart huruvida du uppnått godkänd förståelse kan du behöva komplettera ditt muntliga prov. Kontakta kursansvarig för information om omprov."""
      -> ("""If it is unclear whether you have achieved satisfactory understanding, you may need to complete your oral exam. Contact the course coordinator for information about retakes."""),
    // lect-w01-dod-os:101, printed "Get help and present on tutorial"
    """Få hjälp och redovisa på resurstid"""
      -> ("""Get help and present at a help session"""),
    // lect-w02-codestruct:1196 (starts inside \Alert{...}), printed "Code on tutorials}"
    """Koda på resurstiderna} och få hjälp och tips!"""
      -> ("""Code at the help sessions} and get help and tips!"""),
    // lect-w02-how-to-study:14-16 (the unit spans the \end{itemize}), printed "continue on your own and with extra time"
    """Komma in i kursens arbetsgång: förel. -> övn. -> labb""" + "\n" + """\end{itemize}""" + "\n" + """Om du inte hann klart labben, fortsätt på egen hand och på resurstid."""
      -> ("""Get into the course workflow: lect. -> exer. -> lab""" + "\n" + """\end{itemize}""" + "\n" + """If you didn't finish the lab, continue on your own and at the help sessions."""),
    // lect-w02-how-to-study:21, slide title, printed "Question on tutorials and labs"
    """Fråga på resurstider och labbar"""
      -> ("""Ask at help sessions and labs"""),
    // lect-w02-how-to-study:81, printed "during office hours"
    """Är det något i föreläsningsbilderna du inte förstår: ta upp det i samarbetsgrupperna eller på resurstiderna."""
      -> ("""Is there something in the lecture slides you don't understand? Bring it up in the collaboration groups or at the help sessions."""),
    // lect-w03-course-ombudsmen:14, slide title, printed "Course Advisor" (kursombud = course representatives)
    """Kursombud"""
      -> ("""Course Representatives"""),
    // lect-w03-course-ombudsmen:17, printed "survey about course representative" (singular, no article)
    """Om du är intresserad: fyll i \Alert{enkät} om \Emph{kursombud} i Canvas."""
      -> ("""If you are interested: fill in the \Alert{survey} about \Emph{course representatives} on Canvas."""),
    // lect-w03-course-ombudsmen:18, printed "course responsible person" (twice); plural, since line 20
    // asks for at least four and they "chat with each other"
    """Kursombud träffar vid behov kursansvarig på rast mellan föreläsningar eller chattar med varandra och kursansvarig på Discord \Emph{under kursens gång}."""
      -> ("""Course representatives meet the course coordinator during breaks between lectures when needed, or chat with each other and the course coordinator on Discord \Emph{during the course}."""),
    // lect-w03-course-ombudsmen:19, printed "course responsible"
    """Kursombud träffar kursansvarig och programledning \Emph{efter kursen} och diskuterar \Alert{kursutvärderingen} CEQ."""
      -> ("""Course representatives meet the course coordinator and programme management \Emph{after the course} and discuss \Alert{the course evaluation} CEQ."""),
    // lect-w09-assigments:9, printed "\Emph{Tutorials}" (capitalised mid-sentence); "i veckan" is left
    // out so the overview slide's second line fits (help sessions are weekly anyway)
    """Gå på \emph{flera} \Emph{resurstider} i veckan vid behov!"""
      -> ("""Attend \emph{several} \Emph{help sessions} if needed!"""),
    // lect-w13-on-demand:59 and lect-w14-final:99 (same unit), printed "Only tutorials scheduled for last week"
    """Endast resurstider schemalagda sista veckan, se schema i TimeEdit."""
      -> ("""Only help sessions are scheduled in the last week, see the schedule in TimeEdit."""),
    // course-instructions:158, printed "\emph{course responsible person}"
    """Sjukanmälan}. Om du är sjuk vid något laborationstillfälle måste du anmäla detta till \emph{kursansvarig} via mejl \emph{före} laborationen."""
      -> ("""Reporting sick}. If you are sick for a lab session, you must report this to the \emph{course coordinator} by email \emph{before} the lab."""),
    // course-instructions:158, printed "during office hours"
    """Om du varit sjuk ska du försöka göra uppgiften på egen hand och sedan redovisa den vid nästa labbtillfälle eller resurstid."""
      -> ("""If you have been sick, try to do the task on your own and then present it at the next lab session or help session."""),
    // course-instructions:158, printed "the course responsible may decide"
    """Om du uteblir utan att ha anmält sjukdom kan kursansvarig besluta att du får vänta till nästa läsår med redovisningen, och då får du inte något slutbetyg i kursen under innevarande läsår."""
      -> ("""If you are absent without having reported sick, the course coordinator may decide that you have to wait until the next academic year to present, and then you will not get a final grade in the course during the current academic year."""),
    // lect-w01-about:686 (starts inside \Alert{...}), printed "email the course responsible"
    """Om arbetet i samarbetsgruppen inte fungerar ska ni mejla kursansvarig och boka mötestid för konsultation!"""
      -> ("""If the work in the collaboration group is not working, email the course coordinator and book a time for a consultation!"""),

    // ── terminal.tex, the table of special characters in paths: "filträdet" was printed "filter tree" ──
    // :121, printed with a backtick on both sides of tilde
    """''tilde'', din hemkatalog""" -> """``tilde'', your home directory""",
    // :122
    """''slash'', snedstreck anger filträdets rot om det finns i början av sökvägen, men utgör katalogsavskiljare inuti sökvägen"""
      -> """``slash'', a forward slash indicates the directory tree's root if it is at the beginning of the path, but serves as a directory separator inside the path""",
    // :124
    """två punkter anger ett steg ''upp'' i filträdet""" -> """two dots indicate a step ``up'' in the directory tree""",
    // :126 (starts inside \textit{...}), printed "in file paths where \textit{not} is surrounded by quotation marks"
    """backslash+blanktecken} används för att beteckna mellanslag i sökvägar som \textit{inte} omgärdas av citationstecken"""
      -> """backslash+space} is used to denote spaces in paths that are \textit{not} enclosed in quotation marks""",
    // ── build.tex:41, the sbt bullet: the cache dropped the full stop after \sbt, so it printed "sbtAlso" ──
    """. Även kallad \textit{Scala Build Tool}. Används för att bygga Java- och Scala-program i samexistens, men även för att automatisera en mängd andra saker."""
      -> """. Also called \textit{Scala Build Tool}. Used to build Java and Scala programs together, but also to automate many other things.""",
    // the next unit starts after \sbt~ and was printed "\sbt~are developed"
    """är utvecklat i Scala och konfigurationsfilerna, som heter \texttt{build.sbt}, innehåller Scala-kod som styr byggprocessen."""
      -> """is developed in Scala, and its configuration files, named \texttt{build.sbt}, contain Scala code that controls the build process.""",
  )
