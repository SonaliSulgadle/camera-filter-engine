# Scalable Camera Filter Engine Prototype (Android)

📄 **Korean documentation is available here:**  
👉 한국어 문서는 여기에서 확인할 수 있습니다.(https://docs.google.com/document/d/1gHvNmwVdLmRc3i8R9v3-bHKU6DQTHK1yyM7FcCZOicI/edit?usp=sharing)

---

## Overview

This project is a prototype of a **modular and extensible camera filter engine** that applies real-time effects to a camera preview on Android.

The goal of this assignment is not visual complexity, but to demonstrate:
- Design decisions when working with unfamiliar domains (camera, image processing)
- A clean and extensible processing pipeline
- Safe concurrency and lifecycle management
- Performance awareness in real-time systems

---

## Key Features

- Camera preview using **CameraX**
- Real-time frame processing using **YUV buffer manipulation**
- Graphics-library-agnostic processing pipeline
- Extensible filter chain (Pipeline pattern)
- Per-frame processing time measurement
- Lifecycle-safe camera and threading management

---

## Technology Choices & Rationale

### Camera Stack: CameraX

CameraX was chosen because:
- It provides lifecycle-aware camera management
- It simplifies camera setup compared to Camera2
- It is suitable for rapid prototyping while remaining production-relevant

---

### Filter Implementation: YUV Buffer Processing (Method B)

Instead of using OpenGL ES, this project processes raw **YUV frame buffers** directly.

**Reasons for choosing YUV buffer manipulation:**
- Keeps the pipeline independent of any graphics API
- Allows filters to operate purely on data, not rendering technology
- Easier to reason about performance and memory usage
- Better suited for extensible, backend-agnostic processing engines

This approach also makes it easier to later swap rendering backends (OpenGL, Vulkan, CPU, or even server-side processing).

---

### Why Not OpenGL ES?

OpenGL ES was intentionally avoided in this prototype because:
- The assignment emphasizes **design clarity over rendering complexity**
- OpenGL tightly couples filters to a specific rendering backend
- Debugging and explaining shader pipelines adds unnecessary complexity for a prototype

However, the current architecture allows OpenGL-based filters to be added later without redesigning the pipeline.

---

## Architecture Overview

![Architecture Diagram](screenshots/architecture_diagram.png)

This project follows a **layered responsibility model**:

- **CameraController**
    - Owns CameraX setup and lifecycle
    - Converts `ImageProxy` to a framework-agnostic `FrameBuffer`
    - Delivers frames via callback

- **FrameBuffer**
    - Graphics-agnostic representation of a camera frame
    - Contains raw Y, U, V plane data

- **Filter Pipeline**
    - Applies one or more filters sequentially
    - Easily extensible with new filters

- **Renderer**
    - Minimal UI-facing component
    - Keeps rendering responsibilities separate from frame processing logic

- **UI (Fragment)**
    - Orchestrates pipeline execution
    - Measures processing performance
    - Updates UI safely with lifecycle awareness

---

## Data Flow

![Data Flow Diagram](screenshots/data_flow_diagram.png)

1. Camera captures a frame
2. CameraX delivers an `ImageProxy`
3. `ImageProxy` is converted to a `FrameBuffer`
4. FrameBuffer is passed to the filter pipeline
5. Filters process the frame sequentially
6. Processing time is measured
7. Result is rendered to the UI

This separation ensures that camera handling, processing, and UI concerns remain decoupled.
The rendered output relies on PreviewView, while the processed frame is used for validation and performance measurement rather than visual replacement.

---

## Concurrency & Lifecycle Management

- Camera frame analysis runs on a dedicated background executor
- Frame processing runs on a separate executor to avoid blocking camera delivery
- UI updates are posted to the main thread with lifecycle checks
- Executors are shut down when the Fragment view is destroyed
- Camera resources are explicitly unbound during lifecycle changes (e.g., rotation)

This design prevents:
- UI thread blocking
- Frame backpressure buildup
- Crashes during configuration changes

---

## Performance Considerations & Optimization Strategy

### Current Optimizations
- `STRATEGY_KEEP_ONLY_LATEST` backpressure strategy
- Lightweight per-frame processing
- Separation of camera and processing threads

### Potential Future Optimizations
- Reusing frame buffers to reduce allocations
- Object pooling for YUV data
- SIMD or native processing for heavy filters
- GPU-based processing (OpenGL/Vulkan) if needed

Frame processing time may vary depending on CPU scheduling, memory access,
and overall system load. In real-time systems, this variability is expected,
so frame times are measured directly without additional smoothing.

---

## Limitations & Future Improvements

- No UI control for switching filters (can be added easily)
- No GPU-based filters in this prototype
- Buffer reuse not implemented (intentional for clarity)

These limitations are intentional trade-offs to keep the prototype focused
on architectural clarity, data flow, and lifecycle safety rather than
feature completeness.

---

## How to Run

- Grant camera permission
- Run on a physical device (recommended)
- Real-time frame processing metrics will be shown on screen

---

## Conclusion

This prototype demonstrates a clean and extensible approach to building a real-time camera processing engine on Android, with emphasis on architecture, lifecycle safety, and performance awareness rather than visual complexity.