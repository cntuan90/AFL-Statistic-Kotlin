package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ImageSpan
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager.widget.ViewPager
import au.edu.utas.kit305.tutorial05.databinding.ActivityMainBinding
import au.edu.utas.kit305.tutorial05.databinding.MyListItemBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObject
import au.edu.utas.kit305.tutorial05.ToastUtils
import com.example.week05tabs.ui.main.SectionsPagerAdapter
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout

const val MATCH_INDEX = "Match_Index"
// Team Spinner
const val HOME = "Home"
const val AWAY = "Away"
// Quarter Spinner
const val ALL = "All"
const val Q1 = "Q1"
const val Q2 = "Q2"
const val Q3 = "Q3"
const val FINAL = "Final"
const val FIREBASE_TAG = "FirebaseLogging"
const val PLAYER_INDEX = "Player_Index"
const val PLAYER_TEAM = "Player_Team"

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
        ui.myList.adapter = MatchAdapter(this, matches = items)

        //vertical list
        ui.myList.layoutManager = LinearLayoutManager(this)

        //get db connection
        val db = Firebase.firestore
        Log.d("FIREBASE", "Firebase connected: ${db.app.name}")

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

        // History button action
        ui.btnHistory.setOnClickListener {
            val i = Intent(this, HistoryActivity::class.java)
            startActivity(i)
        }

        //share out
        ui.btnShare.setOnClickListener {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND

                // Loop through the matches and convert them to CSV using convertActionsToCSV
                val csvBuilder = StringBuilder()
                csvBuilder.append("Action,Action Team,Time,Player Name,Position Number,Action Quarter\n")
                items.forEach { match ->
                    match.home.actions.forEach { action ->
                        csvBuilder.append("${action.action},${action.actionTeam},${action.time},${action.playerName},${action.positionNumber},${action.actionQuarter}\n")
                    }
                    match.away.actions.forEach { action ->
                        csvBuilder.append("${action.action},${action.actionTeam},${action.time},${action.playerName},${action.positionNumber},${action.actionQuarter}\n")
                    }
                }
                val csvData = csvBuilder.toString()
                Log.d(FIREBASE_TAG, "CSV Data: $csvData")

                putExtra(Intent.EXTRA_TEXT, csvData)
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Share via..."))
        }
    }

    inner class MatchHolder(var ui: MyListItemBinding) : RecyclerView.ViewHolder(ui.root) {}

    inner class MatchAdapter(private val context: Context, private val matches: MutableList<Match>) : RecyclerView.Adapter<MatchHolder>()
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

            // Add icon crown (width 40dp, height 40dp) next to the winner and bolden the text
            // Add icon crown (width 40dp, height 40dp) next to the winner and bolden the text
            if (match.status == "Ended") {
                if (match.winner == HOME) {
                    holder.ui.txtHomeTeam.text = getSpannableWithIcon(context, match.home.name, R.drawable.crown)
                    holder.ui.txtHomeTeam.setTypeface(null, android.graphics.Typeface.BOLD)
                    holder.ui.txtAwayTeam.text = match.away.name
                    holder.ui.txtAwayTeam.setTypeface(null, android.graphics.Typeface.NORMAL)
                } else if (match.winner == AWAY) {
                    holder.ui.txtAwayTeam.text = getSpannableWithIcon(context, match.away.name, R.drawable.crown)
                    holder.ui.txtAwayTeam.setTypeface(null, android.graphics.Typeface.BOLD)
                    holder.ui.txtHomeTeam.text = match.home.name
                    holder.ui.txtHomeTeam.setTypeface(null, android.graphics.Typeface.NORMAL)
                } else {
                    // Remove the icon if there is no winner
                    holder.ui.txtHomeTeam.text = match.home.name
                    holder.ui.txtAwayTeam.text = match.away.name
                    holder.ui.txtHomeTeam.setTypeface(null, android.graphics.Typeface.NORMAL)
                    holder.ui.txtAwayTeam.setTypeface(null, android.graphics.Typeface.NORMAL)
                }
            } else {
                // If the match is not ended, remove the winner icon and set the text to normal
                holder.ui.txtHomeTeam.text = match.home.name
                holder.ui.txtAwayTeam.text = match.away.name
                holder.ui.txtHomeTeam.setTypeface(null, android.graphics.Typeface.NORMAL)
                holder.ui.txtAwayTeam.setTypeface(null, android.graphics.Typeface.NORMAL)
            }

            holder.ui.txtHomeTeam.text = match.home.name
            holder.ui.txtAwayTeam.text = match.away.name
            holder.ui.txtStatus.text = match.status

            Log.e(FIREBASE_TAG, "Match Status: ${match.status}")
            when (match.status) {
                "New" -> {
                    holder.ui.root.setOnClickListener {
                        // Only start the activity if each team has at least 2 players
                        if (match.home.players.size < 2 || match.away.players.size < 2) {
                            // Show a message to the user
                            ToastUtils.showCustomToast(context, "Each team must have at least 2 players", true)
                            return@setOnClickListener
                        }

                        val i = Intent(holder.ui.root.context, RecordActionActivity::class.java)
                        i.putExtra(MATCH_INDEX, position)
                        startActivity(i)
                    }

                    // Set the text color to blue for "New" status
                    holder.ui.txtStatus.setTextColor(ContextCompat.getColor(holder.ui.root.context, R.color.blue))

                    //Create drawable button
                    val button: Button = holder.ui.btnEditTeam
                    val drawable = ContextCompat.getDrawable(holder.ui.root.context, R.drawable.edit_icon)
                    button.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null)

                    // Click button to move to EditTeamActivity
                    holder.ui.btnEditTeam.setOnClickListener {
                        val i = Intent(holder.ui.root.context, EditTeamActivity::class.java)
                        i.putExtra(MATCH_INDEX, position)
                        startActivity(i)
                    }
                }
                "Live" -> {
                    holder.ui.root.setOnClickListener {
                        val i = Intent(holder.ui.root.context, RecordActionActivity::class.java)
                        i.putExtra(MATCH_INDEX, position)
                        startActivity(i)
                    }

                    holder.ui.txtStatus.setTextColor(ContextCompat.getColor(holder.ui.root.context, R.color.green))

                    // Remove the button if the match is live
                    holder.ui.btnEditTeam.visibility = View.GONE
                }
                "Ended" -> {
                    holder.ui.txtStatus.setTextColor(ContextCompat.getColor(holder.ui.root.context, R.color.black))

                    // Remove the button if the match is live
                    holder.ui.btnEditTeam.visibility = View.GONE
                }
            }
        }
    }

    private fun getSpannableWithIcon(context: Context, text: String, drawableRes: Int): SpannableString {
        val spannableString = SpannableString(" $text")
        val drawable = ContextCompat.getDrawable(context, drawableRes)
        if (drawable != null) {
            val iconSize = (40 * context.resources.displayMetrics.density).toInt()
            drawable.setBounds(0, 0, iconSize, iconSize)
            val imageSpan = ImageSpan(drawable, ImageSpan.ALIGN_BOTTOM)
            Log.e(FIREBASE_TAG, "ImageSpan: $imageSpan")
            spannableString.setSpan(imageSpan, 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
        }
        return spannableString
    }


    @SuppressLint("NotifyDataSetChanged")
    override fun onResume() {
    super.onResume()

    // Fetch new data from Firestore
    val db = Firebase.firestore
    val matchCollection = db.collection("matches")

    ui.lblMatchCount.text = "Loading..."
         // Get list of matches from Firestore with status not ended
    matchCollection.get()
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
    }
}

