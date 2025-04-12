package au.edu.utas.kit305.tutorial05

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import au.edu.utas.kit305.tutorial05.databinding.ActivityListTeamPlayerBinding

class ListTeamPlayerActivity : AppCompatActivity() {
    private lateinit var ui : ActivityListTeamPlayerBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityListTeamPlayerBinding.inflate(layoutInflater)
        setContentView(ui.root)
    }
}