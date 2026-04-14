# Mobile Final Project - Sensor Recording & Photo Gathering Apps

## Project Overview

This project consists of two Android applications that work together to capture sensor data and photos from multiple devices, along with a web server for data storage and visualization.

## Applications

### 1. Sensor Recording App
- **Package**: `com.mobilefinal.sensorrecording`
- **Purpose**: Captures ambient light, proximity sensor data, and photos from the local device
- **Features**:
  - Real-time sensor monitoring (Ambient Light, Proximity)
  - Camera integration for photo capture
  - Bluetooth server functionality with QR code display
  - Local database storage using Room
  - Web server synchronization
  - History viewing with LazyColumn
  - Clear history functionality

### 2. Photo Gathering App
- **Package**: `com.mobilefinal.photogathering`
- **Purpose**: Connects to other devices to simultaneously record sensor data and photos
- **Features**:
  - QR code scanning for device pairing
  - Remote sensor data display
  - Multi-device connectivity
  - Local and remote data storage
  - History management
  - Synchronized photo capture

### 3. Web Server
- **Technology**: Node.js with Express
- **Purpose**: Central data storage and HTML photo gallery
- **Features**:
  - RESTful API for sensor data
  - Photo storage and retrieval
  - HTML gallery with responsive design
  - Real-time statistics
  - Data management endpoints

## Installation & Setup

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK (API 24+)
- Node.js 14+ (for web server)
- Two Android devices for testing

### Android Apps Setup

1. **Clone/Download the project**
2. **Open in Android Studio**
3. **Build the project** - Both apps share a common theme module
4. **Generate signed APKs** (see below)

### Web Server Setup

1. **Navigate to webserver directory**
   ```bash
   cd webserver
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Start the server**
   ```bash
   npm start
   ```
   
   Server will run on `http://localhost:8080`

## Usage

### Sensor Recording App
1. Grant all required permissions (Camera, Bluetooth, Location)
2. Start the Bluetooth server
3. View the QR code with your Bluetooth UUID
4. Monitor sensor readings in real-time
5. Take photos to capture sensor data
6. View history and manage data

### Photo Gathering App
1. Scan the QR code from the Sensor Recording app
2. Connect to the remote device
3. View both local and remote sensor data
4. Take synchronized photos
5. Manage history across devices

### Web Gallery
1. Access `http://localhost:8080` in a web browser
2. View all captured photos with sensor data
3. Filter by local/remote devices
4. Clear history if needed

## API Endpoints

- `POST /api/sensor-data` - Store sensor data and photos
- `GET /api/photos` - Retrieve all photos with metadata
- `DELETE /api/clear-history` - Clear all stored data

## Permissions Required

### Android Apps
- `CAMERA` - Photo capture
- `BLUETOOTH` & `BLUETOOTH_ADMIN` - Device communication
- `BLUETOOTH_ADVERTISE` & `BLUETOOTH_CONNECT` - Modern Bluetooth APIs
- `ACCESS_FINE_LOCATION` - Bluetooth scanning requirement
- `INTERNET` - Web server communication
- `READ/WRITE_EXTERNAL_STORAGE` - Photo storage

## Technical Implementation

### Architecture
- **MVVM** pattern with ViewModels and LiveData
- **Room** database for local storage
- **Retrofit** for network communication
- **Jetpack Compose** for modern UI
- **Kotlin Coroutines** for async operations

### Key Components
- **SensorManager**: Handles ambient light and proximity sensors
- **CameraManager**: Manages photo capture and Base64 encoding
- **BluetoothServer**: Manages device connections
- **QRCodeGenerator**: Creates connection QR codes
- **WebService**: Handles server communication

## Generating Signed APKs

### 1. Create Keystore
```bash
keytool -genkey -v -keystore mobile-final.keystore -alias mobile-final -keyalg RSA -keysize 2048 -validity 10000
```

### 2. Configure Build Variants
Add keystore information to `app/build.gradle` for each app:

```gradle
android {
    signingConfigs {
        release {
            storeFile file('../mobile-final.keystore')
            storePassword 'your-store-password'
            keyAlias 'mobile-final'
            keyPassword 'your-key-password'
        }
    }
    buildTypes {
        release {
            signingConfig signingConfigs.release
            minifyEnabled false
        }
    }
}
```

### 3. Build APKs
```bash
# Sensor Recording App
./gradlew :sensorrecording:assembleRelease

# Photo Gathering App
./gradlew :photogathering:assembleRelease
```

APKs will be located in:
- `sensorrecording/build/outputs/apk/release/`
- `photogathering/build/outputs/apk/release/`

## Google Play Store Listing

### App Categories
- **Category**: Tools
- **Content Rating**: Everyone
- **Target Audience**: Developers, IoT enthusiasts

### Privacy Policy
The apps store sensor data locally and optionally on a configured server. No personal data is collected or transmitted to third parties.

## Troubleshooting

### Common Issues
1. **Bluetooth not working**: Ensure all permissions are granted and Bluetooth is enabled
2. **Camera not working**: Check camera permissions and storage access
3. **Server connection**: Verify server IP address in RetrofitClient
4. **QR code scanning**: Ensure adequate lighting and focus

### Debug Tips
- Use Android Studio Logcat to monitor API calls
- Check web server console for connection issues
- Verify network connectivity between devices

## Future Enhancements
- [ ] Real-time WebSocket connections
- [ ] Cloud storage integration
- [ ] Advanced sensor types
- [ ] Video recording support
- [ ] Data analytics dashboard

## License
MIT License - see LICENSE file for details
