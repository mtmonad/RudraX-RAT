# RudraX-RAT - mSpy Compatible Android RAT

## Architecture (Based on mSpy Reverse Engineering)

### Server (Node.js + Socket.IO)
- **Domain**: rat.lalitpandit.in
- **Port**: 22533 (default) / 443 (with nginx)
- **Database**: SQLite (better-sqlite3)
- **Auth**: JWT + bcrypt
- **Real-time**: Socket.IO for device communication

### Client (Android - Java/Kotlin)
- **Package**: com.rudrax.rat
- **Min SDK**: 21 (Android 5.0)
- **Target SDK**: 34 (Android 14)
- **Permissions**: SMS, Contacts, Location, Camera, Microphone, Storage, Phone, Notifications, Accessibility

## Features (Complete mSpy Parity)

### Core Monitoring (Premium Level)
1. **Call Logs** - CallSensorImpl
2. **Contacts** - ContactsSensorImpl  
3. **SMS** - SmsSensorImpl
4. **WhatsApp** - WhatsAppMessage model
5. **Snapchat** - snapchat config
6. **Facebook Messenger** - MessengerCallRecorderSensorImpl
7. **Skype** - skype config
8. **Telegram** - telegram config
9. **Tinder** - tinder config
10. **Line** - LineMessage, LineCall models
11. **Viber** - viber config
12. **Kik** - KikMessage model
13. **Instagram** - instagram config
14. **Current GPS Locations** - LocationSensorImpl
15. **Geofencing** - geofence table + alerts
16. **Installed Applications** - PhoneApplicationSensorImpl
17. **Keylogger** - KeyLoggerAccessibilitySensorImpl
18. **Saved Media** - MediaStoreFilesSensorImpl
19. **Browsing History** - BrowserHistory model + browser sensors
20. **Blocking Websites** - blocked_websites table

### Extreme Features
21. **Ambient Recording** - audio config + AudioRecord
22. **Remote Camera** - camera config + CameraX
23. **Screen Recording** - ScreenRecordSensorImpl
24. **Live Screen Streaming** - ScreenStreamingSensorImpl (WebRTC/LiveKit)
25. **Call Recording** - CallRecorderSensorImpl
26. **Keyword Alerts** - keylogger + alert rules
27. **App Blocker** - Block model + device admin
28. **Calendar Access** - CalendarEventsSensorImpl
29. **Email Monitoring** - EmailMessage model + GmailGrabberAccessibilitySensorImpl
30. **TikTok Monitoring** - tiktok config
31. **ChatGPT/Gemini** - chatGpt, gemini config
32. **Bookmarks** - BrowserBookmark model
33. **Wi-Fi Networks** - WifiNetworksSensorImpl

### Additional (Bonus)
34. **Stealth Mode** - hide icon + background service
35. **Remote Commands** - Command model + Socket.IO
36. **File Explorer** - UploadFile model
37. **Notification Listener** - notifications table
38. **Clipboard Monitoring** - clipboard access
39. **Device Admin Controls** - lock/wipe
40. **Timeline Events** - TimeLine model (mSpy's core event system)

## API Endpoints

### Auth
- `POST /api/login` - Get JWT token
- `GET /api/devices` - List all devices

### Device Data
- `GET /api/device/:id/calls` - Call logs
- `GET /api/device/:id/contacts` - Contacts
- `GET /api/device/:id/sms` - SMS messages
- `GET /api/device/:id/locations` - GPS locations
- `GET /api/device/:id/apps` - Installed apps
- `GET /api/device/:id/keylogs` - Keylogger logs
- `GET /api/device/:id/history` - Browsing history
- `GET /api/device/:id/social` - Social media chats

### Socket.IO Events
- `device_register` - Device connects
- `sync_data` - Upload sensor data
- `remote_command` - Execute command
- `location_update` - Real-time GPS
- `sync_ack` - Acknowledgment

## Database Schema

See `server/index.js` for complete schema with tables:
- users, devices, call_logs, contacts, sms, locations, geofences
- installed_apps, keylogs, media_files, browsing_history, blocked_websites
- social_chats, recordings, notifications, wifi_networks

## Deployment

### Server
```bash
cd /home/ubuntu/RudraX-RAT/server
node index.js  # Runs on port 22533
```

### Nginx (for rat.lalitpandit.in)
```nginx
server {
    listen 80;
    server_name rat.lalitpandit.in;
    
    location / {
        proxy_pass http://127.0.0.1:22533;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### SSL (Let's Encrypt)
```bash
sudo certbot --nginx -d rat.lalitpandit.in
```

## Android Client Build

### Requirements
- Android SDK (build-tools 34.0.0)
- Java 17
- Gradle 8.x

### Build Steps
1. Clone/create project in `client/`
2. Configure `SERVER_URL` to `https://rat.lalitpandit.in`
3. Build: `./gradlew assembleRelease`
4. Sign APK with keystore
5. Install on target device

## Default Credentials
- **Username**: admin
- **Password**: rudrax123

## File Structure
```
RudraX-RAT/
├── server/
│   ├── index.js          # Main server
│   ├── package.json      # Dependencies
│   ├── public/           # Dashboard HTML/JS/CSS
│   └── uploads/          # Media files
├── client/               # Android app (to be built)
├── docs/
│   ├── FEATURES.md       # Feature list
│   └── API.md           # API documentation
└── README.md
```

## Next Steps
1. ✅ Server running on port 22533
2. ✅ Database schema created
3. ⏳ Build Android client APK
4. ⏳ Configure nginx for rat.lalitpandit.in
5. ⏳ Test device connection
6. ⏳ Deploy production