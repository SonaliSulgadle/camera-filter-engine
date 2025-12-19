package com.sonalisulgadle.camerafilterengine.filters

import com.sonalisulgadle.camerafilterengine.pipeline.FrameBuffer

/**
 * Sample filter that demonstrates direct YUV buffer manipulation.
 *
 * In YUV format, the Y plane represents luminance. By neutralizing the chroma planes(U and V),
 * a grayscale effect is achieved without relying on any graphics or GPU-based processing.
 */
class GrayscaleFilter : CameraFilter {
    override fun apply(input: FrameBuffer): FrameBuffer {

        val neutralU = ByteArray(input.u.size) { 128.toByte() }
        val neutralV = ByteArray(input.v.size) { 128.toByte() }

        return FrameBuffer(
            width = input.width,
            height = input.height,
            y = input.y,
            u = neutralU,
            v = neutralV
        )
    }
}