package raiyan.student.sparklin.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import raiyan.student.sparklin.audio.GridAudioEngine
import raiyan.student.sparklin.engine.GameEngine
import raiyan.student.sparklin.engine.SignalEngine
import raiyan.student.sparklin.model.GridTile
import raiyan.student.sparklin.model.SectorGrid
import raiyan.student.sparklin.model.SurgeOutcome
import raiyan.student.sparklin.model.TileType

data class SparklineUiState(
    val grid: SectorGrid = GameEngine.generateSector(1),
    val selectedHandTile: TileType? = null,
    val selectedCell: Pair<Int, Int>? = null,
    val draftOptions: List<TileType> = emptyList(),
    val isDrafting: Boolean = false,
    val isHelpOpen: Boolean = false,
    val isTutorialActive: Boolean = true,
    val isGameOver: Boolean = false,
    val totalHeatRatio: Float = 0f,
    val poweredDemandRatio: Pair<Int, Int> = Pair(0, 0)
)

class SparklineViewModel : ViewModel() {

    private val audio = GridAudioEngine()

    private val _uiState = MutableStateFlow(SparklineUiState())
    val uiState: StateFlow<SparklineUiState> = _uiState.asStateFlow()

    init {
        updateGridStats(_uiState.value.grid)
    }

    fun setHelpOpen(isOpen: Boolean) {
        _uiState.value = _uiState.value.copy(isHelpOpen = isOpen)
    }

    fun setTutorialActive(isActive: Boolean) {
        _uiState.value = _uiState.value.copy(isTutorialActive = isActive)
    }

    fun selectHandTile(tileType: TileType?) {
        _uiState.value = _uiState.value.copy(
            selectedHandTile = if (_uiState.value.selectedHandTile == tileType) null else tileType
        )
    }

    fun onCellClicked(x: Int, y: Int) {
        val currentState = _uiState.value
        val grid = currentState.grid
        val currentTile = grid.getTile(x, y)
        val selectedHand = currentState.selectedHandTile

        if (selectedHand != null) {
            // Attempt to place hand tile
            if (currentTile == null || currentTile.type.isBuildable) {
                if (grid.credits >= selectedHand.baseCost) {
                    val newTile = GridTile(type = selectedHand)
                    val newTiles = grid.tiles.toMutableMap()
                    newTiles[Pair(x, y)] = newTile

                    val newCredits = grid.credits - selectedHand.baseCost
                    val updatedGrid = grid.copy(tiles = newTiles, credits = newCredits)

                    // Propagate signals with new tile
                    val engineResult = SignalEngine.propagateSignals(updatedGrid)
                    audio.playSnapClick()

                    if (engineResult.blownFuses.isNotEmpty() || engineResult.explodedCapacitors.isNotEmpty()) {
                        audio.playFuseBlow()
                    }

                    _uiState.value = currentState.copy(
                        grid = engineResult.updatedGrid,
                        selectedHandTile = null,
                        selectedCell = Pair(x, y)
                    )
                    updateGridStats(engineResult.updatedGrid)
                }
            }
        } else if (currentTile != null) {
            // Rotate existing tile
            if (currentTile.type.isBuildable || currentTile.type == TileType.DIODE || currentTile.type == TileType.SPLITTER) {
                val rotatedTile = currentTile.copy(rotation = (currentTile.rotation + 1) % 4)
                val newTiles = grid.tiles.toMutableMap()
                newTiles[Pair(x, y)] = rotatedTile

                val updatedGrid = grid.copy(tiles = newTiles)
                val engineResult = SignalEngine.propagateSignals(updatedGrid)
                audio.playSnapClick()

                _uiState.value = currentState.copy(
                    grid = engineResult.updatedGrid,
                    selectedCell = Pair(x, y)
                )
                updateGridStats(engineResult.updatedGrid)
            } else {
                _uiState.value = currentState.copy(selectedCell = Pair(x, y))
            }
        } else {
            _uiState.value = currentState.copy(selectedCell = Pair(x, y))
        }
    }

    fun onCellLongClicked(x: Int, y: Int) {
        val currentState = _uiState.value
        val grid = currentState.grid
        val tile = grid.getTile(x, y)

        if (tile != null && tile.type.isBuildable) {
            val refund = (tile.type.baseCost * 0.8f).toInt()
            val newTiles = grid.tiles.toMutableMap()
            newTiles.remove(Pair(x, y))

            val updatedGrid = grid.copy(tiles = newTiles, credits = grid.credits + refund)
            val engineResult = SignalEngine.propagateSignals(updatedGrid)
            audio.playSnapClick()

            _uiState.value = currentState.copy(
                grid = engineResult.updatedGrid,
                selectedCell = null
            )
            updateGridStats(engineResult.updatedGrid)
        }
    }

    fun triggerSurge() {
        val currentState = _uiState.value
        val updatedGrid = GameEngine.resolveSurge(currentState.grid)

        audio.playSurgeChime()

        val draftPool = GameEngine.getRandomDraftOptions()

        _uiState.value = currentState.copy(
            grid = updatedGrid,
            isDrafting = true,
            draftOptions = draftPool
        )
        updateGridStats(updatedGrid)
    }

    fun draftTile(tileType: TileType) {
        val currentState = _uiState.value
        val newHand = currentState.grid.playerHand + tileType
        val updatedGrid = currentState.grid.copy(playerHand = newHand)

        _uiState.value = currentState.copy(
            grid = updatedGrid
        )
    }

    fun proceedNextSector() {
        val currentState = _uiState.value
        val nextSectorNumber = currentState.grid.sectorNumber + 1
        val newSectorGrid = GameEngine.generateSector(nextSectorNumber).copy(
            credits = currentState.grid.credits,
            playerHand = currentState.grid.playerHand,
            totalSurgesSurvived = currentState.grid.totalSurgesSurvived
        )

        _uiState.value = currentState.copy(
            grid = newSectorGrid,
            isDrafting = false,
            draftOptions = emptyList()
        )
        updateGridStats(newSectorGrid)
    }

    fun restartGame() {
        val newGrid = GameEngine.generateSector(1)
        _uiState.value = SparklineUiState(grid = newGrid)
        updateGridStats(newGrid)
    }

    private fun updateGridStats(grid: SectorGrid) {
        val totalHeat = grid.tiles.values.sumOf { it.currentHeat.toDouble() }.toFloat()
        val maxPossibleHeat = (grid.tiles.size * 100f).coerceAtLeast(100f)
        val heatRatio = totalHeat / maxPossibleHeat

        val demandTiles = grid.tiles.values.filter { it.type == TileType.DEMAND }
        val poweredCount = demandTiles.count { it.isPowered }

        if (heatRatio > 0.4f) {
            audio.playThermalHum(heatRatio)
        }

        _uiState.value = _uiState.value.copy(
            totalHeatRatio = heatRatio,
            poweredDemandRatio = Pair(poweredCount, demandTiles.size)
        )
    }
}
