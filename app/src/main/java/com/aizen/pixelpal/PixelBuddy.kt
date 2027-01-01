package com.aizen.pixelpal

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF

object PixelBuddy {
    fun draw(c: Canvas, p: Paint, cx: Float, cy: Float, s: Float, pose: Int) {
        val w=34f*s; val h=25f*s; val left=cx-w/2f; val top=cy-h/2f
        p.color=0x3324E9F0; p.setShadowLayer(8*s,0f,0f,0x6624E9F0)
        c.drawRoundRect(RectF(left-s,top-s,left+w+s,top+h+s),5*s,5*s,p)
        p.clearShadowLayer(); p.color=Color.rgb(5,6,13)
        c.drawRoundRect(RectF(left,top,left+w,top+h),5*s,5*s,p)
        p.color=0xFF101521.toInt()
        c.drawRoundRect(RectF(left+1*s,top+1*s,left+w-1*s,top+h-1*s),4*s,4*s,p)
        val cyan=0xFF39F4F0.toInt(); p.color=0x8839F4F0.toInt(); p.setShadowLayer(5*s,0f,0f,cyan)
        val eyeY=top+7f*s; val blink=pose==1; val sleepy=pose==2; val roll=pose==3; val excited=pose==4
        if(blink) {
            c.drawRoundRect(left+6*s,eyeY+4*s,left+14*s,eyeY+5*s,s,s,p)
            c.drawRoundRect(left+20*s,eyeY+4*s,left+28*s,eyeY+5*s,s,s,p)
        } else {
            val ey=if(sleepy) eyeY+4*s else eyeY
            val eh=if(sleepy) 3*s else if(excited) 11*s else 9*s
            val shift=if(roll) 2*s else 0f
            c.drawRoundRect(left+6*s+shift,ey,left+14*s+shift,ey+eh,2*s,2*s,p)
            c.drawRoundRect(left+20*s+shift,ey,left+28*s+shift,ey+eh,2*s,2*s,p)
        }
        p.color=cyan; p.strokeWidth=1.7f*s; p.strokeCap=Paint.Cap.ROUND
        val mouthY=top+18.5f*s
        if(sleepy) c.drawLine(cx-3*s,mouthY,cx+3*s,mouthY,p)
        else c.drawArc(RectF(cx-4*s,mouthY-2*s,cx+4*s,mouthY+3*s),10f,160f,false,p)
        p.clearShadowLayer()
    }
}
