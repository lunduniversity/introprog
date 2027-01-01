import scala.util.matching.Regex

object CodeGlossary:
  // VEGO cluster — ratified 2026-06-30 (vegomatch.scala + vego1-4 + w06-patterns), compile-verified.
  // whole-identifier rename (token-exact). longest keys are fine; token replace is exact-match, not substring.
  val id: Map[String, String] = Map(
    // The two lines the REPL echoes under `doThisTwice { println("good day") }`
    // (w03-functions-exercise:651-652, same demo in old-objects-exercise-with-cslib). They are BARE
    // text in the code env -- neither comment nor literal -- so only this map reaches them, while the
    // literal they echo is reached by the paired `goddag` entry in codeStr. The value carries a space
    // because this is printed OUTPUT, not an identifier: the same id+codeStr pairing as `krona`/`klave`,
    // one map for the bare token a transcript echoes, the other for the quoted literal that produced it.
    // Scope: `goddag` occurs nowhere else in the corpus as a code token.
    "goddag" -> "good day",
    "Grönsak" -> "Vegetable", "grönsak" -> "vegetable", "Grönsaker" -> "Vegetables", "grönsaker" -> "vegetables",
    "Gurka" -> "Cucumber", "gurka" -> "cucumber", "ingenGurka" -> "noCucumber",
    "Tomat" -> "Tomato", "tomat" -> "tomato",
    // `banan` completes the package path those two already half-renamed. w04's packaging
    // exercise declares `package gurka.tomat.banan` and then lists the compiled tree,
    // `./gurka/tomat/banan/p1/p11` and so on, so with only the first two ratified the page
    // shows `package cucumber.tomato.banan` -- two thirds of one dotted name in English.
    // Measured with renderCodeIds + a marker: `banan` is on 17 code-region lines, in w04, its
    // old- twin and one commented REPL line in w13, and every one of them is this path.
    // The FRUIT `"banan"` is a different thing in a different map, a whole string literal.
    "banan" -> "banana",
    "vikt" -> "weight", "ärRutten" -> "isRotten", "rutten" -> "rotten",
    // ANGLICISED invented surname (BR on #993), replacing the earlier keep-Finkodare call. The id
    // entry reaches the BARE echo `Finkodare har 9 bokstäver.` and the apostrophe-quoted count
    // sentence `Namnet 'Kim Finkodare' har 12 bokstäver.`, the latter only since the char-literal
    // fix in this same change -- before it, that one span was copied verbatim and the page showed
    // one person under two names. Paired with the codeStr entry on the quoted literal below.
    // `Finecoder` has 9 letters like `Finkodare`, so "9 bokstäver" and the 12 of "Kim Finecoder"
    // both still hold -- the count sentences need no change, which is why BR picked it.
    "Finkodare" -> "Finecoder",
    // w05-classes-exercise task 2's class/instance quiz. These were HELD until #1024 widened
    // inlineCodeRe to the pipe form, because the quiz rows are `\code|Punkt.x|`: renaming the
    // \begin{Code} block alone would have left the quiz asking about `Punkt.x` against a block
    // declaring `Point`, and a student pasting the block as instructed would get "Not found" where
    // the quiz gives "value is not a member of object". #1024 has landed, so both halves move together.
    // Singelpunkt/PtSingleton are both 11 chars; Punkt -> Pt is 3 shorter. The quiz cells' padding
    // (`\code|Punkt.x    |`) is harmless inside a table cell. Task 2's two declarations are aligned
    // by hand, so that block is clamped in w05-classes-exercise.tex with English written out.
    // Census with renderCodeIds and a marker value: 31 code-region lines for `Punkt`, 8 for
    // `Singelpunkt`. Every one outside w05-classes-exercise, its old- twin and the two generated quiz
    // files is a `%`-commented REPL transcript in w09-setmap-exercise -- 0 live lines there.
    // Only `Punkt` is added: `Singelpunkt` was already in the glossary further down, and it
    // simply had nothing to act on until #1024 made the pipe-delimited quiz rows reachable.
    // Not `Point`: task 3 of the same chapter declares its own `class Point` right after
    // "Klassen Punkt i föregående uppgift", so the two classes must differ by name.
    // `Pt`/`PtSingleton` (BR on #993, 2026-12-09, replacing `Coord` from 2026-12-06). Accepted clash:
    // task 5 (w05-classes-exercise.tex:201) declares an unrelated `case class Pt` in both languages,
    // so a student keeping one REPL session across the tasks simply redefines `Pt` there.
    "Punkt" -> "Pt",
    // The REPL ECHO of the require above, `requirement failed: negativ vikt: -42`, is plain text in the
    // code env -- neither comment nor literal -- so `vikt` -> `weight` already renames half of it and the
    // English reads "requirement failed: negativ weight: -42". This completes the phrase. Scope-checked:
    // every other `negativ` in the corpus is prose or sits inside a comment, neither of which `id` reaches.
    "negativ" -> "negative",
    "slumpvikt" -> "randomWeight", "slumprutten" -> "randomRotten",
    "slumpgurka" -> "randomCucumber", "slumptomat" -> "randomTomato", "slumpgrönsak" -> "randomVegetable",
    "slumpbroccoli" -> "randomBroccoli", // exercise variant (w06): Broccoli stays (English), slump-prefix -> random
    "Broccoli" -> "Broccoli", // identity: keep, but listed so a half-Swedish 'slumpbroccoli' can't slip the gate
    "ärÄtvärd" -> "isWorthEating", "skörd" -> "harvest", "ätvärda" -> "worthEating", "ärÄtbar" -> "isEdible",
    "anonymGrönsak" -> "anonymousVegetable",
    "skalningsmetod" -> "peelingMethod", "skalfaktor" -> "peelFactor", "ärSkalad" -> "isPeeled", "skala" -> "peel",
    // wrapper object names of the vego example programs (compendium/examples/.../vego1-4.scala).
    "exempelVego1" -> "exampleVego1", "exempelVego2" -> "exampleVego2",
    "exempelVego3" -> "exampleVego3", "exempelVego4" -> "exampleVego4",
    // VEGO plural inflections used as val-names in REPL examples (lect-w10-extends).
    "gurkor" -> "cucumbers", "vikter" -> "weights",
    // GENERIC OO example (lect-w10-extends) — placeholder type names in the arv/subtyp illustration:
    // `trait Bastyp` with `class Subtyp1/Subtyp2`. NOT a domain cluster; distinct from the prose words
    // "bastyp"/"subtyp" (concepts, translated as prose). render() only touches code spans, so these
    // rename the CODE identifiers only, never the prose term.
    "Bastyp" -> "BaseType", "Subtyp1" -> "Subtype1", "Subtyp2" -> "Subtype2",
    // lect-w10-extends demo identifiers (ratified in session, pending BR confirmation): encapsulation + inheritance examples.
    // gEllerT = "Gurka eller Tomat" -> cOrT (Cucumber or Tomato); minHemlis/avslöjad = secret/reveal demo.
    "gEllerT" -> "cOrT", "minHemlis" -> "mySecret", "vårHemlis" -> "ourSecret", "avslöjad" -> "revealed",
    // the same demo in the w10 exercise (w10-inheritance-exercise:1202-1229): `def avslöja` follows
    // `avslöjad` -> `revealed`; `kryptisk` follows the prose's own rendering of "kryptisk(t)" as
    // "cryptic" (lect-w01-intro:1125, w01-intro-exercise:1806). Probe: both occur only in that file.
    "avslöja" -> "reveal", "kryptisk" -> "cryptic",
    "pris" -> "price", "alternativ" -> "alternative", "StorGurkan" -> "BigCucumber",
    // CARDS cluster (w06-patterns) — BR-RATIFIED 2026-06-30 (sameColourSuit + Färg->Suit confirmed).
    // NOTE: Färg->Suit is CARDS-CONTEXT-ONLY; a kojo/colour file needs Färg->Colour (apply per-context).
    "Färg" -> "Suit", "Kortlek" -> "Deck",
    "Spader" -> "Spades", "Hjärter" -> "Hearts", "Ruter" -> "Diamonds", "Klöver" -> "Clubs",
    // parafärg = short for parallellfärg = the same-COLOUR suit (Spades<->Clubs black, Hearts<->Diamonds red).
    // No standard English card term exists (verified: bridge pairs suits by colour but has no single word),
    // so use the clearest self-documenting name. NOT "partnerSuit" (collides with bridge 'partner' = player).
    "parafärg" -> "sameColourSuit", "parallellFärg" -> "sameColourSuit",
    // lect-w06-matching (pattern-matching lecture) identifiers — ratified in session, pending BR confirmation.
    "smak" -> "taste", "lök" -> "onion", "testa" -> "test", "visa" -> "show", "svans" -> "tail",
    "livetsMening" -> "meaningOfLife", "LivetsMening" -> "MeaningOfLife", "ärLivetsMening" -> "isMeaningOfLife",
    "ärLivetsMeningBuggig" -> "isMeaningOfLifeBuggy", "ärLivetsMeningBackTicks" -> "isMeaningOfLifeBackTicks",
    "svar" -> "answer", "värdeAttUndersöka" -> "valueToExamine",
    "mönster1" -> "pattern1", "mönster2" -> "pattern2", "mönster3" -> "pattern3", "mönsterN" -> "patternN",
    "resultat1" -> "result1", "resultat2" -> "result2", "resultat3" -> "result3", "resultatN" -> "resultN",
    // MAYBE cluster (lect-w10-override, an Option-analog demo) — BR-ratified 2026-07-19 (#942).
    // Just/Empty avoids shadowing scala.Nothing and Option.Some/None; Empty echoes Optional.empty().
    "Kanske" -> "Maybe", "Någon" -> "Just", "Ingen" -> "Empty",
    // PERSON cluster (personExample*.scala + lect-w10-override) — BR-ratified 2026-07-19 (#942).
    "namn" -> "name", "ålder" -> "age", "universitet" -> "university", "titel" -> "title",
    // `Namn` is DATA, not an identifier: it is the label a REPL transcript echoes back
    // (w03-functions-exercise ~516 `Namn: Triangelsson, Stina`). An unquoted echo can only be reached by
    // the id map, so this is the designed pairing for the `codeStr` entry on the quoted literal below --
    // translate one without the other and the transcript's input stops matching its own output, which is
    // the desync class of #990/#1023. Scope check, corrected after review: there are TWO bare `Namn`
    // tokens not followed by `:`, both in `old-lthopoly.tex` (227, 251) inside REPL envs, so a global
    // entry does reach them -- `Rutans Namn [Ägare]` would become `Rutans Name [Ägare]`. That file is
    // an `old-` module, but the earlier comment here claimed ZERO and that was simply wrong. The
    // `Namn:` lines in w12-assignment-bank are prose (`\textbf{...}`, no code env) and are not reached.
    "Namn" -> "Name",
    // The bare halves of the w01 solution outputs (`\item Output: \code{falskt}`, `\code{1:krona 2:klave}`).
    // Paired with the codeStr entries on the same words: the quoted literal is what the code prints,
    // these are the answer the book prints beside it. The id map only enters CODE regions, so the prose
    // occurrences are never touched. `sant`/`falskt` are NOT here -- their values are Scala keywords, so
    // a global entry would turn a future `val sant` into `val true`; they are scoped in perFileId below.
    "krona" -> "heads", "klave" -> "tails",
    // `morot` joins the ratified vego family (Gurka/Tomat are already global): it is a command-line
    // argument in lect-w02-codestruct's `scala run ... -- 2 morot gurka tomat` and its echo, where both
    // of its neighbours already render English. 3 occurrences corpus-wide, all this demo.
    "morot" -> "carrot",
    "Akademiker" -> "Academic", "Forskare" -> "Researcher", "IckeAkademiker" -> "NonAcademic",
    // lowercase val-name forms (Task 5 REPL: `val akademiker = new Academic(...)`) — same words as the classes
    // above, just lowercased per Scala val-naming convention — BR-ratified 2026-07-21.
    "akademiker" -> "academic", "forskare" -> "researcher",
    // one-off example identifiers surfaced by the #944 coverage sweep — BR-ratified 2026-07-19 (#942).
    "Examinerad" -> "Graduated",                                       // trait Graduated { val title: String }
    "kastaTärningTillsAllaUtfallUtomEtt" -> "rollDieUntilAllOutcomesExceptOne",
    "BaklängesHandler" -> "BackwardsHandler",
    // lect-w11-context's covariant-enum demo (`enum Toalett[+T]`): a toilet's occupancy, so Occupied/Vacant as
    // on a lavatory sign. GLOBAL, not perFileId: unlike Djur/Bur there is no context conflict to scope around
    // — the three tokens occur nowhere else in slides/ or compendium/, and the surrounding `enum`/`case` are
    // Scala keywords, which a token-exact rename cannot touch (no glossary key is a keyword).
    // Proposed 2026-08-30, pending BR ratification.
    "Toalett" -> "Toilet", "Upptagen" -> "Occupied", "Ledig" -> "Vacant",
    // ── chapter 1 (w01) example identifiers, from reading the built English compendium ──
    // GLOBAL for the same reason as the Toalett triple: each is a one-off demo name with no context
    // conflict, so scoping would only hide it from the file that reuses it. Occurrence counts checked
    // across slides/ and compendium/ before choosing global, per the rule ratified on #976.
    // Proposed 2026-09-30, pending BR ratification.
    "dubblera" -> "double",               // 6 sites: 3 each in lect-w01-intro and slides/simple/intro
    "gurklängd" -> "cucumberLength",      // 4 sites, w01 only; follows the ratified gurka -> cucumber
    "värdeSaknas" -> "valueMissing",      // 5 sites, w01-intro-exercise: the `def värdeSaknas = ()` Unit demo
    // `bokstavlig` occurs inside a BACKTICKED name: val `bokstavlig val` = 42, demonstrating that
    // backticks allow both a space and a keyword. Renaming the one token gives `literal val`, which keeps
    // that point intact -- `val` is a keyword and no glossary key is a keyword, so it cannot be renamed.
    "bokstavlig" -> "literal",
    // one demo, two weeks: w01-intro-exercise and lect-w02-codestruct both flip a coin, so a single
    // global entry is what keeps them saying the same thing.
    "singlaSlant" -> "flipCoin",
    // NOT renamed, though the sweep flagged it: `var monster = false` in w01-intro-exercise is already
    // the English word. Renaming for the sake of it would be churn.
    // NB: the ANIMAL cluster (Djur/Ko/Gris/Häst/väsnas/skapaDjur/bondgård) is NOT global — it lives in
    // `perFileId` scoped to w10-inheritance-exercise. `Djur` also occurs in lect-w11-context's generics demo
    // (class Katt/Hund extends Djur) where Katt/Hund aren't in the glossary; a global Djur->Animal rendered
    // `class Katt extends Animal` (mixed). w11 now carries its OWN scoped cluster (with Katt/Hund/Robothund),
    // so the fix for a mixed render is a per-file entry, never promoting this cluster to global.

    // ---- w02, arithmetic and code structure — BR-ratified 2026-10-11 (#993), global as proposed ----
    // `öka`/`minska` span w02 and w03, which is the whole reason #993 agreed the names once across weeks
    // rather than per chapter. `öka` is the single largest entry in the corpus: 31 logged fragments.
    "öka" -> "increase",
    "minska" -> "decrease",
    "heltal" -> "integer",
    "resten" -> "remainder",
    "jättestortIntervall" -> "hugeRange",
    "intervall" -> "range",
    "ettArgument" -> "oneArgument",
    "minParameter" -> "myParameter",
    "lokaltNamn" -> "localName",
    "summa" -> "sum",
    "sekvens" -> "sequence",
    "åsikter" -> "opinions",
    // `gurka1`/`gurka2`/`tomat1` are HELD, though #993 ratified gurka1/tomat1: they are not identifiers
    // at all. They occur only as string LITERALS and as the REPL's bare echo of them, so an id entry
    // renames the echo and cannot touch the input, and the slide contradicted itself:
    //     scala> val xs = Vector("gurka1","gurka2","tomat1")
    //     val xs: Vector[String] = Vector(cucumber1, cucumber2, tomato1)
    // That is precisely the reason BR held `Hej`/`hej`/`dej` in #993; the table did not notice it applies
    // here too. Uniformly Swedish is better than a transcript that disagrees with itself, so these wait
    // for the same decision. (The harvester never listed them as code identifiers either — consistent.)
    // NB `Hej`/`hej`/`dej` are deliberately NOT here. BR held them in #993 until perFileCodeStr exists,
    // because a global id rename reaches the echoed output of the w07 sorting slide (`Array(Hej, gurka,
    // hej)`) while the literals that produce it stay as they are — the #990 desync. The mechanism now
    // exists (#1003), but which English `hej` should have outside w11 is still open there.

    // ---- w03, functions — BR-ratified 2026-10-11 (#993), global as proposed ----
    "hemlis" -> "secret",
    "gissning" -> "guess",
    "gissat" -> "guessed",
    "gissaTalet" -> "guessTheNumber",
    "skrivLedtrådOmEjRätt" -> "writeHintIfNotRight",
    "inteRätt" -> "notRight",
    "ärRätt" -> "isRight",
    "tvåGånger" -> "twice",
    "fakultet" -> "factorial",
    // ── chapters 1-3, from Hans's reading list, where he supplied the English ──────────────────
    // All five are COINED example names, not ordinary Swedish words, and each is confined to one
    // exercise file -- `valdFärg` 2 occurrences in w01-intro-lab, the rest 2-6 in
    // w03-functions-exercise -- so global is safe and there is no prose to collide with.
    // `nöff` is the pig's snort, and w10 already ratifies that sound as `Oink`. No collision: that
    // entry is the SOUND as data (`"Nöffnöff"`), this one is a METHOD NAME, and the two live in
    // different demos. Hans's call. The method's own string is paired below so the name and what it
    // prints cannot drift -- its cache row currently says `nope`, a third spelling.
    "nöff" -> "oink",
    "valdFärg" -> "selectedColor",
    "ngtnamn" -> "someName",
    // the camel-case spelling of the same placeholder name, `given ngtNamn = 42` (w11-context-exercise:355)
    "ngtNamn" -> "someName",
    "bortkastad" -> "discarded",
    "bortkastad2" -> "discarded2",
    "görDettaTvåGånger" -> "doThisTwice",
    // `upprepa` -> `repeat` is ratified in #993 but deliberately NOT a global entry: it is a Kojo
    // command, not an example name of ours. lect-w03-functions builds its own version on the slide
    // titled "Hur fungerar egentligen `upprepa` i Kojo?", and w01-intro-lab uses it in Kojo code next to
    // `fram` and `höger`, which are not renamed. `repeat` IS Kojo's English name, so the rename would at
    // least compile — but it would leave the w01 lab reading `repeat(4): fram`, half of one command
    // vocabulary, and English Kojo needs `forward()` with parentheses, which a rename cannot add. Kojo
    // code is therefore clamped in the sources, and `upprepa` must stay out of the global map.
    // `matte` -> `myMath`, NOT `math`: BR's exception 2 in #993. In lect-w03-functions it names an
    // `object`, and `object math` would shadow the `scala.math` package that w01 teaches.
    "matte" -> "myMath",
    "tomParameterlista" -> "emptyParameterList",
    "ingenParameterlista" -> "noParameterList",
    "förnamn" -> "firstName",
    "efternamn" -> "lastName",
    "förnamnFörst" -> "firstNameFirst",
    "skrivNamn" -> "writeName",
    "hälsa" -> "greet",
    "hälsning" -> "greeting",
    "fleraAnrop" -> "severalCalls",
    "antal" -> "count",

    // ---- w04, objects and the bank account — BR-ratified 2026-10-11 (#993), global as proposed ----
    // Every key below was verified to be a real DECLARATION (val/var/def/object/class) before being
    // added, not merely a token the reading log saw in the pdf. Four names from the table failed that
    // test and are held at the end of this block.
    "saldo" -> "balance",
    // The w12 race-condition example backs `saldo` with a private field `_saldo`. `tok` (below) admits a
    // leading underscore as an identifier START char, so `_saldo` is ONE token and never matches `saldo`
    // -- the mirror read `def balance: Int = _saldo` with the field still Swedish. Same ratified decision,
    // second spelling, exactly as `GRATTIS! ` needed an entry apart from `GRATTIS!`.
    "_saldo" -> "_balance",
    "Bankkonto" -> "BankAccount",
    "mittBankkonto" -> "myBankAccount",
    "kontonr" -> "accountNo",
    // ── chapters 4-5, from Hans's reading list, where he supplied the English ──────────────────
    // Coined example names, each confined to lect-w04-objects (or w05-specifications for the last
    // two), so global is safe and there is no prose to collide with. `kontonr` above was already
    // here, as were `mittBankkonto` and `saldo`.
    "mittpaket" -> "mypackage",
    "mittLataObjekt" -> "myLazyObject",
    "storArray" -> "largeArray",
    "kanÄndrasMedTilldelning" -> "canBeChangedByAssignment",
    "fördröjdInit" -> "delayedInit",
    "befintligtNamn" -> "existingName",
    "nyttNamn" -> "newName",
    "exkluderaMig" -> "excludeMe",
    "ärTonåring" -> "isTeenager",
    "ärGammal" -> "isOld",
    "Singelpunkt" -> "PtSingleton",
    "ärSkuldsatt" -> "isInDebt",
    "bk1" -> "ba1",
    "bk2" -> "ba2",
    "skrikBaklänges" -> "shoutBackwards",
    "skrik" -> "shout",
    "baklänges" -> "backwards",
    "längd" -> "length",
    "polär" -> "polar",
    "polärForm" -> "polarForm",
    "vinkel" -> "angle",
    "evaluerasVidVarjeAnrop" -> "evaluatedOnEveryCall",
    "förAlltidSammaReferens" -> "alwaysTheSameReference",
    "ännuStörreArray" -> "evenBiggerArray",
    // `röd` is global; its partner `grön` is NOT — see perFileId below. kojo-commands.tex has a live
    // `\code|bakgrund2(grön,gul)|` next to its English twin `setBackgroundV(green, yellow)`, and a global
    // rename would rewrite the Swedish cell of that pair. `röd` appears in no Kojo code.
    "röd" -> "red",
    // the mole exercise (w04-objects-exercise). Its API is already English — mole, soil, tunnel, pos,
    // color — so only these six are Swedish.
    // ── w12 concurrency batch, ratified by BR on #993 ───────────────────────────────────────────
    // The bank-account race demo in w12-extra-exercise. `Bank` and `saldo` are already handled --
    // `Bank` is the same word in English and `_saldo`/`saldo` landed as `_balance`/`balance` in #1024.
    // `slösaSpara -> spendSave` is BR's wording: it keeps the Swedish pairing while the method body
    // (withdraw, sleep, deposit) is what explains the race.
    // Character names: `bamse` and `skutt` STAY Swedish -- they are Bamse and Skutt from the comic, so
    // they are names, not descriptions. `farmor` and `vargen` ARE descriptions, so they translate.
    // That asymmetry is deliberate and was BR's call.
    "Kund" -> "Customer",
    "SäkerBank" -> "SafeBank",
    "SäkerKund" -> "SafeCustomer",
    "sättIn" -> "deposit",
    "taUt" -> "withdraw",
    "slösaSpara" -> "spendSave",
    "farmor" -> "grandma",
    "vargen" -> "theWolf",
    "Mullvaden" -> "TheMole",
    "Masken" -> "TheWorm",
    "Underjorden" -> "TheUnderground",
    // The 3D follow-up task declares `object Underjorden3D`, a DIFFERENT token from `Underjorden`, so the
    // line above never reached it and the mirror kept `object Underjorden3D:` beside `object TheUnderground:`.
    "Underjorden3D" -> "TheUnderground3D",
    "ärMullvadsmat" -> "isMoleFood",
    "ärRaktUnderUppgången" -> "isStraightBelowTheExit",
    "djup" -> "depth",
    "rak" -> "straight",

    // ---- w05, classes, equality, specifications — BR-ratified 2026-10-11 (#993), global as proposed ----
    // Four of these are CONSTRUCTOR or CASE-CLASS PARAMETERS rather than val/def -- `harHår`,
    // `ärTillVänster`, `huvud1`, `kompis`. The rename pass reaches those (they are identifier tokens in
    // a code region), so they are in; they are called out because a declaration grep for val/var/def
    // alone would wrongly report them missing.
    "Rymdvarelse" -> "SpaceCreature",
    "Huvud" -> "Head",
    "huvud1" -> "head1",
    "huvud2" -> "head2",
    "harHår" -> "hasHair",
    "ärSkallig" -> "isBald",
    "ärTillVänster" -> "isOnTheLeft",
    // `Ben` -> `Leg` is ratified in #993, but in the six-questions list rather than in the w05 table
    // ("Ben: Leg, it is the anatomical one"), so it would have been missed by implementing the table
    // alone. Without it the creature read `case class Ben` beside `case class Head` with `ben1: Ben`
    // next to `huvud1: Head` -- the mixed family BR objected to as `Cat extends Djur`. `Arm`/`arm1`/
    // `arm2` need no entry: arm is the same word in both languages.
    "Ben" -> "Leg",
    "ben1" -> "leg1",
    "ben2" -> "leg2",
    // the equality ladder: eight separate classes, one per step of the argument. All eight confirmed to
    // exist as `class GurkaN` before being listed here.
    "Gurka1" -> "Cucumber1", "Gurka2" -> "Cucumber2", "Gurka3" -> "Cucumber3", "Gurka4" -> "Cucumber4",
    "Gurka5" -> "Cucumber5", "Gurka6" -> "Cucumber6", "Gurka7" -> "Cucumber7", "Gurka8" -> "Cucumber8",
    "kompis" -> "buddy",
    "kompisVikt" -> "buddyWeight",
    "Bil" -> "Car",
    // `vikt` is already global, but matching is per whole TOKEN, so the backing-field spellings need
    // their own entries.
    "_vikt" -> "_weight",
    "vikt_" -> "weight_",
    "visaHemlis" -> "showSecret",
    "jagSjälv" -> "myself",
    "sprängsSnart" -> "explodesSoon",
    "ärUng" -> "isYoung",

    // ---- w06, patterns, exceptions, equals, option — BR-ratified 2026-10-11 (#993), global ----
    "kanske" -> "maybe",
    "kanskePang" -> "maybeBang",
    "pang" -> "bang",
    "kanskeOk" -> "maybeOk",
    "annanKanske" -> "anotherMaybe",
    "merKanske" -> "moreMaybe",
    "ökaOmFinns" -> "increaseIfPresent",
    // `attempt`, not `try`: `try` is a keyword, so a demo named `def try` would not compile.
    "försök" -> "attempt",
    "meningen" -> "theMeaning",
    "ejMeningen" -> "notTheMeaning",
    "huvudstad" -> "capital",
    "trettonde" -> "thirteenth",
    // a PATTERN BINDING (`case vadsomhelst => ...`), which is an identifier token in a code region and
    // so is reached by the rename, even though it is neither a val nor a def.
    "vadsomhelst" -> "anything",
    // The animal pair, BR's exception 3 in #993: "yes, but please check them together with `Djur` ...
    // so no file ends up with `Cat extends Djur`". Checked, and it cannot happen:
    //   Hund/Katt occur in lect-w06-equals and lect-w11-context only;
    //   Djur occurs in w10-inheritance-exercise and lect-w11-context only;
    //   lect-w06-equals has NO Djur, so promoting these two cannot mix that file;
    //   lect-w11-context already scopes Katt->Cat and Hund->Dog in perFileId, i.e. the same values as
    //     these globals, which is the agreement he asked to verify. Its scoped entries stay: they also
    //     carry Djur and Robothund, which are not global.
    // `Djur` itself stays scoped. The table note observes that clamping w06 removes the reason the w10
    // and w11 clusters had to be scoped, but the standing comment above says never to promote that
    // cluster, so that is a separate decision rather than a side effect of this batch.
    "Hund" -> "Dog",
    "Katt" -> "Cat",
    // `björn` -> `bjorn` is ratified in #993's six-questions list ("use `bjorn` to keep it a name but
    // not requiring strange swedish char"), not in any chapter table, so implementing the tables alone
    // misses it -- the same recovery as `Ben` -> `Leg` in w05. It belongs to the w05 class demo, and is
    // here rather than in that batch only because it was found after w05 was pushed.
    // Without it lect-w05-classes rendered mixed, since `ålder` and `längd` are already global:
    //     scala> object Björn { var age = 54; val length = 178 }
    //     scala> val björn = new Person
    //     björn: Person = Person@7ae75ba6
    "björn" -> "bjorn",
    "Björn" -> "Bjorn",

    // ---- w07 + the w01 remainder — BR-ratified 2026-10-11 (#993). The last batch of that table. ----
    "registreraTärningskast" -> "registerDiceRoll",
    "udda" -> "odd",
    "omkrets" -> "circumference",
    "radie" -> "radius",          // a parameter of `def omkrets(radie: Double)`
    "frukt" -> "fruit",
    // the file-permission demo in the dod/OS lab. Live and reachable: both occurrences sit inside
    // \begin{Code}, which is in scalaCodeEnvs --
    //     (skydd)       (ägare)     (grupp)
    //     chmod skydd fil1 fil2 etc
    "skydd" -> "protection",
    "ägare" -> "owner",
    "grupp" -> "group",
    // two of BR's six answered questions in #993. (`björn` and `Ben` are above; `loop` and `veg` he
    // asked to leave alone, so they appear nowhere.)
    "funkis" -> "funval",
    // `typ` -> `kind` is NOT global: see perFileId below. It was global when #1010 shipped, on a claim
    // that it was reachable in exactly one place. That claim was wrong -- the check behind it looked at
    // inline \code{} spans and `val typ` declarations, and never at Code ENVIRONMENTS, where
    // lect-w08-matrices has the syntax template `xs: typ??? = värde???` six times. A global entry
    // rendered that `xs: kind??? = värde???`, and in a declaration skeleton the placeholder means Type.
    // HELD from the w07 table, none of them reachable as identifiers:
    //   `nollor`   -- only inside a code COMMENT, `val result = ??? /* Array med 6 nollor */`
    //   `slumptal` -- a KOJO command (`\code|slumptal(100)|`) with no Scala declaration anywhere
    //   `dra`      -- lab pseudocode in prose, "dra slumptal $r$ så att $0 <= r <= i$"
    // `fyll` is ratified too but is SCOPED rather than global -- see perFileId below.
    // HELD, all three for the same reason as `tryck` in w04: they are COMMENT text, which renderCodeIds
    // copies verbatim, so an entry would change nothing anywhere.
    //   `syns`                             -- only in `def visaHemlis = Y.y  // y syns i X`
    //   `referenslikhetstest`, `olika`     -- only in `scala> v1 eq v2  //referenslikhetstest: olika instanser`
    // The table's counts come from the reading log, which reads the rendered pdf, where a comment looks
    // exactly like code. The same will be true of entries in the w06 and w07 tables.
    // The tuple-demo trio. These look like the `gurka1` trap -- string literal plus the REPL's bare echo
    // of it -- but the mirror says otherwise, and the mirror is the thing to believe: the LITERALS are
    // already translated by the code cache (rows 1344 `Ålder->Age` and 555 `Längd->Length`), so before
    // this batch the slide read
    //        scala> Vector("Age" -> 42, "Length" -> 178, "Vikt" -> 65)
    //                Vector((Ålder,42), (Längd,178), (Vikt,65))
    // -- English going in, Swedish coming out. Here the id entry is the MISSING HALF, not the hazard.
    // `Vikt` has no cache row, so it also needs the whole-literal codeStr entry added above, or it would
    // be the only one of the three left mismatched.
    "Längd" -> "Length",
    "Vikt" -> "Weight",
    "Ålder" -> "Age",
    // HELD: `tryck` occurs only inside code COMMENTS (`scala> öka.   // tryck TAB`), which renderCodeIds
    // copies verbatim, so the entry would change nothing anywhere.
  )
  // string / comment inner text (longest first so a prefix doesn't pre-empt). exact substring replace.
  val str: Seq[(String, String)] = Seq(
    "gurka är gott ibland..." -> "cucumber is tasty sometimes...",
    // NB: the vego example-file knowledge strings (Skållas.->Blanched., Skalas med skalare., Antal
    // skördade/ätvärda grönsaker:) moved to Overrides.scala — whole-unit match, resolved via Code.translate
    // for the mirrored example files (PR #943 review). Keep only slide-clamp result strings here.
    // lect-w10-extends output/string data (ratified in session, pending BR confirmation). Applied everywhere in a span, so they
    // cover both the string literal and the REPL echo (e.g. `println(" Städa Städa")` + `... Städa Städa`).
    "Det går precis lika bra med selleri!" -> "Celery works just as well!",
    "kan kanske också funka med en betongpelare" -> "could maybe also work with a concrete pillar",
    "Error: p är ej student; program saknas" -> "Error: p is not a student; program missing",
    "Städa" -> "Clean", "Prata" -> "Talk", "hej" -> "hi",
    // lect-w06-matching result/prompt strings — ratified in session, pending BR confirmation. `$`-interpolation fragments kept;
    // sortBy(-length) ensures longer strings (e.g. "inte gott :(") replace before shorter ("gott").
    "livets mening är funnen: " -> "the meaning of life is found: ",
    "en rutten gurka som väger " -> "a rotten cucumber weighing ",
    "exakt två grönsaker: " -> "exactly two vegetables: ",
    "exakt en grönsak: " -> "exactly one vegetable: ",
    " och sedan svansen: " -> " and then the tail: ",
    "smakar bakvänt: " -> "tastes backwards: ",
    "tom grönsaksvektor" -> "empty vegetable vector",
    "okänd grönsak: " -> "unknown vegetable: ",
    "fattas mening: " -> "missing meaning: ",
    "Ange en grönsak" -> "Enter a vegetable",
    "ganska gott..." -> "quite tasty...",
    "mindre gott..." -> "less tasty...",
    "gott ibland!" -> "tasty sometimes!",
    "inte gott :(" -> "not tasty :(",
    "gott, väger " -> "tasty, weighs ",
    "först en " -> "first one ",
    "jättegott!" -> "very tasty!",
    "inte gott" -> "not tasty",
    "gott!" -> "tasty!",
    "inte " -> "not ",
    " är " -> " is ",
    "gott" -> "tasty",
  ).sortBy(-_._1.length)

  // WHOLE-literal code-string translations, applied by renderCodeIds INSIDE string literals (both the mirror's
  // inline-.tex pass and example .scala go through renderCodeIds). EXACT full-content match only — never a
  // substring — so nothing half-translates (the failure mode that keeps `str` out of renderCodeIds). Use for
  // ratified string DATA that must be English but isn't reachable via Code.translate/Overrides (inline .tex
  // code never runs Code.translate). Keyed on the literal's inner text (no quotes).
  val codeStr: Map[String, String] = Map(
    // `najs` is Swedish slang for "nice". BR already ratified the English himself, in a clamp at
    // lect-w05-case-classes:40 — `\ifswedish najs toString\else nice toString\fi` — so this only makes
    // the w05-classes slide agree with the one next door. Paired with the perFileId `najs` entry below:
    // the literal is printed by the code, and the REPL echoes it back BARE on the following line.
    "najs toString" -> "nice toString",
    // TryCatch.java and the Scala listing in w06-patterns-exercise print these two, so they are the
    // same parallel-example shape as the Match/Switch default branch in this PR. No cache row exists
    // for either: neither has åäö nor a stopword, so swedishish never offered them. codeStr has no
    // such gate, which is why a string literal is reachable where a comment in the same file is not.
    // The gott family, which recurs across the whole match/switch teaching sequence: the Scala
    // versions in lect-w06-matching (6.1.7) and the three Java copies in examples/match/ -- Switch,
    // SwitchForgotBreak and SwitchNoBreak (J.1.12, J.1.14). These are the SHORT variant of the demo,
    // bare "gott!" rather than "gurka är gott!", so the cache rows for the long form never reach them.
    // TASTY, not "good" (BR on #993): `gott` describes FOOD here, and the ratified wording is already
    // in this file -- the `str` list a few lines above says "quite tasty..." / "less tasty..." /
    // "tasty!", and the hand-written English clamps in lect-w06-matching:168-171 say the same. My
    // first version said "good", which contradicted both from thirty lines away in the same map file.
    "gott!" -> "tasty!",
    "ganska gott..." -> "quite tasty...",
    "mindre gott..." -> "less tasty...",
    // SwitchNoBreak.java:17 writes this one literal with a LEADING SPACE -- `println(" mindre
    // gott...")` -- where its two siblings write it without. codeStr matches a whole literal exactly,
    // so the entry above misses it and that line alone stayed Swedish in the built English pdf. Same
    // reason the dice demo needs both `"GRATTIS! "` and `"GRATTIS!"` above.
    // The space is carried into the English rather than removed from the Swedish: SwitchNoBreak is the
    // fall-through demo, where all three branches print, and a space that might be there on purpose to
    // mark that is not something a translation pass should quietly drop. Worth asking BR whether it is
    // deliberate; if not, deleting it from the .java makes this entry unnecessary.
    " mindre gott..." -> " less tasty...",
    "Skyddad division!" -> "Protected division!",
    "Oskyddad division!" -> "Unprotected division!",
    // The block passed to `doThisTwice` prints it, w03-functions-exercise:650. No cache row exists:
    // `goddag` has neither åäö nor a stopword, so `swedishish` never offered it. codeStr has no such
    // gate, which is why the literal is reachable here when a cache row could never have been made.
    // PAIRED with the `goddag` entry in the `id` map: this one translates the literal the code prints,
    // that one the two bare lines the REPL echoes back underneath it. Half of the pair alone leaves the
    // transcript printing `good day` above output reading `goddag`, which is the #990/#1023 desync.
    "goddag" -> "good day",
    // `selleri` is GLOBAL rather than scoped, and the scoping was my mistake: the first version only
    // looked at *.tex and so missed compendium/examples/Switch.java and Match.scala, where
    // `String favorite = "selleri"` is the input the whole demo prints about. codeStr matches WHOLE
    // literals, so this cannot reach lect-w10-extends, whose `s"Det går precis lika bra med selleri!"`
    // is a longer literal an Overrides entry already renders "Celery works just as well!".
    "selleri" -> "celery",
    // The string `def oink` returns, `"nöff " * x`. PAIRED with the `nöff` -> `oink` id entry above:
    // one renames the method, this one the literal it prints, and half the pair leaves a method called
    // `oink` printing something else. Trailing space is part of the literal. The entry has to be here
    // rather than left to the cache, which renders it `nope` (translate-code-cache.tsv:1109).
    // `oink` not `nuff` (BR on #993), matching the ratified `Nöffnöff` -> `Oink oink` below --
    // which is the entry I should have followed in the first place instead of coining `nuff`.
    "nöff " -> "oink ",
    // The Scanner demo's INPUT literal, lect-wjava-body:1238. codeStr matches a whole literal, and
    // this one is `hej 42 42.0   42 slut` rather than a bare `hej`, so the global `"hej" -> "hi"`
    // entry never touches it. Without this the slide reads `Scanner("hej 42 42.0   42 slut")` above
    // an output ending `end` -- an input disagreeing with its own echo.
    // `end` here, NOT the `until` used for Range(start, slut). Two reasons, both BR's on #993:
    // there `slut` is the end-bound parameter, which Scala's own api spells `until`, while here it
    // is just the last word of sample input text; and `end` is a soft keyword in the .cls
    // morekeywords list, so it renders bold purple in a Code env -- but NOT here, because the REPL
    // environment sets `language=,otherkeywords={}` in both .cls files and highlights nothing.
    // Spacing copied exactly: three spaces before the last 42, which is what makes hasNextInt
    // answer false and then true as the demo walks the input.
    "hej 42 42.0   42 slut" -> "hi 42 42.0   42 end",
    // the gurka/tomat PRINT demos, whose output is already English and whose code is not.
    // `gurka` and `tomat` are ratified ids, so the bare words a transcript echoes are renamed,
    // but an id never enters a string literal -- so two slides show Swedish code above English
    // output. lect-w03-functions' `upprepa` control structure has `print(" gurka")` /
    // `print(" tomat")` directly above a transcript reading `cucumber cucumber tomato ...`, and
    // lect-w02-codestruct's Range loops have `print(s" gurka $i")` answered by ` cucumber 0
    // cucumber 1 ...`. Four separate keys because codeStr matches a WHOLE literal and these are
    // four distinct ones; the leading space is part of each. The `$i` is copied through
    // unchanged, since a codeStr hit replaces the literal wholesale and skips renameInterp.
    " gurka" -> " cucumber",
    " tomat" -> " tomato",
    " gurka $i" -> " cucumber $i",
    " tomat $i" -> " tomato $i",
    // ANIMAL cluster onomatopoeia (w10-inheritance-exercise Task 3) — BR-ratified 2026-07-20: English sounds.
    "Muuuuuuu" -> "Mooooo", "Nöffnöff" -> "Oink oink", "Gnääääägg" -> "Neigh",
    // PERSON: the researcher's title value (Task 5 REPL: new Researcher(..., "Doktorand")) — BR-ratified 2026-07-21.
    "Doktorand" -> "PhD student",
    // the quoted half of the `Finkodare` pair above: `scala> val e = "Finkodare"`
    "Finkodare" -> "Finecoder",
    // The name-printing demo (w03-functions-exercise REPL ~500, lect-w03-functions 168-172). These are here
    // and NOT in the code cache because the cache cannot reach them: `Code.piece` only offers a string to the
    // translator when `swedishish` holds, and neither literal has åäö while `Namn` is not in
    // `Code.swedishWords` -- so no cache row for them can ever fire. `codeStr` is consulted in `copyStr`
    // inside renderCodeIds, which runs BEFORE Code.translate and has no Swedish-detection gate at all.
    // Keys are the PRE-rename literals (copyStr looks up rawInner), so the values must spell the ratified
    // identifiers themselves -- a codeStr hit skips renameInterp.
    "Namn: $efternamn, $förnamn" -> "Name: $lastName, $firstName",
    "Namn:" -> "Name:",
    // w01 solutions (1.3.1). Each literal is printed by code AND quoted back as bare text in the worked
    // solution, so each needs a codeStr entry here and an id entry for the bare form -- translate one
    // side only and the solution stops matching the code it solves. `krona`/`klave` are the two FACES of
    // a coin; the model had read `krona` as the Scandinavian currency and emitted "krone", so code and
    // answer disagreed twice over. `TRE` gets no id entry: it has no bare occurrence anywhere.
    "TRE" -> "THREE",
    "sant" -> "true",
    "falskt" -> "false",
    "krona" -> "heads",
    "klave" -> "tails",
    // w01's if/while/for demos print these and the REPL echoes them back bare. The echo was ALREADY
    // English -- `gurka`/`tomat` are ratified identifiers and the id map reaches bare output -- while the
    // literals producing it were not, so the page showed `println("gurka")` above output saying
    // `cucumber`. Same pair, different map: one renames tokens, this one whole literals.
    "gurka" -> "cucumber",
    "tomat" -> "tomato",
    "gurka nr $i" -> "cucumber nr $i",
    " gurka " -> " cucumber ",
    // task 21's remaining values. Whole-literal keys, so the ~50 PROSE occurrences of `gott` are not
    // reachable from here at all. `tasty` and not `good` (BR on #993): this is food, and the `str`
    // list in this same file has used tasty throughout all along.
    //
    // BOTH branches of the expression, and the second one is the point. `str` already carries
    // `"inte gott" -> "not tasty"` fifty lines above, and I first assumed that covered the `else`.
    // It does not -- `str` never reaches a whole literal inside a code env -- so with only `gott`
    // here the build fell through to a cache row and printed
    //     scala> if vegetable == "tomato" then "tasty" else "not good"
    //     res0: String = not tasty
    // in w01-intro-exercise.tex:1074-1075: the expression and the REPL's own echo of its result,
    // two lines apart, disagreeing about one Swedish phrase. The echo is bare text and reached by
    // the perFileId `gott`/`inte` entries below; only a whole-literal key reaches the `else`.
    "gott" -> "tasty",
    "inte gott" -> "not tasty",
    "banan" -> "banana",
    // w06's exception demo, paired with the scoped id entries in perFileId: these are the quoted
    // literals the code throws and prints, those are the bare words the REPL echoes back.
    // LOVESTORM, not "storm wind" (BR on #993). `Fångad av en stormvind` is the 1991 Eurovision
    // winner, and the song's own English title is "Captured by a Lovestorm" -- so this is a
    // TRANSLATED TITLE, not a compound noun to be rendered literally, and the joke survives only if
    // the English uses the title the song actually has. Lower case in the literal because it is the
    // exception's message, mid-sentence.
    // Two spellings: the slides throw `Exception("stormvind")`, w06-patterns-exercise throws
    // `Exception("stormvind!")`. codeStr matches a whole literal, so each needs its own entry --
    // the same reason the dice demo needs both `"GRATTIS! "` and `"GRATTIS!"`.
    "stormvind" -> "lovestorm",
    "stormvind!" -> "lovestorm!",
    "Fångad av en " -> "Captured by a ",
    "akta dig!!!" -> "watch out!!!",
    // ── the Sten-Sax-Påse game and its solutions (w02-programs-exercise, echoed in w04, w07) ──
    // The English build renders this cluster HALF translated and one word wrong. `Påse` and `Ingen`
    // have åäö or are stopwords, so Code.swedishish offered them and the cache answered; `Sten`,
    // `Sax`, `Datorn` and `Du` have neither, were never offered, and stayed Swedish. The result is
    // `choices(user) == "Sten" && choices(computer) == "Baggage"`.
    //
    // `Påse` is the paper of rock-paper-scissors, not luggage: the cache row `Påse -> Baggage`
    // (translate-code-cache.tsv:587) translated the everyday word out of context. That row is deleted
    // in this change, because with a codeStr entry the literal is rewritten before Code.translate ever
    // sees it, so the row is unreachable -- and a wrong row left lying about is a landmine.
    //
    // The English is NOT invented here. BR's own doc comment two lines above the function already
    // renders `/** Should return "You", "Computer", or "None" */`, so the code is simply made to agree
    // with the comment that documents it. Choosing "The computer" would have desynced them again.
    //
    // codeStr matches a WHOLE literal, so these reach the game's strings and nothing else: every
    // whole-literal `Datorn`, `Du` and `Ingen` in the corpus is in this one file, and all nine
    // `Sten`/`Påse`/`Sax` are this same game in w02, w04, w07 and old-objects. NB `Ingen` also exists
    // in the `id` map as the MAYBE cluster's case name (-> `Empty`); different map, different thing,
    // and they cannot collide because `id` never enters a string literal.
    "Sten" -> "Rock", "Påse" -> "Paper", "Sax" -> "Scissors",
    "Datorn" -> "The computer", "Du" -> "You", "Ingen" -> "Nobody",
    // The hangman examples' score line (compendium/examples/scalajava/). `Felgissningar` has no åäö
    // and is not a stopword, so Code.swedishish never offered it and no cache row exists; these are
    // string literals, which is codeStr's case. THREE entries for one phrase because codeStr matches a
    // whole literal and the three programs write it three ways -- Hangman.java with a leading \n,
    // hangman1.scala without, hangman2.scala as an interpolated string carrying $bad and \t. The
    // interpolated value must respell its own `$bad`, since a codeStr hit skips renameInterp.
    "\\nFelgissningar: " -> "\\nIncorrect guesses: ",
    "Felgissningar: " -> "Incorrect guesses: ",
    "\\nFelgissningar: $bad\\t" -> "\\nIncorrect guesses: $bad\\t",
    // w04-objects-exercise's lazy-val demo prints this, and the REPL comments beside it ALREADY say
    // "now!" (lines 313 and 324: `// first when we use zzz "now!" is written`) because a comment is
    // swedishish-gated text the cache could reach, while the literal is not. So the page documents
    // output the code does not produce. One entry fixes both the four `println("nu!")` sites and the
    // three prose references `\code{"nu!"}`, since renderCodeIds treats inline \code as a code region
    // and codeStr matches the whole literal inside it. Only occurrences are this demo, in
    // w04-objects-exercise and its old- twin.
    "nu!" -> "now!",
    // w05-classes-exercise Tasks 13-14, `require(vikt >= 0, "negativ vikt: " + vikt)`. Here and not in
    // Overrides because the literal is NOT reachable from there: it has no åäö and no Swedish stopword,
    // so Code.swedishish never offers it (no cache row exists for it either), and inline .tex code envs
    // do not pass `alsoTranslate`. codeStr has no swedishish gate, which is exactly what this needs.
    // NOTE the TRAILING SPACE, which is part of the literal and therefore part of the exact-match key.
    "negativ vikt: " -> "negative weight: ",
    // w01's dice and highscore demos, plus the same GRATTIS in lect-w02-codestruct and lect-wjava-body.
    // Global rather than scoped: the word spans three files and means one thing, like the animal sounds
    // above. Both spellings are needed because codeStr matches a WHOLE literal exactly -- the dice loop
    // writes `print("GRATTIS! ")` with a trailing space, the highscore one `"GRATTIS!"` without.
    // `GE INTE UPP!` was not merely untranslated: the code cache rendered it "DO NOT PANIC!", which is
    // a different sentence (Ge inte upp = do not give up). That cache row is corrected here too, so the
    // two layers agree: Code envs read the cache, inline \code{} reads this map, and the w01 highscore
    // task has the string in BOTH -- prose instruction and model solution must not diverge.
    // Safe as whole-literal data: the only unquoted occurrence in the corpus is Swedish PROSE, not a
    // transcript echo, so there is no input/output pair to desync (the trap that holds `hej` and
    // `gurka1`).
    "GRATTIS! " -> "CONGRATULATIONS! ",
    "GRATTIS!" -> "CONGRATULATIONS!",
    "REKORD!" -> "NEW RECORD!",
    "GE INTE UPP!" -> "DON'T GIVE UP!",
    // w04's tuple demo keys the pair on a literal and echoes it bare. `Ålder` and `Längd` already have
    // code-cache rows that translate the literal; `Vikt` does not, so without this entry it would be the
    // one of the three whose literal stayed Swedish while its echo turned English.
    "Vikt" -> "Weight",
    // lect-w11-context string DATA (proposed 2026-08-30, pending BR ratification). Exact whole-literal keys,
    // so a key here can only match a literal that IS that text and can never misfire inside a longer string
    // the way a `str` substring would.
    // `hej` STAYS GLOBAL for now, though #990 asks for it to be scoped to lect-w11-context once
    // perFileCodeStr exists (which it now does, below). Scoping it does not do what that instruction
    // expects, and removing it changes ten files that are nothing to do with w11 — measured, not feared:
    //   * w07 does not go back to one vocabulary. The literal is then claimed by the code cache
    //     (translate-code-cache.tsv `hej -> hello`), a pass that runs AFTER renderCodeIds, so the slide
    //     reads `xs.add("hello")` answered by `Buffer(hej)` — the same desync, a different word. An
    //     identity entry here cannot block it; that was tried and changed nothing.
    //   * This entry is also masking a corpus-wide disagreement. The code cache holds ~14 `hej…` rows
    //     that render it `hello` AND `hey` (`hej! -> hello!`, `hej lazy val -> hey lazy val`), so with
    //     this line gone, ten mirror files move off `hi` — e.g. w02's `print "hej"` becomes
    //     `print "hello"`.
    // Which English `hej` should have outside w11 is therefore a vocabulary decision across those files,
    // not a scoping detail, and it is asked separately in #990.
    "hej" -> "hi",
    // the ssh-keygen comment in w09-setmap-lab-dod.tex:131, the only occurrence in the corpus
    "valfri kommentar" -> "any comment",
    // the other lect-w11-context strings moved to perFileCodeStr below, where they belong: each occurs
    // in that file and nowhere else, so scoping them changes no English anywhere and gives the new
    // mechanism a real user instead of a placeholder.
  )

  private val tok: Regex = "[A-Za-zÅÄÖåäö_][A-Za-z0-9ÅÄÖåäö_]*".r
  // `extra` (a per-file override map) wins over the global id, so a file with a context conflict can deviate.
  private def renameAll(span: String, extra: Map[String, String]): String =
    tok.replaceAllIn(span, m => Regex.quoteReplacement(extra.getOrElse(m.matched, id.getOrElse(m.matched, m.matched))))

  /** id rename + `str` replace over the WHOLE span (incl. inside string literals). CONTEXT-SCOPED: only for
    * the slide clamps (apply-b0d), where the `str` list is ratified per file. NOT for corpus-wide use —
    * `str` is a bare substring replace that half-translates partial-coverage strings and misfires on short
    * keys ("Städa toaletter" -> "Clean toaletter", "hej" in "hejsan"). */
  def render(span: String): String =
    renameAll(str.foldLeft(span) { case (acc, (sv, en)) => acc.replace(sv, en) }, Map.empty)

  /** Token-exact IDENTIFIER rename applied ONLY in code regions; //, /* */ comments and char literals are copied
    * VERBATIM. String literals are copied verbatim TOO, except: a WHOLE-literal `codeStr` exact match is
    * translated, and s/f-interpolation bodies get identifier renames. For mirrored example .scala/.java, other
    * Swedish strings/comments are left for Code.translate + Overrides (a knowledge string like "Skållas."->
    * "Blanched." resolves via Overrides; nothing half-translates). No bare-substring `str` replace here. */
  def renderCodeIds(s: String, extraId: Map[String, String] = Map.empty,
      extraStr: Map[String, String] = Map.empty): String =
    val out = new StringBuilder; val code = new StringBuilder; var i = 0; val n = s.length
    // per-file whole-literal strings win over the global ones, exactly as extraId wins over id
    val strMap = if extraStr.isEmpty then codeStr else codeStr ++ extraStr
    def flush(): Unit = if code.nonEmpty then { out ++= renameAll(code.toString, extraId); code.clear() }
    def copyChar(): Unit = // copy a '...' char literal verbatim (handles \-escapes); never interpolated
      out += s(i); i += 1
      while i < n && s(i) != '\'' do { if s(i)=='\\' && i+1 < n then { out += s(i); i += 1 }; if i < n then { out += s(i); i += 1 } }
      if i < n then { out += s(i); i += 1 }
    // an interpolator prefix (s"…"/f"…"/raw"…") is any identifier char immediately before the opening quote.
    def isInterp: Boolean = out.nonEmpty && (out.last.isLetterOrDigit || out.last == '_')
    // rename identifiers inside an s/f-interpolator body (no quotes): ${…} and $ident are CODE references,
    // renamed via renameAll; `$$` (escaped literal $) and plain text stay verbatim; `\x` escapes are copied
    // as-is (so a `\$` never triggers interpolation).
    def renameInterp(body: String): String =
      val b = new StringBuilder; var j = 0; val m = body.length
      while j < m do
        val c = body(j)
        if c == '\\' && j+1 < m then { b += c; j += 1; b += body(j); j += 1 }
        else if c == '$' && j+1 < m && body(j+1) == '$' then { b ++= "$$"; j += 2 }
        else if c == '$' && j+1 < m && body(j+1) == '{' then
          b ++= "${"; j += 2; val st = j; var d = 1
          while j < m && d > 0 do { val ch = body(j); if ch=='{' then d += 1 else if ch=='}' then d -= 1; if d > 0 then j += 1 }
          b ++= renameAll(body.substring(st, j), extraId); if j < m then { b += '}'; j += 1 }
        else if c == '$' && j+1 < m && (body(j+1).isLetter || body(j+1) == '_') then
          b += '$'; j += 1; val st = j
          while j < m && (body(j).isLetterOrDigit || body(j) == '_') do j += 1
          b ++= renameAll(body.substring(st, j), extraId)
        else { b += c; j += 1 }
      b.toString
    // copy a "…" or \"\"\"…\"\"\" literal. Precedence: (1) a WHOLE-literal `codeStr` exact match wins (ratified
    // string DATA, e.g. the animal sounds); (2) inside an s/f-interpolator, RENAME identifiers in ${…}/$ident
    // (leaving them Swedish breaks compilation, e.g. s"${p.namn}" after namn->name); (3) otherwise verbatim.
    def copyStr(triple: Boolean, interp: Boolean): Unit =
      val open = if triple then "\"\"\"" else "\""
      out ++= open; i += open.length
      val start = i
      def atClose: Boolean = if triple then i+2 < n && s(i)=='"' && s(i+1)=='"' && s(i+2)=='"' else i < n && s(i)=='"'
      while i < n && !atClose do { if !triple && s(i)=='\\' && i+1 < n then i += 2 else i += 1 }
      val rawInner = s.substring(start, i)                 // literal content, verbatim (escapes preserved)
      strMap.get(rawInner) match
        case Some(en) => out ++= en
        case None     => out ++= (if interp then renameInterp(rawInner) else rawInner)
      if triple then { if i+2 < n then { out ++= "\"\"\""; i += 3 } else while i < n do { out += s(i); i += 1 } }
      else if i < n then { out += '"'; i += 1 }
    while i < n do
      val c = s(i)
      if c == '/' && i+1 < n && s(i+1) == '/' then { flush(); while i < n && s(i) != '\n' do { out += s(i); i += 1 } }
      else if c == '/' && i+1 < n && s(i+1) == '*' then
        flush(); out ++= "/*"; i += 2
        while i+1 < n && !(s(i)=='*'&&s(i+1)=='/') do { out += s(i); i += 1 }
        if i+1 < n then { out ++= "*/"; i += 2 } else while i < n do { out += s(i); i += 1 }
      else if c == '"' && i+2 < n && s(i+1)=='"' && s(i+2)=='"' then { flush(); copyStr(true, isInterp) }
      else if c == '"' then { flush(); copyStr(false, isInterp) }
      // Only a REAL char literal is copied verbatim. See Code.charLiteralEnd: `'x'`, `'\n'`,
      // `'A'` and nothing longer. A bare apostrophe -- `Namnet 'Kim Finkodare' har ...` in
      // w01-intro-exercise:1358, or an English `don't` -- used to open a span that swallowed text to
      // the next quote, so no rename could reach inside. That is how `Finkodare` stayed Swedish in
      // the printed count sentence while the same name renamed fine in the literal three lines above
      // and in the bare echo below: a half-rename, one person under two names on one page.
      else if c == '\'' && Code.charLiteralEnd(s, i) > 0 then { flush(); copyChar() }
      else { code += c; i += 1 }
    flush()
    out.toString
  def touches(span: String): Boolean =
    tok.findAllIn(span).exists(id.contains) || str.exists((sv, _) => span.contains(sv))

  // ---- per-file deviations for the mirror's inline-.tex Scala-code pass (#944/#947) ----
  // A mirror-relative path (e.g. "compendium/modules/w10-kojo-lab.tex") containing a key gets that map
  // MERGED OVER the global id (override wins). Use for a context conflict — e.g. a colour enum where `Färg`
  // must be `Colour` (not the global `Färg->Suit` for cards). Slide files with hand `\ifswedish` clamps
  // need nothing here (their clamps are masked verbatim, so the mirror pass leaves them alone).
  val perFileId: Map[String, Map[String, String]] = Map(
    // The w08 matrices REPL exercises leave the answers as placeholders, `res0: typ??? värde???`,
    // which printed Swedish in English. Marker probe via renderCodeIds: exactly the ten placeholder
    // lines, lect-w08-matrices:241-298, and nothing else in the file.
    "lect-w08-matrices" -> Map("typ" -> "type", "värde" -> "value"),
    // ⚠ SCOPED, NOT GLOBAL, and that is the whole point of this entry. `ofta` and `ibland` are
    // ordinary Swedish adverbs ("often", "sometimes") and occur as PROSE about 148 and 49 times across
    // the corpus. `def ofta` / `def ibland` exist in exactly ONE file, this one, where they are the
    // two helper functions that start threads. A global entry would rewrite the adverb everywhere it
    // appears in a code environment. Ratified scoped by BR on #993.
    "w12-extra-exercise" -> Map("ofta" -> "often", "ibland" -> "sometimes",
      // The Future download task (w12-extra-exercise:1179-1219): `ladda` loads a page,
      // `slöladda` loads it through a delaying site, `seg` (sluggish) is one slow load, and
      // `laddningar` is the vector of ten. Scoped for the same reason as above: `ladda`, `seg`
      // and `laddningar` are ordinary Swedish words; a marker probe finds them only in that task
      // and in the prose naming `laddningar` (:1176).
      "ladda" -> "load", "slöladda" -> "slowLoad", "seg" -> "slow", "laddningar" -> "loads"),
    // The bare half of the `najs toString` pair: `val p: Person = najs toString` is the REPL echoing
    // the literal back, and an unquoted echo is only reachable by the id map. SCOPED, not global,
    // because `najs` also appears in lect-w07-enums at `val res0: String = najs` -- and that line is a
    // bug in the SWEDISH source, which feeds `Veg.Tomato("nice")` and then echoes `najs`. Renaming it
    // here would quietly paper over a source defect that should be fixed on the Swedish side.
    // The chapter 5 class template and its demos, MERGED into this one entry (a second
    // "lect-w05-classes" key would be silently discarded). Approved by Hans 2026-12-10:
    // `class Klassnamn(parametrar){ medlemmar }` and the 5.1.7 example with attribut1..4, metod
    // and instansReferens; `fem1`/`fem2` in the Mutant exercise; and the InitBug demos, where
    // `val HEJ = hej.toUpperCase` printed `val HEJ = hi.toUpperCase` beside `hej1`/`hej2`.
    // Every one of these is scoped: `metod`, `parametrar` and `medlemmar` are ordinary words.
    "lect-w05-classes" -> Map("najs" -> "nice", "hej" -> "hi",
      "Klassnamn" -> "ClassName", "parametrar" -> "parameters", "medlemmar" -> "members",
      "attribut1" -> "attribute1", "attribut2" -> "attribute2", "attribut3" -> "attribute3",
      "attribut4" -> "attribute4", "metod" -> "method", "instansReferens" -> "instanceReference",
      "fem1" -> "five1", "fem2" -> "five2", "HEJ" -> "HI", "hej1" -> "hi1", "hej2" -> "hi2"),
    // "fem gurkor är fler än fyra tomater" -- the sliding-window demo's sample sentence, and the
    // ECHO half of the literal entry in perFileCodeStr below. The English build read it as
    // nonsense: the literal said `Vector("fem", "gurkor", "is", "fler", "than", "fyra",
    // "tomater")`, because `är` and `än` are whole literals the cache could reach and the other
    // five words are not, while the echo under it said `Vector(fem, cucumbers, är, fler, än,
    // fyra, tomater)`, renaming a DIFFERENT word. One sentence, three vocabularies.
    // Safe to take whole: every code-region hit of all seven words in this file is this one
    // sentence (checked by printing the lines renderCodeIds would touch, not by counting them),
    // and the demo is structural -- sliding(2), sliding(3) and an adjacency Map -- so no letter
    // or word count is quoted that translating could falsify. The element count stays 7.
    // SCOPED, because `är`, `än`, `fler` and `fem` are ordinary Swedish words: elsewhere in code
    // regions they sit in pseudocode prose (`\Output{... om $xs$ är tom}`), in program output
    // (`Summan av de 1000 första talen är: 500500`) and in w07's `val fem = new Mutant(5)`.
    // The ants-and-elephants twin of this sentence is in the lect-w09-collections entry below;
    // there only the echo half is needed, because that literal is one string the cache translates.
    "w09-setmap-exercise" -> Map(
      "fem" -> "five", "gurkor" -> "cucumbers", "är" -> "are", "fler" -> "more",
      "än" -> "than", "fyra" -> "four", "tomater" -> "tomatoes",
      // The rest of this file's demos, approved by Hans 2026-12-10 as one family; their string
      // literals are in Overrides.scala ("w09-setmap-exercise and the place names" block).
      // `capitals`, not the global `capital`: task 6's solution declares `def capital(key: String)
      // = huvudstad(indexOf(key))._2`, so the global rename made the function call itself.
      "huvudstad" -> "capitals",
      // task 5: the bare REPL echo `(Skåne,Lund)`, whose quoted input the code cache renders "Scania"
      "härBorJag" -> "whereILive", "Skåne" -> "Scania",
      "telnr" -> "phoneNumbers",
      // task 4: `val hej = "hej hej hemskt mycket hej"`; the literal is an Override (3 unique words)
      "hej" -> "hi",
      // task 11b's prose `Source.fromFile(filnamn, teckenkodning)`
      "filnamn" -> "fileName", "teckenkodning" -> "encoding",
      // task 13: `def kasta(n: Int)` rolls dice
      "kasta" -> "roll",
      // task 14, the shopping list (`Grönsaker` -> `Vegetables` is already global)
      "Avdelning" -> "Department", "avdelning" -> "department", "Matvara" -> "Grocery",
      "vara" -> "item", "inköpslista" -> "shoppingList",
      "Frukt" -> "Fruit", "Mejeri" -> "Dairy", "Kött" -> "Meat", "Spannmål" -> "Grain"),
    // Chapter 2.3's REPL transcripts, which print their own output in Swedish under English code.
    // Three tasks, one cause: a transcript's output is BARE text, neither comment nor literal, so
    // `Code.translate` copies it verbatim and only this map can reach it, one token at a time.
    //   Task 3  the code reads `val sum = (1 to n).sum` and prints
    //           `The sum of the first $n numbers is: $sum` -- the literal has a cache row keyed on
    //           the post-rename text, so even `$summa` was respelled -- and the two transcripts
    //           around it still read `Summan av de 1000 första talen är: 500500`.
    //   Task 8  `println(s"x is $x, y is $y")` answered by `x är 43, y är 42`.
    //   Task 9  `scala run swap-args.scala -- hej alla barn` echoing `barn alla hej`, plus the
    //           NumberFormatException two tasks earlier that quotes the same argument back.
    // `är`, `av`, `de` and `alla` are ordinary Swedish words, so this is scoped -- but within this
    // file it is also SAFE, which took a corrected measurement to see. The pseudocode blocks here
    // (`\Input{Array $args$ med strängar som alla innehåller heltal}`) look like they would collide,
    // and they do not: `\begin{algorithm}` is a code env for MASKING but is not in
    // `Translate.scalaCodeEnvs`, so the id map never enters it. Every line these nine keys touch in
    // this file is one of the transcripts above, or a `%`-disabled one that is never typeset.
    "w02-programs-exercise" -> Map(
      "Summan" -> "The sum", "av" -> "of", "de" -> "the", "första" -> "first",
      "talen" -> "numbers", "är" -> "is",
      "hej" -> "hi", "alla" -> "all", "barn" -> "children"),
    // the call-by-value / call-by-name pair, and the other half of the `hej` cache row above.
    // Both transcripts print ` hej` once or 22 times beside the 42s, and the literal producing
    // them is a Code-env string the cache answers -- so renaming the row alone would have left
    // `print(" hi")` above output still reading ` hej 42 42 ...`. Exactly 2 code-region lines in
    // this file carry a bare `hej`, and they are those two outputs: the `print("hej")` on the
    // `twice` slide is a LITERAL, which ids never enter, and `hejsan` is a different token.
    // `twice { print("hej"); print("san ") }` splits `hejsan` across two calls. BR (2026-12-06): no
    // coined "hisan"; hejsan is "hi there". So the literal `"san "` becomes `" there "` (perFileCodeStr
    // below) and the bare echo `hejsan hejsan` becomes `hi there hi there`, which is exactly what
    // `"hi" + " there " + "hi" + " there "` prints. `"hejsan".contains("ejsa")` on this slide is a
    // literal, which the id map never enters, so it stays true.
    // Chapter 3 batch (Hans, 2026-12-10), probed with Translate.scalaCodeEnvs + inline \code:
    //   `upprepa` -> `repeat`: our own control structure, built on the slides at lect-w03-functions:700,
    //     783-794 and 815. `repeat` is also Kojo's English name for it, so the slide titled "How does
    //     repeat actually work in Kojo?" stays true. Scoped: w01-intro-lab uses it next to `fram` and
    //     `höger`, which are not renamed (see the held global entry above). The two slide units that
    //     embed the Code blocks are Overrides written out with `repeat`, so all six sites agree.
    //   `ledtext` -> `label`: the named-argument demo, 4 sites (lect-w03-functions:170-176).
    //   `uttryck` -> `expression`: the two inline templates `f(uttryck)` / `f{uttryck}` at :771. The
    //     prose template `funktionsnamn(...): returtyp = uttryck` at :84 is an Override in the same
    //     PR, which is what the note on the `uttryck` entry below was waiting for.
    "lect-w03-functions" -> Map("hej" -> "hi", "hejsan" -> "hi there",
                                "upprepa" -> "repeat", "ledtext" -> "label", "uttryck" -> "expression"),
    // Chapter 3 exercise (Hans, 2026-12-10). `upprepa` -> `repeat` as on the slides, which COLLIDES
    // with Task 18's own `def repeat(n: Int)(p: Int => Unit)` -- the loop-variable version the task
    // contrasts with upprepa. So Task 18's becomes `repeatWithIndex` (w03-functions-exercise:765-799 and
    // the inline \code at :771). The id map renames each token once, so `upprepa` lands on `repeat` and
    // stays there. Task 19 has a third, unrelated `repeat(s: String)(n: Int)`; its REPL block
    // (:826-842) is clamped so the English keeps `repeat`.
    // `fel` -> `error`: Task 9's file `fel.scala`, its run command and the stack trace in the solution
    // (:412-421), including `fel$package$`. The \texttt{fel.scala} in the task prose is an Override.
    // `tärningskast` -> `diceRoll`: Task 8's solution (:381); its interpolated use is in perFileCodeStr.
    "w03-functions-exercise" -> Map("upprepa" -> "repeat", "repeat" -> "repeatWithIndex",
                                    "fel" -> "error", "tärningskast" -> "diceRoll"),
    // `slut` -> `end`. The soft-keyword objection does not hold here, and Scala settles it: `Range`
    // itself declares `def end: Int`, so a parameter named `end` is demonstrably legal -- only the
    // `end marker` form, a line beginning `end foo`, is special, and this one sits inside parens.
    // `stop` was considered and rejected: ten lines below the bullet the same slide runs
    // `hugeRange.end`, which returns exactly that second argument, so any other name would have the
    // slide teach one word and the REPL answer with another. I8 will REPORT this as a soft-keyword
    // hit, which is what that check does for scoped entries; it is not wrong here.
    // ⚠ SCOPED. `slut` is the ordinary Swedish word for "end" and occurs 38 times across 26 files,
    // nearly all of it prose. The id map stays out of prose, so that alone is not the hazard -- the
    // hazard is lect-wjava-body, where a Scanner demo holds the literal `"hej 42 42.0   42 slut"` and
    // the REPL echoes a bare `slut` token on its own line. A global entry renames the echo and not the
    // string it came from, which is the desync class of #990. The one place `slut` is a parameter name
    // is `\code{Range(start, slut)}` in this file.
    // `god` joins this entry -- the vegetable-opinions demo prints `s"god $g"` and the REPL echoes
    // `Vector(god cucumber, god tomato, ...)`. Scoped: `god` occurs 18 times corpus-wide and every
    // one of them is Swedish PROSE ("god nytta", "i god tid"). The id map stays out of prose, but
    // scoping documents that and keeps a future code-region `god` from being caught by accident.
    // `until`, not `end` (BR on #993). The one `slut` here is the parameter in `\code{Range(start,
    // slut)}`, and the REPL on the same slide prints `Range 0 until 2147483647` -- so `until` is what
    // the page already says, and unlike `end` it is not in the .cls morekeywords list, so it does not
    // render in keyword colour in a non-keyword position. That typographic cost is what I had missed
    // when arguing for `end`; the Scanner echo in lect-wjava-body keeps `end`, per the same call.
    // `god` maps to `tasty`: the demo prints `s"god $g"` about vegetables, matching the ratified `gott` family.
    // `hej` joins this entry: the global codeStr already renders the quoted `"hej"` as `"hi"`,
    // but nothing reached the bare echo, so input and output disagreed. Safe here because the
    // only hej literal in this file IS the bare one -- files mixing in `"hej 42"` or
    // `"hej hej hemskt mycket hej"` need their own literal entries first.
    "lect-w02-codestruct" -> Map("slut" -> "until", "god" -> "tasty", "selleri" -> "celery",
                                 "hej" -> "hi",
                                 // the placeholder in `\code{xs.apply(platsnummer)}` (:159); a
                                 // marker probe finds no other code-region `platsnummer` here.
                                 "platsnummer" -> "index",
                                 // the block template `{ uttryck1; uttryck2; ... uttryckN }` (:809);
                                 // numbered placeholders follow the bare `uttryck` -> `expression`
                                 // used elsewhere (Hans, 2026-12-10). Probe: only that line.
                                 "uttryck1" -> "expression1", "uttryck2" -> "expression2",
                                 "uttryckN" -> "expressionN"),
    // e.g. "w01-kojo" -> Map("Färg" -> "Colour", "Röd" -> "Red", "Svart" -> "Black")
    // `uttryck` as a PLACEHOLDER meaning "some expression" -- `var name = uttryck`,
    // `lazy val a = uttryck` -- reads Swedish inside otherwise English code. Scoped to three files,
    // and the scoping is the whole point of this entry.
    //
    // A global entry would be a PARTIAL fix in two ways the id map cannot help, because it matches
    // whole tokens:
    //   - `uttryck1`, `uttryck2`, `uttryckN` (lect-w02-codestruct:802, lect-w07-seq:362) would keep
    //     their Swedish beside a renamed bare `uttryck`. (Since 2026-12-10 both have their own
    //     scoped entries, `expression1`, `expression2`, `expressionN`, under their files below.)
    //   - the prose leaks ("Scalas match-uttryck är extra kraftfulla", "O-notationen uttrycker ...")
    //     are prose, which the id map never enters; they need their own overrides.
    // Worse, `lect-w03-functions` contains BOTH `f(uttryck)` in a code region AND the syntax template
    // `\code{def} funktionsnamn(parameterdeklarationer): returtyp = uttryck`, which is PROSE (only
    // `def` is marked up) and so is out of this map's reach. Renaming one and not the other would
    // introduce a disagreement inside a single deck. That whole template family -- funktionsnamn,
    // parameterdeklarationer, returtyp, uttryck, uttryck1..N -- is the open question on #1017 and
    // should be settled in one go, so lect-w02-codestruct and lect-w07-seq are deliberately NOT listed
    // here. lect-w03-functions now is (entry above): its prose template is an Override, so both halves move.
    // Census behind this: 386 occurrences of uttryck/uttrycket/uttrycken/uttrycks across 57 files,
    // of which 17 are in code regions, measured by applying renderCodeIds with a marker value.
    // `nu` joins the same scope as `uttryck` because the `"nu!" -> "now!"` codeStr entry fixes only
    // half of that demo: the three REPL ECHO lines are bare `nu!` on a line of their own, printed
    // output rather than a literal, so codeStr cannot see them and only the id map can. Verified in the
    // built pdf, where the literals read "now!" and the echoes underneath still read "nu!".
    // SCOPED, and the census says why: a global `nu` would rewrite eight code-region lines, and two of
    // them are Swedish PROSE that happens to sit in a code env --
    //   old-lthopoly:        Grattis, Valthor är nu den stolta ägaren av V-Huset
    //   lect-w08-dod-latex:  Från text kan vi nu referera till figur~\ref{fig:exempelbild}
    // which would become "är now den stolta" and "kan vi now referera", i.e. worse than leaving them.
    // In this file the only code-region occurrences are the three echoes.
    // (`uttryck` and `nu` for this file are MERGED into the existing "w04-objects-exercise" entry
    // further down -- a second entry for the same key would be silently discarded by the Map literal.)
    // (`uttryck` for w01-intro-exercise is likewise MERGED into that file's single entry further down.)
    "old-objects-exercise-with-cslib" -> Map("uttryck" -> "expression"),
    // w04's colour demo: `val grön = JColor(0, 255, 0)` with its REPL echo. Scoped rather than global
    // (#993 proposed it global) because `grön` is also a KOJO argument: kojo-commands.tex has a live
    // `\code|bakgrund2(grön,gul)|` beside its English twin `\code|setBackgroundV(green, yellow)|`, and a
    // global rename would rewrite the Swedish cell of that pair into `bakgrund2(green,gul)`. Its partner
    // `röd` has no Kojo use and is global. How the English edition should present Kojo's Swedish command
    // vocabulary is a question for BR, and scoping keeps this batch out of it.
    // `exempel` and `funkar` are SCOPED and merged into this existing entry, never global: `exempel`
    // is the ordinary Swedish word and occurs 220 times corpus-wide, `funkar` 47. Here they are
    // `object exempel:` and `val funkar = Y.a`. Merged rather than added as a second
    // "lect-w04-objects" key, which a Map literal would silently discard.
    // Chapter 4 additions, merged here (approved by Hans 2026-12-10): `strikt`/`lat` are the two
    // vals of the lazy-evaluation demo (`strictVec`/`lazyVec`, since `lazy` is a keyword);
    // `ref.medlem` and `objekt.metod(argument)` are inline syntax templates; `företag1`/`företag2`
    // are the email domains of the namespace example. `hej` is the tuple demo's echo
    // `(hej,42,...)` under a literal the cache already renders "hi". NASJEH and GADDOG are the
    // shoutBackwards echoes, paired with the `hejsan` entry in perFileCodeStr and the global
    // `goddag` one: the literal and its reversed output must agree. Scoped: every key is either an
    // ordinary Swedish word or only means this here.
    "lect-w04-objects" -> Map("grön" -> "green", "exempel" -> "example", "funkar" -> "works",
      "strikt" -> "strictVec", "lat" -> "lazyVec", "medlem" -> "member", "objekt" -> "object",
      "metod" -> "method", "företag1" -> "company1", "företag2" -> "company2", "hej" -> "hi",
      "NASJEH" -> "EREHT IH", "GADDOG" -> "YAD DOOG"),
    // w04-objects-lab:202 documents the rectangle api: "`size` anger \code{(bredd, höjd)} uttryckt i
    // antal block". The surrounding prose translates, but the inline \code span is a CODE region, so
    // only the id map reaches it and the English read "size specifies (bredd, höjd) expressed in
    // number of blocks" -- the one Swedish fragment in an otherwise English sentence.
    // SCOPED for the same reason as `grön` directly above: `bredd` is also a live Kojo command,
    // `\code|bredd(20)|` in kojo-commands.tex:36 and w01-intro-exercise.tex:734, and a global entry
    // would rewrite the Swedish half of those Swedish/English command pairs. Pipe-delimited inline
    // code is invisible to inlineCodeRe until #1024 lands, so a global entry looks harmless today and
    // would start corrupting the Kojo table the moment it merges. Every other `bredd`/`höjd` in the
    // corpus is prose, which the id map does not enter.
    "w04-objects-lab" -> Map("bredd" -> "width", "höjd" -> "height"),
    // w01's edit/compile/test loop is pseudocode in a Code env, so the id map is the only thing that
    // reaches it; the prose above the block already reads "edit; compile; find errors". Scoped because
    // `upprepa` is a control-structure demo name in 6 other files and `kompilera` is an ordinary Swedish
    // verb with 58 corpus occurrences -- in THIS file each occurs exactly once, in that one block.
    // (`testa` -> `test` is already ratified globally.) `upprepa` stays out of the id map above
    // because a GLOBAL entry would reach Kojo code; here it is pseudocode, scoped to the one block.
    "lect-w01-intro" -> Map("upprepa" -> "repeat", "editera" -> "edit", "kompilera" -> "compile"),
    // The bare half of w06's exception demo: the REPL echoes `Fångad av en stormvind` three times, which
    // only the id map reaches. `av` and `en` are ordinary Swedish words and would be catastrophic as
    // global entries. Measured first: in THIS file's code regions each of the four occurs exactly 3
    // times, all on those echo lines, so the scope fires nowhere else.
    // `Captured by a lovestorm`, matching the song's own English title (BR on #993) and the two
    // codeStr literals above, so the echo says exactly what the code printed.
    "lect-w06-exceptions" -> Map("Fångad" -> "Captured", "av" -> "by", "en" -> "a",
      "stormvind" -> "lovestorm"),
    // The SAME demo in the compendium, where the prose also names the message:
    //   \item Ett undantag med felmeddelandet \code{stormvind!} kastas ...
    // `\code{}` content is a code region, so only the id map reaches that bare token -- and without
    // it the page would throw `Exception("lovestorm!")` while the sentence describing it still said
    // `stormvind!`. The literal renames via codeStr, the prose reference via this, both or neither.
    // ONLY `stormvind`. Measured with renderCodeIds and a marker value: in this file `av`, `en`
    // and `Fångad` have ZERO code-region occurrences -- the printed line is a literal that
    // codeStr handles, and this demo shows no echo -- so entries for them would match nothing.
    "w06-patterns-exercise" -> Map("stormvind" -> "lovestorm",
      // the solution output of the Vector match task: `jeh` and `jed` are "hej" and "dej" reversed.
      // The literals become hi/to/you (perFileCodeStr below), so the output is "ih" and "uoy".
      // Measured with renderCodeIds and a marker: jeh/jed occur only on those two output lines.
      "jeh" -> "ih", "jed" -> "uoy"),
    // ONE entry per file: a Map literal keeps the LAST duplicate key and silently drops the rest, so a
    // second `"w01-intro-exercise" -> Map(...)` elsewhere in this map would delete everything here.
    //
    // `akta`/`dig`: `\item[4:] \code{akta dig!!!}` has no prose, so unit-probe finds no translation
    //   unit and Overrides has no key to attach to. `dig` is a Swedish pronoun with 223 corpus
    //   occurrences, but in this file its other uses are prose (`lär dig`, `Tänk dig`), which the id map
    //   never enters, and the two inside the string literal are copied verbatim by copyStr.
    // `sant`/`falskt`: values are Scala KEYWORDS, so a global entry would emit `val true`.
    // `Jättegurkan`/`är`/`meter`/`lång`: task 35's echo is bare output -- a cache row for it is dead on
    //   arrival. These are prose words, scoped to death: each occurs exactly once in this file's code.
    // `gott`/`inte`: task 21's echoed value, `tasty` per BR on #993 since this is food. Without
    //   `inte` the solution would read `inte tasty` while the literal above it says `"not tasty"`;
    //   `inte` occurs exactly once in this file's code regions.
    // `har`/`bokstäver`: task 26's expected output, which maps 1:1.
    "w01-intro-exercise" -> Map("akta" -> "watch", "dig" -> "out",
      "sant" -> "true", "falskt" -> "false",
      "uttryck" -> "expression", // the "some expression" placeholder, see old-objects-exercise above
      "Jättegurkan" -> "The giant cucumber", "är" -> "is", "meter" -> "meters", "lång" -> "long",
      "gott" -> "tasty", "inte" -> "not", "har" -> "has", "bokstäver" -> "letters",
      "Namnet" -> "The name",
      // `poäng`/`klar`: task 25's Boolean-expression variables (inline \code only), named in the
      //   prose around them; the English follows the task's own hint, points and ready.
      "poäng" -> "points", "klar" -> "ready",
      // Two exercises in this file are BROKEN, not merely half translated, because the global
      // codeStr renames the literal `"hej"` and nothing reached the output it produces.
      //   Task 11 asks the reader to reorder `print("san"); print("!"); println("hi")` so that it
      //   prints the word shown underneath -- and the word shown is still `hejsan!`. No ordering
      //   of hi/san/! yields it, and the printed solution does not either.
      //   The `"hi" * 3` task answers itself with `value: "hejhejhej"`.
      // Fixed with hejsan = "hi there" (BR, 2026-12-06: no coined "hisan"). `"hej"` stays `"hi"` (six
      // other `"hej"` literals in this file want it), and the scoped literal `"san"` becomes
      // `" there"` (perFileCodeStr below), so the three calls still assemble the shown word:
      // `"hi" + " there" + "!"` prints `hi there!`, and the unswapped order prints ` there!hi`.
      // The bare echoes follow: `hejsan!` -> `hi there!`, `san!hej` -> ` there!hi`, and the
      // missing-parenthesis echo `hejsan svejsan!` -> `hi there folks!` (its literal is below too).
      // `hej` also closes `hej w!` and `hej z!`, whose literals the hej cache rows now render `hi`.
      "hej" -> "hi", "hejsan" -> "hi there", "san" -> " there", "svejsan" -> "folks"),
    // `typ` -> `kind`, scoped here after the w08 regression described in the id map above. BR ratified
    // "`kind` is fine where it means a type; leave it where it is filler" (#993) -- this file is the
    // where-it-means-a-type case, `class Bil(val typ: String)` -> `class Car(val kind: String)`, three
    // renderings. The w08 template keeps `typ`: Swedish, but not wrong English, and what those skeleton
    // placeholders should say is a separate question.
    "w05-classes-exercise" -> Map("typ" -> "kind"),
    // the same where-it-means-a-type case in the Kojo "strange names" program: the parameter `typ: String`
    // and its uses `namn+": "+typ`, `typ.size`. It rendered `kind` under the old global entry; scoping it
    // in #1017 would otherwise quietly revert it to `typ`.
    // `typeName`, NOT `kind`. The comment above was right that this parameter means a TYPE and the
    // value contradicted it. `typ: String` holds the name of a type -- the calls pass `"Int"` -- and
    // the program prints it as `namn+": "+typ`, producing `x: Int`. In a programming course `kind`
    // is worse than vague: kinds classify types, so it names a different concept in the one context
    // where the distinction matters. The literal `type` is not available, being reserved in Scala
    // and illegal as a parameter name, so the English spells out what the Swedish abbreviates.
    // `värde` joins it: same program, same four-parameter header, and leaving it behind is why the
    // block read `def cucumber(x: Double, y: Double, name: String, kind: String, värde:String)` --
    // three parameters renamed and the fourth Swedish. Measured with renderCodeIds and a marker:
    // in this file `typ` is on 3 code-region lines and `värde` on 4, and all 7 are this one program.
    // w05-classes-exercise keeps `kind`: there `typ` is `class Bil(val typ: String)`, the kind of
    // car, which is a different word that happens to share a Swedish spelling.
    // `räknaSnabbt` is Task 10's main program, and the only Swedish identifier in a block where
    // `timer`, `timeLong`, `timeInt`, `show` and `report` are already English in the SOURCE.
    // Measured: 2 code-region sites, the `def` and one inline \code{} mention of it, both this one.
    // The Kojo lab in English Kojo (2026-12-30): the lab's own procedures get the names of the
    // English programs (square, column, grid, side), and the Kojo commands that the unclamped
    // text only ever shows with an argument or as a bare name get their English Kojo names.
    // Blocks with argument-less Kojo calls (fram, höger, sudda, ...) are clamped in the .tex
    // instead, since English Kojo needs `forward()` where Swedish has `fram`.
    "w01-intro-lab" -> Map("typ" -> "typeName", "värde" -> "value",
                           // with (): these three have side effects, and every site in this file (the defs, the
                           // calls and "Type ... in the terminal") needs it; the file has no `@main`
                           "räknaSnabbt" -> "countFast()", "main" -> "main()", "reset" -> "reset()",
                           "kvadrat" -> "square", "stapel" -> "column", "rutnät" -> "grid",
                           "sida" -> "side", "upprepa" -> "repeat",
                           "sakta" -> "setAnimationDelay", "hoppa" -> "hop"),
    // `fyll` -> `fill` is ratified in #993's w07 table, but it is a Kojo command AND one of our own
    // example names, in different files. Scoped to the three where it is genuinely ours:
    //   Scala: w04-objects-exercise (`def fyll(p: Pt)(s: Int)`), lect-w07-seq (`fyll(42, ...)`),
    //          lect-wjava-body (`def fyll[T](n: Int, x: T)`)
    //   Kojo:  w01-intro-lab, w01-intro-exercise, kojo-commands (`\code|fyll(lila)|`,
    //          `\code|fyll(genomskinlig)|`) -- left alone, since renaming one command in a table of
    //          Swedish ones is the `upprepa` problem from #1004 again.
    // NOT lect-w04-objects (its `fyll-färg` is prose) and NOT lect-w05-classes, whose only match was
    // `def fyllÅr` -- a different token, and commented out. Both were false hits from a `def fyll`
    // grep that matched a prefix.
    // `ord` (97 corpus-wide) and `meningar` (13) are ordinary words; here they are the counters in
    // `println(s"# ord : ${count.words(s)}")`. Merged into the existing entry for the same reason.
    // `uttryck` and `nu` likewise: ONE entry per file, because a Map literal keeps the LAST duplicate
    // key and silently drops the rest. `uttryck` is the "some expression" placeholder in
    // `lazy val a = uttryck`; `nu` completes the `"nu!" -> "now!"` codeStr entry, whose three REPL
    // echoes are bare output that only the id map reaches.
    "w04-objects-exercise" -> Map("fyll" -> "fill", "ord" -> "words", "meningar" -> "sentences",
                                  "funkar" -> "works", "uttryck" -> "expression", "nu" -> "now",
      // Chapter 4 batch (approved by Hans 2026-12-10): `object buggig`, `object MittObjekt` (whose
      // comments already said MyObject), the import alias `p21 as apelsin`, the file `paket.scala`,
      // the `do <satser> while <villkor>` template, and two bare REPL echoes whose literals the cache
      // already renders in English: `Oddput Superkodare` and `res4: String = Påse` under
      // Vector("Rock","Scissors","Paper"). The Task 14 REPLs that echo `Hej paket` are clamped.
      "buggig" -> "buggy", "MittObjekt" -> "MyObject", "apelsin" -> "orange", "paket" -> "packages",
      "satser" -> "statements", "villkor" -> "condition", "Superkodare" -> "Supercoder",
      "Påse" -> "Paper"),
    // `slut` joins this entry rather than opening a second "lect-wjava-body" one: a Map literal keeps
    // the LAST duplicate, so a second entry would have silently thrown `fyll` away. Its own defect is
    // the mirror image of w02's -- the Scanner literal already renders "hello 42 42.0   42 end" while
    // the bare echo of that last token, eleven lines down, still prints `slut`.
    // The SwitchForgotBreak output transcript (J.1.14) printed "Skriv vegetable: / gurka / gott! /
    // mycket gott!" -- the id map had already renamed `grönsak`, so three bare tokens were all that
    // was left. "tasty" (BR on #993): the listing's own `är gott!` / `mycket gott!` cache rows say
    // tasty too, and the transcript has to match the listing directly above it. "Write", not "Enter":
    // the listing renders `Skriv grönsak:` as "Write vegetable:" from its cache row, and an
    // idiomatic "Enter" here would have the prompt differ between the program and its own output.
    // Scoped, and this is not a formality: Skriv/gott/mycket occur 160/51/131 times corpus-wide
    // across 46/12/55 files. Inside THIS file's code envs they occur on exactly those three lines.
    // `hej` joins this entry because `slut` -> `end` would otherwise HALF-rename the Scanner demo.
    // Its transcript has three parts that must agree: the input literal
    // `new java.util.Scanner("hej 42 42.0   42 slut")`, the echo `res2: String = hej`, and the final
    // echo `slut`. The id map reaches the two echoes but never a literal, so renaming `slut` alone
    // gave an input saying `slut` and an output saying `end` -- a desync my own entry introduced,
    // since before it both halves were uniformly Swedish. The literal is handled by the whole-literal
    // codeStr entry added alongside this; `hej` here makes the `res2` echo follow it.
    // Scope measured with renderCodeIds and a marker: in THIS file `hej` is on 5 code-region lines,
    // all of them outputs or command-line arguments of literals the global codeStr already renders
    // `hi` -- so they are the unrenamed halves of pairs, and renaming them closes those too.
    "lect-wjava-body" -> Map("fyll" -> "fill", "slut" -> "end", "hej" -> "hi",
                             "Skriv" -> "Write", "gott" -> "tasty", "mycket" -> "very"),
    // `uttryck1 yield uttryck2` (:362), the guard syntax template. Numbered placeholders follow the
    // bare `uttryck` -> `expression` used in three other files (Hans, 2026-12-10).
    "lect-w07-seq" -> Map("fyll" -> "fill", "hej" -> "hi",
                          "uttryck1" -> "expression1", "uttryck2" -> "expression2"),
    // `hej` in four more files whose ONLY hej literal is the bare `"hej"`, which the global codeStr
    // already renders `hi`. Scoped and not global, because other files mix in compound literals
    // (`"hej 42"`, `"hej hej hemskt mycket hej"`, `"hej w!"`, `"hejsan"`) that a bare-token entry
    // cannot reach -- renaming the echo there would CREATE the desync instead of closing it.
    // The sliding slide's "fem myror är fler än fyra elefanter" (lect-w09-collections.tex:747): the
    // literal is already English via the cache ("five ants are more than four elephants"), but the
    // echo and both sliding results printed the Swedish words. Marker probe via renderCodeIds: the
    // seven words touch exactly :748 and :752-759 in this file, all of them this one demo.
    // The colour-map slide (:553-569) printed `Map(cucumber -> grön, tomato -> red, aubergine -> lila)`
    // under a literal reading "green", and the reversed values were the Swedish words backwards. The
    // values are the ECHO half of the perFileCodeStr entry below; nörg/dör/alil become the reversed
    // English words. Identifiers (Hans, 2026-12-22; open on #993 since 2026-12-09): färg -> colour,
    // baklängesFärg -> backwardsColour (ratified baklänges -> backwards), ärGrönSak -> isGreen --
    // not isVegetable, which would print a tomato and an aubergine as not vegetables. Marker probe:
    // all eight touch only :553-569.
    "lect-w09-collections" -> Map("hej" -> "hi",
      "fem" -> "five", "myror" -> "ants", "är" -> "are", "fler" -> "more",
      "än" -> "than", "fyra" -> "four", "elefanter" -> "elephants",
      "färg" -> "colour", "baklängesFärg" -> "backwardsColour", "ärGrönSak" -> "isGreen",
      "grön" -> "green", "lila" -> "purple", "nörg" -> "neerg", "dör" -> "der", "alil" -> "elprup",
      // The zipWithIndex/groupBy slide (:770-791): the literal read "Knekt", "Dam", "Kung", "Ace" (only
      // Äss had å/ä/ö for the cache) and the echo printed Äss. Names as proposed on #993 (second batch,
      // 2026-12-09), decided by Hans 2026-12-22. `diceRolls`, plural: it is a Vector of rolls, unlike
      // w03-functions-exercise's single `diceRoll`. Marker probe: all ten touch only :770-791.
      "kort" -> "cards", "kortIndex" -> "cardIndex", "tärningskast" -> "diceRolls",
      "grupperaStörreÄnFyra" -> "groupGreaterThanFour", "grupperaLika" -> "groupEqual",
      "frekvens" -> "frequency",
      "Knekt" -> "Jack", "Dam" -> "Queen", "Kung" -> "King", "Äss" -> "Ace",
      // The letter-counting slide (:800-812), names decided by Hans 2026-12-22 (#993 second batch,
      // except `ord`): `ord` -> `words`, the Swedish plural sense, and its split -> `splitWords`;
      // `antal2` completes the pair with the global antal -> count; `sortedByCount`, because plain
      // `sorted` would shadow the method on a slide about collection methods. Marker probe: all
      // touch only :800-812.
      "ord" -> "words", "uppdelad" -> "splitWords", "ordlängd" -> "wordLengths",
      "ordlängdMap" -> "wordLengthMap", "grupperaEfterFörstaBokstav" -> "groupByFirstLetter",
      "bokstäver" -> "letters", "antalX" -> "countX", "grupperade" -> "grouped",
      "antal2" -> "count2", "sorterat" -> "sortedByCount", "vanligast" -> "mostCommon",
      // The last names from #993, decided by Björn 2026-12-19 and 2026-12-27. `mängd` -> `numbers`, not
      // `set`, which is easy to misread beside `Set.empty` on a slide about Scala's Set.
      "mängd" -> "numbers", "födelse" -> "birthYear", "sidor" -> "sides",
      "grupperaEfterNamn" -> "groupByName", "grupperaEfterÅlder" -> "groupByAge"),
    // compendium/examples/localMutability.scala, the example file behind the dice slides above
    "localMutability" -> Map("sidor" -> "sides", "kastaImmutable" -> "rollImmutable"),
    // The file/web reading helpers (lect-w09-serialize.tex:23-36), names as proposed on #993 (second
    // batch), decided by Hans 2026-12-22. fileName/encoding as in w09-setmap-exercise above. Marker
    // probe: all six touch only :23-36.
    "lect-w09-serialize" -> Map("läsFil" -> "readFile", "läsRaderFrånFil" -> "readLinesFromFile",
      "läsWebbsida" -> "readWebPage", "läsRaderWebbsida" -> "readLinesFromWebPage",
      "filnamn" -> "fileName", "kodning" -> "encoding"),
    // `kasta` (Task 8b's dice helper, `def kasta(n: Int)`, and its two calls in the solution REPL) -> roll,
    // approved by Hans 2026-12-10. Marker probe via renderCodeIds: in this file it touches exactly
    // :575 (inline), :577, :597, :600.
    "w07-sequences-exercise" -> Map("hej" -> "hi", "kasta" -> "roll"),
    "w09-setmap-lab" -> Map("hej" -> "hi"),
    // The w09 concept quiz (quiz/QuizData.scala:386) answers "mappning" with `\code|nyckel -> värde|`.
    // Scoped to its two generated files: `nyckel` and `värde` are everyday Swedish words, and `värde`
    // is a syntax-template placeholder elsewhere. The renamer only touches code regions, so the
    // concept names "nyckel" and "nyckel-värde-tabell" in the same table stay with the prose pipeline.
    "quiz-w09-concepts" -> Map("nyckel" -> "key", "värde" -> "value"),
    // w09-setmap-lab-dod: the GitHub account-name placeholder in the prose (Task 1 line 17, and the
    // Override for the git config instruction at line 368). The git config and clone Code blocks
    // are clamped, so renderCodeIds leaves them alone. Placeholders match appendix version-control (#1090).
    "w09-setmap-lab-dod" -> Map("fornamnefternamn" -> "firstnamelastname"),
    // ANIMAL cluster — scoped here (NOT global) so `Djur` doesn't bleed into files whose subclasses aren't
    // glossary'd and would render mixed code (lect-w11-context has its own entry below; lect-w06-equals still
    // has unclamped case class Hund/Katt and is deliberately left uniformly Swedish).
    // Task 3's own Fyle-bird example in this same file is hand-clamped (\ifswedish), so the mirror leaves it
    // alone (Latex.ifswedishRanges); only Task 3's unclamped REPL/Code envs get these. BR-agreed 2026-07-20.
    "w10-inheritance-exercise" -> Map(
      "Djur" -> "Animal", "Ko" -> "Cow", "Gris" -> "Pig", "Häst" -> "Horse",
      "väsnas" -> "makeNoise", "skapaDjur" -> "createAnimal", "bondgård" -> "farm",
    ),
    // lect-w10-extends type-casting section (10.1.28/10.1.30): placeholder type-names in the inline
    // \code{isInstanceOf[..]} / \code{asInstanceOf[..]} examples. Scoped here (NOT global) because `Typ` is a
    // common token — a global Typ->Type would bleed into e.g. lect-wjava's \code{Klassnamn<Typ>} (mixed).
    // BR-ratified 2026-07-24: EnVissTyp ("en viss typ") -> SomeType; Typ -> Type.
    "lect-w10-extends" -> Map(
      "EnVissTyp" -> "SomeType", "Typ" -> "Type",
      // placeholder code-file names (10.1.26): KlassensNamn (capitalised, = the public class's name) ->
      // ClassName; bastypensNamn (lowercase initial per the "multi-content file -> lowercase" rule) -> baseTypeName.
      "KlassensNamn" -> "ClassName", "bastypensNamn" -> "baseTypeName",
    ),
    // lect-w11-context: every Scala identifier in this lecture's demos is a throwaway example name, so the
    // whole file is clamp-only work -- no prose depends on the Swedish spellings. Scoped (NOT global) for the
    // same reason as the w10 cluster: `Bur`/`Typ`-style short tokens and `Djur` would bleed into files whose
    // subclasses are NOT glossary'd and render mixed code (e.g. lect-w06-equals also has case class Hund/Katt
    // and must stay uniformly Swedish until it is clamped too). Matching is per identifier TOKEN, so the
    // compounds each need their own entry -- `Robothund` does not inherit from `Hund`, and `kattBur` does
    // not inherit from `Bur`. Proposed 2026-08-30, pending BR ratification.
    // The comment text of these same demos is clamped in Overrides.scala ("lect-w11-context" section), NOT
    // here: renderCodeIds rewrites identifier tokens only, and `str` is deliberately kept out of it, so a
    // comment naming a clamped type is an Overrides whole-unit match. The committed caches need no hand-edit
    // for w11 -- an earlier fix to the translate-code-cache.tsv cell was moved to Overrides because every
    // model-less run rewrites that file (writeTsv, unless --cache-only) and undoes it.
    "lect-w11-context" -> Map(
      // upper/lower type-bound demo (class Djur/Katt/Hund/Robothund + testUpperBound/testLowerBound)
      "Djur" -> "Animal", "Katt" -> "Cat", "Hund" -> "Dog", "Robothund" -> "RobotDog",
      // variance demo: Bur = cage (co-variant container), Veterinär = the contra-variant consumer
      "Bur" -> "Cage", "Veterinär" -> "Vet",
      "bytTill" -> "replaceWith", "släppUt" -> "letOut",
      // the val names in the REPL transcripts; two spellings of the same value (djurbur / djurBur) both occur
      "djur" -> "animal", "katt" -> "cat", "djurbur" -> "animalCage", "djurBur" -> "animalCage",
      "kattBur" -> "catCage", "kattveterinär" -> "catVet",
      // self-type demo (11.x): "är denna typ", plus the trait it is mixed into ("min trait")
      "ÄrDennaTyp" -> "IsThisType", "MinTrait" -> "MyTrait",
      // given/namespace demo: "en namnrymd" / "en given sträng" / "en annan namnrymd"
      "EnNamnrymd" -> "ANamespace", "enGivenSträng" -> "aGivenString",
      "EnAnnanNamnrymd" -> "AnotherNamespace",
      // `framkalla` -> elicit, NOT summon: the very next slide introduces Predef's `summon` as "a generic
      // variant of the method framkalla", so clamping it to `summon` would make that sentence tautological
      // and put two `summon`s in the same demo. elicit keeps the Swedish pun's pedagogy intact.
      "framkalla" -> "elicit",
      // type-class demo: "använd parser"
      "användParser" -> "useParser",
      // (the covariant-enum demo's Toalett/Upptagen/Ledig live in the GLOBAL id map above — no context
      //  conflict to scope around, so this file no longer needs them)
      // contravariance demo: the vet TREATS an animal
      "behandla" -> "treat",
      // self-type / mixin demo ("kan skalas", "vikt efter skalning"); Grönsak+vikt are already global
      "KanSkalas" -> "CanBePeeled", "viktEfterSkalning" -> "weightAfterPeeling",
      // cyclic self-type demo. NOTE: the val `tulipanaros` is deliberately NOT clamped -- it is the Swedish
      // portmanteau the slide links out to (sv.wikipedia.org/wiki/Tulipanaros), i.e. the joke itself, not an
      // example identifier. Flagged for BR: clamp it too if the English deck should drop the reference.
      "Tulpan" -> "Tulip", "Ros" -> "Rose",
      // intersection-type demo ("har smak"); the `smak` -> taste rename is already global
      "HarSmak" -> "HasTaste",
      // `hej` also appears UNQUOTED in REPL echo (`= Pair(hej,42)`, `x: Int | String = hej`), where codeStr
      // cannot see it -- codeStr needs a whole quoted literal. As an id-map token it is renamed in code
      // regions only, so the quoted `val y = "hej"` still goes through codeStr. Both spellings covered.
      "hej" -> "hi",
    ),
  )
  // ---- per-file WHOLE-LITERAL code strings (#990) ----
  // Same shape and same scoping rule as perFileId, one level down: a mirror-relative path containing a key
  // gets that map MERGED OVER the global `codeStr`. BR chose this over fixing the desync in shared machinery
  // (#990, 2026-10-11) because it reuses a mechanism we already trust.
  //
  // WHY a string ever needs scoping, which is not obvious: a quoted literal and the REPL's echo of it are
  // translated by DIFFERENT mechanisms. `codeStr` sees `xs.add("hej")` because the literal is quoted; the
  // echo `Buffer(hej)` is bare text in a transcript and nothing in this pass can reach it. A GLOBAL entry
  // therefore half-translates every transcript that echoes the value — one vocabulary in, another out.
  // Scoping keeps a value English only in the file where the whole transcript has been dealt with.
  val perFileCodeStr: Map[String, Map[String, String]] = Map(
    // w12-extra-exercise Task 10 (lines 918-928), the thread demos: `println("Gomorron!")` and the
    // two greetings printed by competing threads. No REPL output echoes them, and the appendix L
    // solution names the threads \code{Gurka}/\code{Tomat}, which the id map already renders
    // Cucumber/Tomato. A marker probe finds the three literals only on lines 918, 919, 927, 928.
    "w12-extra-exercise" -> Map(
      "Gomorron!" -> "Good morning!", "Gurka " -> "Cucumber ", "Tomat " -> "Tomato "),
    // the one half of a NullPointerException that stayed Swedish. The REPL prints two lines about
    // the same call: `Cannot invoke "rs$line$1$Gurka4.vikt()"` and, directly under it, `at
    // rs$line$1$Gurka4.kompisVikt(rs$line$1:8)`. The second renamed itself -- it is bare text, so
    // renderCodeIds saw `Gurka4` and `kompisVikt` as tokens -- while the first did not, because
    // ids never enter a string literal and the JVM puts that name in quotes. So the page blamed
    // Gurka4.vikt for a crash in Cucumber4.buddyWeight. A whole-literal key is the only thing
    // that reaches it; the $ sequences survive because a codeStr hit skips renameInterp.
    "w05-classes-exercise" -> Map(
      "rs$line$1$Gurka4.vikt()" -> "rs$line$1$Cucumber4.weight()",
      // the frog simulation's first println (w05-classes-exercise:1294); the second one is cached
      "\\nAntalet looprundor innan grodkrock: $n" -> "\\nNumber of loop rounds before a frog collision: $n"),
    // Chapter 4 (Hans 2026-12-10). `hejsan` is the f2.scala greeting, the PixelWindow title and the
    // shoutBackwards input whose echo NASJEH is renamed in perFileId above.
    "lect-w04-objects" -> Map("hejsan" -> "hi there"),
    // The window title of Task 8 and the dialog question of Task 18, quoted in prose by an inline
    // \code (compendium-todo). `\$w.lastKey` is a bug in the Swedish source (w04-objects-exercise:
    // 712): in a Code env the backslash is printed, and `$w.lastKey` would interpolate `w` alone.
    "w04-objects-exercise" -> Map("Tre nyanser av brunt" -> "Three shades of brown",
      "Vad heter du?" -> "What is your name?",
      "lastKey == \\$w.lastKey" -> "lastKey == ${w.lastKey}"),
    // The LITERAL half of the colour-map slide (lect-w09-collections:553, :563) whose echo is in
    // perFileId above. `lila` has no å/ä/ö, so the cache never translated it. The four cards
    // (:770, :775) are the literal half of the zipWithIndex slide.
    "lect-w09-collections" -> Map("grön" -> "green", "lila" -> "purple",
      "Knekt" -> "Jack", "Dam" -> "Queen", "Kung" -> "King", "Äss" -> "Ace",
      // The letter-counting slide's tongue twister (:800). The cache gave "six cats in a cat nap
      // seven sailors": not a tongue twister, and one `x` for the `countX` the slide computes. This
      // one has two x's and repeated first letters for groupByFirstLetter (proposed on #993).
      "sex laxar i en laxask sju sjösjuka sjömän" -> "the sixth sick sheikh's sixth sheep's sick"),
    // the LITERAL half of the sliding-window sentence whose echo is in perFileId above, entered
    // as a pair so the Vector being built and the Vector printed back cannot drift apart again.
    // `är` and `än` are already English here via the global cache, which is precisely what made
    // the line half a sentence; giving the other five words the same treatment is what closes it.
    "w09-setmap-exercise" -> Map(
      "fem" -> "five", "gurkor" -> "cucumbers", "är" -> "are", "fler" -> "more",
      "än" -> "than", "fyra" -> "four", "tomater" -> "tomatoes"),
    // The s-interpolated literal the opinions demo builds, paired with the `god` id entry above so the
    // literal and the echo it produces cannot disagree -- the #990 desync class. Scoped for the same
    // reason as its partner.
    "lect-w02-codestruct" -> Map("god $g" -> "tasty $g"),
    // the LITERAL halves of the two w01 exercises fixed in perFileId above.
    // `hejhejhej` is the answer to `"hi" * 3`, quoted in prose as \code{"hejhejhej"}; an inline
    // \code is a code region, so a whole-literal key reaches it. No arithmetic rides on it -- the
    // solution states the value only, not its length.
    // `hejsan svejsan` is collateral: it is the only OTHER bare `hejsan` in the file, in the
    // missing-parenthesis solution, and the perFileId entry renames its echo. Renaming the literal
    // too keeps that pair agreeing. `"san"` is the second of the three calls in the reorder task.
    "w01-intro-exercise" -> Map(
      "hejhejhej" -> "hihihi",
      "san" -> " there",
      "hejsan svejsan" -> "hi there folks"),
    "lect-w03-functions" -> Map("san " -> " there "),
    // Chapter 3 exercise (Hans, 2026-12-10):
    //   `hejsan` in Task 4's tip `Vector("hej", "hejsan", "hej")`, w03-functions-exercise:197: the global
    //     `hej` -> `hi` already reached the other two, leaving `Vector("hi", "hejsan", "hi")`.
    //     "hi there" is BR's word for hejsan (2026-12-06, see the lect-w03-functions id entry).
    //   `Klar! ` -> `Done! `, Task 22 (:963-970), printed when the countdown reaches zero.
    //   `\$tärningskast `, Task 8's solution (:382): `print(s"\$tärningskast ")`. The `\$` is a bug in
    //     the Swedish source (the Code env prints the backslash, visible in the Swedish solutions pdf,
    //     and Scala rejects `\$` in an s-string), and it also hides the name from renameInterp, which
    //     left the declaration renamed and its use not. A codeStr hit replaces the literal wholesale,
    //     so the English reads `s"$diceRoll "`, which is what the code means.
    "w03-functions-exercise" -> Map("hejsan" -> "hi there", "Klar! " -> "Done! ",
                                    "\\$tärningskast " -> "$diceRoll "),
    // Task 13's match table (compendium/generated/quiz-w03-function-values-*-generated.tex): `greet()`
    // prints "Hello!" in the English build (code cache), but the table rows are pipe-delimited inline
    // code the cache never sees, so they still said `f2("Hej!")` and `f2("Hej!\nHej!")` -- answers that
    // no longer match what the code prints. The key is the raw literal, so `\n` is two characters.
    "quiz-w03-function-values" -> Map("Hej!" -> "Hello!", "Hej!\\nHej!" -> "Hello!\\nHello!"),
    // Task 10's timing report, which the build left as `"Counted to " + i + " on " + t +
    // " sekunder."` -- two of the three concatenated literals English and the third Swedish.
    // `sekunder.` had no entry at all. `på` had one, the global code-cache row `på -> on`, and
    // `on` is wrong here: this `på` is a DURATION, "counted to N in T seconds", not a position.
    // Scoped rather than fixing that row, because the same bare literal is the middle of the
    // `"hej" + " på " + "dej"` greeting elsewhere, where it means neither -- one Swedish
    // preposition, three English words depending on what it sits between.
    // The third is the turtle-timing println higher up the same file; its `${t2 - t1}` is copied
    // through verbatim, since a codeStr hit replaces the literal wholesale and skips renameInterp.
    "w01-intro-lab" -> Map(
      " sekunder." -> " seconds.",
      " på " -> " in ",
      "$n kvadratvarv tog ${t2 - t1} millisekunder" ->
        "$n square laps took ${t2 - t1} milliseconds"),
    // Three printed literals in 6.2.1 that stayed Swedish in otherwise English exercises.
    //   `HITTAT!` is the one that CONTRADICTS the page: the solution already reads "prints
    //   \textit{FOUND!}" (the model translated the prose mention), above code still saying
    //   `println("HITTAT!")`. The prose fixed the wording, so this just makes the code agree.
    //   `saknas` is the value `orElse` supplies when an Option is empty, printed twice; "missing"
    //   is the word the surrounding prose already uses ("handle values that may be missing").
    //   `fel fel fel` is the message of a deliberately thrown IllegalArgumentException.
    // All three occur ONLY in this file, so scoping costs nothing and keeps `fel` and `saknas` --
    // ordinary Swedish words -- out of the global map. perFileCodeStr rather than perFileId
    // because these are whole string literals; #1032 already owns this file's perFileId entry
    // (`stormvind`), and a second entry for one file in one map is silently discarded.
    // No echoes to pair with: these REPL blocks show input lines only, since the task asks the
    // reader to explain what each line does rather than showing its output.
    // lect-w06-matching:195 (6.1.7): the one unclamped `case "tomat" => "jättegott!"`. The cache
    // renders that literal "awesome!", while the clamped English versions of the same demo on the
    // slides before and after it say "very tasty!". Scoped: other files use `jättegott` freely.
    "lect-w06-matching" -> Map("jättegott!" -> "very tasty!"),
    "w06-patterns-exercise" -> Map(
      // the Vector match task: `Vector(Vector("hej"),Vector("på", "dej"),...)` rendered as
      // `("hi"),("on", "dej")`, half English. hi/to/you as in w09-setmap-lab; the reversed
      // outputs follow via perFileId (jeh -> ih, jed -> uoy).
      "på" -> "to", "dej" -> "you",
      // Task 7's `case Vector() => "tom"` (w06-patterns-exercise:521), approved by Hans 2026-12-10
      // with the rest of the `tom`/`beskriv`/`hela`/`första` family, whose solution REPLs are clamped.
      // No echo to pair with here: the Task 7 transcript never matches an empty vector.
      "tom" -> "empty",
      // the inline mention `\code{val x = "urka"}` in Task 6's solution, which sits OUTSIDE the
      // unit the override covers and must follow the demo's English value. The Swedish REPL block
      // keeps "urka": it is inside \ifswedish, and clamped regions are skipped entirely.
      // Task 10's bomb demo: the string returned when nothing blows up, and the recover message.
      // The prose naming `tyst` four times is in Overrides; both halves have to move together.
      "tyst" -> "silent",
      // one English word for `desarmerad`, and it is the one the SOLUTION already uses: the item
      // for `getOrElse` on a Failure reads "the string \textit{the bomb is disarmed!} is returned"
      // while the code three lines up still said `bomben desarmerad!`. Same shape as HITTAT!/FOUND!
      // -- the prose settled the wording and only the code had to follow. "defused" was my first
      // choice for the recover message and is changed to match rather than give one word two.
      "desarmerad bomb: " -> "disarmed bomb: ",
      "bomben desarmerad!" -> "the bomb is disarmed!",
      "urka" -> "ucumber",
      "saknas" -> "missing",
      "HITTAT!" -> "FOUND!",
      "fel fel fel" -> "error error error"),
    // The w11 demos are throwaway example data and the file's transcripts are clamped, so `hej` is safe
    // HERE and nowhere else. The unquoted REPL echoes in this same file (`= Pair(hej,42)`) are covered by
    // the `"hej" -> "hi"` entry in perFileId above, which renames identifier tokens in code regions.
    // Every key here was verified to occur in lect-w11-context.tex and in no other source file, so
    // moving them out of the global map is a no-op for the mirror. `hej` is deliberately NOT here yet:
    // see the note in codeStr above and #990.
    "lect-w11-context" -> Map(
      // s-interpolated: only the prose between the $refs differs
      "$this har behandlat $x" -> "$this has treated $x",
      "syrlig" -> "tangy", // Tomat's taste in the intersection-type demo
      // the given-value literal names its own object, so the clamped name has to appear inside the string
      // too: without this the mirror read `given aGivenString: String = "a given value in EnNamnrymd"` —
      // English prose, Swedish object name — even though the object above it had become ANamespace.
      // ("tagen för givet" needs no entry: code-cache row 1236 already renders it "taken for granted".)
      "ett givet värde i EnNamnrymd" -> "a given value in ANamespace",
      // Gurka's taste. Keyed on "vattnig", the adjective BR corrected the source to in 09f82404 (it read
      // "vattning", a noun, when this entry was written); "syrlig" above is the parallel adjective for
      // Tomat. Nothing gates a dead key here — the orphan ratchet counts Overrides keys only — so this
      // one has to track the source by hand until that gap is closed.
      "vattnig" -> "watery",
    ),
    // The Oddput quiz in w09-setmap-lab: `Set("hej", "på", "dej").map(_.length).sum`. The English
    // edition printed `Set("hi", "on", "dej")`: the global codeStr renders `hej` and a code-cache row
    // renders `på`, but nothing reached `dej`. The quiz only works if two of the words have the same
    // length, so that the Set collapses their lengths and the sum comes out wrong (5, not 7). hi/to/you
    // keeps that: 2, 2, 3. Scoped to string literals only. An id entry would also rename the bare `på`
    // in the Treasure Island frequency report of the same lab, which is data from the Swedish text.
    // The FreqMapBuilder REPL with the same three words is clamped in the .tex instead, because its
    // output echoes the words as bare tokens.
    "w09-setmap-lab" -> Map("på" -> "to", "dej" -> "you"),
    // The same half-translated `"hej" + " på " + "dej"` concatenation (rendered `"hi" + " på " + "dej"`)
    // on two w01 slides, and the Java for-each slide's `{"hej", "på", "dej"}` (rendered
    // `{"hi", "on", "dej"}`). No output echoes the words, so string entries suffice. Measured with
    // renderCodeIds and a marker: these are the only code-region literals `på`/` på `/`dej` in each file.
    "lect-w01-intro" -> Map(" på " -> " to ", "dej" -> "you"),
    "lect-wjava-body" -> Map("på" -> "to", "dej" -> "you"),
  )
  /** Per-file whole-literal string map for a mirror-relative path (empty = just the global codeStr). */
  def codeStrFor(relPath: String): Map[String, String] =
    perFileCodeStr.iterator.collect { case (k, m) if relPath.contains(k) => m }.flatten.toMap

  // Mirror-relative path substrings whose inline Scala-code envs SKIP the renderCodeIds pass entirely.
  val optOut: Set[String] = Set()
  /** Per-file override map for a mirror-relative path (empty = just the global id applies). */
  def overridesFor(relPath: String): Map[String, String] =
    perFileId.iterator.collect { case (k, m) if relPath.contains(k) => m }.flatten.toMap
  def isOptedOut(relPath: String): Boolean = optOut.exists(relPath.contains)
