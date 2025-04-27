// SummaryFragment.kt
package au.edu.utas.kit305.tutorial05

import MyViewModel
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels

class TimelineFragment : Fragment() {
    private val viewModelTimeline: MyViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_timeline, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModelTimeline.data.observe(viewLifecycleOwner) { newData ->
            Log.e("FIREBASE", "Data observed: ${newData}")
            // Update UI with newData
            updateMatchData(view, newData)
        }
    }

    private fun updateMatchData(view: View, match: Match) {
        updateTable(view, match)
    }

    private fun updateTable(view: View, match: Match) {
        val tableLayoutTimeline = view.findViewById<TableLayout>(R.id.tableTimeline)
        tableLayoutTimeline?.removeAllViews()

        // Create Header Row
        val tableRowTimelineHeader = TableRow(this.context)
        val numberTextHeader = TextView(requireContext()).apply {
            text = "#"
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 22f
            setPadding(8, 8, 8, 8)
            setTypeface(null, Typeface.BOLD)
        }

        val timeTextHeader = TextView(requireContext()).apply {
            text = "Timestamp"
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 22f
            setPadding(8, 8, 8, 8)
            setTypeface(null, Typeface.BOLD)
        }

        val quarterTextHeader = TextView(requireContext()).apply {
            text = "Quarter"
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 22f
            setPadding(8, 8, 8, 8)
            setTypeface(null, Typeface.BOLD)
        }

        val playerNameTextHeader = TextView(requireContext()).apply {
            text = "Player Name"
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 22f
            setPadding(8, 8, 8, 8)
            setTypeface(null, Typeface.BOLD)
        }

        val teamNameTextHeader = TextView(requireContext()).apply {
            text = "Team Name"
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 22f
            setPadding(8, 8, 8, 8)
            setTypeface(null, Typeface.BOLD)
        }

        val actionTextHeader = TextView(requireContext()).apply {
            text = "Kick"
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 22f
            setPadding(8, 8, 8, 8)
            setTypeface(null, Typeface.BOLD)
        }

        tableRowTimelineHeader.addView(numberTextHeader)
        tableRowTimelineHeader.addView(timeTextHeader)
        tableRowTimelineHeader.addView(quarterTextHeader)
        tableRowTimelineHeader.addView(playerNameTextHeader)
        tableRowTimelineHeader.addView(teamNameTextHeader)
        tableRowTimelineHeader.addView(actionTextHeader)

        tableLayoutTimeline?.addView(tableRowTimelineHeader)

        Log.e("FIREBASE", "TableLayout with id 'tableTimeline' found $tableLayoutTimeline")
        if (tableLayoutTimeline == null) {
            Log.e("FIREBASE", "TableLayout with id 'tableTimeline' not found")
            return
        }

        val homePlayerActions = match.home.actions
        val awayPlayerActions = match.away.actions

        Log.e("FIREBASE", "Home Player Actions: $homePlayerActions")

        for (i in homePlayerActions) {
            addTableRowActionsTimeline(view, i, tableLayoutTimeline)
        }
        for (i in awayPlayerActions) {
            addTableRowActionsTimeline(view, i, tableLayoutTimeline)
        }
    }

    private fun addTableRowActionsTimeline(view: View, action: Action, tableLayoutTimeline: TableLayout) {
        Log.d("FIREBASE", "TableLayout with id 'tableTimeline' found")

        val tableRowTimeline = TableRow(this.context)

        val pNumber = action.positionNumber
        val time = action.time
        val quarter = if (action.actionQuarter < 4) {
            "Q${action.actionQuarter}"
        } else {
            "Final"
        }
        val playerName = action.playerName
        val teamName = action.actionTeam
        val actionName = action.action

        val pNumberText = TextView(requireContext()).apply {
            text = pNumber.toString()
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            width = 40
            setPadding(8, 8, 8, 8)
        }

        val timeText = TextView(requireContext()).apply {
            text = time
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            width = 40
            setPadding(8, 8, 8, 8)
        }

        val quarterText = TextView(requireContext()).apply {
            text = quarter
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            width = 40
            setPadding(8, 8, 8, 8)
        }

        val playerNameText = TextView(requireContext()).apply {
            text = playerName
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            width = 150
            setPadding(8, 8, 8, 8)
        }

        val teamNameText = TextView(requireContext()).apply {
            text = teamName
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            width = 200
            setPadding(8, 8, 8, 8)
        }

        val actionText = TextView(requireContext()).apply {
            text = actionName
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            width = 90
            textAlignment = View.TEXT_ALIGNMENT_TEXT_END
            setPadding(8, 8, 8, 8)
        }

        tableRowTimeline.addView(pNumberText)
        tableRowTimeline.addView(timeText)
        tableRowTimeline.addView(quarterText)
        tableRowTimeline.addView(playerNameText)
        tableRowTimeline.addView(teamNameText)
        tableRowTimeline.addView(actionText)

        // Set onClickListener for the TableRow a get the match ID
        tableRowTimeline.setOnClickListener {
            // Start the StatsComparisonActivity and pass the match ID
            val i = Intent(this.context, ImageActivity::class.java)
            i.putExtra(MATCH_INDEX, selectedSpinnerPosition)
            i.putExtra(PLAYER_INDEX, action.positionNumber)
            i.putExtra(PLAYER_TEAM, action.actionTeam)
            startActivity(i)
        }

        Log.e("FIREBASE", "Adding row to table: $tableRowTimeline")
        tableLayoutTimeline.addView(tableRowTimeline)
    }
}
