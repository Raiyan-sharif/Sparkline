package raiyan.student.sparklin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import raiyan.student.sparklin.ui.theme.OscilloscopeColors

@Composable
fun HowToPlayDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = OscilloscopeColors.PanelBg),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(2.dp, OscilloscopeColors.TraceCyan)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "⚡ HOW TO PLAY SPARKLINE",
                    color = OscilloscopeColors.TraceCyan,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HelpSection(
                        title = "1. OBJECTIVE",
                        desc = "Connect Power Generators (Gold) to Demand Nodes (Green) across city sectors to survive electrical surges."
                    )

                    HelpSection(
                        title = "2. CONTROLS",
                        desc = "• Tap a card in your hand -> Tap an empty grid square to build.\n• Tap a placed tile to ROTATE it by 90°.\n• Long-press a tile to DISMANTLE and refund credits."
                    )

                    HelpSection(
                        title = "3. HEAT & SURGES",
                        desc = "• Routing heavy voltage builds THERMAL HEAT. Overheated wires short out!\n• Tap INITIATE SURGE to send an electrical wave through the sector grid."
                    )

                    HelpSection(
                        title = "4. TILE SYNERGIES",
                        desc = "• CAPACITOR: Stores excess energy during low demand; discharges in surges (explodes if >100%).\n• DIODE: Enforces 1-way power flow, preventing backflow loops.\n• SPLITTER: Divides power evenly across 2-3 outputs.\n• FUSE: Blows under high voltage (35V+) to save downstream nodes.\n• OVERCLOCKER: Doubles generator power, but doubles thermal heat!"
                    )
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OscilloscopeColors.TraceCyan,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "GOT IT! RETURN TO GAME",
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
private fun HelpSection(title: String, desc: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(OscilloscopeColors.BlueprintGrid.copy(alpha = 0.6f))
            .padding(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                color = OscilloscopeColors.GeneratorGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = desc,
                color = Color.White,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
