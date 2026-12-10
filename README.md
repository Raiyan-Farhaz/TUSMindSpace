# TUSMindSpace

TUSMindSpace is an Android application designed to support the mental wellbeing of TUS students. The aim of the application is to help students manage their wellbeing and develop positive daily habits.

## Main Features

- User registration and login
- Mood tracking
- Seven-day mood history graph
- Personal journaling
- Guided meditation with timers and instructions
- Meditation session history
- Daily mood reminders
- Wellbeing resources
- Google Maps and contact services
- User settings

## Technologies

- Kotlin
- Jetpack Compose
- Android Studio
- Navigation Compose
- Room Database
- ViewModel
- Firebase Authentication
- Firebase Cloud Firestore
- Google Maps API
- Figma
- GitHub

## Sprint 1 – Initial Design and Setup

- Initial wireframes created using Figma.
- Android Studio project created.
- Initial screen files created.
- Basic navigation between screens implemented.
- Initial colour scheme and screen layouts designed.

## Further Development

- Improved the user interface using reusable Cards, Buttons and other Jetpack Compose components.
- Implemented Room Database and ViewModels for local data storage.
- Developed the Mood Tracker and Mood History screens.
- Created a seven-day mood graph using Canvas.
- Implemented personal journaling and journal history.
- Developed guided meditation exercises with countdown timers.
- Integrated Firebase for user registration, login and profile storage.
- Integrated Google Maps to display the TUS Moylish Campus location.
- Implemented contact cards to open the phone dialler.
- Added daily mood reminders and notification settings.

## Main Feature Implementation

| Feature | Implementation |
|---|---|
| Login and Registration | Firebase Authentication |
| User Profile | Firebase Cloud Firestore |
| Navigation | NavController and NavHost |
| Local Data Storage | Room Database, DAO and ViewModel |
| Mood History Graph | Canvas, drawLine() and drawCircle() |
| Journal Details | Navigation using journal ID |
| Meditation Timer | LaunchedEffect and delay() |
| Meditation Steps | when statements and forEachIndexed |
| Daily Notifications | AlarmManager and BroadcastReceiver |
| Reminder Time Selection | TimePickerDialog |
| Wellbeing Resources | Google Maps API and Maps Compose |
| Contact Services | Android Intent |

## Application Architecture

The application uses the MVVM architectural approach for local data management.

**User Interface → ViewModel → DAO → Room Database**

Mood records, journal entries, meditation history and notification preferences are stored locally using Room Database. Firebase is used for user authentication and cloud-based profile storage.

## Current Progress

The main features of TUSMindSpace have been implemented. Final testing and project documentation are currently in progress.

## Future Improvements

- Synchronising wellbeing records across devices using Firebase.
- Final App Testing

## Developer

Raiyan Farhaz

BSc (Hons) Mobile and Web Computing

Technological University of the Shannon (TUS)



Basic navigation between screens planned for implementation.

