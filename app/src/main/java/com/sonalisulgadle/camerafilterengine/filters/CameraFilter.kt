package com.sonalisulgadle.camerafilterengine.filters

import com.sonalisulgadle.camerafilterengine.pipeline.FrameBuffer

interface CameraFilter {
    fun apply(input: FrameBuffer): FrameBuffer
}