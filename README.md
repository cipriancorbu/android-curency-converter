# Android Currency Converter App

## Overview

This Android application demonstrates core Android development concepts through a functional currency converter. The app converts USD to EUR and GBP, supports real-time rate updates from an online API, allows sharing results, and preserves data locally.

The project was developed to demonstrate understanding of Android components including Activities, Intents, Services, Broadcast Receivers, Data Storage, Networking, Layouts, UI elements, and application design principles.

---
## Features

Convert USD to EUR and GBP

Fetch live exchange rates from an online API

Persist exchange rates using SharedPreferences

Share conversion results via other apps (Intent ACTION_SEND)

Two-screen navigation using Activities and Intents

Background Service for networking

BroadcastReceiver to update UI from Service

Data saved across app restarts

Responsive UI using ConstraintLayout and NestedScrollView

## Android Concepts Demonstrated
Activities

The application uses two Activities:

MainActivity – handles conversion and rate updates

SecondActivity – displays and shares the conversion result

## Intents

Explicit Intent used to navigate between Activities [2]

Implicit Intent used to share results via other applications [2]

## Services

A background Service (RatesService) fetches exchange rates from a remote API [3].

### Broadcast Receivers

A dynamically registered BroadcastReceiver receives updated rates from the Service and updates the UI [4].

### Data Storage

SharedPreferences is used to:

Persist exchange rates

Store last update time

Restore data after app restart [5]

### Networking

The app connects to a public exchange rate API [7].
HTTP requests are executed on a background thread following Android networking best practices [6].

### Layouts

ConstraintLayout for responsive UI

NestedScrollView for screen adaptability

### Views / Widgets

EditText (user input)

TextView (display results and status)

Buttons (convert, reset, refresh, share, navigate)

### Themes / Styles

The application uses a custom Material-based theme defined in styles.xml.

### Code Readability

Clean structure

Meaningful variable names

Comments explaining key logic

Separation of concerns (UI / Service / Receiver)

### App Architecture

MainActivity
→ Starts RatesService
→ Service fetches data from API
→ Service sends Broadcast
→ BroadcastReceiver updates UI and saves data

### How to Run

Open project in Android Studio

Build and run on Emulator or Android device (API 26+ recommended)

Enter USD value

Convert to EUR or GBP

Tap Refresh Rates to fetch live rates

Tap Next Screen to view and share result

### Permissions

The application requires:

INTERNET

ACCESS_NETWORK_STATE

### Limitations

Uses a free public API (no API key required)

Requires internet connection for live rate updates

Not designed for financial precision

## References 

[1] N. Smyth, Android Studio Giraffe Essentials – Kotlin Edition. Payload Media, 2023.

[2] Android Developers, “Activities and Intents.” [Online]. Available: https://developer.android.com/guide/components/intents-filters

[3] Android Developers, “Services Overview.” [Online]. Available: https://developer.android.com/guide/components/services

[4] Android Developers, “Broadcast Receivers.” [Online]. Available: https://developer.android.com/guide/components/broadcasts

[5] Android Developers, “SharedPreferences Data Storage.” [Online]. Available: https://developer.android.com/training/data-storage/shared-preferences

[6] Android Developers, “Networking and Background Work.” [Online]. Available: https://developer.android.com/training/basics/network-ops

[7] Exchange Rate API, “Exchange Rates API.” [Online]. Available: https://open.er-api.com/

## Author
Ciprian-Constantin Corbu
