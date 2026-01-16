# Java-one-to-one-messaging-
A real-time one-to-one messaging application using Java sockets and multithreading.
# One-to-One Messaging Application

## Overview
A Java-based one-to-one messaging application that allows two users to send and receive
messages concurrently in real time.

## Features
- Real-time two-way messaging
- Multithreaded send and receive handling
- Non-blocking communication
- Simple text-based interface

## Technologies Used
- Java
- Sockets
- Multithreading

## Design Notes
- Separate threads are used for sending and receiving messages to prevent blocking I/O
- Network operations are decoupled from the main execution flow for responsiveness
