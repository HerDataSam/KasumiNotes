package com.github.malitsplus.shizurunotes

import com.github.malitsplus.shizurunotes.data.KnightRank
import com.github.malitsplus.shizurunotes.data.NodeState
import com.github.malitsplus.shizurunotes.data.PrincessKnight
import com.github.malitsplus.shizurunotes.data.SkillEffect
import com.github.malitsplus.shizurunotes.data.SkillNode
import com.github.malitsplus.shizurunotes.data.SkillStep
import com.github.malitsplus.shizurunotes.data.SkillTree
import org.junit.Assert.assertEquals
import org.junit.Test

class SkillTreeTest {
    private fun node(id: Int, vararg requires: Int, steps: Int = 5) = SkillNode(id, requires.toList(), (1..steps).map {
        SkillStep(listOf(SkillEffect(listOf(1, 2), 1, id * 100 * it)), 7, 10, 1000)
    })

    // 1 splits into 2 and 3, which meet in 4
    private val tree = SkillTree(nodes = listOf(node(1), node(2, 1), node(3, 1), node(4, 2, 3, steps = 1)))

    @Test
    fun fillsAllNodesBefore() {
        assertEquals(mapOf(1 to 5, 2 to 5), tree.fillTo(emptyMap(), 2))
        assertEquals(tree.maxLevels, tree.fillTo(mapOf(1 to 2), 4))
        assertEquals("nodes after it are cleared", mapOf(1 to 5, 2 to 5, 3 to 5), tree.fillTo(tree.maxLevels, 2))
        assertEquals("other nodes stay", mapOf(1 to 5, 3 to 2, 2 to 5), tree.fillTo(mapOf(1 to 5, 3 to 2), 2))
    }

    @Test
    fun removingANodeRemovesTheNodesAfterIt() {
        assertEquals(mapOf(1 to 5, 3 to 5), tree.setLevel(tree.maxLevels, 2, 0))
        assertEquals(emptyMap<Int, Int>(), tree.setLevel(tree.maxLevels, 1, 0))
        assertEquals(mapOf(1 to 3), tree.setLevel(emptyMap(), 1, 3))
    }

    @Test
    fun states() {
        val levels = mapOf(1 to 5, 2 to 3)
        assertEquals(
            listOf(NodeState.DONE, NodeState.IN_PROGRESS, NodeState.OPEN, NodeState.LOCKED), tree.nodes.map { tree.state(levels, it) }
        )
        assertEquals(2, tree.lastReached(levels))
        assertEquals(1, tree.lastReached(emptyMap()))
    }

    @Test
    fun totalUsesTheReachedStep() {
        val total = tree.total(mapOf(1 to 5, 2 to 3))
        assertEquals(mapOf(1 to 500 + 600), PrincessKnight.forTalent(total, 2))
        assertEquals(emptyMap<Int, Int>(), PrincessKnight.forTalent(total, 3))
        assertEquals(2 + 5 + 1, tree.remainingSteps(mapOf(1 to 5, 2 to 3)).size)
    }

    @Test
    fun knightRank() {
        val rank = KnightRank(mapOf(7 to 5L), listOf(0, 100, 250))
        assertEquals("other items give no points", 50, rank.points(7, 10) + rank.points(8, 10))
        assertEquals(8 * 50L, rank.points(tree.reachedSteps(mapOf(1 to 5, 2 to 3))))
        assertEquals(listOf(1, 1, 2, 3, 3), listOf(0L, 99, 100, 250, 9999).map { rank.rank(it) })
        assertEquals(null, rank.total(4))
        assertEquals(listOf(100L, 175L, 250L), listOf(2 to 0.0, 2 to 0.5, 3 to 0.5).map { (level, progress) -> rank.points(level, progress) })
    }

    @Test
    fun savedProgress() {
        val levels = mapOf(1 to 5, 2 to 3)
        assertEquals(levels, tree.load(tree.save(levels)))
        assertEquals("unknown nodes and too high levels", mapOf(4 to 1), tree.load("99:1,4:7,x,2:0,:,3"))
        assertEquals(emptyMap<Int, Int>(), tree.load(""))
    }
}
