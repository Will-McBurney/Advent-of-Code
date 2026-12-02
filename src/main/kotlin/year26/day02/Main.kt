package year26.day02

import AoCResultPrinter
import FastReader
import java.io.File

const val year: Int = 26
const val day: Int = 2
const val ROYGBV_SIZE = 6

fun main() {
    val printer = AoCResultPrinter(year, day)

    // Read file
    val inputFilename = "input.txt"
    val reader = FastReader(File(inputFilename).inputStream())
    val instructions = mutableListOf<Int>()
    while (reader.hasNext()) {
        instructions.add(
            when(reader.nextChar()) {
                'r' -> 0
                'o' -> 1
                'y' -> 2
                'g' -> 3
                'b' -> 4
                'v' -> 5
                else -> throw IllegalStateException("Unexpected character")
            }
        )
    }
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

fun getPart1Result(instructions: List<Int>): Int {
    var distance = 0
    var currentPosition = 0
    for (nextPosition in instructions) {
        distance += distance(currentPosition, nextPosition)
        currentPosition = nextPosition
    }
    return distance
}

fun getPart2Result(instructions: List<Int>): Int {
    val frequencies = getFrequencies(instructions)
    val greedyOrder = intArrayOf(0, 5, 4, 3, 2, 1)
    var distance = 0
    var currentPosition = 0
    for (nextPosition in greedyOrder) {
        if (frequencies[nextPosition] == 0) continue
        val firstStep = distance(currentPosition, nextPosition)
        distance += firstStep + ROYGBV_SIZE * (frequencies[nextPosition] - 1)
        currentPosition = nextPosition
    }
    return distance
}

private fun getFrequencies(instructions: List<Int>): IntArray {
    val frequencies = IntArray(ROYGBV_SIZE)
    for (instruction in instructions) {
        frequencies[instruction]++
    }
    return frequencies
}

fun distance(currentPosition: Int, nextPosition: Int): Int =
    if (currentPosition == nextPosition) ROYGBV_SIZE else
        (nextPosition - currentPosition).mod(ROYGBV_SIZE)
