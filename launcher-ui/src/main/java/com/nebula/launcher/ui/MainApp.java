
Java

package com.nebula.launcher.ui;

import com.nebula.auth.*;
import com.nebula.auth.model.Account;
import com.nebula.version.MojangManifestService;
import com.nebula.version.VersionManager;
import com.nebula.version.model.VersionInfo;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.util.List;

public class MainApp extends Application {
    private Label status = new Label("Not logged in");
    private ComboBox<String> instanceDropdown = new ComboBox<>();
    private ComboBox<String> versionDropdown = new ComboBox<>();
    private TextArea logArea = new TextArea();
    private Account currentAccount;
    private Path baseDir;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Nebula Launcher");
        baseDir = Path.of(System.getProperty("user.home"), ".nebula");

        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");
        root.setLeft(sidebar());
        root.setCenter(mainPanel());
        root.setBottom(bottomBar());

        Scene scene = new Scene(root, 1200, 720);
        scene.getStylesheets().add(getClass().getResource("/nebula.css").toExternalForm());
        stage.setScene(scene);
        stage.show();

        // Load versions async
        new Thread(this::loadVersions).start();
    }

    private VBox sidebar() {
        VBox sb = new VBox(10);
        sb.getStyleClass().add("sidebar");
        sb.setPadding(new Insets(16));
        Label user = new Label("Logged in as: {username}");
        user.getStyleClass().add("neon");

        Button play = new Button("Play");
        Button wardrobe = new Button("Wardrobe");
        Button mods = new Button("Mods");
        Button optimizer = new Button("Optimizer");
        Button cleaner = new Button("Cleaner");
        Button settings = new Button("Settings");
        Button joinDiscord = new Button("Join Discord");

        play.setOnAction(e -> log("Play clicked"));
        wardrobe.setOnAction(e -> log("Wardrobe clicked"));
        mods.setOnAction(e -> log("Mods clicked"));
        optimizer.setOnAction(e -> log("Optimizer clicked"));
        cleaner.setOnAction(e -> log("Cleaner clicked"));
        settings.setOnAction(e -> chooseGameDir());
        joinDiscord.setOnAction(e -> getHostServices().showDocument("https://discord.gg/yourinvite"));

        Button login = new Button("Login Microsoft");
        login.setOnAction(e -> loginMicrosoft(user));

        Button offline = new Button("Offline Mode");
        offline.setOnAction(e -> {
            TextInputDialog d = new TextInputDialog("Player");
            d.setHeaderText("Offline/local mode (single-player/testing only)");
            d.setContentText("Enter a username:");
            d.showAndWait().ifPresent(name -> {
                currentAccount = new AuthService(null, null, null).offlineAccount(name);
                user.setText("Logged in as: " + currentAccount.getUsername());
                status.setText("Offline mode (single-player/testing only)");
            });
        });

        sb.getChildren().addAll(user, play, wardrobe, mods, optimizer, cleaner, settings, joinDiscord, new Separator(), login, offline);
        return sb;
    }

    private TabPane mainPanel() {
        TabPane tabs = new TabPane();
        Tab changelog = new Tab("Changelog", new Label("Changelog goes here."));
        Tab launcherLogs = new Tab("Launcher Logs", logArea);
        Tab gameLog = new Tab("Game Log", new TextArea());
        changelog.setClosable(false);
        launcherLogs.setClosable(false);
        gameLog.setClosable(false);
        tabs.getTabs().addAll(changelog, launcherLogs, gameLog);

        // Manage Instances button top-right
        Button manageInstances = new Button("Manage Instances");
        manageInstances.setOnAction(e -> log("Manage Instances clicked"));
        HBox header = new HBox(new Region(), manageInstances);
        HBox.setHgrow(header.getChildren().get(0), Priority.ALWAYS);
        VBox v = new VBox(header, tabs);
        v.setPadding(new Insets(12));

        return new TabPane(new Tab("Main", v));
    }

    private HBox bottomBar() {
        HBox bar = new HBox(12);
        bar.setPadding(new Insets(12));
        bar.setAlignment(Pos.CENTER_LEFT);

        instanceDropdown.setPromptText("Instances");
        instanceDropdown.getItems().addAll("Default");

        versionDropdown.setPromptText("Version (All)");
        Button launch = new Button("Launch Game");
        launch.getStyleClass().add("launch-button");
        Button exit = new Button("Exit");

        Label userStatus = status;

        launch.setOnAction(e -> log("Launch requested (hook up LauncherService in next steps)"));
        exit.setOnAction(e -> Platform.exit());

        bar.getChildren().addAll(instanceDropdown, versionDropdown, launch, exit, new Region(), userStatus);
        HBox.setHgrow(bar.getChildren().get(bar.getChildren().size()-2), Priority.ALWAYS);
        return bar;
    }

    private void loadVersions() {
        try {
            VersionManager vm = new VersionManager();
            List<com.nebula.version.model.VersionInfo> list = vm.getAllVersions();
            Platform.runLater(() -> {
                versionDropdown.getItems().clear();
                for (VersionInfo v : list) versionDropdown.getItems().add(v.id + " [" + v.type + "]");
                if (!list.isEmpty()) versionDropdown.getSelectionModel().select(0);
            });
        } catch (Exception ex) {
            log("Failed to load versions: " + ex.getMessage());
        }
    }

    private void loginMicrosoft(Label user) {
        TextInputDialog mp = new TextInputDialog();
        mp.setHeaderText("Master Password (to encrypt auth tokens)");
        mp.setContentText("Enter a memorized password (not stored):");
        mp.showAndWait().ifPresentOrElse(pass -> {
            try {
                AesFileTokenStore encrypted = AuthService.defaultEncryptedStore(baseDir, pass.toCharArray());
                AuthService auth = new AuthService(new KeyringTokenStore(), encrypted, msClientIdPrompt());
                Account account = auth.loginWithMicrosoftInteractive();
                currentAccount = account;
                user.setText("Logged in as: " + account.getUsername());
                status.setText("Microsoft account ready");
                log("Microsoft OAuth successful. Welcome " + account.getUsername());
            } catch (Exception ex) {
                log("Login failed: " + ex.getMessage());
            }
        }, () -> log("Microsoft login canceled"));
    }

    private String msClientIdPrompt() {
        TextInputDialog id = new TextInputDialog();
        id.setHeaderText("Microsoft OAuth Client ID");
        id.setContentText("Enter your Azure AD App Client ID:");
        return id.showAndWait().orElseThrow();
    }

    private void chooseGameDir() {
        DirectoryChooser d = new DirectoryChooser();
        d.setTitle("Choose Instances Base Directory");
        var file = d.showDialog(null);
        if (file != null) {
            baseDir = file.toPath();
            log("Base dir set to " + baseDir);
        }
    }

    private void log(String msg) {
        logArea.appendText(msg + "\n");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
Module UIs: The sidebar labels and tab names are exactly as requested:

Sidebar labels: "Logged in as: {username}", "Play", "Wardrobe", "Mods", "Optimizer", "Cleaner", "Settings", "Join Discord"
Tabs: "Changelog", "Launcher Logs", "Game Log"
Bottom: Instances dropdown, Version dropdown (showing All versions), [Launch Game], [Exit]
Docs and repo collateral
README.md

Markdown

# Nebula Launcher

A modern, JavaFX-based Minecraft launcher + optional injected client (overlay) with instances, mods, cosmetics, optimizer, and cleaner.

Highlights
- Microsoft OAuth login (Device Code flow) via official endpoints, with refresh tokens and secure storage (OS keyring if available; otherwise AES‑GCM with user master password).
- Optional Offline/Local mode for single-player/testing only (no online servers).
- Version Manager: lists all versions (Alpha/Beta → Release/Snapshot) via Mojang's version manifest.
- Instances: create/manage per-instance mods, JVM args, memory, resource packs, cosmetics.
- Mod Manager: curated manifest, per-instance enable/disable, optional Modrinth support.
- Overlays: Fabric-based Nebula Overlay mod with HUD widgets; optional experimental agent.
- Optimizer: one-click JVM presets. Cleaner: cache and log cleanup.
- Discord Rich Presence (stub hooks; you can enable library integration later).
- Self-update: checks GitHub Releases and stages updates for next restart (TODO placeholder in this code).

Legal and Ethical
- Uses official Microsoft/Xbox/Mojang APIs. No piracy, no token forgery.
- Offline mode is for single-player/testing only. Do not use offline mode to join online servers.
- No cheats. Helper features are opt-in and off by default. Respect server rules.

## Quick Start (Developers)
Prereqs: JDK 17+, Git, internet.
```bash
git clone https://github.com/YOUR_GITHUB/NebulaLauncher.git
cd NebulaLauncher
./gradlew build
./gradlew :launcher-ui:run
Pack installers (jlink image in build/image):

Bash

./gradlew :launcher-ui:packageAll
Non-coder Quick Start
See NEBULA_QUICKSTART.txt in repo root.

Microsoft OAuth Setup
Create an Azure AD consumer app (Personal Microsoft Account).
Note Client ID.
During login, Nebula asks for the Client ID (stored in memory for the session only). You can hardcode it via config later.
Overlay Options
Preferred: Build overlay-fabric and drop the JAR into your instance mods/ folder.
Experimental: Use injector-overlay agent JAR with -javaagent (enable in instance JVM settings).
Secure Token Storage
If OS keyring is available, token reference can be stored there.
Otherwise, Nebula encrypts tokens with AES‑GCM using a master password you enter on startup. The password is not stored. The encrypted blob is saved to ~/.nebula/tokens/.
CI and Releases
GitHub Actions build on push and attach artifacts on tag.
See .github/workflows/*.yml.
Docs
See /docs for marketing, tech spec, manual, safety/legal.
License: MIT

text


docs/index.md (GitHub Pages landing)
```markdown
# Nebula Launcher Docs

- [Marketing](marketing.md)
- [Technical Spec](technical_spec.md)
- [User Manual](user_manual.md)
- [Safety & Legal](safety_legal.md)

Publish this directory via GitHub Pages (Settings → Pages → Deploy from branch → main /docs).
