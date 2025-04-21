package au.edu.utas.kit305.tutorial05

import com.google.firebase.firestore.Exclude

class Match(
    @get:Exclude var id: String? = null,
    var home: Team = Team(),
    var away: Team = Team(),
    var date: String = "",
    var status: String = "Upcoming", // "Upcoming", "Starting", "Ended"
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
)

data class Action(
    var action: String = "",
    var dateTime: String = "",
    var player_name: String = "",
    var player_position: Int = 0,
)
