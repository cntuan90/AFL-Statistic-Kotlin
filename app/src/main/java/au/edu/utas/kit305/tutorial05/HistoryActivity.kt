package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import au.edu.utas.kit305.tutorial05.databinding.ActivityHistoryBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.text.SimpleDateFormat
import java.util.Date

class HistoryActivity : AppCompatActivity() {
    private lateinit var ui : ActivityHistoryBinding
    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(ui.root)

        val db = Firebase.firestore
        val matchesCollection = db.collection("matches")
        val matchObject = Match()

    }

    // Function to calculate match score
    private fun calculateMatchScore(matchObject: Match, filter: String = ""): Array<String> {
        // Check if is whole team selected or not
        var homePlayerActions = matchObject.home.actions
        var awayPlayerActions = matchObject.away.actions

        if (filter.isNotEmpty()) {
            // Filter actions based on the selected quarter
            homePlayerActions = handleFilter(homePlayerActions, filter)
            awayPlayerActions = handleFilter(awayPlayerActions, filter)

        }

        // Calculate the scores for each quarter and render on UI
        val homeScoreQ1Goals = homePlayerActions.count { it.action == "goal" && it.actionQuarter == 1 }
        val homeScoreQ1Behinds = homePlayerActions.count { it.action == "behind" && it.actionQuarter == 1 }
        val awayScoreQ1Goals = awayPlayerActions.count { it.action == "goal" && it.actionQuarter == 1 }
        val awayScoreQ1Behinds = awayPlayerActions.count { it.action == "behind" && it.actionQuarter == 1 }

        val homeScoreQ2Goals = homePlayerActions.count { it.action == "goal" && it.actionQuarter == 2 } + homeScoreQ1Goals
        val homeScoreQ2Behinds = homePlayerActions.count { it.action == "behind" && it.actionQuarter == 2 } + homeScoreQ1Behinds
        val awayScoreQ2Goals = awayPlayerActions.count { it.action == "goal" && it.actionQuarter == 2 } + awayScoreQ1Goals
        val awayScoreQ2Behinds = awayPlayerActions.count { it.action == "behind" && it.actionQuarter == 2 } + awayScoreQ1Behinds

        val homeScoreQ3Goals = homePlayerActions.count { it.action == "goal" && it.actionQuarter == 3 } + homeScoreQ2Goals
        val homeScoreQ3Behinds = homePlayerActions.count { it.action == "behind" && it.actionQuarter == 3 } + homeScoreQ2Behinds
        val awayScoreQ3Goals = awayPlayerActions.count { it.action == "goal" && it.actionQuarter == 3 } + awayScoreQ2Goals
        val awayScoreQ3Behinds = awayPlayerActions.count { it.action == "behind" && it.actionQuarter == 3 } + awayScoreQ2Behinds

        val homeScoreFinalGoals = homePlayerActions.count { it.action == "goal" && it.actionQuarter == 4} + homeScoreQ3Goals
        val homeScoreFinalBehinds = homePlayerActions.count { it.action == "behind" && it.actionQuarter == 4} + homeScoreQ3Behinds
        val homeScoreFinalTotal = homeScoreFinalGoals * 6 + homeScoreFinalBehinds
        val awayScoreFinalGoals = awayPlayerActions.count { it.action == "goal" && it.actionQuarter == 4} + awayScoreQ3Goals
        val awayScoreFinalBehinds = awayPlayerActions.count { it.action == "behind" && it.actionQuarter == 4} + awayScoreQ3Behinds
        val awayScoreFinalTotal = awayScoreFinalGoals * 6 + awayScoreFinalBehinds

        // Find the winner of the match
        val winner = if (homeScoreFinalTotal > awayScoreFinalTotal) {
            HOME
        } else if (homeScoreFinalTotal < awayScoreFinalTotal) {
            AWAY
        } else {
            "Draw"
        }

        // return the final scores
        return arrayOf(
            String.format("%d . %d (%d)", homeScoreFinalGoals, homeScoreFinalBehinds, homeScoreFinalTotal),
            String.format("%d . %d (%d)", awayScoreFinalGoals, awayScoreFinalBehinds, awayScoreFinalTotal),
            winner
        )
    }

    private fun handleFilter (actions: MutableList<Action>, filter: String): MutableList<Action> {
        return when (filter) {
            Q1 -> actions.filter { it.actionQuarter == 1 }.toMutableList()
            Q2 -> actions.filter { it.actionQuarter == 2 }.toMutableList()
            Q3 -> actions.filter { it.actionQuarter == 3 }.toMutableList()
            FINAL -> actions.filter { it.actionQuarter == 4 }.toMutableList()
            else -> actions
        }
    }
}