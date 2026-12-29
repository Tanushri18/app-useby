# UseBy

**Scan it. Track it. Use it in time.**

UseBy is an Android app that helps you waste less food. Scan a product's barcode, add its expiry date, and get a reminder before it goes off.

> **Status:** in early development. The features below are planned for version 1 and are ticked off as they land.

<!-- Add screenshots or a short demo GIF here once the first screens are ready. -->

## Features

### Version 1

- [ ] Scan a barcode with the camera to look up a product
- [ ] See the product's name, brand, image and nutrition details
- [ ] Add a product by hand when the barcode isn't found
- [ ] Set an expiry date and quantity for each item
- [ ] View the pantry sorted by what expires first
- [ ] Get a reminder before an item expires
- [ ] Mark items as used or thrown away
- [ ] Browse and edit the pantry offline

### Later

- [ ] Read expiry dates from packaging with text recognition
- [ ] Home screen widget for items expiring soon
- [ ] Waste statistics over time
- [ ] Shopping list built from used items

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM with a repository layer |
| Async | Coroutines, Flow |
| Dependency injection | Hilt |
| Local storage | Room |
| Networking | Retrofit, OkHttp |
| Camera and scanning | CameraX, ML Kit Barcode Scanning |
| Reminders | WorkManager, notifications |
| Images | Coil |
| Testing | JUnit, Turbine, Compose UI tests |

## Architecture

Room is the single source of truth. The UI only reads from the database, so the pantry works without a connection. The network is used to look up products that haven't been scanned before.

```mermaid
flowchart LR
    UI[Compose UI] --> VM[ViewModel]
    VM --> Repo[Repository]
    Repo --> DB[(Room)]
    Repo --> API[Open Food Facts API]
    Worker[WorkManager] --> Repo
    Worker --> Notif[Expiry notification]
```

**Scan flow**

1. CameraX passes frames to ML Kit, which detects the barcode on the device.
2. The repository checks Room for that barcode.
3. If it isn't there, the repository requests it from Open Food Facts and saves the result.
4. The user adds an expiry date, because standard retail barcodes don't contain one.
5. A daily WorkManager job finds items that expire soon and shows a notification.

## Getting started

You need a recent version of Android Studio and, ideally, a physical device for barcode scanning.

1. Clone this repository.
2. Open the project in Android Studio and let Gradle sync.
3. Run the `app` configuration.

No API key is needed to look up products.

To run the unit tests:

```bash
./gradlew test
```

## Permissions and privacy

| Permission | Why it is needed |
|---|---|
| Camera | Scan barcodes |
| Notifications | Send expiry reminders (Android 13 and later) |
| Internet | Look up products |

- There is no account and no UseBy server. Your pantry is stored on your device.
- Barcode images are processed on the device.
- When a product is looked up, its barcode number is sent to Open Food Facts.

## Data source

Product data comes from [Open Food Facts](https://world.openfoodfacts.org), a community-maintained database available under the [Open Database License](https://opendatacommons.org/licenses/odbl/1-0/). Entries can be incomplete or wrong, so always check the packaging for allergens and dates.

## License

To be decided.
