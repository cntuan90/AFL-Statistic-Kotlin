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

//import android.view.Menu
//import android.view.MenuItem
//import com.google.android.material.snackbar.Snackbar
//import com.google.android.material.floatingactionbutton.FloatingActionButton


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

        ui.lblMatchCount.text = "${items.size} Matches"
        ui.myList.adapter = MatchAdapter(matches = items)

        //vertical list
        ui.myList.layoutManager = LinearLayoutManager(this)

        //get db connection
        val db = Firebase.firestore
        Log.d("FIREBASE", "Firebase connected: ${db.app.name}")

        //add some data (comment this out after running the program once and confirming your data is there)
//        val lotr = Match(
//            homeTeam = "Tippo",
//            awayTeam = "Steve",
//            date = "2021-10-01",
//            homeScore = "10.20.80",
//            awayScore = "5.15.45",
//            status = "Completed" // "Upcoming", "Live", "Completed"
//        )
        val matchCollection = db.collection("matches")

        ui.lblMatchCount.text = "Loading..."
        matchCollection
            .get()
            .addOnSuccessListener { result ->
                items.clear() //this line clears the list, and prevents a bug where items would be duplicated upon rotation of screen
                Log.d(FIREBASE_TAG, "--- all matches ---")
                ui.lblMatchCount.text = "${result.size()} Matches"

                for (document in result)
                {
                    //Log.d(FIREBASE_TAG, document.toString())
                    val match = document.toObject<Match>()
                    match.id = document.id
                    Log.d(FIREBASE_TAG, match.toString())

                    items.add(match)
                }
                (ui.myList.adapter as MatchAdapter).notifyDataSetChanged()
                //you may choose to fix the warning that notifyDataSetChanged() is not specific enough using:
                //(ui.myList.adapter as MatchAdapter).notifyItemRangeInserted(0, items.size)
            }

        // Add button action
        ui.btnAddMatch.setOnClickListener {
            val i = Intent(this, AddMatchActivity::class.java)
            startActivity(i)
        }

    }

    inner class MatchHolder(var ui: MyListItemBinding) : RecyclerView.ViewHolder(ui.root) {}

    inner class MatchAdapter(private val matches: MutableList<Match>) : RecyclerView.Adapter<MatchHolder>()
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
            holder.ui.txtHomeTeam.text = match.home.name
            holder.ui.txtAwayTeam.text = match.away.name
            holder.ui.txtStatus.text = match.status

            holder.ui.root.setOnClickListener {
                val i = Intent(holder.ui.root.context, AddMatchActivity::class.java)
                i.putExtra(MATCH_INDEX, position)
                startActivity(i)
            }

            // Click button to move to EditTeamActivity
            holder.ui.btnEditTeam.setOnClickListener {
                val i = Intent(holder.ui.root.context, EditTeamActivity::class.java)
                i.putExtra(MATCH_INDEX, position)
                startActivity(i)
            }
        }
    }

    override fun onResume() {
        super.onResume()

        val db = Firebase.firestore
        val matchCollection = db.collection("matches")

        ui.lblMatchCount.text = "Loading..."
        matchCollection
            .get()
            .addOnSuccessListener { result ->
                items.clear() // Clear the list to avoid duplication
                for (document in result) {
                    val match = document.toObject<Match>()
                    match.id = document.id
                    items.add(match)
                }
                (ui.myList.adapter as MatchAdapter).notifyDataSetChanged()
                ui.lblMatchCount.text = "${items.size} Matches"
            }
            .addOnFailureListener { exception ->
                Log.e(FIREBASE_TAG, "Error fetching matches", exception)
            }

        ui.myList.adapter?.notifyDataSetChanged() //without a more complicated set-up, we can't be more specific than "dataset changed"
    }



//    inner class MovieHolder(var ui: MyListItemBinding) : RecyclerView.ViewHolder(ui.root) {}
//
//    inner class MovieAdapter(private val movies: MutableList<Movie>) : RecyclerView.Adapter<MovieHolder>()
//    {
//        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainActivity.MovieHolder {
//            val ui = MyListItemBinding.inflate(layoutInflater, parent, false)   //inflate a new row from the my_list_item.xml
//            return MovieHolder(ui)                                                            //wrap it in a ViewHolder
//        }
//
//        override fun getItemCount(): Int {
//            return movies.size
//        }
//
//        override fun onBindViewHolder(holder: MainActivity.MovieHolder, position: Int) {
//            val movie = movies[position]   //get the data at the requested position
//            holder.ui.txtName.text = movie.title
//            holder.ui.txtYear.text = movie.year.toString()
//
//            holder.ui.root.setOnClickListener {
//                val i = Intent(holder.ui.root.context, MovieDetails::class.java)
//                i.putExtra(MOVIE_INDEX, position)
//                startActivity(i)
//            }
//
//            // Delete button action
//            holder.ui.btnDelete.setOnClickListener {
//                val movieToDelete = movies[position]
//
//                // Remove the movie from the local list
//                movies.remove(movieToDelete)
//                ui.myList.adapter?.notifyDataSetChanged()
//
//                // Update the movie count in the UI
//                ui.lblMovieCount.text = "${movies.size} Movies"
//
//                // Remove the movie from Firestore
//                Firebase.firestore.collection("movies")
//                    .document(movieToDelete.id!!)
//                    .delete()
//                    .addOnSuccessListener {
//                        Log.d(FIREBASE_TAG, "Document deleted with id ${movieToDelete.id}")
//                    }
//                    .addOnFailureListener {
//                        Log.e(FIREBASE_TAG, "Error deleting document", it)
//                    }
//            }
//        }
//    }
}

