package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import au.edu.utas.kit305.tutorial05.databinding.ActivityMainBinding
import au.edu.utas.kit305.tutorial05.databinding.MyListItemBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObject

const val MATCH_INDEX = "Match_Index"
const val FIREBASE_TAG = "FirebaseLogging"

val items = mutableListOf<Match>()

class MainActivity : AppCompatActivity()
{
    private lateinit var ui : ActivityMainBinding

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)

        ui.lblMatchCount.text = "${items.size} Movies"
        ui.myList.adapter = MovieAdapter(matches = items)

        //vertical list
        ui.myList.layoutManager = LinearLayoutManager(this)

        //get db connection
        val db = Firebase.firestore
        Log.d("FIREBASE", "Firebase connected: ${db.app.name}")

        //add some data (comment this out after running the program once and confirming your data is there)
        val lotr = Match(
            homeTeam = "Tippo",
            awayTeam = "Steve",
//            date = "2021-10-01",
//            homeScore = "10.20.80",
//            awayScore = "5.15.45",
//            status = "Completed" // "Upcoming", "Live", "Completed"
        )
        val matchCollection = db.collection("matches")
        matchCollection
            .add(lotr)
            .addOnSuccessListener {
                Log.d(FIREBASE_TAG, "Document created with id ${it.id}")
                lotr.id = it.id
            }
            .addOnFailureListener {
                Log.e(FIREBASE_TAG, "Error writing document", it)
            }

        //get all movies
        ui.lblMatchCount.text = "Loading..."
        matchCollection
            .get()
            .addOnSuccessListener { result ->
                items.clear() //this line clears the list, and prevents a bug where items would be duplicated upon rotation of screen
                Log.d(FIREBASE_TAG, "--- all movies ---")
                ui.lblMatchCount.text = "${result.size()} Movies"

                for (document in result)
                {
                    //Log.d(FIREBASE_TAG, document.toString())
                    val match = document.toObject<Match>()
                    match.id = document.id
                    Log.d(FIREBASE_TAG, match.toString())

                    items.add(match)
                }
                (ui.myList.adapter as MovieAdapter).notifyDataSetChanged()
                //you may choose to fix the warning that notifyDataSetChanged() is not specific enough using:
                //(ui.myList.adapter as MovieAdapter).notifyItemRangeInserted(0, items.size)
            }



    }

    inner class MatchHolder(var ui: MyListItemBinding) : RecyclerView.ViewHolder(ui.root) {}

    inner class MovieAdapter(private val matches: MutableList<Match>) : RecyclerView.Adapter<MatchHolder>()
    {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainActivity.MatchHolder {
            val ui = MyListItemBinding.inflate(layoutInflater, parent, false)   //inflate a new row from the my_list_item.xml
            return MatchHolder(ui)                                                            //wrap it in a ViewHolder
        }

        override fun getItemCount(): Int {
            return matches.size
        }

        override fun onBindViewHolder(holder: MainActivity.MatchHolder, position: Int) {
            val match = matches[position]   //get the data at the requested position
            holder.ui.txtName.text = match.homeTeam
            holder.ui.txtYear.text = match.awayTeam

            holder.ui.root.setOnClickListener {
                val i = Intent(holder.ui.root.context, MatchDetails::class.java)
                i.putExtra(MATCH_INDEX, position)
                startActivity(i)
            }

            // Delete button action
            holder.ui.btnDelete.setOnClickListener {
                val movieToDelete = matches[position]

                // Remove the movie from the local list
                matches.remove(movieToDelete)
                ui.myList.adapter?.notifyDataSetChanged()

                // Update the movie count in the UI
                ui.lblMatchCount.text = "${matches.size} Movies"

                // Remove the movie from Firestore
                Firebase.firestore.collection("movies")
                    .document(movieToDelete.id!!)
                    .delete()
                    .addOnSuccessListener {
                        Log.d(FIREBASE_TAG, "Document deleted with id ${movieToDelete.id}")
                    }
                    .addOnFailureListener {
                        Log.e(FIREBASE_TAG, "Error deleting document", it)
                    }
            }
        }
    }

    override fun onResume() {
        super.onResume()

        ui.myList.adapter?.notifyDataSetChanged() //without a more complicated set-up, we can't be more specific than "dataset changed"
    }
}

