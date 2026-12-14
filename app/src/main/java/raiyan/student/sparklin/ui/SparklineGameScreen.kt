package raiyan.student.sparklin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import raiyan.student.sparklin.model.TileType
import raiyan.student.sparklin.ui.components.DraftScreen
import raiyan.student.sparklin.ui.components.GameOverDialog
import raiyan.student.sparklin.ui.components.HowToPlayDialog
import raiyan.student.sparklin.ui.components.OscilloscopeGridCanvas
import raiyan.student.sparklin.ui.components.TileCard
import raiyan.student.sparklin.ui.components.TopBar
import raiyan.student.sparklin.ui.components.WelcomeTutorialOverlay
import raiyan.student.sparklin.ui.theme.OscilloscopeColors

@Composable
fun SparklineGameScreen(
    viewModel: SparklineViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val grid = uiState.grid

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = OscilloscopeColors.OscilloscopeBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Top HUD
                TopBar(
                    grid = grid,
                    totalHeatRatio = uiState.totalHeatRatio,
                    poweredDemandRatio = uiState.poweredDemandRatio,
                    onTriggerSurge = { viewModel.triggerSurge() },
                    onOpenHelp = { viewModel.setHelpOpen(true) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Interactive Grid Canvas
                OscilloscopeGridCanvas(
                    grid = grid,
                    selectedCell = uiState.selectedCell,
                    onCellClick = { x, y -> viewModel.onCellClicked(x, y) },
                    onCellLongClick = { x, y -> viewModel.onCellLongClicked(x, y) },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Tile Inspection / Control Panel
                SelectedTileControlPanel(
                    uiState = uiState,
                    onRotateTile = {
                        uiState.selectedCell?.let { (x, y) ->
                            viewModel.onCellClicked(x, y)
                        }
                    },
                    onRemoveTile = {
                        uiState.selectedCell?.let { (x, y) ->
                            viewModel.onCellLongClicked(x, y)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 4. Hand Circuit Cards Dock
                HandCardDock(
                    handTiles = grid.playerHand,
                    selectedTile = uiState.selectedHandTile,
                    onTileSelect = { tileType -> viewModel.selectHandTile(tileType) }
                )
            }

            // 5. Post-Surge Draft Screen Overlay
            val outcome = grid.lastSurgeOutcome
            if (uiState.isDrafting && outcome != null) {
                DraftScreen(
                    outcome = outcome,
                    draftOptions = uiState.draftOptions,
                    onSelectDraftTile = { tile ->
                        viewModel.draftTile(tile)
                    },
                    onProceedNextSector = {
                        viewModel.proceedNextSector()
                    }
                )
            }

            // 6. How To Play Dialog Overlay
            if (uiState.isHelpOpen) {
                HowToPlayDialog(
                    onDismiss = { viewModel.setHelpOpen(false) }
                )
            }

            // 7. Initial Welcome Tutorial Overlay (shown at beginning)
            if (uiState.isTutorialActive) {
                WelcomeTutorialOverlay(
                    onStartGame = { viewModel.setTutorialActive(false) }
                )
            }

            // 8. Game Over Overlay
            if (uiState.isGameOver) {
                GameOverDialog(
                    surgesSurvived = grid.totalSurgesSurvived,
                    sectorReached = grid.sectorNumber,
                    onRestart = { viewModel.restartGame() }
                )
            }
        }
    }
}

@Composable
private fun SelectedTileControlPanel(
    uiState: SparklineUiState,
    onRotateTile: () -> Unit,
    onRemoveTile: () -> Unit
) {
    val selectedCell = uiState.selectedCell
    val tile = selectedCell?.let { (x, y) -> uiState.grid.getTile(x, y) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(OscilloscopeColors.PanelBg.copy(alpha = 0.8f))
            .border(1.dp, OscilloscopeColors.PanelBorder, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        if (tile != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${tile.type.displayName} [${tile.rotation * 90}°]",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "V: ${tile.currentVoltage.toInt()}V | HEAT: ${tile.currentHeat.toInt()}/${tile.maxHeat.toInt()} ${if (tile.isBlown) "• BLOWN" else ""}",
                        color = if (tile.isBlown) OscilloscopeColors.ThermalRed else OscilloscopeColors.TraceCyan,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (tile.type.isBuildable || tile.type == TileType.DIODE || tile.type == TileType.SPLITTER) {
                        Button(
                            onClick = onRotateTile,
                            colors = ButtonDefaults.buttonColors(containerColor = OscilloscopeColors.PanelBorder),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("ROTATE ↻", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }

                    if (tile.type.isBuildable) {
                        OutlinedButton(
                            onClick = onRemoveTile,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = OscilloscopeColors.ThermalRed),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("DISMANTLE", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        } else if (selectedCell != null) {
            Text(
                text = "CELL (${selectedCell.first}, ${selectedCell.second}) SELECTED — TAP CARD FROM HAND TO PLACE",
                color = OscilloscopeColors.OffText,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                fontFamily = FontFamily.Monospace
            )
        } else {
            Text(
                text = "TAP A CELL TO INSPECT OR PLACE CIRCUIT TILE",
                color = OscilloscopeColors.OffText,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun HandCardDock(
    handTiles: List<TileType>,
    selectedTile: TileType?,
    onTileSelect: (TileType) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "CIRCUIT HAND DOCK",
            color = OscilloscopeColors.OffText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            handTiles.forEach { tileType ->
                TileCard(
                    tileType = tileType,
                    isSelected = selectedTile == tileType,
                    onClick = { onTileSelect(tileType) }
                )
            }
        }
    }
}
