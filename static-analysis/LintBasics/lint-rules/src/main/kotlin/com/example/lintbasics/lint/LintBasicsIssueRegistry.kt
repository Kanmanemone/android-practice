package com.example.lintbasics.lint

import com.android.tools.lint.client.api.IssueRegistry
import com.android.tools.lint.client.api.Vendor
import com.android.tools.lint.detector.api.CURRENT_API

class LintBasicsIssueRegistry : IssueRegistry() {
    override val issues = listOf(NoUiDelayDetector.ISSUE)
    override val api = CURRENT_API
    override val vendor = Vendor(vendorName = "LintBasics", identifier = "lintbasics")
}
