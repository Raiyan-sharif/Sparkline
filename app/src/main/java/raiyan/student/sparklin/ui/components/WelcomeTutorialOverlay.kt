package raiyan.student.sparklin.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.window.DialogProperties
import raiyan.student.sparklin.ui.theme.OscilloscopeColors

data class TutorialStep(
    val title: String,
    val badgeText: String,
    val badgeColor: Color,
    val description: String,
    val bulletPoints: List<String>
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun WelcomeTutorialOverlay(
    onStartGame: () -> Unit
) {
    val steps = listOf(
        TutorialStep(
            title = "WELCOME TO SPARKLINE",
            badgeText = "GRID OPERATOR",
            badgeColor = OscilloscopeColors.TraceCyan,
            description = "Sparkline is a minimalist electrical grid puzzle-roguelite. You control the network itself—placing wires, splitters, and fuses to survive escalating power surges.",
            bulletPoints = listOf(
                "⚡ Route electrical voltage from Generators to Sector Nodes.",
                "🔥 Balance current load to prevent devastating thermal meltdowns.",
                "🛡️ Survive round surges to earn credits & draft advanced components."
            )
        ),
        TutorialStep(
            title = "BASIC CONTROLS & PLACEMENT",
            badgeText = "INTERACTION",
            badgeColor = OscilloscopeColors.GeneratorGold,
            description = "Manipulating the sector grid is intuitive and tactile:",
            bulletPoints = listOf(
                "1️⃣ PLACE: Tap a circuit card from your hand, then tap an empty grid square.",
                "2️⃣ ROTATE: Tap any placed tile on the grid to rotate it 90° clockwise.",
                "3️⃣ DISMANTLE: Long-press a placed tile to remove it and refund 80% credits."
            )
        ),
        TutorialStep(
            title = "HEAT & SURGE MECHANICS",
            badgeText = "LOAD MANAGEMENT",
            badgeColor = OscilloscopeColors.ThermalRed,
            description = "Every wire conduit has a maximum safe current limit:",
            bulletPoints = listOf(
                "🌡️ High voltage builds thermal heat. Overheated tiles short out & break lines!",
                "⚡ INITIATE SURGE: Send an electrical wave through the sector grid.",
                "💚 Keep all Demand Nodes powered to contain the surge and progress."
            )
        ),
        TutorialStep(
            title = "SPECIALIZED COMPONENTS",
            badgeText = "TILE SYNERGIES",
            badgeColor = OscilloscopeColors.CapacitorViolet,
            description = "Draft & deploy specialized circuit components to solve complex grid sectors:",
            bulletPoints = listOf(
                "🔋 CAPACITOR: Stores excess energy; discharges during surges (explodes if >100%).",
                "➡️ DIODE: Enforces 1-way power flow to prevent backflow feedback loops.",
                "🔀 SPLITTER: Divides power evenly across 2-3 output lines.",
                "⚡ FUSE: Single-use safety fuse that trips under high voltage (35V+) to protect nodes."
            )
        )
    )

    var currentStepIndex by remember { mutableIntStateOf(0) }
    val currentStep = steps[currentStepIndex]

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = OscilloscopeColors.PanelBg),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(2.dp, currentStep.badgeColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Row with Skip Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(currentStep.badgeColor.copy(alpha = 0.2f))
                            .border(1.dp, currentStep.badgeColor, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = currentStep.badgeText,
                            color = currentStep.badgeColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    TextButton(onClick = onStartGame) {
                        Text(
                            text = "SKIP TUTORIAL ▶",
                            color = OscilloscopeColors.OffText,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Step Content
                AnimatedContent(targetState = currentStepIndex, label = "stepAnim") { stepIdx ->
                    val step = steps[stepIdx]
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = step.title,
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.Monospace
                        )

                        Text(
                            text = step.description,
                            color = OscilloscopeColors.OffText,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.Monospace
                        )

                        // Bullet points card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(OscilloscopeColors.BlueprintGrid.copy(alpha = 0.6f))
                                .border(1.dp, OscilloscopeColors.PanelBorder, RoundedCornerShape(10.dp))
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                step.bulletPoints.forEach { point ->
                                    Text(
                                        text = point,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Page Indicator Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    steps.indices.forEach { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index == currentStepIndex) 10.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index == currentStepIndex) currentStep.badgeColor else OscilloscopeColors.PanelBorder
                                )
                        )
                    }
                }

                // Navigation Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStepIndex > 0) {
                        OutlinedButton(
                            onClick = { currentStepIndex-- },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("← PREV", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(60.dp))
                    }

                    if (currentStepIndex < steps.lastIndex) {
                        Button(
                            onClick = { currentStepIndex++ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = currentStep.badgeColor,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "NEXT →",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    } else {
                        Button(
                            onClick = onStartGame,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OscilloscopeColors.TraceCyan,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "START GRID MISSION ⚡",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}
