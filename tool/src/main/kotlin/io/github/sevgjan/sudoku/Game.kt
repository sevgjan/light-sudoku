package io.github.sevgjan.sudoku

import kotlinx.serialization.Serializable

/** DAILY counts toward stats; REPLAY and PRACTICE are extra rounds that don't. */
enum class Mode { DAILY, REPLAY, PRACTICE }

/** One game's progress. [notes] holds a 9-bit candidate mask per cell. */
@Serializable
data class Game(
    val day: Long,
    val givens: List<Int>,
    val solution: List<Int>,
    val entries: List<Int> = List(Sudoku.SIZE) { 0 },
    val notes: List<Int> = List(Sudoku.SIZE) { 0 },
    val elapsedSeconds: Long = 0,
    val solved: Boolean = false,
    val mode: Mode = Mode.DAILY,
    val undosLeft: Int = MAX_UNDOS,
    /** Wrong digits placed so far; the game is lost at [MAX_MISTAKES]. */
    val mistakes: Int = 0,
) {
    val failed: Boolean get() = mistakes >= MAX_MISTAKES

    /** Solved or out of mistakes: the board no longer takes input. */
    val finished: Boolean get() = solved || failed

    fun valueAt(cell: Int): Int = givens[cell].takeIf { it != 0 } ?: entries[cell]

    fun isGiven(cell: Int): Boolean = givens[cell] != 0

    /** A placed digit that doesn't match the solution. */
    fun isWrong(cell: Int): Boolean = entries[cell] != 0 && entries[cell] != solution[cell]

    /** Correct digits are locked in, like givens. */
    fun isLocked(cell: Int): Boolean = isGiven(cell) || (entries[cell] != 0 && !isWrong(cell))

    fun enter(cell: Int, digit: Int, asNote: Boolean): Game {
        if (isLocked(cell) || finished) return this
        if (asNote) {
            if (entries[cell] != 0) return this
            val toggled = notes[cell] xor (1 shl (digit - 1))
            return copy(notes = notes.replaced(cell, toggled))
        }
        if (entries[cell] == digit) return this
        if (digit != solution[cell]) {
            // A wrong digit stays on the board, marked, and costs a mistake. Notes are left alone.
            return copy(entries = entries.replaced(cell, digit), mistakes = mistakes + 1)
        }
        // A correct digit clears itself from the notes of every peer.
        val cleared = notes.mapIndexed { i, mask ->
            if (i == cell) 0 else if (i in Sudoku.peers[cell]) mask and (1 shl (digit - 1)).inv() else mask
        }
        val next = copy(entries = entries.replaced(cell, digit), notes = cleared)
        return next.copy(solved = next.isComplete())
    }

    fun erase(cell: Int): Game =
        if (isLocked(cell) || finished) this else copy(entries = entries.replaced(cell, 0), notes = notes.replaced(cell, 0))

    fun isComplete(): Boolean = (0 until Sudoku.SIZE).all { valueAt(it) == solution[it] }

    fun hasNote(cell: Int, digit: Int): Boolean = notes[cell] and (1 shl (digit - 1)) != 0

    /** Same puzzle from a blank board. */
    fun restarted(mode: Mode): Game = Game(day, givens, solution, mode = mode)

    companion object {
        const val MAX_UNDOS = 3
        const val MAX_MISTAKES = 3

        fun new(day: Long, puzzle: Puzzle, mode: Mode = Mode.DAILY) =
            Game(day, puzzle.givens.toList(), puzzle.solution.toList(), mode = mode)
    }
}

/** Streak counts consecutive days solved; solving yesterday's streak + today keeps it going. */
@Serializable
data class Stats(val streak: Int = 0, val lastSolvedDay: Long = Long.MIN_VALUE, val bestSeconds: Long? = null) {
    fun current(today: Long): Int = if (lastSolvedDay == today || lastSolvedDay == today - 1) streak else 0

    fun solved(day: Long, seconds: Long): Stats {
        if (lastSolvedDay == day) return this
        val nextStreak = if (lastSolvedDay == day - 1) streak + 1 else 1
        return Stats(nextStreak, day, bestSeconds?.coerceAtMost(seconds) ?: seconds)
    }
}

fun formatDuration(seconds: Long): String {
    val h = seconds / 3600
    val m = seconds % 3600 / 60
    val s = seconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

private fun List<Int>.replaced(index: Int, value: Int): List<Int> = toMutableList().also { it[index] = value }
