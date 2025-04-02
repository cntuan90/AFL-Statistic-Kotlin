package au.edu.utas.kit305.tutorial05

import com.google.firebase.firestore.Exclude

data class Match(
    @get:Exclude var id: String? = null,
    var homeTeam: String = "",
    var awayTeam: String = ""
)

//    @get:Exclude var id : String? = null,
//
//    var homeTeam: String,
//    var awayTeam: String,
//    var date: String,
//    var homeScore: String,
//    var awayScore: String,
//    var status: String // "Upcoming", "Live", "Completed"
//)
//class Match (