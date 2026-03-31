package com.example.imposter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.imposter.model.GamePhase
import com.example.imposter.ui.discussion.DiscussionScreen
import com.example.imposter.ui.home.HomeScreen
import com.example.imposter.ui.result.ResultScreen
import com.example.imposter.ui.reveal.RevealScreen
import com.example.imposter.ui.theme.ImposterTheme
import com.example.imposter.ui.voting.VotingScreen
import com.example.imposter.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ImposterTheme {
                val gameViewModel: GameViewModel = viewModel()
                val state = gameViewModel.uiState

                when (state.phase) {
                    GamePhase.SETUP -> {
                        HomeScreen(
                            players = state.players,
                            selectedCategories = state.selectedCategories,
                            categories = com.example.imposter.data.WordRepository.categories,
                            onToggleCategory = { gameViewModel.toggleCategory(it) },
                            onAddPlayer = { gameViewModel.addPlayer(it) },
                            onRemovePlayer = { gameViewModel.removePlayer(it) },
                            onStartGame = { gameViewModel.startGame() }
                        )
                    }

                    GamePhase.REVEAL -> {
                        val currentPlayerRole = state.roles[state.currentRevealIndex]
                        val selectedCard = state.selectedCard

                        if (selectedCard != null) {
                            RevealScreen(
                                playerRole = currentPlayerRole,
                                selectedCard = selectedCard,
                                onNext = { gameViewModel.nextReveal() }
                            )
                        }
                    }

                    GamePhase.DISCUSSION -> {
                        DiscussionScreen(
                            onStartVoting = { gameViewModel.startVoting() }
                        )
                    }

                    GamePhase.VOTING -> {
                        val currentVoter = state.players[state.currentVoterIndex]

                        VotingScreen(
                            currentVoter = currentVoter,
                            players = state.players,
                            onVote = { votedPlayerId ->
                                gameViewModel.submitVote(votedPlayerId)
                            }
                        )
                    }

                    GamePhase.RESULT -> {
                        ResultScreen(
                            imposter = gameViewModel.getImposter(),
                            mostVotedPlayer = gameViewModel.getMostVotedPlayer(),
                            playersWon = gameViewModel.didPlayersWin(),
                            selectedCard = state.selectedCard,
                            onPlayAgain = { gameViewModel.resetGame() }
                        )
                    }
                }
            }
        }
    }
}