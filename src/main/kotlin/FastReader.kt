import java.io.InputStream

class FastReader(private val stream: InputStream = System.`in`) {
    private val buffer = ByteArray(1 shl 16)
    private var head = 0
    private var tail = 0
    
    // A lookahead cache byte: -2 represents empty/uninitialized, -1 is EOF
    private var peekedByte: Byte = -2
    
    private fun read(): Byte {
        if (peekedByte != (-2).toByte()) {
            val res = peekedByte
            peekedByte = -2
            return res
        }
        if (head >= tail) {
            head = 0
            tail = stream.read(buffer, 0, buffer.size)
            if (tail <= 0) return -1
        }
        return buffer[head++]
    }
    
    /**
     * Checks if there is another non-whitespace token available in the input stream.
     * Skips spaces, tabs, and newlines safely without consuming valid data characters.
     */
    fun hasNext(): Boolean {
        var c = read()
        while (c in 0..32) {
            c = read()
        }
        if (c == (-1).toByte()) {
            return false
        }
        peekedByte = c
        return true
    }
    
    /**
     * Reads the next space-separated token as a String.
     */
    fun next(): String {
        if (!hasNext()) return ""
        val sb = StringBuilder()
        var c = read()
        while (c > 32) {
            sb.append(c.toChar())
            c = read()
        }
        return sb.toString()
    }
    
    /**
     * Reads the next non-whitespace character.
     */
    fun nextChar(): Char {
        if (!hasNext()) return '\u0000'
        return read().toChar()
    }
    
    fun nextInt(): Int {
        if (!hasNext()) return 0
        
        var c = read()
        var res = 0
        var sign = 1
        
        if (c == '-'.toByte()) {
            sign = -1
            c = read()
        }
        
        while (c > 32) {
            if (c < '0'.code.toByte() || c > '9'.code.toByte()) {
                throw RuntimeException("Invalid integer format")
            }
            res = res * 10 + (c - '0'.toByte())
            c = read()
        }
        return res * sign
    }
    
    /**
     * Reads the next integer or decimal number as a Double.
     * Manually parses parts to achieve extreme I/O speeds.
     */
    fun nextDouble(): Double {
        if (!hasNext()) return 0.0
        
        var c = read()
        var sign = 1.0
        if (c == '-'.toByte()) {
            sign = -1.0
            c = read()
        }
        
        var integerPart = 0.0
        while (c in '0'.code.toByte()..'9'.code.toByte()) {
            integerPart = integerPart * 10 + (c - '0'.code.toByte())
            c = read()
        }
        
        if (c == '.'.toByte()) {
            c = read()
            var fractionalPart = 0.0
            var divisor = 1.0
            while (c in '0'.code.toByte()..'9'.code.toByte()) {
                fractionalPart = fractionalPart * 10 + (c - '0'.code.toByte())
                divisor *= 10
                c = read()
            }
            return sign * (integerPart + (fractionalPart / divisor))
        }
        
        return sign * integerPart
    }
}