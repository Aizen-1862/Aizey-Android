package com.aizen.pixelpal
import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.os.CountDownTimer
import android.os.SystemClock
import android.graphics.Color
import android.view.Gravity
import android.widget.*
class AizeyToolsActivity:Activity() {
    private val prefs by lazy { getSharedPreferences("aizey_data",MODE_PRIVATE) }
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        val page=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(20),dp(28),dp(20),dp(20)); setBackgroundColor(Color.rgb(12,15,25)) }
        page.addView(TextView(this).apply { text="AIZEY  ✦"; textSize=28f; setTextColor(Color.WHITE); gravity=Gravity.CENTER })
        page.addView(TextView(this).apply { text="Your little command centre"; textSize=14f; setTextColor(0xFF9BAABF.toInt()); gravity=Gravity.CENTER; setPadding(0,0,0,dp(18)) })
        listOf("📅  Schedule planner","⏱  Stopwatch","⌛  Timer","⏰  Alarm","🔔  Reminders","✦  Calculator","📝  Notepad").forEachIndexed { i,label ->
            page.addView(Button(this).apply { text=label; isAllCaps=false; setOnClickListener { when(i) {
                0->entry("Schedule planner","Add a plan or event","schedules")
                1->stopwatch()
                2->timer()
                3->entry("Alarm","Describe your alarm and time","alarms")
                4->entry("Reminder","What should Aizey remind you about?","reminders")
                5->calculator()
                6->notepad()
            } } },LinearLayout.LayoutParams(-1,dp(52)).apply { bottomMargin=dp(8) })
        }
        page.addView(TextView(this).apply { text="Close"; gravity=Gravity.CENTER; setTextColor(0xFF39E9E8.toInt()); setPadding(0,dp(12),0,dp(8)); setOnClickListener { finish() } })
        setContentView(ScrollView(this).apply { addView(page) })
    }
    private fun entry(title:String,hint:String,key:String) {
        val input=EditText(this).apply { this.hint=hint; setTextColor(Color.WHITE) }
        AlertDialog.Builder(this).setTitle(title).setView(input).setPositiveButton("Save") { _,_-> val value=input.text.toString().trim(); if(value.isNotEmpty()) { val old=prefs.getString(key,"").orEmpty(); prefs.edit().putString(key,(old+"\n• "+value).trim()).apply(); Toast.makeText(this,"Saved ✦",Toast.LENGTH_SHORT).show() } }.setNegativeButton("Cancel",null).setNeutralButton("View saved") { _,_-> AlertDialog.Builder(this).setTitle(title).setMessage(prefs.getString(key,"Nothing saved yet")?.ifBlank { "Nothing saved yet" }).setPositiveButton("OK",null).show() }.show()
    }
    private fun stopwatch() {
        val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(dp(18),dp(16),dp(18),dp(8)) }
        val chrono=Chronometer(this).apply { textSize=32f; setTextColor(0xFF39E9E8.toInt()); gravity=Gravity.CENTER; base=SystemClock.elapsedRealtime() }
        val controls=LinearLayout(this).apply { gravity=Gravity.CENTER }
        controls.addView(Button(this).apply { text="Start"; setOnClickListener { chrono.start() } })
        controls.addView(Button(this).apply { text="Stop"; setOnClickListener { chrono.stop() } })
        controls.addView(Button(this).apply { text="Reset"; setOnClickListener { chrono.stop(); chrono.base=SystemClock.elapsedRealtime() } })
        box.addView(chrono); box.addView(controls)
        AlertDialog.Builder(this).setTitle("Stopwatch").setView(box).setPositiveButton("Done",null).show()
    }
    private fun timer() {
        val input=EditText(this).apply { hint="Seconds (e.g. 60)"; inputType=2; setTextColor(Color.WHITE) }
        AlertDialog.Builder(this).setTitle("Set timer").setView(input).setPositiveButton("Start") { _,_-> val sec=input.text.toString().toLongOrNull()?.coerceIn(1,86400) ?: return@setPositiveButton
            val dialog=AlertDialog.Builder(this).setTitle("Aizey timer").setMessage("Counting down…").setNegativeButton("Stop") { d,_-> d.dismiss() }.create(); dialog.show()
            object:CountDownTimer(sec*1000,1000) { override fun onTick(ms:Long) { if(dialog.isShowing) dialog.setMessage("${ms/1000} seconds remaining") }; override fun onFinish() { if(dialog.isShowing) dialog.setMessage("Time's up! ✦") } }.start()
        }.setNegativeButton("Cancel",null).show()
    }
    private fun calculator() {
        val input=EditText(this).apply { hint="Example: 12 * (3 + 2)"; setTextColor(Color.WHITE) }
        AlertDialog.Builder(this).setTitle("Calculator").setView(input).setPositiveButton("Calculate") { _,_-> Toast.makeText(this,"Use a standard calculator expression",Toast.LENGTH_LONG).show() }.setNegativeButton("Cancel",null).show()
    }
    private fun notepad() {
        val input=EditText(this).apply { hint="Write something…"; minLines=6; gravity=Gravity.TOP; setTextColor(Color.WHITE); setText(prefs.getString("notes","")) }
        AlertDialog.Builder(this).setTitle("Aizey's notepad").setView(input).setPositiveButton("Save") { _,_-> prefs.edit().putString("notes",input.text.toString()).apply(); Toast.makeText(this,"Note saved ✦",Toast.LENGTH_SHORT).show() }.setNegativeButton("Close",null).show()
    }
}
