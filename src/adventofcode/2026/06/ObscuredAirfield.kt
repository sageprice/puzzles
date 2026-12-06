package adventofcode.`2026`.`06`

import java.io.File
import kotlin.math.max

fun main() {
  val connections = File("src/adventofcode/2026/06/input.txt").readLines()
    .associate {
      val (src, links) = it.split("-")
      src to links.split(",")
    }
  val fullGrid = getFullConnections(connections)
  println(part1(fullGrid))
  println(part2(fullGrid))
}

private fun getFullConnections(links: Map<String, List<String>>): Map<String, Set<String>> {
  val connections = links.mapValues { (_, v) -> v.toMutableSet() }.toMutableMap()
  links.keys.forEach { k ->
    links[k]?.forEach { v ->
      val valuesLinks = connections[v]
      if (valuesLinks == null) {
        connections[v] = mutableSetOf(k)
      } else {
        connections[v]?.add(k)
      }
    }
  }
  return connections
}

private fun part1(links: Map<String, Set<String>>): String {
  var initial = links.filter { it.value.size < 4 }.keys.toSet()
  val seen = initial.toMutableSet()
  var remaining = links.keys.filter { it !in initial }.toSet()
  while (remaining.size != 1) {
    initial = initial.flatMap { links[it] ?: emptySet() }.filter { it !in seen }.toSet()
    seen.addAll(initial)
    remaining = remaining - initial
  }
  return remaining.first()
}

private fun part2(links: Map<String, Set<String>>): String {
  val coords = buildInitialCoordinates(links)
  val (ra, ca) = coords["1"]!!
  val coords1AtOrigin = shift(coords, -ra, -ca)

  val id1Coords = 47 to 30
  val id2Coords = 29 to 59
  val id3Coords = 56 to 35
  val target = "2026"
//  // test values
//  val id1Coords = 11 to 20
//  val id2Coords = 10 to 22
//  val id3Coords = 12 to 20
//  val target = "7"
  for (rotCount in 0..3) {
    var remapped = coords1AtOrigin.toMap()
    repeat(rotCount) { remapped = rotate(remapped) }
    remapped = shift(remapped, id1Coords.first, id1Coords.second)
    if (remapped["2"] == id2Coords && remapped["3"] == id3Coords) {
//      println("Found through rotation and shift")
      val (r, c) = remapped[target]!!
      return "$r,$c"
    }
  }
  for (rotCount in 0..3) {
    var remapped = reflect(coords1AtOrigin.toMap())
    repeat(rotCount) { remapped = rotate(remapped) }
    remapped = shift(remapped, id1Coords.first, id1Coords.second)
    if (remapped["2"] == id2Coords && remapped["3"] == id3Coords) {
//      println("Found through reflect, rotation, and shift")
      val (r, c) = remapped[target]!!
      return "$r,$c"
    }
  }
  throw IllegalStateException("Could not remap successfully")
}

private fun buildInitialCoordinates(links: Map<String, Set<String>>): Map<String, Pair<Int, Int>> {
  val origin = links.keys.first { links[it]?.size == 2 }
  var lastDiagonal = links[origin]!!.toList()
  val (r0, c0) = lastDiagonal
  val coords = mutableMapOf(origin to (0 to 0), r0 to (1 to 0), c0 to (0 to 1))
  while (lastDiagonal.size > 1) {
    val nextDiagonal = mutableListOf<String>()
    for (id in lastDiagonal) {
      val neighbors = links[id]?.associateWith { nId -> links[nId]!!.filter { it in coords } }!!
      for ((nId, mappedNeighborIds) in neighbors) {
        if (nId in coords) continue
        if (mappedNeighborIds.size == 2) {
          val (n1, n2) = mappedNeighborIds.map { coords[it]!! }
          val r = max(n1.first, n2.first)
          val c = max(n1.second, n2.second)
          coords[nId] = r to c
          nextDiagonal.add(nId)
        } else if (mappedNeighborIds.size == 1) {
          val loneNeighborCoords = coords[id]!!
          if (loneNeighborCoords.first == 0) {
            coords[nId] = 0 to loneNeighborCoords.second + 1
          } else {
            coords[nId] = loneNeighborCoords.first + 1 to 0
          }
          nextDiagonal.add(nId)
        }
      }
    }
    lastDiagonal = nextDiagonal
  }
  return coords
}

private fun shift(coords: Map<String, Pair<Int, Int>>, dr: Int, dc: Int): Map<String, Pair<Int, Int>> {
  val newCoords = coords.toMutableMap()
  for (k in coords.keys) {
    val (r0, c0) = coords[k]!!
    newCoords[k] = r0 + dr to c0 + dc
  }
  return newCoords
}

private fun rotate(coords: Map<String, Pair<Int, Int>>): Map<String, Pair<Int, Int>> {
  return coords.mapValues { (_, p) ->
    val (r0, c0) = p
    c0 to -r0
  }
}

private fun reflect(coords: Map<String, Pair<Int, Int>>): Map<String, Pair<Int, Int>> {
  return coords.mapValues { (_, p) ->
    val (r0, c0) = p
    c0 to r0
  }
}
