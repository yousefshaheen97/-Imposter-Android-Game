package com.example.imposter.model

data class GameState(
    val players: List<Player> = emptyList(),
    val roles: List<PlayerRole> = emptyList(),
    val selectedCard: WordCard? = null,
    val currentRevealIndex: Int = 0,
    val phase: GamePhase = GamePhase.SETUP,
    val votes: Map<Int, Int> = emptyMap(),
    val currentVoterIndex: Int = 0,
    val selectedCategories: Set<String> = emptySet()
)