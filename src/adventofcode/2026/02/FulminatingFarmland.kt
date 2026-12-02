package adventofcode.`2026`.`02`

import java.io.File

private const val WAYPOINTS = "roygbv"

fun main() {
  val program = File("src/adventofcode/2026/02/input.txt").readText()
  println(part1(program))
  println(part2(program))
}

private fun part1(program: String): Long {
  var index = 0
  var d = 0L
  val visible: List<Pair<Int, Char>> = (WAYPOINTS+WAYPOINTS).mapIndexed { idx, wp -> idx to wp }
  for (cmd in program) {
    val next = visible.indexOfFirst { (idx, wp) -> wp == cmd && idx > index }
    d += next - index
    index = next % WAYPOINTS.length
  }
  return d
}

// I mean technically we know that the colors all cluster together in the modified sequence, but where's the fun in that
private fun part2(program: String): Long {
  val longProgram = mutableMapOf<Char, Int>()
  program.forEach { c ->
    longProgram[c] = (longProgram[c] ?: 0) + 1
  }
  var index = 0
  var d = 0L
  val visible: List<Pair<Int, Char>> = (WAYPOINTS+WAYPOINTS).mapIndexed { idx, wp -> idx to wp }
  while (longProgram.isNotEmpty()) {
    val greedyInstr = longProgram.keys.maxBy { cmd -> visible.indexOfFirst { (idx, wp) -> wp == cmd && idx > index }}
    val next = visible.indexOfFirst { (idx, wp) -> wp == greedyInstr && idx > index }
    d += next - index
    index = next % WAYPOINTS.length
    longProgram.computeIfPresent(greedyInstr) { _, v -> v - 1 }
    if (longProgram[greedyInstr] == 0) {
      longProgram.remove(greedyInstr)
    }
  }
  return d
}