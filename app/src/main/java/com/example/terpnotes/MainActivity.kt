package com.example.terpnotes

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.terpnotes.model.ClassPreferences
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.terpnotes.controller.ClassNotesActivity
import com.example.terpnotes.controller.UploadActivity
import com.example.terpnotes.databinding.ActivityMainBinding
import com.example.terpnotes.view.padForSystemBars
import com.example.terpnotes.view.setUp
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.example.terpnotes.model.UserSession
import com.example.terpnotes.model.LocalUserData

class MainActivity : AppCompatActivity() {
    private lateinit var binding : ActivityMainBinding
    private lateinit var preferences : ClassPreferences
    private lateinit var adView : AdView
    private var availableClasses : Array<String> = arrayOf(
        "CMSC131",
        "CMSC216",
        "CMSC250",
        "CMSC424",
        "CMSC436",
        "CMSC451"
    )
    private var uploadGoal : Int = 20

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))

        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        preferences = ClassPreferences(this)
        binding.topBar.root.padForSystemBars(top = true)

        binding.bottomBar.homeButton.isSelected = true
        binding.bottomBar.setUp({}, { openUploadPage() })

        loadTestBanner()

    }

    fun openUploadPage( ) {
        var intent : Intent = Intent(this, UploadActivity::class.java)
        startActivity(intent)
    }

    fun updateView() {
        var session : UserSession = UserSession(this)
        var localData : LocalUserData = LocalUserData(this)
        var email : String = session.getEmail()
        var count : Int = localData.getUploadCount(email)

        binding.uploadCount.text = "" + count + " / " + uploadGoal
        binding.uploadProgress.max = uploadGoal

        if(count > uploadGoal) {
            binding.uploadProgress.progress = uploadGoal
        } else {
            binding.uploadProgress.progress = count
        }
        showClasses()
    }

    fun showClasses( ) {
        binding.classesGrid.removeAllViews()

        var classes : ArrayList<String> = preferences.getClasses()
        classes.add( "+ Add Class" )

        var index : Int = 0

        while( index < classes.size) {
            var row : LinearLayout = LinearLayout( this )
            row.orientation = LinearLayout.HORIZONTAL

            var rowParams : LinearLayout.LayoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)

            rowParams.bottomMargin = resources.getDimensionPixelSize(
                R.dimen.class_card_spacing
            )

            addClassTile( row, classes[index] )

            if( index + 1 < classes.size ) {
                addClassTile( row, classes[index + 1] )
            } else {
                // Empty space keeps the first tile half width
                var empty : View = View( this )
                var emptyParams : LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, resources.getDimensionPixelSize(
                    R.dimen.class_card_height
                ),1f)
                emptyParams.setMargins( 6, 0, 6, 0 )
                row.addView( empty, emptyParams)
            }

            binding.classesGrid.addView(row, rowParams)
            index += 2
        }
    }

    fun addClassTile(row : LinearLayout, code : String) {
        var card : View = layoutInflater.inflate(R.layout.item_class_card, row, false)
        var className : TextView = card.findViewById<TextView>(R.id.className)
        className.text = code

        // Give all tiles equal width
        var params : LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, resources.getDimensionPixelSize(R.dimen.class_card_height), 1f)
        var margin : Int = resources
            .getDimensionPixelSize(
                R.dimen.class_card_inner_spacing
            )
        params.setMargins( margin, 0, margin, 0 )

        if( code == "+ Add Class" ) {
            card.setBackgroundResource(R.drawable.bg_add_class_card)
            className.setTextColor(getColor( R.color.terp_maroon ))

            card.setOnClickListener {
                showAddClassDialog()
            }
        } else {
            card.setOnClickListener {
                openClass(code)
            }
            card.setOnLongClickListener {
                removeClassDialog(code)
                true
            }
        }
        row.addView(card, params)
    }

    fun showAddClassDialog( ) {
        var selected : ArrayList<String> = preferences.getClasses()

        var choices : ArrayList<String> = ArrayList<String>()

        for(code in availableClasses) {
            if( !selected.contains(code) ) {
                choices.add(code)
            }
        }
        if(choices.size == 0) {
            Toast.makeText(this, "All available classes are selected", Toast.LENGTH_SHORT).show()
            return
        }

        var builder : AlertDialog.Builder = AlertDialog.Builder( this )

        builder.setTitle( "Add a Class" )
        builder.setItems(choices.toTypedArray()) { dialog, which ->
            preferences.addClass( choices[which] )
            updateView()
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    fun removeClassDialog( code : String ) {
        var builder : AlertDialog.Builder = AlertDialog.Builder( this )

        builder.setTitle( "Remove " + code + "?" )

        builder.setPositiveButton("Remove") { dialog, which ->
            preferences.removeClass( code )
            updateView()
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    fun openClass( code : String ) {
        startActivity(
            Intent(this, ClassNotesActivity::class.java)
                .putExtra(ClassNotesActivity.EXTRA_CLASS_CODE, code)
        )
    }

    fun loadTestBanner( ) {
        Thread { MobileAds.initialize(applicationContext) { } }.start()

        adView = AdView( this )
        adView.adUnitId = "ca-app-pub-3940256099942544/6300978111"
        adView.setAdSize(AdSize.BANNER)
        binding.adContainer.addView( adView )

        var builder : AdRequest.Builder = AdRequest.Builder()
        var request : AdRequest = builder.build()

        adView.loadAd(request)
    }

    override fun onStart( ) {
        super.onStart()
        if( ::preferences.isInitialized ) {
            updateView()
        }
    }

    override fun onResume( ) {
        super.onResume()
        if( ::adView.isInitialized ) {
            adView.resume()
        }
    }

    override fun onPause( ) {
        if( ::adView.isInitialized ) {
            adView.pause()
        }
        super.onPause()
    }

    override fun onDestroy( ) {
        if( ::adView.isInitialized ) {
            adView.destroy()
        }
        super.onDestroy()
    }

    companion object {
        private var openedTestScreen = false   // TEMPORARY
    }
}