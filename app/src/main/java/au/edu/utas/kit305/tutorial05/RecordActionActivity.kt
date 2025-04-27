package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import au.edu.utas.kit305.tutorial05.databinding.ActivityRecordActionBinding
import au.edu.utas.kit305.tutorial05.databinding.ActivityListTeamPlayerBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.util.Locale

class RecordActionActivity : AppCompatActivity() {
    private lateinit var ui: ActivityRecordActionBinding
    private var selectedPositionHomeTeam = RecyclerView.NO_POSITION
    private var selectedPositionAwayTeam = RecyclerView.NO_POSITION
    private var selectedTeam: String? = null
    private lateinit var textViewTime: TextView
    private val handler = Handler()
    private var status: String? = null
    private var currentQuarter = 1
    private var startTime = 0L
    private var lastAction: Action? = null
    private var matchStarted = false
    private lateinit var runnable: Runnable
    private lateinit var matchObject: Match

    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityRecordActionBinding.inflate(layoutInflater)
        setContentView(ui.root)

        textViewTime = findViewById(R.id.textViewTime)

        runnable = object : Runnable {
            override fun run() {
                updateTime()
                handler.postDelayed(this, 1000) // Update every second
            }
        }

        ui.btnBack5.setOnClickListener {
            finish()
        }

        ui.btnStartEndQuarter.setOnClickListener {
            if (matchStarted) {
                endQuarter()
            } else {
                startMatch()
            }
        }

        ui.btnEndMatch.setOnClickListener {
            endMatch()
        }

        // get the match object using id from intent
        val matchID = intent.getIntExtra(MATCH_INDEX, -1)
        matchObject = items[matchID]
        loadMatchData()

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

        ui.btnAssist.setOnClickListener {
            // Check if selectedPositionHomeTeam or selectedPositionAwayTeam is not RecyclerView.NO_POSITION
            if (selectedPositionHomeTeam != RecyclerView.NO_POSITION || selectedPositionAwayTeam != RecyclerView.NO_POSITION) {
                // Update the Firestore document
                val db = Firebase.firestore
                val matchesCollection = db.collection("matches")
                if (selectedTeam == HOME) {
                    // Check if the field injuryStatus is exists
                    if (matchObject.home.players[selectedPositionHomeTeam].injuryStatus) {
                        ToastUtils.showCustomToast(this,"Injury status already exists for ${matchObject.home.players[selectedPositionHomeTeam].playerName}", true)
                        return@setOnClickListener
                    } else {
                        val newPlayer = Player()
                        newPlayer.playerName = matchObject.home.players[selectedPositionHomeTeam].playerName
                        newPlayer.positionNumber = matchObject.home.players[selectedPositionHomeTeam].positionNumber
                        newPlayer.image = matchObject.home.players[selectedPositionHomeTeam].image
                        newPlayer.injuryStatus = true

                        // Update the player object with new values
                        matchObject.home.players[selectedPositionHomeTeam] = newPlayer
                    }

                    matchesCollection.document(matchObject.id!!)
                        .update("home.players", matchObject.home.players)
                        .addOnSuccessListener {
                            ToastUtils.showCustomToast(this,"Injury status updated successfully for ${matchObject.home.players[selectedPositionHomeTeam].playerName}", false)
                        }
                } else if (selectedTeam == AWAY) {
                    // Check if the field injuryStatus is exists
                    if (matchObject.away.players[selectedPositionAwayTeam].injuryStatus) {
                        ToastUtils.showCustomToast(this,"Injury status already exists for ${matchObject.away.players[selectedPositionAwayTeam].playerName}", true)
                        return@setOnClickListener
                    } else {
                        val newPlayer = Player()
                        newPlayer.playerName = matchObject.away.players[selectedPositionAwayTeam].playerName
                        newPlayer.positionNumber = matchObject.away.players[selectedPositionAwayTeam].positionNumber
                        newPlayer.image = matchObject.away.players[selectedPositionAwayTeam].image
                        newPlayer.injuryStatus = true

                        // Update the player object with new values
                        matchObject.away.players[selectedPositionAwayTeam] = newPlayer
                    }

                    matchesCollection.document(matchObject.id!!)
                        .update("away.players", matchObject.away.players)
                        .addOnSuccessListener {
                            ToastUtils.showCustomToast(this,"Injury status updated successfully for ${matchObject.away.players[selectedPositionAwayTeam].playerName}", false)
                        }
                }
            } else {
                ToastUtils.showCustomToast(this,"Please select a player to record the action", true)
            }
        }

        // Set view stats button click listener
        ui.btnViewStats.setOnClickListener {
            val i = Intent(this, StatsComparisonActivity::class.java)
            i.putExtra(MATCH_INDEX, matchID)
            startActivity(i)
        }

        ui.btnKick.setOnClickListener {
            recordAction("kick", matchID)
        }

        ui.btnHand.setOnClickListener {
            recordAction("hand", matchID)
        }

        ui.btnMark.setOnClickListener {
            recordAction("mark", matchID)
        }

        ui.btnTackle.setOnClickListener {
            recordAction("tackle", matchID)
        }

        // Handle goal and behind actions
        ui.btnGoal.setOnClickListener {
            val player = if (selectedTeam == HOME && selectedPositionHomeTeam != RecyclerView.NO_POSITION) {
                matchObject.home.players[selectedPositionHomeTeam]
            } else if (selectedTeam == AWAY && selectedPositionAwayTeam != RecyclerView.NO_POSITION) {
                matchObject.away.players[selectedPositionAwayTeam]
            } else {
                null
            }

            // Check if the last action was a kick and the player is the same
            if (player != null && lastAction != null && lastAction?.action == "kick" && lastAction?.positionNumber == player.positionNumber && lastAction?.actionTeam == selectedTeam) {
                recordAction("goal", matchID)
            } else {
                ToastUtils.showCustomToast(this,"Goal can only be recorded after a Kick with a same player in a same team!", true)
            }

            // Update the score after recording the goal
            calculateScore()
        }
        ui.btnBehind.setOnClickListener {
            val player = if (selectedTeam == HOME && selectedPositionHomeTeam != RecyclerView.NO_POSITION) {
                matchObject.home.players[selectedPositionHomeTeam]
            } else if (selectedTeam == AWAY && selectedPositionAwayTeam != RecyclerView.NO_POSITION) {
                matchObject.away.players[selectedPositionAwayTeam]
            } else {
                null
            }

            if (player != null && lastAction != null && (lastAction?.action == "kick" || lastAction?.action == "hand") && lastAction?.positionNumber == player?.positionNumber && lastAction?.actionTeam == selectedTeam) {
                recordAction("behind", matchID)
            } else {
                ToastUtils.showCustomToast(this,"Behind can only be recorded after a Kick or a Handball with a same player in a same team!", true)
            }

            // Update the score after recording the behind
            calculateScore()
        }
    }

    // Load match data from Firestore
    private fun loadMatchData() {
        // Update UI elements with matchObject data
        currentQuarter = matchObject.currentQuarter
        startTime = matchObject.startTime
        lastAction = matchObject.lastAction
        matchStarted = matchObject.matchStarted
//        selectedTeam = matchObject.selectedTeam
        status = matchObject.status

        Log.e("TAG", "Match started at: $matchStarted")
        Log.e("TAG", "Quarter: $currentQuarter")
        Log.e("TAG", "Start time: $startTime")
        Log.e("TAG", "status: $status")

        // Update UI with loaded data
        if (status == "New") {
            textViewTime.text = "00:00:00"
        }

        if (matchStarted) {
            updateTime()
            handler.post(runnable)
            ui.btnStartEndQuarter.text = "END QUARTER"
        } else {
            ui.btnStartEndQuarter.text = "START QUARTER"
        }

        if (currentQuarter > 3) {
            ui.textQuarter.text = "Final"
        } else {
            ui.textQuarter.text = "Q$currentQuarter"
        }

        calculateScore()
    }

    @SuppressLint("SetTextI18n")
    private fun calculateScore() {
        // Filter the matchObject actions base on the quarter
        val homeActions = matchObject.home.actions.filter { it.actionQuarter == currentQuarter }
        val awayActions = matchObject.away.actions.filter { it.actionQuarter == currentQuarter }

        // Calculate the score based on the actions recorded
        val homeGoals = homeActions.count { it.action == "goal" }
        val homeBehinds = homeActions.count { it.action == "behind" }
        val awayGoals = awayActions.count { it.action == "goal" }
        val awayBehinds = awayActions.count { it.action == "behind" }

        // Render the total score based on format "goal . behind . (total)"
        ui.txtHomeTeamScore.text = "${homeGoals} . ${homeBehinds} (${homeGoals * 6 + homeBehinds})"
        ui.txtAwayTeamScore.text = "${awayGoals} . ${awayBehinds} (${awayGoals * 6 + awayBehinds})"

        // Highlight the winning team
        if (homeGoals * 6 + homeBehinds > awayGoals * 6 + awayBehinds) {
            ui.txtHomeTeamScore.setTextColor(ContextCompat.getColor(this, R.color.green))
            ui.txtAwayTeamScore.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
        } else if (homeGoals * 6 + homeBehinds < awayGoals * 6 + awayBehinds) {
            ui.txtHomeTeamScore.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
            ui.txtAwayTeamScore.setTextColor(ContextCompat.getColor(this, R.color.green))
        } else {
            ui.txtHomeTeamScore.setTextColor(ContextCompat.getColor(this, R.color.black))
            ui.txtAwayTeamScore.setTextColor(ContextCompat.getColor(this, R.color.black))
        }

        // Update accumulated score and winner
        val calculatedData = calculateMatchScore(matchObject)
        matchObject.homeScore = calculatedData[0]
        matchObject.awayScore = calculatedData[1]
        matchObject.winner = calculatedData[2]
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

    // Record the action for the selected player
    private fun recordAction(actionType: String, matchID: Int) {
        // Check if the match has started
        if (!matchStarted) {
            ToastUtils.showCustomToast(this,"Please start the match before recording actions", true)
            return
        }

        // Check if a player is selected from either team
        if (selectedPositionHomeTeam == RecyclerView.NO_POSITION && selectedPositionAwayTeam == RecyclerView.NO_POSITION) {
            ToastUtils.showCustomToast(this,"Please select a player to record the action", true)
            return
        }

        val elapsedTime = System.currentTimeMillis() - startTime
        val seconds = (elapsedTime / 1000) % 60
        val minutes = (elapsedTime / (1000 * 60)) % 60
        val timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

        val selectedPlayer = if (selectedTeam == HOME) {
            items[matchID].home.players[selectedPositionHomeTeam]
        } else {
            items[matchID].away.players[selectedPositionAwayTeam]
        }

        // Check if the player is injured or not
        if (selectedPlayer.injuryStatus) {
            ToastUtils.showCustomToast(this,"${selectedPlayer.playerName} is injured, action cannot be recorded", true)
            return
        }

        val action = Action(
            action = actionType,
            actionTeam = selectedTeam!!,
            actionQuarter = currentQuarter,
            time = timeString,
            playerName = selectedPlayer.playerName,
            positionNumber = selectedPlayer.positionNumber
        )

        // Add the action to the player's actions list
        if (selectedTeam == HOME) {
            items[matchID].home.actions.add(action)
        } else {
            items[matchID].away.actions.add(action)
        }

        // Update the Firestore document
        val db = Firebase.firestore
        val matchesCollection = db.collection("matches")

        matchesCollection.document(matchObject.id!!)
            .update(if (selectedTeam == HOME) "home.actions" else "away.actions", if (selectedTeam == HOME) matchObject.home.actions else matchObject.away.actions)

            .addOnSuccessListener {
                Log.d("RecordActionActivity", "Action recorded: $action")
                val playerInfo = "${selectedPlayer.playerName} (${selectedPlayer.positionNumber})"
                when (actionType) {
                    "kick" -> ToastUtils.showCustomToast(this, "Kick action for $playerInfo recorded successfully!")
                    "hand" -> ToastUtils.showCustomToast(this, "Handball action for $playerInfo recorded successfully!")
                    "mark" -> ToastUtils.showCustomToast(this, "Mark action for $playerInfo recorded successfully!")
                    "tackle" -> ToastUtils.showCustomToast(this, "Tackle action for $playerInfo recorded successfully!")
                    "goal" -> ToastUtils.showCustomToast(this, "Goal for $playerInfo recorded successfully!")
                    "behind" -> ToastUtils.showCustomToast(this, "Behind for $playerInfo recorded successfully!")
                    else -> ToastUtils.showCustomToast(this, "Action for $playerInfo recorded successfully!")
                }
            }

            .addOnFailureListener { e ->
                Log.w("RecordActionActivity", "Error recording action", e)
            }

        lastAction = action
    }

    // Start the match quarter
    private fun startMatch() {
        status = "Live"
        startTime = System.currentTimeMillis()
        handler.post(runnable)
        matchStarted = true
        ui.btnStartEndQuarter.text = "END QUARTER"

        ToastUtils.showCustomToast(this, "Quarter $currentQuarter has started", false)
        saveMatchData()

        // The quarter automatically ends after 20 seconds (just for testing - should be 20 minutes)
        handler.postDelayed({
            endQuarter()
        }, 20000) // 20 seconds for demonstration purposes
    }

    // End the current quarter
    private fun endQuarter() {
        ToastUtils.showCustomToast(this, "Quarter $currentQuarter has ended", false)

        if (currentQuarter > 3) {
            endMatch()
            return
        }

        handler.removeCallbacks(runnable)
        textViewTime.text = "00:00:00"
        currentQuarter += 1
        matchStarted = false
        lastAction = null
        selectedTeam = null
        selectedPositionHomeTeam = RecyclerView.NO_POSITION

        // Reset the score and color
        ui.txtHomeTeamScore.text = "0 . 0 (0)"
        ui.txtAwayTeamScore.text = "0 . 0 (0)"
        ui.txtHomeTeamScore.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtAwayTeamScore.setTextColor(ContextCompat.getColor(this, R.color.black))

        // Update the UI
        ui.btnStartEndQuarter.text = "START QUARTER"
        if (currentQuarter > 3) {
            ui.textQuarter.text = "Final"
        } else {
            ui.textQuarter.text = "Q$currentQuarter"
        }
        saveMatchData()
    }

    // End the match
    private fun endMatch() {
        handler.removeCallbacks(runnable)
        textViewTime.text = "00:00:00"
        status = "Ended"
        matchStarted = false
        ToastUtils.showCustomToast(this, "Match has ended", false)
        saveMatchData()
        finish()
    }

    private fun updateTime() {
        val elapsedTime = System.currentTimeMillis() - startTime
        val seconds = (elapsedTime / 1000) % 60
        val minutes = (elapsedTime / (1000 * 60)) % 60
        val hours = (elapsedTime / (1000 * 60 * 60)) % 24
        val timeString = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
        textViewTime.text = timeString
    }

    // Save match data to Firestore
    private fun saveMatchData() {
        Firebase.firestore.collection("matches")
            .document(matchObject.id!!)
            .update(
                "currentQuarter", currentQuarter,
                "startTime", startTime,
                "status", status,
                "matchStarted", matchStarted,
                "lastAction", lastAction,
                "homeScore", matchObject.homeScore,
                "awayScore", matchObject.awayScore,
                "winner", matchObject.winner
            ).addOnSuccessListener {
                Log.d("RecordActionActivity", "Match data updated successfully")
            }.addOnFailureListener() { e ->
                Log.w("RecordActionActivity", "Error updating match data", e)
            }
    }


    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnable)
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
            val player = players[position]   //get the data at the requested position
            val playerNumber = String.format(Locale.getDefault(), "%d", player.positionNumber)
            holder.ui.txtPlayerName.text = "${player.playerName} (${playerNumber})"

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
                // Update the selected position
                val previousPosition = selectedPositionHomeTeam
                selectedPositionHomeTeam = position
                selectedTeam = HOME

                // Notify the adapter to refresh the UI
                notifyItemChanged(previousPosition)
                notifyItemChanged(position)

                // Notify the away team adapter to refresh its UI
                awayTeamAdapter?.clearSelection()

                Log.e("TAG", "Selected position: $selectedPositionHomeTeam")
                Log.e("TAG", "Selected team: $selectedTeam")
            }
        }

        fun clearSelection() {
            val previousPosition = selectedPositionHomeTeam
            selectedPositionHomeTeam = RecyclerView.NO_POSITION

            // Notify the adapter to refresh the UI
            notifyItemChanged(previousPosition)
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
            val player = players[position]   //get the data at the requested position
            val playerNumber = String.format(Locale.getDefault(), "%d", player.positionNumber)
            holder.ui.txtPlayerName.text = "${player.playerName} (${playerNumber})"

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
                // Update the selected position
                val previousPosition = selectedPositionAwayTeam
                selectedPositionAwayTeam = position
                selectedTeam = AWAY

                // Notify the adapter to refresh the UI
                notifyItemChanged(previousPosition)
                notifyItemChanged(position)

                // Notify the home team adapter to refresh its UI
                homeTeamAdapter.clearSelection()

                Log.e("TAG", "Selected position: $selectedPositionAwayTeam")
                Log.e("TAG", "Selected team: $selectedTeam")
            }
        }

        fun clearSelection() {
            val previousPosition = selectedPositionAwayTeam
            selectedPositionAwayTeam = RecyclerView.NO_POSITION

            // Notify the adapter to refresh the UI
            notifyItemChanged(previousPosition)
        }
    }

    override fun onResume() {
        super.onResume()

        ui.myHomePlayerActionPage.adapter?.notifyDataSetChanged() // Without a more complicated set-up, we can't be more specific than "dataset changed"
        ui.myAwayPlayerActionPage.adapter?.notifyDataSetChanged() // Without a more complicated set-up, we can't be more specific than "dataset changed"
    }

}
