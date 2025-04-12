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
import java.text.SimpleDateFormat
import java.util.Date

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

        val db = Firebase.firestore
        val matchesCollection = db.collection("matches")
        val matchObject = Match()

        ui.btnSave.setOnClickListener {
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