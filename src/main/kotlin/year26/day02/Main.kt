package year26.day02

import AoCResultPrinter
import FastReader
import java.io.File

const val year: Int = 26
const val day: Int = 2

fun main() {
    val printer = AoCResultPrinter(year, day)

    // Read file
    val inputFilename = "input.txt"
    val reader = FastReader(File(inputFilename).inputStream())
    val instructions = mutableListOf<Char>()
    while (reader.hasNext()) {
        instructions.add(reader.nextChar())
    }
    printer.endFileRead()

    printer.endSetup()

    //Do Part 1
    val part1Result = getPart1Result(instructions)
    printer.endPart1()

    //Do Part 2
    val part2Result = getPart2Result(instructions)
    printer.endPart2()

    //Display output
    printer.printResults(part1Result, part2Result)
}

val letterToInt: Map<Char, Int> = mapOf(
    'r' to 0,
    'o' to 1,
    'y' to 2,
    'g' to 3,
    'b' to 4,
    'v' to 5
)

fun getPart1Result(instructions: List<Char>): Int {
    var distance = 0
    var currentPosition = 0
    for (instruction in instructions) {
        val nextPosition = letterToInt[instruction]!!
        distance += distance(currentPosition, nextPosition)
        currentPosition = nextPosition
    }
    return distance
}

fun getPart2Result(instructions: MutableList<Char>): Int {
    val greedyOrder = listOf('r', 'v', 'b', 'g', 'y', 'o')
    val frequencies = instructions.groupingBy { it }.eachCount()
    var distance = 0
    var currentPosition = 0
    for (letter in greedyOrder) {
        if (frequencies[letter] == null || frequencies[letter]!! == 0) continue
        val nextPosition = letterToInt[letter]!!
        val firstStep = distance(currentPosition, nextPosition)
        distance += firstStep + letterToInt.size * (frequencies[letter]!! - 1)
        currentPosition = nextPosition
    }
    return distance
}

fun distance(currentPosition: Int, nextPosition: Int): Int =
    if (currentPosition == nextPosition) letterToInt.size else
        (nextPosition - currentPosition).mod(letterToInt.size)
