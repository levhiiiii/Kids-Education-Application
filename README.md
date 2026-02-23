# Kids Educational App

A comprehensive Android educational application designed for children ages 3-7, featuring interactive learning modules for alphabets, numbers, colors, shapes, animals, drawing, and more — all powered by voice commands, AI image recognition, and fun multimedia content.

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [App Architecture](#app-architecture)
- [Screen Flow](#screen-flow)
- [Module Details](#module-details)
  - [Home & Navigation](#1-home--navigation)
  - [Alphabet Learning](#2-alphabet-learning)
  - [Number & Math Learning](#3-number--math-learning)
  - [Colors & Shapes](#4-colors--shapes)
  - [Animals, Birds & Flowers](#5-animals-birds--flowers)
  - [Drawing & Coloring](#6-drawing--coloring)
  - [Voice Assistant & AI](#7-voice-assistant--ai)
  - [Video Library](#8-video-library)
  - [Quiz & Games](#9-quiz--games)
- [Voice Commands Reference](#voice-commands-reference)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Setup & Build](#setup--build)
- [Design System](#design-system)
- [Permissions](#permissions)
- [Credits](#credits)

---

## Overview

Kids Educational App is a feature-rich Android application that makes learning fun and interactive for young children. It combines visual learning, audio pronunciation, interactive drawing, AI-powered image recognition, voice commands, video lessons, and quiz games into a single cohesive experience.

### Key Highlights

- **40+ Voice Commands** — Kids can speak to navigate, learn, and play
- **AI Image Recognition** — Camera & gallery image analysis using Imagga API
- **Interactive Drawing** — Trace alphabets, numbers, and shapes with color tools
- **Coloring Book** — Fill colors with bucket tool, undo/redo, and save to gallery
- **Video Library** — 17+ educational videos across 6 categories
- **Quiz Mode** — 30+ questions with text and image-based challenges
- **Audio Learning** — 117+ MP3 audio files for pronunciation
- **Personalized** — Saves child's name for personalized greetings
- **Beautiful UI** — Kid-friendly design with animations, gradients, and a panda mascot

---

## Features

### Learning Modules
| Module | Description |
|--------|------------|
| Alphabets A-Z | Learn letters with images, audio pronunciation, and swipe navigation |
| Numbers 0-100 | Number recognition with word forms ("25" = "Twenty Five") |
| Multiplication Tables | Interactive tables 1-20 with audio playback |
| Colors | 12 colors with visual display and pronunciation |
| Shapes | 6 shapes — circle, square, triangle, rectangle, diamond, star |
| Fruits | 7 fruits with images and audio |
| Flowers | 20 flowers with images and audio |
| Animals | Carousel browser with audio for each animal |
| Birds | 11 birds with horizontal carousel and audio |
| Body Parts | 6 body parts with interactive popup zoom |

### Interactive Activities
| Activity | Description |
|----------|------------|
| Draw Alphabets | Trace/draw A-Z with color selection and undo/redo |
| Draw Numbers | Trace/draw numbers with adjustable eraser |
| Draw Shapes | Trace circle, square, triangle with guided outlines |
| Coloring Book | 9 coloring pages with bucket fill, 5 colors, save to gallery |
| Body Part Puzzle | Drag-and-drop puzzle matching body parts to locations |

### AI & Voice Features
| Feature | Description |
|---------|------------|
| Voice Assistant | 40+ voice commands for navigation, learning, and fun |
| Camera Scan | Take photo and AI identifies the object |
| Gallery Upload | Pick image from gallery for AI analysis |
| Text-to-Speech | All responses spoken aloud at child-friendly speed |
| Quiz Mode | 30+ questions with text and image-based challenges |

### Video Library
| Category | Videos |
|----------|--------|
| ABC | Alphabet Song, ABC Learning |
| Math | Numbers Song, Counting Video |
| Rhymes | Twinkle Twinkle, Baa Baa Black Sheep |
| Animals | Animal Song, Animal Fun |
| Colors | Colors Learning, Color Song |
| Shapes | Shapes Video, Shapes Song |

---

## App Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    MainActivity                          │
│                  (Splash Screen)                         │
│              Animated Panda + Welcome                    │
└──────────────────────┬──────────────────────────────────┘
                       │
                       v
┌─────────────────────────────────────────────────────────┐
│                  NameEntryActivity                       │
│             Enter Child's Name                           │
│         Saved to SharedPreferences                       │
└──────────────────────┬──────────────────────────────────┘
                       │
                       v
┌─────────────────────────────────────────────────────────┐
│                   HomeActivity                           │
│              Main Dashboard (4 Cards)                    │
│                                                         │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌────────┐  │
│  │Kids Learn│  │   Draw   │  │  Voice   │  │  Math  │  │
│  │          │  │          │  │Assistant │  │ Videos │  │
│  └────┬─────┘  └────┬─────┘  └────┬─────┘  └───┬────┘  │
└───────┼──────────────┼─────────────┼────────────┼───────┘
        │              │             │            │
        v              v             v            v
   KidsLearn      DrawActivity   VoiceAssistant  MathsActivity
   Activity
```

### Learning Flow

```
KidsLearnActivity
├── AlphabetActivity (ViewPager2 + Tabs)
│   ├── AlphabetFragment → Alphalatter (A-Z details)
│   ├── FruitFragment → FruitActivity (7 fruits)
│   └── AnimalFragment (carousel browser)
│
├── BfbActivity (ViewPager2 + Tabs)
│   ├── FlowersFragment → Flower (20 flowers)
│   ├── BirdFragment (11 birds carousel)
│   └── BodyPartFragment → BodyPartPuzzle
│
├── ColorsActivity → ColorActivity (12 colors)
└── ShapesActivity → DrawShapeActivity
```

### Drawing Flow

```
DrawActivity
├── DrowAlphabetActivity → AlphabetDrawActivity (trace A-Z)
├── NumbersActivity → DrawNumberActivity (trace numbers)
├── ColorsActivity (color learning)
└── FillColorActivity → FillActivity (coloring book)
```

### Video Flow

```
KidsLibraryActivity
├── VideoListActivity (category list)
│   └── VideoPlayerActivity (fullscreen player)
│       ├── Voice commands: pause, next, back
│       └── Auto-play next video
```

---

## Module Details

### 1. Home & Navigation

**MainActivity (Splash Screen)**
- Animated panda mascot with floating effect
- Speech bubble with welcome text
- Text-to-speech greeting
- "Let's Go!" button navigates to name entry

**NameEntryActivity**
- Child enters their name
- Input validation with shake animation on empty input
- Name saved to SharedPreferences for personalization
- Panda mascot encourages input

**HomeActivity (Dashboard)**
- Personalized greeting: "Hello, [Name]!"
- 4 learning category cards in a grid:
  - Kids Learn (green) — Alphabets, Fruits, Animals, Colors, Shapes
  - Draw (orange) — Drawing and coloring activities
  - Voice Assistant (blue) — AI-powered voice interaction
  - Math Videos (purple) — Video library and math learning
- Floating panda mascot
- "Change Name" option at bottom

---

### 2. Alphabet Learning

**AlphabetActivity** — Tab-based hub with ViewPager2
- Tab 1: Alphabets (A-Z grid)
- Tab 2: Fruits (list of 7 fruits)
- Tab 3: Animals (horizontal carousel)

**AlphabetFragment** — 4-column grid of 26 letters
- Scale animation on tap
- Navigates to Alphalatter for details

**Alphalatter** — Individual letter detail view
- Large letter display with image
- Audio pronunciation via MediaPlayer
- Swipe gesture for next/previous
- Navigation buttons (Prev / Next)

**AlphabetDrawActivity** — Trace & draw letters
- Drawing canvas with letter outline
- Color palette: Red, Blue, Green
- Tools: Eraser, Undo, Redo
- Navigate between letters (A-Z)
- Background music support

---

### 3. Number & Math Learning

**NumberActivity** — Numbers grid (1-100)
- 3-column RecyclerView grid
- Single tap: view number details
- Long press: draw/trace number

**NumActivity** — Number detail view
- Large number display
- Word form conversion (e.g., "42" → "Forty Two")
- Audio pronunciation via TextToSpeech
- Navigation buttons (Prev / Next)

**DrawNumberActivity** — Trace & draw numbers
- Drawing canvas with number outline
- Color buttons and eraser
- Adjustable eraser size via SeekBar
- Save drawing to gallery

**TablesActivity** — Multiplication tables
- Manual input (1-10) or grid selection (1-20)
- Animated display: "6 x 2 = 12"
- Play/Pause audio recitation
- Speech rate optimized for children (slower)

**TablesGridActivity** — Quick table selection
- 4-column grid of numbers 1-20
- Vibrant color palette per number
- Tap to open table

---

### 4. Colors & Shapes

**ColorsActivity** — 12 colors in dynamic grid
- Programmatically generated color cards
- Color name + swatch display
- Bounce animation on selection

**ColorActivity** — Individual color detail
- Large color image display
- Audio pronunciation
- Navigation (Prev / Replay / Next)

**ShapesActivity** — 6 shape cards
- Circle, Square, Triangle, Rectangle, Diamond, Star
- Audio playback for each shape name
- "Draw Shapes" button to practice

**DrawShapeActivity** — Trace shapes
- Guided dotted outlines for tracing
- Color selection tools
- Voice prompts for encouragement

---

### 5. Animals, Birds & Flowers

**AnimalFragment** — Horizontal carousel
- Center-scaled thumbnail selection
- Large preview image with animation
- Audio pronunciation for each animal

**BirdFragment** — 11 birds carousel
- Same carousel UX as animals
- Audio playback on selection

**FlowersFragment** — 3-column grid of 20 flowers
- Tap to view flower detail

**Flower** — Individual flower detail
- Large image with flower name
- Audio pronunciation
- Swipe and button navigation

**FruitFragment** — List of 7 fruits
- Animated list with fall-down effect
- Tap to view fruit detail

**FruitActivity** — Individual fruit detail
- Image, name, and audio
- Swipe gesture navigation

**BodyPartFragment** — Interactive body parts
- 6 body parts in 2-column grid
- Tap image for popup zoom dialog
- Glow effect on selected part
- Audio pronunciation
- "Puzzle" button for drag-and-drop game

**BodyPartPuzzle** — Drag & drop puzzle
- Drag body part images to correct target zones
- Visual feedback: correct = image appears, wrong = shake animation
- Sound effects (correct/wrong/complete)
- Star achievement system

---

### 6. Drawing & Coloring

**DrawActivity** — Drawing hub with 4 options
- Draw Alphabets, Numbers, Colors, Fill Colors
- Background music
- Card-based navigation

**DrawingView** — Custom canvas (advanced)
- Undo/Redo with stack-based history
- Bucket fill with flood-fill algorithm
- Color tolerance for fill accuracy
- Adjustable eraser size
- Base image support for tracing/coloring

**FillColorActivity** — Coloring book selection
- 9 line art images (animals, objects)
- 2-column grid with bounce animations

**FillActivity** — Interactive coloring
- 5 color buttons + bucket fill tool
- Undo/Redo support
- Save finished artwork to device gallery
- Sound effects for interactions
- Star achievement tracking

---

### 7. Voice Assistant & AI

**VoiceAssistant** — Central AI interaction hub

```
┌─────────────────────────────────────┐
│        Kids Voice Assistant          │
├─────────────────────────────────────┤
│  ┌─────────────────────────────┐    │
│  │     Assistant Says:          │    │
│  │     "Say something..."       │    │
│  └─────────────────────────────┘    │
│                                     │
│  [Speak]  [Camera]  [Upload]        │
│                                     │
│  ┌─────────────────────────────┐    │
│  │      Image Preview           │    │
│  └─────────────────────────────┘    │
│                                     │
│  "Try saying: Alphabet, Numbers..." │
│                                     │
│       [All Commands]                │
└─────────────────────────────────────┘
```

**Three Input Modes:**
1. **Speak** — Voice recognition via Google Speech API
2. **Camera** — Capture photo for AI analysis
3. **Upload** — Pick image from gallery for AI analysis

**AIImageAnalyzer** — Imagga API integration
- Sends captured/uploaded image as multipart JPEG
- Returns top detected object tag
- Callback pattern for async results
- Basic auth with Imagga credentials

**Voice Command Categories:**
- Video playback ("Play alphabet video")
- Topic learning ("Tell me about fruits")
- Quiz/Game ("Quiz time", "Game time")
- Alphabet Q&A ("A for?", "B for?")
- Knowledge questions ("What is the sun?")
- Math ("What is 2 + 2?")
- Greetings ("Hello", "How are you?")
- Navigation ("Open library", "Show videos")

**CommandsActivity** — Searchable command reference
- Full list of 40+ available voice commands
- Search/filter functionality
- Tap to hear command spoken aloud

---

### 8. Video Library

**KidsLibraryActivity** — 6 category cards
- ABC, Math, Rhymes, Animals, Colors, Shapes

**VideoListActivity** — Category video list
- Custom styled list items with play icons
- Bounce animation on selection

**VideoPlayerActivity** — Fullscreen video player
- Landscape orientation
- Controls: Back, Pause/Play, Next, Voice
- Voice commands within player:
  - "Pause" — Pause current video
  - "Next" — Skip to next video
  - "Back" — Return to library
- Auto-play next video on completion
- Progress tracking (watched count saved)

**Available Videos (17 total):**

| Category | Video Files |
|----------|------------|
| ABC | alphabet.mp4, abcd_song.mp4, abc_song.mp4 |
| Math | numbers.mp4, counting.mp4 |
| Rhymes | twinkle.mp4, baa_baa.mp4, jonny_song.mp4 |
| Animals | animals.mp4, animal_song.mp4 |
| Colors | colors.mp4, color_song.mp4 |
| Shapes | shapes.mp4, shapes_song.mp4 |

---

### 9. Quiz & Games

**Quiz Mode** (within Voice Assistant)
- 30+ questions across categories:
  - Math (2+2, days in week)
  - Colors (color of sky)
  - Alphabet (A is for?)
  - Animals (cow sound)
  - Body parts, fruits, birds, flowers, numbers
- **Image Quiz** — Shows picture, child identifies object
- Random mix of text and image questions
- Voice feedback: "Correct!" or "Oops! The answer is..."
- Say "Stop quiz" or "Exit game" to end

**Body Part Puzzle** (within Body Parts section)
- Drag body part images to correct target slots
- Visual + audio feedback
- Star rewards on completion

---

## Voice Commands Reference

### Video Commands
| Command | Action |
|---------|--------|
| "Play alphabet video" | Opens ABC video player |
| "Play numbers video" | Opens Math video player |
| "Play poems video" / "Play rhyme" | Opens Rhymes video player |
| "Play animals video" | Opens Animals video player |
| "Play colors video" | Opens Colors video player |
| "Play shapes video" | Opens Shapes video player |
| "Show video list" / "Open library" | Opens video library |

### Topic Commands
| Command | Action |
|---------|--------|
| "Alphabet" / "ABC" | Opens alphabet video |
| "Numbers" | Opens numbers video |
| "Animals" | Opens animals video |
| "Shapes" | Opens shapes video |
| "Rhyme" / "Poem" | Opens rhymes video |
| "Tell me about fruits" | Shows fruit info + image |
| "Tell me about birds" | Shows bird info + image |
| "Tell me about colors" | Shows color info + image |
| "Tell me about flowers" | Shows flower info + image |
| "Tell me about body parts" | Shows body parts info + image |

### Quiz & Game Commands
| Command | Action |
|---------|--------|
| "Quiz time" / "Game time" | Starts quiz mode |
| "Start quiz" / "Start game" | Starts quiz mode |
| "Let's play" / "Play game" | Starts quiz mode |
| "Stop quiz" / "Exit game" | Ends quiz mode |

### Alphabet Commands (A-Z)
| Command | Response |
|---------|----------|
| "A for" | "A is for Apple!" |
| "B for" | "B is for Ball!" |
| ... | ... (all 26 letters) |
| "Z for" | "Z is for Zebra!" |

### Knowledge Questions
| Command | Response |
|---------|----------|
| "What is 2 + 2?" | "2 plus 2 equals 4!" |
| "How many days in a week?" | Lists all 7 days |
| "How many months in a year?" | Lists all 12 months |
| "What is the sun?" | "The Sun is a big star..." |
| "What color is the sky?" | "The sky is blue!" |
| "What sound does a cow make?" | "A cow goes moo!" |
| "Capital of India?" | "New Delhi!" |
| "Capital of France?" | "Paris!" |
| "How many fingers?" | "We have 10 fingers!" |

### Greetings
| Command | Response |
|---------|----------|
| "Hello" / "Hi" | "Hello my friend! How are you?" |
| "How are you?" | "I am happy and ready to learn!" |
| "What is your name?" | "I am your learning buddy!" |
| "Thank you" | "You're welcome!" |
| "Bye" | "Bye bye! See you next time!" |

---

## Tech Stack

| Technology | Usage |
|-----------|-------|
| **Language** | Java 11 |
| **Min SDK** | 24 (Android 7.0 Nougat) |
| **Target SDK** | 36 (Android 15) |
| **UI Framework** | Android Views (XML Layouts) |
| **HTTP Client** | OkHttp 4.9.3 |
| **Image Loading** | Glide 4.15.1 + Picasso 2.8 |
| **AI API** | Imagga Image Recognition API |
| **Voice Input** | Android SpeechRecognizer |
| **Voice Output** | Android TextToSpeech |
| **Video Player** | Android VideoView |
| **Navigation** | ViewPager2 + TabLayout |
| **Storage** | SharedPreferences |
| **Animations** | Android Animation Framework |
| **Font** | Baloo 2 (Google Fonts) |
| **Build** | Gradle 8.13 |

---

## Project Structure

```
app/
├── src/main/
│   ├── java/com/example/kidseducationalapp/
│   │   ├── MainActivity.java              # Splash screen
│   │   ├── NameEntryActivity.java         # Name input
│   │   ├── HomeActivity.java              # Main dashboard
│   │   │
│   │   ├── # Learning Modules
│   │   ├── KidsLearnActivity.java         # Learning hub
│   │   ├── AlphabetActivity.java          # Alphabet tabs
│   │   ├── AlphabetFragment.java          # A-Z grid
│   │   ├── Alphalatter.java               # Letter detail
│   │   ├── NumberActivity.java            # Numbers 1-100
│   │   ├── NumActivity.java               # Number detail
│   │   ├── ColorsActivity.java            # Colors grid
│   │   ├── ColorActivity.java             # Color detail
│   │   ├── ShapesActivity.java            # Shapes grid
│   │   ├── FruitActivity.java             # Fruit detail
│   │   ├── FruitFragment.java             # Fruit list
│   │   ├── Flower.java                    # Flower detail
│   │   ├── Flowerimg.java                 # Flower grid adapter
│   │   ├── FlowersFragment.java           # Flower grid
│   │   ├── AnimalFragment.java            # Animal carousel
│   │   ├── BirdFragment.java              # Bird carousel
│   │   ├── BodyPartFragment.java          # Body parts grid
│   │   ├── BodyPartPuzzle.java            # Drag-drop puzzle
│   │   ├── BfbActivity.java               # Flowers/Birds/Body tabs
│   │   │
│   │   ├── # Math Module
│   │   ├── MathsActivity.java             # Math hub
│   │   ├── TablesActivity.java            # Multiplication tables
│   │   ├── TablesGridActivity.java        # Table number grid
│   │   ├── TablesStartActivity.java       # Table input
│   │   │
│   │   ├── # Drawing Module
│   │   ├── DrawActivity.java              # Drawing hub
│   │   ├── DrawingView.java               # Advanced drawing canvas
│   │   ├── DrawingViewA.java              # Simple drawing canvas
│   │   ├── AlphabetDrawActivity.java      # Draw letters
│   │   ├── DrowAlphabetActivity.java      # Letter selection
│   │   ├── DrawNumberActivity.java        # Draw numbers
│   │   ├── DrawShapeActivity.java         # Draw shapes
│   │   ├── FillColorActivity.java         # Coloring book selection
│   │   ├── FillActivity.java              # Interactive coloring
│   │   │
│   │   ├── # Voice & AI Module
│   │   ├── VoiceAssistant.java            # Voice command hub
│   │   ├── AIImageAnalyzer.java           # Imagga API integration
│   │   ├── CommandsActivity.java          # Command reference
│   │   ├── OfflineDetector.java           # Offline fallback
│   │   │
│   │   ├── # Video Module
│   │   ├── KidsLibraryActivity.java       # Video library
│   │   ├── VideoListActivity.java         # Video list
│   │   ├── VideoPlayerActivity.java       # Video player
│   │   │
│   │   ├── # Adapters
│   │   ├── MyAdapter.java                 # ViewPager adapter 1
│   │   ├── MyAdapter1.java                # ViewPager adapter 2
│   │   ├── AlphabetAdapter.java           # Alphabet RecyclerView
│   │   ├── NumberAdapter.java             # Number RecyclerView
│   │   │
│   │   └── # Utilities
│   │       ├── QuizManager.java           # Quiz logic
│   │       └── DataCollectionActivity.java # Image upload
│   │
│   └── res/
│       ├── layout/          # 53 XML layout files
│       ├── drawable/         # 98 drawable resources (XML + images)
│       ├── raw/              # 139 media files (MP3 + MP4 + WAV)
│       ├── anim/             # 16 animation files
│       ├── font/             # 5 Baloo2 font files
│       ├── values/
│       │   ├── colors.xml    # App color palette
│       │   ├── strings.xml   # String resources
│       │   └── themes.xml    # App theme
│       └── mipmap/           # App launcher icons
│
├── build.gradle              # App-level build config
└── proguard-rules.pro        # ProGuard rules
```

---

## Setup & Build

### Prerequisites
- Android Studio (Arctic Fox or later)
- JDK 11 or higher (Android Studio bundles JDK 21)
- Android SDK 36
- Android Emulator or physical device (API 24+)

### Build Steps

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd KidsEducationalApp
   ```

2. **Open in Android Studio**
   - File > Open > Select the project folder
   - Wait for Gradle sync to complete

3. **Build Release APK**
   ```bash
   # Set Java Home (if needed)
   export JAVA_HOME="/path/to/android-studio/jbr"

   # Build release APK
   ./gradlew assembleRelease
   ```

4. **Output APK Location**
   ```
   app/build/outputs/apk/release/app-release.apk
   ```

5. **Install on Device/Emulator**
   ```bash
   adb install -r app/build/outputs/apk/release/app-release.apk
   ```

### API Configuration

The app uses **Imagga API** for image recognition. To use your own credentials, update [AIImageAnalyzer.java](app/src/main/java/com/example/kidseducationalapp/AIImageAnalyzer.java):

```java
private static final String AUTH_HEADER = "Basic <your-base64-credentials>";
private static final String TAGS_URL = "https://api.imagga.com/v2/tags";
```

---

## Design System

### Color Palette

| Color | Hex | Usage |
|-------|-----|-------|
| Pastel Yellow | `#FFF9C4` | Main background |
| Light Gray Blue | `#F6F7FB` | Secondary background |
| Orange | `#FF6F00` | Alphabet/Learning accents |
| Green | `#4CAF50` | Nature/Success |
| Purple | `#6A1B9A` | Math/Creative |
| Blue | `#1565C0` | Videos/Voice |
| Pink | `#AD1457` | Flowers/Special |
| Gold | `#FFD700` | Cards/Achievements |

### Typography

| Weight | Font File | Usage |
|--------|-----------|-------|
| Extra Bold (800) | `baloo2_extrabold.ttf` | Titles, headers |
| Semi Bold (600) | `baloo2_semibold.ttf` | Subtitles, buttons |
| Medium (500) | `baloo2_medium.ttf` | Body text, hints |
| Regular (400) | `baloo2_regular.ttf` | General text |

### Animations

| Animation | File | Duration | Usage |
|-----------|------|----------|-------|
| Bounce | `bounce.xml` | 150ms | Button press feedback |
| Pop In | `pop_in.xml` | 600ms | Element entrance |
| Slide Up | `slide_up_fade_in.xml` | 400ms | Content reveal |
| Float | `float_up_down.xml` | 1200ms | Panda mascot |
| Shake | `shake.xml` | 300ms | Error feedback |
| Fade Slide Down | `fade_in_slide_down.xml` | 400ms | Title entrance |
| Scale Up | `scale_up_fade_in.xml` | 500ms | Card entrance |
| Grid Scale | `layout_grid_scale_up.xml` | — | Grid item cascade |
| List Fall | `layout_list_fall_down.xml` | — | List item cascade |

### Staggered Entrance Pattern
Every screen uses a consistent staggered animation pattern:
```
100ms  → Top bar (fade_in_slide_down)
250ms  → Content area (slide_up_fade_in)
400ms  → Interactive elements (pop_in)
550ms  → Hints/info (slide_up_fade_in)
700ms  → Action buttons (scale_up_fade_in)
```

### UI Components

| Component | Style |
|-----------|-------|
| Cards | Frosted glass (semi-transparent white), 16-24dp corners, 6dp elevation |
| Buttons | Gradient backgrounds, 30dp corners, 56dp height |
| Back Button | 40-44dp circle, 4dp elevation |
| Image Cards | Rounded corners, white border, center-crop |
| Speech Bubbles | Soft gradient, 20dp corners, 14dp padding |
| Grid Items | 72dp circular backgrounds, scale animation on tap |

---

## Permissions

| Permission | Purpose |
|-----------|---------|
| `INTERNET` | AI image recognition API calls |
| `RECORD_AUDIO` | Voice command input |
| `CAMERA` | Capture photos for AI analysis |
| `READ_EXTERNAL_STORAGE` | Gallery image upload |
| `ACCESS_NETWORK_STATE` | Network connectivity check |

---

## Media Assets Summary

| Type | Count | Examples |
|------|-------|---------|
| Audio (MP3) | 117 | Alphabet sounds, number names, animal sounds, colors, shapes |
| Video (MP4) | 17 | Educational songs, learning videos |
| Sound Effects (WAV) | 5 | Correct, wrong, complete, bucket fill, erase |
| Drawable Images | 50+ | Fruits, animals, birds, flowers, body parts, panda mascot |
| Drawable XML | 98 | Backgrounds, buttons, cards, shapes |
| Animations | 16 | Bounce, slide, fade, float, shake, scale |
| Fonts | 5 | Baloo 2 family (Regular to Extra Bold) |

---

## Credits

- **Font**: [Baloo 2](https://fonts.google.com/specimen/Baloo+2) by Google Fonts
- **AI Image Recognition**: [Imagga API](https://imagga.com/)
- **HTTP Client**: [OkHttp](https://square.github.io/okhttp/)
- **Image Loading**: [Glide](https://github.com/bumptech/glide) + [Picasso](https://square.github.io/picasso/)
- **Platform**: Android SDK (Google)

---

**Built with love for little learners.**
