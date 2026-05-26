package com.rajingangadharan.covid19india

import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.viewModels // Added
import androidx.appcompat.app.ActionBar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
// Removed Volley imports
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView
import com.razerdp.widget.animatedpieview.AnimatedPieView
import com.razerdp.widget.animatedpieview.AnimatedPieViewConfig
import com.razerdp.widget.animatedpieview.data.SimplePieInfo
import com.rajingangadharan.covid19india.viewmodel.MainViewModel // Added
// Removed JSONException, JSONObject, ParseException, SimpleDateFormat (if not needed elsewhere)
import java.text.DecimalFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    // Removed old data properties
    private var txtConfirm: MaterialTextView? = null
    private var txtActive: MaterialTextView? = null
    private var txtRecover: MaterialTextView? = null
    private var txtDead: MaterialTextView? = null
    private var txtUpdate: MaterialTextView? = null
    private var txtDeltaCon: MaterialTextView? = null
    private var txtDeltaRec: MaterialTextView? = null
    private var txtDeltaDead: MaterialTextView? = null
    private var txtProgress: MaterialTextView? = null
    private var pieView: AnimatedPieView? = null
    private var loadProgress: ProgressBar? = null
    // Removed requestQueue property

    // Get ViewModel instance
    private val mainViewModel: MainViewModel by viewModels()

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.refresh) {
            if (isConnected()) {
                mainViewModel.fetchTotalStats(applicationContext) // Fetch via ViewModel
            } else {
                Toast.makeText(applicationContext, "Please Connect To Network", Toast.LENGTH_LONG).show()
            }
            return true
        } else if (item.itemId == R.id.about) {
            val intent = Intent(this@MainActivity, AboutActivity::class.java)
            startActivity(intent)
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val inflater = menuInflater
        inflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        supportActionBar?.displayOptions = ActionBar.DISPLAY_SHOW_CUSTOM
        supportActionBar?.setCustomView(R.layout.actionbar_text)

        // Removed Volley initialization
        txtConfirm = findViewById(R.id.txtConfirm)
        txtActive = findViewById(R.id.txtActive)
        txtRecover = findViewById(R.id.txtRecovered)
        txtDead = findViewById(R.id.txtDead)
        pieView = findViewById(R.id.pieView)
        loadProgress = findViewById(R.id.loadProgress)
        txtUpdate = findViewById(R.id.txtUpdate)
        txtDeltaCon = findViewById(R.id.txtDeltaCon)
        txtDeltaRec = findViewById(R.id.txtDeltaRec)
        txtDeltaDead = findViewById(R.id.txtDeltaDead)
        txtProgress = findViewById(R.id.txtProgress)
        val btnState = findViewById<MaterialButton>(R.id.btnState)
        val btnDay = findViewById<MaterialButton>(R.id.btnDay)

        // Observe LiveData
        mainViewModel.isLoading.observe(this) { isLoading ->
            loadProgress?.visibility = if (isLoading) View.VISIBLE else View.INVISIBLE
            txtProgress?.visibility = if (isLoading) View.VISIBLE else View.INVISIBLE
            // Potentially disable refresh button while loading here if needed
        }

        mainViewModel.error.observe(this) { errorMessage ->
            errorMessage?.let {
                Toast.makeText(applicationContext, it, Toast.LENGTH_LONG).show()
            }
        }

        mainViewModel.totalStats.observe(this) { stats ->
            stats?.let {
                val decimalFormat = DecimalFormat("##,##,###")

                // Animate TextViews
                animateCountUp(txtConfirm, it.confirmed, decimalFormat)
                animateCountUp(txtActive, it.active, decimalFormat)
                animateCountUp(txtRecover, it.recovered, decimalFormat)
                animateCountUp(txtDead, it.deaths, decimalFormat)

                // Update Delta TextViews directly
                txtDeltaCon?.text = it.deltaConfirmed
                txtDeltaRec?.text = it.deltaRecovered
                txtDeltaDead?.text = it.deltaDeaths

                // Update Last Updated Time
                txtUpdate?.text = it.lastUpdatedTime

                // Update Pie Chart
                val config = AnimatedPieViewConfig()
                config.startAngle(-90f)
                config.splitAngle(1f)

                val activeValue = it.active?.replace(",", "")?.toFloatOrNull()?.toDouble() ?: 0.0
                val recoveredValue = it.recovered?.replace(",", "")?.toFloatOrNull()?.toDouble() ?: 0.0
                val deadValue = it.deaths?.replace(",", "")?.toFloatOrNull()?.toDouble() ?: 0.0

                // Add data only if values are greater than 0 to avoid Pie chart issues
                if (activeValue > 0) config.addData(SimplePieInfo(activeValue, ContextCompat.getColor(applicationContext, R.color.colorRed), "Active"))
                if (recoveredValue > 0) config.addData(SimplePieInfo(recoveredValue, ContextCompat.getColor(applicationContext, R.color.colorGreen), "Recovered"))
                if (deadValue > 0) config.addData(SimplePieInfo(deadValue, ContextCompat.getColor(applicationContext, R.color.colorYellow), "Deceased"))

                config.drawText(true)
                config.textSize(20f)
                config.canTouch(false)
                config.strokeMode(false)
                config.duration(1000) // Apply animation duration
                pieView?.applyConfig(config)
                pieView?.start()
            }
        }

        // Trigger initial fetch
        if (isConnected()) {
            mainViewModel.fetchTotalStats(applicationContext)
        } else {
            Toast.makeText(applicationContext, "Please Connect To Network", Toast.LENGTH_LONG).show()
        }

        btnState.setOnClickListener {
            val intent = Intent(this@MainActivity, StateWise::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        btnDay.setOnClickListener {
            val intent = Intent(this@MainActivity, DayWise::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }

    private fun isConnected(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
            if (capabilities != null) {
                return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                       capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                       capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            }
        } else {
            // Fallback for older versions (less accurate)
            @Suppress("DEPRECATION")
            val activeNetworkInfo = connectivityManager.activeNetworkInfo
            @Suppress("DEPRECATION")
            return activeNetworkInfo != null && activeNetworkInfo.isConnected
        }
        return false
    }

    // Helper function for animating count-up
    private fun animateCountUp(textView: MaterialTextView?, value: String?, formatter: DecimalFormat) {
        val endValue = value?.replace(",", "")?.toIntOrNull() ?: 0
        val animator = ValueAnimator.ofInt(0, endValue)
        animator.duration = 1000
        animator.addUpdateListener { animation ->
            val animatedValue = animation.animatedValue as Int
            textView?.text = formatter.format(animatedValue.toLong())
        }
        animator.start()
    }

    // Removed preFetch() and fetchTotal() methods
}