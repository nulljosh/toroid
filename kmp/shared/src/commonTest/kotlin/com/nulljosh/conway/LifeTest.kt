package com.nulljosh.conway

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

// Same rule cases as life.test.js, for the Kotlin engine.

private fun board(w: Int, h: Int, pattern: List<String>? = null, x: Int = 0, y: Int = 0): Life {
    val g = Life(w, h)
    if (pattern != null) g.stamp(pattern, x, y)
    return g
}

class LifeTest {

    // The four rules, one at a time

    @Test
    fun loneCellDiesOfUnderpopulation() {
        val g = board(8, 8); g.set(4, 4, true); g.step()
        assertEquals(0, g.population())
    }

    @Test
    fun cellWithOneNeighbourDies() {
        val g = board(8, 8); g.set(3, 4, true); g.set(4, 4, true); g.step()
        assertEquals(0, g.population())
    }

    @Test
    fun cellWithTwoNeighboursSurvives() {
        val g = board(8, 8, listOf("OOO"), 2, 3); g.step()
        assertEquals(1, g.get(3, 3))
    }

    @Test
    fun cellWithThreeNeighboursSurvives() {
        val g = board(8, 8, listOf("OO", "OO"), 2, 2); g.step()
        assertEquals(4, g.population())
    }

    @Test
    fun cellWithFourNeighboursDiesOfOvercrowding() {
        val g = board(8, 8, listOf(".O.", "OOO", ".O."), 2, 2); g.step()
        assertEquals(0, g.get(3, 3))
    }

    @Test
    fun deadCellWithThreeNeighboursIsBorn() {
        val g = board(8, 8); g.set(2, 2, true); g.set(3, 2, true); g.set(2, 3, true); g.step()
        assertEquals(1, g.get(3, 3))
    }

    @Test
    fun deadCellWithTwoNeighboursStaysDead() {
        val g = board(8, 8); g.set(2, 2, true); g.set(3, 2, true); g.step()
        assertEquals(0, g.population())
    }

    // Known figures

    @Test
    fun blockIsAStillLife() {
        val g = board(8, 8, listOf("OO", "OO"), 2, 2)
        val before = g.cells.copyOf()
        for (i in 0 until 5) g.step()
        assertContentEquals(before, g.cells)
    }

    @Test
    fun beehiveIsAStillLife() {
        val g = board(10, 10, listOf(".OO.", "O..O", ".OO."), 3, 3)
        val before = g.cells.copyOf()
        g.step()
        assertContentEquals(before, g.cells)
    }

    @Test
    fun blinkerHasPeriodTwo() {
        val g = board(8, 8, PATTERNS.getValue("Blinker"), 2, 3)
        val before = g.cells.copyOf()
        g.step()
        assertNotEquals(before.toList(), g.cells.toList())
        g.step()
        assertContentEquals(before, g.cells)
    }

    @Test
    fun toadHasPeriodTwo() {
        val g = board(10, 10, PATTERNS.getValue("Toad"), 3, 4)
        val before = g.cells.copyOf()
        g.step(); g.step()
        assertContentEquals(before, g.cells)
    }

    @Test
    fun pulsarHasPeriodThree() {
        val g = board(20, 20, PATTERNS.getValue("Pulsar"), 3, 3)
        val before = g.cells.copyOf()
        g.step(); g.step()
        assertNotEquals(before.toList(), g.cells.toList())
        g.step()
        assertContentEquals(before, g.cells)
    }

    @Test
    fun gliderTravelsOneCellDiagonallyEveryFourGenerations() {
        val g = board(20, 20, PATTERNS.getValue("Glider"), 1, 1)
        for (i in 0 until 4) g.step()
        assertEquals(5, g.population())
        for ((x, y) in listOf(3 to 2, 4 to 3, 2 to 4, 3 to 4, 4 to 4)) {
            assertEquals(1, g.get(x, y), "expected a cell at $x,$y")
        }
    }

    @Test
    fun gliderReturnsToItsStartAfterCrossingA20x20Torus() {
        val g = board(20, 20, PATTERNS.getValue("Glider"), 1, 1)
        val before = g.cells.copyOf()
        for (i in 0 until 80) g.step() // 20 cells of travel at 1 per 4 generations
        assertContentEquals(before, g.cells)
    }

    @Test
    fun everyNamedPatternFitsItsBoardAndSurvivesAStep() {
        for ((name, rows) in PATTERNS) {
            val g = board(80, 40, rows, 2, 2)
            assertTrue(g.population() > 0, "$name stamped nothing")
            g.step()
        }
    }

    @Test
    fun blockAndBlinkerSideBySideKeepTheirPopulationAfterTenGenerations() {
        // Same start as life.test.js and the Swift check in ios/Checks/main.swift.
        val g = board(12, 12, listOf("OO", "OO"), 1, 1)
        g.stamp(PATTERNS.getValue("Blinker"), 6, 6)
        for (i in 0 until 10) g.step()
        assertEquals(7, g.population(), "4 (block) + 3 (blinker)")
    }

    // The torus

    @Test
    fun neighboursWrapAroundTheEdges() {
        val g = board(8, 8)
        g.set(0, 0, true); g.set(7, 0, true); g.set(0, 7, true)
        g.step()
        assertEquals(1, g.get(7, 7), "the opposite corner had three neighbours across the wrap")
    }

    @Test
    fun readingAndWritingOutOfBoundsWrapsRatherThanThrowing() {
        val g = board(8, 8)
        g.set(-1, -1, true)
        assertEquals(1, g.get(7, 7), "negative coordinates wrap to the far corner")
        g.set(8, 8, true)
        assertEquals(1, g.get(0, 0), "coordinates past the edge wrap to the origin")
    }

    @Test
    fun stampThatRunsOffTheEdgeWrapsInsteadOfBeingClipped() {
        val g = board(8, 8, listOf("OOO"), 7, 0)
        assertEquals(1, g.get(7, 0))
        assertEquals(1, g.get(0, 0))
        assertEquals(1, g.get(1, 0))
        assertEquals(3, g.population())
    }

    // Board bookkeeping

    @Test
    fun generationCountsUpAndClearResetsIt() {
        val g = board(8, 8); g.randomize()
        g.step(); g.step()
        assertEquals(2, g.generation)
        g.clear()
        assertEquals(0, g.generation)
        assertEquals(0, g.population())
    }

    @Test
    fun toggleFlipsACellBothWays() {
        val g = board(8, 8)
        g.toggle(1, 1); assertEquals(1, g.get(1, 1))
        g.toggle(1, 1); assertEquals(0, g.get(1, 1))
    }

    @Test
    fun randomizeRespectsDensityZeroAndOne() {
        val g = board(8, 8)
        g.randomize(0.0); assertEquals(0, g.population())
        g.randomize(1.0); assertEquals(64, g.population())
    }

    @Test
    fun outOfRangeDensityDoesNotCorruptTheBoard() {
        val g = board(8, 8)
        g.randomize(5.0); assertEquals(64, g.population())
        g.randomize(-5.0); assertEquals(0, g.population())
    }

    @Test
    fun emptyBoardStaysEmptyForever() {
        val g = board(8, 8)
        for (i in 0 until 10) g.step()
        assertEquals(0, g.population())
    }

    @Test
    fun resizeKeepsWhatStillFitsAndDropsTheRest() {
        val g = board(10, 10)
        g.set(1, 1, true); g.set(9, 9, true)
        val small = g.resized(5, 5)
        assertEquals(1, small.get(1, 1), "a cell inside the new bounds survives")
        assertEquals(1, small.population(), "the cell outside them is gone")
        assertEquals(5, small.cols)
    }

    @Test
    fun resizeToTheSameSizeIsANoOp() {
        val g = board(6, 6); g.set(2, 2, true)
        assertTrue(g.resized(6, 6) === g)
    }

    @Test
    fun growingABoardKeepsEveryCellAndLeavesTheNewSpaceDead() {
        val g = board(4, 4); g.set(3, 3, true)
        val big = g.resized(6, 6)
        assertEquals(1, big.get(3, 3), "a cell inside the old bounds survives")
        assertEquals(1, big.population(), "the new rows and columns start dead")
    }

    // Guards

    @Test
    fun oneByOneBoardIsLegalAndItsLoneCellDies() {
        val g = Life(1, 1)
        g.set(0, 0, true)
        g.step()
        assertEquals(0, g.population(), "on a 1x1 torus a cell is its own eight neighbours")
    }

    @Test
    fun zeroAndNegativeDimensionsAreClampedNotCrashed() {
        assertEquals(1, Life(0, 0).cols)
        assertEquals(1, Life(-4, -4).rows)
    }

    @Test
    fun stampIgnoresDotsAndSpaces() {
        val g = board(8, 8, listOf(". .", "X#O"), 1, 1)
        assertEquals(3, g.population())
    }

    @Test
    fun cellsArrayMatchesTheBoardSize() {
        assertEquals(21, Life(7, 3).cells.size)
    }

    // Long simulations with a known answer

    @Test
    fun gosperGunFiresOneGliderEveryThirtyGenerations() {
        val g = board(80, 60, PATTERNS.getValue("Gosper gun"), 2, 2)
        val gun = g.cells.copyOf()
        for (shots in 1..4) {
            for (i in 0 until 30) g.step()
            assertEquals(36 + 5 * shots, g.population(), "36 (gun) + 5 for each of $shots gliders")
            assertTrue(gun.indices.all { gun[it].toInt() == 0 || g.cells[it].toInt() == 1 }, "the gun is back where it started")
        }
    }
}
