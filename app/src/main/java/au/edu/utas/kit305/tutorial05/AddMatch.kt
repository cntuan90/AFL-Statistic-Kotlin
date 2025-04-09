package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
import au.edu.utas.kit305.tutorial05.databinding.ActivityAddMatchBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.text.SimpleDateFormat
import java.util.Date

class AddMatch : AppCompatActivity() {
    private lateinit var ui : ActivityAddMatchBinding
        @SuppressLint("SimpleDateFormat")
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            ui = ActivityAddMatchBinding.inflate(layoutInflater)
            setContentView(ui.root)

            val db = Firebase.firestore
            val matchesCollection = db.collection("matches")
            val matchObject = Match()

            ui.btnSave.setOnClickListener {
                val homeTeam = ui.txtHomeTeam.text.toString()
                val awayTeam =  ui.txtAwayTeam.text.toString()
                //get the user input


                if (homeTeam.isEmpty()) {
                    ui.txtHomeTeam.error = "This field is required"
                    Toast.makeText(this, "Please enter the home team name", Toast.LENGTH_SHORT).show()
                } else if (awayTeam.isEmpty()) {
                    ui.txtAwayTeam.error = "This field is required"
                    Toast.makeText(this, "Please enter the away team name", Toast.LENGTH_SHORT).show()
                } else {
//                    matchObject.home.name = homeTeam
//                    matchObject.away.name = awayTeam
                    // set date automatically

                    val dateFormat = SimpleDateFormat("yyyy-MM-dd")
                    val date = Date(System.currentTimeMillis())

                    matchObject.date = dateFormat.format(date)


                    matchesCollection.add(matchObject)
                        .addOnSuccessListener { documentReference ->
                            Log.d(FIREBASE_TAG, "Document created with ID: ${documentReference.id}")
                            matchObject.id = documentReference.id
                            finish()
                        }
                        .addOnFailureListener { exception ->
                            Log.e(FIREBASE_TAG, "Error adding document", exception)
                        }
                }
            }
        }
}