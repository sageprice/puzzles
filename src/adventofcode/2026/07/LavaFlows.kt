package adventofcode.`2026`.`07`

import java.io.File

fun main() {
  val instrs = File("src/adventofcode/2026/07/input.txt").readLines().map { l ->
    val (a, b) = l.split(" is ")
    a to b
  }.groupBy { it.first }.mapValues { (_, v) -> v.map { it.second } }
//  println(part1(instrs))
  println(part2(instrs))
}

private fun part1(instrs: Map<String, List<String>>): String {
  val (r, c) = find("SHOVEL", instrs)!!
  return "$r,$c"
}

private fun find(id: String, instrs: Map<String, List<String>>, known: Map<String, Pair<Int, Int>>? = null, seen: Set<String> = emptySet()): Pair<Int, Int>? {
  val knownLocation = if (known != null) known[id] else null
  if (knownLocation != null) return knownLocation
  if (id in seen) return null
  val rules = instrs[id] ?: return null
  return rules.firstNotNullOfOrNull { rule ->
    when {
      rule.startsWith("at") -> {
        val (r, c) = rule.removePrefix("at ").split(",")
        r.toInt() to c.toInt()
      }

      rule.startsWith("between") -> {
        val (start, end) = rule.removePrefix("between ").split(" and ")
        val startLoc = find(start, instrs, known, seen + id)
        val endLoc = find(end, instrs, known, seen + id)
        if (startLoc != null && endLoc != null) {
          val (r1, c1) = startLoc
          val (r2, c2) = endLoc
          (r1 + r2) / 2 to (c1 + c2) / 2
        } else null
      }

      rule.contains("from") -> {
        val (moves, reference) = rule.split(" from ")
        val startLoc = find(reference, instrs, known, seen + id)
        if (startLoc != null) {
          val (r0, c0) = startLoc
          val (dr, dc) = moves.split(",")
          r0 + dr.toInt() to c0 + dc.toInt()
        } else null
      }

      else -> null
    }
  }
}

private fun part2(instrs: Map<String, List<String>>): String {
  println(instrs.size)
  println(instrs["TDB"])
  println(find("TDB", instrs))
//  val relevant = mutableListOf("X" to instrs["X"])
//  do {
//    val finalRelevant = relevant
//    for (rule in finalRelevant)
//
//  } while (relevant)

//  val required = findRequired("X", instrs)
//  println(required)
//  for (req in required) {
//    println("=====================")
//    println("$req rules")
//    println(instrs.filter { req in it.value })
//  }

  val locations = HashMap<String, Pair<Int, Int>>()
  val invertedFroms = invertFroms(instrs)
  val betweenFlipLast = betweenToFroms(instrs, locations)
  val inversions = invertedFroms + betweenFlipLast
  do {
    val knownSize = locations.size
    for (instr in instrs) {
      val location = find(instr.key, instrs, locations)
      if (location != null) {
        locations[instr.key] = location
      }
    }
    println("${locations.size}: $locations")
    for (instr in inversions) {
      val location = find(instr.key, inversions, locations)
      if (location != null) {
        locations[instr.key] = location
      }
    }
    println("${locations.size}: $locations")
  } while (knownSize != locations.size)
  return ":("
}

private fun invertFroms(instrs: Map<String, List<String>>): Map<String, List<String>> {
  return instrs.flatMap { (k, v) -> v.map { k to it } }.filter { it.second.contains("from") }
    .map { (a, instr) ->
      val tail = instr.split(" ")
      val start = tail.last()
      start to (tail.dropLast(1) + a).joinToString(" ")
    }.groupBy { it.first }.mapValues { (_, v) -> v.map { it.second } }
}

private fun betweenToFroms(instrs: Map<String, List<String>>, locations: Map<String, Pair<Int, Int>>): Map<String, List<String>> {
  return instrs.flatMap { (k, v) -> v.map { k to it } }.filter { it.second.contains("between") }
    .mapNotNull { (a, instr) ->
      // needs review
      val (start, end) = instr.removePrefix("between ").split(" and ")
      if (a in locations && end in locations) {
        val dr = locations[end]!!.first - locations[a]!!.first
        val dc = locations[end]!!.second - locations[a]!!.second
        start to "$dr,$dc from $a"
      } else if (a in locations && start in locations) {
        val dr = locations[a]!!.first - locations[start]!!.first
        val dc = locations[a]!!.second - locations[start]!!.second
        end to "$dr,$dc from $a"
      } else null
    }.groupBy { it.first }.mapValues { (_, v) -> v.map { it.second } }
}

private fun findRequired(id: String, instrs: Map<String, String>): List<String> {
  val rule = instrs[id] ?: return emptyList()
  return when {
    rule.startsWith("at") -> {
      val (r, c) = rule.removePrefix("at ").split(",")
      emptyList()
    }
    rule.startsWith("between") -> {
      val (start, end) = rule.removePrefix("between ").split(" and ")
      listOf(start, end) + findRequired(start, instrs) + findRequired(end, instrs)
    }
    rule.contains("from") -> {
      val (moves, reference) = rule.split(" from ")
      listOf(reference) + findRequired(reference, instrs)
    }
    else -> emptyList()
  }
}
