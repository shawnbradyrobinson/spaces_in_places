# Websocket Implementation with autowiring
When making a chat room, you would want to store the messages in the database. This example will demonstrate the easiest way to do so.
Read through the comments in ChatSocket file to learn more.

It's sufficient to use the index.html in Client_JS folder as UI to test the functionality of the server (just have to change the endpoint from '/websocket/' to '/chat/')

- Starting the server:
	- Run the server in IntelliJ normally (the project is in the `websocket3` folder), OR
	- Execute the command 'java -jar WebSocketServer.jar' in the terminal to run the included .jar server (for frontend students, requires Java 17 or newer)
	- The server listens on `ws://localhost:8080/chat/{username}`. Use `10.0.2.2` instead of `localhost` IF the server program is running on the same host as the Android Emulator

### Version Tested
|IntelliJ  | Project SDK | Springboot | Maven  | Lombok  |
|----------|-------------|------------|--------|---------|
| 2026.2.1 |     25      | 3.4.3      | 3.6.3  | 1.18.48 |
