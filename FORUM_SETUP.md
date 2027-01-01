# Firebase Community Forum Setup Guide

Your Carlos Gamer Hub now includes a **Community Forum** powered by Firebase! Follow these steps to enable it.

---

## What You've Got

✅ **Enhanced Profile** — Profile picture (gallery + camera), display name, bio  
✅ **Community Forum** — Real-time posts, likes, comments  
✅ **Forum Categories** — General, Flex/Wins, Help, Discussion, My Setup, Benchmarks  
✅ **Photo Integration** — Pick from gallery or take photos for profile and posts  

---

## Firebase Setup (5 minutes)

### Step 1: Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click **"Add project"**
3. Name it something like `carlos-gamer-hub`
4. Disable Google Analytics (optional)
5. Click **Create project**

### Step 2: Add Android App

1. In your Firebase project, click the **Android icon** to add an app
2. Enter your package name: `com.carlos.gamerhub`
3. App nickname: `Carlos Gamer Hub` (optional)
4. Click **Register app**
5. **Download `google-services.json`** — this is critical!
6. Move the file to: `app/google-services.json` in your project

### Step 3: Enable Authentication

1. In Firebase Console, go to **Build → Authentication**
2. Click **Get started**
3. Enable sign-in methods:
   - **Anonymous** (recommended for easy onboarding)
   - **Google** (optional, for persistent accounts)

### Step 4: Enable Firestore Database

1. Go to **Build → Firestore Database**
2. Click **Create database**
3. Choose **"Start in test mode"** (you can add security rules later)
4. Select your closest region
5. Click **Enable**

### Step 5: Build and Run

```bash
./gradlew assembleDebug
```

Install the APK on your device. The forum is now live!

---

## Firestore Security Rules (Production)

Once you're ready for production, add these rules in **Firestore → Rules**:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Forum posts
    match /forum_posts/{postId} {
      allow read: if true;
      allow create: if request.auth != null;
      allow update: if request.auth != null;
      allow delete: if request.auth != null && request.auth.uid == resource.data.authorId;
      
      // Comments subcollection
      match /comments/{commentId} {
        allow read: if true;
        allow create: if request.auth != null;
        allow delete: if request.auth != null && request.auth.uid == resource.data.authorId;
      }
    }
  }
}
```

---

## Features Overview

### Profile
- **Profile Picture**: Choose from gallery or take a photo with camera
- **Display Name**: Your gaming identity (shown in forum and home greeting)
- **Bio**: Tell the community about you and your rig
- **Stats**: See your saved items, builds, and benchmarks at a glance

### Community Forum
- **Real-time Posts**: See new posts instantly from other players
- **Categories**: Organize posts by topic (General, Flex, Help, etc.)
- **Likes**: Show appreciation for great posts
- **Comments**: Engage in discussions
- **Delete**: Remove your own posts and comments

---

## Testing

1. Launch the app
2. Go to **Profile** tab
3. Tap **"Edit Profile"** to set your name, bio, and picture
4. Tap **"Community"** to enter the forum
5. Create your first post with the **+** button
6. Like and comment on posts

---

## Troubleshooting

**"Firebase not configured" message?**
- Make sure `google-services.json` is in the `app/` folder
- Rebuild the app after adding the file

**Can't post or comment?**
- Check that Anonymous authentication is enabled in Firebase
- Verify Firestore database is created

**Profile picture not showing?**
- Grant camera/gallery permissions when prompted
- Check that the image URI is saved in profile settings

---

## Privacy & Data

- Profile data (name, bio, picture) is stored **locally** on your device
- Forum posts and comments are stored in **Firebase Firestore**
- Users can only delete their own posts/comments
- No personal data is shared beyond what you post in the forum

---

## Next Steps

- Add more forum categories
- Implement image upload to Firebase Storage
- Add user reporting/moderation
- Enable push notifications for forum activity
- Add user profiles page
- Implement search in forum

Enjoy your community! 🎮
