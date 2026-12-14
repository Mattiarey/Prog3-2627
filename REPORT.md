# Project Report: Prog3-2627 Mail Client–Server

## 1. Purpose and structure

This repository contains two separate JavaFX/Maven applications:

- **Client** (`client/`): a desktop mail client with login, an inbox, message preview, composing, forwarding, deleting, and logout.
- **Server** (`server/`): a desktop server application with an administrative view of configured inboxes and an activity log. It accepts TCP socket requests and holds the mailboxes in memory after loading them from JSON.

The applications exchange UTF-8 text over TCP on `localhost:9000`. Each client operation opens a socket, sends a line-oriented request, reads a line response, and closes the socket. The client periodically polls for new mail. Both applications use JavaFX FXML views and controllers; JavaFX properties/observable collections connect data to the UI.

The Maven projects target Java 21 and JavaFX 21. The client depends on JavaFX; the server additionally uses `json-simple` to parse `server/src/main/resources/accounts.json`. There are 23 Java files: 20 top-level classes, the `DataModelAwareController` interface, two nested JavaFX `Application` classes, one nested enum, and two module descriptors. The only declared interface is `DataModelAwareController`.

## 2. Application flow and protocol

The client launches at the login view. It checks the email syntax locally and asks the server whether that account is present. After a successful login it opens the inbox view and schedules a polling task every three seconds. The inbox displays messages and their selected body, and provides actions to compose, forward, delete, or log out.

The server loads accounts and their initial inboxes from JSON, shows the configured inboxes and server log, and starts a listening socket. Each accepted socket is handled by a worker from a fixed thread pool. Request codes are:

| Code | Operation | Server result |
|---|---|---|
| `100` | Login with an email | `100` if the account exists, otherwise `404` |
| `200` | Poll an account for messages newer than an ID | Semicolon-separated message records, `200` if empty, or `404` for an unknown account/invalid request |
| `300` | Send a message | `300` if added to the single requested recipient, otherwise `404` |
| `400` | Delete a message from an account’s mailbox | `400` if deleted, otherwise `404` |
| `500` | Logout | `500` for a syntactically valid request |

Message records use `id|from|to|subject|body|isRead`; a poll response may contain multiple records separated by semicolons. The client and server each define their own `Email` class; the wire format, rather than shared Java objects, is the integration boundary.

## 3. Client source inventory

### `client/src/main/java/com/example/client/Client.java`

**`Client` — public class.**

- `public static void main(String[] args)`: Java entry point; launches the nested JavaFX application.
- **`StartClient` — public static nested class extending `Application`.**
  - `public void start(Stage stage)`: constructs the client model, socket coordinator, and view changer; arranges socket shutdown on window close; opens the login screen.

### `client/src/main/java/com/example/client/controller/DataModelAwareController.java`

**`DataModelAwareController` — public interface.** Establishes the common setup contract used by FXML controllers.

- `void setup(DataModel dataModel, SocketClient socket, ViewChanger viewChanger)`: supplies shared model, networking coordinator, and navigation to a controller after its FXML is loaded. It is implicitly public and abstract as an interface method.

### `client/src/main/java/com/example/client/controller/LoginController.java`

**`LoginController` — public class implementing `DataModelAwareController`.** Owns the login screen’s input and validation.

- `public void setup(...)`: retains the shared model, socket coordinator, and view changer.
- `private void onLoginButtonClick()`: FXML action handler; checks for empty input and a basic email pattern, starts the networking executor, performs the synchronous login request, displays failures, and on success sets the current user and navigates to the inbox.
- `emailField`, `loginButton`, `feedbackLabel`: private FXML-injected controls.
- `EMAIL_REGEX`: private static final email-format pattern.

### `client/src/main/java/com/example/client/controller/InboxController.java`

**`InboxController` — public class implementing `DataModelAwareController`.** Connects the inbox view to the client model and routes user actions.

- `public void setup(...)`: stores navigation/network references; binds the list, message preview, and server-status label to model properties; binds the preview to the selected message body; starts polling and initially displays a connected status.
- `private void onNewMessageButtonClick()`: opens the compose modal.
- `private void onForwardButtonClick()`: validates that a message is selected, then submits that existing message via the send operation.
- `private void onDeleteButtonClick()`: validates selection and submits deletion by message ID.
- `private void onExitButtonClick()`: requests logout and immediately navigates to login.
- `mailListView`, `mailView`, `actionStatusLabel`, `serverStatusLabel`: private FXML-injected controls.

### `client/src/main/java/com/example/client/controller/NewMessageController.java`

**`NewMessageController` — public class implementing `DataModelAwareController`.** Implements the compose modal.

- `public void setup(...)`: stores the shared model, socket coordinator, and navigation helper.
- `private void onSendClick()`: trims recipient, subject, and body; shows a warning if any is empty; submits a new `Email` with a null ID and closes the modal.
- `private void onCancelClick()`: closes the modal.
- `private Stage getCurrentStage()`: private helper that finds the modal stage from the recipient field, falling back to the main stage.
- `private void closeModal()`: closes the stage when available.
- `toField`, `subjectField`, `bodyArea`: private FXML-injected controls.

### `client/src/main/java/com/example/client/model/DataModel.java`

**`DataModel` — public class.** Holds the client’s current user, inbox, current message body, server status, and polling cursor.

- `public DataModel()`: initializes the observable inbox and JavaFX properties; sets the last-received ID to `"0"` and user to `null`.
- `public ObservableList<Email> getInboxListProperty()`: exposes the observable inbox list.
- `public SimpleStringProperty getCurrentMailProperty()`: exposes the selected-message body property.
- `public SimpleStringProperty getServerStatusProperty()`: exposes the connection-status property.
- `public void updateMails(List<Email> newMails)`: queues non-empty inbox additions on the JavaFX thread and advances the polling cursor to the last received ID.
- `public void deleteMailById(String id)`: searches for an ID match and schedules removal on the JavaFX thread.
- `public void deleteMail(Email mailToDelete)`: removes that message from the observable list.
- `public void setCurrentUser(String currentUser)` / `public String getCurrentUser()`: set and retrieve the active account.
- `public void setServerStatusProperty(String serverStatus)`: directly updates the status property.
- `public String getLastIdReceived()` / `public void setLastIdReceived(String lastIdReceived)`: retrieve or replace the polling cursor.
- `public void resetUserInterface()`: clears the user and inbox.
- `public void resetInterface()`: schedules the reset on the JavaFX thread.
- `public void setServerStatus(String newStatus)`: schedules a status update on the JavaFX thread.

### `client/src/main/java/com/example/client/model/Email.java`

**`Email` — public data class.** Immutable message fields are held in private final members: ID, sender, recipient, subject, body, and read flag.

- `public Email(...)`: initializes all message fields.
- `public String getTo()`, `getSubject()`, `getBody()`, `getId()`: expose recipient, subject, body, and ID.
- `public boolean getIsRead()`: exposes the read flag.
- `public String toString()`: formats sender and subject for display in the inbox list.

There is no public sender getter on the client version of this class.

### `client/src/main/java/com/example/client/network/SocketClient.java`

**`SocketClient` — public class.** Coordinates client-side asynchronous work and fixes the server port at `9000`.

- `public SocketClient(DataModel dataModel)`: stores the shared model.
- `public void setupExecutor()`: creates a scheduled thread pool of two workers.
- `public void pollingRequest()`: schedules `MailPolling` immediately and then every three seconds.
- `public void sendRequest(Email sendingEmail)`: submits a `MailSend` task.
- `public void deleteRequest(String deleteId)`: submits a `MailDelete` task.
- `public boolean loginRequest(String email)`: submits `MailLogin` and waits for its result; may throw `ExecutionException` or `InterruptedException`.
- `public void logoutRequest()`: submits `MailLogout` and shuts down the executor.
- `public void shutdown()`: shuts down an existing executor and resets the polling cursor to `"0"`.

### `client/src/main/java/com/example/client/network/MailLogin.java`

**`MailLogin` — public class implementing `Callable<Boolean>`.** Performs one login transaction.

- `public MailLogin(String email, int port)`: stores the address and port.
- `public Boolean call() throws IOException`: rejects blank or pipe/whitespace-containing input; opens a socket to localhost; sends `100|email`; returns true only for response `100`.
- `LOGIN_CODE`, `EMAIL_PATTERN`: private static final protocol code and input pattern.

### `client/src/main/java/com/example/client/network/MailPolling.java`

**`MailPolling` — public class implementing `Runnable`.** Retrieves messages newer than the client’s current cursor.

- `public MailPolling(DataModel dataModel, int port)`: stores model and port.
- `public void run()`: sends `200|user|lastId`; handles empty/error responses; parses returned messages, updates the model, and marks server status connected or disconnected.
- `private List<Email> extractEmailsFromResponse(String response)`: splits response records on semicolons and fields on pipes; skips blank or too-short records and constructs client `Email` values.
- `POLLING_CODE`, `USER_PATTERN`: private static final protocol code and input pattern.

### `client/src/main/java/com/example/client/network/MailSend.java`

**`MailSend` — public class implementing `Runnable`.** Sends either a newly composed message or a forwarded message.

- `public MailSend(DataModel dataModel, int port, Email sendingMail)`: stores model, port, and message.
- `public void run()`: trims sender/recipient/subject/body; rejects fields containing pipes or line breaks; sends a `300` request containing message fields; updates connection status based on whether a response arrives.
- `SAFE_FIELD_PATTERN`, `SEND_CODE`: private static final validation pattern and protocol code.

### `client/src/main/java/com/example/client/network/MailDelete.java`

**`MailDelete` — public class implementing `Runnable`.** Requests deletion of a message.

- `public MailDelete(DataModel dataModel, int port, String id)`: stores the model, port, and ID.
- `public void run()`: validates account and ID fields; sends `400|id|user`; updates connection status; removes the message locally only when the server responds `400`.
- `SAFE_FIELD_PATTERN`, `DELETE_CODE`: private static final validation pattern and protocol code.

### `client/src/main/java/com/example/client/network/MailLogout.java`

**`MailLogout` — public class implementing `Runnable`.** Sends logout and resets the UI on confirmation.

- `public MailLogout(DataModel dataModel, int port)`: stores model and port.
- `public void run()`: resets locally if no user is set; otherwise validates and sends `500|user`; updates connection status and resets the UI only after response `500`.
- `USER_PATTERN`, `LOGOUT_CODE`: private static final validation pattern and protocol code.

### `client/src/main/java/com/example/client/view/ViewChanger.java`

**`ViewChanger` — public class.** Loads FXML views, injects shared dependencies into compatible controllers, and manages the main and modal stages.

- `public ViewChanger(Stage stage, DataModel dataModel, SocketClient clientSocket)`: stores stage and shared dependencies.
- `public void setView(String fxmlFileName, String title, double width, double height)`: loads a client FXML resource, calls `setup` when its controller implements `DataModelAwareController`, then replaces and shows the main scene. An `IOException` is printed.
- `public Stage openModalView(...)`: loads a view similarly, configures an application-modal child stage, calls controller setup, and waits for it to close; prints and returns `null` on `IOException`.
- `public Stage getStage()`: returns the main stage.

## 4. Server source inventory

### `server/src/main/java/com/example/server/Server.java`

**`Server` — public class.**

- `public static void main(String[] args)`: launches the nested JavaFX application.
- **`StartServer` — public static nested class extending `Application`.**
  - `public void start(Stage stage) throws IOException`: loads the server dashboard FXML, sizes the window to 80% of the screen, creates and initializes the server model, connects the log controller, displays the stage, and starts the socket listener on port `9000` in a background thread. Window close triggers socket shutdown.

### `server/src/main/java/com/example/server/controller/LogController.java`

**`LogController` — public class.** Binds the server dashboard controls to the model.

- `public void setup(DataModel dataModel)`: binds mailbox and log lists; installs a selection-based binding that renders the selected mailbox’s messages as strings; sets a placeholder when no inbox is selected.
- `inboxView`, `mailView`, `serverLogView`: private FXML-injected lists.

### `server/src/main/java/com/example/server/model/DataModel.java`

**`DataModel` — public class.** Owns the in-memory server mailboxes and JavaFX-observable dashboard data.

- **`ServerOperation` — public nested enum.** Categories for initialization, login, polling, adding, deleting, and disconnecting logs.
  - `private ServerOperation(String styleClass)`: associates an operation with a dashboard CSS class.
  - `public String getStyleClass()`: returns that class.
- `public DataModel()`: initializes mailbox storage and observable properties/lists.
- `public ListProperty<MailBox> getSelectedInboxProperty()`, `public ListProperty<String> getCurrentMailProperty()`, `public ObservableList<Label> getTerminalListProperty()`: expose dashboard-bound collections/properties.
- `public int getMailBoxSize()`: returns the configured mailbox count.
- `public List<Email> getUserMails(String userMail, String id)`: finds an account and returns its messages newer than the supplied ID, or `null` if unknown.
- `public boolean addMailToMailBox(...)`: finds the specified mailbox, appends an email, and reports whether the mailbox exists.
- `public boolean deleteMailFromMailBox(String userMail, String messageId)`: finds and removes a matching message; returns false for an unknown mailbox or ID.
- `public boolean checkUserMail(String userMail)`: reports whether an account is configured.
- `public void initializeData()`: loads JSON mailboxes, displays them, and appends startup log messages.
- `private void displayMailBox()`: copies loaded mailboxes into the observable dashboard list.
- `private void loadMailBoxes()`: reads `src/main/resources/accounts.json`, parses accounts and inboxes, and constructs the mailbox/message model; catches exceptions and prints their stack traces.
- `public void addLog(ServerOperation operation, String message)`: creates a styled JavaFX label and appends it to the observable log on the JavaFX application thread.

### `server/src/main/java/com/example/server/model/MailBox.java`

**`MailBox` — public class.** Represents one account and its mutable in-memory email list. The mailbox name, address, and list are private; the list is initialized by the constructor.

- `public MailBox(String mailBoxName, String mailBoxEmail)`: initializes account identity and an empty message list.
- `public void addMail(...)`: appends a new server `Email`.
- `public String getMailBoxEmail()`: returns the account address.
- `public List<Email> getMailsNotDownloaded(String id)`: returns a new list of emails whose IDs compare lexicographically greater than the supplied ID.
- `public List<Email> getMails()`: returns the mutable internal list.
- `public String toString()`: formats account name and email for the dashboard.

### `server/src/main/java/com/example/server/model/Email.java`

**`Email` — public data class.** Stores immutable message ID, sender, recipient, subject, body, and read flag.

- `public Email(...)`: initializes the fields.
- `public String getFrom()`, `getTo()`, `getSubject()`, `getBody()`, `getId()`: expose message fields.
- `public boolean getIsRead()`: exposes the read flag.
- `public String toString()`: formats sender and subject for display.

### `server/src/main/java/com/example/server/network/SocketServer.java`

**`SocketServer` — public class.** Accepts client sockets and dispatches request handlers.

- `public SocketServer(int numThread, int port, DataModel dataModel)`: stores worker count, listening port, and shared model.
- `public void startSocket()`: creates a fixed-size executor, accepts sockets while running, and submits a `ClientHandler` for each connection; calls shutdown in `finally`.
- `public static void shutdown()`: clears the running flag, closes the listening socket if open, and shuts down the worker executor.
- `running`, `serverSocket`, `exec`: private static server-wide state; `running` is volatile.

### `server/src/main/java/com/example/server/network/ClientHandler.java`

**`ClientHandler` — public class implementing `Runnable`.** Parses and executes requests for one accepted socket.

- `public ClientHandler(Socket socket, DataModel dataModel)`: stores socket and shared server model.
- `public void run()`: reads request lines until the connection ends; skips empty/null-like lines; writes one response per processed line; logs handler exceptions to standard error.
- `private String executeTask(String line)`: validates the opcode and dispatches login, polling, send, delete, or logout; returns `404` for malformed/unknown requests; records successful operations in the server log.
- `private String formatEmails(List<Email> mails)`: serializes messages as pipe-separated fields and semicolon-separated records; returns `200` when the list is empty.
- `REQUEST_PATTERN`, `POLLING_PATTERN`, `LOGIN_LOGOUT_PATTERN`, `SEND_MAIL_PATTERN`, `DELETE_MAIL_PATTERN`: private static final regular expressions for protocol validation.

## 5. Java module descriptors

### `client/src/main/java/module-info.java`

Declares module `com.example.client`; requires JavaFX controls/FXML and `java.desktop`. Exports the root, model, controller, and view packages, and opens the root, model, controller, and view packages to FXML reflection. The network package is not exported.

### `server/src/main/java/module-info.java`

Declares module `com.example.server`; requires JavaFX controls/FXML and `json.simple`. Exports the root, model, and controller packages and opens the root, model, and controller packages to FXML reflection. The network package is not exported.

## 6. Important implementation gaps and behavioral caveats

These points describe the current source, not the intended features in `Specifiche-progetto.MD`:

- **Persistence is only partially implemented.** The server reads initial data from JSON but has no code to save changes back to disk. New and deleted messages are held only in memory and disappear when the server process exits.
- **Sending is single-recipient.** The protocol and server model add a message to one mailbox. The send parser does not support a delimited recipient list or the all-or-nothing multi-recipient validation described in the specification.
- **New messages do not receive generated IDs.** The compose controller creates messages with a null ID; `String.join` serializes that as `"null"`. The server stores it unchanged. Polling compares IDs lexicographically, so this is not reliable as an increasing message cursor, and multiple newly sent messages can share the same ID.
- **Mailbox and message access is not synchronized.** The server accepts requests on multiple worker threads, but its shared mailbox lists are ordinary mutable collections and are accessed without locks. Concurrent polling, send, and delete operations can race.
- **Login does not establish a server-side session.** The server checks the account and logs the login; later operations identify the account from each request.
- **Several spec-listed mail actions are absent.** The UI implements composing, forwarding an existing selected message, and deletion. It does not implement reply/reply-all, multiple recipients, or separate sent/trash folders.
- **The poll interval is three seconds in `SocketClient`, while the project specification says four seconds.**
- **The server UI is a dashboard/log rather than a full control panel.** The FXML has no start/stop buttons; the listener starts during application startup and is stopped on window close.
- **The receiver-side `isRead` value is transported and displayed in the model but no code marks a message as read when selected.**
- **The client and server Maven JavaFX plugin entry points appear inconsistent with the source.** The client POM names `com.example.client.HelloApplication`, which is not present in the Java inventory; the server names `com.example.server.StartServer`, whereas the nested class is `Server.StartServer`. The source-level launch methods are `Client.main` and `Server.main`.
- **Client status and asynchronous results are coarse.** Send tasks mark connectivity based on receiving any response but do not surface a server rejection to the compose UI. Forwarding resends the selected message’s existing fields, including its original sender, rather than creating a new message from the logged-in user.

## 7. Requirements from `Specifiche-progetto.MD` not yet implemented

This section compares the specification with the current source, resources, and UI. “Missing” means no implementation was found; “partial” means some of the flow exists but does not meet the stated behavior.

### Client

- **Reply and reply-all — missing.** There are no corresponding inbox actions or controller handlers. The compose view is not prefilled with the original sender/recipients, and it does not quote the original message body.
- **Sending or forwarding to multiple recipients — missing.** The compose form accepts one recipient, and the request parser and delivery model handle one mailbox only.
- **Recipient address syntax validation — missing.** Login input is checked against an email pattern, but composing checks only that recipient, subject, and body are non-empty. The client should validate address syntax without trying to determine whether the account exists.
- **Forwarding semantics — partial.** A forward action exists, but it resends the selected message unchanged, including its original sender and ID; it does not create a forwarded message from the current user or support multiple recipients.
- **Sending error feedback — partial.** The server can reject an unknown destination with `404`, but the client send task does not inspect the response code or show the rejection to the user. It can therefore report a connected server without telling the user that delivery failed.
- **Four-second polling — not met.** Polling runs every three seconds, rather than the specified four.
- **Server-initiated notification — not implemented, but not required by the design.** The specification says polling is client-initiated and disallows push/permanent sockets, so new mail is only noticed on the next poll; “immediately” is therefore bounded by the polling interval.

### Server and data management

- **Durable persistence — missing.** The server loads the three configured accounts and their initial inboxes from `accounts.json`, but never writes changed mailbox contents back to disk. Sent and deleted messages do not survive a server restart.
- **Multi-recipient atomic delivery — missing.** The server does not parse a recipient list, validate all destinations before delivery, or guarantee that it sends to none when any recipient is invalid. The current single-recipient lookup only verifies that one mailbox exists.
- **Safe concurrent mailbox access — missing.** Requests are dispatched to a thread pool, but mailbox collections and message lists are modified/read without locks or another synchronization mechanism. Concurrent reads, sends, and deletes can conflict.
- **Scaling evidence for 1,000 accounts — not demonstrated.** Accounts are data-driven rather than hard-coded, but lookups scan an `ArrayList` and there are no load or concurrency tests demonstrating the specified growth target. The server also sizes its fixed worker pool to twice the number of mailboxes.
- **Message identity and incremental polling — incomplete.** IDs are not allocated by the server. New compose requests carry a null ID, which is serialized as `"null"`; polling then uses lexicographic ID comparisons. This prevents a reliable increasing cursor and can cause duplicate IDs or incorrect incremental results.
- **Administrative start/stop controls — missing.** The dashboard provides mailbox and log views but no start or stop buttons. The listener starts automatically and is stopped when the application window closes.

### End-to-end behavior and error handling

- **Initial mailbox retrieval — partial.** Login only validates the account and returns a code. The initial inbox arrives as the first polling response rather than as an explicit mailbox response; subsequent polls use the last-received ID. This is broadly incremental, but depends on the unreliable ID behavior above.
- **Operation-level failure reporting — partial.** Login failures and connection loss have client feedback/status handling, and delete checks for a successful response. Send failures such as an unknown recipient are not reported in the UI. Logout also navigates to login immediately, before its asynchronous response is known.
- **Read-state changes — missing.** The message model carries an `isRead` flag and the UI displays message bodies, but selecting/opening a message never marks it read or updates the server.
- **Account count/configuration — currently met for the supplied seed data.** The JSON contains three accounts and the implementation loads them from a file instead of embedding their names in Java code. The data is not persisted after runtime changes.

### Unspecified requirement

The specification’s configurability sentence is incomplete: “Permette di cambiare impostazione senza” (“Allows changing a setting without …”). It does not identify the setting or the condition, so this item cannot be evaluated or implemented until clarified.

## 8. Remaining work checklist

### Build and launch

- [x] Fix the JavaFX Maven entry points in both POMs.
- [x] Verify that multiple client instances can run concurrently.

### Client behavior

- [x] Set polling to four seconds.
- [ ] Separate initial mailbox loading from incremental polling.
- [ ] Validate recipient email syntax.
- [ ] Support multiple recipients when composing and forwarding.
- [ ] Implement reply/reply-all with prefilled recipients and quoted bodies.
- [ ] Forward as the logged-in user, not the original sender.
- [ ] Generate unique message IDs and use a reliable polling cursor.
- [ ] Show server-side send failures, including unknown recipients.
- [ ] Wait for logout completion before switching views.
- [ ] Mark messages read when opened and update the server.

### Server behavior

- [ ] Persist mailbox changes across restarts.
- [ ] Validate every recipient before delivering to any recipient.
- [ ] Synchronize concurrent mailbox reads and writes.
- [ ] Size the worker pool appropriately for the account count.
- [ ] Add server start/stop controls.
- [ ] Verify performance and concurrency with 1,000 accounts.

### Verification and specification

- [ ] Test restart persistence and incremental polling.
- [ ] Test concurrent client, send, poll, and delete operations.
- [ ] Test server-down and rejected-send feedback in the client.
- [ ] Clarify the incomplete configurability requirement.

## 9. Summary

The repository is a JavaFX prototype of a text-only mail system, with separate client and server applications, a simple string protocol, JSON-based initial accounts, client-side polling, and an administrative mailbox/log view. The main implementation flow is present, but several specification requirements—especially durable persistence, safe concurrent mailbox access, generated message IDs, multi-recipient delivery, and the complete set of reply actions—are not yet implemented.
