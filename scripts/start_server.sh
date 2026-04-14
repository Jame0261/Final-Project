#!/bin/bash

# Start Web Server for Mobile Final Project (Linux/Mac)

echo "Starting Mobile Final Web Server..."
echo ""

# Check if Node.js is installed
if ! command -v node &> /dev/null; then
    echo "Error: Node.js is not installed or not in PATH"
    echo "Please install Node.js from https://nodejs.org/"
    exit 1
fi

# Navigate to webserver directory
cd webserver

# Check if node_modules exists
if [ ! -d "node_modules" ]; then
    echo "Installing dependencies..."
    npm install
    if [ $? -ne 0 ]; then
        echo "Error installing dependencies"
        exit 1
    fi
fi

echo "Starting server on http://localhost:8080"
echo "Press Ctrl+C to stop the server"
echo ""

# Start the server
npm start
