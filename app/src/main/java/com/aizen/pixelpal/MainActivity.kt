package com.aizen.pixelpal
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
class MainActivity : Activity() {
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        val page=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER_HORIZONTAL; setPadding(dp(24),dp(42),dp(24),dp(24)); setBackgroundColor(Color.rgb(16,17,25)) }
        val title=TextView(this).apply { text="AIZEY  ✦"; textSize=28f; setTextColor(Color.WHITE); gravity=Gravity.CENTER }
        val subtitle=TextView(this).apply { text="Your tiny pixel companion"; textSize=15f; setTextColor(Color.rgb(174,178,197)); gravity=Gravity.CENTER }
        val preview=BuddyPreview(this)
        val info=TextView(this).apply { text="Cyan screen buddy • roaming + expressions\nTriple-tap Aizey to open its tools!"; textSize=14f; setTextColor(Color.rgb(210,212,224)); gravity=Gravity.CENTER }
        val start=Button(this).apply { text="START MY BUDDY"; setOnClickListener { if(!Settings.canDrawOverlays(this@MainActivity)) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName"))) else { startService(Intent(this@MainActivity,BuddyService::class.java)); finish() } } }
        val stop=Button(this).apply { text="STOP BUDDY"; setOnClickListener { stopService(Intent(this@MainActivity,BuddyService::class.java)) } }
        page.addView(title,LinearLayout.LayoutParams(-1,dp(48))); page.addView(subtitle,LinearLayout.LayoutParams(-1,dp(32))); page.addView(preview,LinearLayout.LayoutParams(dp(180),dp(180))); page.addView(info,LinearLayout.LayoutParams(-1,dp(64))); page.addView(start,LinearLayout.LayoutParams(-1,dp(54))); page.addView(stop,LinearLayout.LayoutParams(-1,dp(54)))
        setContentView(page)
    }
}
