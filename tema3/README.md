# Gotify SMS - Android Notification App

Aplicație Android similară cu Gotify/Ntfy care primește și afișează notificări prin SMS.

## Funcționalități

- **Recepție SMS**: Aplicația interceptează SMS-urile primite automat
- **Stocare persistentă**: Toate notificările sunt salvate în baza de date Room
- **Interfață modernă**: UI frumos construit cu Jetpack Compose și Material Design 3
- **Notificări**: Afișează notificări Android pentru fiecare SMS primit
- **Gestionare notificări**: 
  - Vizualizare listă cu toate notificările
  - Ștergere individuală a notificărilor
  - Ștergere totală a tuturor notificărilor
- **Permisiuni runtime**: Solicită automat permisiunile necesare

## Arhitectură

### Componente principale:

1. **Database Layer** (`data/`)
   - `NotificationEntity.kt` - Model de date pentru notificări
   - `NotificationDao.kt` - Data Access Object pentru operații cu baza de date
   - `AppDatabase.kt` - Baza de date Room

2. **Receiver Layer** (`receiver/`)
   - `SmsReceiver.kt` - BroadcastReceiver care interceptează SMS-urile

3. **UI Layer**
   - `MainActivity.kt` - Activitate principală cu UI Compose
   - Afișare listă notificări cu animații
   - Gestionare permisiuni

## Tehnologii utilizate

- **Kotlin** - Limbaj de programare
- **Jetpack Compose** - Framework UI modern
- **Room Database** - Persistență date
- **Material Design 3** - Design system
- **Coroutines & Flow** - Programare asincronă

## Permisiuni necesare

- `RECEIVE_SMS` - Pentru a primi SMS-uri
- `READ_SMS` - Pentru a citi conținutul SMS-urilor
- `POST_NOTIFICATIONS` - Pentru a afișa notificări (Android 13+)

## Cum funcționează

1. Utilizatorul instalează aplicația
2. La prima pornire, aplicația solicită permisiunile necesare
3. Când sosește un SMS:
   - `SmsReceiver` interceptează mesajul
   - Salvează notificarea în baza de date
   - Afișează o notificare Android
4. Utilizatorul poate vizualiza toate notificările în aplicație
5. Notificările pot fi șterse individual sau toate odată

## Build

```bash
./gradlew assembleDebug
```

## Instalare

```bash
./gradlew installDebug
```

