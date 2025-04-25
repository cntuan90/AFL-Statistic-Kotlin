package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import au.edu.utas.kit305.tutorial05.databinding.ActivityStatsComparisonBinding
import au.edu.utas.kit305.tutorial05.databinding.ActivityListTeamPlayerBinding
import java.util.Locale

class StatsComparisonActivity : AppCompatActivity() {
    private lateinit var ui: ActivityStatsComparisonBinding
    private var selectedPositionHomeTeam = RecyclerView.NO_POSITION
    private var selectedPositionAwayTeam = RecyclerView.NO_POSITION
    private lateinit var matchObject: Match

    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityStatsComparisonBinding.inflate(layoutInflater)
        setContentView(ui.root)

        val quarterArray = resources.getStringArray(R.array.quarter_array)
        // Create an ArrayAdapter using the string array and a default spinner layout
        val quarterAdapter = ArrayAdapter(this, R.layout.spinner_item, quarterArray)
        // Specify the layout to use when the list of choices appears
        val quarterSpinner: Spinner = findViewById(R.id.quarterSpinner)
        // Apply the adapter to the spinner
        quarterSpinner.adapter = quarterAdapter


        // Set an OnItemSelectedListener on the spinner
        quarterSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                    val filter = parent.getItemAtPosition(position).toString()
                    Log.d("TAG", "Selected Quarter: $filter")

                    // Check if Quarter View Switch is checked
                    if (ui.switchView.isChecked) {
                        calculateQuarterScoresAndRenderStats(ui.switchTeam.isChecked, filter)
                    } else {
                        calculateActionsAndRenderStats(ui.switchTeam.isChecked, filter)
                    }
                 }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Do nothing
            }
        }



        // get the match object using id from intent
        val matchID = intent.getIntExtra(MATCH_INDEX, -1)
        matchObject = items[matchID]

        // Update home team and away team names
        ui.txtHomeTeamName.text = items[matchID].home.name
        ui.txtAwayTeamName.text = items[matchID].away.name

        // Set LayoutManager for RecyclerView
        ui.myHomePlayerActionPage.layoutManager = LinearLayoutManager(this)
        ui.myAwayPlayerActionPage.layoutManager = LinearLayoutManager(this)

        // Create instances of both adapters
        val homeTeamAdapter = HomeTeamAdapter(matchID, items[matchID].home.players, awayTeamAdapter = null)
        val awayTeamAdapter = AwayTeamAdapter(matchID, items[matchID].away.players, homeTeamAdapter = homeTeamAdapter)

        // Update the reference of the away team adapter in the home team adapter
        homeTeamAdapter.awayTeamAdapter = awayTeamAdapter

        // Set the adapters to the respective RecyclerViews
        ui.myHomePlayerActionPage.adapter = homeTeamAdapter
        ui.myAwayPlayerActionPage.adapter = awayTeamAdapter

        // Handle switch between whole team and player
        ui.switchTeam.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                ui.switchTeam.trackTintList = ContextCompat.getColorStateList(this, R.color.colorTrackOn)

                // Check if Quarter View Switch is checked
                if (ui.switchView.isChecked) {
                    calculateQuarterScoresAndRenderStats(true)
                } else {
                    calculateActionsAndRenderStats(true)
                }
            } else {
                ui.switchTeam.trackTintList = ContextCompat.getColorStateList(this, R.color.colorTrackOff)

                // Check if Quarter View Switch is checked
                if (ui.switchView.isChecked) {
                    calculateQuarterScoresAndRenderStats(false)
                } else {
                    calculateActionsAndRenderStats(false)
                }
            }
        }

        // Handle switch view between quarter and actions
        ui.switchView.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                ui.switchView.trackTintList = ContextCompat.getColorStateList(this, R.color.colorTrackOn)
                calculateQuarterScoresAndRenderStats(ui.switchTeam.isChecked)
            } else {
                ui.switchView.trackTintList = ContextCompat.getColorStateList(this, R.color.colorTrackOff)
                calculateActionsAndRenderStats(ui.switchTeam.isChecked)
            }
        }
    }

    private  fun resetStats(isQuarterView: Boolean = false) {
        if (isQuarterView) {
            ui.txtDisposals.text = "Q1"
            ui.txtMarks.text = "Q2"
            ui.txtTackles.text = "Q3"
            ui.txtScore.text = "Final"

            ui.txtHomeDisposals.text = "0 . 0 (0)"
            ui.txtHomeMarks.text = "0 . 0 (0)"
            ui.txtHomeTackles.text = "0 . 0 (0)"
            ui.txtHomeScore.text = "0 . 0 (0)"

            ui.txtAwayDisposals.text = "0 . 0 (0)"
            ui.txtAwayMarks.text = "0 . 0 (0)"
            ui.txtAwayTackles.text = "0 . 0 (0)"
            ui.txtAwayScore.text = "0 . 0 (0)"
        } else {
            ui.txtDisposals.text = "Disposals"
            ui.txtMarks.text = "Marks"
            ui.txtTackles.text = "Tackles"
            ui.txtScore.text = "Score"

            ui.txtHomeDisposals.text = "0"
            ui.txtHomeMarks.text = "0"
            ui.txtHomeTackles.text = "0"
            ui.txtHomeScore.text = "0 . 0 (0)"

            ui.txtAwayDisposals.text = "0"
            ui.txtAwayMarks.text = "0"
            ui.txtAwayTackles.text = "0"
            ui.txtAwayScore.text = "0 . 0 (0)"
        }

        ui.txtHomeDisposals.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtAwayDisposals.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtHomeMarks.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtAwayMarks.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtHomeTackles.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtAwayTackles.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtHomeScore.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtAwayScore.setTextColor(ContextCompat.getColor(this, R.color.black))

        ui.txtHomeScore.setTypeface(ui.txtHomeScore.typeface, android.graphics.Typeface.NORMAL)
        ui.txtAwayScore.setTypeface(ui.txtAwayScore.typeface, android.graphics.Typeface.NORMAL)
    }

    private fun calculateQuarterScoresAndRenderStats(isWholeTeam: Boolean = false, filter: String = "") {
        resetStats(true)

        // Check if is whole team selected or not
        var homePlayerActions = matchObject.home.actions
        var awayPlayerActions = matchObject.away.actions

        // Filter actions based on the selected quarter
        if (filter.isNotEmpty()) {
            homePlayerActions = handleFilter(homePlayerActions, filter)
            awayPlayerActions = handleFilter(awayPlayerActions, filter)
        }

        if (!isWholeTeam) {
            if (selectedPositionHomeTeam == RecyclerView.NO_POSITION || selectedPositionAwayTeam == RecyclerView.NO_POSITION) {
                Log.e("StatsComparisonActivity", "Invalid player positions: Home - $selectedPositionHomeTeam, Away - $selectedPositionAwayTeam")
                return
            }

            val homePlayer = matchObject.home.players[selectedPositionHomeTeam]
            val awayPlayer = matchObject.away.players[selectedPositionAwayTeam]

            Log.d("StatsComparisonActivity", "Home Player: ${homePlayer.playerName}, Away Player: ${awayPlayer.playerName}")

            homePlayerActions =
                matchObject.home.actions.filter { it.positionNumber == homePlayer.positionNumber }.toMutableList()
            awayPlayerActions =
                matchObject.away.actions.filter { it.positionNumber == awayPlayer.positionNumber }.toMutableList()
        }

        // Calculate the scores for each quarter and render on UI
        val homeScoreQ1Goals = homePlayerActions.count { it.action == "goal" && it.actionQuarter == 1 }
        val homeScoreQ1Behinds = homePlayerActions.count { it.action == "behind" && it.actionQuarter == 1 }
        val homeScoreQ1Total = homeScoreQ1Goals * 6 + homeScoreQ1Behinds
        val awayScoreQ1Goals = awayPlayerActions.count { it.action == "goal" && it.actionQuarter == 1 }
        val awayScoreQ1Behinds = awayPlayerActions.count { it.action == "behind" && it.actionQuarter == 1 }
        val awayScoreQ1Total = awayScoreQ1Goals * 6 + awayScoreQ1Behinds
        ui.txtHomeDisposals.text = String.format("%d . %d (%d)", homeScoreQ1Goals, homeScoreQ1Behinds, homeScoreQ1Total)
        ui.txtAwayDisposals.text = String.format("%d . %d (%d)", awayScoreQ1Goals, awayScoreQ1Behinds, awayScoreQ1Total)

        val homeScoreQ2Goals = homePlayerActions.count { it.action == "goal" && it.actionQuarter == 2 } + homeScoreQ1Goals
        val homeScoreQ2Behinds = homePlayerActions.count { it.action == "behind" && it.actionQuarter == 2 } + homeScoreQ1Behinds
        val homeScoreQ2Total = homeScoreQ2Goals * 6 + homeScoreQ2Behinds
        val awayScoreQ2Goals = awayPlayerActions.count { it.action == "goal" && it.actionQuarter == 2 } + awayScoreQ1Goals
        val awayScoreQ2Behinds = awayPlayerActions.count { it.action == "behind" && it.actionQuarter == 2 } + awayScoreQ1Behinds
        val awayScoreQ2Total = awayScoreQ2Goals * 6 + awayScoreQ2Behinds
        ui.txtHomeMarks.text = String.format("%d . %d (%d)", homeScoreQ2Goals, homeScoreQ2Behinds, homeScoreQ2Total)
        ui.txtAwayMarks.text = String.format("%d . %d (%d)", awayScoreQ2Goals, awayScoreQ2Behinds, awayScoreQ2Total)

        val homeScoreQ3Goals = homePlayerActions.count { it.action == "goal" && it.actionQuarter == 3 } + homeScoreQ2Goals
        val homeScoreQ3Behinds = homePlayerActions.count { it.action == "behind" && it.actionQuarter == 3 } + homeScoreQ2Behinds
        val homeScoreQ3Total = homeScoreQ3Goals * 6 + homeScoreQ3Behinds
        val awayScoreQ3Goals = awayPlayerActions.count { it.action == "goal" && it.actionQuarter == 3 } + awayScoreQ2Goals
        val awayScoreQ3Behinds = awayPlayerActions.count { it.action == "behind" && it.actionQuarter == 3 } + awayScoreQ2Behinds
        val awayScoreQ3Total = awayScoreQ3Goals * 6 + awayScoreQ3Behinds
        ui.txtHomeTackles.text = String.format("%d . %d (%d)", homeScoreQ3Goals, homeScoreQ3Behinds, homeScoreQ3Total)
        ui.txtAwayTackles.text = String.format("%d . %d (%d)", awayScoreQ3Goals, awayScoreQ3Behinds, awayScoreQ3Total)

        val homeScoreFinalGoals = homePlayerActions.count { it.action == "goal" && it.actionQuarter == 4} + homeScoreQ3Goals
        val homeScoreFinalBehinds = homePlayerActions.count { it.action == "behind" && it.actionQuarter == 4} + homeScoreQ3Behinds
        val homeScoreFinalTotal = homeScoreFinalGoals * 6 + homeScoreFinalBehinds
        val awayScoreFinalGoals = awayPlayerActions.count { it.action == "goal" && it.actionQuarter == 4} + awayScoreQ3Goals
        val awayScoreFinalBehinds = awayPlayerActions.count { it.action == "behind" && it.actionQuarter == 4} + awayScoreQ3Behinds
        val awayScoreFinalTotal = awayScoreFinalGoals * 6 + awayScoreFinalBehinds
        ui.txtHomeScore.text = String.format("%d . %d (%d)", homeScoreFinalGoals, homeScoreFinalBehinds, homeScoreFinalTotal)
        ui.txtAwayScore.text = String.format("%d . %d (%d)", awayScoreFinalGoals, awayScoreFinalBehinds, awayScoreFinalTotal)

        // Highlight the stats with the higher number
        if (homeScoreQ1Total > awayScoreQ1Total) {
            ui.txtHomeDisposals.setTextColor(ContextCompat.getColor(this, R.color.green))
            ui.txtAwayDisposals.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
        } else if (homeScoreQ1Total < awayScoreQ1Total) {
            ui.txtHomeDisposals.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
            ui.txtAwayDisposals.setTextColor(ContextCompat.getColor(this, R.color.green))
        } else {
            ui.txtHomeDisposals.setTextColor(ContextCompat.getColor(this, R.color.black))
            ui.txtAwayDisposals.setTextColor(ContextCompat.getColor(this, R.color.black))
        }

        if (homeScoreQ2Total > awayScoreQ2Total) {
            ui.txtHomeMarks.setTextColor(ContextCompat.getColor(this, R.color.green))
            ui.txtAwayMarks.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
        } else if (homeScoreQ2Total < awayScoreQ2Total) {
            ui.txtHomeMarks.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
            ui.txtAwayMarks.setTextColor(ContextCompat.getColor(this, R.color.green))
        } else {
            ui.txtHomeMarks.setTextColor(ContextCompat.getColor(this, R.color.black))
            ui.txtAwayMarks.setTextColor(ContextCompat.getColor(this, R.color.black))
        }

        if (homeScoreQ3Total > awayScoreQ3Total) {
            ui.txtHomeTackles.setTextColor(ContextCompat.getColor(this, R.color.green))
            ui.txtAwayTackles.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
        } else if (homeScoreQ3Total < awayScoreQ3Total) {
            ui.txtHomeTackles.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
            ui.txtAwayTackles.setTextColor(ContextCompat.getColor(this, R.color.green))
        } else {
            ui.txtHomeTackles.setTextColor(ContextCompat.getColor(this, R.color.black))
            ui.txtAwayTackles.setTextColor(ContextCompat.getColor(this, R.color.black))
        }

        if (homeScoreFinalTotal > awayScoreFinalTotal) {
            ui.txtHomeScore.setTextColor(ContextCompat.getColor(this, R.color.green))
            ui.txtAwayScore.setTextColor(ContextCompat.getColor(this, R.color.custom_red))

            // Make the higher score bold
            ui.txtHomeScore.setTypeface(ui.txtHomeScore.typeface, android.graphics.Typeface.BOLD)
            ui.txtAwayScore.setTypeface(ui.txtAwayScore.typeface, android.graphics.Typeface.NORMAL)
        } else if (homeScoreFinalTotal < awayScoreFinalTotal) {
            ui.txtHomeScore.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
            ui.txtAwayScore.setTextColor(ContextCompat.getColor(this, R.color.green))

            // Make the higher score bold
            ui.txtAwayScore.setTypeface(ui.txtAwayScore.typeface, android.graphics.Typeface.BOLD)
            ui.txtHomeScore.setTypeface(ui.txtHomeScore.typeface, android.graphics.Typeface.NORMAL)
        } else {
            ui.txtHomeScore.setTextColor(ContextCompat.getColor(this, R.color.black))
            ui.txtAwayScore.setTextColor(ContextCompat.getColor(this, R.color.black))

            ui.txtHomeScore.setTypeface(ui.txtHomeScore.typeface, android.graphics.Typeface.NORMAL)
            ui.txtAwayScore.setTypeface(ui.txtAwayScore.typeface, android.graphics.Typeface.NORMAL)
        }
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

    @SuppressLint("SetTextI18n", "DefaultLocale")
    private fun calculateActionsAndRenderStats(isWholeTeam: Boolean = false, filter: String = "") {
        resetStats()

        // Check if is whole team selected or not
        var homePlayerActions = matchObject.home.actions
        var awayPlayerActions = matchObject.away.actions

        // Filter actions based on the selected quarter
        if (filter.isNotEmpty()) {
            homePlayerActions = handleFilter(homePlayerActions, filter)
            awayPlayerActions = handleFilter(awayPlayerActions, filter)
        }

        if (!isWholeTeam) {
            if (selectedPositionHomeTeam == RecyclerView.NO_POSITION || selectedPositionAwayTeam == RecyclerView.NO_POSITION) {
                Log.e("StatsComparisonActivity", "Invalid player positions: Home - $selectedPositionHomeTeam, Away - $selectedPositionAwayTeam")
                return
            }

            val homePlayer = matchObject.home.players[selectedPositionHomeTeam]
            val awayPlayer = matchObject.away.players[selectedPositionAwayTeam]

            Log.d("StatsComparisonActivity", "Home Player: ${homePlayer.playerName}, Away Player: ${awayPlayer.playerName}")

            homePlayerActions =
                matchObject.home.actions.filter { it.positionNumber == homePlayer.positionNumber }.toMutableList()
            awayPlayerActions =
                matchObject.away.actions.filter { it.positionNumber == awayPlayer.positionNumber }.toMutableList()
        }

        val homePlayerDisposals = homePlayerActions.count { it.action == "kick" } + homePlayerActions.count { it.action == "hand" }
        val awayPlayerDisposals = awayPlayerActions.count { it.action == "kick" } + awayPlayerActions.count { it.action == "hand" }

        val homePlayerMarks = homePlayerActions.count { it.action == "mark" }
        val awayPlayerMarks = awayPlayerActions.count { it.action == "mark" }

        val homePlayerTackles = homePlayerActions.count { it.action == "tackle" }
        val awayPlayerTackles = awayPlayerActions.count { it.action == "tackle" }

        val homePlayerGoals = homePlayerActions.count { it.action == "goal" }
        val awayPlayerGoals = awayPlayerActions.count { it.action == "goal" }

        val homePlayerBehinds = homePlayerActions.count { it.action == "behind" }
        val awayPlayerBehinds = awayPlayerActions.count { it.action == "behind" }

        ui.txtHomeDisposals.text = homePlayerDisposals.toString()
        ui.txtHomeMarks.text = homePlayerMarks.toString()
        ui.txtHomeTackles.text = homePlayerTackles.toString()
        ui.txtHomeScore.text = String.format("%d . %d (%d)", homePlayerGoals, homePlayerBehinds, (homePlayerGoals * 6 + homePlayerBehinds))

        ui.txtAwayDisposals.text = awayPlayerDisposals.toString()
        ui.txtAwayMarks.text = awayPlayerMarks.toString()
        ui.txtAwayTackles.text = awayPlayerTackles.toString()
        ui.txtAwayScore.text = String.format("%d . %d (%d)", awayPlayerGoals, awayPlayerBehinds, (awayPlayerGoals * 6 + awayPlayerBehinds))

        // Highlight the players with the higher number
        if (homePlayerDisposals > awayPlayerDisposals) {
            ui.txtHomeDisposals.setTextColor(ContextCompat.getColor(this, R.color.green))
            ui.txtAwayDisposals.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
        } else if (homePlayerDisposals < awayPlayerDisposals) {
            ui.txtHomeDisposals.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
            ui.txtAwayDisposals.setTextColor(ContextCompat.getColor(this, R.color.green))
        } else  {
            ui.txtHomeDisposals.setTextColor(ContextCompat.getColor(this, R.color.black))
            ui.txtAwayDisposals.setTextColor(ContextCompat.getColor(this, R.color.black))
        }

        if (homePlayerMarks > awayPlayerMarks) {
            ui.txtHomeMarks.setTextColor(ContextCompat.getColor(this, R.color.green))
            ui.txtAwayMarks.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
        } else if (homePlayerMarks < awayPlayerMarks) {
            ui.txtHomeMarks.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
            ui.txtAwayMarks.setTextColor(ContextCompat.getColor(this, R.color.green))
        } else {
            ui.txtHomeMarks.setTextColor(ContextCompat.getColor(this, R.color.black))
            ui.txtAwayMarks.setTextColor(ContextCompat.getColor(this, R.color.black))
        }

        if (homePlayerTackles > awayPlayerTackles) {
            ui.txtHomeTackles.setTextColor(ContextCompat.getColor(this, R.color.green))
            ui.txtAwayTackles.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
        } else if (homePlayerTackles < awayPlayerTackles) {
            ui.txtHomeTackles.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
            ui.txtAwayTackles.setTextColor(ContextCompat.getColor(this, R.color.green))
        } else {
            ui.txtHomeTackles.setTextColor(ContextCompat.getColor(this, R.color.black))
            ui.txtAwayTackles.setTextColor(ContextCompat.getColor(this, R.color.black))
        }

        if ((homePlayerGoals * 6 + homePlayerBehinds) > (awayPlayerGoals * 6 + awayPlayerBehinds)) {
            ui.txtHomeScore.setTextColor(ContextCompat.getColor(this, R.color.green))
            ui.txtAwayScore.setTextColor(ContextCompat.getColor(this, R.color.custom_red))

            // Make the higher score bold
            ui.txtHomeScore.setTypeface(ui.txtHomeScore.typeface, android.graphics.Typeface.BOLD)
            ui.txtAwayScore.setTypeface(ui.txtAwayScore.typeface, android.graphics.Typeface.NORMAL)
        } else if ((homePlayerGoals * 6 + homePlayerBehinds) < (awayPlayerGoals * 6 + awayPlayerBehinds)) {
            ui.txtHomeScore.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
            ui.txtAwayScore.setTextColor(ContextCompat.getColor(this, R.color.green))

            // Make the higher score bold
            ui.txtAwayScore.setTypeface(ui.txtAwayScore.typeface, android.graphics.Typeface.BOLD)
            ui.txtHomeScore.setTypeface(ui.txtHomeScore.typeface, android.graphics.Typeface.NORMAL)
        } else {
            ui.txtHomeScore.setTextColor(ContextCompat.getColor(this, R.color.black))
            ui.txtAwayScore.setTextColor(ContextCompat.getColor(this, R.color.black))

            ui.txtHomeScore.setTypeface(ui.txtHomeScore.typeface, android.graphics.Typeface.NORMAL)
            ui.txtAwayScore.setTypeface(ui.txtAwayScore.typeface, android.graphics.Typeface.NORMAL)
        }
    }

    // Create Home Team Holder to hold the home team players
    inner class HomeTeamHolder(var ui: ActivityListTeamPlayerBinding) : RecyclerView.ViewHolder(ui.root)

    inner class HomeTeamAdapter(
        private val matchID: Int,
        private val players: MutableList<Player>,
        var awayTeamAdapter: AwayTeamAdapter?
    ) : RecyclerView.Adapter<HomeTeamHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeTeamHolder {
            val ui = ActivityListTeamPlayerBinding.inflate(layoutInflater, parent, false) // Inflate a new row from the my_list_item.xml
            return HomeTeamHolder(ui) // Wrap it in a ViewHolder
        }

        override fun getItemCount(): Int {
            return players.size
        }

        override fun onBindViewHolder(holder: HomeTeamHolder, @SuppressLint("RecyclerView") position: Int) {
            val player = players[position] // Get the data at the requested position
            holder.ui.txtPlayerName.text = player.playerName
            // Format the position number according to locale settings
            holder.ui.txtPositionNumber.text = String.format(Locale.getDefault(), "%d", player.positionNumber)

            // Disable and make the delete button invisible
            val button: Button = holder.ui.btnDeletePlayer
            button.isEnabled = false
            button.visibility = Button.GONE
            // Set the background color based on the selected position
            if (position == selectedPositionHomeTeam) {
                holder.ui.root.setBackgroundColor(ContextCompat.getColor(holder.ui.root.context, R.color.green))
            } else {
                holder.ui.root.setBackgroundColor(ContextCompat.getColor(holder.ui.root.context, R.color.bg_color))
            }

            // Click row to select player and paint the row selected
            holder.ui.root.setOnClickListener {
                // Set switch to false
                ui.switchTeam.isChecked = false

                // Update the selected position
                val previousPosition = selectedPositionHomeTeam
                selectedPositionHomeTeam = position

                // Notify the adapter to refresh the UI
                notifyItemChanged(previousPosition)
                notifyItemChanged(position)

                Log.e("TAG", "selectedPositionHomeTeam: $selectedPositionHomeTeam")

                // Check if Quarter View Switch is checked
                if (ui.switchView.isChecked) {
                    calculateQuarterScoresAndRenderStats(ui.switchTeam.isChecked)
                } else {
                    calculateActionsAndRenderStats(ui.switchTeam.isChecked)
                }
            }
        }

    }

    // Create Away Team Holder to hold the away team players
    inner class AwayTeamHolder(var ui: ActivityListTeamPlayerBinding) : RecyclerView.ViewHolder(ui.root)

    inner class AwayTeamAdapter(
        private val matchID: Int,
        private val players: MutableList<Player>,
        private val homeTeamAdapter: HomeTeamAdapter
    ) : RecyclerView.Adapter<AwayTeamHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AwayTeamHolder {
            val ui = ActivityListTeamPlayerBinding.inflate(layoutInflater, parent, false) // Inflate a new row from the my_list_item.xml
            return AwayTeamHolder(ui) // Wrap it in a ViewHolder
        }

        override fun getItemCount(): Int {
            return players.size
        }

        override fun onBindViewHolder(holder: AwayTeamHolder, @SuppressLint("RecyclerView") position: Int) {
            val player = players[position] // Get the data at the requested position
            holder.ui.txtPlayerName.text = player.playerName
            // Format the position number according to locale settings
            holder.ui.txtPositionNumber.text = String.format(Locale.getDefault(), "%d", player.positionNumber)

            // Disable and make the delete button invisible
            val button: Button = holder.ui.btnDeletePlayer
            button.isEnabled = false
            button.visibility = Button.GONE

            // Set the background color based on the selected position
            if (position == selectedPositionAwayTeam) {
                holder.ui.root.setBackgroundColor(ContextCompat.getColor(holder.ui.root.context, R.color.green))
            } else {
                holder.ui.root.setBackgroundColor(ContextCompat.getColor(holder.ui.root.context, R.color.bg_color))
            }

            // Click row to select player and paint the row selected
            holder.ui.root.setOnClickListener {
                // Set switch to false
                ui.switchTeam.isChecked = false

                // Update the selected position
                val previousPosition = selectedPositionAwayTeam
                selectedPositionAwayTeam = position

                // Notify the adapter to refresh the UI
                notifyItemChanged(previousPosition)
                notifyItemChanged(position)

                Log.e("TAG", "selectedPositionAwayTeam: $selectedPositionAwayTeam")

                if (ui.switchView.isChecked) {
                    calculateQuarterScoresAndRenderStats(ui.switchTeam.isChecked)
                } else {
                    calculateActionsAndRenderStats(ui.switchTeam.isChecked)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()

        ui.myHomePlayerActionPage.adapter?.notifyDataSetChanged() // Without a more complicated set-up, we can't be more specific than "dataset changed"
        ui.myAwayPlayerActionPage.adapter?.notifyDataSetChanged() // Without a more complicated set-up, we can't be more specific than "dataset changed"
    }

}
