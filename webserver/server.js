const express = require('express');
const cors = require('cors');
const bodyParser = require('body-parser');
const fs = require('fs-extra');
const path = require('path');

const app = express();
const PORT = process.env.PORT || 8080;

// Middleware
app.use(cors());
app.use(bodyParser.json());
app.use(bodyParser.urlencoded({ extended: true }));
app.use(express.static('public'));

// Data storage
const dataFile = path.join(__dirname, 'data', 'sensor_data.json');
const photosDir = path.join(__dirname, 'public', 'photos');

// Ensure directories exist
fs.ensureDirSync(path.dirname(dataFile));
fs.ensureDirSync(photosDir);

// Initialize data file if it doesn't exist
if (!fs.existsSync(dataFile)) {
    fs.writeJsonSync(dataFile, []);
}

// Helper functions
function readSensorData() {
    try {
        return fs.readJsonSync(dataFile);
    } catch (error) {
        return [];
    }
}

function writeSensorData(data) {
    try {
        fs.writeJsonSync(dataFile, data, { spaces: 2 });
        return true;
    } catch (error) {
        console.error('Error writing sensor data:', error);
        return false;
    }
}

function savePhoto(base64Data, filename) {
    try {
        const buffer = Buffer.from(base64Data, 'base64');
        const photoPath = path.join(photosDir, filename);
        fs.writeFileSync(photoPath, buffer);
        return filename;
    } catch (error) {
        console.error('Error saving photo:', error);
        return null;
    }
}

// API Routes

// POST /api/sensor-data - Store sensor data
app.post('/api/sensor-data', (req, res) => {
    try {
        const sensorData = req.body;
        
        // Validate required fields
        if (!sensorData.ambientLight === undefined || !sensorData.proximity === undefined || 
            !sensorData.photoBase64 || !sensorData.deviceName || !sensorData.deviceUuid) {
            return res.status(400).json({
                success: false,
                message: 'Missing required fields'
            });
        }
        
        // Generate unique filename for photo
        const timestamp = Date.now();
        const filename = `photo_${sensorData.deviceUuid}_${timestamp}.jpg`;
        
        // Save photo
        const savedFilename = savePhoto(sensorData.photoBase64, filename);
        if (!savedFilename) {
            return res.status(500).json({
                success: false,
                message: 'Failed to save photo'
            });
        }
        
        // Read existing data
        const existingData = readSensorData();
        
        // Add new entry
        const newEntry = {
            id: `entry_${timestamp}`,
            timestamp: timestamp,
            deviceName: sensorData.deviceName,
            deviceUuid: sensorData.deviceUuid,
            ambientLight: sensorData.ambientLight,
            proximity: sensorData.proximity,
            photoFilename: savedFilename,
            photoBase64: sensorData.photoBase64,
            isRemote: sensorData.isRemote || false
        };
        
        existingData.push(newEntry);
        
        // Save updated data
        if (writeSensorData(existingData)) {
            res.json({
                success: true,
                message: 'Sensor data saved successfully',
                id: newEntry.id
            });
        } else {
            res.status(500).json({
                success: false,
                message: 'Failed to save sensor data'
            });
        }
        
    } catch (error) {
        console.error('Error saving sensor data:', error);
        res.status(500).json({
            success: false,
            message: 'Internal server error'
        });
    }
});

// GET /api/photos - Get all photos
app.get('/api/photos', (req, res) => {
    try {
        const data = readSensorData();
        const photos = data.map(entry => ({
            id: entry.id,
            timestamp: entry.timestamp,
            deviceName: entry.deviceName,
            deviceUuid: entry.deviceUuid,
            ambientLight: entry.ambientLight,
            proximity: entry.proximity,
            photoBase64: entry.photoBase64,
            photoUrl: `/photos/${entry.photoFilename}`,
            isRemote: entry.isRemote
        }));
        
        res.json(photos);
    } catch (error) {
        console.error('Error fetching photos:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to fetch photos'
        });
    }
});

// DELETE /api/clear-history - Clear all data
app.delete('/api/clear-history', (req, res) => {
    try {
        // Clear data file
        if (writeSensorData([])) {
            // Clear photos directory
            fs.emptyDirSync(photosDir);
            
            res.json({
                success: true,
                message: 'History cleared successfully'
            });
        } else {
            res.status(500).json({
                success: false,
                message: 'Failed to clear history'
            });
        }
    } catch (error) {
        console.error('Error clearing history:', error);
        res.status(500).json({
            success: false,
            message: 'Internal server error'
        });
    }
});

// GET / - Photo gallery HTML page
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

// Start server
app.listen(PORT, () => {
    console.log(`Server running on port ${PORT}`);
    console.log(`Photo gallery available at http://localhost:${PORT}`);
    console.log(`API endpoints:`);
    console.log(`  POST /api/sensor-data - Store sensor data`);
    console.log(`  GET /api/photos - Get all photos`);
    console.log(`  DELETE /api/clear-history - Clear all data`);
});
