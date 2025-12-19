package com.sonalisulgadle.camerafilterengine.pipeline

import android.util.Log
import com.sonalisulgadle.camerafilterengine.filters.CameraFilter

/**
 * Sequentially applies a set of filters to a frame.
 *
 * This pipeline-based approach allows new filters to be added or reordered without modifying
 * existing processing logic, keeping the system modular and easy to extend.
 */
class FilterChain(
    private val filters: List<CameraFilter>
) {
    fun process(input: FrameBuffer): FrameBuffer {
        var output = input
        filters.forEach { filter ->
            output = filter.apply(output)
            Log.d("Filter", "Grayscale filter applied")
        }
        return output
    }
}