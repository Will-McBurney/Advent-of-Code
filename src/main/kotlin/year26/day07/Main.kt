package year26.day07

import AoCResultPrinter
import GridCoordinate
import Reader

const val year: Int = 26
const val day: Int = 7

fun main() {
    val printer = AoCResultPrinter(year, day)
    
    // Read file
    val inputFilename = "input.txt"
    val lines = Reader.getLines(year, day, inputFilename)
    printer.endFileRead()
    // Setup
    val locations = lines.map { lineToLocation(it) }
    
    val matrix = locationsToMatrix(locations)
    matrix.gaussElimination()
    printer.endSetup()
    
    //Do Part 1
    val part1Result = gridCoordinateToString(getPart1Result(matrix))
    printer.endPart1()
    
    //Do Part 2
    val part2Result = gridCoordinateToString(getPart2Result(matrix))
    printer.endPart2()
    
    //Display output
    printer.printResults(part1Result, part2Result)
}

fun gridCoordinateToString(coordinate: GridCoordinate): String =
    "${coordinate.row},${coordinate.col}"

fun getPart1Result(matrix: Matrix): GridCoordinate {
    return matrix.getCoordinate("SHOVEL")
}

fun getPart2Result(matrix: Matrix): GridCoordinate {
    return matrix.getCoordinate("X") // note this crashes on sample input data
}
