# One-to-One Messaging Application (GUI)

## Overview
A Java-based one-to-one messaging application with a graphical user interface that allows
users to send and receive messages asynchronously.

## Features
- GUI-based one-to-one messaging
- Multithreaded message handling
- Responsive interface during communication

## Technologies Used
- Java
- JavaFX / Swing
- Multithreading

## Design Notes
- Background threads are used for message handling to prevent UI blocking
- UI updates are kept responsive by separating I/O from the main thread