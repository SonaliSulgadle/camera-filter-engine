package com.sonalisulgadle.camerafilterengine.pipeline

/**
 * Holds raw camera framework data in a simple, framework-independent form.
 *
 * This allows filters to work only with data, without depending on CameraX-specific types.
 */
data class FrameBuffer(
    val width: Int,
    val height: Int,
    val y: ByteArray,
    val u: ByteArray,
    val v: ByteArray
)