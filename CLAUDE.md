# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

MyEnglish is a bilingual English learning application with an Android client (Kotlin + Jetpack Compose) and Python Flask backend. The app uses spaced repetition (SM-2 algorithm) for vocabulary learning and integrates Alibaba's Qwen AI for keyword extraction.

## Development Commands

### Android Client
- **Build debug APK**: `gradlew.bat assembleDebug` (Windows) or `./gradlew assembleDebug` (Unix)
- **Clean build**: `gradlew.bat clean` (Windows) or `./gradlew clean` (Unix)
- **Run unit tests**: `gradlew.bat test` (Windows) or `./gradlew test` (Unix)
- **Run instrumented tests**: `gradlew.bat connectedAndroidTest` (Windows) or `./gradlew connectedAndroidTest` (Unix)
- **Install to device**: `gradlew.bat installDebug` (Windows) or `./gradlew installDebug` (Unix)

### Flask Server
- **Start server**: `cd server && python run.py` (runs on http://localhost:5000)
- **Install dependencies**: `cd server && pip install -r requirements.txt`
- **Database migrations**:
  - `flask db init` (first time only)
  - `flask db migrate -m "description"`
  - `flask db upgrade`

## Architecture

### Android (MVVM + Clean Architecture)
- **UI Layer**: Jetpack Compose screens in `feature/` packages (home, wordadd, aiextract, profile)
- **Navigation**: Single-activity architecture with bottom navigation using Navigation Compose
- **Data Layer**: Room database with DAOs, entities for Word, User, LearningProgress
- **Dependency Injection**: Hilt modules in `di/` provide database and network instances
- **Entry point**: `MyEnglishApplication.kt` (Hilt-enabled Application class) and `MainActivity.kt`

### Flask Backend
- **Application factory pattern**: `app/__init__.py` creates Flask app with blueprints
- **Blueprints**: Modular API routes in `app/api/` (auth, words, users, ai)
- **Database**: SQLAlchemy ORM with models in `app/models/`
- **Authentication**: JWT tokens via Flask-JWT-Extended
- **AI Integration**: Alibaba DashScope API for keyword extraction

## Key Technical Details

### Database Schema
Three main tables (both Android Room and Flask SQLAlchemy):
- **words**: Vocabulary entries with translations, phonetics, examples
- **users**: User accounts with authentication
- **learning_progress**: SM-2 algorithm tracking (easeFactor, interval, repetitions)

### API Structure
All API routes prefixed with `/api/`:
- `/api/auth` - Registration, login, token verification
- `/api/words` - CRUD operations for vocabulary
- `/api/users` - User profiles and learning statistics
- `/api/ai` - Keyword extraction using Qwen AI

### Navigation Model
Four-tab bottom navigation with single-activity architecture. Each tab maps to a feature:
1. Home (face icon) - Spaced repetition learning interface
2. WordAdd (add icon) - Manual word entry and batch import
3. AiExtract (star icon) - AI-powered keyword extraction
4. Profile (person icon) - User account and statistics

## Environment Configuration

Server requires these environment variables (set in `server/.env` or system environment):
- `SECRET_KEY` - Flask secret key
- `JWT_SECRET_KEY` - JWT token signing key
- `DASHSCOPE_API_KEY` - Alibaba Qwen AI API key
- `DATABASE_URL` - Optional (defaults to SQLite in server directory)
- `FLASK_ENV` - Environment (development/production/testing)

## Important Development Notes

- Android uses `fallbackToDestructiveMigration()` for Room database (suitable for development, not production)
- Server creates tables automatically on startup via `db.create_all()`
- CORS is enabled for all origins on `/api/*` routes
- All database operations use coroutines/Flow in Android, SQLAlchemy ORM in Flask
