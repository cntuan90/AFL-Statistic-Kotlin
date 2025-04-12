package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import au.edu.utas.kit305.tutorial05.MainActivity.MatchAdapter
import au.edu.utas.kit305.tutorial05.databinding.ActivityEditTeamBinding
import au.edu.utas.kit305.tutorial05.databinding.ActivityListTeamPlayerBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObject

class EditTeamActivity : AppCompatActivity() {
    private lateinit var ui : ActivityEditTeamBinding
    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityEditTeamBinding.inflate(layoutInflater)
        setContentView(ui.root)

        // get the match object using id from intent
        val matchID = intent.getIntExtra(MATCH_INDEX, -1)
        Log.e("MATCH", "matchID: $matchID")
        val matchObject = items[matchID]
        Log.e("MATCH", "matchObject: $matchObject")

        val db = Firebase.firestore
        val matchCollection = db.collection("matches")

        // Get the match object using id from intent to get list of players
        matchCollection
            .document(items[matchID].id.toString())
            .get()
            .addOnSuccessListener { result ->
                val match = result.toObject<Match>()
                match?.let {
                    items[matchID] = it // Update the match object in the list
                    ui.myListHomePlayer.adapter?.notifyDataSetChanged() // Notify the adapter of data change
                }
            }
            .addOnFailureListener { exception ->
                Log.e(FIREBASE_TAG, "Error fetching matches", exception)
            }

        ui.myListHomePlayer.adapter = HomeTeamAdapter(players = items[matchID].home.players)
        ui.myListAwayPlayer.adapter = AwayTeamAdapter(players = items[matchID].away.players)

        ui.btnAddPlayer.setOnClickListener {
            val i = Intent(this, EditPlayerActivity::class.java)
            i.putExtra(MATCH_INDEX, matchID)
            startActivity(i)
        }
    }

    // Create Home Team Holder to hold the home team players
    inner class HomeTeamHolder(var ui: ActivityListTeamPlayerBinding) : RecyclerView.ViewHolder(ui.root)

    inner class HomeTeamAdapter(private val players: MutableList<Player>) : RecyclerView.Adapter<HomeTeamHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeTeamHolder {
            val ui = ActivityListTeamPlayerBinding.inflate(layoutInflater, parent, false)   //inflate a new row from the my_list_item.xml
            return HomeTeamHolder(ui)                                                            //wrap it in a ViewHolder
        }

        override fun getItemCount(): Int {
            return players.size
        }

        override fun onBindViewHolder(holder: HomeTeamHolder, position: Int) {
            val player = players[position]   //get the data at the requested position
            holder.ui.txtPlayerName.text = player.playerName
            holder.ui.txtPositionNumber.text = player.positionNumber.toString()


        }
    }

    // Create Away Team Holder to hold the away team players
    inner class AwayTeamHolder(var ui: ActivityListTeamPlayerBinding) : RecyclerView.ViewHolder(ui.root)

    inner class AwayTeamAdapter(private val players: MutableList<Player>) : RecyclerView.Adapter<AwayTeamHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AwayTeamHolder {
            val ui = ActivityListTeamPlayerBinding.inflate(layoutInflater, parent, false)   //inflate a new row from the my_list_item.xml
            return AwayTeamHolder(ui)                                                            //wrap it in a ViewHolder
        }

        override fun getItemCount(): Int {
            return players.size
        }

        override fun onBindViewHolder(holder: AwayTeamHolder, position: Int) {
            val player = players[position]   //get the data at the requested position
            holder.ui.txtPlayerName.text = player.playerName
            holder.ui.txtPositionNumber.text = player.positionNumber.toString()

//            holder.ui.root.setOnClickListener {
//                val i = Intent(holder.ui.root.context, EditPlayerActivity::class.java)
//                i.putExtra(MATCH_INDEX, position)
//                startActivity(i)
//            }

            //Create drawable button
            val button: Button = holder.ui.btnEditTeam
            val drawable = ContextCompat.getDrawable(holder.ui.root.context, R.drawable.edit_icon)
            button.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null)

            // Click button to move to EditTeamActivity
            holder.ui.btnEditTeam.setOnClickListener {
                val i = Intent(holder.ui.root.context, EditPlayerActivity::class.java)
                i.putExtra(MATCH_INDEX, position)
                startActivity(i)
            }
        }
    }
}