package com.example.lintbasics.lint

import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import com.intellij.psi.PsiMethod
import org.jetbrains.uast.UCallExpression

class NoUiDelayDetector : Detector(), SourceCodeScanner {
    override fun getApplicableMethodNames() = listOf("delay")

    override fun visitMethodCall(context: JavaContext, node: UCallExpression, method: PsiMethod) {
        val isDataLayer = context.uastFile?.packageName?.split('.')?.contains("data") == true
        val isCoroutineDelay = method.containingClass?.qualifiedName?.startsWith("kotlinx.coroutines.") == true
        if (!isDataLayer && isCoroutineDelay) {
            context.report(
                issue = ISSUE,
                scope = node,
                location = context.getCallLocation(node, includeReceiver = false, includeArguments = false),
                message = "UI에서 응답 시간을 추측하지 말고 Repository가 완료된 상태를 관찰하세요.",
            )
        }
    }

    companion object {
        val ISSUE: Issue = Issue.create(
            id = "NoUiDelay",
            briefDescription = "UI의 임의 시간 지연 금지",
            explanation = "데모용 통신 지연은 data 패키지에서만 허용됩니다. UI는 작업 완료 상태를 관찰해야 합니다.",
            category = Category.CORRECTNESS,
            priority = 6,
            severity = Severity.ERROR,
            implementation = Implementation(NoUiDelayDetector::class.java, Scope.JAVA_FILE_SCOPE),
        )
    }
}
