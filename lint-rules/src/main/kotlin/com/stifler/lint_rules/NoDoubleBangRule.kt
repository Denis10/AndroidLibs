package com.stifler.lint_rules

import com.pinterest.ktlint.rule.engine.core.api.AutocorrectDecision
import com.pinterest.ktlint.rule.engine.core.api.Rule
import com.pinterest.ktlint.rule.engine.core.api.RuleAutocorrectApproveHandler
import com.pinterest.ktlint.rule.engine.core.api.RuleId
import org.jetbrains.kotlin.com.intellij.lang.ASTNode

/**
 * Bans the non-null assertion operator (!!). Prefer safe calls, early returns,
 * or requireNotNull — a crash from a stale assumption is a runtime surprise.
 */
class NoDoubleBangRule :
    Rule(
        ruleId = RuleId("$RULE_SET_ID:no-double-bang"),
        about =
            Rule.About(
                maintainer = "stifler",
                repositoryUrl = "https://github.com/vodolazskyi/AndroidLibs",
            ),
    ),
    RuleAutocorrectApproveHandler {
    override fun beforeVisitChildNodes(
        node: ASTNode,
        emit: (offset: Int, errorMessage: String, canBeAutoCorrected: Boolean) -> AutocorrectDecision,
    ) {
        // Only punctuation tokens carry the "!!" text.
        if (node.text == "!!") {
            emit(
                node.startOffset,
                "Non-null assertion (!!) is banned; use safe calls, early returns, or requireNotNull",
                false,
            )
        }
    }
}
