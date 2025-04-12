package au.edu.utas.kit305.tutorial05


import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import androidx.appcompat.app.AlertDialog

class MyDialogFragment : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return AlertDialog.Builder(requireActivity())
        .setTitle("My Modal")
        .setMessage("This is a modal dialog.")
        .setPositiveButton("OK") { dialog, _ ->
            dialog.dismiss()
            }
        .create()
        }
}
