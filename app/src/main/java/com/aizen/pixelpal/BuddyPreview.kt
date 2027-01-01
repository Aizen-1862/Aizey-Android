package com.aizen.pixelpal
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
class BuddyPreview(context: Context) : View(context) {
    private val p=Paint().apply { isAntiAlias=false }
    override fun onDraw(c:Canvas) { super.onDraw(c); c.drawColor(Color.rgb(27,29,42)); PixelBuddy.draw(c,p,width/2f,height*.58f,5.2f,0) }
}
