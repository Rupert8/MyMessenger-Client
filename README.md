# Chat Application

Welcome to my Chat Application! This project is a full-fledged realtime messaging application with a user interface
inspired by Telegram. It enables users to exchange messages individually.

![image Screenshot](src/main/resources/ua/rupert/messenger/images/main-window.png)

## Features

- **Realtime Messaging:** Experience seamless, real-time messaging with instant message delivery.
- **Individual Messaging:** Send private messages to other users.
- **Login And Signup:** Securely access the application with a login and signup system.

## Technologies

* **Java 21**
* **HTTP API**
* **JavaFx**
* **Spring Boot WebSocket**
* **Jackson**
* **Lombok**
* **Maven**
* **Slf4j**



## Getting Started

### Prerequisites

Ensure you have **npm** and **mvn** installed on your machine.

### Installation

1. **Clone the repository:**
    ```bash  
    git clone https://github.com/Rupert8/MyMessenger-Client.git
    ```

2. **Build the application and download dependencies:**
    ```bash
    mvn clean package
    ```


4. **Run the Application:**  
    ```bash
   mvn javafx:run
   ```

5. **Access the Application:**
   - Once the application starts, the login window will appear automatically on your desktop.
   - Make sure your messenger-server is up and running in Docker so the client can establish a connection via WebSockets and REST API.
   - You can log in using your existing credentials or sign up directly through the application interface to start chatting!

## Images

View your chats with other users:
![image Screenshot](src/main/resources/ua/rupert/messenger/images/main-window.png)

Log into your account:
![image Screenshot](src/main/resources/ua/rupert/messenger/images/Login.png)

Create a new account:
![image Screenshot](src/main/resources/ua/rupert/messenger/images/Registration.png)

Profile:
![image Screenshot](src/main/resources/ua/rupert/messenger/images/Profile.png)

# MyMessenger-Client

![Status](https://img.shields.io/badge/Status-In_Progress-orange?style=for-the-badge&logo=github)

> ⚠️ **Note:** This project is currently under active development and testing. Some features may be unstable, and bugs may occur in the code.
