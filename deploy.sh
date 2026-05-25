#!/bin/bash

APP_NAME="app"
IMAGE_NAME="example-app"
CONTAINER_NAME="example-app"
PORT=8080

function build() {
    echo "Building Maven project..."
    mvn clean package -DskipTests -q
    if [ $? -ne 0 ]; then
        echo "Maven build failed"
        exit 1
    fi
    echo "Maven build successful"
}

function build-docker() {
    echo "Building Docker image..."
    docker build -t $IMAGE_NAME .
    if [ $? -ne 0 ]; then
        echo "Docker build failed"
        exit 1
    fi
    echo "Docker build successful"
}

function run() {
    echo "Stopping existing container..."
    docker stop $CONTAINER_NAME 2>/dev/null || true
    docker rm $CONTAINER_NAME 2>/dev/null || true
    
    echo "Running container..."
    docker run -d -p $PORT:$PORT --name $CONTAINER_NAME $IMAGE_NAME
    if [ $? -ne 0 ]; then
        echo "Failed to start container"
        exit 1
    fi
    echo "Container started successfully"
    echo "Application running on http://localhost:$PORT"
}

function clean() {
    echo "Cleaning up..."
    docker stop $CONTAINER_NAME 2>/dev/null || true
    docker rm $CONTAINER_NAME 2>/dev/null || true
    docker rmi $IMAGE_NAME 2>/dev/null || true
    echo "Cleanup completed"
}

case "$1" in
    build)
        build
        ;;
    docker)
        build-docker
        ;;
    run)
        run
        ;;
    all)
        build
        build-docker
        run
        ;;
    clean)
        clean
        ;;
    *)
        echo "Usage: $0 {build|docker|run|all|clean}"
        exit 1
        ;;
esac