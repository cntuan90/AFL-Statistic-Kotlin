package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import au.edu.utas.kit305.tutorial05.databinding.ActivityRecordActionBinding
import au.edu.utas.kit305.tutorial05.databinding.ActivityListTeamPlayerBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import au.edu.utas.kit305.tutorial05.ToastUtils

class RecordActionActivity : AppCompatActivity() {
    private lateinit var ui: ActivityRecordActionBinding
    private var selectedPositionHomeTeam = RecyclerView.NO_POSITION
    private var selectedPositionAwayTeam = RecyclerView.NO_POSITION
    private var selectedTeam: String? = null
    private lateinit var textViewTime: TextView
    private val handler = Handler()
    private lateinit var runnable: Runnable
    private var quarter = 1
    private var startTime = 0L
    private var lastAction: Action? = null
    private var isMatchStarted = false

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

        ui.btnStartMatch.setOnClickListener {
            startMatch()
        }

        ui.btnEndQuarter.setOnClickListener {
            endQuarter()
        }

        // get the match object using id from intent
        val matchID = intent.getIntExtra(MATCH_INDEX, -1)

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

        ui.btnGoal.setOnClickListener {
            if (lastAction?.action == "kick") {
                recordAction("goal", matchID)
            } else {
                ToastUtils.showCustomToast(this,"Goal can only be recorded after a Kick" , true)
            }
        }

        ui.btnBehind.setOnClickListener {
            if (lastAction?.action == "kick" || lastAction?.action == "hand") {
                recordAction("behind", matchID)
            } else {
                ToastUtils.showCustomToast(this,"Behind can only be recorded after a Kick or a Handball", true)
            }
        }
    }
    private fun recordAction(actionType: String, matchID: Int) {
        // Check if the match has started
        if (!isMatchStarted) {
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
        val hours = (elapsedTime / (1000 * 60 * 60)) % 24
        val timeString = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)

        val selectedPlayer = if (selectedTeam == HOME) {
            items[matchID].home.players[selectedPositionHomeTeam]
        } else {
            items[matchID].away.players[selectedPositionAwayTeam]
        }

        val action = Action(
            action = actionType,
            time = timeString,
            player_name = selectedPlayer.playerName,
            player_position = selectedPlayer.positionNumber
        )

        // Add the action to the player's actions list
        if (selectedTeam == HOME) {
            items[matchID].home.actions.add(action)
        } else {
            items[matchID].away.actions.add(action)
        }

        // Update the Firestore document
        val matchObject = items[matchID]
        val db = Firebase.firestore
        val matchesCollection = db.collection("matches")

        matchesCollection.document(matchObject.id!!)
            .update(if (selectedTeam == HOME) "home.actions" else "away.actions", if (selectedTeam == HOME) matchObject.home.actions else matchObject.away.actions)
            .addOnSuccessListener {
                Log.d("RecordActionActivity", "Action recorded: $action")
                when (actionType) {
                    "kick" -> ToastUtils.showCustomToast(this,"Kick action recorded successfully")
                    "hand" -> ToastUtils.showCustomToast(this,"Handball action recorded successfully")
                    "mark" -> ToastUtils.showCustomToast(this,"Mark action recorded successfully")
                    "tackle" -> ToastUtils.showCustomToast(this,"Tackle action recorded successfully")
                    "goal" -> ToastUtils.showCustomToast(this,"Goal recorded successfully")
                    "behind" -> ToastUtils.showCustomToast(this,"Behind recorded successfully")
                    else -> ToastUtils.showCustomToast(this,"Action recorded successfully")
                }
            }
            .addOnFailureListener { e ->
                Log.w("RecordActionActivity", "Error recording action", e)
            }

        lastAction = action
    }

//    private fun showCustomToast(message: String, isWarning: Boolean = false) {
//        val inflater = layoutInflater
//        val layout: View = inflater.inflate(R.layout.custom_toast, findViewById(R.id.custom_toast_container))
//
//        val text: TextView = layout.findViewById(R.id.toast_text)
//        text.text = message
//        val backgroundColor = if (isWarning) {
//            ContextCompat.getColor(this, android.R.color.holo_red_light)
//        } else {
//            ContextCompat.getColor(this, android.R.color.holo_green_light)
//        }
//        layout.setBackgroundColor(backgroundColor)
//
//        val toast = Toast(this)
//        toast.duration = Toast.LENGTH_SHORT
//        toast.view = layout
//        toast.setGravity(Gravity.TOP or Gravity.END, 0, 0)
//        toast.show()
//    }


    private fun startMatch() {
        startTime = System.currentTimeMillis()
        handler.post(runnable)
        isMatchStarted = true
        ToastUtils.showCustomToast(this,"Match started successfully. Quarter $quarter has started", false)
    }

    private fun endQuarter() {
        handler.removeCallbacks(runnable)
        textViewTime.text = "00:00:00"
        quarter += 1
        Log.d("RecordActionActivity", "Quarter: $quarter")
    }

    private fun updateTime() {
        val elapsedTime = System.currentTimeMillis() - startTime
        val seconds = (elapsedTime / 1000) % 60
        val minutes = (elapsedTime / (1000 * 60)) % 60
        val hours = (elapsedTime / (1000 * 60 * 60)) % 24
        val timeString = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
        textViewTime.text = timeString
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
