package au.edu.utas.kit305.tutorial05

import android.media.Image
import com.google.firebase.firestore.Exclude

class Match(
    @get:Exclude var id: String? = null,
    var home: Team = Team(),
    var away: Team = Team(),
    var date: String = "",
    var status: String = "New", // "New", "Live", "Ended"
    var currentQuarter: Int = 1,
    var startTime: Long = 0L,
    var lastAction: Action? = null,
    var matchStarted: Boolean = false,
    var homeScore: String = "",
    var awayScore: String = "",
    var winner: String = "", // "Home", "Away", "Draw"
)

// Define an array of Players inside Team
data class Team(
    var name: String = "",
    var players: MutableList<Player> = mutableListOf(),
    var actions: MutableList<Action> = mutableListOf()
)

data class Player(
    var playerName: String = "",
    var positionNumber: Int = 0,
    var image: String = "",
    var injuryStatus : Boolean = false,
)

data class Action(
    var action: String = "",
    var actionTeam: String = "",
    var time: String = "",
    var playerName: String = "",
    var positionNumber: Int = 0,
    var actionQuarter: Int = 1,
)
