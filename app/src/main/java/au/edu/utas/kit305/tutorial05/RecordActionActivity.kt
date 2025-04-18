package au.edu.utas.kit305.tutorial05

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import au.edu.utas.kit305.tutorial05.databinding.ActivityRecordActionBinding
import au.edu.utas.kit305.tutorial05.databinding.ActivityListTeamPlayerBinding
import java.util.Locale

class RecordActionActivity : AppCompatActivity() {
    private lateinit var ui : ActivityRecordActionBinding
    private var selectedPositionHomeTeam = RecyclerView.NO_POSITION

    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityRecordActionBinding.inflate(layoutInflater)
        setContentView(ui.root)

        // get the match object using id from intent
        val matchID = intent.getIntExtra(MATCH_INDEX, -1)

        // Set LayoutManager for RecyclerView
        ui.myHomePlayerActionPage.layoutManager = LinearLayoutManager(this)
        ui.myAwayPlayerActionPage.layoutManager = LinearLayoutManager(this)
        ui.myHomePlayerActionPage.adapter = HomeTeamAdapter(matchID, players = items[matchID].home.players)
        ui.myAwayPlayerActionPage.adapter = AwayTeamAdapter(matchID, players = items[matchID].away.players)

        ui.btnKick.setOnClickListener {
            // Create a new action
        }
    }

    // Create Home Team Holder to hold the home team players
    inner class HomeTeamHolder(var ui: ActivityListTeamPlayerBinding) : RecyclerView.ViewHolder(ui.root)

    inner class HomeTeamAdapter(private val matchID: Int, private val players: MutableList<Player>) : RecyclerView.Adapter<HomeTeamHolder>() {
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
            // Format the position number according to locale settings
            holder.ui.txtPositionNumber.text = String.format(Locale.getDefault(), "%d", player.positionNumber)

            // Disable and make the delete button invisible
            val button: Button = holder.ui.btnDeletePlayer
            button.isEnabled = false
            button.visibility = Button.GONE

            // Set the background color based on the selected position
            if (position == selectedPositionHomeTeam) {
                 holder.ui.root.setBackgroundColor(ContextCompat.getColor(holder.ui.root.context, R.color.green))
            } else {
                 holder.ui.root.setBackgroundColor(ContextCompat.getColor(holder.ui.root.context, R.color.bg_color))
            }

            // Click row to select player and paint the row selected
            holder.ui.root.setOnClickListener {
                 // Update the selected position
                 val previousPosition = selectedPositionHomeTeam
                 selectedPositionHomeTeam = position

                 // Notify the adapter to refresh the UI
                 notifyItemChanged(previousPosition)
                 notifyItemChanged(position)
                 Log.e("TAG", "Selected position: $selectedPositionHomeTeam")
            }

        }
    }

    // Create Home Team Holder to hold the home team players
    inner class AwayTeamHolder(var ui: ActivityListTeamPlayerBinding) : RecyclerView.ViewHolder(ui.root)

    inner class AwayTeamAdapter(private val matchID: Int, private val players: MutableList<Player>) : RecyclerView.Adapter<AwayTeamHolder>() {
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
            // Format the position number according to locale settings
            holder.ui.txtPositionNumber.text = String.format(Locale.getDefault(), "%d", player.positionNumber)

            // Disable and make the delete button invisible
            val button: Button = holder.ui.btnDeletePlayer
            button.isEnabled = false
            button.visibility = Button.GONE

            // Click row to select player and paint the row selected
            holder.ui.root.setOnClickListener {
                //
            }
        }

    }

    override fun onResume() {
        super.onResume()

        ui.myHomePlayerActionPage.adapter?.notifyDataSetChanged() //without a more complicated set-up, we can't be more specific than "dataset changed"
        ui.myAwayPlayerActionPage.adapter?.notifyDataSetChanged() //without a more complicated set-up, we can't be more specific than "dataset changed"
    }
}