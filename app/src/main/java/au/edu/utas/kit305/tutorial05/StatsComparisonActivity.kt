package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.Button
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

        // Change the color of switch
        ui.switchTeam.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                ui.switchTeam.trackTintList = ContextCompat.getColorStateList(this, R.color.colorTrackOn)
                calculateActionsAndRenderStats(isWholeTeam = true)
            } else {
                ui.switchTeam.trackTintList = ContextCompat.getColorStateList(this, R.color.colorTrackOff)
                calculateActionsAndRenderStats(isWholeTeam = false)
            }
        }

    }

    private  fun resetStats() {
        ui.txtHomeDisposals.text = "0"
        ui.txtHomeMarks.text = "0"
        ui.txtHomeTackles.text = "0"
        ui.txtHomeScore.text = "0 . 0 (0)"

        ui.txtAwayDisposals.text = "0"
        ui.txtAwayMarks.text = "0"
        ui.txtAwayTackles.text = "0"
        ui.txtAwayScore.text = "0 . 0 (0)"

        ui.txtHomeDisposals.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtAwayDisposals.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtHomeMarks.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtAwayMarks.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtHomeTackles.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtAwayTackles.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtHomeScore.setTextColor(ContextCompat.getColor(this, R.color.black))
        ui.txtAwayScore.setTextColor(ContextCompat.getColor(this, R.color.black))
    }

    @SuppressLint("SetTextI18n", "DefaultLocale")
    private fun calculateActionsAndRenderStats(isWholeTeam: Boolean = false) {
        // Check if is whole team selected or not
        var homePlayerActions = matchObject.home.actions
        var awayPlayerActions = matchObject.away.actions

        if (!isWholeTeam) {
            if (selectedPositionHomeTeam == RecyclerView.NO_POSITION || selectedPositionAwayTeam == RecyclerView.NO_POSITION) {
                resetStats()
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
        } else if ((homePlayerGoals * 6 + homePlayerBehinds) < (awayPlayerGoals * 6 + awayPlayerBehinds)) {
            ui.txtHomeScore.setTextColor(ContextCompat.getColor(this, R.color.custom_red))
            ui.txtAwayScore.setTextColor(ContextCompat.getColor(this, R.color.green))
        } else {
            ui.txtHomeScore.setTextColor(ContextCompat.getColor(this, R.color.black))
            ui.txtAwayScore.setTextColor(ContextCompat.getColor(this, R.color.black))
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
                calculateActionsAndRenderStats()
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
                calculateActionsAndRenderStats()
            }
        }
    }

    override fun onResume() {
        super.onResume()

        ui.myHomePlayerActionPage.adapter?.notifyDataSetChanged() // Without a more complicated set-up, we can't be more specific than "dataset changed"
        ui.myAwayPlayerActionPage.adapter?.notifyDataSetChanged() // Without a more complicated set-up, we can't be more specific than "dataset changed"
    }

}
