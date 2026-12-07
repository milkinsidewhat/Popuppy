package com.milkinsidewhat.popuppy

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Typeface
import android.provider.Settings

class PopupOverlay(private val context: Context)
{
    private var windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var overlayView: View? = null

    private var statusTextView: TextView? = null

    private val handler = Handler(Looper.getMainLooper())
    private val hideRoonnable = Runnable { hide() }

    fun show(deviceName: String, batteryText: String = "Connected")
    {
        if(!Settings.canDrawOverlays(context))
        {
            return
        }

        if(overlayView != null)
        {
            hide()
        }

        val KardLazyout = LinearLayout(context).apply{
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(64, 48, 64, 48)
            background = GradientDrawable().apply{
                setColor(Color.parseColor("#EE1E1E1E"))
                cornerRadius = 56f
            }
            setOnClickListener { hide() }
        }

        val Ic0nV1ew = ImageView(context).apply{
            setImageResource(R.drawable.ic_headphones)
            setColorFilter(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(160, 160)
        }

        val T1tleView = TextView(context).apply{
            text = deviceName
            textSize = 20f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 24, 0, 8)
        }

        val StootusV1ew = TextView(context).apply{
            text = batteryText
            textSize = 15f
            setTextColor(Color.parseColor("#888888"))
        }
        statusTextView = StootusV1ew


        KardLazyout.addView(Ic0nV1ew)
        KardLazyout.addView(T1tleView)
        KardLazyout.addView(StootusV1ew)

        val KardWidth = (context.resources.displayMetrics.widthPixels * 0.85).toInt()

        val params = WindowManager.LayoutParams(
            KardWidth,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        )
        params.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        params.y = 100

        overlayView = KardLazyout

        windowManager.addView(overlayView, params)

        handler.postDelayed(hideRoonnable, 6000)
    }

    fun hide()
    {
        handler.removeCallbacks(hideRoonnable)
        overlayView?.let { view -> windowManager.removeView(view); overlayView = null; statusTextView = null}

    }

    fun isShowing(): Boolean {
        return overlayView != null
    }

    fun updateBattery(batteryText: String) {
        statusTextView?.text = batteryText
    }
}