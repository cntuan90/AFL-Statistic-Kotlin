package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import au.edu.utas.kit305.tutorial05.databinding.ActivityEditTeamBinding
import au.edu.utas.kit305.tutorial05.databinding.ActivityListTeamPlayerBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.util.Locale

class EditTeamActivity : AppCompatActivity() {
    private lateinit var ui : ActivityEditTeamBinding
    private lateinit var homeTeamAdapter: HomeTeamAdapter
    private lateinit var awayTeamAdapter: AwayTeamAdapter
    private var matchIDEditTeam: Int = -1
    private val originalHomePlayers = mutableListOf<Player>()
    private val originalAwayPlayers = mutableListOf<Player>()

    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityEditTeamBinding.inflate(layoutInflater)
        setContentView(ui.root)

        // get the match object using id from intent
        val matchID = intent.getIntExtra(MATCH_INDEX, -1)
        matchIDEditTeam = matchID

        // Update home team and away team names
        ui.txtHomeTeamManagement.text = items[matchID].home.name
        ui.txtAwayTeamManagement.text = items[matchID].away.name

        // Set LayoutManager for RecyclerView
        ui.myListHomePlayer.layoutManager = LinearLayoutManager(this)
        ui.myListAwayPlayer.layoutManager = LinearLayoutManager(this)

        originalHomePlayers.addAll(items[matchID].home.players)
        originalAwayPlayers.addAll(items[matchID].away.players)

        homeTeamAdapter = HomeTeamAdapter(matchID, players = items[matchID].home.players)
        awayTeamAdapter = AwayTeamAdapter(matchID, players = items[matchID].away.players)

        ui.myListHomePlayer.adapter = homeTeamAdapter
        ui.myListAwayPlayer.adapter = awayTeamAdapter

        ui.btnAddPlayer.setOnClickListener {
            val i = Intent(this, EditPlayerActivity::class.java)
            i.putExtra(MATCH_INDEX, matchID)
            startActivity(i)
        }

        ui.btnBack.setOnClickListener() {
            finish()
        }

        ui.searchFieldHome.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                // Handle the input here
                val inputText = s.toString()
                Log.e("TAG", "Input Text: $inputText")
                filterHomePlayers(inputText)
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // No action needed here
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // No action needed here
            }
        })

        ui.searchFieldAway.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                // Handle the input here
                val inputText = s.toString()
                Log.e("TAG", "Input Text: $inputText")
                filterAwayPlayers(inputText)
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // No action needed here
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // No action needed here
            }
        })
    }

    private fun filterHomePlayers(query: String) {
        val filteredList = if (query.isEmpty()) {
            originalHomePlayers
        } else {
            items[matchIDEditTeam].home.players.filter {
                it.playerName.contains(query, ignoreCase = true)
            }
        }
        homeTeamAdapter.updateList(filteredList)
    }

    private fun filterAwayPlayers(query: String) {
        val filteredList = if (query.isEmpty()) {
            originalAwayPlayers
        } else {
            items[matchIDEditTeam].away.players.filter {
                it.playerName.contains(query, ignoreCase = true)
            }
        }
        awayTeamAdapter.updateList(filteredList)
    }


    // Create Home Team Holder to hold the home team players
    inner class HomeTeamHolder(var ui: ActivityListTeamPlayerBinding) : RecyclerView.ViewHolder(ui.root)

    inner class HomeTeamAdapter(private val matchID: Int, private val players: MutableList<Player>) : RecyclerView.Adapter<HomeTeamHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EditTeamActivity.HomeTeamHolder {
            val ui = ActivityListTeamPlayerBinding.inflate(layoutInflater, parent, false)   //inflate a new row from the my_list_item.xml
            return HomeTeamHolder(ui)                                                            //wrap it in a ViewHolder
        }

        fun updateList(newList: List<Player>) {
            players.clear()
            players.addAll(newList)
            notifyDataSetChanged()
        }

        override fun getItemCount(): Int {
            return players.size
        }

        override fun onBindViewHolder(holder: EditTeamActivity.HomeTeamHolder, position: Int) {
            val player = players[position]   //get the data at the requested position
            val playerNumber = String.format(Locale.getDefault(), "%d", player.positionNumber)
            holder.ui.txtPlayerName.text = "${player.playerName} (${playerNumber})"

            val button: Button = holder.ui.btnDeletePlayer
            val drawable = ContextCompat.getDrawable(holder.ui.root.context, R.drawable.delete_icon)
            button.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null)

            // Click row to edit player details
            holder.ui.root.setOnClickListener {
                val i = Intent(holder.ui.root.context, EditPlayerActivity::class.java)
                i.putExtra(MATCH_INDEX, matchID)
                i.putExtra(PLAYER_INDEX, position)
                i.putExtra(PLAYER_TEAM, HOME)
                startActivity(i)
            }

            // Click button to delete player
            holder.ui.btnDeletePlayer.setOnClickListener {
                // Show a confirmation dialog before deleting
                AlertDialog.Builder(holder.ui.root.context).apply {
                    setTitle("Delete Player")
                    setMessage("Are you sure you want to delete ${player.playerName}?")
                    setPositiveButton("Yes") { dialog, _ ->
                        val playerToDelete = players[position]

                        // Remove the player from the local list
                        players.remove(playerToDelete)
                        ui.myListAwayPlayer.adapter?.notifyDataSetChanged()

                        // Remove the player from Firestore
                        Firebase.firestore.collection("matches")
                            .document(items[matchID].id!!)
                            .update("home.players", players)
                            .addOnSuccessListener {
                                Log.d(FIREBASE_TAG, "Successfully deleted player ${playerToDelete.playerName}")
                            }
                        dialog.dismiss()

                        // Update the players on the UI
                        ui.myListHomePlayer.adapter?.notifyDataSetChanged()
                    }
                    setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
                    }
                    create()
                    show()
                }
            }
        }
    }

    // Create Home Team Holder to hold the home team players
    inner class AwayTeamHolder(var ui: ActivityListTeamPlayerBinding) : RecyclerView.ViewHolder(ui.root)

    inner class AwayTeamAdapter(private val matchID: Int, private val players: MutableList<Player>) : RecyclerView.Adapter<AwayTeamHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EditTeamActivity.AwayTeamHolder {
            val ui = ActivityListTeamPlayerBinding.inflate(layoutInflater, parent, false)   //inflate a new row from the my_list_item.xml
            return AwayTeamHolder(ui)                                                            //wrap it in a ViewHolder
        }

        fun updateList(newList: List<Player>) {
            players.clear()
            players.addAll(newList)
            notifyDataSetChanged()
        }

        override fun getItemCount(): Int {
            return players.size
        }

        override fun onBindViewHolder(holder: EditTeamActivity.AwayTeamHolder, position: Int) {
            val player = players[position]   //get the data at the requested position
            val playerNumber = String.format(Locale.getDefault(), "%d", player.positionNumber)
            holder.ui.txtPlayerName.text = "${player.playerName} (${playerNumber})"
            // Format the position number according to locale settings
//            holder.ui.txtPositionNumber.text = String.format(Locale.getDefault(), "%d", player.positionNumber)

            val button: Button = holder.ui.btnDeletePlayer
            val drawable = ContextCompat.getDrawable(holder.ui.root.context, R.drawable.delete_icon)
            button.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null)

            // Click row to edit player details
            holder.ui.root.setOnClickListener {
                val i = Intent(holder.ui.root.context, EditPlayerActivity::class.java)
                i.putExtra(MATCH_INDEX, matchID)
                i.putExtra(PLAYER_INDEX, position)
                i.putExtra(PLAYER_TEAM, AWAY)
                startActivity(i)
            }

            // Click button to delete player
            holder.ui.btnDeletePlayer.setOnClickListener {
                // Show a confirmation dialog before deleting
                AlertDialog.Builder(holder.ui.root.context).apply {
                    setTitle("Delete Player")
                    setMessage("Are you sure you want to delete ${player.playerName}?")
                    setPositiveButton("Yes") { dialog, _ ->
                        val playerToDelete = players[position]

                        // Remove the player from the local list
                        players.remove(playerToDelete)
                        ui.myListAwayPlayer.adapter?.notifyDataSetChanged()

                        // Remove the player from Firestore
                        Firebase.firestore.collection("matches")
                            .document(items[matchID].id!!)
                            .update("away.players", players)
                            .addOnSuccessListener {
                                Log.d(FIREBASE_TAG, "Successfully deleted player ${playerToDelete.playerName}")
                            }
                        dialog.dismiss()

                        // Update the players on the UI
                        ui.myListAwayPlayer.adapter?.notifyDataSetChanged()
                    }
                    setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
                    }
                    create()
                    show()
                }
            }
        }

    }

    override fun onResume() {
        super.onResume()

        ui.myListHomePlayer.adapter?.notifyDataSetChanged() //without a more complicated set-up, we can't be more specific than "dataset changed"
        ui.myListAwayPlayer.adapter?.notifyDataSetChanged() //without a more complicated set-up, we can't be more specific than "dataset changed"
    }
}