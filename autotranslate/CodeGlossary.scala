import scala.util.matching.Regex

object CodeGlossary:
  // VEGO cluster — ratified 2026-06-30 (vegomatch.scala + vego1-4 + w06-patterns), compile-verified.
  // whole-identifier rename (token-exact). longest keys are fine; token replace is exact-match, not substring.
  val id: Map[String, String] = Map(
    "Grönsak" -> "Vegetable", "grönsak" -> "vegetable", "Grönsaker" -> "Vegetables", "grönsaker" -> "vegetables",
    "Gurka" -> "Cucumber", "gurka" -> "cucumber", "ingenGurka" -> "noCucumber",
    "Tomat" -> "Tomato", "tomat" -> "tomato",
    "vikt" -> "weight", "ärRutten" -> "isRotten", "rutten" -> "rotten",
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
    // `upprepa` -> `repeat` is ratified in #993 but deliberately HELD OUT of this batch: it is a Kojo
    // command, not an example name of ours. lect-w03-functions builds its own version on the slide
    // titled "Hur fungerar egentligen `upprepa` i Kojo?", and w01-intro-lab uses it in Kojo code next to
    // `fram` and `höger`, which are not renamed. `repeat` IS Kojo's English name, so the rename would at
    // least compile — but it would leave the w01 lab reading `repeat(4): fram`, half of one command
    // vocabulary. How the English edition presents Kojo's Swedish command names is a separate question
    // for BR, so this one waits for it rather than being decided by a glossary entry.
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
    "Singelpunkt" -> "SinglePoint",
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
    // ANIMAL cluster onomatopoeia (w10-inheritance-exercise Task 3) — BR-ratified 2026-07-20: English sounds.
    "Muuuuuuu" -> "Mooooo", "Nöffnöff" -> "Oink", "Gnääääägg" -> "Neigh",
    // PERSON: the researcher's title value (Task 5 REPL: new Researcher(..., "Doktorand")) — BR-ratified 2026-07-21.
    "Doktorand" -> "PhD student",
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
      else if c == '\'' then { flush(); copyChar() }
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
    // ⚠ SCOPED, NOT GLOBAL, and that is the whole point of this entry. `ofta` and `ibland` are
    // ordinary Swedish adverbs ("often", "sometimes") and occur as PROSE about 148 and 49 times across
    // the corpus. `def ofta` / `def ibland` exist in exactly ONE file, this one, where they are the
    // two helper functions that start threads. A global entry would rewrite the adverb everywhere it
    // appears in a code environment. Ratified scoped by BR on #993.
    "w12-extra-exercise" -> Map("ofta" -> "often", "ibland" -> "sometimes"),
    // The bare half of the `najs toString` pair: `val p: Person = najs toString` is the REPL echoing
    // the literal back, and an unquoted echo is only reachable by the id map. SCOPED, not global,
    // because `najs` also appears in lect-w07-enums at `val res0: String = najs` -- and that line is a
    // bug in the SWEDISH source, which feeds `Veg.Tomato("nice")` and then echoes `najs`. Renaming it
    // here would quietly paper over a source defect that should be fixed on the Swedish side.
    "lect-w05-classes" -> Map("najs" -> "nice", "hej" -> "hi"),
    // e.g. "w01-kojo" -> Map("Färg" -> "Colour", "Röd" -> "Red", "Svart" -> "Black")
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
    "lect-w04-objects" -> Map("grön" -> "green", "exempel" -> "example", "funkar" -> "works"),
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
    // (`testa` -> `test` is already ratified globally.)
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
    "w06-patterns-exercise" -> Map("stormvind" -> "lovestorm"),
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
      "Jättegurkan" -> "The giant cucumber", "är" -> "is", "meter" -> "meters", "lång" -> "long",
      "gott" -> "tasty", "inte" -> "not", "har" -> "has", "bokstäver" -> "letters",
      "Namnet" -> "The name",
      // Two exercises in this file are BROKEN, not merely half translated, because the global
      // codeStr renames the literal `"hej"` and nothing reached the output it produces.
      //   Task 11 asks the reader to reorder `print("san"); print("!"); println("hi")` so that it
      //   prints the word shown underneath -- and the word shown is still `hejsan!`. No ordering
      //   of hi/san/! yields it, and the printed solution does not either.
      //   The `"hi" * 3` task answers itself with `value: "hejhejhej"`.
      // Fixed by making the OUTPUT follow the code: `hisan!` and `san!hi`. That is not a word, but
      // the exercise is about statement order and print vs println, and a correct exercise in a
      // made-up greeting beats a charming one the reader cannot solve. Keeping the pun would mean
      // splitting an English word across the three calls (`hel`+`lo`), which cannot be scoped: six
      // other `"hej"` literals in this same file -- the string-repeat task, three error demos and
      // the nested println -- all want `hi`.
      // `hej` also closes `hej w!` and `hej z!`, whose literals the hej cache rows now render `hi`.
      "hej" -> "hi", "hejsan" -> "hisan"),
    // `typ` -> `kind`, scoped here after the w08 regression described in the id map above. BR ratified
    // "`kind` is fine where it means a type; leave it where it is filler" (#993) -- this file is the
    // where-it-means-a-type case, `class Bil(val typ: String)` -> `class Car(val kind: String)`, three
    // renderings. The w08 template keeps `typ`: Swedish, but not wrong English, and what those skeleton
    // placeholders should say is a separate question.
    "w05-classes-exercise" -> Map("typ" -> "kind"),
    // the same where-it-means-a-type case in the Kojo "strange names" program: the parameter `typ: String`
    // and its uses `namn+": "+typ`, `typ.size`. It rendered `kind` under the old global entry; scoping it
    // in #1017 would otherwise quietly revert it to `typ`.
    "w01-intro-lab" -> Map("typ" -> "kind"),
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
    "w04-objects-exercise" -> Map("fyll" -> "fill", "ord" -> "words", "meningar" -> "sentences", "funkar" -> "works"),
    "lect-w07-seq" -> Map("fyll" -> "fill", "hej" -> "hi"),
    // `hej` in four more files whose ONLY hej literal is the bare `"hej"`, which the global codeStr
    // already renders `hi`. Scoped and not global, because other files mix in compound literals
    // (`"hej 42"`, `"hej hej hemskt mycket hej"`, `"hej w!"`, `"hejsan"`) that a bare-token entry
    // cannot reach -- renaming the echo there would CREATE the desync instead of closing it.
    "lect-w09-collections" -> Map("hej" -> "hi"),
    "w07-sequences-exercise" -> Map("hej" -> "hi"),
    "w09-setmap-lab" -> Map("hej" -> "hi"),
    "lect-wjava-body" -> Map("fyll" -> "fill"),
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
    // the LITERAL halves of the two w01 exercises fixed in perFileId above.
    // `hejhejhej` is the answer to `"hi" * 3`, quoted in prose as \code{"hejhejhej"}; an inline
    // \code is a code region, so a whole-literal key reaches it. No arithmetic rides on it -- the
    // solution states the value only, not its length.
    // `hejsan svejsan` is collateral: it is the only OTHER bare `hejsan` in the file, in the
    // missing-parenthesis solution, and the perFileId entry renames its echo. Renaming the literal
    // too keeps that pair agreeing. Both halves stay a nonsense rhyme, which is what the Swedish is.
    "w01-intro-exercise" -> Map(
      "hejhejhej" -> "hihihi",
      "hejsan svejsan" -> "hisan svejsan"),
    // The w11 demos are throwaway example data and the file's transcripts are clamped, so `hej` is safe
    // HERE and nowhere else. The unquoted REPL echoes in this same file (`= Pair(hej,42)`) are covered by
    // the `"hej" -> "hi"` entry in perFileId above, which renames identifier tokens in code regions.
    // Every key here was verified to occur in lect-w11-context.tex and in no other source file, so
    // moving them out of the global map is a no-op for the mirror. `hej` is deliberately NOT here yet:
    // see the note in codeStr above and #990.
    "lect-w11-context" -> Map(
      // s-interpolated: only the prose between the $refs differs
      "$this har behandlat $x" -> "$this has treated $x",
      "syrlig" -> "tart",   // Tomat's taste in the intersection-type demo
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
