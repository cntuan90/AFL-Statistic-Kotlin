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

class SummaryFragment : Fragment() {
    private val viewModel: MyViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_summary, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.data.observe(viewLifecycleOwner) { newData ->
            Log.e("FIREBASE", "Data observed: ${newData}")
            // Update UI with newData
            updateMatchData(view, newData)
        }
    }

    private fun updateMatchData(view: View, match: Match) {
        updateTable(view, match)
    }

    private fun updateTable(view: View, match: Match) {
        val tableLayoutSummary = view.findViewById<TableLayout>(R.id.tableSummary)
        tableLayoutSummary?.removeAllViews()

        // Create Header Row
        val tableRowSummaryHeader = TableRow(this.context)
        val numberTextHeader = TextView(requireContext()).apply {
            text = "#"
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

        val kickTextHeader = TextView(requireContext()).apply {
            text = "Kick"
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 22f
            setPadding(8, 8, 8, 8)
            setTypeface(null, Typeface.BOLD)
        }

        val handTextHeader = TextView(requireContext()).apply {
            text = "Hand"
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 22f
            setPadding(8, 8, 8, 8)
            setTypeface(null, Typeface.BOLD)
        }

        val markTextHeader = TextView(requireContext()).apply {
            text = "Mark"
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 22f
            setPadding(8, 8, 8, 8)
            setTypeface(null, Typeface.BOLD)
        }

        val tackleTextHeader = TextView(requireContext()).apply {
            text = "Tackle"
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 22f
            setPadding(8, 8, 8, 8)
            setTypeface(null, Typeface.BOLD)
        }

        val goalAndBehindTextHeader = TextView(requireContext()).apply {
            text = "G.B"
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 22f
            setPadding(8, 8, 8, 8)
            setTypeface(null, Typeface.BOLD)
        }

        tableRowSummaryHeader.addView(numberTextHeader)
        tableRowSummaryHeader.addView(playerNameTextHeader)
        tableRowSummaryHeader.addView(teamNameTextHeader)
        tableRowSummaryHeader.addView(kickTextHeader)
        tableRowSummaryHeader.addView(handTextHeader)
        tableRowSummaryHeader.addView(markTextHeader)
        tableRowSummaryHeader.addView(tackleTextHeader)
        tableRowSummaryHeader.addView(goalAndBehindTextHeader)

        tableLayoutSummary?.addView(tableRowSummaryHeader)

        Log.e("FIREBASE", "TableLayout with id 'tableSummary' found $tableLayoutSummary")
        if (tableLayoutSummary == null) {
            Log.e("FIREBASE", "TableLayout with id 'tableSummary' not found")
            return
        }

        val homePlayerActions = match.home.actions
        val awayPlayerActions = match.away.actions
        val processedPositions = mutableSetOf<Int>()

        Log.e("FIREBASE", "Home Player Actions: $homePlayerActions")

        for (i in homePlayerActions) {
            if (!processedPositions.contains(i.positionNumber)) {
                addTableRowActionsSummary(view, i, homePlayerActions)
                processedPositions.add(i.positionNumber)
            }
        }
        for (i in awayPlayerActions) {
            if (!processedPositions.contains(i.positionNumber)) {
                addTableRowActionsSummary(view, i, awayPlayerActions)
                processedPositions.add(i.positionNumber)
            }
        }
    }

    private fun addTableRowActionsSummary(view: View, action: Action, listOfActions: MutableList<Action>) {
        val tableLayoutSummary = view.findViewById<TableLayout>(R.id.tableSummary)
        if (tableLayoutSummary == null) {
            Log.e("ERROR", "TableLayout with id 'tableSummary' not found")
            return
        }
        Log.d("FIREBASE", "TableLayout with id 'tableSummary' found")

        val tableRowSummary = TableRow(this.context)

        val pNumber = action.positionNumber

        val kickScores = listOfActions.count { it.positionNumber == pNumber && it.action == "kick" }
        val handScores = listOfActions.count { it.positionNumber == pNumber && it.action == "hand" }
        val markScores = listOfActions.count { it.positionNumber == pNumber && it.action == "mark" }
        val tackleScores = listOfActions.count { it.positionNumber == pNumber && it.action == "tackle" }
        val goalScores = listOfActions.count { it.positionNumber == pNumber && it.action == "goal" }
        val behindScores = listOfActions.count { it.positionNumber == pNumber && it.action == "behind" }
        val playerName = action.playerName
        val teamName = action.actionTeam

        val pNumberText = TextView(requireContext()).apply {
            text = pNumber.toString()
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

        val kickText = TextView(requireContext()).apply {
            text = kickScores.toString()
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            width = 90
            textAlignment = View.TEXT_ALIGNMENT_TEXT_END
            setPadding(8, 8, 8, 8)
        }

        val handText = TextView(requireContext()).apply {
            text = handScores.toString()
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            width = 90
            textAlignment = View.TEXT_ALIGNMENT_TEXT_END
            setPadding(8, 8, 8, 8)
        }

        val markText = TextView(requireContext()).apply {
            text = markScores.toString()
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            width = 90
            textAlignment = View.TEXT_ALIGNMENT_TEXT_END
            setPadding(8, 8, 8, 8)
        }

        val tackleText = TextView(requireContext()).apply {
            text = tackleScores.toString()
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            width = 90
            textAlignment = View.TEXT_ALIGNMENT_TEXT_END
            setPadding(8, 8, 8, 8)
        }

        val goalAndBehindText = TextView(requireContext()).apply {
            text = "${goalScores} . ${behindScores}"
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 20f
            width = 90
            textAlignment = View.TEXT_ALIGNMENT_TEXT_END
            setPadding(8, 8, 8, 8)
        }

        tableRowSummary.addView(pNumberText)
        tableRowSummary.addView(playerNameText)
        tableRowSummary.addView(teamNameText)
        tableRowSummary.addView(kickText)
        tableRowSummary.addView(handText)
        tableRowSummary.addView(markText)
        tableRowSummary.addView(tackleText)
        tableRowSummary.addView(goalAndBehindText)

        // Set onClickListener for the TableRow a get the match ID
        tableRowSummary.setOnClickListener {
            // Start the StatsComparisonActivity and pass the match ID
            val i = Intent(this.context, ImageActivity::class.java)
            i.putExtra(MATCH_INDEX, selectedSpinnerPosition)
            i.putExtra(PLAYER_INDEX, action.positionNumber)
            i.putExtra(PLAYER_TEAM, action.actionTeam)
            startActivity(i)
        }

        Log.e("FIREBASE", "Adding row to table: $tableRowSummary")
        tableLayoutSummary.addView(tableRowSummary)
    }
}
