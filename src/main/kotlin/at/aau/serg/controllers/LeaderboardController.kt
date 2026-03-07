package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestParam

@RestController
@RequestMapping("/leaderboard")
class LeaderboardController(
    private val gameResultService: GameResultService
) {

    @GetMapping
    fun getLeaderboard(@RequestParam(required = false) rank: Int?): ResponseEntity<List<GameResult>> {
        val leaderboard = gameResultService.getGameResults().sortedWith(compareBy({ -it.score }, { it.timeInSeconds }))

        if (rank == null) {
            return ResponseEntity.ok(leaderboard)
        } else if (rank < 1 || rank > leaderboard.size) {
            return ResponseEntity.badRequest().build()
        }

        val index = rank - 1
        val beginning = maxOf(0, index - 3)
        val end = minOf(leaderboard.size, index + 4)

        return ResponseEntity.ok(leaderboard.subList(beginning, end))
    }
}