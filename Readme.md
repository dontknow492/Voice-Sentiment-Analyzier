# 🎤 Voice Sentiment Analysis (Android)

A modern Android application that analyzes **voice emotions and sentiment** in real-time using **OpenVokaturi**, built with **Jetpack Compose** and a clean **MVVM architecture**.

The app records voice input, processes emotional features, and visualizes sentiment trends over time using interactive charts.

---

## ✨ Features

- 🎙️ Voice recording & emotion analysis
- 🧠 Sentiment detection using **OpenVokaturi**
- 📊 Timeline visualization with **Vico charts**
- 🌗 Light & Dark theme support
- 🧩 Clean **MVVM architecture**
- ⚡ Fully built with **Jetpack Compose**
- 🧼 Modern, scalable, and maintainable codebase

---

## 🛠️ Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Architecture:** MVVM
- **Charts:** Vico (Time-line / Trend charts)
- **Audio Analysis:** OpenVokaturi
- **State Management:** StateFlow / ViewModel
- **Design:** Material 3 (Modern Android UI)

---

## 📸 Screenshots

### Light Mode
<img src="screenshots/home_light.png" width="300"/>

### Dark Mode
<img src="screenshots/home_dark.png" width="300"/>


> 📌 Screenshots are located in the `screenshots/` directory.

---

## 🧱 Architecture Overview

- **UI** observes state from ViewModels
- **ViewModel** handles business logic & state
- **Domain/Data layers** manage audio processing and sentiment analysis

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or newer
- Android SDK 26+
- Kotlin 1.9+

### Run the App
1. Clone the repository
   ```bash
   git clone https://github.com/dontknow492/Voice-Sentiment-Analyzier.git
