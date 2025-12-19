# Firebase Cloud Database Setup Guide

This guide will help you set up Firebase Firestore for cloud database storage, ensuring all users have access to the same up-to-date information.

## Why Firebase?

✅ **Real-time sync** - Changes appear instantly on all devices  
✅ **Offline support** - Works without internet, syncs when connected  
✅ **Scalable** - Handles millions of users  
✅ **Secure** - Built-in authentication and security rules  
✅ **Free tier** - Generous free quota for development  

## Setup Instructions

### Step 1: Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click **"Add project"**
3. Enter project name: `immunization-tracker`
4. Enable Google Analytics (optional)
5. Click **"Create project"**

**Current Project Details:**
- **Project Name**: `immunization-tracker`
- **Project ID**: `immunization-tracker-4440c`
- **Project Number**: `883795815944`

### Step 2: Add Android App

1. In your Firebase project, click **"Add app"** → **Android**
2. Enter package name: `com.finalprojectgroupae.immunization`
3. Enter app nickname: `Immunization Tracker`
4. Click **"Register app"**

**Current App Details:**
- **App ID**: `1:883795815944:android:b3f99244f661127adaabbd`
- **Package Name**: `com.finalprojectgroupae.immunization`
- **App Nickname**: `Immunization Tracker`

### Step 3: Download Configuration

1. Download the `google-services.json` file
2. Replace the placeholder file at: `app/google-services.json`

✅ **Configuration file is already set up at `app/google-services.json`**

### Step 4: Enable Firestore

1. In Firebase Console, go to **"Build"** → **"Firestore Database"**
2. Click **"Create database"**
3. Choose **"Start in test mode"** (for development)
4. Select a location closest to your users (e.g., `eur3` for Africa)
5. Click **"Enable"**

### Step 5: Set Security Rules (Production)

For production, update Firestore rules in the Firebase Console:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users collection
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Children collection
    match /children/{childId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
    
    // Immunizations collection
    match /immunizations/{immunizationId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
    
    // Reminders collection
    match /reminders/{reminderId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
    
    // Care Plans collection
    match /care_plans/{planId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
  }
}
```

## Database Collections

| Collection | Description | Key Fields |
|------------|-------------|------------|
| `users` | User accounts | username, name, role, email, phone |
| `children` | Registered children | name, birthDate, guardianId, village |
| `immunizations` | Vaccination records | childId, vaccineName, doseNumber, dateAdministered |
| `reminders` | Notifications/communications | recipientId, message, channel, status |
| `care_plans` | Care plans | childId, schedule, createdBy |

## How It Works

### Data Flow

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   Android App   │────▶│  Firebase Cloud │────▶│   Android App   │
│   (CHW Device)  │     │   (Firestore)   │     │ (Admin Device)  │
└─────────────────┘     └─────────────────┘     └─────────────────┘
        │                       │                       │
        ▼                       ▼                       ▼
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│  Local Room DB  │     │  Real-time Sync │     │  Local Room DB  │
│   (Offline)     │     │  (All Devices)  │     │   (Offline)     │
└─────────────────┘     └─────────────────┘     └─────────────────┘
```

### Sync Strategy

1. **Local First**: Data is saved to local Room database first
2. **Cloud Sync**: Then synced to Firebase Firestore
3. **Real-time Updates**: Other devices receive updates automatically
4. **Offline Mode**: Works without internet, syncs when connected

## API Usage in Code

### Syncing Data

```java
// Get cloud sync instance
FirebaseCloudSync cloudSync = FirebaseCloudSync.getInstance(context);

// Sync a child to cloud
cloudSync.syncChild(childEntity, new FirebaseCloudSync.SyncCallback<Void>() {
    @Override
    public void onSuccess(Void result) {
        Log.d("Sync", "Child synced to cloud");
    }

    @Override
    public void onError(Exception e) {
        Log.e("Sync", "Sync failed: " + e.getMessage());
    }
});

// Fetch all children from cloud
cloudSync.fetchAllChildren(new FirebaseCloudSync.SyncCallback<List<ChildEntity>>() {
    @Override
    public void onSuccess(List<ChildEntity> children) {
        // Update local database
    }

    @Override
    public void onError(Exception e) {
        // Handle error
    }
});
```

### Real-time Listener

```java
// Listen for real-time updates
cloudSync.listenForChildUpdates(new FirebaseCloudSync.SyncCallback<List<ChildEntity>>() {
    @Override
    public void onSuccess(List<ChildEntity> children) {
        // Update UI with new data
        adapter.updateData(children);
    }

    @Override
    public void onError(Exception e) {
        // Handle error
    }
});
```

## Pricing

### Free Tier (Spark Plan)
- 1 GB storage
- 50,000 reads/day
- 20,000 writes/day
- 20,000 deletes/day

### Pay-as-you-go (Blaze Plan)
- $0.18/GB storage
- $0.06/100K reads
- $0.18/100K writes
- $0.02/100K deletes

For a health clinic with ~1000 children, the free tier is usually sufficient.

## Troubleshooting

### "Default FirebaseApp is not initialized"
- Ensure `google-services.json` is in the `app/` folder
- Ensure `apply plugin: 'com.google.gms.google-services'` is in app/build.gradle

### "PERMISSION_DENIED"
- Check Firestore security rules
- Ensure user is authenticated

### "Network Error"
- Check internet connection
- Check if Firebase is blocked by firewall

## Support

- Firebase Documentation: https://firebase.google.com/docs
- Firestore Guide: https://firebase.google.com/docs/firestore
- Firebase Console: https://console.firebase.google.com

