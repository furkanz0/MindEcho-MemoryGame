# MIND ECHO 🕹️

An advanced color memory game developed using **Java Swing** and the **MIDI sound system**. This is a modern, fast-paced, and multi-mode version of the classic "Simon Says" game, featuring a robust MVC architecture.

## 📖 About the Project
This project is designed to test and improve the user's visual and auditory memory. The player must memorize the sequence of flashing colors and musical notes, then repeat them in the correct order. The application is built using the **Model-View-Controller (MVC)** design pattern for clean code organization.

## ✨ Features

### 🎮 Game Modes
* **Classic Mode:** The standard memory game experience. Watch and repeat.
* **Reverse Mode (Hard):** You must enter the sequence in **reverse order** (Last in, First out).
* **Shuffle Mode:** The positions of the colored buttons **shuffle randomly** after every turn.

### ⚙️ Mechanics
* **3 Difficulty Levels:** Easy (Slow), Normal, and Hard (Fast speeds).
* **Life System:** Start with 3 lives. Earn a **Bonus Life** every 3 levels.
* **Joker System:** A lifeline that replays the sequence if you forget it.
* **Piano Visualization:** An animated piano at the bottom shows the notes being played.
* **Space Theme:** A dynamic particle system animation in the background.

### 💾 Save System
* **High Score:** Automatically saves the highest score and player name to `highscore.txt`.
* **History:** Logs previous game results (Score and Mode) to `gecmis_oyunlar.txt`.

## 🛠️ Technical Details
* **Language:** Java (JDK 8+)
* **GUI:** Java Swing (Custom Painting, Gradients, 2D Graphics)
* **Audio:** `javax.sound.midi` (Dynamic note generation via Synthesizer, no external audio files required).
* **Architecture:** MVC Pattern (Model-View-Controller).
* **Multithreading:** Animations and sound playback are managed in separate threads to prevent the UI from freezing.

## 🚀 How to Run

1. Download or clone the project repository.
2. Open the project in any Java IDE (IntelliJ IDEA, Eclipse, NetBeans).
3. Navigate to the `renkhafizaoyunu` package.
4. Run the `Main.java` file.

## 🎮 Controls
You can play using the **Mouse** or the **Keyboard** shortcuts:

* 🔴 **Red:** `A` Key
* 🟢 **Green:** `S` Key
* 🔵 **Blue:** `D` Key
* 🟡 **Yellow:** `F` Key

---
**Developer:** Furkan Zorlu

**Course:** Software Engineering - Visual Programming