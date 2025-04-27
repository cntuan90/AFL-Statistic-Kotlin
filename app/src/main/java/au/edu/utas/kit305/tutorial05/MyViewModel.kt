import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import au.edu.utas.kit305.tutorial05.Match

class MyViewModel : ViewModel() {
    private val _data = MutableLiveData<Match>()
    val data: MutableLiveData<Match> = _data

    fun updateData(newData: Match) {
        Log.e("FIREBASE", "Data updated in ViewModel: ${newData}")
        _data.value = newData
    }
}
