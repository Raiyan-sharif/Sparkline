package raiyan.student.sparklin.model

data class SectorGrid(
    val width: Int = 6,
    val height: Int = 6,
    val tiles: Map<Pair<Int, Int>, GridTile> = emptyMap(),
    val sectorNumber: Int = 1,
    val sectorName: String = "Sector 01: Core Relay",
    val turnCount: Int = 1,
    val surgeTargetTurns: Int = 3,
    val totalSurgesSurvived: Int = 0,
    val credits: Int = 100,
    val playerHand: List<TileType> = emptyList(),
    val lastSurgeOutcome: SurgeOutcome? = null
) {
    fun getTile(x: Int, y: Int): GridTile? = tiles[Pair(x, y)]

    fun isValidPos(x: Int, y: Int): Boolean = x in 0 until width && y in 0 until height
}

data class SurgeOutcome(
    val survived: Boolean,
    val poweredNodesCount: Int,
    val totalDemandNodesCount: Int,
    val blownFusesCount: Int,
    val explodedCapacitorsCount: Int,
    val creditsEarned: Int,
    val message: String
)
