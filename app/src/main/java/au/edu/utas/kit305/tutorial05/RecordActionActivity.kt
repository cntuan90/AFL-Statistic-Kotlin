package au.edu.utas.kit305.tutorial05

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import au.edu.utas.kit305.tutorial05.databinding.ActivityRecordActionBinding

class RecordActionActivity : AppCompatActivity() {
    private lateinit var ui : ActivityRecordActionBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityRecordActionBinding.inflate(layoutInflater)
        setContentView(ui.root)

    }
}