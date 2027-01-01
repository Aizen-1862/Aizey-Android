package com.aizen.pixelpal
import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import android.view.*
import kotlin.math.abs
import kotlin.math.sqrt
class BuddyService : Service(), SensorEventListener {
    private lateinit var wm:WindowManager
    private var buddy:BuddyView?=null
    private val channelId="aizey_buddy"
    private lateinit var sensors:SensorManager
    private var lastShake=0L
    override fun onCreate() {
        super.onCreate(); createChannel()
        val pending=PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification=Notification.Builder(this,channelId).setContentTitle("Aizey is hanging out").setContentText("Tap to open Aizey controls").setSmallIcon(android.R.drawable.ic_dialog_info).setContentIntent(pending).setOngoing(true).build()
        startForeground(7,notification)
        wm=getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val type=if(Build.VERSION.SDK_INT>=26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params=WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,PixelFormat.TRANSLUCENT).apply { gravity=Gravity.TOP or Gravity.START; x=70; y=260 }
        buddy=BuddyView(this) { openTools() }; wm.addView(buddy,params); buddy?.startRoaming(wm,params)
        sensors=getSystemService(Context.SENSOR_SERVICE) as SensorManager
        sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.also { sensors.registerListener(this,it,SensorManager.SENSOR_DELAY_UI) }
    }
    private fun openTools() { try { startActivity(Intent(this,AizeyToolsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch(_:Exception) {} }
    override fun onSensorChanged(event:SensorEvent) {
        if(event.sensor.type!=Sensor.TYPE_ACCELEROMETER) return
        val magnitude=sqrt(event.values[0]*event.values[0]+event.values[1]*event.values[1]+event.values[2]*event.values[2])
        val now=System.currentTimeMillis()
        if(magnitude>18f && now-lastShake>900) { lastShake=now; buddy?.reactToShake() }
    }
    override fun onAccuracyChanged(sensor:Sensor?,accuracy:Int) {}
    private fun createChannel() { if(Build.VERSION.SDK_INT>=26) getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(channelId,"Aizey buddy",NotificationManager.IMPORTANCE_LOW)) }
    override fun onDestroy() { if(::sensors.isInitialized) sensors.unregisterListener(this); buddy?.stopRoaming(); buddy?.let { try { wm.removeView(it) } catch(_:Exception) {} }; buddy=null; super.onDestroy() }
    override fun onBind(intent:Intent?):IBinder?=null
}
private class BuddyView(context:Context,val onTripleTap:()->Unit):View(context) {
    private val paint=android.graphics.Paint().apply { isAntiAlias=true }
    private var frame=0; private var dx=3; private var tick:Runnable?=null
    private var wm:WindowManager?=null; private var lp:WindowManager.LayoutParams?=null
    private var downX=0f; private var downY=0f; private var startX=0; private var startY=0; private var dragged=false
    private var taps=0; private var lastTap=0L; private var specialPose=0; private var specialUntil=0L
    init { setLayerType(View.LAYER_TYPE_SOFTWARE,null) }
    override fun onMeasure(w:Int,h:Int) { setMeasuredDimension(160,126) }
    override fun onDraw(canvas:android.graphics.Canvas) {
        super.onDraw(canvas); val now=System.currentTimeMillis()
        val pose=if(now<specialUntil) specialPose else when { frame%95 in 0..3->1; frame%95 in 4..14->2; else->0 }
        PixelBuddy.draw(canvas,paint,width/2f,height/2f,3.65f,pose)
    }
    fun reactToShake() { specialPose=3; specialUntil=System.currentTimeMillis()+1100; invalidate() }
    fun startRoaming(manager:WindowManager,params:WindowManager.LayoutParams) {
        wm=manager; lp=params
        val r=object:Runnable { override fun run() {
            val p=lp?:return; frame++
            if(frame%65<48) { p.x+=dx; val maxX=(resources.displayMetrics.widthPixels-width).coerceAtLeast(0); if(p.x<0||p.x>maxX) { dx=-dx; p.x=p.x.coerceIn(0,maxX) } }
            if(frame%65==0) dx=-dx
            try { wm?.updateViewLayout(this@BuddyView,p) } catch(_:Exception) {}
            invalidate(); postDelayed(this,130)
        } }
        tick=r; post(r)
    }
    fun stopRoaming() { tick?.let { removeCallbacks(it) }; tick=null }
    override fun onTouchEvent(e:MotionEvent):Boolean {
        val p=lp?:return true
        when(e.action) {
            MotionEvent.ACTION_DOWN->{ downX=e.rawX; downY=e.rawY; startX=p.x; startY=p.y; dragged=false; return true }
            MotionEvent.ACTION_MOVE->{ if(abs(e.rawX-downX)+abs(e.rawY-downY)>12) dragged=true; if(dragged) { p.x=startX+(e.rawX-downX).toInt(); p.y=startY+(e.rawY-downY).toInt(); try { wm?.updateViewLayout(this,p) } catch(_:Exception) {} }; return true }
            MotionEvent.ACTION_UP->{ if(!dragged) { val now=System.currentTimeMillis(); taps=if(now-lastTap<650) taps+1 else 1; lastTap=now; if(taps>=3) { taps=0; onTripleTap() } else { specialPose=4; specialUntil=now+500; invalidate() } }; return true }
        }
        return true
    }
}
