package au.edu.utas.kit305.tutorial05

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import au.edu.utas.kit305.tutorial05.R

object ToastUtils {
    fun showCustomToast(context: Context, message: String, isWarning: Boolean = false) {
        val inflater = LayoutInflater.from(context)
        val layout: View = inflater.inflate(R.layout.custom_toast, null)

        val text: TextView = layout.findViewById(R.id.toast_text)
        text.text = message

        val backgroundColor = if (isWarning) {
            ContextCompat.getColor(context, android.R.color.holo_red_light)
        } else {
            ContextCompat.getColor(context, android.R.color.holo_green_light)
        }
        layout.setBackgroundColor(backgroundColor)

        val toast = Toast(context)
        toast.duration = Toast.LENGTH_SHORT
        toast.view = layout
        toast.setGravity(Gravity.TOP or Gravity.END, 0, 0)
        toast.show()
    }
}
