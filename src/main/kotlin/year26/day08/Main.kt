package year26.day08

import AoCResultPrinter
import Reader
import kotlin.math.ceil
import kotlin.math.sqrt

const val year: Int = 26
const val day: Int = 8
const val PART_TWO_LENGTH_MODIFIER = 100000000000000L


fun main() {
    val printer = AoCResultPrinter(year, day)

    // Read file
    val inputFilename = "input.txt"
    val lines = Reader.getLines(year, day, inputFilename)
    printer.endFileRead()
    
    val seed = lines[0].substringAfter("Seed: ").trim().toCharArray()
    val passwordStart = lines[1].substringAfter("Password start: ").trim().toLong()
    val passwordLength = lines[2].substringAfter("Password length: ").trim().toInt()
    
    // Setup
    
    printer.endSetup()

    //Do Part 1
    val part1Result = getPart1Result(seed, passwordStart, passwordLength)
    printer.endPart1()

    //Do Part 2
    val part2Result = getPart2Result(seed, passwordStart + PART_TWO_LENGTH_MODIFIER, passwordLength)
    printer.endPart2()

    //Display output
    printer.printResults(part1Result, part2Result)
}

fun getPart1Result(seed: CharArray, passwordStart: Long, passwordLength: Int): String =
    getPassWord(seed, passwordStart, passwordLength)

fun getPart2Result(seed: CharArray, passwordStart: Long, passwordLength: Int): String =
    getPassWord(seed, passwordStart, passwordLength)

fun getPassWord(seed: CharArray, passwordStart: Long, passwordLength: Int ): String {
    require(passwordStart + passwordLength - 1 > seed.size)
    val outputSeed = CharArray(getShorterSeedLength(seed.size, passwordStart, passwordLength))
    seed.indices.forEach { i -> outputSeed[i] = seed[i]}
    var step = 1
    var outputLength = seed.size.toLong()
    while(outputLength < outputSeed.size) {
        val startingIndex = step - 1
        for (i in 0..< step) {
            var insertIndex = (outputLength + step - i - 1)
            if (insertIndex >= outputSeed.size) continue
            outputSeed[insertIndex.toInt()] = outputSeed[startingIndex + i]
        }
        outputLength += step
        step++
    }
    val insertMaxPosition = LongArray(outputSeed.size)
    repeat(insertMaxPosition.size) { i ->
        insertMaxPosition[i] = seed.size + triangleNumber(i.toLong())
    }
    val index = insertMaxPosition.indices.first { insertMaxPosition[it] >= passwordStart + passwordLength }
    val diff = (insertMaxPosition[index] - passwordStart - passwordLength).toInt()
    return outputSeed.slice(index + diff ..< index + diff + passwordLength)
        .reversed()
        .joinToString("")
}

fun getShorterSeedLength(seedLength: Int, passwordStart: Long, passwordLength: Int): Int {
    return 2 * ceil(sqrt(2 * passwordStart.toDouble() + passwordLength)).toInt() + passwordLength - 1
}

fun triangleNumber(n: Long): Long {
    return (n * n + n)/2
}
