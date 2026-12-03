package year26.day03

import AoCResultPrinter
import Grid
import GridCoordinate
import Reader
import kotlin.math.min

const val year: Int = 26
const val day: Int = 3
const val CORNER: Char = '#'

fun main() {
    val printer = AoCResultPrinter(year, day)

    // Read file
    val inputFilename = "input.txt"
    val grid = Grid<Char>(Reader.getLines(year, day, inputFilename)
        .map { it.toCharArray().toMutableList() }
        .toMutableList())
    printer.endFileRead()
    
    // Setup
    
    printer.endSetup()

    //Do Part 1
    val part1Result = getPart1Result(grid)
    printer.endPart1()

    //Do Part 2
    val part2Result = getPart2Result(grid)
    printer.endPart2()

    //Display output
    printer.printResults(part1Result, part2Result)
}

fun getPart1Result(grid: Grid<Char>): Int =
    grid.cornerCoordinates
        .sumOf { coordinate -> grid.getSquaresForCorner(coordinate)
    }

val Grid<Char>.cornerCoordinates: List<GridCoordinate>
    get() = this.coordinates
        .filter {coordinate -> this[coordinate] == CORNER}

/** gets the number of squares where this corner is the top-left corner */
fun Grid<Char>.getSquaresForCorner(corner: GridCoordinate): Int {
    require(this[corner] == CORNER)
    var squareCount = 0
    var distanceToEdge = min(
        this.width - corner.row - 1,
        this.height - corner.col - 1
    )
    for (sideLength in 1..distanceToEdge) {
        if (this[corner.row + sideLength, corner.col] == CORNER &&
            this[corner.row, corner.col + sideLength] == CORNER &&
            this[corner.row + sideLength, corner.col + sideLength] == CORNER) {
            squareCount++
        }
    }
    return squareCount;
}

fun getPart2Result(grid: Grid<Char>): Int {
    val corners = grid.cornerCoordinates
        .sortedWith (compareBy<GridCoordinate> { it.row }.thenBy { it.col })
    //pairwise look at all corners
    return corners.indices.sumOf { i ->
        (i + 1 ..corners.lastIndex).count { j ->
            grid.hasSquaresForEdge(corners[i], corners[j])
        }
    } / 2 // divided by two because double counting both the left-edge and top-edge
}

/**
 * due to sorting, a should be top-left or top-right
 * If A is top-left, b could be either top-right or bottom-left
 * If A is top-right, b could be either top-left or bottom-right
 */

fun Grid<Char>.hasSquaresForEdge(a: GridCoordinate, b: GridCoordinate): Boolean {
    require(this[a] == CORNER && this[b] == CORNER)
    require(a.row < b.row || a.col < b.col) // ensure A is top-left
    val deltaRow = b.row - a.row
    val deltaCol = b.col - a.col
    val edgePointsLeft = deltaCol < 0
    val c = if (edgePointsLeft) GridCoordinate(a.row - deltaCol, a.col + deltaRow)
        else GridCoordinate(a.row + deltaCol, a.col - deltaRow)
    val d = if (edgePointsLeft) GridCoordinate(b.row - deltaCol, b.col + deltaRow)
        else GridCoordinate(b.row + deltaCol, b.col - deltaRow)
    return this.isInBounds(c) && this.isInBounds(d) &&
        this[c] == CORNER && this[d] == CORNER
}
