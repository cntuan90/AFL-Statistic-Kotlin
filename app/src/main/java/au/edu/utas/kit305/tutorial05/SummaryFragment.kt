package au.edu.utas.kit305.tutorial05

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.fragment.app.Fragment

class SummaryFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_summary, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Take position number as anchor (unique number) to get the player actions, calculate the score and show on UI
        if (matchOnTable.isNotEmpty()) {
            match = matchOnTable[0]
        } else {
            match = endedMatches[0]
        }

        val homePlayerActions = match.home.actions
        val awayPlayerActions = match.away.actions
        // Set to keep track of processed position numbers
        val processedPositions = mutableSetOf<Int>()

        // Loop through the home and away player actions to get the position number
        Log.e("FIREBASE", "Home Player Actions: ${homePlayerActions.size}")
        Log.e("FIREBASE", "Away Player Actions: ${awayPlayerActions.size}")
        for (i in homePlayerActions) {
            if (!processedPositions.contains(i.positionNumber)) {
                Log.e("FIREBASE", "Home Player Actions: ${i.playerName} (${i.positionNumber})")
                addTableRowActionsSummary(view, i, homePlayerActions)
                processedPositions.add(i.positionNumber)
            }
        }
        for (i in awayPlayerActions) {
            if (!processedPositions.contains(i.positionNumber)) {
                Log.e("FIREBASE", "Away Player Actions: ${i.playerName} (${i.positionNumber})")
                addTableRowActionsSummary(view, i, awayPlayerActions)
                processedPositions.add(i.positionNumber)
            }
        }
    }

    private fun addTableRowActionsSummary(view: View, action: Action, listOfActions: MutableList<Action>) {
        /*
        * Add table layout to the summary activity
        * */
        val tableLayoutSummary = view.findViewById<TableLayout>(R.id.tableSummary)
        if (tableLayoutSummary == null) {
            Log.e("ERROR", "TableLayout with id 'tableSummary' not found")
            return
        }
        Log.e("FIREBASE", "TableLayout with id 'tableSummary' found")

        val tableRowSummary = TableRow(requireContext())

        val pNumber = action.positionNumber

        // Count number of kick based on the player position number
        val kickScores = listOfActions.count { it.positionNumber == pNumber && it.action == "kick" }
        val handScores = listOfActions.count { it.positionNumber == pNumber && it.action == "hand" }
        val markScores = listOfActions.count { it.positionNumber == pNumber && it.action == "mark" }
        val tackleScores = listOfActions.count { it.positionNumber == pNumber && it.action == "tackle" }
        val goalScores = listOfActions.count { it.positionNumber == pNumber && it.action == "goal" }
        val behindScores = listOfActions.count { it.positionNumber == pNumber && it.action == "behind" }
        val playerName = action.playerName
        val teamName = action.actionTeam

        Log.e("FIREBASE", "Player Name: $playerName")
        Log.e("FIREBASE", "Team Name: $teamName")
        Log.e("FIREBASE", "Kick Scores: $kickScores")
        Log.e("FIREBASE", "Hand Scores: $handScores")
        Log.e("FIREBASE", "Mark Scores: $markScores")
        Log.e("FIREBASE", "Tackle Scores: $tackleScores")
        Log.e("FIREBASE", "Goal Scores: $goalScores")
        Log.e("FIREBASE", "Behind Scores: $behindScores")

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
            // set the content to end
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

        Log.e("FIREBASE", "Kick: $kickScores, Hand: $handScores, Mark: $markScores, Tackle: $tackleScores, Goal: $goalScores, Behind: $behindScores")
        tableLayoutSummary.addView(tableRowSummary)
    }
}
