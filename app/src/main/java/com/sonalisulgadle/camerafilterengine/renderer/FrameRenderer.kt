package com.sonalisulgadle.camerafilterengine.renderer

import android.content.Context
import android.util.Log
import androidx.camera.view.PreviewView
import com.sonalisulgadle.camerafilterengine.pipeline.FrameBuffer

private const val TAG = "FrameRenderer"

/**
 * Handled rendering related UI work.
 *
 * The Renderer is intentionally lightweight in this prototype.
 * It's main purpose is to keep rendering concerns separate from frame processing logic and provide
 * a more clear place to add more complex rendering in the future if needed.
 */
class FrameRenderer(private val context: Context) {
    fun render(frameBuffer: FrameBuffer, previewView: PreviewView) {
        Log.d(TAG, "Rendered frame: ${frameBuffer.width}x${frameBuffer.height}")
        /**
         * UI updates are performed with lifecycle awareness in the caller.
         */
    }
}