package au.edu.utas.kit305.tutorial05

import com.google.firebase.firestore.Exclude

class Match(
    @get:Exclude var id: String? = null,
    var home: Team = Team(),
    var away: Team = Team()
)

data class Team(
    var name: String = "",
    var score: String = "",
)
