# Football Match Results Generator

A fully offline Android app for simulating and managing football (soccer) competitions using Kotlin and Jetpack Compose.

## Features

### Core Functionality
- **Competition Types**: Create either League competitions or Group Stage + Knockouts competitions
- **Team Management**: Add custom team names and manage team rosters
- **Match Fixtures**: Automatically generated fixtures with round-robin scheduling
- **Results Management**: Enter match results manually or generate them randomly
- **Standings Calculation**: Real-time standings with points, goal difference, and statistics

### Technical Features
- **Offline-First**: No internet connection required
- **Modern UI**: Built with Jetpack Compose and Material Design 3
- **MVVM Architecture**: Clean separation of concerns with ViewModels
- **Room Database**: Local data persistence with SQLite
- **Navigation**: Smooth navigation between screens using Navigation Compose
- **Dark/Light Theme**: Automatic theme switching based on system preferences

## Architecture

The app follows the MVVM (Model-View-ViewModel) architecture pattern:

- **Data Layer**: Room database with DAOs for data access
- **Repository Layer**: Centralized data management
- **ViewModel Layer**: Business logic and state management
- **UI Layer**: Jetpack Compose screens with reactive state

## Database Schema

- **Competitions**: Competition details and configuration
- **Teams**: Team information and group assignments
- **Matches**: Fixture details and results
- **Standings**: Calculated team statistics

## Screens

1. **Home Screen**: List of all competitions with create/delete options
2. **Create Competition**: Setup new competitions with teams and format
3. **Competition Details**: View fixtures, enter results, and see standings

## Getting Started

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle dependencies
4. Build and run on an Android device or emulator

## Requirements

- Android API Level 24+ (Android 7.0)
- Kotlin 2.0+
- Jetpack Compose
- Room Database
- Hilt for dependency injection

## Dependencies

- **UI**: Jetpack Compose, Material Design 3
- **Navigation**: Navigation Compose
- **Database**: Room with Kotlin Coroutines
- **Architecture**: ViewModel, LiveData, StateFlow
- **Dependency Injection**: Hilt

## License

This project is open source and available under the MIT License.
