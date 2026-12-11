package year26.day07

import GridCoordinate

interface Location {
    val id: String
}

data class RawLocation(
    override val id: String,
    val coordinate: GridCoordinate
): Location

data class RelativeLocation(
    override val id: String,
    val dependency: String,
    val dRow: Int,
    val dCol: Int
): Location

data class BetweenLocation(
    override val id: String,
    val a: String,
    val b: String,
): Location

fun lineToLocation(line: String): Location {
    val id = line.substringBefore(" ")
    if (line.contains("at")) {
        val coordinates = line.substringAfter(" at ").split(",").map { it.toInt() }
        return RawLocation(id, GridCoordinate(coordinates[0], coordinates[1]))
    } else if (line.contains("from")) {
        val dependency = line.substringAfter(" from ")
        val coordinates = line.substringAfter(" is ").substringBefore(" from ")
            .split(",")
            .map { it.toInt() }
        return RelativeLocation(id, dependency, coordinates[0], coordinates[1])
    } else if (line.contains("between")) {
        val a = line.substringAfter(" between ").substringBefore(" and ")
        val b = line.substringAfter(" and ")
        return BetweenLocation(id, a, b)
    }
    throw IllegalStateException("Bad line format - $line")
}