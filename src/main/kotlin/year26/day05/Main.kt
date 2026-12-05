package year26.day05

import AoCResultPrinter
import Reader
import java.util.*

const val year: Int = 26
const val day: Int = 5


fun main() {
    val printer = AoCResultPrinter(year, day)

    val inputFilename = "input.txt"
    val buttonTokens = Reader.getLines(year, day, inputFilename)[0].split(" ")
    val buttons = buttonTokens.map { toButton(it) }
    printer.endFileRead()
    
    // Setup
    
    printer.endSetup()

    //Do Part 1
    val part1Result = getPart1Result(buttons)
    printer.endPart1()

    //Do Part 2
    val part2Result = getPart2Result(buttons)
    printer.endPart2()

    //Display output
    printer.printResults(part1Result, part2Result)
}

data class Node(
    val state: Int,
    val presses: Int
)

fun getPart1Result(buttons: List<Button>): Int {
    val stack = Stack<Node>()
    val visited = mutableSetOf<Node>()
    stack.push(Node(0, 0))
    while (stack.isNotEmpty()) {
        val node = stack.pop()
        if (node.presses >= 3) continue
        buttons.forEach { button ->
            val nextNode = Node(
                state = button.press(node.state),
                presses = node.presses + 1
            )
            if (visited.add(nextNode)) stack.push(nextNode)
        }
    }
    
    return visited.map { it.state }
        .distinct()
        .apply { println(this.sorted()) }
        .sum()
}

fun getPart2Result(buttons: List<Button>): Long {
    val stack = Stack<Int>()
    val visited = mutableSetOf<Int>()
    stack.add(0)
    while (stack.isNotEmpty()) {
        val node = stack.pop()
        buttons.forEach { button ->
            val next = button.press(node)
            if (next <= 9999 && !visited.contains(next)) {
                visited.add(next)
                stack.push(next)
            }
        }
    }
    return visited.sumOf { it.toLong() }
}

sealed interface Button  {
    data class Digit(val digit: Int): Button
    data class Multiply(val operand: Int): Button
    data class Divide(val operand: Int): Button
    data class Swap(val originalDigit: Int, val newDigit: Int): Button
    object Octal: Button
    object BackSpace: Button
}

fun toButton(string: String): Button {
    val buttonText = string.substring(1..<string.lastIndex)
    if (buttonText == "oct") { return Button.Octal }
    if (buttonText == "bksp") { return Button.BackSpace }
    if (buttonText.length == 1) { return Button.Digit(buttonText.toInt()) }
    if (buttonText.startsWith("*")) { return Button.Multiply(buttonText[1].digitToInt()) }
    if (buttonText.startsWith("/")) { return Button.Divide(buttonText[1].digitToInt()) }
    if (buttonText.contains("->")) { return Button.Swap(buttonText[0].digitToInt(), buttonText[3].digitToInt()) }
    throw IllegalStateException("Back input: $buttonText")
}



fun Button.press(state: Int): Int {
    return when(this) {
        is Button.Digit -> state * 10 + this.digit
        is Button.Multiply -> state * this.operand
        is Button.Divide -> state / this.operand
        is Button.Swap -> executeSwap(state, this.originalDigit, this.newDigit)
        is Button.Octal -> convertToOctal(state)
        is Button.BackSpace -> state / 10
    }
}

fun executeSwap(state: Int, originalDigit: Int, newDigit: Int): Int =
    state.toString().toCharArray()
        .map { if (it - '0' == originalDigit) newDigit else it }
        .joinToString("")
        .toInt()

fun convertToOctal(state: Int): Int {
    var currentState = state
    var digit = 1
    var sum = 0
    while (currentState > 0) {
        sum += (currentState % 8) * digit
        digit *= 10
        currentState /= 8
    }
    return sum
}


