package raiyan.student.sparklin.engine

import raiyan.student.sparklin.model.Direction
import raiyan.student.sparklin.model.GridTile
import raiyan.student.sparklin.model.SectorGrid
import raiyan.student.sparklin.model.TileType
import java.util.ArrayDeque

object SignalEngine {

    data class EngineResult(
        val updatedGrid: SectorGrid,
        val blownFuses: List<Pair<Int, Int>>,
        val explodedCapacitors: List<Pair<Int, Int>>,
        val overheatedTiles: List<Pair<Int, Int>>,
        val totalDemandNodes: Int,
        val poweredDemandNodes: Int
    )

    /**
     * Executes one tick of signal propagation across the grid.
     * Calculates voltage flow, heat accumulation, capacitor charging, fuse tripping, and node status.
     */
    fun propagateSignals(
        grid: SectorGrid,
        isSurgePhase: Boolean = false
    ): EngineResult {
        val currentTiles = grid.tiles.toMutableMap()
        val voltageMap = mutableMapOf<Pair<Int, Int>, Float>()
        val heatMap = mutableMapOf<Pair<Int, Int>, Float>()

        // Initialize heat from current tile states
        currentTiles.forEach { (pos, tile) ->
            heatMap[pos] = tile.currentHeat
        }

        // Step 1: Detect Generators & Overclockers
        val generatorPositions = currentTiles.filter { it.value.type == TileType.GENERATOR && it.value.isOperational }.keys

        val queue = ArrayDeque<Pair<Int, Int>>()

        generatorPositions.forEach { genPos ->
            val genTile = currentTiles[genPos] ?: return@forEach
            // Check adjacent overclockers
            var multiplier = 1f
            Direction.ALL.forEach { dir ->
                val neighborPos = Pair(genPos.first + dir.dx, genPos.second + dir.dy)
                val neighbor = currentTiles[neighborPos]
                if (neighbor != null && neighbor.type == TileType.OVERCLOCKER && neighbor.isOperational) {
                    multiplier += 1.0f // Double output per overclocker
                }
            }

            val baseOutput = genTile.outputVoltage * multiplier
            voltageMap[genPos] = baseOutput
            queue.add(genPos)
        }

        // If in surge phase, discharging capacitors also act as temporary voltage sources
        if (isSurgePhase) {
            currentTiles.filter { it.value.type == TileType.CAPACITOR && it.value.isOperational && it.value.charge > 10f }.forEach { (capPos, capTile) ->
                val dischargeVoltage = capTile.charge * 0.4f
                voltageMap[capPos] = maxOf(voltageMap[capPos] ?: 0f, dischargeVoltage)
                queue.add(capPos)
            }
        }

        // Step 2: Breadth-First Flow Propagation
        val visitedEdges = mutableSetOf<Triple<Pair<Int, Int>, Pair<Int, Int>, Direction>>()

        while (queue.isNotEmpty()) {
            val currPos = queue.poll() ?: break
            val currTile = currentTiles[currPos] ?: continue
            if (!currTile.isOperational) continue

            val currVoltage = voltageMap[currPos] ?: 0f
            if (currVoltage <= 0f) continue

            val outputPorts = currTile.getOutputPorts()
            if (outputPorts.isEmpty()) continue

            // Determine voltage per output port
            val portVoltage = if (currTile.type == TileType.SPLITTER) {
                val activePortsCount = outputPorts.size.coerceAtLeast(1)
                currVoltage / activePortsCount
            } else {
                currVoltage
            }

            // Heat generation logic
            val isOverclockedWire = currTile.type == TileType.OVERCLOCKER ||
                    Direction.ALL.any { dir ->
                        val n = currentTiles[Pair(currPos.first + dir.dx, currPos.second + dir.dy)]
                        n != null && n.type == TileType.OVERCLOCKER && n.isOperational
                    }
            val heatMultiplier = if (isOverclockedWire) 2.0f else 1.0f
            val heatGain = (portVoltage * 0.15f) * heatMultiplier
            heatMap[currPos] = (heatMap[currPos] ?: 0f) + heatGain

            for (dir in outputPorts) {
                val nextPos = Pair(currPos.first + dir.dx, currPos.second + dir.dy)
                val edgeKey = Triple(currPos, nextPos, dir)
                if (visitedEdges.contains(edgeKey)) continue
                visitedEdges.add(edgeKey)

                val nextTile = currentTiles[nextPos] ?: continue
                if (!nextTile.isOperational) continue

                // Verify port matching (opposite port must exist on nextTile)
                val requiredPort = dir.opposite()
                val nextInputPorts = nextTile.getInputPorts()
                if (!nextInputPorts.contains(requiredPort)) continue

                // Diode rule check
                if (nextTile.type == TileType.DIODE && !nextTile.getInputPorts().contains(requiredPort)) {
                    continue
                }

                // Check Fuse overload limit
                if (nextTile.type == TileType.FUSE && portVoltage > 35f) {
                    voltageMap[nextPos] = portVoltage
                    continue // Fuse trips and blocks downstream propagation
                }

                val existingV = voltageMap[nextPos] ?: 0f
                if (portVoltage > existingV + 0.1f) {
                    voltageMap[nextPos] = portVoltage
                    queue.add(nextPos)
                }
            }
        }

        // Step 3: Evaluate Fuse blowouts, Capacitor overload/charge, and Overheating
        val blownFuses = mutableListOf<Pair<Int, Int>>()
        val explodedCapacitors = mutableListOf<Pair<Int, Int>>()
        val overheatedTiles = mutableListOf<Pair<Int, Int>>()

        currentTiles.keys.forEach { pos ->
            val tile = currentTiles[pos] ?: return@forEach
            val v = voltageMap[pos] ?: 0f
            var h = heatMap[pos] ?: 0f

            // Cooling phase: ambient dissipation if low load
            if (v <= 0f) {
                h = (h - 15f).coerceAtLeast(0f)
            }

            var newCharge = tile.charge
            var isBlown = tile.isBlown

            // Fuse logic
            if (tile.type == TileType.FUSE && !isBlown) {
                if (v > 35f) {
                    isBlown = true
                    blownFuses.add(pos)
                }
            }

            // Capacitor logic
            if (tile.type == TileType.CAPACITOR && !isBlown) {
                if (v > 0f) {
                    newCharge += v * 0.3f
                } else if (isSurgePhase) {
                    newCharge = (newCharge - 30f).coerceAtLeast(0f)
                }

                if (newCharge > tile.maxCharge) {
                    // Explodes!
                    isBlown = true
                    explodedCapacitors.add(pos)
                    // Damage adjacent tiles heat
                    Direction.ALL.forEach { dir ->
                        val nPos = Pair(pos.first + dir.dx, pos.second + dir.dy)
                        heatMap[nPos] = (heatMap[nPos] ?: 0f) + 50f
                    }
                }
            }

            // Overheating check
            if (h >= tile.maxHeat && !isBlown) {
                isBlown = true
                overheatedTiles.add(pos)
            }

            currentTiles[pos] = tile.copy(
                currentVoltage = v,
                currentHeat = h.coerceIn(0f, tile.maxHeat),
                charge = newCharge.coerceIn(0f, 150f),
                isBlown = isBlown
            )
        }

        // Step 4: Count demand nodes powered status
        val demandTiles = currentTiles.filter { it.value.type == TileType.DEMAND }
        val totalDemand = demandTiles.size
        val poweredDemand = demandTiles.count { (pos, tile) ->
            val v = voltageMap[pos] ?: 0f
            v >= tile.requiredVoltage && tile.isOperational
        }

        val updatedGrid = grid.copy(
            tiles = currentTiles
        )

        return EngineResult(
            updatedGrid = updatedGrid,
            blownFuses = blownFuses,
            explodedCapacitors = explodedCapacitors,
            overheatedTiles = overheatedTiles,
            totalDemandNodes = totalDemand,
            poweredDemandNodes = poweredDemand
        )
    }
}
