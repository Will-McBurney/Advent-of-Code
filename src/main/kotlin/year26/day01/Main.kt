package year26.day01

import AoCResultPrinter
import java.io.File
import java.util.*

const val year: Int = 26
const val day: Int = 1



fun main() {
    val printer = AoCResultPrinter(year, day)

    //Setup
    val inputFilename = "input.txt"
    val scanner = Scanner(File(inputFilename))
    val ids = mutableListOf<Int>()
    while(scanner.hasNextInt()) {
        ids.add(scanner.nextInt())
    }
    
    // assumes all ids are 0-999 inclusive
    printer.endSetup()
    
    val frequencies = IntArray(1001)
    frequencies[1000] = -1 // used as a sentinel value
    ids.forEach { frequencies[it]++ }
    
    //Do Part 1
    val largestThree = IntArray(3){1000} // sorted descending
    for (i in frequencies.indices) {
        if (frequencies[i] <= 0) continue
        // unrolled loop is more efficient for a list of this size
        if (frequencies[i] > frequencies[largestThree[0]]) {
            largestThree[2] = largestThree[1]
            largestThree[1] = largestThree[0]
            largestThree[0] = i
        } else if (frequencies[i] > frequencies[largestThree[1]]) {
            largestThree[2] = largestThree[1]
            largestThree[1] = i
        } else if (frequencies[i] > frequencies[largestThree[2]]) {
            largestThree[2] = i
        }
    }
    
    val part1Result = largestThree[0] * largestThree[1] * largestThree[2]
    printer.endPart1()
    
    frequencies[1000] = ids.size // used as sentinel value
    
    //Do Part 2
    val smallestThree = IntArray(3){1000} // sorted ascending
    for (i in frequencies.indices) {
        if (frequencies[i] <= 0) continue
        if (frequencies[i] < frequencies[smallestThree[0]]) {
            smallestThree[2] = smallestThree[1]
            smallestThree[1] = smallestThree[0]
            smallestThree[0] = i
        } else if (frequencies[i] < frequencies[smallestThree[1]]) {
            smallestThree[2] = smallestThree[1]
            smallestThree[1] = i
        } else if (frequencies[i] < frequencies[smallestThree[2]]) {
            smallestThree[2] = i
        }
    }
    val part2Result = smallestThree[0] * smallestThree[1] * smallestThree[2]
    printer.endPart2()

    //Display output
    printer.printResults(part1Result, part2Result)
}
