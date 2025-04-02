package au.edu.utas.kit305.tutorial05

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import au.edu.utas.kit305.tutorial05.databinding.ActivityMovieDetailsBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class MatchDetails : AppCompatActivity() {
    private lateinit var ui : ActivityMovieDetailsBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMovieDetailsBinding.inflate(layoutInflater)
        setContentView(ui.root)

        //get movie object using id from intent
        val matchID = intent.getIntExtra(MATCH_INDEX, -1)
        val matchObject = items[matchID]

        ui.txtTitle.setText(matchObject.homeTeam)
        ui.txtYear.setText(matchObject.awayTeam.toString())

        //TODO: you'll need to set txtTitle, txtYear, txtDuration yourself
        //TODO: read in movie details and display on this screen


        val db = Firebase.firestore
        val moviesCollection = db.collection("movies")

        ui.btnSave.setOnClickListener {
            //get the user input
            matchObject.homeTeam = ui.txtTitle.text.toString()
            matchObject.awayTeam = ui.txtYear.text.toString()

            //update the database
            moviesCollection.document(matchObject.id!!)
                .set(matchObject)
                .addOnSuccessListener {
                    Log.d(FIREBASE_TAG, "Successfully updated movie ${matchObject.id}")
                    //return to the list
                    finish()
                }
        }
    }
}