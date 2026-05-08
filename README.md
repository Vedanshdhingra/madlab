# 🌌 Cosmic Notes

**Cosmic Notes** is a visually immersive, futuristic sticky-note application for Android. Built with a high-performance Java core and a "most futuristic" Holographic Space Panel UI, it allows you to capture thoughts that float gracefully in a twinkling deep-space universe.

---

## 📸 Preview

<div align="center">
  <img src="cosmic_main.jpeg" width="350" alt="Cosmic Notes App Interface">
  <img src="cosmic_edit.jpeg" width="350" alt="Cosmic Notes Edit Dialog">
</div>

*To see these images, please save the screenshots as 'cosmic_main.jpg' and 'cosmic_edit.jpg' in the project root.*

---

## ✨ Features

### 🛸 Interactive Cosmos
*   **Floating Notes**: Smooth, physics-inspired drag-and-drop system. Notes can be moved anywhere on the cosmic canvas.
*   **Intelligent Bounds**: A strict movement system ensures notes never overlap the holographic control center.
*   **Dynamic Background**: 120+ twinkling stars in white, neon purple, and cyan that drift and pulse in deep space.

### 🛡️ Secure & Persistent
*   **SQLite Persistence**: Integrated with **Android Room Database**. Your notes, their positions, and rotations are saved automatically and survive app restarts.
*   **Biometric Security**: "Secret" category notes are masked (••••) and require fingerprint/face authentication to view.
*   **Futuristic Filtering**: A custom Cyberpunk-styled bottom bar allows you to instantly filter notes by category.
*   **Smart Wrapping**: Notes automatically adapt their width and wrap text gracefully, maintaining a clean glassmorphic layout.

### 💎 Holographic Space Panel
*   **Animated Aurora**: The header features shifting cyan and purple nebula gradients that pulse in real-time.
*   **Holographic Shine**: Periodic light sweeps across the header, simulating a reflective high-tech glass HUD.
*   **Minimalist Controls**: Sleek, low-contrast buttons for adding notes, clearing the canvas, or spawning sample data.

---

## 🎨 Visual Identity
*   **Theme**: Cyberpunk Glassmorphism / Deep Space.
*   **Palette**: 
    *   Deep Space Base: `#05010A` -> `#140028`
    *   Neon Purple: `#A855F7` (Selection & Glows)
    *   Cyan Accent: `#22D3EE` (Journal & Buttons)
    *   Cosmic Pink: `#D946EF` (Secrets)
*   **Effects**: Dynamic neon "bloom" glows when touching notes, high-sophistication white translucency, and frosted glass textures.

---

## 🛠️ Tech Stack
*   **Language**: 100% Java
*   **Build System**: Gradle (Groovy DSL)
*   **UI Framework**: Material Components for Android
*   **Security**: `androidx.biometric`
*   **Animations**: Programmatic `ObjectAnimator` and `ValueAnimator` for performance.
*   **Min SDK**: 24 (Android 7.0)
*   **Target SDK**: 36

---

## 🚀 Getting Started
1.  Clone the repository.
2.  Open in **Android Studio (Ladybug or newer)**.
3.  Sync Gradle (Groovy DSL).
4.  Run on an emulator or physical device with Biometric support enabled.

---
*Created for the bridge of a starship. Stay creative in the nebula.* 🚀
