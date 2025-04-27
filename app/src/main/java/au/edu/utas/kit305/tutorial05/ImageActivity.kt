package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import au.edu.utas.kit305.tutorial05.databinding.ActivityImageBinding

class ImageActivity : AppCompatActivity() {
    private lateinit var ui : ActivityImageBinding
    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityImageBinding.inflate(layoutInflater)
        setContentView(ui.root)

        // Get the intent from the previous activity
        val matchID = intent.getIntExtra(MATCH_INDEX, -1)
        Log.e("FIREBASE", "Match ID: ${matchID}")
        val playerNum = intent.getIntExtra(PLAYER_INDEX, -1)
        val team = intent.getStringExtra(PLAYER_TEAM)

        // Lock the spinner to the team selected if team is not null
        if (team != null && playerNum >= 0 && matchID >= 0) {
            val playerObject: Player? = if (team == HOME) {
                // Find the player based on position number
                endedMatches[matchID].home.players.find { it.positionNumber == playerNum }
            } else if (team == AWAY) {
                // Find the player based on position number
                endedMatches[matchID].away.players.find { it.positionNumber == playerNum }
            } else {
                null
            }

            // Check if playerObject is not null
            if (playerObject != null) {
                ui.txtPlayerTitle.text = "${playerObject.playerName}'s Image" ?: "Image not found!"

                // Check if the image is empty
                if (playerObject.image.isNotEmpty()) {
                    // Decode the image from Base64 and set it to the ImageView
                    val getBitmap = decodeBase64ToBitmap(playerObject.image)

                    // Check getBitmap null
                    if (getBitmap != null) {
                        ui.imgView.setImageBitmap(getBitmap)
                    }
                }
            }


        } else {
            // If team is null, show an error message or handle it accordingly
            ui.txtPlayerTitle.text = "Image not found!"
        }

        ui.btnBack7.setOnClickListener {
            finish()
        }
    }


    private fun decodeBase64ToBitmap(base64Str: String): Bitmap? {
        return try {
            val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        } catch (e: IllegalArgumentException) {
            null
        }
    }
}