# PawCare 🐾

A native Android pet care management app built with **Kotlin + Android Studio** and **Supabase** as the backend.

## Features
- **Auth** — Email/password sign-up & login via Supabase Auth
- **Pet Profiles** — Add, edit, delete pets with photo upload to Supabase Storage
- **Feeding Schedules** — Manage daily feeding times with AlarmManager reminders
- **Vet Appointments** — Track upcoming vet visits with 1-hour-before notifications
- **Vaccinations** — Record vaccines and get next-due reminders
- **Health Notes** — Free-form diary notes per pet
- **Row Level Security** — Each user only sees their own pets (Supabase RLS)

## Setup

### 1. Supabase
1. Create a project at [supabase.com](https://supabase.com)
2. Run `supabase_schema.sql` in your Supabase SQL editor
3. Note your **Project URL** and **anon public key**

### 2. Android Project
1. Open this folder in **Android Studio** (File > Open)
2. Edit `local.properties` and add:
   ```
   SUPABASE_URL=https://your-project-ref.supabase.co
   SUPABASE_ANON_KEY=your-anon-key-here
   ```
3. Sync Gradle and run on a device/emulator (API 26+)

## Tech Stack
| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | XML Layouts + Material Design 3 |
| Architecture | MVVM (ViewModel + LiveData) |
| Backend | Supabase (Postgres + Auth + Storage) |
| Networking | supabase-kt + Ktor |
| Image Loading | Glide |
| Notifications | AlarmManager + WorkManager |

## Project Structure
```
app/src/main/java/com/pawcare/app/
├── PawCareApp.kt           # Application class, notification channels
├── SplashActivity.kt       # Auth state check on launch
├── MainActivity.kt         # Host for PetListFragment
├── data/
│   ├── SupabaseClient.kt   # Supabase singleton
│   ├── models/Models.kt    # Data classes (Pet, Feeding, Vet, etc.)
│   └── repository/         # One repo per table
├── auth/                   # Login, Signup, AuthViewModel
├── pets/                   # Pet list, detail, add/edit, adapter
├── feeding/                # Feeding CRUD + ViewModel
├── vet/                    # Vet appointments CRUD + ViewModel
├── vaccinations/           # Vaccinations CRUD + ViewModel
├── notes/                  # Health notes CRUD + ViewModel
└── reminders/              # AlarmManager scheduler + BroadcastReceiver + Worker
```
