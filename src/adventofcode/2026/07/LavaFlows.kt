package adventofcode.`2026`.`07`

import java.io.File

fun main() {
  val instrs = File("src/adventofcode/2026/07/input.txt").readLines().map<String, Instruction> { l ->
    val (id, rule) = l.split(" is ")
    when {
      rule.startsWith("at") -> {
        val (r, c) = rule.removePrefix("at ").split(",")
        AtInstr(id, r.toInt(), c.toInt())
      }
      rule.startsWith("between") -> {
        val (start, end) = rule.removePrefix("between ").split(" and ")
        BetweenInstr(id, start, end)
      }

      rule.contains("from") -> {
        val (moves, reference) = rule.split(" from ")
        val (dr, dc) = moves.split(",")
        FromInstr(id, reference, dr.toInt(), dc.toInt())
      }
      else -> throw IllegalStateException("Unknown rule: $rule")
    }
  }.groupBy { it.id }
  println(part1(instrs))
  println(part2(instrs))
}

private sealed class Instruction() {
  abstract val id: String
  abstract fun hasId(otherId: String): Boolean
  abstract fun getIds(): Set<String>
}
private data class AtInstr(override val id: String, val r: Int, val c: Int): Instruction() {
  override fun hasId(otherId: String): Boolean {
    return id == otherId
  }

  override fun getIds(): Set<String> {
    return setOf(id)
  }
}
private data class FromInstr(override val id: String, val fromId: String, val r: Int, val c: Int): Instruction() {
  override fun hasId(otherId: String): Boolean {
    return otherId == id || otherId == fromId
  }

  override fun getIds(): Set<String> {
    return setOf(id, fromId)
  }

  fun invert(): FromInstr {
    return FromInstr(fromId, id, -r, -c)
  }
}
private data class BetweenInstr(override val id: String, val startId: String, val endId: String): Instruction() {
  override fun hasId(otherId: String): Boolean {
    return otherId == id || otherId == startId || otherId == endId
  }

  override fun getIds(): Set<String> {
    return setOf(id, startId, endId)
  }
}

private fun part1(instrs: Map<String, List<Instruction>>): String {
  val (r, c) = find("SHOVEL", instrs)!!
  return "$r,$c"
}

private fun find(id: String, instrs: Map<String, List<Instruction>>, known: Map<String, Pair<Int, Int>>? = null, seen: Set<String> = emptySet()): Pair<Int, Int>? {
  val knownLocation = if (known != null) known[id] else null
  if (knownLocation != null) return knownLocation
  if (id in seen) return null
  val rules = instrs[id] ?: return null
  return rules.firstNotNullOfOrNull { rule ->
    when (rule) {
      is AtInstr -> rule.r to rule.c

      is BetweenInstr -> {
        val startLoc = find(rule.startId, instrs, known, seen + id)
        val endLoc = find(rule.endId, instrs, known, seen + id)
        if (startLoc != null && endLoc != null) {
          val (r1, c1) = startLoc
          val (r2, c2) = endLoc
          (r1 + r2) / 2 to (c1 + c2) / 2
        } else null
      }

      is FromInstr -> {
        val startLoc = find(rule.fromId, instrs, known, seen + id)
        if (startLoc != null) {
          val (r0, c0) = startLoc
          r0 + rule.r to c0 + rule.c
        } else null
      }
    }
  }
}

private fun part2(instrs: Map<String, List<Instruction>>): String {
  println(instrs.values.sumOf { it.size })
  val reqInstrs = findAllRequired("X", instrs).groupBy { it.id }
  println("needed: " + reqInstrs.size)

  val locations = HashMap<String, Pair<Int, Int>>()
  val invertedFroms = invertFroms(reqInstrs)
  var cleanInstrs = (reqInstrs.values.flatten() + invertedFroms.values.flatten()).groupBy { it.id }
  while (cleanInstrs.isNotEmpty()) {
    val knownKeys = locations.keys.toSet()
    val betweenFroms = convertBetweens(cleanInstrs, locations)
    println("  adding ${betweenFroms.size} froms: $betweenFroms")
    val inversions = (cleanInstrs.values.flatten() + betweenFroms.values.flatten()).groupBy { it.id }
    for (instr in inversions) {
      val location = find(instr.key, inversions, locations)
      if (location != null) {
        locations[instr.key] = location
      }
    }
    cleanInstrs = dropUsedInstructions(cleanInstrs, locations)
    println("  ${locations.size}, added ${locations.keys - knownKeys}")
    cleanInstrs = collapseDuplicates(cleanInstrs, locations)
    val discoverable = cleanInstrs.values.flatten().filter { it.getIds().size == 1 + it.getIds().count { id -> id in locations } }.distinct()
    println("discoverable: ${discoverable.size} $discoverable")
    println("partial: " + cleanInstrs.values.flatten().filter { it.getIds().any { it in locations } })
    if (discoverable.isEmpty()) break
  }
  println()
//  println("Required for NJKPRM: " + findAllRequired("NJKPRM", instrs))
//  println("locations: $locations")
//  println(cleanInstrs)
  return locations["X"].toString()
}

private fun collapseDuplicates(instrs: Map<String, List<Instruction>>, locations: Map<String, Pair<Int, Int>>): Map<String, List<Instruction>> {
  val dupes = locations.toList().groupBy { it.second }.map { (_, value) -> value.map { it.first } }.filter { it.size > 1 }
    .flatMap { xs -> xs.map { it to xs.first() } }.toMap()
  println("dupes: " + dupes)
  return instrs.values.flatten().map { instr ->
    when (instr) {
      is BetweenInstr -> {
        BetweenInstr(dupes[instr.id] ?: instr.id, dupes[instr.startId] ?: instr.startId, dupes[instr.endId] ?: instr.endId)
      }
      else -> instr
    }
  }.groupBy { it.id }
}

private fun resolveBetweenCycles(instrs: Map<String, List<Instruction>>, locations: Map<String, Pair<Int, Int>>): Map<String, List<Instruction>> {
//  A is at 0,0
//  D is at 2,0
//  A is between B and C
//  D is between B and X
//  C is between D and X
  val betweens = instrs.values.flatten().mapNotNull { it as? BetweenInstr }.map { "${it.startId}${it.id}${it.endId}" }
  TODO("needs impl")
}

private fun invertFroms(instrs: Map<String, List<Instruction>>): Map<String, List<Instruction>> {
  return instrs.flatMap { (k, v) -> v.map { k to it } }.filter { it.second is FromInstr }
    .map { (_, instr) ->
      val inverted = (instr as FromInstr).invert()
      inverted.id to inverted
    }.groupBy { it.first }.mapValues { (_, v) -> v.map { it.second } }
}

private fun convertBetweens(instrs: Map<String, List<Instruction>>, locations: Map<String, Pair<Int, Int>>): Map<String, List<Instruction>> {
  return instrs.flatMap { (k, v) -> v.map { k to it } }.filter { it.second is BetweenInstr }
    .flatMap { (_, instr) ->
      val newFroms = mutableListOf<FromInstr>()
      val base = instr as BetweenInstr
      val currLoc = locations[base.id]
      val startLoc = locations[base.startId]
      val endLoc = locations[base.endId]
      if (currLoc != null && startLoc != null) {
        newFroms.add(FromInstr(base.endId, base.id, currLoc.first - startLoc.first, currLoc.second - startLoc.second))
      }
      if (currLoc != null && endLoc != null) {
        newFroms.add(FromInstr(base.startId, base.id, currLoc.first - endLoc.first, currLoc.second - endLoc.second))
      }
      newFroms
    }.groupBy { it.id }
}

private fun dropUsedInstructions(instrs: Map<String, List<Instruction>>, locations: Map<String, Pair<Int, Int>>): Map<String, List<Instruction>> {
  return instrs.values.flatten().filter { it.getIds().any { id -> id !in locations } }.groupBy { it.id }
}

private fun findAllRequired(id: String, instrs: Map<String, List<Instruction>>): Set<Instruction> {
  val needed = findRequiredRaw(id, instrs).toMutableSet()
  do {
    val initialSize = needed.size
    val searchIds = needed.flatMap { it.getIds() }.toSet()
    for (id in searchIds) {
      val toAdd = findRequiredRaw(id, instrs)
      needed.addAll(toAdd)
    }
  } while (initialSize != needed.size)
  return needed
}

private fun findRequiredRaw(id: String, instrs: Map<String, List<Instruction>>): List<Instruction> {
  return instrs.values.flatten().filter { it.hasId(id) }
}

////// Idea: system of linear equations, simplify it.
private fun reduce(instrs: Map<String, List<Instruction>>, locations: Map<String, Pair<Int, Int>>): Int {
  val indicesById = (instrs.values.flatten().map { it.getIds() } + locations.keys).distinct().mapIndexed { idx, id -> id to idx }.toMap()
  val idsByIndices = indicesById.map { (idx, id) -> id to idx }.toMap()
  val rEqs = mutableListOf<List<Int>>()
  instrs.forEach { instr ->
    when (instr) {
      is AtInstr -> {
        val idIdx = indicesById[instr.id]!!
        rEqs.add(List(indicesById.size) { idx -> if (idx == idIdx) 1 else 0 } + instr.r)
      }
      is FromInstr -> {
        val idIdx = indicesById[instr.id]!!
        val fromIdx = indicesById[instr.fromId]!!
        rEqs.add(List(indicesById.size) { idx -> if (idx == idIdx) 1 else if (idx == fromIdx) -1 else 0 } + instr.r)
      }
      is BetweenInstr -> {
        val idIdx = indicesById[instr.id]!!
        val startIdIdx = indicesById[instr.startId]!!
        val endIdIdx = indicesById[instr.endId]!!
        rEqs.add(List(indicesById.size) { idx ->
          when (idx) {
            idIdx -> 2
            startIdIdx -> 1
            endIdIdx -> -1
            else -> 0
          }
        } + 0)
      }
    }
  }
  locations.forEach { (id, coords) ->
    val idIdx = indicesById[id]!!
    rEqs.add(List(indicesById.size) { idx -> if (idx == idIdx) 1 else 0 } + coords.first)
  }
  return 1
}

private fun eliminate(matrix: List<List<Int>>): List<List<Int>> {
  // sort rows
  var matrix = matrix.filterNot { it.all { it == 0 } }.sortedWith(Comparator { a, b ->
    val nonZeroComp = a.indexOfFirst { it != 0 }.compareTo(b.indexOfFirst { it != 0 })
    if (nonZeroComp != 0) return@Comparator nonZeroComp
    else a.count { it != 0 }.compareTo(b.count { it != 0 })
  }
  )
  // todo: the actual elimination
  return matrix
}
