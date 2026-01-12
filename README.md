#System Monitor 

#Description

Android App for system monitoring and diagnosis, developed with the goal of exploring and show the internal workings of android at the level of processes, hardware resources and system APIs
This project works as a techical dashboard that combines real-time performance monitoring with static device and system info.
This project focus is learning, performance and technical clarity.

#System Monitoring (Real-Time)

CPU usage (global and per-core when available)

Application process information (PID)

Memory usage (native heap / RAM)

Battery status (percentage, charging state)

Periodic data updates without blocking the UI thread


#Visualization

Progress bars for CPU, memory, and battery usage

Clean and readable interface for fast interpretation

Fully functional Dark Theme (text, background, and accent colours)


# Network Information

Active connection type (Wi-Fi / mobile data)

Network connectivity status

Structure prepared for extension with latency and network diagnostics


# Device Information

Device model and manufacturer

Android version and API level

CPU architecture

Basic hardware and system details


#Technical Goals

Explore Android system APIs (ActivityManager, BatteryManager, ConnectivityManager)

Work with low-level system data (/proc, process and resource information)

Implement background updates with proper separation between logic and UI

Develop a modular and extensible application

Demonstrate understanding of Android as a Linux-based operating system


#Technologies Used

Java / Kotlin

Android SDK

Android Studio

Gradle

XML-based UI layouts

Threads / Handlers for periodic updates

Project Status


#Actively under development.
Planned future features include:

Detailed per-core CPU monitoring

Advanced network information (latency, IP, DNS)

Usage history (time-based graphs)

Clearer modular separation (CPU, Memory, Network, Processes)

Final Notes

This project is not intended to replace existing system tools, but to demonstrate technical knowledge, curiosity, and system-level Android development skills.
