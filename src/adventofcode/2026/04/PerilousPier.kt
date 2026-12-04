package adventofcode.`2026`.`04`

import java.io.File

fun main() {
  val barcodes = File("src/adventofcode/2026/04/input.txt").readLines()
  println(part1(barcodes))
  println(part2(barcodes))
}

private fun part2(barcodes: List<String>): Int {
  val barcode = barcodes.joinToString("").trim { it == '?' }
  val instr = getMinInstruction(barcode)
  return instr.length
}

private fun part1(barcodes: List<String>): Long {
  var s = 0L
  for (barcode in barcodes) {
    val trimmed = barcode.trim { it == '?' }
    val instr = getMinInstruction(trimmed)
//    // debug logging
//    val padded = instr.repeat(ceil(1.0*trimmed.length / instr.length).toInt())
//    println("-------------")
//    println("$trimmed")
//    println("$padded")
//    println("$instr -> ${instr.length}")

    s += instr.length
  }
  return s
}

private fun getMinInstruction(barcode: String): String {
  if (barcode.isEmpty()) return "?"
  val minInstr = barcode.filter { it != '?' }.toSet().size
  if (minInstr == 1) return barcode.toSet().first().toString()
  for (i in minInstr until barcode.length) {
    val match = testPrefix(barcode, barcode.take(i))
    if (match != null) return match
  }
  return barcode
}

private fun testPrefix(barcode: String, prefix: String): String? {
  // Failure case we're trying to address: o???b??r? (b and r in same spot)
  // means we need to update the prefix each time we match a ? against something.
  var repetend = prefix
  barcode.chunked(prefix.length).forEach { chunk ->
    for (i in chunk.indices) {
      if (chunk[i] == repetend[i] || chunk[i] == '?') continue
      else if (chunk[i] != '?' && repetend[i] == '?') {
        repetend = repetend.substring(0..<i) + chunk[i] + repetend.substring(i+1)
      }
      if (chunk[i] != repetend[i]) return null
    }
  }
  return repetend
}
