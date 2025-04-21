package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import au.edu.utas.kit305.tutorial05.databinding.ActivityEditPlayerBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.util.Locale

class EditPlayerActivity : AppCompatActivity() {
    private lateinit var ui : ActivityEditPlayerBinding

    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityEditPlayerBinding.inflate(layoutInflater)
        setContentView(ui.root)

        val teamSpinner: Spinner = findViewById(R.id.teamSpinner)

        // Create an ArrayAdapter using the string array and a default spinner layout
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.team_array,
            android.R.layout.simple_spinner_item
        )

        // Specify the layout to use when the list of choices appears
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        // Apply the adapter to the spinner
        teamSpinner.adapter = adapter

        // Get the match object using id from intent
        val matchID = intent.getIntExtra(MATCH_INDEX, -1)
        // Get player object using id from intent
        val playerIndex = intent.getIntExtra(PLAYER_INDEX, -1)
        // Get team object using id from intent
        val team = intent.getStringExtra(PLAYER_TEAM)

        // Lock the spinner to the team selected if team is not null
        if (team != null) {
            // Update title to Edit Player
            ui.txtEditPlayer.text = "EDIT PLAYER"

            // Set the spinner to the team selected
            if (team == HOME) {
                teamSpinner.setSelection(adapter.getPosition(HOME))

                ui.txtPlayerName.setText(items[matchID].home.players[playerIndex].playerName)
                // Format the position number according to locale settings
                ui.txtPositionNumber.setText(String.format(Locale.getDefault(), "%d", items[matchID].home.players[playerIndex].positionNumber))
            } else if (team == AWAY) {
                teamSpinner.setSelection(adapter.getPosition(AWAY))

                ui.txtPlayerName.setText(items[matchID].away.players[playerIndex].playerName)
                // Format the position number according to locale settings
                ui.txtPositionNumber.setText(String.format(Locale.getDefault(), "%d", items[matchID].away.players[playerIndex].positionNumber))
            }
            // Disable the spinner if team is not null
            teamSpinner.isEnabled = false
        } else {
            // Update title to Add Player
            ui.txtEditPlayer.text = "ADD PLAYER"
            teamSpinner.setSelection(adapter.getPosition(HOME))
            teamSpinner.isEnabled = true
        }

//        // Set text to fields based on player object and team
//        if (team == HOME) {
//            ui.txtPlayerName.setText(items[matchID].home.players[playerIndex].playerName)
//            // Format the position number according to locale settings
//            ui.txtPositionNumber.setText(String.format(Locale.getDefault(), "%d", items[matchID].home.players[playerIndex].positionNumber))
//        } else if (team == AWAY) {
//            ui.txtPlayerName.setText(items[matchID].away.players[playerIndex].playerName)
//            // Format the position number according to locale settings
//            ui.txtPositionNumber.setText(String.format(Locale.getDefault(), "%d", items[matchID].away.players[playerIndex].positionNumber))
//        }

        val matchObject = items[matchID]
        val db = Firebase.firestore
        val matchesCollection = db.collection("matches")

        ui.btnSave.setOnClickListener {
            val playerName = ui.txtPlayerName.text.toString()
            val selectedTeam = teamSpinner.selectedItem.toString()

            // Check if the position number already exists in the team except for the current player
            val positionNumberExists = if (selectedTeam == HOME) {
                Log.e(FIREBASE_TAG, "Home Team: ${ui.txtPositionNumber.text.toString().toInt()}")
                matchObject.home.players.any { it.positionNumber == ui.txtPositionNumber.text.toString().toInt()}
//                matchObject.home.players.any { it.positionNumber == ui.txtPositionNumber.text.toString().toInt() && it != matchObject.home.players[playerIndex] }
            } else if (selectedTeam == AWAY) {
                matchObject.away.players.any { it.positionNumber == ui.txtPositionNumber.text.toString().toInt()}
//                matchObject.away.players.any { it.positionNumber == ui.txtPositionNumber.text.toString().toInt() && it != matchObject.away.players[playerIndex] }
            } else {
                false
            }

            Log.e(FIREBASE_TAG, "Position Number Exists: $positionNumberExists")

            // Check empty field and convert to int by if statement
            val positionNumber = if (ui.txtPositionNumber.text.toString().isEmpty()) {
                -1
            } else {
                ui.txtPositionNumber.text.toString().toInt()
            }

            // Check user input
            if (playerName.isEmpty()) {
                ui.txtPlayerName.error = "This field is required"
                Toast.makeText(this, "Please enter the home team name", Toast.LENGTH_SHORT).show()
            } else if (positionNumber < 0) {
                ui.txtPositionNumber.error = "This field is required"
                Toast.makeText(this, "Please enter the away team name", Toast.LENGTH_SHORT).show()
            } else if (positionNumberExists) {
                ui.txtPositionNumber.error = "This position number already exists in the team"
                Toast.makeText(this, "This position number already exists in the team", Toast.LENGTH_SHORT).show()
            } else {
                // Check condition to add new player or update player based on team variable
                if (team != null) { // if team is not null, update the player
                    if (team == HOME) {
                        // Update the player object with new values
                        matchObject.home.players[playerIndex].playerName = playerName
                        matchObject.home.players[playerIndex].positionNumber = positionNumber

                        matchesCollection.document(matchObject.id!!)
                            .update("home.players", matchObject.home.players)
                            .addOnSuccessListener {
                                Log.d(FIREBASE_TAG, "Successfully updated home team players")
                                finish()
                            }
                    } else if (team == AWAY) {
                        // Update the player object with new values
                        matchObject.away.players[playerIndex].playerName = playerName
                        matchObject.away.players[playerIndex].positionNumber = positionNumber

                        matchesCollection.document(matchObject.id!!)
                            .update("away.players", matchObject.away.players)
                            .addOnSuccessListener {
                                Log.d(FIREBASE_TAG, "Successfully updated away team players")
                                finish()
                            }
                    }
                } else { // if team is null, add the player
                    // Add new player to list of Player in home's players
                    val player = Player()
                    player.playerName = playerName
                    player.positionNumber = positionNumber

                    // Add player to team based on spinner selection
                    if (selectedTeam == HOME) {
                        matchObject.home.players.add(player)
                    } else if (selectedTeam == AWAY) {
                        matchObject.away.players.add(player)
                    }

                    matchesCollection.document(matchObject.id!!)
                        .set(matchObject)
                        .addOnSuccessListener {
                            Log.d(FIREBASE_TAG, "Successfully updated match ${matchObject.id}")
                            // return to the list
                            finish()
                        }
                        .addOnFailureListener { exception ->
                            Log.e(FIREBASE_TAG, "Error adding document", exception)
                        }
                }

            }
        }
    }
}