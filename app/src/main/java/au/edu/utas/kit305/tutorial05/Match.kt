package au.edu.utas.kit305.tutorial05

import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.Exclude

class Match(
    @get:Exclude var id: String? = null,
    var home: Team = Team(),
    var away: Team = Team(),
    var date: String = "",
    var status: String = "Upcoming", // "Upcoming", "Live", "Completed"
)

data class Team(
    var name: String = "",
//    var score: Map<String, String> = mapOf( // Thanks Copilot
//        "Q1" to "",
//        "Q2" to "",
//        "Q3" to "",
//        "Q4" to ""
//    ),
//    var actions: List<Action> = listOf(),
//    var players: List<DocumentReference> = listOf()
)

data class Player(
    var player_name: String = "",
    var number: String = "",
    var image: String = "",
)

data class Action(
    var action: String = "",
    var dateTime: String = "",
    var player_name: String = "",
)
