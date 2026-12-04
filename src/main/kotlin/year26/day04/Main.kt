package year26.day04

import AoCResultPrinter
import Reader
const val year: Int = 26
const val day: Int = 4

const val WILDCARD: Char = '?'

fun main() {
    val printer = AoCResultPrinter(year, day)
    val inputFilename = "input.txt"
    val lines = Reader.getLines(year, day, inputFilename)
    printer.endSetup()

    val part1Result = getPart1Result(lines)
    printer.endPart1()

    val part2Result = getPart2Result(lines)
    printer.endPart2()

    printer.printResults(part1Result, part2Result)
}

fun getPart1Result(lines: List<String>): Int {
    return lines.sumOf { line ->
        getMinimumWindowSize(line)
    }
}

fun getPart2Result(lines: List<String>): Int {
    val fullLine = lines.joinToString("") { it }
    return getMinimumWindowSize(fullLine)
}

fun getMinimumWindowSize(line: String):Int {
    for (windowSize in 1 ..< line.length) {
        val windows = line.windowed(size = windowSize, step = windowSize, partialWindows = true)
        val pattern = windows[0].toCharArray()
        if ((1..windows.lastIndex)
                .all { i -> isWindowMatch(pattern, windows[i]) }
        ) return windowSize
    }
    return line.length
}

private fun isWindowMatch(pattern: CharArray, window: String): Boolean {
    for (charIndex in window.indices) {
        if (pattern[charIndex] != window[charIndex] && window[charIndex] != WILDCARD) {
            if (pattern[charIndex] == WILDCARD) {
                pattern[charIndex] = window[charIndex]
            } else {
                return false
            }
        }
    }
    return true
}
