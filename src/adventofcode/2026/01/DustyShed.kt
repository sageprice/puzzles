package adventofcode.`2026`.`01`

import java.io.File

fun main() {
  val ids = mutableMapOf<Int, Int>()
  File("src/adventofcode/2026/01/input.txt").readLines().forEach { id ->
    ids[id.toInt()] = (ids[id.toInt()] ?: 0) + 1
  }
  println(part1(ids))
  println(part2(ids))
}

private fun part1(ids: Map<Int, Int>): Long =
  ids.entries.sortedByDescending { it.value }.take(3).map { it.key.toLong() }.reduce { a, b -> a*b }

private fun part2(ids: Map<Int, Int>): Long =
  ids.entries.sortedBy { it.value }.take(3).map { it.key.toLong() }.reduce { a, b -> a*b }
