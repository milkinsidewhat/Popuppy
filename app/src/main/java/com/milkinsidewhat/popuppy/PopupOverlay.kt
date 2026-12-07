package com.milkinsidewhat.popuppy

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.WindowManager
import android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
import android.widget.TextView

class PopupOverlay(private val context: Context)
{
    private var windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var overlayView: View? = null

    fun show(deviceName: String)
    {
        if(overlayView != null)
        {
            hide()
        }

        val textView = TextView(context).apply {
            text = deviceName
            textSize = 18f
            setTextColor(Color.WHITE)
            setPadding(48, 36, 48, 36)
            background = GradientDrawable().apply { setColor(Color.parseColor("#EE1E1E1E")); cornerRadius = 48f }
            setOnClickListener { hide() }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        overlayView = textView

        windowManager.addView(overlayView, params)

    }

    fun hide()
    {
        overlayView?.let { view -> windowManager.removeView(view); overlayView = null}
    }
}