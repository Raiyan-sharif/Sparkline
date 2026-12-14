package raiyan.student.sparklin.model

import java.util.UUID

data class GridTile(
    val id: String = UUID.randomUUID().toString(),
    val type: TileType,
    val rotation: Int = 0, // 0..3 (0=0°, 1=90°, 2=180°, 3=270°)
    val currentVoltage: Float = 0f,
    val currentHeat: Float = 0f,
    val maxHeat: Float = 100f,
    val charge: Float = 0f, // 0..100% for Capacitor
    val maxCharge: Float = 100f,
    val isBlown: Boolean = false,
    val isShielded: Boolean = false,
    val requiredVoltage: Float = 20f,
    val outputVoltage: Float = 40f
) {
    val isOverheated: Boolean
        get() = currentHeat >= maxHeat

    val isOperational: Boolean
        get() = !isBlown && !isOverheated

    val isPowered: Boolean
        get() = isOperational && (currentVoltage >= requiredVoltage || type == TileType.GENERATOR)

    /**
     * Determines available connection ports for this tile based on type and rotation.
     */
    fun getPorts(): Set<Direction> {
        if (!isOperational) return emptySet()

        val basePorts = when (type) {
            TileType.GENERATOR -> setOf(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)
            TileType.DEMAND -> setOf(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)
            TileType.WIRE_STRAIGHT -> setOf(Direction.NORTH, Direction.SOUTH)
            TileType.WIRE_CORNER -> setOf(Direction.NORTH, Direction.EAST)
            TileType.WIRE_CROSS -> setOf(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)
            TileType.CAPACITOR -> setOf(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)
            TileType.DIODE -> setOf(Direction.SOUTH, Direction.NORTH) // SOUTH is IN, NORTH is OUT
            TileType.SPLITTER -> setOf(Direction.SOUTH, Direction.NORTH, Direction.EAST, Direction.WEST) // SOUTH is IN, others OUT
            TileType.OVERCLOCKER -> setOf(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)
            TileType.FUSE -> setOf(Direction.NORTH, Direction.SOUTH)
            TileType.HAZARD_STORM -> emptySet()
        }

        return basePorts.map { it.rotateClockwise(rotation) }.toSet()
    }

    /**
     * Specific input ports for directional components like Diode and Splitter.
     */
    fun getInputPorts(): Set<Direction> {
        if (!isOperational) return emptySet()
        val baseInputs = when (type) {
            TileType.DIODE -> setOf(Direction.SOUTH)
            TileType.SPLITTER -> setOf(Direction.SOUTH)
            else -> return getPorts()
        }
        return baseInputs.map { it.rotateClockwise(rotation) }.toSet()
    }

    fun getOutputPorts(): Set<Direction> {
        if (!isOperational) return emptySet()
        val baseOutputs = when (type) {
            TileType.DIODE -> setOf(Direction.NORTH)
            TileType.SPLITTER -> setOf(Direction.NORTH, Direction.EAST, Direction.WEST)
            TileType.GENERATOR -> setOf(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)
            else -> return getPorts()
        }
        return baseOutputs.map { it.rotateClockwise(rotation) }.toSet()
    }
}
