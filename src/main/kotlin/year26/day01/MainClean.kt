package year26.day01

import AoCResultPrinter
import Reader

fun main() {
    val printer = AoCResultPrinter(year, day)
    val ids = Reader.getLines(year, day, "input.txt").map { it.toInt() }
    val frequencies = ids.groupingBy { it }.eachCount()
    val idsSortedByFrequencies = frequencies.entries.sortedBy { it.value }.map { it.key }
    val part1Result = idsSortedByFrequencies.takeLast(3).reduce(Int::times)
    val part2Result = idsSortedByFrequencies.take(3).reduce(Int::times)
    println("Part 1 - $part1Result\nPart 2 - $part2Result")
}