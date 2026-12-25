package com.milkinsidewhat.popuppy

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.ImageDecoder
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
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.provider.Settings
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.net.Uri


class PopupOverlay(private val context: Context)
{
    private var windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var overlayView: View? = null
    private var statusTextView: TextView? = null

    private var isHiding = false
    private val handler = Handler(Looper.getMainLooper())
    private val hideRunnable = Runnable { hide() }

    @SuppressLint("ThreadConstraint")
    fun show(deviceName: String, batteryText: String = "Connected")
    {

        val prefs = context.getSharedPreferences("popuppy_prefs", Context.MODE_PRIVATE)

        val savedImageSizeDp = prefs.getInt("image_size_dp", 100)

        val savedCardWidthPercent = prefs.getInt("card_width_percent", 85)

        val savedCornerRadiusDp = prefs.getInt("corner_radius_dp", 24)

        val savedPopupPosition = prefs.getInt("popup_position", 0)

        val savedNamePos = prefs.getInt("name_pos_int", 1)

        val savedBattPos = prefs.getInt("batt_pos_int", 1)

        if(!Settings.canDrawOverlays(context))
        {
            return
        }

        if(overlayView != null)
        {
            removeImmediately()
        }

        val savedUriString = prefs.getString("custom_image_uri", null)

        val savedDurationSec = prefs.getInt("popup_duration_sec", 6)

        val density = context.resources.displayMetrics.density

        val cardLayout = LinearLayout(context).apply{
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(64, 48, 64, 48)
            background = GradientDrawable().apply{
                setColor(Color.parseColor("#EE1E1E1E"))
                cornerRadius = savedCornerRadiusDp * density
            }
            setOnClickListener { hide() }
        }

        val iconView = ImageView(context).apply{
            //setImageResource(R.drawable.ic_headphones)
            //setColorFilter(Color.WHITE)
            val imageSizePx = (savedImageSizeDp * density).toInt()
            layoutParams = LinearLayout.LayoutParams(imageSizePx, imageSizePx)
            scaleType = ImageView.ScaleType.FIT_CENTER
            var customLoaded = false
            if(savedUriString != null)
            {
                try
                {
                    val uri = Uri.parse(savedUriString)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
                    {
                        val source = ImageDecoder.createSource(context.contentResolver, uri)
                        val drawable = ImageDecoder.decodeDrawable(source)
                        setImageDrawable(drawable)
                        if (drawable is AnimatedImageDrawable)
                        {
                            drawable.start()
                        }

                    }
                    else
                    {
                        setImageURI(uri)
                    }

                    customLoaded = true
                }
                catch (e: Exception)
                {
                    customLoaded = false
                }
            }

            if(!customLoaded)
            {
                setImageResource(R.drawable.ic_headphones)
                setColorFilter(Color.WHITE)
            }
        }

        val titleView = TextView(context).apply{
            text = deviceName
            textSize = 20f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 24, 0, 8)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    gravity = when (savedNamePos) {

                        0 -> Gravity.START;

                        2 -> Gravity.END;

                        else -> Gravity.CENTER_HORIZONTAL

                    }
            }
        }

        val statusView = TextView(context).apply{
            text = batteryText
            textSize = 15f
            setTextColor(Color.parseColor("#888888"))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                gravity = when (savedBattPos) {

                    0 -> Gravity.START;

                    2 -> Gravity.END;

                    else -> Gravity.CENTER_HORIZONTAL

                }
            }
        }
        statusTextView = statusView

        cardLayout.addView(iconView)
        cardLayout.addView(titleView)
        cardLayout.addView(statusView)

        val cardWidth = (context.resources.displayMetrics.widthPixels * (savedCardWidthPercent / 100.0) ).toInt()

        val rootContainer = FrameLayout(context).apply {
            setPadding(0, 100, 0, 100)
            clipToPadding = false
        }

        cardLayout.translationY = 120f
        cardLayout.alpha = 0f

        rootContainer.addView(
            cardLayout,
            FrameLayout.LayoutParams(
                cardWidth,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL
            )
        )

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        )

        params.gravity = when(savedPopupPosition)
        {
            2 -> Gravity.TOP

            1 -> Gravity.CENTER

            else -> Gravity.BOTTOM
        }

        overlayView = rootContainer
        windowManager.addView(overlayView, params)

        cardLayout.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(300)
            .setInterpolator(DecelerateInterpolator())
            .start()

        handler.postDelayed(hideRunnable, savedDurationSec * 1000L)
    }

    fun hide() {
        handler.removeCallbacks(hideRunnable)
        val root = overlayView as? FrameLayout ?: return
        if (isHiding) return
        isHiding = true

        val card = root.getChildAt(0)
        if (card != null) {
            card.animate()
                .translationY(120f)
                .alpha(0f)
                .setDuration(250)
                .withEndAction {
                    if (overlayView === root) {
                        windowManager.removeView(root)
                        overlayView = null
                        statusTextView = null
                    }
                    isHiding = false
                }
                .start()
        } else {
            removeImmediately()
        }
    }
    fun isShowing(): Boolean {
        return overlayView != null
    }

    fun updateBattery(batteryText: String) {
        statusTextView?.text = batteryText
    }

    fun removeImmediately()
    {
        handler.removeCallbacks(hideRunnable)
        overlayView?.let { view ->
            windowManager.removeView(view)
            overlayView = null
            statusTextView = null
        }
        isHiding = false
    }
}