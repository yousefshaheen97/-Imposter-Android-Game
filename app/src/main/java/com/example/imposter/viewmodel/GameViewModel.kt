package com.example.imposter.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.imposter.data.WordRepository
import com.example.imposter.model.GamePhase
import com.example.imposter.model.GameState
import com.example.imposter.model.Player
import com.example.imposter.model.PlayerRole
import com.example.imposter.model.Role

class GameViewModel : ViewModel() {

    var uiState by mutableStateOf(GameState())
        private set

    fun addPlayer(name: String) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return

        val newPlayer = Player(
            id = uiState.players.size,
            name = cleanName
        )

        uiState = uiState.copy(
            players = uiState.players + newPlayer
        )
    }

    fun removePlayer(player: Player) {
        uiState = uiState.copy(
            players = uiState.players.filter { it.id != player.id }
        )
    }

    fun toggleCategory(category: String) {
        val updatedCategories = uiState.selectedCategories.toMutableSet()

        if (updatedCategories.contains(category)) {
            updatedCategories.remove(category)
        } else {
            updatedCategories.add(category)
        }

        uiState = uiState.copy(selectedCategories = updatedCategories)
    }

    fun startGame() {
        if (uiState.players.size < 3) return

        val availableWords = if (uiState.selectedCategories.isEmpty()) {
            WordRepository.sampleWords
        } else {
            WordRepository.sampleWords.filter {
                uiState.selectedCategories.contains(it.category)
            }
        }

        if (availableWords.isEmpty()) return

        val selectedCard = availableWords.random()
        val imposterId = uiState.players.random().id

        val roles = uiState.players.map { player ->
            PlayerRole(
                player = player,
                role = if (player.id == imposterId) Role.IMPOSTER else Role.NORMAL
            )
        }

        uiState = uiState.copy(
            roles = roles,
            selectedCard = selectedCard,
            currentRevealIndex = 0,
            currentVoterIndex = 0,
            phase = GamePhase.REVEAL,
            votes = emptyMap()
        )
    }

    fun nextReveal() {
        val nextIndex = uiState.currentRevealIndex + 1

        uiState = if (nextIndex < uiState.roles.size) {
            uiState.copy(currentRevealIndex = nextIndex)
        } else {
            uiState.copy(phase = GamePhase.DISCUSSION)
        }
    }

    fun startVoting() {
        uiState = uiState.copy(
            phase = GamePhase.VOTING,
            currentVoterIndex = 0
        )
    }

    fun submitVote(votedPlayerId: Int) {
        if (uiState.currentVoterIndex >= uiState.players.size) return

        val currentVoter = uiState.players[uiState.currentVoterIndex]
        val updatedVotes = uiState.votes + (currentVoter.id to votedPlayerId)
        val nextVoterIndex = uiState.currentVoterIndex + 1

        uiState = if (nextVoterIndex < uiState.players.size) {
            uiState.copy(
                votes = updatedVotes,
                currentVoterIndex = nextVoterIndex
            )
        } else {
            uiState.copy(
                votes = updatedVotes,
                currentVoterIndex = nextVoterIndex,
                phase = GamePhase.RESULT
            )
        }
    }

    fun getImposter() = uiState.roles.firstOrNull { it.role == Role.IMPOSTER }?.player

    fun getMostVotedPlayer(): Player? {
        val mostVotedPlayerId = uiState.votes.values
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key

        return uiState.players.firstOrNull { it.id == mostVotedPlayerId }
    }

    fun didPlayersWin(): Boolean {
        val imposter = getImposter()
        val mostVotedPlayer = getMostVotedPlayer()

        return imposter != null &&
                mostVotedPlayer != null &&
                imposter.id == mostVotedPlayer.id
    }

    fun resetGame() {
        uiState = GameState(
            players = uiState.players,
            selectedCategories = uiState.selectedCategories
        )
    }
}