package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.junit.jupiter.api.BeforeEach
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.mockito.Mockito.`when` as whenever // when is a reserved keyword in Kotlin

class LeaderboardControllerTests {

    private lateinit var mockedService: GameResultService
    private lateinit var controller: LeaderboardController

    @BeforeEach
    fun setup() {
        mockedService = mock<GameResultService>()
        controller = LeaderboardController(mockedService)
    }

    @Test
    fun test_getLeaderboard_correctScoreSorting() {
        val first = GameResult(1, "first", 20, 20.0)
        val second = GameResult(2, "second", 15, 10.0)
        val third = GameResult(3, "third", 10, 15.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(second, first, third))

        val res = controller.getLeaderboard(null)
        val body = res.body!!
        verify(mockedService).getGameResults()
        assertEquals(3, body.size)
        assertEquals(first, body[0])
        assertEquals(second, body[1])
        assertEquals(third, body[2])
    }

    @Test
    fun test_getLeaderboard_sameScore_CorrectTimeSorting() {
        val first = GameResult(1, "first", 20, 10.0)
        val second = GameResult(2, "second", 20, 20.0)
        val third = GameResult(3, "third", 20, 30.0)

        whenever(mockedService.getGameResults()).thenReturn(listOf(second, first, third))

        val res = controller.getLeaderboard(null)
        val body = res.body!!

        verify(mockedService).getGameResults()
        assertEquals(3, body.size)
        assertEquals(first, body[0])
        assertEquals(second, body[1])
        assertEquals(third, body[2])
    }

    @Test
    fun test_getLeaderboard_validRank_returnsNeighbors() {
        val players = (1..10).map { GameResult(it.toLong(), "player$it", 100 - it, 10.0 + it) }
        whenever(mockedService.getGameResults()).thenReturn(players)

        val res = controller.getLeaderboard(5)
        val body = res.body!!

        assertEquals(7, body.size)
        assertEquals(players[1], body[0]) // Platz 2
        assertEquals(players[4], body[3]) // Platz 5 (angefragter)
        assertEquals(players[7], body[6]) // Platz 8
    }

    @Test
    fun test_getLeaderboard_rankAtStart_fewerNeighborsAbove() {
        val players = (1..10).map { GameResult(it.toLong(), "player$it", 100 - it, 10.0 + it) }
        whenever(mockedService.getGameResults()).thenReturn(players)

        val res = controller.getLeaderboard(1)
        val body = res.body!!

        assertEquals(4, body.size)
        assertEquals(players[0], body[0]) // Platz 1 (angefragter)
        assertEquals(players[3], body[3]) // Platz 4
    }

    @Test
    fun test_getLeaderboard_rankAtEnd_fewerNeighborsBelow() {
        val players = (1..10).map { GameResult(it.toLong(), "player$it", 100 - it, 10.0 + it) }
        whenever(mockedService.getGameResults()).thenReturn(players)

        val res = controller.getLeaderboard(10)
        val body = res.body!!

        assertEquals(4, body.size)
        assertEquals(players[6], body[0]) // Platz 7
        assertEquals(players[9], body[3]) // Platz 10 (angefragter)
    }

    @Test
    fun test_getLeaderboard_rankTooLarge_returns400() {
        val players = listOf(GameResult(1, "player1", 20, 10.0))
        whenever(mockedService.getGameResults()).thenReturn(players)

        val res = controller.getLeaderboard(5)

        assertEquals(400, res.statusCode.value())
        assertNull(res.body)
    }

    @Test
    fun test_getLeaderboard_rankZero_returns400() {
        val players = listOf(GameResult(1, "player1", 20, 10.0))
        whenever(mockedService.getGameResults()).thenReturn(players)

        val res = controller.getLeaderboard(0)

        assertEquals(400, res.statusCode.value())
        assertNull(res.body)
    }

    @Test
    fun test_getLeaderboard_rankNegative_returns400() {
        val players = listOf(GameResult(1, "player1", 20, 10.0))
        whenever(mockedService.getGameResults()).thenReturn(players)

        val res = controller.getLeaderboard(-1)

        assertEquals(400, res.statusCode.value())
        assertNull(res.body)
    }

}