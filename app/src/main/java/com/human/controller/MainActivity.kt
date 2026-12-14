package com.human.controller

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.BitmapFactory

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var preview: ImageView

    private val captureRequestCode = 7001

    private fun requestScreenCapture() {
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        @Suppress("DEPRECATION")
        startActivityForResult(manager.createScreenCaptureIntent(), captureRequestCode)
    }

    @Deprecated("Deprecated in Android, retained for broad compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == captureRequestCode && resultCode == RESULT_OK && data != null) {
            val serviceIntent = Intent(this, ScreenCaptureService::class.java).apply {
                action = ScreenCaptureService.ACTION_START
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode)
                putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, data)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
            status.text = "Capture requested. Switch to Minecraft to see the preview."
        } else if (requestCode == captureRequestCode) {
            status.text = "Screen capture permission was not granted."
        }
    }

    private val frameReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val bytes = intent?.getByteArrayExtra(ScreenCaptureService.EXTRA_FRAME) ?: return
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return
            preview.setImageBitmap(bitmap)
            status.text = "Screen Vision active – latest frame received."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val heading = TextView(this).apply {
            text = "HUMAN V1.0\nScreen Vision"
            textSize = 25f
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Ready. Start capture, then switch to Minecraft."
            textSize = 14f
            setPadding(0, 18, 0, 18)
        }
        val start = Button(this).apply {
            text = "Start Screen Capture"
            setOnClickListener {
                val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                requestScreenCapture()
            }
        }
        val stop = Button(this).apply {
            text = "Stop Screen Capture"
            setOnClickListener {
                startService(Intent(this@MainActivity, ScreenCaptureService::class.java).apply {
                    action = ScreenCaptureService.ACTION_STOP
                })
                status.text = "Capture stopped."
                preview.setImageDrawable(null)
            }
        }
        preview = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Live screen capture preview"
        }

        root.addView(heading, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(status, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(start)
        root.addView(stop)
        root.addView(preview, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    override fun onStart() {
        super.onStart()
        // Show the last frame captured while Minecraft was in the foreground.
        val savedFrame = java.io.File(cacheDir, "last_frame.jpg")
        if (savedFrame.exists()) {
            val bitmap = BitmapFactory.decodeFile(savedFrame.absolutePath)
            if (bitmap != null) {
                preview.setImageBitmap(bitmap)
                status.text = "Showing the last captured frame. Start capture again to resume."
                startService(Intent(this, ScreenCaptureService::class.java).apply {
                    action = ScreenCaptureService.ACTION_STOP
                })
            }
        }
        val filter = IntentFilter(ScreenCaptureService.ACTION_FRAME)
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(frameReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(frameReceiver, filter)
        }
    }

    override fun onStop() {
        try { unregisterReceiver(frameReceiver) } catch (_: IllegalArgumentException) {}
        super.onStop()
    }
}
