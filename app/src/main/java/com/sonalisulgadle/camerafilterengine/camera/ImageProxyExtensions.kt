package com.sonalisulgadle.camerafilterengine.camera

import androidx.camera.core.ImageProxy
import com.sonalisulgadle.camerafilterengine.pipeline.FrameBuffer

fun ImageProxy.toFrameBuffer(): FrameBuffer {
    val yBuffer = planes[0].buffer
    val uBuffer = planes[1].buffer
    val vBuffer = planes[2].buffer

    val y = ByteArray(yBuffer.remaining()).also { yBuffer.get(it) }
    val u = ByteArray(uBuffer.remaining()).also { uBuffer.get(it) }
    val v = ByteArray(vBuffer.remaining()).also { vBuffer.get(it) }

    return FrameBuffer(
        width = width,
        height = height,
        y = y,
        u = u,
        v = v
    )
}
