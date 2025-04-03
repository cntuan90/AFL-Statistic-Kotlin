package au.edu.utas.kit305.tutorial05

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
import au.edu.utas.kit305.tutorial05.databinding.ActivityAddMatchBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class AddMatch : AppCompatActivity() {
    private lateinit var ui : ActivityAddMatchBinding
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            ui = ActivityAddMatchBinding.inflate(layoutInflater)
            setContentView(ui.root)

            val db = Firebase.firestore
            val matchesCollection = db.collection("matches")
            val matchObject = Match()

            ui.btnSave.setOnClickListener {
                //get the user input
                matchObject.home.name = ui.txtHomeTeam.text.toString()
                matchObject.away.name = ui.txtAwayTeam.text.toString()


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