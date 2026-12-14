package raiyan.student.sparklin.engine

import raiyan.student.sparklin.model.GridTile
import raiyan.student.sparklin.model.SectorGrid
import raiyan.student.sparklin.model.SurgeOutcome
import raiyan.student.sparklin.model.TileType
import kotlin.random.Random

object GameEngine {

    fun generateSector(sectorNumber: Int): SectorGrid {
        val width = 6
        val height = 6
        val tiles = mutableMapOf<Pair<Int, Int>, GridTile>()

        val random = Random(sectorNumber * 31L + 17L)

        // Generator placement (e.g. top-left or top-right)
        val gen1Pos = Pair(0, 0)
        tiles[gen1Pos] = GridTile(
            type = TileType.GENERATOR,
            outputVoltage = 40f + (sectorNumber * 5f)
        )

        if (sectorNumber >= 3) {
            val gen2Pos = Pair(width - 1, height - 1)
            tiles[gen2Pos] = GridTile(
                type = TileType.GENERATOR,
                outputVoltage = 35f
            )
        }

        // Demand nodes placement
        val demandPositions = mutableListOf<Pair<Int, Int>>()
        demandPositions.add(Pair(width - 1, 0))
        demandPositions.add(Pair(0, height - 1))
        if (sectorNumber >= 2) {
            demandPositions.add(Pair(width - 1, height / 2))
        }
        if (sectorNumber >= 4) {
            demandPositions.add(Pair(width / 2, height - 1))
        }

        demandPositions.forEach { pos ->
            tiles[pos] = GridTile(
                type = TileType.DEMAND,
                requiredVoltage = 15f + (sectorNumber * 3f)
            )
        }

        // Place hazards in sector 3+
        if (sectorNumber >= 3) {
            val hazardPos = Pair(width / 2, height / 2)
            if (!tiles.containsKey(hazardPos)) {
                tiles[hazardPos] = GridTile(
                    type = TileType.HAZARD_STORM
                )
            }
        }

        // Starter hand of circuit cards
        val initialHand = listOf(
            TileType.WIRE_STRAIGHT,
            TileType.WIRE_CORNER,
            TileType.WIRE_CROSS,
            TileType.SPLITTER,
            TileType.FUSE,
            TileType.CAPACITOR
        )

        val sectorNames = listOf(
            "Sector 01: Core Relay",
            "Sector 02: Industrial Grid",
            "Sector 03: Storm Surge Substation",
            "Sector 04: High Voltage Matrix",
            "Sector 05: Overcharge Reactor"
        )
        val nameIndex = (sectorNumber - 1).coerceIn(0, sectorNames.lastIndex)

        val initialGrid = SectorGrid(
            width = width,
            height = height,
            tiles = tiles,
            sectorNumber = sectorNumber,
            sectorName = sectorNames[nameIndex],
            turnCount = 1,
            surgeTargetTurns = 3,
            credits = 100,
            playerHand = initialHand
        )

        // Initial signal propagation tick
        val result = SignalEngine.propagateSignals(initialGrid, isSurgePhase = false)
        return result.updatedGrid
    }

    fun resolveSurge(grid: SectorGrid): SectorGrid {
        // Run surge phase signal engine execution
        val result = SignalEngine.propagateSignals(grid, isSurgePhase = true)

        val survived = result.poweredDemandNodes >= result.totalDemandNodes
        val baseReward = if (survived) 60 else 20
        val nodeReward = result.poweredDemandNodes * 15
        val penalty = (result.blownFuses.size * 10) + (result.explodedCapacitors.size * 20)

        val earnedCredits = (baseReward + nodeReward - penalty).coerceAtLeast(10)

        val message = if (survived) {
            "Surge Contained! Grid integrity maintained. +$earnedCredits Credits earned."
        } else {
            "Surge Overload! ${result.totalDemandNodes - result.poweredDemandNodes} Demand Node(s) blacked out!"
        }

        val outcome = SurgeOutcome(
            survived = survived,
            poweredNodesCount = result.poweredDemandNodes,
            totalDemandNodesCount = result.totalDemandNodes,
            blownFusesCount = result.blownFuses.size,
            explodedCapacitorsCount = result.explodedCapacitors.size,
            creditsEarned = earnedCredits,
            message = message
        )

        return result.updatedGrid.copy(
            credits = grid.credits + earnedCredits,
            totalSurgesSurvived = if (survived) grid.totalSurgesSurvived + 1 else grid.totalSurgesSurvived,
            lastSurgeOutcome = outcome
        )
    }

    fun getRandomDraftOptions(): List<TileType> {
        val pool = listOf(
            TileType.CAPACITOR,
            TileType.DIODE,
            TileType.SPLITTER,
            TileType.OVERCLOCKER,
            TileType.FUSE,
            TileType.WIRE_CROSS
        )
        return pool.shuffled().take(3)
    }
}
