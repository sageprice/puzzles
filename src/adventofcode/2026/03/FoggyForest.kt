package adventofcode.`2026`.`03`

import java.io.File
import kotlin.math.min

fun main() {
  val forest = File("src/adventofcode/2026/03/input.txt").readLines()
  println(part1(forest))
  println(part2(forest))
}

private fun part1(forest: List<String>): Long {
  var count = 0L
  for (r in forest.indices) {
    for (c in forest[r].indices) {
      if (forest[r][c] == '#') {
        for (i in 1 until min(forest.size - r, forest[r].length - c)) {
          if (forest[r+i][c+i] == '#' && forest[r][c+i] == '#' && forest[r+i][c] == '#') {
            count++
          }
        }
      }
    }
  }
  return count
}

private fun part2(forest: List<String>): Long {
  var count = 0L
  val points = mutableSetOf<Pair<Int, Int>>()
  for (r in forest.indices) {
    for (c in forest[r].indices) {
      if (forest[r][c] == '#') {
        points.add(Pair(r, c))
      }
    }
  }
  val pList = points.toList()
  for (pi1 in pList.indices) {
    val (pr, pc) = pList[pi1]
    for (pi2 in (pi1+1 until pList.size)) {
      val (qr, qc) = pList[pi2]
      val dr = qr - pr
      val dc = qc - pc
      if (dr > 0 && dc >= 0) {
        val r3 = qr + dc
        val c3 = qc - dr
        val r4 = r3 - dr
        val c4 = c3 - dc
        if (r3 to c3 in points && r4 to c4 in points) {
          count++
        }
      }
    }
  }
  return count
}
