package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import au.edu.utas.kit305.tutorial05.databinding.ActivityEditPlayerBinding
import au.edu.utas.kit305.tutorial05.databinding.ActivityListTeamPlayerBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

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
        Log.e("MATCH", "matchID: $matchID")
        val matchObject = items[matchID]


        val db = Firebase.firestore
        val matchesCollection = db.collection("matches")

        ui.btnSave.setOnClickListener {
            val playerName = ui.txtPlayerName.text.toString()
            // convert position number to int
            val positionNumber = ui.txtPositionNumber.text.toString().toInt()

            if (playerName.isEmpty()) {
                ui.txtPlayerName.error = "This field is required"
                Toast.makeText(this, "Please enter the home team name", Toast.LENGTH_SHORT).show()
            } else if (positionNumber < 0) {
                ui.txtPositionNumber.error = "This field is required"
                Toast.makeText(this, "Please enter the away team name", Toast.LENGTH_SHORT).show()
            } else {

                // Add new player to list of Player in home's players
                val player = Player()
                player.playerName = playerName
                player.positionNumber = positionNumber

                // Add player to team based on spinner selection
                val selectedTeam = teamSpinner.selectedItem.toString()
                if (selectedTeam == "Home Team") {
                    matchObject.home.players.add(player)
                } else if (selectedTeam == "Away Team") {
                    matchObject.away.players.add(player)
                }

                // update the database with matchObject id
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