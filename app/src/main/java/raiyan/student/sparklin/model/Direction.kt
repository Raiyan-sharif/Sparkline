package raiyan.student.sparklin.model

enum class Direction(val dx: Int, val dy: Int, val bit: Int) {
    NORTH(0, -1, 1),
    EAST(1, 0, 2),
    SOUTH(0, 1, 4),
    WEST(-1, 0, 8);

    fun opposite(): Direction = when (this) {
        NORTH -> SOUTH
        EAST -> WEST
        SOUTH -> NORTH
        WEST -> EAST
    }

    fun rotateClockwise(times: Int = 1): Direction {
        val count = (times % 4 + 4) % 4
        var current = this
        repeat(count) {
            current = when (current) {
                NORTH -> EAST
                EAST -> SOUTH
                SOUTH -> WEST
                WEST -> NORTH
            }
        }
        return current
    }

    companion object {
        val ALL = values()
    }
}
