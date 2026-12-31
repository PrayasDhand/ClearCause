package com.clearclause.app.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.clearclause.app.R
import com.clearclause.app.domain.model.AuditResult
import com.clearclause.app.domain.model.RiskVerdict
import com.clearclause.app.presentation.theme.AmberWarn
import com.clearclause.app.presentation.theme.CrimsonTrap
import com.clearclause.app.presentation.theme.EmeraldSafe
import com.clearclause.app.presentation.theme.GlassBorder
import com.clearclause.app.presentation.theme.GlassSurfaceDark

@Composable
fun HistoryScreen(
    items: List<AuditResult>,
    onSelectAudit: (AuditResult) -> Unit,
    onDeleteAudit: (String) -> Unit,
    onClearAll: () -> Unit
) {
    if (items.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(R.string.history_empty_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = stringResource(R.string.history_empty_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.history_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = onClearAll) {
                    Text(stringResource(R.string.history_clear_all))
                }
            }
        }

        items(items, key = { it.id }) { audit ->
            val badgeColor = when (audit.verdict) {
                RiskVerdict.FAIR -> EmeraldSafe
                RiskVerdict.HIDDEN_FEE_DETECTED -> AmberWarn
                RiskVerdict.PREDATORY_TRAP -> CrimsonTrap
            }
            Card(
                onClick = { onSelectAudit(audit) },
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GlassBorder),
                colors = CardDefaults.cardColors(containerColor = GlassSurfaceDark)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(audit.documentTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(audit.headlineSummary, style = MaterialTheme.typography.bodySmall, color = badgeColor, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "${audit.category.name} • ${audit.totalLatencyMs}ms • ${audit.modelUsed}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeleteAudit(audit.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.history_delete))
                    }
                }
            }
        }
    }
}
