# Wishi Client

Desktop JavaFX client for **Wishi**, a collaborative gift-wishlist and real-time social messaging application. Users can manage personal wish lists, browse a shared product catalog, connect with friends, pool contributions toward gifts, chat privately or in secret gift-coordination groups, receive live notifications, and play gift-reveal videos.

## Team Members
- **Hesham Hatem Hassan**
- **Mohamed Ahmed Mohamed Afefe**
- **Buthaina Mahmoud Elbanna**

---

## Tech Stack & Dependencies

Configured in [wishiClient/pom.xml](wishiClient/pom.xml) and [module-info.java](wishiClient/src/main/java/module-info.java):

- **Language / Build:** Java 11 compilation target (`maven-compiler-plugin` `3.8.0`), Maven
- **UI & Media:** OpenJFX `21.0.9` (`javafx-controls`, `javafx-fxml`, `javafx-media`) via `javafx-maven-plugin` `0.0.8`
- **JSON Serialization:** Jakarta JSON-B (`jakarta.json.bind-api` `3.0.4`, `yasson` `3.0.5`, `org.eclipse.parsson`) with Base64 binary encoding for item images

---

## Project Structure

```text
Wishi_Client/
└── wishiClient/
    ├── pom.xml
    └── src/main/
        ├── java/
        │   ├── module-info.java
        │   └── com/mycompany/wishiclient/
        │       ├── App.java                     # JavaFX entry point (1050x680 login scene, graceful socket close)
        │       ├── Launcher.java                # Non-Application entry point for shaded JAR execution
        │       ├── controller/                  # FXML screen & card controllers
        │       ├── model/                       # Client DTOs & domain models
        │       ├── network/                     # TCP socket client, config, session & protocol actions
        │       ├── service/                     # Async/socket service wrappers
        │       └── utils/                       # UI dialog helpers
        └── resources/com/mycompany/wishiclient/
            ├── css/style.css                    # Application stylesheet
            ├── image/logo.png                   # Brand logo
            ├── video/gift_reveal.mp4            # Bundled gift-reveal video
            └── view/                            # 15 FXML screens & cell/card templates
```

### Key Classes

- **Networking & Session (`network/`):**
  - `ServerConfig`: Stores the target server endpoint (defaults to `127.0.0.1:5005`, configurable from the Login screen).
  - `ClientConnection`: Manages the single persistent TCP socket (`5s` connect timeout, `15s` request timeout), matches async responses by `Response.action`, dispatches real-time server push events (chat messages, friend requests/accepts/removals, notifications), and notifies the UI if the server disconnects.
  - `Session`, `Actions`, `Request`, `Response`.
- **Controllers (`controller/`):**
  - Auth & Profile: `LoginController`, `RegisterController`, `ProfileController`
  - Navigation Shell: `MainController` (sidebar navigation, live unread counters for friend requests, chats, and notifications, server-disconnect alert returning to login)
  - Wish Lists & Catalog: `MyWishListController`, `ItemCardController`, `ProductCategoryController`, `AvailableProductCardController`
  - Friends & Contributions: `FriendsController`, `FriendsWishListsController`, `FriendWishCardController`
  - Chats & Notifications: `ChatsController`, `NotificationController`, `NotificationCellController`, `NotificationListCell`
  - Media: `GiftVideoController`
- **Services (`service/`):** `WishService`, `ProductService`, `FriendService`, `ContributionService`, `NotificationService`

---

## Core Features

1. **Authentication & Server Configuration**
   - Login and registration with password show/hide toggle and calendar-picked birth dates (preventing future dates).
   - Built-in server IP & port dialog on the Login screen so clients can connect to `wishiServer` locally or over LAN.
   - Profile editor (`My Profile`) to update display name and birth date.
   - Automatic disconnection alert with a button to return to the Login screen if the server shuts down.

2. **Personal Wish List & Product Catalog**
   - Browse catalog products by category (with Base64-decoded product images) and add or remove items from your personal wish list.

3. **Friends, Requests & Gift Contributions**
   - Search users, send/accept/decline friend requests, and remove friends with live sidebar request badge updates.
   - View friends' wish lists, see funding progress bars and contributor badges, and contribute toward gifts.

4. **Chats & Secret Wish Groups**
   - **Private 1-to-1 Chats:** Direct conversations with accepted friends.
   - **Secret Wish Chats:** Group coordination chats attached to a friend's wish item. The wish owner is strictly excluded, and the secret chat button remains locked (with an explanatory tooltip) until **more than 2 distinct contributors** (3+) have contributed and the current user has contributed.
   - Loads persisted chat history, tracks unread counts with sidebar/room badges, aligns outgoing messages right and incoming messages left, and receives live pushes.

5. **Notifications & Gift Reveal Video**
   - Live notifications panel with unread badge counters and individual / mark-all-as-read actions.
   - Bundled MP4 gift-reveal playback via JavaFX `MediaPlayer` (`GiftVideoController`, retrying up to 3 times on transient errors).

---

## How to Run the Project

### Prerequisites
- **Java JDK / JRE 11+** (tested with OpenJDK 21)
- **Maven** (only if building or running from source)
- A running **`wishiServer`** instance (with Apache Derby initialized)
- **Linux Video Playback (`javafx-media` 21.0.9):** JavaFX Media loads `libavcodec.so` / `libavformat.so` versions **`54`–`60`**. On distributions with newer system FFmpeg (such as Arch Linux with `libavcodec.so.63`), install **`ffmpeg4.4`** side-by-side so `gift_reveal.mp4` can play:
  ```bash
  sudo pacman -S ffmpeg4.4
  ```
  *(If you use a sandboxed Flatpak IDE such as `org.apache.netbeans`, it cannot see host `/usr/lib/libavcodec.so.58` — run from your host terminal instead.)*

---

### Option 1 — Run from a Release `.jar`
1. Download the `.jar` matching your OS (e.g., `wishiClient_linux.jar` for Linux or `wishiClient_win.jar` for Windows).
2. Make sure `wishiServer` is already running.
3. Run:
   ```bash
   java -jar wishiClient_linux.jar
   ```
   *(On Windows, use `java -jar wishiClient_win.jar` or double-click the `.jar` if associated with Java.)*
4. If the server is on another device on your LAN, click the **server IP button** on the Login screen and enter the `IP:5005` endpoint shown in the server dashboard.

---

### Option 2 — Build & Run from Source (Maven)
1. Run directly with Maven:
   ```bash
   cd wishiClient
   mvn clean javafx:run
   ```
2. Or package a standalone shaded `.jar` for your current OS (Linux or Windows):
   ```bash
   cd wishiClient
   mvn clean package
   ```
   This outputs `wishiClient/target/wishiClient-1.0-SNAPSHOT.jar` (configured via `Launcher.java` and `maven-shade-plugin`), which can be launched with:
   ```bash
   java -jar target/wishiClient-1.0-SNAPSHOT.jar
   ```
