package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import au.edu.utas.kit305.tutorial05.databinding.ActivityHistoryBinding
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.toObject
import com.google.firebase.ktx.Firebase

val endedMatches = mutableListOf<Match>()

data class MatchItem(val id: String, val name: String) {
    override fun toString(): String {
            return name
        }
}

class HistoryActivity : AppCompatActivity() {
    private lateinit var ui: ActivityHistoryBinding

    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(ui.root)

        val fragments = listOf(
            HistoryFragment(),
            SummaryFragment(),
            TimelineFragment(),
        )

        val adapter = ViewPagerAdapter(this, fragments)
        ui.viewPager.adapter = adapter

        TabLayoutMediator(ui.tabLayout, ui.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Past Matches"
                1 -> "Actions Summary"
                2 -> "Actions Timeline"
                else -> null
            }
        }.attach()

        val db = Firebase.firestore
        val matchesCollection = db.collection("matches")

        // Get the match data from Firestore which is ended
        matchesCollection.whereEqualTo("status", "Ended").get()
            .addOnSuccessListener { documents ->
                val matchItems = mutableListOf<MatchItem>()
                for (document in documents) {
                    val match = document.toObject<Match>()
                    match.id = document.id // Set the match ID
                    Log.e("FIREBASE", "${document.id} => ${match}")
                    addTableRow(match)

                    endedMatches.add(match)
                    matchItems.add(MatchItem(match.id!!, "${match.home.name} vs ${match.away.name}"))
                }

                // Set list of items for history match spinner based on endedMatches items
                val matchNames = endedMatches.map { "${it.home.name} vs ${it.away.name}" }

                // Log error length of matchNames
                Log.e("FIREBASE", "Match Names Length: ${endedMatches.size}")

                val matchAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, matchItems)
                matchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                ui.historyMatchSpinner.adapter = matchAdapter
                ui.historyMatchSpinner.setSelection(0)
                ui.historyMatchSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                        val selectedMatch = parent.getItemAtPosition(position) as MatchItem

                        Log.d("TAG", "Selected Match ID: ${selectedMatch.id}")
                    }

                    override fun onNothingSelected(parent: AdapterView<*>) {
                        // Do nothing
                    }
                }
            }
            .addOnFailureListener { exception ->
                // Handle the error
                Log.e("FIREBASE", "Error getting documents: ", exception)
            }
    }

    private fun addTableRow(match: Match) {
        /*
        * Add table layout to the history activity
        * */
        val tableLayoutHistory = findViewById<TableLayout>(R.id.tableHistory)
        val tableRowHistory = TableRow(this)

        // Get score from calculateMatchScore function to show on scoreText by formatting (homeScore, awayScore)
        val scores = calculateMatchScore(match)
        val homeScore = scores[0]
        val awayScore = scores[1]
        val winner = scores[2]

        val showText = "${homeScore} vs ${awayScore}"
        val spannableString = SpannableString(showText)

        // Apply bold style to the winner
        if (winner == HOME) {
            spannableString.setSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0, homeScore.length, 0)
        } else if (winner == AWAY) {
            spannableString.setSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD), homeScore.length + 4, showText.length, 0)
        }

        val matchText = TextView(this).apply {
            text = "${match.home.name} vs ${match.away.name}"
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            setPadding(8, 8, 8, 8)
        }
        val dateText = TextView(this).apply {
            text = match.date
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            setPadding(8, 8, 8, 8)
        }
        val scoreText = TextView(this).apply {
            text = showText
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            setPadding(8, 8, 8, 8)
        }
        val statusText = TextView(this).apply {
            text = match.status
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
            setPadding(8, 8, 8, 8)
        }

        tableRowHistory.addView(matchText)
        tableRowHistory.addView(dateText)
        tableRowHistory.addView(scoreText)
        tableRowHistory.addView(statusText)


        // Set onClickListener for the TableRow a get the match ID
        tableRowHistory.setOnClickListener {
            val matchID = match.id

            // Find index of the match in the list
            val matchIndex = items.indexOfFirst { it.id == matchID }
            if (matchIndex == -1) {
                Log.e("FIREBASE", "Match not found in the list")
                return@setOnClickListener
            }

            Log.e("FIREBASE", "Match ID: $matchID")
            // Start the StatsComparisonActivity and pass the match ID
            val i = Intent(this, StatsComparisonActivity::class.java)
            i.putExtra(MATCH_INDEX, matchIndex)
            startActivity(i)
        }

        tableLayoutHistory.addView(tableRowHistory)

        /*
        * Add table layout to the summary activity
        * */
        val tableLayoutSummary = findViewById<TableLayout>(R.id.tableSummary)
        val tableRowSummary = TableRow(this)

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

    private inner class ViewPagerAdapter(
        fa: AppCompatActivity,
    private val fragments: List<Fragment>
    ) : FragmentStateAdapter(fa) {
        override fun getItemCount(): Int = fragments.size
        override fun createFragment(position: Int): Fragment = fragments[position]
        }
}