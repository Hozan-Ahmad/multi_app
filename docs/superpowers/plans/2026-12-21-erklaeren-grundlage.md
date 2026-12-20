# Klasse pro Kind und Erklärungen – Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Each child gets a school year (VS1–MS4). The menu shows topics by year. Multiplizieren and Dividieren get an explanation screen in 4 steps plus a "Probier selbst" question.

**Architecture:**
- The grade and topic rules live in pure Kotlin files without Android, tested with JUnit like `ProfileRules`.
- Explanations are data (`Explanation`) in their own content file, so a later topic only adds data.
- One new screen, `ExplainActivity`, renders any `Explanation`. A small custom `PictureView` draws the pictures on a Canvas.

**Tech Stack:** Kotlin 2.0.21, Android framework only (no AndroidX), UI built in code via `Ui.kt` helpers, JUnit 4.

**Spec:** `docs/superpowers/specs/2026-12-21-erklaeren-grundlage-design.md` (read it; it holds all user-facing texts). Mockups: https://claude.ai/artifact/8XHcsTWzoFiDDFkb7dKfLU, third row (`Thema`, `ErklaerA`, `ErklaerB`).

## Global Constraints

- Do not rename the prefs files `progress`, `progress_<id>` or `profiles`, or any existing key in them. The new key is `grade_<id>` in `profiles`.
- Do not rename `MainActivity`. Do not touch `app/einmaleins.keystore`, gradle files, the workflow, or permissions.
- No new libraries, including test-only ones (no Robolectric).
- A missing or unknown grade means `VS2`.
- Grade labels: "1. Klasse Volksschule" … "4. Klasse Volksschule", "1. Klasse Mittelschule" … "4. Klasse Mittelschule".
- Order of grades: VS1, VS2, VS3, VS4, MS1, MS2, MS3, MS4.
- Colours from `Ui`: Multiplizieren `Ui.BLUE`, Dividieren `Ui.PINK`, Merke card `Ui.HINT_BG`. Feedback: right `Ui.GREEN_LIGHT` with text `Ui.GREEN_EDGE`; wrong `Ui.ORANGE_LIGHT` with text `Ui.ORANGE_TEXT`.
- At most 2–3 short sentences per explanation step. Use the texts from the spec word for word.
- The explanation gives no stars and does not call `Progress.roundFinished()`.
- Build/test command:

  ```bash
  export JAVA_HOME=$HOME/.local/share/jdks/temurin-17 ANDROID_HOME=$HOME/Android/Sdk; VERSION_CODE=21  # Handy hat 20 ./gradlew test assembleDebug lintDebug --console=plain -q
  ```

## Review Focus

1. **A corrupt or unknown value in `grade_<id>`** (for example "XY" or "") must read as VS2 and must not crash. *Test in Task 1.*
2. **A deleted child's grade must not stick around.** `Profiles.delete` removes `grade_<id>`, and a new child always gets an explicit grade. *Key-name test in Task 1; the phone check in Task 7 covers it.*
3. **Tapping a wrong answer, then the right one, in "Probier selbst".** The feedback switches from orange to green, and every button stays tappable. *Test in Task 3 (`TryIt.check`).*
4. **Android recreating `ExplainActivity` must not jump back to step 1** (for example after the app was in the background). Save the page index in `onSaveInstanceState`. *Phone check in Task 6.*
5. **The longest label, "4. Klasse Mittelschule", in the settings row on a small screen** must fit on one or two lines and never overlap the chevron. *Phone check in Task 7.*

---

### Task 1: Grade rules

**Files:**
- Create: `app/src/main/java/com/multiapp/einmaleins/Grade.kt`
- Test: `app/src/test/java/com/multiapp/einmaleins/GradeTest.kt`

**Interfaces:**
- Produces:
  - `enum class Grade(val code: String, val label: String, val short: String) { VS1 … MS4 }`. Example values: `code` "VS1", `label` "1. Klasse Volksschule", `short` "VS 1".
  - `Grade.Companion.DEFAULT = VS2`
  - `Grade.Companion.fromCode(code: String?): Grade`, which falls back to VS2.
  - `GradeRules.key(profileId: Int): String = "grade_$profileId"`

- [ ] **Step 1: Write failing tests in `GradeTest`**

```kotlin
@Test fun missingOrUnknownIsVs2() {
    assertEquals(Grade.VS2, Grade.fromCode(null))
    assertEquals(Grade.VS2, Grade.fromCode(""))
    assertEquals(Grade.VS2, Grade.fromCode("XY"))
}
@Test fun codesRoundTrip() { Grade.entries.forEach { assertEquals(it, Grade.fromCode(it.code)) } }
@Test fun orderAndLabels() {
    assertEquals(listOf("VS1","VS2","VS3","VS4","MS1","MS2","MS3","MS4"), Grade.entries.map { it.code })
    assertEquals("4. Klasse Mittelschule", Grade.MS4.label)
    assertEquals("1. Klasse Volksschule", Grade.VS1.label)
}
@Test fun keyName() { assertEquals("grade_3", GradeRules.key(3)) }
```

- [ ] **Step 2: Run the tests** with `./gradlew test --console=plain -q` (env from Global Constraints). Expected: compile FAIL (unresolved `Grade`).
- [ ] **Step 3: Implement `Grade.kt`** as described in the Interfaces block. Use `entries.firstOrNull { it.code == code } ?: VS2`.
- [ ] **Step 4: Run the tests.** Expected: PASS, and all old tests still pass.
- [ ] **Step 5: Commit** with the message "Klassen VS1–MS4 als Regeln".

### Task 2: Store the grade in profiles

**Files:**
- Modify: `app/src/main/java/com/multiapp/einmaleins/Profiles.kt`

**Interfaces:**
- Consumes: `Grade`, `GradeRules.key` (Task 1)
- Produces:
  - `data class Profile(val id: Int, val name: String, val avatar: String, val grade: Grade = Grade.DEFAULT)`
  - `Profiles.all` fills `grade` from `fromCode(p.getString(GradeRules.key(id), null))`.
  - `Profiles.create(context, name, avatar, grade: Grade): Profile` writes `grade.code`.
  - `Profiles.setGrade(context, id: Int, grade: Grade)`
  - `Profiles.delete` additionally calls `.remove(GradeRules.key(id))`.

- [ ] **Step 1: Make the changes listed above.** Keep every other line of `Profiles` and `ProfileRules` unchanged. In `MainActivity`, keep the code compiling by passing `Grade.DEFAULT` in the `create` call for now; Task 4 replaces it.
- [ ] **Step 2: Build and test.** Expected: PASS. There is no unit test because this is Android storage; the rules are covered by Task 1 and the behaviour by the phone check in Task 7.
- [ ] **Step 3: Commit** with the message "Klasse pro Kind speichern".

### Task 3: Topics and explanation content

**Files:**
- Create: `app/src/main/java/com/multiapp/einmaleins/Topics.kt` (model, list, split)
- Create: `app/src/main/java/com/multiapp/einmaleins/Explanations.kt` (content for MULTIPLY and DIVIDE)
- Test: `app/src/test/java/com/multiapp/einmaleins/TopicsTest.kt`

**Interfaces:**
- Consumes: `Grade`, `Op`
- Produces (all pure Kotlin, no Android imports):
  - `data class Piece(val text: String, val colored: Boolean = false)`
  - `sealed interface Picture`, with these members:
    - `data class Dots(val rows: Int, val perRow: Int)`
    - `data class DotsSwap(val a: Int, val b: Int)`: a×b dots, and next to them b×a
    - `data class Plates(val plates: Int, val perPlate: Int, val highlight: Int = -1)`: apples on plates, plate `highlight` emphasised
    - `object None`
  - `data class Step(val title: String, val picture: Picture, val formula: List<Piece>, val text: String, val lines: List<String> = emptyList())`. `text` may contain `**bold**`. `lines` is the 3 trick lines of step 3.
  - `data class TryIt(val question: String, val choices: List<Int>, val answer: Int, val right: String, val wrong: String) { fun check(choice: Int): Boolean = choice == answer }`
  - `data class Explanation(val steps: List<Step>, val merke: List<String>, val tryIt: TryIt) { val pageCount get() = steps.size + 2 }`. The pages are: steps…, Merke, Probier selbst.
  - `data class Topic(val id: String, val op: Op, val grade: Grade, val explanation: Explanation) { val title get() = op.title }`
  - `object Topics { val ALL: List<Topic>; fun byOp(op: Op): Topic; fun forGrade(g: Grade): Pair<List<Topic>, List<Topic>> }`. `forGrade` returns (own grade, earlier grades), each in `ALL` order.
  - `Explanations.MULTIPLY`, `Explanations.DIVIDE`
- Content: take it exactly from spec section 5. Pieces marked "(farbig)" there get `colored = true`. For example, step 1 of Multiplizieren is `3 × `, `4`★, ` = `, `4`★, ` + `, `4`★, ` + `, `4`★, ` = 12` (★ = colored). Pictures: MULTIPLY uses `Dots(3,4)`, `DotsSwap(3,4)`, `None`. DIVIDE uses `Plates(3,4,highlight=0)` twice, then `None`. The `right` text: "Richtig! 4 × 5 = 20" and "Richtig! 20 : 4 = 5".

- [ ] **Step 1: Write failing tests**

```kotlin
@Test fun bothTopicsAreSecondGrade() { assertEquals(listOf(Grade.VS2, Grade.VS2), Topics.ALL.map { it.grade }) }
@Test fun splitPerGrade() {
    val (own2, rev2) = Topics.forGrade(Grade.VS2); assertEquals(listOf(Op.MULTIPLY, Op.DIVIDE), own2.map { it.op }); assertTrue(rev2.isEmpty())
    val (own1, rev1) = Topics.forGrade(Grade.VS1); assertTrue(own1.isEmpty()); assertTrue(rev1.isEmpty())
    for (g in listOf(Grade.VS3, Grade.VS4, Grade.MS1, Grade.MS2, Grade.MS3, Grade.MS4)) {
        val (own, rev) = Topics.forGrade(g); assertTrue(own.isEmpty()); assertEquals(listOf(Op.MULTIPLY, Op.DIVIDE), rev.map { it.op })
    }
}
@Test fun everyExplanationHasFourStepsAndAValidQuestion() {
    for (t in Topics.ALL) {
        val e = t.explanation
        assertEquals(4, e.steps.size + 1)          // 3 Schritte + Merke
        assertEquals(5, e.pageCount)
        assertTrue(e.merke.size in 2..3)
        assertEquals(3, e.tryIt.choices.size)
        assertTrue(e.tryIt.answer in e.tryIt.choices)
    }
}
@Test fun tryItChecksAnswers() {
    val t = Explanations.MULTIPLY.tryIt
    assertFalse(t.check(9)); assertTrue(t.check(20))   // erst falsch, dann richtig
    assertEquals(listOf(9, 20, 45), t.choices)
    assertEquals(listOf(5, 16, 80), Explanations.DIVIDE.tryIt.choices)
}
@Test fun onlyTheFoursAreColouredInStepOne() {
    val f = Explanations.MULTIPLY.steps[0].formula
    assertEquals("3 × 4 = 4 + 4 + 4 = 12", f.joinToString("") { it.text })
    assertEquals(listOf("4", "4", "4", "4"), f.filter { it.colored }.map { it.text })
    assertTrue(Explanations.MULTIPLY.steps[1].formula.none { it.colored })
}
@Test fun byOpFindsTopic() { assertEquals(Op.DIVIDE, Topics.byOp(Op.DIVIDE).op) }
```

- [ ] **Step 2: Run the tests.** Expected: compile FAIL.
- [ ] **Step 3: Implement `Topics.kt` and `Explanations.kt`** following the Interfaces block. `forGrade` uses `Grade.ordinal` for "earlier".
- [ ] **Step 4: Run the tests.** Expected: PASS.
- [ ] **Step 5: Commit** with the message "Themen und Erklär-Inhalte für Multiplizieren und Dividieren".

### Task 4: Grade picker (new child and settings)

**Files:**
- Create: `app/src/main/java/com/multiapp/einmaleins/GradePicker.kt`
- Modify: `MainActivity.kt` (create dialog), `SettingsActivity.kt` (new row)

**Interfaces:**
- Consumes: `Grade`, `Profiles.create(…, grade)`, `Profiles.setGrade`
- Produces: `fun Context.gradePicker(initial: Grade, onPick: (Grade) -> Unit): LinearLayout`. It has:
  - the label "Volksschule" and a row of 4 buttons "1"–"4",
  - the label "Mittelschule" and a row of 4 buttons "1"–"4".
  
  The selected button has a `Ui.YELLOW` background, like the animal picker. Each button's `contentDescription` is `grade.label`.

- [ ] **Step 1: Implement `gradePicker`.** Reuse `Ui.grid(4, …)` and the same selected/unselected styling as the avatar cells in `MainActivity`.
- [ ] **Step 2: Update the create dialog.** After the animal grid, add `text("Klasse:", 17f, center = false)` and `gradePicker(Grade.DEFAULT) { grade = it }`. Pass `grade` to `Profiles.create`.
- [ ] **Step 3: Add a settings row.** Between the sound row and "Kind wechseln", add `settingRow(R.drawable.ic_grid, profile.grade.label)` with a chevron. It opens an `AlertDialog` titled "Klasse" containing `gradePicker(profile.grade)`, with buttons "Speichern" (calls `Profiles.setGrade`, then `render`) and "Abbrechen". Set `maxLines = 2` on the row title.
- [ ] **Step 4: Build, test and lint.** Expected: tests pass, lint has 0 errors.
- [ ] **Step 5: Commit** with the message "Klasse beim Anlegen und in den Einstellungen wählen".

### Task 5: Menu by grade

**Files:**
- Modify: `HubActivity.kt`

**Interfaces:**
- Consumes: `Topics.forGrade(profile.grade)`, the existing `opCard(op, stars)`

- [ ] **Step 1: Replace the `for (op in Op.entries)` loop.**
  - Add an `opCard(t.op, …)` for each own topic.
  - If there are no own topics, add a dashed card (same style as "Weitere Übungen kommen bald") with the text `"Themen für die ${profile.grade.label} kommen bald"`.
  - If there are review topics, add a heading `text("Wiederholen", 21f, Font.TITLE, center = false)` with `fullWidth(24)`, followed by their op cards.
  - Keep the final "Weitere Übungen kommen bald" card.
- [ ] **Step 2: Build and test.** Expected: PASS.
- [ ] **Step 3: Commit** with the message "Hauptmenü zeigt Themen der Klasse und „Wiederholen“".

### Task 6: Explanation screen

**Files:**
- Create: `app/src/main/java/com/multiapp/einmaleins/PictureView.kt`
- Create: `app/src/main/java/com/multiapp/einmaleins/ExplainActivity.kt`
- Modify: `PracticeActivity.kt` (yellow "So geht's" card), `AndroidManifest.xml` (register `.ExplainActivity` as portrait, like the others)

**Interfaces:**
- Consumes: `Topics.byOp`, `Explanation`, `Step`, `Picture`, `Piece`, `TryIt`, `Ui.withOp` and `Ui.op`
- Produces:
  - `class PictureView(context, picture: Picture, color: Int) : View`. It draws on a Canvas:
    - `Dots`: circles in `color`.
    - `DotsSwap`: two dot blocks with "=" between them.
    - `Plates`: light circles with apples in `color`; the highlighted plate gets a `color` ring.
    - `None`: height 0.
  - `ExplainActivity`, started with `Intent(…).withOp(op)`.

Screen, as in mockup `ErklaerA`:
- **Header row:** X `iconButton(R.drawable.ic_close …)` that calls `finish()`, 4 progress bars, and the label "x von 4". On the "Probier selbst" page all bars are filled and the label reads "Probier selbst".
- **Step card** (`card()`): title in `Ui.color(op)` at 24sp in `Font.TITLE`, then the `PictureView`, then the formula, then the text.
  - Build the formula as one `SpannableString`: colored pieces get `ForegroundColorSpan(Ui.color(op))`, the rest is `Ui.INK`, 32sp `Font.TITLE_BOLD`.
  - In the text, `**…**` becomes bold via `StyleSpan(BOLD)`, 18sp.
  - The trick `lines` appear as three rows.
- **Merke card:** `Ui.HINT_BG` background, hero (`R.drawable.hero`, 64dp) with "Merke!", then the rules as a numbered list.
- **Probier selbst:** the question, 3 chunky choice buttons, and a feedback box. A wrong choice shows `tryIt.wrong` in orange; a right choice shows `tryIt.right` in green. Buttons stay enabled.
- **Bottom:** a white "Zurück" button (finishes the screen on page 0), and "Weiter" in `Ui.color(op)`. On the last page "Weiter" is replaced by the green "Jetzt üben!", which calls `finish()`.
- **State:** `page` and `chosen` (Int?) are saved in `onSaveInstanceState`. "Zurück" and "Weiter" keep `chosen`.
- **PracticeActivity:** right after the header, add a `pressable(Ui.YELLOW, Ui.YELLOW_EDGE, 26)` card containing:
  - a white 64dp box with the `R.drawable.ic_bulb` icon in `Ui.YELLOW_EDGE` (if that drawable is missing, add it to `tools/zeichnungen.py` like the other icons and regenerate),
  - the title "So geht's" (23sp, `Font.TITLE`),
  - the subtitle "Erklärung in 4 kurzen Schritten",
  - a chevron.
  
  Tapping the card opens `ExplainActivity` with `withOp(op)`. Leave the rest of the screen unchanged.

- [ ] **Step 1: Implement `PictureView`** (`ic_close`, `ic_bulb`, `hero` already exist in `res/drawable`).
- [ ] **Step 2: Implement `ExplainActivity`, register it in the manifest, and add the PracticeActivity card.**
- [ ] **Step 3: Build, test and lint.** Expected: tests pass, lint has 0 errors and no NewApi.
- [ ] **Step 4: Commit** with the message "Erklär-Bildschirm „So geht's“ für Multiplizieren und Dividieren".

### Task 7: Check on the phone and open the PR

- [ ] **Step 1: Install.** Run `~/Android/Sdk/platform-tools/adb install -r app/build/outputs/apk/debug/app-debug.apk`. Expected: "Success". **Never uninstall and never use `pm clear`.**
- [ ] **Step 2: Check the real children.** They show "2. Klasse Volksschule" in the settings, keep their old star counts, and see the same menu as before.
- [ ] **Step 3: Create the test child "Probe" with grade MS 2.**
  - The menu shows "Themen für die 2. Klasse Mittelschule kommen bald" and, under "Wiederholen", Multiplizieren and Dividieren.
  - Switch to VS 1 in the settings: only the "kommen bald" card is shown.
  - The label "4. Klasse Mittelschule" fits in the settings row (Review Focus 5).
- [ ] **Step 4: Go through both explanations.**
  - All 5 pages appear with the correct colours (only the 4s are blue or pink).
  - Pick a wrong answer, then the right one.
  - Go Zurück and Weiter: the chosen answer is still there.
  - Put the app in the background and back, or run `adb shell am kill com.multiapp.einmaleins` while it is backgrounded: the screen stays on the same page (Review Focus 4).
  - "Jetzt üben!" leads back to the topic page.
- [ ] **Step 5: Delete "Probe" with a long press.** Check the title "Probe löschen?" first. Confirm that `grade_<id>` is gone: `adb shell run-as com.multiapp.einmaleins cat shared_prefs/profiles.xml`.
- [ ] **Step 6: Push and open the PR.** Run `git push -u origin erklaeren-grundlage`, then `gh pr create`. Write the body in German for the user and end it with the Claude Code line. Do not merge until the user says "übernehmen".
