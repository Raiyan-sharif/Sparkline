package raiyan.student.sparklin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import raiyan.student.sparklin.model.SurgeOutcome
import raiyan.student.sparklin.model.TileType
import raiyan.student.sparklin.ui.theme.OscilloscopeColors

@Composable
fun DraftScreen(
    outcome: SurgeOutcome,
    draftOptions: List<TileType>,
    onSelectDraftTile: (TileType) -> Unit,
    onProceedNextSector: () -> Unit
) {
    Dialog(onDismissRequest = {}) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = OscilloscopeColors.PanelBg),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(
                2.dp,
                if (outcome.survived) OscilloscopeColors.DemandEmerald else OscilloscopeColors.ThermalRed
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Outcome Header
                Text(
                    text = if (outcome.survived) "SURGE CONTAINED!" else "SECTOR OVERLOAD!",
                    color = if (outcome.survived) OscilloscopeColors.DemandEmerald else OscilloscopeColors.ThermalRed,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Text(
                    text = outcome.message,
                    color = Color.White,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Monospace
                )

                // Stats breakdown
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(OscilloscopeColors.BlueprintGrid.copy(alpha = 0.5f))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "⚡ Powered Nodes: ${outcome.poweredNodesCount} / ${outcome.totalDemandNodesCount}",
                            color = OscilloscopeColors.TraceCyan,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "💥 Blown Fuses: ${outcome.blownFusesCount}",
                            color = OscilloscopeColors.FuseOrange,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "💣 Exploded Capacitors: ${outcome.explodedCapacitorsCount}",
                            color = OscilloscopeColors.ThermalRed,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Text(
                    text = "DRAFT SPECIALIZED TILE:",
                    color = OscilloscopeColors.GeneratorGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                // 3 Draft Options
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    draftOptions.forEach { tileType ->
                        DraftCardItem(
                            tileType = tileType,
                            onSelect = { onSelectDraftTile(tileType) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onProceedNextSector,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OscilloscopeColors.TraceCyan,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "ADVANCE TO NEXT SECTOR →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
private fun DraftCardItem(
    tileType: TileType,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(OscilloscopeColors.PanelBg)
            .border(1.dp, OscilloscopeColors.TraceCyan, RoundedCornerShape(8.dp))
            .clickable { onSelect() }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = tileType.displayName,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = tileType.tradeOff,
                color = OscilloscopeColors.OffText,
                fontSize = 9.sp,
                textAlign = TextAlign.Center,
                maxLines = 3,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
