package com.stifler.lint_rules

import com.pinterest.ktlint.cli.ruleset.core.api.RuleSetProviderV3
import com.pinterest.ktlint.rule.engine.core.api.RuleProvider
import com.pinterest.ktlint.rule.engine.core.api.RuleSetId

internal const val RULE_SET_ID = "stifler"

/**
 * Registered in META-INF/services so kotlinter's `ktlint` configuration
 * (ServiceLoader) discovers the project's custom rules.
 */
class StiflerRuleSetProvider : RuleSetProviderV3(RuleSetId(RULE_SET_ID)) {
    override fun getRuleProviders(): Set<RuleProvider> =
        setOf(
            RuleProvider { NoDoubleBangRule() },
        )
}
