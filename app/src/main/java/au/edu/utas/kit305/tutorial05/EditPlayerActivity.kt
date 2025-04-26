package au.edu.utas.kit305.tutorial05

import android.Manifest
import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import au.edu.utas.kit305.tutorial05.databinding.ActivityEditPlayerBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import android.util.Base64
import java.io.ByteArrayOutputStream

class EditPlayerActivity : AppCompatActivity() {
    private lateinit var ui : ActivityEditPlayerBinding
    //step 6, part 3
    private lateinit var currentPhotoPath: String

    // Register the activity result launcher
    private val getImageResult = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
                ui.imgPlayer.setImageURI(uri)
            } else {
                Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show()
            }
        }

    //step 5
    private val getPermissionResult = registerForActivityResult(ActivityResultContracts.RequestPermission()) { result : Boolean ->
        if (result) {
            // Permission is granted.
            takeAPicture()
        } else {
            Toast.makeText(this, "Cannot access camera, permission denied", Toast.LENGTH_LONG).show()
        }
    }

    //step 6, part 2
    private val getCameraResult = registerForActivityResult(ActivityResultContracts.TakePicture()) { result: Boolean  ->
        //step 7, part 1
        if (result)
        {
            setPic(ui.imgPlayer)
        }
    }

    private fun compressAndConvertToBase64(imagePath: String): String {
        // Decode the image file to a Bitmap
        val bitmap = BitmapFactory.decodeFile(imagePath)

        // Compress the Bitmap
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream) // Adjust the quality as needed
        val byteArray = outputStream.toByteArray()

        // Convert the compressed image to Base64
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }


    private fun decodeBase64ToBitmap(base64Str: String): Bitmap? {
        return try {
                val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
            } catch (e: IllegalArgumentException) {
                null
            }
    }


    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityEditPlayerBinding.inflate(layoutInflater)
        setContentView(ui.root)

        ui.btnCamera.setOnClickListener {
            requestToTakeAPicture()
        }

        val teamArray = resources.getStringArray(R.array.team_array)
        // Create an ArrayAdapter using the string array and a default spinner layout
        val teamAdapter = ArrayAdapter(this, R.layout.spinner_item, teamArray)
        // Specify the layout to use when the list of choices appears
        val teamSpinner: Spinner = findViewById(R.id.teamSpinner)
        // Apply the adapter to the spinner
        teamSpinner.adapter = teamAdapter

        // Get the match object using id from intent
        val matchID = intent.getIntExtra(MATCH_INDEX, -1)
        // Get player object using id from intent
        val playerIndex = intent.getIntExtra(PLAYER_INDEX, -1)
        // Get team object using id from intent
        val team = intent.getStringExtra(PLAYER_TEAM)

        // Lock the spinner to the team selected if team is not null
        if (team != null) {
            // Update title to Edit Player
            ui.txtEditPlayer.text = "EDIT PLAYER"

            // Set the spinner to the team selected
            if (team == HOME) {
                teamSpinner.setSelection(teamAdapter.getPosition(HOME))

                // Check if the image is empty
                if (items[matchID].home.players[playerIndex].image.isNotEmpty()) {
                    // Decode the image from Base64 and set it to the ImageView
                    val bitmap = decodeBase64ToBitmap(items[matchID].home.players[playerIndex].image)
                    // Check bitmap null
                    if (bitmap != null) {
                        ui.imgPlayer.setImageBitmap(bitmap)
                    }
                }

                // Set the player name and position number from the player object
                ui.txtPlayerName.setText(items[matchID].home.players[playerIndex].playerName)
                // Format the position number according to locale settings
                ui.txtPositionNumber.setText(String.format(Locale.getDefault(), "%d", items[matchID].home.players[playerIndex].positionNumber))
            } else if (team == AWAY) {
                teamSpinner.setSelection(teamAdapter.getPosition(AWAY))

                ui.txtPlayerName.setText(items[matchID].away.players[playerIndex].playerName)
                // Format the position number according to locale settings
                ui.txtPositionNumber.setText(String.format(Locale.getDefault(), "%d", items[matchID].away.players[playerIndex].positionNumber))
            }
            // Disable the spinner if team is not null
            teamSpinner.isEnabled = false
        } else {
            // Update title to Add Player
            ui.txtEditPlayer.text = "ADD PLAYER"
            teamSpinner.setSelection(teamAdapter.getPosition(HOME))
            teamSpinner.isEnabled = true
        }

        val matchObject = items[matchID]
        val db = Firebase.firestore
        val matchesCollection = db.collection("matches")

        ui.btnSave.setOnClickListener {
            val playerName = ui.txtPlayerName.text.toString()
            val selectedTeam = teamSpinner.selectedItem.toString()
            Log.e("FIREBASE_TAG", "currentPhotoPath: $currentPhotoPath")

//             Convert the image to Base64 Check if the image is empty
            if (currentPhotoPath.isEmpty()) {
                Log.e(FIREBASE_TAG, "Image: No image selected")
            } else {
                Log.e(FIREBASE_TAG, "Image: Image selected")
            }
            val image = compressAndConvertToBase64(currentPhotoPath)
            Log.e("FIREBASE_TAG", "Image: $image")

            // Check if the position number already exists in the team except for the current player
            val positionNumberExists = if (selectedTeam == HOME) {
                Log.e(FIREBASE_TAG, "Home Team: ${ui.txtPositionNumber.text.toString().toInt()}")
//                matchObject.home.players.any { it.positionNumber == ui.txtPositionNumber.text.toString().toInt()}
                matchObject.home.players.any { it.positionNumber == ui.txtPositionNumber.text.toString().toInt() && it != matchObject.home.players[playerIndex] }
            } else if (selectedTeam == AWAY) {
//                matchObject.away.players.any { it.positionNumber == ui.txtPositionNumber.text.toString().toInt()}
                matchObject.away.players.any { it.positionNumber == ui.txtPositionNumber.text.toString().toInt() && it != matchObject.away.players[playerIndex] }
            } else {
                false
            }

            Log.e(FIREBASE_TAG, "Position Number Exists: $positionNumberExists")

            // Check empty field and convert to int by if statement
            val positionNumber = if (ui.txtPositionNumber.text.toString().isEmpty()) {
                -1
            } else {
                ui.txtPositionNumber.text.toString().toInt()
            }

            // Check user input
            if (playerName.isEmpty()) {
                ui.txtPlayerName.error = "This field is required"
                ToastUtils.showCustomToast(this, "Please enter the home team name", true)
            } else if (positionNumber < 0) {
                ui.txtPositionNumber.error = "This field is required"
                ToastUtils.showCustomToast(this, "Please enter the away team name", true)
            } else if (positionNumberExists) {
                ui.txtPositionNumber.error = "This position number already exists in the team"
                ToastUtils.showCustomToast(this, "This position number already exists in the team", true)
            } else {
                // Check condition to add new player or update player based on team variable
                if (team != null) { // if team is not null, update the player
                    if (team == HOME) {
                        // Update the player object with new values
                        matchObject.home.players[playerIndex].playerName = playerName
                        matchObject.home.players[playerIndex].positionNumber = positionNumber
                        matchObject.home.players[playerIndex].image = image

                        matchesCollection.document(matchObject.id!!)
                            .update("home.players", matchObject.home.players)
                            .addOnSuccessListener {
                                Log.d(FIREBASE_TAG, "Successfully updated home team players")
                                finish()
                            }
                    } else if (team == AWAY) {
                        // Update the player object with new values
                        matchObject.away.players[playerIndex].playerName = playerName
                        matchObject.away.players[playerIndex].positionNumber = positionNumber
                        matchObject.away.players[playerIndex].image = image

                        matchesCollection.document(matchObject.id!!)
                            .update("away.players", matchObject.away.players)
                            .addOnSuccessListener {
                                Log.d(FIREBASE_TAG, "Successfully updated away team players")
                                finish()
                            }
                    }
                } else { // if team is null, add the player
                    // Add new player to list of Player in home's players
                    val player = Player()
                    player.playerName = playerName
                    player.positionNumber = positionNumber
                    player.image = image

                    // Add player to team based on spinner selection
                    if (selectedTeam == HOME) {
                        matchObject.home.players.add(player)
                    } else if (selectedTeam == AWAY) {
                        matchObject.away.players.add(player)
                    }

                    matchesCollection.document(matchObject.id!!)
                        .set(matchObject)
                        .addOnSuccessListener {
                            Log.d(FIREBASE_TAG, "Successfully updated match ${matchObject.id}")
                            // return to the list
                            finish()
                        }
                        .addOnFailureListener { exception ->
                            Log.e(FIREBASE_TAG, "Error adding document", exception)
                        }
                }

            }
        }
    }


    //step 4
    @RequiresApi(Build.VERSION_CODES.M)
    private fun requestToTakeAPicture()
    {
        getPermissionResult.launch(Manifest.permission.CAMERA)
    }

    //step 6, part 1
    private fun takeAPicture() {
            val options = arrayOf("Take Photo", "Choose from Gallery")
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Select Option")
            builder.setItems(options) { dialog, which ->
                when (which) {
                        0 -> launchCamera()
                        1 -> selectImageFromGallery()
                    }
                }
            builder.show()
        }

    private fun launchCamera() {
            val photoFile: File = createImageFile()
            val photoURI: Uri = FileProvider.getUriForFile(
            this,
            "com.example.week05camera",
            photoFile
            )
            getCameraResult.launch(photoURI)
        }

    private fun selectImageFromGallery() {
            getImageResult.launch("image/*")
        }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        // Create an image file name
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
        val storageDir: File = getExternalFilesDir(Environment.DIRECTORY_PICTURES)!!
        return File.createTempFile(
            "JPEG_${timeStamp}_", /* prefix */
            ".jpg", /* suffix */
            storageDir /* directory */
        ).apply {
            // Save a file: path for use with ACTION_VIEW intents
            currentPhotoPath = absolutePath
        }
    }

    //step 7, part 2
    private fun setPic(imageView: ImageView) {
        // Get the dimensions of the View
        val targetW: Int = imageView.measuredWidth
        val targetH: Int = imageView.measuredHeight

        val bmOptions = BitmapFactory.Options().apply {
            // Get the dimensions of the bitmap
            inJustDecodeBounds = true

            BitmapFactory.decodeFile(currentPhotoPath, this)

            val photoW: Int = outWidth
            val photoH: Int = outHeight

            // Determine how much to scale down the image
            val scaleFactor: Int = max(1, min(photoW / targetW, photoH / targetH))

            // Decode the image file into a Bitmap sized to fill the View
            inJustDecodeBounds = false
            inSampleSize = scaleFactor
        }
        BitmapFactory.decodeFile(currentPhotoPath, bmOptions)?.also { bitmap ->
            val rotatedBitmap = rotateBitmapIfRequired(bitmap, currentPhotoPath)
            imageView.setImageBitmap(rotatedBitmap)
        }
    }

    // Rotate the bitmap if required
    private fun rotateBitmapIfRequired(bitmap: Bitmap, photoPath: String): Bitmap {
        val exif: ExifInterface
        try {
            exif = ExifInterface(photoPath)
            } catch (e: IOException) {
            e.printStackTrace()
            return bitmap
            }

        val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED)
        return when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> rotateBitmap(bitmap, 90)
            ExifInterface.ORIENTATION_ROTATE_180 -> rotateBitmap(bitmap, 180)
            ExifInterface.ORIENTATION_ROTATE_270 -> rotateBitmap(bitmap, 270)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> flipBitmap(bitmap, true, false)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> flipBitmap(bitmap, false, true)
            else -> bitmap
            }
    }

    private fun rotateBitmap(bitmap: Bitmap, degrees: Int): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun flipBitmap(bitmap: Bitmap, horizontal: Boolean, vertical: Boolean): Bitmap {
        val matrix = Matrix().apply { postScale(if (horizontal) -1f else 1f, if (vertical) -1f else 1f) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}