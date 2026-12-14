package raiyan.student.sparklin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import raiyan.student.sparklin.engine.GameEngine
import raiyan.student.sparklin.engine.SignalEngine
import raiyan.student.sparklin.model.GridTile
import raiyan.student.sparklin.model.SectorGrid
import raiyan.student.sparklin.model.TileType

class SignalEngineTest {

    @Test
    fun testGeneratorPropagatesVoltageToConnectedWire() {
        val tiles = mutableMapOf<Pair<Int, Int>, GridTile>()
        tiles[Pair(0, 0)] = GridTile(type = TileType.GENERATOR, outputVoltage = 40f)
        tiles[Pair(1, 0)] = GridTile(type = TileType.WIRE_STRAIGHT, rotation = 1) // Horizontal east-west

        val grid = SectorGrid(width = 3, height = 3, tiles = tiles)
        val result = SignalEngine.propagateSignals(grid)

        val wireTile = result.updatedGrid.getTile(1, 0)
        assertTrue(wireTile != null)
        assertTrue(wireTile!!.currentVoltage > 0f)
    }

    @Test
    fun testDiodePreventsBackflow() {
        val tiles = mutableMapOf<Pair<Int, Int>, GridTile>()
        tiles[Pair(0, 0)] = GridTile(type = TileType.GENERATOR, outputVoltage = 40f)
        // Diode at (1,0) pointing NORTH (input SOUTH). Generator is to WEST (direction EAST).
        tiles[Pair(1, 0)] = GridTile(type = TileType.DIODE, rotation = 0)

        val grid = SectorGrid(width = 3, height = 3, tiles = tiles)
        val result = SignalEngine.propagateSignals(grid)

        val diodeTile = result.updatedGrid.getTile(1, 0)
        // Power shouldn't enter diode from West when input is South
        assertEquals(0f, diodeTile?.currentVoltage ?: 0f, 0.1f)
    }

    @Test
    fun testFuseBlowsUnderHighVoltage() {
        val tiles = mutableMapOf<Pair<Int, Int>, GridTile>()
        tiles[Pair(0, 0)] = GridTile(type = TileType.GENERATOR, outputVoltage = 50f)
        tiles[Pair(0, 1)] = GridTile(type = TileType.FUSE, rotation = 0)

        val grid = SectorGrid(width = 3, height = 3, tiles = tiles)
        val result = SignalEngine.propagateSignals(grid)

        assertTrue(result.blownFuses.contains(Pair(0, 1)))
        val fuseTile = result.updatedGrid.getTile(0, 1)
        assertTrue(fuseTile?.isBlown == true)
    }

    @Test
    fun testSectorGenerationAndSurgeResolution() {
        val sector1 = GameEngine.generateSector(1)
        assertEquals(1, sector1.sectorNumber)

        val surgeGrid = GameEngine.resolveSurge(sector1)
        assertTrue(surgeGrid.lastSurgeOutcome != null)
    }
}
