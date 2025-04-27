package au.edu.utas.kit305.tutorial05

import MyViewModel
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
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import au.edu.utas.kit305.tutorial05.databinding.ActivityHistoryBinding
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.toObject
import com.google.firebase.ktx.Firebase

val endedMatches = mutableListOf<Match>()
val matchOnTable = mutableListOf<Match>()
var match = Match()
var selectedSpinnerPosition = 0

data class MatchItem(val id: String, val name: String) {
    override fun toString(): String {
            return name
        }
}

class HistoryActivity : AppCompatActivity() {
    private lateinit var ui: ActivityHistoryBinding
    private val viewModel: MyViewModel by viewModels()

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

        ui.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                if (tab.position == 0) { // Assuming position 0 is HistoryFragment
                    ui.historyMatchSpinner.visibility = View.GONE
                    ui.iconFilterHistory.visibility = View.GONE
                } else {
                    ui.historyMatchSpinner.visibility = View.VISIBLE
                    ui.iconFilterHistory.visibility = View.VISIBLE
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {
                // Optional: Add any logic you need when a tab is unselected
            }

            override fun onTabReselected(tab: TabLayout.Tab) {
                // Optional: Add any logic you need when a tab is reselected
            }
        })

        ui.btnBack4.setOnClickListener {
            finish()
        }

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

                val matchAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, matchItems)
                matchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                ui.historyMatchSpinner.adapter = matchAdapter
                ui.historyMatchSpinner.setSelection(0)
                ui.historyMatchSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                        val selectedMatch = parent.getItemAtPosition(position) as MatchItem
                        Log.e("TAG", "Selected position: ${position}")
                        Log.d("TAG", "Selected Match ID: ${selectedMatch.id}")
                        selectedSpinnerPosition = position

                        // Find the match in the endedMatches list using the selected match ID and assign it to matchOnTable
                        val match = endedMatches.find { it.id == selectedMatch.id }
                        if (match != null) {
                            matchOnTable.clear()
                            matchOnTable.add(match)
                            Log.e("TAG", "Match found: ${match.home.name} vs ${match.away.name}")

                            // Update the UI with the selected match data
                            viewModel.updateData(match)
                        } else {
                            Log.d("TAG", "Match not found")
                        }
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


        ui.btnShare.setOnClickListener {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND

                // Loop through the matches and convert them to CSV using convertActionsToCSV
                val csvBuilder = StringBuilder()
                csvBuilder.append("Action,Action Team,Time,Player Name,Position Number,Action Quarter\n")

                // Loop through the list of matches and get the match based on selected spinner
                matchOnTable.forEach { match ->
                    match.home.actions.forEach { action ->
                        csvBuilder.append("${action.action},${action.actionTeam},${action.time},${action.playerName},${action.positionNumber},${action.actionQuarter}\n")
                    }
                    match.away.actions.forEach { action ->
                        csvBuilder.append("${action.action},${action.actionTeam},${action.time},${action.playerName},${action.positionNumber},${action.actionQuarter}\n")
                    }
                }

                val csvData = csvBuilder.toString()
                Log.d(FIREBASE_TAG, "CSV Data: $csvData")

                putExtra(Intent.EXTRA_TEXT, csvData)
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Share via..."))
        }
    }

    private fun addTableRow(match: Match) {
        /*
        * Add table layout to the history activity
        * */
        val tableLayoutHistory = findViewById<TableLayout>(R.id.tableHistory)
        if (tableLayoutHistory == null) {
            Log.e("ERROR", "TableLayout with id 'tableSummary' not found")
            return
        }

        val tableRowHistory = TableRow(this)

        // Get score from calculateMatchScore function to show on scoreText by formatting (homeScore, awayScore)
        val scores = calculateMatchScore(match)
        val homeScore = scores[0]
        val awayScore = scores[1]
        val winner = scores[2]

        val showTextScore = "${homeScore} vs ${awayScore}"
        val showTextTeamName = "${match.home.name} vs ${match.away.name}"
        val spannableStringScore = SpannableString(showTextScore)
        val spannableStringTeamName = SpannableString(showTextTeamName)

        // Apply bold style to the winner
        if (winner == HOME) {
            spannableStringScore.setSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0, homeScore.length, 0)
            spannableStringTeamName.setSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0, match.home.name.length, 0)
        } else if (winner == AWAY) {
            spannableStringScore.setSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD), homeScore.length + 4, showTextScore.length, 0)
            spannableStringTeamName.setSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD), match.home.name.length + 4, showTextTeamName.length, 0)
        }

        val matchText = TextView(this).apply {
            // Hightlight the winner with bolden text
            text = spannableStringTeamName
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
            text = spannableStringScore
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