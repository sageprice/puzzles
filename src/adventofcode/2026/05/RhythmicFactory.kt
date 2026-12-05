package adventofcode.`2026`.`05`

import java.io.File

fun main() {
  val buttons = File("src/adventofcode/2026/05/input.txt").readText()
    .split(" ")
    .map { it.trim { c -> c in "[]" } }
  println(part1(buttons).sum())
  println(part2(buttons).sum())
}

private fun part1(buttons: List<String>): Set<Long> {
  return recurseButtons(buttons, 3, setOf(0))
}

private fun part2(buttons: List<String>): Set<Long> {
  return applyToConvergence(buttons)
}

private fun recurseButtons(buttons: List<String>, presses: Int, currentValues: Set<Long>): Set<Long> {
  if (presses == 0) return currentValues
  val output = mutableSetOf<Long>()
  buttons.forEach { button ->
    output.addAll(recurseButtons(buttons, presses - 1, currentValues.map { press(button, it) }.toSet()))
  }
  return output
}

private fun applyToConvergence(buttons: List<String>): Set<Long> {
  var initial = setOf(1L)
  val output = initial.toMutableSet()
  while (true) {
    buttons.forEach { button -> output.addAll(initial.map { v -> press(button, v) }.filter { it < 10000 }) }
    if (output.size == initial.size) break
    initial = output.toSet()
  }
  return output
}

private fun press(button: String, value: Long): Long {
  return when {
    button == "bksp" -> value / 10
    button == "oct" -> value.toString(8).toLong()
    button.startsWith('*') -> value * button.substring(1).toLong()
    button.startsWith('/') -> value / button.substring(1).toLong()
    button.contains("->") -> {
      val (a, b) = button.split("->")
      value.toString().replace(a, b).toLong()
    }
    button.toLongOrNull() != null -> value * 10 + button.toLong()
    else -> throw IllegalStateException("Unknown button: [$button]")
  }
}