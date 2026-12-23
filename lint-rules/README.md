# lint-rules (`com.stifler.lint_rules`)

Custom ktlint ruleset published as a JVM library.

- Artifact: `com.stifler.libs:lint-rules:0.1.0`
- Kotlin package: `com.stifler.lint_rules`
- Rule set ID: `stifler`
- Current rules:
  - `stifler:no-double-bang` — bans `!!` and points to safe calls, early
    returns, or `requireNotNull`.

The jar registers `com.stifler.lint_rules.StiflerRuleSetProvider` through
`META-INF/services/com.pinterest.ktlint.cli.ruleset.core.api.RuleSetProviderV3`.
It only depends on `ktlint-cli-ruleset-core`; it is a build-time lint dependency,
not an Android runtime library, so it is intentionally excluded from `:all`.

## Use with kotlinter

```kotlin
plugins {
    id("org.jmailen.kotlinter") version "<kotlinter-version>"
}

dependencies {
    // From Maven / publishToMavenLocal
    ktlint("com.stifler.libs:lint-rules:0.1.0")

    // Or from JitPack after tagging the repo:
    // ktlint("com.github.<owner>.AndroidLibs:lint-rules:v0.1.0")
}
```

Keep `ktlint` in [`../gradle/libs.versions.toml`](../gradle/libs.versions.toml)
in lockstep with the ktlint engine version bundled by your kotlinter version.
`ktlint` is currently `1.8.0`.

## `.editorconfig`

The root [`../.editorconfig`](../.editorconfig) is the editable source of truth
for this repository. It is also bundled into the jar as:

```text
com/stifler/lint_rules/editorconfig/default.editorconfig
```

Changing the root `.editorconfig` and rebuilding updates the bundled copy. A
consuming project should copy that template (or use its own `.editorconfig`) and
edit it freely — its local `.editorconfig` always takes precedence.

Formatting defaults currently include:

```editorconfig
root = true

[*]
charset = utf-8
end_of_line = lf
insert_final_newline = true
trim_trailing_whitespace = true
indent_style = space
indent_size = 4

[*.{kt,kts}]
ktlint_code_style = android_studio
ktlint_function_naming_ignore_when_annotated_with = Composable
max_line_length = 100
```

Custom rules use standard ktlint rule toggles:

```editorconfig
[*.{kt,kts}]
# Disable one custom rule
ktlint_stifler_no-double-bang = disabled

# Or disable the whole custom rule set
ktlint_stifler = disabled
```

## Add a new rule

1. Add a `Rule` implementation under
   `src/main/kotlin/com/stifler/lint_rules/`. Use the shared `RULE_SET_ID`
   constant:

   ```kotlin
   class ExampleRule :
       Rule(
           ruleId = RuleId("$RULE_SET_ID:example-rule"),
           about = Rule.About(
               maintainer = "stifler",
               repositoryUrl = "https://github.com/vodolazskyi/AndroidLibs",
           ),
       ),
       RuleAutocorrectApproveHandler {
       override fun beforeVisitChildNodes(
           node: ASTNode,
           emit: (offset: Int, errorMessage: String, canBeAutoCorrected: Boolean) -> AutocorrectDecision,
       ) {
           // inspect node and call emit(...)
       }
   }
   ```

2. Register it in `StiflerRuleSetProvider.getRuleProviders()`:

   ```kotlin
   override fun getRuleProviders(): Set<RuleProvider> =
       setOf(
           RuleProvider { NoDoubleBangRule() },
           RuleProvider { ExampleRule() },
       )
   ```

3. For configurable behavior, declare ktlint `EditorConfigProperty` values on
   the rule so projects can override them from `.editorconfig`.

Ktlint rule set IDs must match `[a-z]+(-[a-z]+)*`, so the rule set ID stays
`stifler` even though the package/artifact uses `lint_rules` / `lint-rules`.

## Build and publish locally

```bash
./gradlew :lint-rules:jar
./gradlew :lint-rules:publishToMavenLocal
```

The sources jar, javadoc jar, and POM are produced by the shared JVM publishing
convention (`com.stifler.libs.build_logic.jvm.publishing`).
