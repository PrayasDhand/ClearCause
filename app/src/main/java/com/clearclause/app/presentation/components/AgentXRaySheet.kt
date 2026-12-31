package com.clearclause.app.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.clearclause.app.R
import com.clearclause.app.domain.model.AuditResult
import com.clearclause.app.domain.model.DriftStatus
import com.clearclause.app.domain.model.EvalSuiteReport
import com.clearclause.app.domain.model.SpanStatus
import com.clearclause.app.presentation.theme.AmberWarn
import com.clearclause.app.presentation.theme.CrimsonTrap
import com.clearclause.app.presentation.theme.EmeraldSafe
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentXRaySheet(
    result: AuditResult?,
    evalReport: EvalSuiteReport?,
    isRunningEval: Boolean,
    onRunEvals: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.xray_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(stringResource(R.string.xray_tab_trace)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(stringResource(R.string.xray_tab_evals)) }
                )
            }

            if (selectedTab == 0) {
                TraceTabContent(result)
            } else {
                EvalsTabContent(evalReport, isRunningEval, onRunEvals)
            }
        }
    }
}

@Composable
private fun TraceTabContent(result: AuditResult?) {
    if (result == null) {
        Text(
            text = stringResource(R.string.xray_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        XRayStatChip(Modifier.weight(1f), stringResource(R.string.xray_total_latency), "${result.totalLatencyMs} ms")
        XRayStatChip(Modifier.weight(1f), stringResource(R.string.xray_total_tokens), "${result.totalTokens}")
        XRayStatChip(
            Modifier.weight(1f),
            stringResource(R.string.xray_est_cost),
            "$${String.format(Locale.US, "%.5f", result.totalCostUsd)}"
        )
    }

    Text(
        text = "Model: ${result.modelUsed}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    result.traces.forEach { span ->
        val badgeColor = when (span.status) {
            SpanStatus.SUCCESS -> EmeraldSafe
            SpanStatus.RETRIED, SpanStatus.FALLBACK -> AmberWarn
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(span.agentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Surface(shape = RoundedCornerShape(8.dp), color = badgeColor.copy(alpha = 0.16f)) {
                        Text(
                            text = "${span.status.name} • ${span.latencyMs}ms",
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = "${span.role} • Tokens: ${span.inputTokens + span.outputTokens}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(text = span.detail, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun EvalsTabContent(
    report: EvalSuiteReport?,
    isRunning: Boolean,
    onRunEvals: () -> Unit
) {
    Text(text = stringResource(R.string.eval_header), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text(
        text = stringResource(R.string.eval_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Button(
        onClick = onRunEvals,
        enabled = !isRunning,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        if (isRunning) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(stringResource(R.string.eval_running))
        } else {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.size(6.dp))
            Text(stringResource(R.string.eval_run_button))
        }
    }

    if (report != null) {
        val driftColor = when (report.driftStatus) {
            DriftStatus.NOMINAL -> EmeraldSafe
            DriftStatus.LATENCY_DRIFT_WARN -> AmberWarn
            DriftStatus.ACCURACY_REGRESSION -> CrimsonTrap
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            XRayStatChip(Modifier.weight(1f), stringResource(R.string.eval_pass_rate), "${report.overallPassRatePct}%")
            XRayStatChip(Modifier.weight(1f), stringResource(R.string.eval_avg_latency), "${report.avgLatencyMs}ms")
            XRayStatChip(Modifier.weight(1f), stringResource(R.string.eval_drift_status), report.driftStatus.name)
        }

        HorizontalDivider()

        report.results.forEach { caseRes ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(caseRes.caseName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (caseRes.passed) "PASS" else "FAIL",
                            color = if (caseRes.passed) EmeraldSafe else CrimsonTrap,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(text = caseRes.notes, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "Latency Drift: ${caseRes.latencyDeltaPct}% • Token Drift: ${caseRes.tokenDeltaPct}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (caseRes.driftAlertTriggered) driftColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun XRayStatChip(modifier: Modifier = Modifier, label: String, value: String) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}
