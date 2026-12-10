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
    "Alla obl. labbar ska vara gk innan munta." -> "All mandatory labs must be passed before the oral exam.", // gk = godkänd = passed, munta = oral exam, not "meeting"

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
      """Make the turtle \emph{not} fill in anything when it draws.""",
    """Sänker paddans penna så att den \emph{inte} ritar när den går.""" ->
      """Lowers the turtle's pen so that it does \emph{not} draw when it moves.""",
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
    """Skapa en funktion \code{def parafärg(f: Färg): Färg} i en editor, som med hjälp av ett match-uttryck returnerar parallellfärgen till en färg.""" ->
      """Create a function \code{def parafärg(f: Färg): Färg} in an editor that, using a match expression, returns the parallel suit of a suit.""",
    """Parallellfärgen till \code{Hjärter} är \code{Ruter} och vice versa, medan parallellfärgen till \code{Klöver} är \code{Spader} och vice versa.""" ->
      """The parallel suit of \code{Hjärter} is \code{Ruter} and vice versa, while the parallel suit of \code{Klöver} is \code{Spader} and vice versa.""",
    """Anropa \code{parafärg} med den ''glömda'' färgen. Hur lyder felmeddelandet? Är det ett kompileringsfel eller ett körtidsfel?""" ->
      """Call \code{parafärg} with the ''forgotten'' suit. What does the error message say? Is it a compile-time error or a run-time error?""",
    """Tänk på att denna gången är \code{Färg} inget \code{sealed trait}, utan istället en enumeration (\code{enum}). Klistra in funktionen i REPL.""" ->
      """Note that this time \code{Färg} is not a \code{sealed trait}, but instead an enumeration (\code{enum}). Paste the function into the REPL.""",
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
      """A palindrome\footnote{\url{https://sv.wikipedia.org/wiki/Palindrom}} is a word that stays unchanged when read backwards.""",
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
    """En identifierare får \Alert{inte} vara ett \Emph{reserverat ord}, se \href{https://fileadmin.cs.lth.se/pgk/quickref.pdf}{snabbreferensen} för alla reserverade ord i Scala.""" ->
      """An identifier may \Alert{not} be a \Emph{reserved word}, see \href{https://fileadmin.cs.lth.se/pgk/quickref.pdf}{the quick reference} for all reserved words in Scala.""",
    """Genom de namn som definieras skapas \Emph{återanvändbara abstraktioner} som kapslar in det funktionen gör till ett ''byggblock''.""" ->
      """Through the names that are defined, \Emph{reusable abstractions} are created that encapsulate what the function does into a ''building block''.""",
    """Abstraktioner med \Emph{välgenomtänkta namn} är enklare att använda, jämfört med kryptiska eller missvisande namn.""" ->
      """Abstractions with \Emph{well-thought-out names} are easier to use than cryptic or misleading ones.""",

    // ── w06-patterns-exercise: prose around Swedish domain-term \code{} identifiers (kept as code) ──
    """De angivna parametrarna tilldelas namn, \code{vikt} får namnet \code{v} och \code{ärRutten} namnet \code{rutten} och skrivs sedan ut. Byts namnen dessa ges skrivs de ut i den omvända ordningen.""" ->
      """The given parameters are assigned names: \code{vikt} gets the name \code{v} and \code{ärRutten} the name \code{rutten}, and are then printed. If the given names are swapped, they are printed in the reverse order.""",
    """Vi ska nu undersöka vad som händer om man glömmer en av case-grenarna i matchningen i \code{parafärg}. ''Glöm'' alltså avsiktligt en av case-grenarna och klistra in den nya \code{parafärg} med den ofullständiga matchningen.""" ->
      """We will now investigate what happens if you forget one of the case branches in the match in \code{parafärg}. So deliberately ''forget'' one of the case branches and paste in the new \code{parafärg} with the incomplete match.""",
    """Felmeddelandet fås av att REPL:en behandlar varje inmatning individuellt och tillåter därför inte att subtypen \code{Spader} ärver från  supertypen \code{Färg} eftersom denna var förseglad . Mer om detta senare i kursen...""" ->
      """The error message arises because the REPL treats each input individually and therefore does not allow the subtype \code{Spader} to inherit from the supertype \code{Färg}, since the latter was sealed. More on this later in the course...""",
    """Nu accepteras koden utan fel eftersom den förseglade typen \code{Färg} och alla dess subtyper (\code{Spader}, \code{Hjärter}, \code{Ruter}, \code{Klöver}) ligger i samma kodfil, inuti det yttre objektet \code{Kortlek}.""" ->
      """Now the code is accepted without error because the sealed type \code{Färg} and all its subtypes (\code{Spader}, \code{Hjärter}, \code{Ruter}, \code{Klöver}) are in the same source file, inside the outer object \code{Kortlek}.""",
    """Likt uppgift \ref{task:match-sealedtrait}\ref{subtask:match-sealedtrait-function} så kan även här en \code{import}-sats skrivas för att nå medlemmarna i \code{Färg} utan punktnotation.""" ->
      """Like in task \ref{task:match-sealedtrait}\ref{subtask:match-sealedtrait-function}, here too an \code{import} statement can be written to reach the members of \code{Färg} without dot notation.""",
    """Om ett kanske saknat värde packas in i en \code{Option} , finns det i en speciell slags samling som bara kan innehålla \emph{inget} eller \emph{något} värde, och alltså har antingen storleken \code{0} eller \code{1}.""" ->
      """If a possibly-missing value is wrapped in an \code{Option}, it lives in a special kind of collection that can contain only \emph{no} or \emph{some} value, and thus has either size \code{0} or \code{1}.""",
    """applicerar \code{def öka} till det enda elementen i \code{kanske}, 42. Denna funktion returnerar en \code{Some} med värdet 43 som tilldelas \code{merKanske}.""" ->
      """applies \code{def öka} to the single element in \code{kanske}, 42. This function returns a \code{Some} with the value 43, which is assigned to \code{merKanske}.""",
    """Ta bort predikatet \code{ärÄtvärd} i objektet \code{Main} och inför i stället en abstrakt metod \code{def ärÄtbar: Boolean} i traiten \code{Grönsak}.""" ->
      """Remove the predicate \code{ärÄtvärd} in the object \code{Main} and instead introduce an abstract method \code{def ärÄtbar: Boolean} in the trait \code{Grönsak}.""",
    """Ändra i huvudprogrammet i enlighet med ovan ändringar så att \code{ärÄtvärd} anropas som en metod på de skördade grönsaksobjekten när de ätvärda ska filtreras ut.""" ->
      """Modify the main program in accordance with the changes above so that \code{ärÄtvärd} is called as a method on the harvested vegetable objects when the edible ones are to be filtered out.""",
    """Mönstret \code{namn @ delmönster} binder ett namn till hela det matchade värdet samtidigt som delmönstret plockar isär det:""" ->
      """The pattern \code{namn @ delmönster} binds a name to the whole matched value while the subpattern takes it apart:""",

    // ── w07-sequences-exercise: clean prose ──
    """Tyvärr så följer ordningen av ÄÅÖ inte svenska regler, men det ignorerar vi i fortsättningen för enkelhets skull; om du är intresserad av hur man kan fixa  detta, gör uppgift \ref{task:swedish-letter-ordering}.""" ->
      """Unfortunately the ordering of ÄÅÖ does not follow Swedish rules, but we ignore that in the following for simplicity; if you are interested in how to fix this, do task \ref{task:swedish-letter-ordering}.""",
    """Indata är en sekvens av booleska värden där krona kodas som \code{true} och klave kodas som \code{false}. För registreringen ska du använda en lokal \code{Array[Int]}. I resultatet ska antalet utfall av \code{krona} ligga på första platsen i 2-tupeln och på andra platsen ska antalet utfall av \code{klave} ligga.""" ->
      """The input is a sequence of boolean values where heads is coded as \code{true} and tails as \code{false}. For the registration, use a local \code{Array[Int]}. In the result, the count of \code{krona} outcomes should be in the first position of the 2-tuple and the count of \code{klave} outcomes in the second.""",
    """Antalet krona och klave blir ungefär lika (cirka 500 vardera); det exakta utfallet varierar mellan körningar eftersom \code{flips} singlar slumpmässigt.""" ->
      """The number of heads and tails becomes roughly equal (about 500 each); the exact outcome varies between runs because \code{flips} flips randomly.""",

    // ── w10-inheritance-exercise: clean prose around Swedish domain-term \code{} (Grönsak/Gurka kept) ──
    """Om en samling innehåller objekt av flera olika typer försöker kompilatorn härleda den mest specifika typen som objekten har gemensamt. Vad blir det för typ på värdet \code{grönsaker} ovan?""" ->
      """If a collection contains objects of several different types, the compiler tries to infer the most specific type the objects have in common. What type does the value \code{grönsaker} above get?""",
    """Du ska nu göra så att du kan komma åt vikten på alla grönsaker genom att ge gurkor och tomater en gemensam bastyp som de olika konkreta grönsakstyperna utvidgar med nyckelordet \code{extends}. Det heter att subtyperna \code{Gurka} och \code{Tomat} \textbf{ärver} egenskaperna hos supertypen \code{Grönsak}.""" ->
      """You will now make it possible to access the weight of all vegetables by giving cucumbers and tomatoes a common base type that the different concrete vegetable types extend with the keyword \code{extends}. We say that the subtypes \code{Gurka} and \code{Tomat} \textbf{inherit} the properties of the supertype \code{Grönsak}.""",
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
    """Om ni inte redan gjort det: \\Visa \href{https://github.com/bjornregnell/lth-eda016-2015/tree/master/assignments}{samarbetskontrakt} för handledare på resurstid.""" ->
      """If you haven't already done so: \\Show the \href{https://github.com/bjornregnell/lth-eda016-2015/tree/master/assignments}{collaboration contract} to an assistant during a tutorial.""",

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
      """With \code{new java.util.Scanner("hej 42")} you can also scan a string.""",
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
      """Investigate in the REPL what value the expression \code{"päronisglass".split('i')} has.""",
    """I många språk finns en konstruktion med följande syntax: \code{do <satser> while <villkor>} där \code{<satser>} görs minst en gång innan sanningsvärdet för <villkor> testas.""" ->
      """In many languages there is a construct with the following syntax: \code{do <satser> while <villkor>} where \code{<satser>} are executed at least once before the truth value of <villkor> is tested.""",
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
    """Funktionslitteraler kallas \textit{anonyma funktioner}, eftersom de inte har något namn, till skillnad från t.ex. \code{def öka(i: Int): Int = i + 1}, som ju heter \code{öka}. Ett annat vanligt namn är \textit{lambda-uttryck} efter det datalogiska matematikverktyget \href{https://sv.wikipedia.org/wiki/Lambdakalkyl}{lambdakalkyl}.""" ->
      """Function literals are called \textit{anonymous functions}, because they have no name, unlike e.g. \code{def öka(i: Int): Int = i + 1}, which is named \code{öka}. Another common name is \textit{lambda expression}, after the computer-science mathematical tool \href{https://sv.wikipedia.org/wiki/Lambdakalkyl}{lambda calculus}.""",
    """Skriv ett program i filen \texttt{fel.scala} som orsakar ett \emph{körtidsfel} och kör igång det i terminalen med \code{scala run fel.scala}. Studera den stack trace som skrivs ut. Vad innehåller en \code{stack trace}?""" ->
      """Write a program in the file \texttt{fel.scala} that causes a \emph{runtime error} and run it in the terminal with \code{scala run fel.scala}. Study the stack trace that is printed. What does a \code{stack trace} contain?""",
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

    // ── w02-programs-exercise: clean prose ──
    """Hämta given kod via \href{https://github.com/lunduniversity/introprog/tree/master/workspace/}{kursen github-plats}.""" ->
      """Get the given code from \href{https://github.com/lunduniversity/introprog/tree/master/workspace/}{the course's GitHub site}.""",
    """Om du tar bort indenteringen på den sista raden med utskrift-satsen så tolkar kompilatorn detta som att denna ligger \emph{utanför} main-funktionen och du får ett felmeddelande eftersom det inte är tillåtet att ha ensamma satser på toppnivå. (Det går dock bra att ha ensamma satser i ett skript med \code{.sc} i slutet av namnet på kodfilen. )""" ->
      """If you remove the indentation on the last line with the print statement, the compiler interprets this as it being \emph{outside} the main function, and you get an error message because lone statements at the top level are not allowed. (It is, however, fine to have lone statements in a script with \code{.sc} at the end of the source file's name. )""",
    """Bygg vidare på koden nedan och gör ett Sten-Sax-Påse-spel\footnote{\url{https://sv.wikipedia.org/wiki/Sten,_sax,_påse}}. Koden fungerar som den ska, förutom funktionen \code{winner} som fuskar till datorns fördel.""" ->
      """Build on the code below and make a Rock-Paper-Scissors game\footnote{\url{https://sv.wikipedia.org/wiki/Sten,_sax,_påse}}. The code works as it should, except the function \code{winner} which cheats in the computer's favour.""",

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
      """Create an abstraction \code{def stapel = ???} that uses your abstraction \code{kvadrat}.""",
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

    // ── w10-inheritance-lab: snake-game group lab ──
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
      """So \code{zzz snark hej!} will be printed in most cases, but it is not guaranteed.""",
    """I \code{slösaSpara} hämtas saldot, ändras och placeras tillbaka i minnet -  fördröjs -  upprepas.""" ->
      """In \code{slösaSpara} the balance is fetched, changed and placed back in memory -  delayed -  repeated.""",
    """En operation som inte kan avbrytas kallas \textbf{atomär} . Studera dokumentationen för \code{AtomicInteger}\footnote{\href{https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/atomic/AtomicInteger.html}{docs.oracle.com/javase/8/docs/api/java/util/concurrent/atomic/AtomicInteger.html}} och prova nedan kod.""" ->
      """An operation that cannot be interrupted is called \textbf{atomic} . Study the documentation for \code{AtomicInteger}\footnote{\href{https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/atomic/AtomicInteger.html}{docs.oracle.com/javase/8/docs/api/java/util/concurrent/atomic/AtomicInteger.html}} and try the code below.""",
    """I \code{slösaSpara} pausas tråden i en millisekund så \code{vargen}-tråden kan hinna ta ut pengar innan \code{farmor}-sätter hinner sätta in pengar igen och saldot blir negativt.""" ->
      """In \code{slösaSpara} the thread is paused for a millisecond so the \code{vargen} thread can withdraw money before the \code{farmor} depositor can deposit money again and the balance becomes negative.""",
    """Akka erbjuder automatisk  multitrådning med s.k. trådpooler och möjliggör avancerad parallellprogrammering på en hög  abstraktionsnivå, där man själv slipper skapa instanser av klassen \code{Thread}. I stället kan man helt enkelt placera sin kod inramad med \code|Future{ "körs parallellt" }| efter att man importerat det som behövs.""" ->
      """Akka offers automatic multithreading with so-called thread pools and enables advanced parallel programming at a high abstraction level, where you don't have to create instances of the class \code{Thread} yourself. Instead you can simply place your code wrapped in \code|Future{ "körs parallellt" }| after importing what is needed.""",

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
    """appliceras ännu en gång på \code{ejMening} men denna gång inkluderas metoden \code{orElse}. Om ett värde inte existerar hos en \code{Option}, alltså är av typen \code{None}, så utförs koden i \code{orElse}-metoden som i detta fall skriver ut \textit{saknas} för värdet som saknas.""" ->
      """is applied once more on \code{ejMening} but this time includes the method \code{orElse}. If a value does not exist for an \code{Option}, that is, it is of type \code{None}, then the code in the \code{orElse} method is executed, which in this case prints \textit{missing} for the missing value.""",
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
    """Skapa med hjälp av en editor igen en funktion \code{def parafärg(f: Färg): Färg}, nästintill likadan som den som vi skapade i deluppgift \ref{task:match-sealedtrait}\ref{subtask:match-sealedtrait-function}. Funktionen ska återigen utnyttja match-uttryck för att returnera paralellfärgen till argumentet som ges.""" ->
      """Using an editor again, create a function \code{def parafärg(f: Färg): Färg}, almost identical to the one we created in subtask \ref{task:match-sealedtrait}\ref{subtask:match-sealedtrait-function}. The function should again use a match expression to return the parallel suit of the given argument.""",
    """Tredje grenen matchar \code{Vector("på", "dej")} där första värdet binds inte till någon variabel eftersom understreck finns på motsvarande plats, medan andra värdet binds till \code{b}.""" ->
      """The third branch matches \code{Vector("på", "dej")} where the first value is not bound to any variable because an underscore is in the corresponding place, while the second value is bound to \code{b}.""",

    // ── w01-intro-exercise: remaining clean prose ──
    """Skriver först ut hej med det innersta anropet och sen \code{()} med det yttre anropet""" ->
      """First prints hej with the innermost call and then \code{()} with the outer call""",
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
    """Stegade funktioner, ''Curry-funktioner''"""    -> """Stepped functions, ''curried functions''""",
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
    "Fördjupning: Användning av hjälpkonstruktor" -> "Deep dive: Usage of Helper Constructor",
    "Fördjupning: Detaljerade regler för override" -> "Deep dive: Detailed Rules for Override",
    "Fördjupning: En översikt av samlingarna i Scalas standardbibliotek:"
      -> "Deep dive: An Overview of Collections in Scala's Standard Library:",
    "Fördjupning: Hjälpkonstruktorer i Scala (ovanliga)" -> "Deep dive: Helper Constructors in Scala (unusual)",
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
    "Fördjupning: Äkta funktionsobjekt är av funktionstyp" -> "Deep dive: Pure functions are of functional type",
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
    // the button label stays Swedish + a gloss: it is what the student actually sees in the tool
    """När du har koll på begreppen: Skriv kod \Alert{självständigt} på \Emph{papper} genom att trycka på den röda ''Skriv kod''-knappen i muntabot"""
      -> """When you have a grasp of the concepts: write code \Alert{independently} on \Emph{paper} by pressing the red ''Skriv kod'' (write code) button in muntabot""",

    // FALSE FRIENDS AND LOST MEANING — each of these changed what the sentence tells a student to do
    "Alla dagar kl 12-13 läsvecka 1--2 i E:2116."
      -> "Every day 12-13 during study weeks 1--2 in E:2116.",          // läsvecka = study week, not "read week"
    "Enkla/snabba individuella frågor på rasten i samband med föreläsningarna."
      -> "Simple/quick individual questions during the break in connection with the lectures.", // rasten = the break, model said "on the chat"
    "Swischa vid uthämtning enl. instruktioner i Canvas."
      -> "Pay by Swish on collection, per the instructions in Canvas.", // Swish is a payment app; the model dropped paying entirely
    "UTHÄMTNING av beställda men ej uthämtade bokpaket sker på CS expedition 2:a vån E:2179 (ovanför E:B) på föreläsningsraster."
      -> "COLLECTION of ordered but uncollected book packages takes place at the CS office, 2nd floor E:2179 (above E:B), during lecture breaks.", // raster = breaks, not "hours"
    "Studievägledare finns också till er hjälp, alla ska delta i schemalagd ''Workshop'' med Tobias Björklund och Joakim Cao, se anslag i Canvas."
      -> "Study advisors are also there to help you; everyone should attend the scheduled ''Workshop'' with Tobias Björklund and Joakim Cao, see the notice in Canvas.", // studievägledare are advisors, not "tutors"
    "När: Tisdagar lunchtid 12:15-12:45" -> "When: Tuesdays at lunchtime 12:15-12:45", // the model dropped "När:"
    "Var: Samling utanför Björn Regnells kontor kl. 12:15 här:"
      -> "Where: Meet outside Björn Regnell's office at 12:15 here:",   // Var = Where; Samling = meet, not "Collection"

    // COURSE VOCABULARY — one English term per Swedish term, corpus-wide
    "pluggkvällar" -> "study evenings",
    "Kom till studierådets pluggkväll!" -> "Come to the study council's study evening!",
    "få hjälp på resurstid och redovisa helst på resurstid (eller labbtid, om handledaren har tid över)"
      -> "get help during help sessions (resurstid) and preferably present during help sessions (or lab time, if the lab assistant has time to spare)",
    "Du får individuell hjälp på resurtider och labbar. Du ska gå på all schemalagd undervisning för att klara kursen och lära till max!"
      -> "You get individual help at help sessions and labs. You should attend all scheduled teaching in order to pass the course and learn as much as possible!",
    "Övningsuppgifterna i kompendiet är mer helteckande, med utförligare uppgiftsbeskrivningar och förklaringar i facit etc. Plugga i kompendiet!"
      -> "The exercises in the compendium are more comprehensive, with fuller task descriptions and explanations in the solutions, etc. Study the compendium!", // kompendiet = compendium, not "textbook"

    // `muntaträning` is the other half of the same problem, and it is worse because ONE of the three
    // renderings is not merely inconsistent but meaningless: the w01 deck said "console practice".
    // The three units below now all say ORAL PRACTICE — it is the training for the muntliga provet,
    // so the word has to survive as the same term wherever a student meets it.
    """Gör \Emph{muntaträning} med veckans begrepp och kodskrivningsuppgifter i dialog med handledare."""
      -> """Do \Emph{oral practice} with this week's concepts and code-writing tasks in dialogue with a lab assistant.""", // was "console practice"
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
    // these two comments still named the Swedish types and described code that no longer exists in the
    // English listing: "av typen ÄrDennaTyp" sits above `self: IsThisType =>`, and "samma Bur" above
    // `Cage[Animal]`. Here and not in CodeGlossary.str: str is deliberately kept OUT of renderCodeIds so it
    // can never half-translate a span, and comments in inline .tex code envs resolve through the code-cache,
    // which Overrides beats. Not fixed in the cache either — the covariance comment's code-cache row is an
    // IDENTITY row (sv == en, i.e. a give-up entry the loader drops on every load), and the full-line row in
    // translate-cache.tsv rewrites the prompt `ejscala>` (which marks deliberately-BROKEN code) to `scala>`,
    // so it is guard-rejected. Proposed 2026-08-30, pending BR ratification.
    "Kod här kan utgå från att denna instans är av typen ÄrDennaTyp"
      -> "Code here can stem from the fact that this instance is of type IsThisType",
    "en kovariant referens till samma Bur"
      -> "a covariant reference to the same Cage",
    // Moved here from a hand-fix to the translate-code-cache.tsv cell (2026-08-30). The cached translation
    // carried a leaked mask placeholder — `... :(<-C0>` — which rendered literally in the English w11 deck,
    // and read the typ-osäkert pun as "definitely". An override is the durable home: the cache cell had to be
    // re-applied by hand after every model-less run rewrote the file, and a `--clean` + `--all` would
    // re-translate the row and could reintroduce the leak. Pending BR ratification.
    "KAOS! typosäkert hundkatt-monster :("
      -> "CHAOS! type-unsafe cat-dog monster :(",
    // The import comment in lect-w11-context (#968). It used to name `MinKontext`, an object existing nowhere
    // in the material, and this entry mirrored that dangling reference as MyContext so the defect stayed
    // visible in both languages. The Swedish is fixed in this same change, so the key moves to the corrected
    // spelling and the value now names the object that is actually imported.
    // NOT deleted, which is what #976 said would happen once the source was fixed: the fix changes the unit's
    // Swedish, so its committed code-cache row (keyed on the MinKontext spelling) no longer matches, and with
    // no model backend reachable here the unit would fall back to Swedish -- +1 fallback against a ceiling of
    // 9, and an English comment in Swedish. Re-keying keeps it resolved model-free. Drop the entry once the
    // new text has been through a model run and cached.
    "importerar alla givna värden i EnAnnanNamnrymd"
      -> "imports all given values from AnotherNamespace",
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
    "Handl. underskr. + namnförtydl." -> "Supervisor signature + printed name",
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
      -> """Feel free to discuss different solution approaches with your fellow students and supervisors -- trying out many different ways to solve a task deepens your learning considerably!""",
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
    // code comment: "syns inte utåt" came out as "does not syn outside", a Swedish verb stem left bare
    """privat medlem syns inte utåt""" -> """private member is not visible from outside""",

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
      -> "You ask a lab assistant to take the oral exam, in the same way as you previously asked to present labs. The oral exam takes place on site in the computer lab.",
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
      -> "In the oral practice each week you show a lab assistant, in dialogue, that you can independently write code with pen and paper, e.g. a function or an algorithm, that illustrates the week's basic concepts. If there is something you find particularly hard, you get help at a help session to make a plan for which exercises you need to practise more.",
    """I \textbf{muntaträningen} för varje vecka ingår att i dialog med handledare visa att du självständigt med papper och penna kan skriva kod, t.ex. med en funktion eller algoritm, som illustrerar veckans grundläggande koncept."""
      -> """In the \textbf{oral practice} each week you show a lab assistant, in dialogue, that you can independently write code with pen and paper, e.g. a function or an algorithm, that illustrates the week's basic concepts.""",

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
    // The two \url targets are left pointing at sv.wikipedia: swapping them for the English articles
    // is a content decision for BR, not a translation, and is raised separately.
    """Du ska skapa en oföränderlig case-klass \code{Point} som kan representera en koordinat både med ''vanliga'' kartesiska koordinater\footnote{\url{https://sv.wikipedia.org/wiki/Kartesiskt_koordinatsystem}} och med polära koordinater
\footnote{\url{https://sv.wikipedia.org/wiki/Pol\%C3\%A4ra\_koordinater}}. Sedan ska du använda denna klass för att skapa regelbundna polygoner med en oföränderlig case-klass \code{Polygon}."""
      -> """You will create an immutable case class \code{Point} that can represent a coordinate both with ''standard'' Cartesian coordinates\footnote{\url{https://sv.wikipedia.org/wiki/Kartesiskt_koordinatsystem}} and with polar coordinates
\footnote{\url{https://sv.wikipedia.org/wiki/Pol\%C3\%A4ra\_koordinater}}. You will then use this class to create regular polygons with an immutable case class \code{Polygon}.""",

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
    // Its VALUE is now `Coord` (BR, 2026-12-06: keeps it apart from task 8's `case class Point`),
    // matching the `Punkt` -> `Coord` glossary entry that this pr adds now
    // that #1024 has landed and the pipe-delimited quiz rows (`\code|Punkt.x|`) are reachable. The two
    // MUST move together: a renamed class under prose still saying `Punkt`, or the reverse, is the same
    // dangling cross-reference pointing the other way.
    "Klassen Punkt i föregående uppgift är inte så smidig att använda eftersom man först \\emph{efter} instansiering kan ge attributen \\code{x} och \\code{y} de koordinatvärden man önskar och detta måste ske med explicita tilldelningssatser."
      -> "The class Coord in the previous task is not very convenient to use, because only \\emph{after} instantiation can you give the attributes \\code{x} and \\code{y} the coordinate values you want, and that has to be done with explicit assignment statements.",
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
    // w04-objects-exercise:1050, Task 15, the bare <villkor> stayed Swedish (compendium-todo); the \code spans follow perFileId
    """I många språk finns en konstruktion med följande syntax: \code{do <satser> while <villkor>} där \code{<satser>} görs minst en gång innan sanningsvärdet för <villkor> testas."""
      -> ("""Many languages have a construct with the following syntax: \code{do <satser> while <villkor>}, where \code{<satser>} are executed at least once before the truth value of <condition> is tested."""),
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
    // w05-classes-exercise:500, Task 8, the footnotes linked sv.wikipedia (compendium-todo)
    """Du ska skapa en oföränderlig case-klass \code{Point} som kan representera en koordinat både med ''vanliga'' kartesiska koordinater\footnote{\url{https://sv.wikipedia.org/wiki/Kartesiskt_koordinatsystem}} och med polära koordinater""" + "\n" + """\footnote{\url{https://sv.wikipedia.org/wiki/Pol\%C3\%A4ra\_koordinater}}. Sedan ska du använda denna klass för att skapa regelbundna polygoner med en oföränderlig case-klass \code{Polygon}."""
      -> ("""You will create an immutable case class \code{Point} that can represent a coordinate using both ''ordinary'' Cartesian coordinates\footnote{\url{https://en.wikipedia.org/wiki/Cartesian_coordinate_system}} and polar coordinates""" + "\n" + """\footnote{\url{https://en.wikipedia.org/wiki/Polar_coordinate_system}}. You will then use this class to create regular polygons with an immutable case class \code{Polygon}."""),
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
  )
