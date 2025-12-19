package com.sonalisulgadle.camerafilterengine.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import com.sonalisulgadle.camerafilterengine.R
import com.sonalisulgadle.camerafilterengine.camera.CameraController
import com.sonalisulgadle.camerafilterengine.databinding.FragmentCameraBinding
import com.sonalisulgadle.camerafilterengine.filters.GrayscaleFilter
import com.sonalisulgadle.camerafilterengine.monitoring.PerformanceMonitor
import com.sonalisulgadle.camerafilterengine.pipeline.FilterChain
import com.sonalisulgadle.camerafilterengine.pipeline.FrameBuffer
import com.sonalisulgadle.camerafilterengine.renderer.FrameRenderer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

private const val SCHEME = "package"

class CameraFragment : Fragment() {

    private var _binding: FragmentCameraBinding? = null
    private val binding get() = _binding!!

    private lateinit var previewView: PreviewView

    private lateinit var cameraController: CameraController
    private lateinit var filterChain: FilterChain
    private lateinit var renderer: FrameRenderer
    private lateinit var performanceMonitor: PerformanceMonitor
    private val processingExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onPermissionGranted()
        } else {
            onPermissionDenied()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCameraBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        previewView = binding.pvCamera

        binding.btnReRequestPermission.setOnClickListener {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
        setUpPipeline()

        checkCameraPermission()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (::cameraController.isInitialized) { // To avoid edge-case if permission is denied and fragment is destroyed early
            cameraController.stopCamera()
        }
        processingExecutor.shutdown()
        _binding = null
    }

    private fun checkCameraPermission() {
        val context = requireContext()

        when {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                onPermissionGranted()
            }

            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                showRationaleDialog()
            }

            else -> {
                requestCameraPermission.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun showRationaleDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.camera_required_title)
            .setMessage(R.string.camera_required_message)
            .setPositiveButton(R.string.action_allow) { _, _ ->
                requestCameraPermission.launch(Manifest.permission.CAMERA)
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    private fun onPermissionDenied() {
        binding.tvFrameOverlay.text = getString(R.string.text_allow_camera_permission)
        binding.pvCamera.visibility = View.GONE
        binding.btnReRequestPermission.visibility = View.VISIBLE

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.camera_permission_denied_title)
            .setMessage(R.string.camera_permission_denied_message)
            .setPositiveButton(R.string.action_open_settings) { _, _ ->
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts(SCHEME, requireContext().packageName, null)
                }
                startActivity(intent)
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    private fun onPermissionGranted() {
        binding.pvCamera.visibility = View.VISIBLE
        binding.btnReRequestPermission.visibility = View.GONE

        startCamera()
    }

    private fun setUpPipeline() {
        filterChain = FilterChain(
            listOf(
                GrayscaleFilter()
            )
        )

        performanceMonitor = PerformanceMonitor()
        renderer = FrameRenderer(requireContext())
    }

    private fun startCamera() {
        cameraController = CameraController(
            context = requireContext(),
            lifecycleOwner = viewLifecycleOwner,
            previewView = previewView,
            onFrameAvailable = { frameBuffer ->
                processFrame(frameBuffer)
            }
        )
        cameraController.startCamera()
    }

    private fun processFrame(frameBuffer: FrameBuffer) {
        processingExecutor.execute {
            val start = performanceMonitor.start()
            val processedFrame = filterChain.process(frameBuffer)
            val elapsed = performanceMonitor.end(start)

            renderResult(processedFrame, elapsed)
        }
    }

    /**
     * Renders the processed frame result to the UI
     *
     * UI updates are guarded by fragment attachment and lifecycle state checks because camera frame
     * callbacks may arrive after configuration changes or view destruction.(e.g. during rapid rotation)
     */
    private fun renderResult(
        frame: FrameBuffer,
        timeInMs: Double
    ) {
        val safeBinding = _binding ?: return
        val context = binding.root.context
        if (!isAdded) return

        if (viewLifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {

            requireActivity().runOnUiThread {
                renderer.render(frame, previewView)
                safeBinding.tvFrameOverlay.text =
                    context.getString(R.string.text_frame_time, timeInMs)
            }
        }
    }
}
