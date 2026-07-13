package com.aegisvision.cctv;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Popup;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

final class DashboardView extends BorderPane {
    private final ObservableList<EventItem> events = FXCollections.observableArrayList(
            new EventItem("EVT-1052", "Fight or commotion", "Critical", "10:42", "CAM-018", "North perimeter", false, "Snapshot + clip", "Escalation pending"),
            new EventItem("EVT-1051", "Restricted-zone entry", "High", "10:38", "CAM-011", "Loading dock", false, "Snapshot", "Delivered"),
            new EventItem("EVT-1050", "Camera impaired", "Medium", "10:31", "CAM-026", "Warehouse aisle 4", false, "Snapshot", "Not required"),
            new EventItem("EVT-1049", "After-hours movement", "High", "10:18", "CAM-004", "Administration", true, "Snapshot", "Delivered"),
            new EventItem("EVT-1048", "Loitering", "Medium", "09:57", "CAM-009", "East gate", false, "Snapshot", "Not required"),
            new EventItem("EVT-1047", "Multiple people running", "High", "09:41", "CAM-037", "Parking exit", false, "Snapshot + clip", "Delivered"),
            new EventItem("EVT-1046", "Ordinary movement", "Low", "09:32", "CAM-001", "Main entrance", true, "Not required", "Not required")
    );
    private final ObservableList<CameraItem> cameras = FXCollections.observableArrayList(
            new CameraItem("Main entrance", "rtsp://10.20.1.11/stream1", "http://10.20.1.11/onvif/device_service", "Axis", "M3085-V", "10.20.1.11", "Main entrance", "Administration", "Ground", "Public entry", "High", true, "CRED-CAM-001", "Online", "2026-05-12 09:14", "2026-07-13 08:05", "Registered"),
            new CameraItem("North perimeter", "rtsp://10.20.1.18/stream1", "http://10.20.1.18/onvif/device_service", "Hanwha", "QNO-8080R", "10.20.1.18", "North fence", "Administration", "Exterior", "Restricted perimeter", "Critical", true, "CRED-CAM-018", "Online", "2026-05-12 09:25", "2026-07-13 08:04", "Registered"),
            new CameraItem("Warehouse aisle 4", "rtsp://10.20.2.26/stream1", "Not available", "Bosch", "NBE-5704", "10.20.2.26", "Aisle 4", "Distribution", "Ground", "Warehouse floor", "Normal", true, "CRED-CAM-026", "Impaired", "2026-05-13 11:42", "2026-07-13 10:31", "Registered"),
            new CameraItem("Discovered device", "Pending validation", "http://10.20.3.44/onvif/device_service", "Unknown", "Unknown", "10.20.3.44", "Unassigned", "Unassigned", "Unassigned", "Unassigned", "Normal", false, "Not assigned", "Candidate", "Not registered", "2026-07-13 10:50", "Discovered candidate")
    );

    private final Popup navigationPopup = new Popup();
    private final Button menuButton = new Button();
    private final Label currentPage = new Label();
    private final StackPane contentHost = new StackPane();
    private final Map<Page, Button> navigationButtons = new EnumMap<>(Page.class);
    private boolean navigationOpen;

    DashboardView() {
        getStyleClass().add("app-shell");
        configureNavigationPopup();
        setTop(createTopBar());
        setCenter(contentHost);
        setBottom(createStatusBar());
        showPage(Page.DASHBOARD);
    }

    private void configureNavigationPopup() {
        ScrollPane scroll = new ScrollPane(createNavigation());
        scroll.setFitToWidth(true);
        scroll.setPrefViewportWidth(278);
        scroll.setPrefViewportHeight(500);
        scroll.getStyleClass().add("navigation-scroll");
        navigationPopup.getContent().add(scroll);
        navigationPopup.setAutoFix(true);
        navigationPopup.setAutoHide(true);
        navigationPopup.setHideOnEscape(true);
        navigationPopup.setOnHidden(event -> {
            navigationOpen = false;
            menuButton.setAccessibleText("Open navigation menu");
        });
    }

    private Node createNavigation() {
        ImageView mark = new ImageView(new Image(Objects.requireNonNull(DashboardView.class.getResource(
                "/com/aegisvision/cctv/icons/app/CraftView-AppIcon-48.png"),
                "Missing CraftView navigation logo").toExternalForm()));
        mark.setFitWidth(38);
        mark.setFitHeight(38);
        mark.setPreserveRatio(true);
        mark.setSmooth(true);
        mark.getStyleClass().add("app-mark");
        Label name = new Label("CraftView");
        name.getStyleClass().add("brand-name");
        Label subtitle = new Label("ADVANCED AI SURVEILLANCE SYSTEM");
        subtitle.getStyleClass().add("brand-edition");
        HBox brand = new HBox(10, mark, new VBox(0, name, subtitle));
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.getStyleClass().add("brand");

        VBox operations = navGroup("OPERATIONS",
                Page.DASHBOARD, Page.LIVE_MONITOR, Page.EVENT_LOG, Page.INCIDENT_REVIEW);
        VBox configuration = navGroup("CONFIGURATION",
                Page.CAMERA_MANAGEMENT, Page.ZONE_MANAGEMENT, Page.AI_SETTINGS,
                Page.NOTIFICATION_SETTINGS, Page.FACE_REGISTRY);
        VBox administration = navGroup("ADMINISTRATION",
                Page.REPORTS_ANALYTICS, Page.AUDIT_LOG, Page.USERS_ROLES, Page.SYSTEM_HEALTH);

        VBox navigation = new VBox(14, brand, operations, configuration, administration);
        navigation.getStyleClass().add("navigation");
        return navigation;
    }

    private VBox navGroup(String title, Page... pages) {
        Label heading = new Label(title);
        heading.getStyleClass().add("nav-section-label");
        VBox group = new VBox(3, heading);
        for (Page page : pages) {
            group.getChildren().add(navButton(page));
        }
        return group;
    }

    private Button navButton(Page page) {
        StackPane icon = new StackPane(SvgIcon.load(page.icon, 16));
        icon.getStyleClass().add("nav-icon");
        Label text = new Label(page.title);
        HBox graphic = new HBox(11, icon, text);
        graphic.setAlignment(Pos.CENTER_LEFT);
        Button button = new Button();
        button.setGraphic(graphic);
        button.setMaxWidth(Double.MAX_VALUE);
        button.getStyleClass().add("nav-button");
        button.setAccessibleText(page.title);
        button.setOnAction(event -> {
            showPage(page);
            setNavigationOpen(false);
        });
        navigationButtons.put(page, button);
        return button;
    }

    private Node createTopBar() {
        menuButton.setGraphic(SvgIcon.load("menu", 19));
        menuButton.setTooltip(new Tooltip("Open navigation menu"));
        menuButton.setAccessibleText("Open navigation menu");
        menuButton.getStyleClass().add("menu-button");
        menuButton.setOnAction(event -> setNavigationOpen(!navigationOpen));

        Label appName = new Label("CraftView");
        appName.getStyleClass().add("top-brand-name");
        Label divider = new Label("/");
        divider.getStyleClass().add("top-divider");
        currentPage.getStyleClass().add("top-page-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label scope = new Label("UI prototype");
        scope.getStyleClass().add("prototype-label");
        HBox top = new HBox(12, menuButton, appName, divider, currentPage, spacer, scope);
        top.setAlignment(Pos.CENTER_LEFT);
        top.getStyleClass().add("top-bar");
        return top;
    }

    private Node createStatusBar() {
        Circle status = new Circle(3);
        status.getStyleClass().add("status-neutral");
        Label text = new Label("Presentation data only - no backend connected");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label product = new Label("CraftView desktop control centre");
        HBox bar = new HBox(8, status, text, spacer, product);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("status-bar");
        return bar;
    }

    private void showPage(Page page) {
        currentPage.setText(page.title);
        navigationButtons.values().forEach(button -> button.getStyleClass().remove("selected"));
        Button selected = navigationButtons.get(page);
        if (selected != null) selected.getStyleClass().add("selected");
        Node content = switch (page) {
            case DASHBOARD -> dashboardPage();
            case LIVE_MONITOR -> liveMonitorPage();
            case EVENT_LOG -> eventLogPage();
            case INCIDENT_REVIEW -> incidentReviewPage();
            case CAMERA_MANAGEMENT -> cameraManagementPage();
            case ZONE_MANAGEMENT -> zoneManagementPage();
            case AI_SETTINGS -> aiSettingsPage();
            case NOTIFICATION_SETTINGS -> notificationSettingsPage();
            case FACE_REGISTRY -> faceRegistryPage();
            case REPORTS_ANALYTICS -> reportsAnalyticsPage();
            case AUDIT_LOG -> auditLogPage();
            case USERS_ROLES -> usersRolesPage();
            case SYSTEM_HEALTH -> systemHealthPage();
        };
        contentHost.getChildren().setAll(content);
    }

    private Node dashboardPage() {
        FlowPane summary = flow(
                metricCard("LIVE EVENTS", "7", "Current presentation feed", "accent"),
                metricCard("CAMERA STATUS", "3 / 4", "Online in registered sample", "success"),
                metricCard("ACTIVE INCIDENTS", "5", "Awaiting acknowledgement or review", "danger")
        );

        FlowPane severity = flow(
                severityCard("LOW", "1", "low"), severityCard("MEDIUM", "2", "medium"),
                severityCard("HIGH", "3", "high"), severityCard("CRITICAL", "1", "critical")
        );

        TableView<EventItem> recent = eventTable(events);
        recent.setPrefHeight(260);

        FlowPane operational = flow(
                detailCard("PROCESSING LOAD", "CPU 42%", "GPU 37%  |  Queue depth 18"),
                detailCard("NOTIFICATION STATUS", "3 delivered", "1 escalation pending  |  0 failures"),
                detailCard("SYSTEM HEALTH", "Operational", "1 camera impaired  |  Storage 61% used")
        );
        return page("Dashboard", "Live operational summaries defined for the control centre.",
                summary, section("Severity distribution", severity), section("Recent event feed", recent), operational);
    }

    private Node liveMonitorPage() {
        Label focusedName = new Label("North perimeter");
        focusedName.getStyleClass().add("focused-camera-name");
        Label focusedMeta = muted("CAM-018  |  Restricted perimeter  |  Online");
        Label previewText = new Label("SELECTED HIGH-RESOLUTION FEED");
        previewText.getStyleClass().add("preview-label");
        StackPane focusedFeed = new StackPane(previewText);
        focusedFeed.getStyleClass().add("focused-feed");
        focusedFeed.setMinWidth(0);
        focusedFeed.setMinHeight(0);
        focusedFeed.setPrefWidth(800);
        focusedFeed.setMaxWidth(900);
        focusedFeed.prefHeightProperty().bind(focusedFeed.widthProperty().multiply(0.8));
        VBox focus = section("Focused live feed", focusedName, focusedMeta, focusedFeed);

        ComboBox<String> group = new ComboBox<>(FXCollections.observableArrayList(
                "All cameras", "Critical priority", "Administration", "Distribution"));
        group.getSelectionModel().selectFirst();
        Label paging = muted("Page 1 of 1");
        HBox controls = new HBox(8, new Label("Camera group"), group, new Region(), paging);
        HBox.setHgrow(controls.getChildren().get(2), Priority.ALWAYS);
        controls.setAlignment(Pos.CENTER_LEFT);

        TilePane cameraGrid = new TilePane(10, 10);
        cameraGrid.setPrefColumns(3);
        cameraGrid.setPrefTileWidth(250);
        cameraGrid.setPrefTileHeight(200);
        cameraGrid.setTileAlignment(Pos.CENTER_LEFT);
        cameraGrid.getStyleClass().add("camera-grid");
        for (CameraItem camera : cameras.stream()
                .filter(item -> item.enabled && "Registered".equals(item.registrationState))
                .toList()) {
            Button tile = cameraThumbnail(camera);
            tile.setOnAction(event -> {
                focusedName.setText(camera.name);
                focusedMeta.setText(camera.host + "  |  " + camera.zone + "  |  " + camera.health);
                previewText.setText("SELECTED HIGH-RESOLUTION FEED - " + camera.health.toUpperCase());
            });
            cameraGrid.getChildren().add(tile);
        }
        return page("Live Monitor", "Selected feed and reduced-rate camera thumbnails.",
                focus, section("Camera grid", controls, cameraGrid));
    }

    private Node eventLogPage() {
        TableView<EventItem> table = eventTable(events);
        table.setPrefHeight(520);
        Label actionState = muted("Select an event that requires acknowledgement.");
        Button review = actionButton("Open in Incident Review");
        review.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        review.setOnAction(event -> showPage(Page.INCIDENT_REVIEW));
        Button acknowledge = actionButton("Acknowledge");
        acknowledge.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        acknowledge.setOnAction(event -> {
            EventItem selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selected.acknowledged = true;
                table.refresh();
                actionState.setText("Acknowledgement shown locally; final action will be audited by application services.");
            }
        });
        return page("Event Log", "Structured surveillance events produced by the event engine.",
                section("Event records", table, new HBox(8, review, acknowledge), actionState));
    }

    private Node incidentReviewPage() {
        EventItem incident = events.getFirst();
        GridPane details = detailGrid(
                "Event", incident.id, "Type", incident.type,
                "Severity", incident.severity, "Time", incident.time,
                "Camera", incident.camera, "Zone", incident.zone,
                "Acknowledgement", incident.acknowledged ? "Acknowledged" : "Required",
                "Notification", incident.notification
        );
        StackPane snapshot = evidencePlaceholder("EVENT SNAPSHOT");
        StackPane clip = evidencePlaceholder("SHORT INCIDENT CLIP");
        FlowPane evidence = flow(snapshot, clip);
        Label auditNotice = governed("Evidence access, export, acknowledgement and escalation are permission-controlled and audited.");
        Label actionState = muted("No presentation action selected.");
        HBox actions = new HBox(8,
                localAction("Acknowledge", actionState), localAction("Escalate", actionState),
                localAction("Open evidence", actionState), localAction("Export evidence", actionState));
        return page("Incident Review", "Review an incident, its context and approved evidence.",
                section("Incident details", details), section("Associated evidence", evidence), auditNotice, actions, actionState);
    }

    private Node cameraManagementPage() {
        TableView<CameraItem> table = new TableView<>(cameras);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().setAll(List.of(
                column("Name", item -> item.name, 170), column("Host / IP", item -> item.host, 110),
                column("Priority", item -> item.priority, 85), column("Health", item -> item.health, 90),
                column("Registration", item -> item.registrationState, 130)
        ));
        table.setPrefHeight(220);
        table.getSelectionModel().selectFirst();

        CameraItem camera = cameras.getFirst();
        GridPane metadata = detailGrid(
                "Display name", camera.name, "RTSP URL", camera.rtsp,
                "ONVIF service URL", camera.onvif, "Manufacturer / model", camera.manufacturer + " / " + camera.model,
                "Host / IP", camera.host, "Location", camera.location,
                "Building / floor", camera.building + " / " + camera.floor, "Zone", camera.zone,
                "Priority", camera.priority, "Enabled", Boolean.toString(camera.enabled),
                "Credential reference", camera.credentialReference, "Health", camera.health,
                "Created", camera.created, "Updated", camera.updated
        );

        GridPane registration = formGrid(
                "Display name", new TextField(), "RTSP URL", new TextField(),
                "ONVIF service URL", new TextField(), "Host / IP", new TextField(),
                "Manufacturer", new TextField(), "Model", new TextField(),
                "Location", new TextField(), "Building", new TextField(),
                "Floor", new TextField(), "Zone", new TextField(),
                "Credential", credentialField(), "Priority", combo("Critical", "High", "Normal", "Low")
        );
        CheckBox enabled = new CheckBox("Enabled after operator approval");
        Label state = muted("UI-only registration form; no discovery, validation or persistence is performed.");
        HBox lifecycle = new HBox(8,
                localAction("Discover ONVIF", state), localAction("Manual RTSP", state),
                localAction("Register / approve", state), localAction("Update", state),
                localAction("Disable", state), localAction("Delete", state));
        return page("Camera Management", "Discover candidates and manage operator-approved camera registration.",
                section("Registered cameras and discovered candidates", table),
                section("Selected camera metadata", metadata),
                section("Registration fields", registration, enabled, lifecycle, state),
                governed("Registration, updates, disablement and deletion are audited sensitive actions."));
    }

    private Node zoneManagementPage() {
        ObservableList<ZoneItem> zones = FXCollections.observableArrayList(
                new ZoneItem("Restricted perimeter", "Administration", "Exterior", "1", "Restricted", "Not approved", "Entry / exit and restricted-zone policy"),
                new ZoneItem("Public entry", "Administration", "Ground", "1", "Standard", "Not approved", "Movement policy"),
                new ZoneItem("Warehouse floor", "Distribution", "Ground", "1", "Standard", "Not approved", "Loitering and movement policy")
        );
        TableView<ZoneItem> table = new TableView<>(zones);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().setAll(List.of(
                column("Zone", item -> item.name, 170), column("Building", item -> item.building, 120),
                column("Floor", item -> item.floor, 90), column("Cameras", item -> item.cameraCount, 75),
                column("Restricted", item -> item.restriction, 100), column("Face intelligence", item -> item.faceApproval, 125)
        ));
        table.setPrefHeight(300);
        GridPane editor = formGrid(
                "Zone name", new TextField("Restricted perimeter"), "Building", new TextField("Administration"),
                "Floor", new TextField("Exterior"), "Camera assignment", combo("CAM-018", "CAM-001", "CAM-026"),
                "Restricted-zone state", combo("Restricted", "Standard"),
                "Zone-aware policy", new TextField("Entry / exit and restricted-zone policy"),
                "Face intelligence", combo("Not approved", "Approved by policy")
        );
        Label state = muted("Zone definition changes remain local to this UI prototype.");
        return page("Zone Management", "Manage location hierarchy, camera assignments and zone-aware policy state.",
                section("Defined zones", table), section("Zone definition", editor, localAction("Apply mock changes", state), state));
    }

    private Node aiSettingsPage() {
        Slider motion = threshold(0.35);
        Slider detection = threshold(0.70);
        Slider behavior = threshold(0.80);
        GridPane thresholds = formGrid(
                "Motion / activity gate", motion, "Object detection confidence", detection,
                "Behavior confirmation", behavior, "Inference interval", combo("Controlled", "Reduced", "Priority only")
        );
        VBox behaviors = new VBox(8,
                checked("Loitering detection"), checked("Restricted-zone entry detection"),
                checked("After-hours movement detection"), checked("Multiple-people-running detection"),
                checked("Fight or commotion detection"), checked("Fall or accident detection"),
                checked("Crowd activity analysis"));
        CheckBox face = new CheckBox("Enable optional face intelligence");
        face.setDisable(true);
        Label faceState = governed("Disabled. Authorised administrator approval and approved zones are required.");
        Label outcomes = muted("Permitted result states: Known match, Unknown, Watchlist candidate, Insufficient confidence, Not visible, Not required, Not authorised.");
        Label state = muted("No threshold changes have been applied.");
        return page("AI Settings", "Presentation controls for models, thresholds and governed intelligence features.",
                section("Detection and processing settings", thresholds), section("Behavior analysis", behaviors),
                section("Optional face intelligence", face, faceState, outcomes),
                governed("AI threshold changes are security-sensitive and audited."), localAction("Apply mock settings", state), state);
    }

    private Node notificationSettingsPage() {
        TableView<String[]> rules = stringTable(List.of(
                new String[]{"Critical events", "All approved zones", "Security role", "Immediate + escalation"},
                new String[]{"High events", "Assigned zones", "Operator role", "Immediate"},
                new String[]{"Medium / Low", "All zones", "None", "No mobile alert"}
        ), "Rule", "Zone routing", "Role routing", "Delivery");
        TableView<String[]> devices = stringTable(List.of(
                new String[]{"Operator device 01", "Enrolled", "Security role", "Active"},
                new String[]{"Supervisor device 02", "Enrolled", "Supervisor role", "Active"}
        ), "Device", "Enrollment", "Linked role", "Status");
        TableView<String[]> history = stringTable(List.of(
                new String[]{"EVT-1052", "Escalation pending", "10:42"},
                new String[]{"EVT-1051", "Delivered", "10:38"},
                new String[]{"EVT-1049", "Delivered", "10:18"}
        ), "Event", "Delivery status", "Time");
        Label qr = new Label("TEMPORARY QR PAIRING TOKEN\nExpires after the configured interval\nUser or role approval still required");
        qr.getStyleClass().add("qr-placeholder");
        Label state = muted("No device action selected.");
        HBox actions = new HBox(8, localAction("Create temporary pairing token", state), localAction("Revoke selected device", state));
        return page("Notification Settings", "Rules, subscriptions, approved devices and delivery status.",
                section("Notification rules and subscriptions", rules), section("Enrolled devices", devices, actions, state),
                section("Secure QR device pairing", qr, governed("Scanning alone does not grant permanent access.")),
                section("Notification history", history));
    }

    private Node faceRegistryPage() {
        Label disabled = governed("Face intelligence is disabled and no zones are approved for this capability.");
        TableView<String[]> profiles = stringTable(List.of(), "Profile reference", "Approved use case", "Status");
        profiles.setPlaceholder(new Label("Registry unavailable while capability is disabled or not authorised"));
        Button change = actionButton("Modify biometric profile");
        change.setDisable(true);
        Label outcomes = muted("Recognition outcomes remain cautious: Known match, Unknown, Watchlist candidate, Insufficient confidence, Not visible, Not required, Not authorised.");
        return page("Face Registry", "Governed biometric registry access and capability state.",
                disabled, section("Registry profiles", profiles, change), outcomes,
                governed("Profile access and biometric profile changes are permission-controlled and audited."));
    }

    private Node reportsAnalyticsPage() {
        FlowPane analytics = flow(
                metricCard("EVENT COUNT", "1,284", "Current presentation period", "accent"),
                metricCard("CAMERA STATUS", "3 / 4", "Registered sample online", "success"),
                metricCard("ACTIVE INCIDENTS", "5", "Current review state", "danger"),
                metricCard("NOTIFICATIONS", "3 delivered", "1 escalation pending", "warning")
        );
        FlowPane severity = flow(
                severityCard("LOW", "1", "low"), severityCard("MEDIUM", "2", "medium"),
                severityCard("HIGH", "3", "high"), severityCard("CRITICAL", "1", "critical")
        );
        FlowPane processing = flow(
                detailCard("PROCESSING", "42% CPU", "37% GPU  |  18 queued"),
                detailCard("SYSTEM HEALTH", "Operational", "1 impaired camera"),
                detailCard("EVIDENCE STORAGE", "61% used", "Retention policy applied by backend")
        );
        return page("Reports and Analytics", "Static presentation of specified operational analytics.",
                analytics, section("Severity distribution", severity), section("Processing and health", processing));
    }

    private Node auditLogPage() {
        TableView<String[]> audit = stringTable(List.of(
                new String[]{"10:44", "Operator", "Incident acknowledgement", "EVT-1049", "Recorded"},
                new String[]{"10:21", "Administrator", "AI threshold change", "Behavior confirmation", "Recorded"},
                new String[]{"09:52", "Administrator", "Camera configuration change", "CAM-026", "Recorded"},
                new String[]{"09:30", "Supervisor", "Evidence access", "EVT-1047", "Recorded"},
                new String[]{"09:12", "Administrator", "Device enrollment", "Operator device 01", "Recorded"},
                new String[]{"08:47", "Administrator", "Role update", "Operator role", "Recorded"}
        ), "Time", "Actor", "Sensitive action", "Target", "Result");
        audit.setPrefHeight(500);
        return page("Audit Log", "Read-only presentation of security-sensitive actions.", section("Audit records", audit));
    }

    private Node usersRolesPage() {
        TableView<String[]> users = stringTable(List.of(
                new String[]{"Operator 01", "Operator", "Active session"},
                new String[]{"Supervisor 01", "Supervisor", "No active session"},
                new String[]{"Administrator 01", "Administrator", "Active session"}
        ), "User", "Role", "Session state");
        GridPane permissions = new GridPane();
        permissions.setHgap(18);
        permissions.setVgap(10);
        String[] names = {"Live feeds", "Events", "Evidence", "Settings", "Face data"};
        for (int index = 0; index < names.length; index++) {
            permissions.add(new Label(names[index]), 0, index);
            CheckBox allowed = new CheckBox("Allowed");
            allowed.setSelected(index < 2);
            permissions.add(allowed, 1, index);
        }
        Label state = muted("No role changes have been applied.");
        return page("Users and Roles", "Users, roles, permissions and session-control state.",
                section("Users and assigned roles", users), section("Selected role permissions", permissions,
                        governed("Role updates are audited."), localAction("Apply mock role update", state), state));
    }

    private Node systemHealthPage() {
        FlowPane metrics = flow(
                healthMetric("CAMERA UPTIME", "99.2%", "Nominal"),
                healthMetric("FRAME PROCESSING", "184 fps", "Nominal"),
                healthMetric("AI INFERENCE LATENCY", "42 ms", "Nominal"),
                healthMetric("QUEUE DEPTH", "18", "Nominal"),
                healthMetric("DROPPED FRAMES", "0.6%", "Nominal"),
                healthMetric("DATABASE LATENCY", "12 ms", "Nominal"),
                healthMetric("REDIS LATENCY", "3 ms", "Nominal"),
                healthMetric("SSE CLIENTS", "4", "Connected"),
                healthMetric("NOTIFICATION FAILURES", "0", "Nominal"),
                healthMetric("EVIDENCE STORAGE", "61%", "Nominal"),
                healthMetric("CPU LOAD", "42%", "Nominal"),
                healthMetric("GPU LOAD", "37%", "Nominal"),
                healthMetric("MEMORY LOAD", "54%", "Nominal")
        );
        return page("System Health", "Read-only observability and health-check presentation.",
                governed("Overall health check: Operational. One camera is impaired."), metrics);
    }

    private TableView<EventItem> eventTable(ObservableList<EventItem> items) {
        TableView<EventItem> table = new TableView<>(items);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().setAll(List.of(
                column("Time", item -> item.time, 65), column("Event type", item -> item.type, 170),
                column("Severity", item -> item.severity, 80), column("Camera", item -> item.camera, 90),
                column("Zone", item -> item.zone, 130),
                column("Acknowledgement", item -> item.acknowledged ? "Acknowledged" : "Required", 115),
                column("Evidence", item -> item.evidence, 105), column("Notification", item -> item.notification, 120)
        ));
        return table;
    }

    private <T> TableColumn<T, String> column(String title, Function<T, String> value, double width) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new ReadOnlyStringWrapper(value.apply(data.getValue())));
        column.setPrefWidth(width);
        column.setReorderable(false);
        return column;
    }

    private TableView<String[]> stringTable(List<String[]> rows, String... headings) {
        ObservableList<String[]> items = FXCollections.observableArrayList(rows);
        TableView<String[]> table = new TableView<>(items);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        for (int index = 0; index < headings.length; index++) {
            int valueIndex = index;
            table.getColumns().add(column(headings[index], row -> row[valueIndex], 130));
        }
        table.setPrefHeight(Math.max(150, Math.min(340, rows.size() * 42 + 48)));
        return table;
    }

    private ScrollPane page(String title, String subtitle, Node... nodes) {
        Label pageTitle = new Label(title);
        pageTitle.getStyleClass().add("page-title");
        Label pageSubtitle = muted(subtitle);
        pageSubtitle.getStyleClass().add("page-subtitle");
        VBox body = new VBox(17, new VBox(3, pageTitle, pageSubtitle));
        body.getChildren().addAll(nodes);
        body.getStyleClass().add("content");
        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setPannable(true);
        scroll.getStyleClass().add("content-scroll");
        return scroll;
    }

    private VBox section(String title, Node... nodes) {
        Label heading = new Label(title);
        heading.getStyleClass().add("section-title");
        VBox section = new VBox(11, heading);
        section.getChildren().addAll(nodes);
        section.getStyleClass().add("section-card");
        return section;
    }

    private FlowPane flow(Node... nodes) {
        FlowPane pane = new FlowPane(12, 12, nodes);
        pane.setPrefWrapLength(950);
        return pane;
    }

    private VBox metricCard(String label, String value, String detail, String tone) {
        Label heading = new Label(label);
        heading.getStyleClass().add("metric-label");
        Label number = new Label(value);
        number.getStyleClass().add("metric-value");
        Label context = muted(detail);
        context.setWrapText(true);
        VBox card = new VBox(4, heading, number, context);
        card.setPrefWidth(270);
        card.getStyleClass().add("metric-card");
        return card;
    }

    private VBox severityCard(String label, String value, String tone) {
        Label heading = new Label(label);
        heading.getStyleClass().add("metric-label");
        Label number = new Label(value);
        number.getStyleClass().add("severity-value");
        VBox card = new VBox(5, heading, number);
        card.setPrefWidth(180);
        card.getStyleClass().add("severity-card");
        return card;
    }

    private VBox detailCard(String title, String value, String detail) {
        Label heading = new Label(title);
        heading.getStyleClass().add("metric-label");
        Label main = new Label(value);
        main.getStyleClass().add("detail-value");
        Label supporting = muted(detail);
        supporting.setWrapText(true);
        VBox card = new VBox(5, heading, main, supporting);
        card.setPrefWidth(285);
        card.getStyleClass().add("detail-card");
        return card;
    }

    private VBox healthMetric(String title, String value, String status) {
        ProgressBar progress = new ProgressBar(healthProgress(value));
        progress.setMaxWidth(Double.MAX_VALUE);
        VBox card = detailCard(title, value, status);
        card.getChildren().add(progress);
        return card;
    }

    private double healthProgress(String value) {
        if (value.endsWith("%")) {
            try {
                return Double.parseDouble(value.replace("%", "")) / 100.0;
            } catch (NumberFormatException ignored) {
                return 0.5;
            }
        }
        return 0.55;
    }

    private Button cameraThumbnail(CameraItem camera) {
        Label name = new Label(camera.name);
        name.getStyleClass().add("feed-name");
        Label metadata = muted(camera.host + "  |  " + camera.zone);
        Label status = new Label(camera.health.toUpperCase());
        status.getStyleClass().addAll("status-chip", camera.health.toLowerCase());
        String stateIcon = "Impaired".equals(camera.health) ? "camera-impaired" : "camera-online";
        HBox state = new HBox(6, SvgIcon.load(stateIcon, 15), status);
        state.setAlignment(Pos.CENTER_LEFT);
        VBox graphic = new VBox(8, state, name, metadata);
        Button tile = new Button();
        tile.setGraphic(graphic);
        tile.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        tile.setAlignment(Pos.BOTTOM_LEFT);
        tile.getStyleClass().add("camera-tile");
        return tile;
    }

    private StackPane evidencePlaceholder(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("preview-label");
        StackPane pane = new StackPane(label);
        pane.setPrefSize(330, 180);
        pane.getStyleClass().add("evidence-placeholder");
        return pane;
    }

    private GridPane detailGrid(String... entries) {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(9);
        for (int index = 0; index + 1 < entries.length; index += 2) {
            Label key = new Label(entries[index]);
            key.getStyleClass().add("detail-key");
            Label value = new Label(entries[index + 1]);
            value.setWrapText(true);
            grid.add(key, 0, index / 2);
            grid.add(value, 1, index / 2);
        }
        return grid;
    }

    private GridPane formGrid(Object... entries) {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        for (int index = 0; index + 1 < entries.length; index += 2) {
            Label key = new Label(entries[index].toString());
            key.getStyleClass().add("detail-key");
            Node control = (Node) entries[index + 1];
            if (control instanceof Region region) region.setMaxWidth(Double.MAX_VALUE);
            grid.add(key, 0, index / 2);
            grid.add(control, 1, index / 2);
            GridPane.setHgrow(control, Priority.ALWAYS);
        }
        return grid;
    }

    private PasswordField credentialField() {
        PasswordField field = new PasswordField();
        field.setPromptText("Credential input is never displayed as stored text");
        return field;
    }

    private ComboBox<String> combo(String... values) {
        ComboBox<String> combo = new ComboBox<>(FXCollections.observableArrayList(values));
        combo.getSelectionModel().selectFirst();
        return combo;
    }

    private Slider threshold(double value) {
        Slider slider = new Slider(0, 1, value);
        slider.setShowTickLabels(true);
        slider.setShowTickMarks(true);
        slider.setMajorTickUnit(0.25);
        return slider;
    }

    private CheckBox checked(String text) {
        CheckBox checkBox = new CheckBox(text);
        checkBox.setSelected(true);
        return checkBox;
    }

    private Button actionButton(String text) {
        Button button = new Button(text);
        String icon = switch (text) {
            case "Open in Incident Review" -> "incident-review";
            case "Acknowledge" -> "acknowledge";
            case "Modify biometric profile" -> "face-registry";
            default -> null;
        };
        if (icon != null) button.setGraphic(SvgIcon.load(icon, 16));
        button.getStyleClass().add("action-button");
        return button;
    }

    private Button localAction(String text, Label state) {
        Button button = actionButton(text);
        String icon = switch (text) {
            case "Acknowledge" -> "acknowledge";
            case "Escalate" -> "escalate";
            case "Open evidence" -> "evidence-snapshot";
            case "Export evidence" -> "incident-clip";
            case "Create temporary pairing token" -> "device-pairing";
            default -> null;
        };
        if (icon != null) button.setGraphic(SvgIcon.load(icon, 16));
        button.setOnAction(event -> state.setText(text + " selected in the UI only; no backend command was sent."));
        return button;
    }

    private Label governed(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("governance-notice");
        return label;
    }

    private Label muted(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("muted");
        return label;
    }

    private void setNavigationOpen(boolean open) {
        if (!open) {
            navigationPopup.hide();
            navigationOpen = false;
            menuButton.setAccessibleText("Open navigation menu");
            return;
        }
        Bounds anchor = menuButton.localToScreen(menuButton.getBoundsInLocal());
        if (anchor == null) return;
        navigationOpen = true;
        menuButton.setAccessibleText("Close navigation menu");
        navigationPopup.show(menuButton, anchor.getMinX(), anchor.getMaxY() + 7);
    }

    void dispose() {
        navigationPopup.hide();
    }

    private enum Page {
        DASHBOARD("dashboard", "Dashboard"),
        LIVE_MONITOR("live-monitor", "Live Monitor"),
        EVENT_LOG("event-log", "Event Log"),
        INCIDENT_REVIEW("incident-review", "Incident Review"),
        CAMERA_MANAGEMENT("camera-management", "Camera Management"),
        ZONE_MANAGEMENT("zone-management", "Zone Management"),
        AI_SETTINGS("ai-settings", "AI Settings"),
        NOTIFICATION_SETTINGS("notification-settings", "Notification Settings"),
        FACE_REGISTRY("face-registry", "Face Registry"),
        REPORTS_ANALYTICS("reports-analytics", "Reports and Analytics"),
        AUDIT_LOG("audit-log", "Audit Log"),
        USERS_ROLES("users-roles", "Users and Roles"),
        SYSTEM_HEALTH("system-health", "System Health");

        private final String icon;
        private final String title;

        Page(String icon, String title) {
            this.icon = icon;
            this.title = title;
        }
    }

    private static final class EventItem {
        private final String id;
        private final String type;
        private final String severity;
        private final String time;
        private final String camera;
        private final String zone;
        private boolean acknowledged;
        private final String evidence;
        private final String notification;

        private EventItem(String id, String type, String severity, String time, String camera, String zone,
                          boolean acknowledged, String evidence, String notification) {
            this.id = id;
            this.type = type;
            this.severity = severity;
            this.time = time;
            this.camera = camera;
            this.zone = zone;
            this.acknowledged = acknowledged;
            this.evidence = evidence;
            this.notification = notification;
        }
    }

    private record CameraItem(String name, String rtsp, String onvif, String manufacturer, String model,
                              String host, String location, String building, String floor, String zone,
                              String priority, boolean enabled, String credentialReference, String health,
                              String created, String updated, String registrationState) {
    }

    private record ZoneItem(String name, String building, String floor, String cameraCount,
                            String restriction, String faceApproval, String policy) {
    }
}
