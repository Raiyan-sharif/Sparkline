package raiyan.student.sparklin.model

enum class TileType(
    val displayName: String,
    val description: String,
    val tradeOff: String,
    val baseCost: Int,
    val defaultMaxHeat: Float = 100f
) {
    GENERATOR(
        displayName = "Power Generator",
        description = "Injects high voltage into the local grid.",
        tradeOff = "Fixed output rate; sensitive to downstream feedback.",
        baseCost = 0
    ),
    DEMAND(
        displayName = "Sector Node",
        description = "Requires electrical voltage to maintain city infrastructure.",
        tradeOff = "Blackout if underpowered during electrical surge.",
        baseCost = 0
    ),
    WIRE_STRAIGHT(
        displayName = "Line Conduit",
        description = "Standard straight power routing conduit.",
        tradeOff = "Heat accumulates if voltage exceeds safe limits.",
        baseCost = 5
    ),
    WIRE_CORNER(
        displayName = "Elbow Junction",
        description = "90-degree corner wire trace.",
        tradeOff = "Slightly higher resistance at thermal limits.",
        baseCost = 5
    ),
    WIRE_CROSS(
        displayName = "Cross Bus",
        description = "4-way intersection connecting four adjacent nodes.",
        tradeOff = "Distributes heat across all intersecting routes.",
        baseCost = 10
    ),
    CAPACITOR(
        displayName = "Capacitor",
        description = "Stores excess energy during low-demand turns and discharges during surges.",
        tradeOff = "Explodes and severs neighbor tiles if charged past 100% capacity.",
        baseCost = 25
    ),
    DIODE(
        displayName = "Diode",
        description = "Forces energy to flow in one direction only, preventing backflow loops.",
        tradeOff = "Blocks emergency rerouting if a primary line goes down.",
        baseCost = 20
    ),
    SPLITTER(
        displayName = "Splitter",
        description = "Divides incoming power evenly across output paths.",
        tradeOff = "Cuts voltage per line, which can underpower heavy demand nodes.",
        baseCost = 20
    ),
    OVERCLOCKER(
        displayName = "Overclocker",
        description = "Doubles the power output of any adjacent generator.",
        tradeOff = "Generates double thermal heat across connected wires each turn.",
        baseCost = 30
    ),
    FUSE(
        displayName = "Surge Fuse",
        description = "Deliberately breaks when overloaded, absorbing a fatal surge.",
        tradeOff = "Single-use; leaves a dead tile until replaced or repaired.",
        baseCost = 15
    ),
    HAZARD_STORM(
        displayName = "Storm Cell",
        description = "Disables unshielded electronic tiles during sector atmospheric surges.",
        tradeOff = "Requires shielding upgrade to operate.",
        baseCost = 0
    );

    val isBuildable: Boolean
        get() = this != GENERATOR && this != DEMAND && this != HAZARD_STORM
}
