# Stickman Pro Combat (Android)

Physics-based 2D stickman fighting game with dynamic combos, skeletal animation, and CPU AI sparring built for Android with Kotlin and Jetpack Compose.

## Features
- **Combat Mechanics**: Real-time 60 FPS combat simulation with punches (jab, cross), heavy roundhouse kicks, launcher uppercuts, invulnerable burst dashes, defensive blocking, and dual ultimate moves.
- **Skeletal Stickman Animation**: Procedural vector stickman physics and animations with custom joint tracking, hitsparks, slash effects, floating combat damage, and screen rumble.
- **Ranked Progression**: 24 ranked tiers from Novice I to True God with XP progression and matchmaking against AI bots scaled to your rank.
- **Multiple Game Modes**:
  - **Ranked Duel**: Battle scaling AI opponents to climb the competitive ladder.
  - **Quick Match**: Casual match with adjustable bot difficulty (Easy to God Mode).
  - **Training Dojo**: Practice against a Static Dummy or dynamic sparring AI across 3 distinct arenas (Classic Cyber Grid, Sub-Zero Glacier Tundra, Traditional Timber Dojo).
- **Roster & Customization**: Multiple fighter archetypes with distinct combat statistics (Speed, Power, Combos, Range) and unique dual ultimates, unlockable with earned coins.
- **Retention & Rewards**: Interactive Supply Wheel prize spinner and Daily Missions rewarding coins and XP.

## Architecture & Toolchain
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material 3)
- **Build System**: Gradle (Kotlin DSL), Android Gradle Plugin 9.1.1 with built-in Kotlin support
- **Target SDK**: Android 36 (minSdk 24)
