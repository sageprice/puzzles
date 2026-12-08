package adventofcode.`2026`.`08`

import java.io.File

fun main() {
  val spec = File("src/adventofcode/2026/08/input.txt").readLines().map { it.split(": ").last() }
  val seed = spec[0]
  val start = spec[1].toInt()
  val len = spec[2].toInt()

// // validation tests
//  println(priorIndex("abcde",6))
//  println(priorIndex("abcde",7))
//  println(priorIndex("abcde",8))
//  println(priorIndex("abcde",9))
//  println(priorIndex("abcde",10))
//  println(priorIndex("abcde",11))
//  println(priorIndex("abcde",12))
//  println(priorIndex("abcde",13))
//  println(priorIndex("abcde",14))
//  println(priorIndex("abcde",15))
//  println(priorIndex("abcde",16))

  println(part1(seed, start, len))
//  // verification
//  println(part2(seed, start.toLong(), len))
  println(part2(seed, start + 100000000000000L, len))
}

private fun part1(seed: String, start: Int, len: Int): String {
  val expanded = expandPass(seed, start + len)
  return expanded.substring(start - 1, start + len - 1)
}

private fun expandPass(seed: String, minLen: Int): String {
  var expanded = seed
  var step = 0
  while (expanded.length < minLen) {
    val flip = expanded.substring(step, step+step+1)
    expanded += flip.reversed()
    step++
  }
  return expanded
}

private fun part2(seed: String, start: Long, len: Int): String {
  var result = ""
  val expSeed = if (len > seed.length) expandPass(seed, len+1) else seed
  for (i in 1..len) {
    var index = start + i - 1
    while (index >= expSeed.length) {
      index = priorIndex(seed, index)
    }
    result += expSeed[index.toInt() - 1] // handle the stupid off-by-one indexing
  }
  return result
}

private fun priorIndex(seed: String, x: Long): Long {
  var iterations = 0L
  var lenAfterIter = seed.length.toLong()
  while (lenAfterIter < x) {
    iterations += 1
    lenAfterIter += iterations
  }
  val dIntoCopy = lenAfterIter - x
  val index = dIntoCopy + iterations
  return index
}
