package com.bermudasquare;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.chart.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import javafx.animation.FadeTransition;
import java.net.URL;
import java.util.prefs.Preferences;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/** Bermuda Square v16: cinematic JavaFX retail suite with compatible local pipe-delimited storage. */
public class BermudaSquareApp extends Application {

    private Stage stage;
    private String username = "";
    private String role = "";
    private final Preferences preferences = Preferences.userNodeForPackage(BermudaSquareApp.class);
    private ThemeManager.Theme selectedTheme = loadTheme();

    @Override public void start(Stage primaryStage) throws Exception {
        stage = primaryStage;
        DataManager.init();
        stage.setTitle("Bermuda Square | v16");
        showLogin();
        stage.setMinWidth(960); stage.setMinHeight(640); stage.show();
    }

    private Scene scene(Node root, double w, double h) {
        Scene s = new Scene(ParentShim.wrap(root), w, h);
        root.getStyleClass().add("app-root");
        try {
            URL css = getClass().getResource("/assets/bermuda.css");
            if (css != null) s.getStylesheets().add(css.toExternalForm());
        } catch (Exception ex) { System.err.println("Stylesheet unavailable: " + ex.getMessage()); }
        ThemeManager.apply(s, selectedTheme);
        return s;
    }

    private ThemeManager.Theme loadTheme() {
        try { return ThemeManager.Theme.valueOf(preferences.get("theme", "CRIMSON_CYAN")); }
        catch (Exception ignored) { return ThemeManager.Theme.CRIMSON_CYAN; }
    }

    private StackPane wallpaperRoot(String resourceName) {
        StackPane root = new StackPane();
        root.getStyleClass().add("wallpaper-shell");
        URL url = getClass().getResource("/assets/" + resourceName);
        if (url != null) {
            try {
                Image image = new Image(url.toExternalForm(), true);
                ImageView view = new ImageView(image);
                view.setPreserveRatio(false);
                view.setSmooth(true);
                view.fitWidthProperty().bind(root.widthProperty());
                view.fitHeightProperty().bind(root.heightProperty());
                root.getChildren().add(view);
            } catch (Exception ex) { System.err.println("Could not load wallpaper " + resourceName + ": " + ex.getMessage()); }
        }
        Region overlay = new Region();
        overlay.getStyleClass().add("wallpaper-overlay");
        overlay.setMouseTransparent(true);
        root.getChildren().add(overlay);
        return root;
    }

    private void styleDialog(Dialog<?> dialog, String wallpaperName) {
        dialog.initOwner(stage);
        DialogPane pane = dialog.getDialogPane();
        URL css = getClass().getResource("/assets/bermuda.css");
        if (css != null && !pane.getStylesheets().contains(css.toExternalForm())) pane.getStylesheets().add(css.toExternalForm());
        pane.getStyleClass().addAll("glass-dialog", "app-root", selectedTheme.styleClass());
        URL wallpaper = getClass().getResource("/assets/" + wallpaperName);
        if (wallpaper != null) {
            pane.setStyle("-fx-background-image: url('" + wallpaper.toExternalForm() + "'); -fx-background-size: cover; -fx-background-color: rgba(8,10,18,0.94);");
        }
    }

    private void applyTheme(ThemeManager.Theme theme) {
        selectedTheme = theme;
        preferences.put("theme", theme.name());
        if (stage.getScene() != null) ThemeManager.apply(stage.getScene(), theme);
    }

    // Root wrapper is simply a no-op utility to keep scene creation consistent.
    private static final class ParentShim { static javafx.scene.Parent wrap(Node n) { if (n instanceof javafx.scene.Parent p) return p; StackPane pane = new StackPane(n); return pane; } }

    private void showLogin() {
        VBox card = new VBox(15); card.setAlignment(Pos.CENTER_LEFT); card.setPadding(new Insets(34)); card.setMaxWidth(440);
        card.getStyleClass().addAll("glass-card", "login-card");
        Node mark = logoView(86);
        Label title = new Label("BERMUDA SQUARE"); title.getStyleClass().add("title");
        Label subtitle = new Label("RETAIL OPERATIONS SYSTEM  /  VERSION 16"); subtitle.getStyleClass().add("subtitle");
        TextField user = new TextField(); user.setPromptText("Username");
        PasswordField pass = new PasswordField(); pass.setPromptText("Password");
        ComboBox<String> who = new ComboBox<>(FXCollections.observableArrayList("ADMIN", "WORKER")); who.setValue("ADMIN"); who.setMaxWidth(Double.MAX_VALUE);
        Label error = new Label(); error.getStyleClass().add("error-text"); error.setWrapText(true);
        Button login = new Button("ENTER SYSTEM  ↗"); login.getStyleClass().addAll("primary-button", "neon-button"); login.setMaxWidth(Double.MAX_VALUE);
        login.setOnAction(e -> attemptLogin(user.getText().trim(), pass.getText(), who.getValue(), error));
        pass.setOnAction(e -> login.fire());
        card.getChildren().addAll(mark, title, subtitle, new Separator(), fieldLabel("ACCESS ID"), user, fieldLabel("PASSWORD"), pass, fieldLabel("WORKSPACE"), who, error, login,
                new Label("LOCAL FILE STORAGE  •  ADMIN APPROVAL FLOW"));
        StackPane root = wallpaperRoot("login-wallpaper.jpg"); root.setPadding(new Insets(28)); root.getChildren().add(card);
        StackPane.setAlignment(card, Pos.CENTER);
        stage.setScene(scene(root, 1100, 720));
        ThemeManager.fadeIn(card);
        ThemeManager.pulseGlow(card);
    }
    private Node logoView(double size) {
        URL logoUrl = getClass().getResource("/assets/bermuda-logo.png");
        if (logoUrl != null) {
            try {
                Image image = new Image(logoUrl.toExternalForm(), false);
                if (!image.isError()) {
                    ImageView view = new ImageView(image);
                    view.setFitWidth(size);
                    view.setFitHeight(size);
                    view.setPreserveRatio(true);
                    view.setSmooth(true);
                    view.setAccessibleText("Bermuda Square logo");
                    view.setStyle("-fx-effect: dropshadow(gaussian, rgba(56, 189, 248, 0.38), 16, 0.25, 0, 0);");
                    return view;
                }
                System.err.println("Bermuda Square logo could not be decoded: " + image.getException());
            } catch (Exception ex) {
                System.err.println("Could not load Bermuda Square logo: " + ex.getMessage());
            }
        } else {
            System.err.println("Bermuda Square logo missing: /assets/bermuda-logo.png");
        }
        Label fallback = new Label("B / S");
        fallback.getStyleClass().add("brand-mark");
        return fallback;
    }

    private Label fieldLabel(String s) { Label l = new Label(s); l.setTextFill(Color.web("#8e9ab5")); l.setFont(Font.font("Segoe UI", 10)); return l; }
    private void attemptLogin(String u, String p, String r, Label error) {
        try {
            if (u.isBlank() || p.isBlank()) { error.setText("Enter both username and password."); return; }
            if (!DataManager.authenticate(u, p, r)) { error.setText("Access denied. Check credentials and workspace."); return; }
            username = u; role = r; showDashboard();
        } catch (Exception ex) { error.setText("Could not read local data: " + ex.getMessage()); }
    }

    private void showDashboard() {
        StackPane shell = wallpaperRoot(role.equals("ADMIN") ? "admin-wallpaper.jpg" : "worker-wallpaper.jpg");
        BorderPane root = new BorderPane(); root.setPadding(new Insets(18)); root.getStyleClass().add("dashboard-shell");
        shell.getChildren().add(root);
        HBox top = new HBox(16); top.setAlignment(Pos.CENTER_LEFT); top.setPadding(new Insets(0, 0, 15, 0)); top.getStyleClass().add("top-bar");
        HBox brand = new HBox(12); brand.setAlignment(Pos.CENTER_LEFT);
        VBox brandText = new VBox(3); Label title = new Label("BERMUDA SQUARE"); title.getStyleClass().add("title"); title.setStyle("-fx-font-size: 22px;");
        Label sub = new Label(role + " CONSOLE  /  " + safeEmployeeName(username).toUpperCase(Locale.ROOT)); sub.getStyleClass().add("subtitle");
        brandText.getChildren().addAll(title, sub); brand.getChildren().addAll(logoView(46), brandText);
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Button refresh = new Button("↻ Refresh"); refresh.setOnAction(e -> showDashboard());
        Button logout = new Button("Sign out"); logout.setOnAction(e -> { username = ""; role = ""; showLogin(); });
        top.getChildren().addAll(brand, spacer, refresh, logout); root.setTop(top);
        TabPane tabs = new TabPane(); tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        if (role.equals("ADMIN")) {
            tabs.getTabs().addAll(tab("Overview", overview()), tab("Inventory", inventoryAdmin()), tab("Employees", employees()), tab("Requests", requests()), tab("Purchases", purchases()), tab("Salaries", salaries()), tab("Bills & Income", bills()), tab("Settings", settings()));
        } else {
            tabs.getTabs().addAll(tab("Overview", overview()), tab("Billing", billing()), tab("Stock Requests", workerRequests()), tab("Inventory View", inventoryView()), tab("Settings", settings()));
        }
        root.setCenter(tabs); stage.setScene(scene(shell, 1240, 800));
        ThemeManager.fadeIn(root);
    }

    private Node settings() {
        VBox box = page("Interface settings", "Personalise the Bermuda Square console. Your theme choice is saved on this computer.");
        VBox card = new VBox(14); card.setPadding(new Insets(22)); card.getStyleClass().add("glass-card"); card.setMaxWidth(720);
        Label heading = new Label("VISUAL PROFILE"); heading.getStyleClass().add("section-title");
        Label detail = new Label("Choose a neon palette. The setting applies immediately and is remembered next time."); detail.setWrapText(true); detail.getStyleClass().add("subtitle");
        ComboBox<ThemeManager.Theme> theme = new ComboBox<>(FXCollections.observableArrayList(ThemeManager.Theme.values())); theme.setMaxWidth(Double.MAX_VALUE); theme.setValue(selectedTheme);
        theme.setOnAction(e -> { if (theme.getValue() != null) applyTheme(theme.getValue()); });
        Label motion = new Label("Animated glass surfaces and neon edge effects are enabled. Wallpaper images are optional and can be added to src/main/resources/assets."); motion.setWrapText(true); motion.getStyleClass().add("settings-note");
        card.getChildren().addAll(heading, detail, fieldLabel("COLOUR THEME"), theme, motion);
        box.getChildren().add(card); return box;
    }
    private Tab tab(String name, Node content) { Tab t = new Tab(name); t.setContent(content); return t; }
    private VBox page(String heading, String description) {
        VBox box = new VBox(12); box.setPadding(new Insets(16)); Label h = new Label(heading); h.getStyleClass().add("section-title"); Label d = new Label(description); d.getStyleClass().add("subtitle"); box.getChildren().addAll(h, d, new Separator()); return box;
    }
    private String safeEmployeeName(String u) { try { return DataManager.employeeName(u); } catch (Exception e) { return u; } }
    private Node overview() {
        VBox box = page("Command centre", "A live snapshot of the local store records.");
        HBox metrics = new HBox(12); metrics.getChildren().add(metric("PRODUCTS", countProducts(), "catalogue entries", "#38bdf8"));
        metrics.getChildren().add(metric("PENDING REQUESTS", countPending(), "awaiting admin review", "#fb4568"));
        metrics.getChildren().add(metric("ACTIVE EMPLOYEES", countActive(), "staff records", "#a78bfa"));
        metrics.getChildren().add(metric("BILL RECORDS", countBills(), "line and total entries", "#34d399"));
        for (Node n : metrics.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        Label note = new Label("Storage remains local in ./data. Worker stock changes are requests first; inventory changes only after admin approval."); note.setWrapText(true); note.setStyle("-fx-text-fill: #aab5ce; -fx-padding: 14; -fx-border-color: #263047; -fx-border-radius: 6; -fx-background-color: #101420; -fx-background-radius: 6;");
        box.getChildren().addAll(metrics, note); VBox.setVgrow(note, Priority.ALWAYS); return box;
    }
    private Node metric(String name, String value, String desc, String accent) {
        VBox b = new VBox(8); b.setPadding(new Insets(17)); b.setMinWidth(150); b.setStyle("-fx-background-color: #111522; -fx-border-color: " + accent + "; -fx-border-radius: 7; -fx-background-radius: 7;");
        Label n = new Label(name); n.setStyle("-fx-text-fill: #9ca8c2; -fx-font-size: 10px; -fx-font-weight: bold;"); Label v = new Label(value); v.setStyle("-fx-text-fill: " + accent + "; -fx-font-size: 27px; -fx-font-weight: 900;"); Label d = new Label(desc); d.getStyleClass().add("subtitle"); b.getChildren().addAll(n, v, d); return b;
    }
    private String countProducts() { try { return Integer.toString(DataManager.products().size()); } catch (Exception e) { return "!"; } }
    private String countPending() { try { return Long.toString(DataManager.read(DataManager.REQUESTS).stream().filter(s -> { String[] f=DataManager.fields(s); return f.length>=9 && f[8].equalsIgnoreCase("PENDING"); }).count()); } catch(Exception e){return "!";} }
    private String countActive() { try { return Long.toString(DataManager.employees().stream().filter(e -> e[5].equalsIgnoreCase("ACTIVE")).count()); } catch(Exception e){return "!";} }
    private String countBills() { try { return Long.toString(DataManager.read(DataManager.BILLS).stream().filter(s -> s.startsWith("BILLTOTAL|")).count()); } catch(Exception e){return "!";} }

    private Node inventoryView() {
        VBox box = page("Inventory", "Search the product catalogue and review available quantities.");
        TableView<List<String>> table = table(List.of("Product ID", "Product", "Category", "Quantity", "Cost", "Selling Price", "Low Stock At"), stockRows());
        TextField search = productSearchField();
        search.textProperty().addListener((o, old, value) -> filterTable(table, stockRows(), value));
        Button reload = new Button("Refresh table"); reload.setOnAction(e -> filterTable(table, stockRows(), search.getText()));
        HBox tools = new HBox(10, search, reload); HBox.setHgrow(search, Priority.ALWAYS);
        box.getChildren().addAll(tools, table); VBox.setVgrow(table, Priority.ALWAYS); return box;
    }
    private Node inventoryAdmin() {
        VBox box = page("Inventory control", "Search products, adjust stock, or record a supplier purchase.");
        TableView<List<String>> table = table(List.of("Product ID", "Product", "Category", "Quantity", "Cost", "Selling Price", "Low Stock At"), stockRows());
        TextField search = productSearchField(); search.textProperty().addListener((o, old, value) -> filterTable(table, stockRows(), value));
        HBox searchRow = new HBox(search); HBox.setHgrow(search, Priority.ALWAYS);
        HBox actions = new HBox(8); Button addProduct = new Button("Add product"); addProduct.getStyleClass().add("primary-button"); addProduct.setOnAction(e -> addProduct(table));
        Button adjust = new Button("Adjust quantity"); adjust.setOnAction(e -> adjustStock(table)); Button purchase = new Button("Record purchase"); purchase.setOnAction(e -> recordPurchase(table)); Button reload = new Button("Refresh"); reload.setOnAction(e -> filterTable(table, stockRows(), search.getText()));
        actions.getChildren().addAll(addProduct, adjust, purchase, reload); box.getChildren().addAll(searchRow, actions, table); VBox.setVgrow(table, Priority.ALWAYS); return box;
    }
    private TextField productSearchField() { TextField search = new TextField(); search.setPromptText("⌕  Search by product, ID, or category..."); search.getStyleClass().add("search-field"); return search; }
    private void filterTable(TableView<List<String>> table, List<List<String>> source, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) { table.setItems(rows(source)); return; }
        List<List<String>> filtered = new ArrayList<>();
        for (List<String> row : source) if (String.join(" ", row).toLowerCase(Locale.ROOT).contains(q)) filtered.add(row);
        table.setItems(rows(filtered));
    }
    private List<List<String>> stockRows() {
        try { List<List<String>> out = new ArrayList<>(); for (String[] p : DataManager.products()) out.add(Arrays.asList(p[0],p[1],p[2],p[3],p[4],p[5],p[6])); return out; }
        catch (Exception e) { alert("Data error", e.getMessage()); return new ArrayList<>(); }
    }
    private void addProduct(TableView<List<String>> table) {
        List<TextField> f = fields("Product ID (e.g. P005)", "Product name", "Category", "Opening quantity", "Purchase price", "Selling price", "Low-stock threshold");
        if (!formDialog("Add product", List.of("Product ID", "Name", "Category", "Quantity", "Purchase price", "Selling price", "Low-stock threshold"), f)) return;
        try {
            String id = required(f.get(0)), name = required(f.get(1)), category = required(f.get(2));
            if (DataManager.product(id) != null) throw new IllegalArgumentException("Product ID already exists.");
            int q = Integer.parseInt(required(f.get(3))), low = Integer.parseInt(required(f.get(6))); double cost = Double.parseDouble(required(f.get(4))), price = Double.parseDouble(required(f.get(5)));
            if (q < 0 || low < 0 || cost < 0 || price < 0) throw new IllegalArgumentException("Values cannot be negative.");
            DataManager.append(DataManager.STOCK, String.join("|", DataManager.clean(id), DataManager.clean(name), DataManager.clean(category), Integer.toString(q), Double.toString(cost), Double.toString(price), Integer.toString(low)));
            if (q > 0) DataManager.append(DataManager.PURCHASES, String.join("|", "MANUAL_ADD", DataManager.now(), DataManager.clean(id), Integer.toString(q), "Initial stock"));
            table.setItems(rows(stockRows())); info("Product added.");
        } catch (Exception ex) { alert("Could not add product", ex.getMessage()); }
    }
    private void adjustStock(TableView<List<String>> table) {
        TextInputDialog idD = new TextInputDialog(); idD.setTitle("Stock adjustment"); idD.setHeaderText("Enter product name or ID"); styleDialog(idD, "inventory-wallpaper.jpg"); Optional<String> id = idD.showAndWait(); if (id.isEmpty()) return;
        TextInputDialog qD = new TextInputDialog(); qD.setTitle("Stock adjustment"); qD.setHeaderText("Enter quantity change. Use a negative number to remove stock."); styleDialog(qD, "inventory-wallpaper.jpg"); Optional<String> q = qD.showAndWait(); if (q.isEmpty()) return;
        try { String[] product = findProduct(id.get().trim()); if (product == null) throw new IllegalArgumentException("Product not found."); String productId = product[0]; int delta = Integer.parseInt(q.get().trim()); DataManager.changeStock(productId, delta); DataManager.append(DataManager.PURCHASES, String.join("|", delta >= 0 ? "MANUAL_ADD" : "MANUAL_REMOVE", DataManager.now(), DataManager.clean(productId), Integer.toString(Math.abs(delta)), "Manual adjustment")); table.setItems(rows(stockRows())); info("Inventory updated."); }
        catch (Exception ex) { alert("Stock adjustment failed", ex.getMessage()); }
    }
    private void recordPurchase(TableView<List<String>> table) {
        List<TextField> f = fields("Product name or ID", "Quantity purchased", "Cost per unit", "Supplier name");
        if (!formDialog("Record supplier purchase", List.of("Product name or ID", "Quantity", "Unit cost", "Supplier"), f)) return;
        try { String query=required(f.get(0)); int qty=Integer.parseInt(required(f.get(1))); double cost=Double.parseDouble(required(f.get(2))); String supplier=required(f.get(3));
            String[] p=findProduct(query); if(p==null) throw new IllegalArgumentException("Product not found."); String id=p[0]; if(qty<=0||cost<0) throw new IllegalArgumentException("Quantity must be positive and cost non-negative.");
            DataManager.changeStock(id,qty); DataManager.append(DataManager.PURCHASES, String.join("|","PURCHASE",DataManager.now(),DataManager.clean(id),Integer.toString(qty),Double.toString(cost),Double.toString(qty*cost),DataManager.clean(supplier)));
            table.setItems(rows(stockRows())); info("Purchase recorded and stock updated.");
        } catch(Exception ex){alert("Purchase failed",ex.getMessage());}
    }

    private Node employees() {
        VBox box = page("People & access", "Manage staff records and login access. Deactivated staff cannot sign in.");
        TableView<List<String>> table = table(List.of("Employee ID", "Name", "Username", "Role", "Salary", "Status"), employeeRows());
        HBox actions = new HBox(8); Button add = new Button("Add employee"); add.getStyleClass().add("primary-button"); add.setOnAction(e -> addEmployee(table));
        Button remove = new Button("Deactivate selected"); remove.setOnAction(e -> { List<String> r=table.getSelectionModel().getSelectedItem(); if(r==null){alert("Select employee","Choose an employee row first.");return;} if(confirm("Deactivate " + r.get(1) + "?", "This prevents the account from signing in.")) try {DataManager.deactivateEmployee(r.get(0)); table.setItems(rows(employeeRows())); info("Employee deactivated.");}catch(Exception ex){alert("Failed",ex.getMessage());} });
        Button reload = new Button("Refresh"); reload.setOnAction(e -> table.setItems(rows(employeeRows()))); actions.getChildren().addAll(add,remove,reload); box.getChildren().addAll(actions,table); VBox.setVgrow(table,Priority.ALWAYS); return box;
    }
    private List<List<String>> employeeRows() { try { List<List<String>> out=new ArrayList<>(); for(String[] e:DataManager.employees()) out.add(Arrays.asList(Arrays.copyOf(e,6))); return out;}catch(Exception ex){alert("Employee data error",ex.getMessage());return new ArrayList<>();} }
    private void addEmployee(TableView<List<String>> table) {
        List<TextField> f=fields("Full name","Username","Temporary password","Salary"); ChoiceDialog<String> roleD=new ChoiceDialog<>("WORKER","WORKER","ADMIN"); roleD.setTitle("Employee role"); roleD.setHeaderText("Choose account role"); styleDialog(roleD, "dialog-wallpaper.jpg"); Optional<String> r=roleD.showAndWait(); if(r.isEmpty())return;
        if(!formDialog("Add employee",List.of("Full name","Username","Password","Monthly salary"),f))return;
        try{double salary=Double.parseDouble(required(f.get(3)));if(salary<0)throw new IllegalArgumentException("Salary cannot be negative.");DataManager.addEmployee(required(f.get(0)),required(f.get(1)),required(f.get(2)),r.get(),salary);table.setItems(rows(employeeRows()));info("Employee and account created.");}
        catch(Exception ex){alert("Could not add employee",ex.getMessage());}
    }

    private Node workerRequests() {
        VBox box=page("Stock request queue","Requests are saved as PENDING. Inventory is changed only after an administrator approves them.");
        TableView<List<String>> table=table(List.of("Request ID","Type","Date/time","Employee","Username","Product ID","Quantity","Reason","Status"), requestRows(false));
        HBox actions=new HBox(8); Button add=new Button("New stock request");add.getStyleClass().add("primary-button");add.setOnAction(e->newRequest(table));Button reload=new Button("Refresh");reload.setOnAction(e->table.setItems(rows(requestRows(false))));actions.getChildren().addAll(add,reload);box.getChildren().addAll(actions,table);VBox.setVgrow(table,Priority.ALWAYS);return box;
    }
    private void newRequest(TableView<List<String>> table) {
        ChoiceDialog<String> typeD=new ChoiceDialog<>("ADD","ADD","REMOVE","PURCHASE");typeD.setTitle("Request type");typeD.setHeaderText("Choose the requested action");styleDialog(typeD, "inventory-wallpaper.jpg");Optional<String> type=typeD.showAndWait();if(type.isEmpty())return;
        List<TextField> f=fields("Product name or ID","Quantity","Reason","Supplier (purchase only)","Cost per unit (purchase only)");if(!formDialog("Submit stock request",List.of("Product name or ID","Quantity","Reason","Supplier (optional)","Cost per unit (optional)"),f))return;
        try{String query=required(f.get(0));int qty=Integer.parseInt(required(f.get(1)));String reason=required(f.get(2));String[] product=findProduct(query);if(product==null)throw new IllegalArgumentException("Product not found.");String id=product[0];if(qty<=0)throw new IllegalArgumentException("Quantity must be positive.");if(type.get().equals("REMOVE")&&Integer.parseInt(product[3])<qty)throw new IllegalArgumentException("Current stock is lower than the requested removal.");
            String rid=DataManager.nextId(DataManager.REQUESTS,"REQ");String line=String.join("|",rid,type.get(),DataManager.now(),employeeIdForUser(username),DataManager.clean(username),DataManager.clean(id),Integer.toString(qty),DataManager.clean(reason),"PENDING");
            if(type.get().equals("PURCHASE")){double cost=f.get(4).getText().isBlank()?0:Double.parseDouble(f.get(4).getText().trim());line += "|"+Double.toString(cost)+"|"+DataManager.clean(f.get(3).getText());}
            DataManager.append(DataManager.REQUESTS,line);table.setItems(rows(requestRows(false)));info("Request submitted for admin approval.");
        }catch(Exception ex){alert("Request not submitted",ex.getMessage());}
    }
    private Node requests() {
        VBox box=page("Approval desk","Review worker requests. Approving a request applies the stock change and records the decision.");
        TableView<List<String>> table=table(List.of("Request ID","Type","Date/time","Employee","Username","Product ID","Quantity","Reason","Status"),requestRows(true));
        HBox actions=new HBox(8);Button approve=new Button("Approve selected");approve.getStyleClass().add("primary-button");approve.setOnAction(e->resolveRequest(table,true));Button reject=new Button("Reject selected");reject.setOnAction(e->resolveRequest(table,false));Button reload=new Button("Refresh");reload.setOnAction(e->table.setItems(rows(requestRows(true))));actions.getChildren().addAll(approve,reject,reload);box.getChildren().addAll(actions,table);VBox.setVgrow(table,Priority.ALWAYS);return box;
    }
    private List<List<String>> requestRows(boolean all) {
        try{List<List<String>> out=new ArrayList<>();for(String line:DataManager.read(DataManager.REQUESTS)){String[] f=DataManager.fields(line);if(f.length>=9&&(all||f[4].equalsIgnoreCase(username)))out.add(Arrays.asList(Arrays.copyOf(f,9)));}return out;}catch(Exception ex){alert("Request data error",ex.getMessage());return new ArrayList<>();}
    }
    private void resolveRequest(TableView<List<String>> table,boolean approve) {
        List<String> selected=table.getSelectionModel().getSelectedItem();if(selected==null){alert("Select a request","Choose a request row first.");return;}String id=selected.get(0);
        try{List<String> lines=DataManager.read(DataManager.REQUESTS);int index=-1;String[] f=null;for(int i=0;i<lines.size();i++){String[] a=DataManager.fields(lines.get(i));if(a.length>=9&&a[0].equals(id)){index=i;f=a;break;}}
            if(index<0||!f[8].equalsIgnoreCase("PENDING"))throw new IllegalArgumentException("This request is no longer pending.");
            if(approve){String type=f[1],product=f[5];int qty=Integer.parseInt(f[6]);if(type.equals("ADD"))DataManager.changeStock(product,qty);else if(type.equals("REMOVE")){DataManager.changeStock(product,-qty);}else if(type.equals("PURCHASE")){DataManager.changeStock(product,qty);double cost=f.length>9&&!f[9].isBlank()?Double.parseDouble(f[9]):Double.parseDouble(DataManager.product(product)[4]);String supplier=f.length>10?f[10]:"Worker request";DataManager.append(DataManager.PURCHASES,String.join("|","PURCHASE",DataManager.now(),product,Integer.toString(qty),Double.toString(cost),Double.toString(cost*qty),DataManager.clean(supplier)));}else throw new IllegalArgumentException("Unknown request type.");f[8]="APPROVED";}else f[8]="REJECTED";
            lines.set(index,String.join("|",f));DataManager.overwrite(DataManager.REQUESTS,lines);table.setItems(rows(requestRows(true)));info(approve?"Request approved.":"Request rejected.");
        }catch(Exception ex){alert("Could not resolve request",ex.getMessage());}
    }

    private String employeeIdForUser(String user) {
        try { for (String[] e : DataManager.employees()) if (e[2].equalsIgnoreCase(user)) return e[0]; }
        catch (Exception ignored) {}
        return "";
    }
    private String nextBillId() throws IOException {
        int max = 0;
        for (String line : DataManager.read(DataManager.BILLS)) {
            String[] f = DataManager.fields(line);
            if (f.length > 1 && (f[0].equals("BILLITEM") || f[0].equals("BILLTOTAL")) && f[1].startsWith("BILL")) {
                try { max = Math.max(max, Integer.parseInt(f[1].substring(4))); } catch (NumberFormatException ignored) {}
            }
        }
        return "BILL" + String.format(Locale.ROOT, "%04d", max + 1);
    }

    private Node billing() {
        VBox box = page("Point of sale", "Search by product name or ID. Stock is reduced only when the sale is committed.");
        GridPane form = new GridPane(); form.setHgap(10); form.setVgap(10); form.setPadding(new Insets(8));
        TextField product = productSearchField(); product.setPromptText("Search product name or ID"); TextField qty = new TextField(); qty.setPromptText("Quantity");
        Label productInfo = new Label("Search a product, then check its price and stock."); productInfo.setWrapText(true); productInfo.getStyleClass().add("subtitle");
        Button lookup = new Button("Check item"); lookup.getStyleClass().add("primary-button");
        lookup.setOnAction(e -> { try { String[] p = findProduct(product.getText().trim()); productInfo.setText(p == null ? "Product not found. Search using its name or ID." : p[1] + "  •  ID: " + p[0] + "  •  available: " + p[3] + "  •  selling price: ₹" + p[5]); } catch (Exception ex) { alert("Lookup failed", ex.getMessage()); } });
        form.add(fieldLabel("PRODUCT SEARCH"), 0, 0); form.add(product, 1, 0); form.add(lookup, 2, 0); form.add(fieldLabel("QUANTITY"), 0, 1); form.add(qty, 1, 1); form.add(productInfo, 1, 2, 2, 1);
        Button commit = new Button("Commit sale"); commit.getStyleClass().addAll("primary-button", "neon-button"); Label result = new Label(); result.setWrapText(true); result.getStyleClass().add("success-text");
        commit.setOnAction(e -> { try {
            String[] p = findProduct(required(product)); int q = Integer.parseInt(required(qty));
            if (p == null) throw new IllegalArgumentException("Product not found. Enter a product name or ID and check the item first.");
            String id = p[0]; if (q <= 0) throw new IllegalArgumentException("Quantity must be positive."); if (Integer.parseInt(p[3]) < q) throw new IllegalArgumentException("Insufficient stock.");
            double price = Double.parseDouble(p[5]), total = price * q; String billId = nextBillId(); String dt = DataManager.now(), emp = employeeIdForUser(username);
            DataManager.changeStock(id, -q);
            DataManager.append(DataManager.BILLS, String.join("|", "BILLITEM", billId, dt, emp, id, Integer.toString(q), Double.toString(price), Double.toString(total), username));
            DataManager.append(DataManager.BILLS, String.join("|", "BILLTOTAL", billId, dt, emp, Double.toString(total), username));
            result.setText("SALE COMPLETE  •  " + billId + "  •  " + p[1] + " × " + q + "  •  TOTAL ₹" + String.format(Locale.ROOT, "%.2f", total));
            product.clear(); qty.clear(); productInfo.setText("Sale saved and inventory updated.");
        } catch (Exception ex) { alert("Sale not completed", ex.getMessage()); } });
        VBox sale = new VBox(15); sale.setPadding(new Insets(18)); sale.setMaxWidth(900); sale.getStyleClass().add("glass-card");
        Label totalLabel = new Label("SALE TRANSACTION"); totalLabel.getStyleClass().add("section-title"); sale.getChildren().addAll(totalLabel, form, commit, result); box.getChildren().add(sale); return box;
    }
    private String[] findProduct(String query) throws IOException {
        if (query == null || query.isBlank()) return null;
        String[] exact = DataManager.product(query.trim()); if (exact != null) return exact;
        String q = query.trim().toLowerCase(Locale.ROOT);
        for (String[] p : DataManager.products()) if (p[1].toLowerCase(Locale.ROOT).contains(q) || p[2].toLowerCase(Locale.ROOT).contains(q)) return p;
        return null;
    }

    private Node purchases() {
        VBox box=page("Purchase ledger","Supplier purchases and manual stock adjustments from purchases.txt.");TableView<List<String>> table=table(List.of("Record type","Date/time","Product ID","Quantity","Unit cost / note","Total","Supplier / note"),purchaseRows());Button reload=new Button("Refresh");reload.setOnAction(e->table.setItems(rows(purchaseRows())));box.getChildren().addAll(reload,table);VBox.setVgrow(table,Priority.ALWAYS);return box;
    }
    private List<List<String>> purchaseRows(){try{List<List<String>> out=new ArrayList<>();for(String l:DataManager.read(DataManager.PURCHASES)){String[] f=DataManager.fields(l);List<String> row=new ArrayList<>(Arrays.asList(f));while(row.size()<7)row.add("");out.add(row.subList(0,7));}return out;}catch(Exception ex){alert("Purchase data error",ex.getMessage());return new ArrayList<>();}}
    private Node salaries() {
        VBox box=page("Salary allocation","Append salary payments using the existing salaries.txt structure.");TableView<List<String>> table=table(List.of("Date/time","Salary month","Employee ID","Amount"),salaryRows());HBox actions=new HBox(8);Button allocate=new Button("Record salary payment");allocate.getStyleClass().add("primary-button");allocate.setOnAction(e->allocateSalary(table));Button reload=new Button("Refresh");reload.setOnAction(e->table.setItems(rows(salaryRows())));actions.getChildren().addAll(allocate,reload);box.getChildren().addAll(actions,table);VBox.setVgrow(table,Priority.ALWAYS);return box;
    }
    private List<List<String>> salaryRows(){try{List<List<String>> out=new ArrayList<>();for(String l:DataManager.read(DataManager.SALARIES)){String[] f=DataManager.fields(l);if(f.length>=4)out.add(Arrays.asList(Arrays.copyOf(f,4)));}return out;}catch(Exception ex){alert("Salary data error",ex.getMessage());return new ArrayList<>();}}
    private void allocateSalary(TableView<List<String>> table){List<TextField> f=fields("Salary month (YYYY-MM)","Employee ID","Amount");if(!formDialog("Record salary payment",List.of("Salary month","Employee ID","Amount"),f))return;try{String month=required(f.get(0)),emp=required(f.get(1));if(!month.matches("\\d{4}-\\d{2}"))throw new IllegalArgumentException("Month must use YYYY-MM format.");double amount=Double.parseDouble(required(f.get(2)));if(amount<0)throw new IllegalArgumentException("Amount cannot be negative.");if(DataManager.employees().stream().noneMatch(e->e[0].equalsIgnoreCase(emp)))throw new IllegalArgumentException("Employee ID not found.");DataManager.append(DataManager.SALARIES,String.join("|",DataManager.now(),month,emp,Double.toString(amount)));table.setItems(rows(salaryRows()));info("Salary payment recorded.");}catch(Exception ex){alert("Salary not recorded",ex.getMessage());}}

    private Node bills() {
        VBox box = page("Bills & income", "Recorded sales revenue by date. Revenue is not the same as net profit.");
        List<List<String>> data = billRows(); double total = 0;
        for (List<String> r : data) try { total += Double.parseDouble(r.get(3)); } catch (Exception ignored) {}
        Label sum = new Label("RECORDED SALES TOTAL   ₹" + String.format(Locale.ROOT, "%.2f", total)); sum.getStyleClass().add("income-total");
        CategoryAxis xAxis = new CategoryAxis(); xAxis.setLabel("Date"); NumberAxis yAxis = new NumberAxis(); yAxis.setLabel("Sales (₹)");
        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis); chart.setTitle("Income trend"); chart.setAnimated(true); chart.setCreateSymbols(true); chart.setLegendVisible(false); chart.setPrefHeight(300); chart.getStyleClass().add("income-chart");
        XYChart.Series<String, Number> series = new XYChart.Series<>(); Map<String, Double> daily = new TreeMap<>();
        for (List<String> row : data) { String day = row.get(1).length() >= 10 ? row.get(1).substring(0, 10) : row.get(1); try { daily.merge(day, Double.parseDouble(row.get(3)), Double::sum); } catch (Exception ignored) {} }
        daily.forEach((day, amount) -> series.getData().add(new XYChart.Data<>(day, amount)));
        chart.getData().add(series);
        TableView<List<String>> table = table(List.of("Bill ID", "Date/time", "Employee ID", "Total", "Username"), data);
        Button reload = new Button("Refresh"); reload.setOnAction(e -> showDashboard());
        box.getChildren().addAll(sum, chart, reload, table); VBox.setVgrow(table, Priority.ALWAYS); return box;
    }
    private List<List<String>> billRows(){try{List<List<String>> out=new ArrayList<>();for(String l:DataManager.read(DataManager.BILLS)){String[] f=DataManager.fields(l);if(f.length>=6&&f[0].equals("BILLTOTAL"))out.add(Arrays.asList(f[1],f[2],f[3],f[4],f[5]));}return out;}catch(Exception ex){alert("Bill data error",ex.getMessage());return new ArrayList<>();}}

    private TableView<List<String>> table(List<String> headers,List<List<String>> data){TableView<List<String>> t=new TableView<>();t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);for(int i=0;i<headers.size();i++){final int index=i;TableColumn<List<String>,String> c=new TableColumn<>(headers.get(i));c.setCellValueFactory(v->new ReadOnlyStringWrapper(index<v.getValue().size()?v.getValue().get(index):""));c.setMinWidth(80);t.getColumns().add(c);}t.setItems(rows(data));t.setPlaceholder(new Label("No records to display."));return t;}
    private ObservableList<List<String>> rows(List<List<String>> data){return FXCollections.observableArrayList(data);}
    private List<TextField> fields(String... prompts){List<TextField> out=new ArrayList<>();for(String p:prompts){TextField f=new TextField();f.setPromptText(p);out.add(f);}return out;}
    private boolean formDialog(String title,List<String> labels,List<TextField> fields){Dialog<ButtonType>d=new Dialog<>();d.setTitle(title);d.setHeaderText("Enter the required details");ButtonType save=new ButtonType("Save",ButtonBar.ButtonData.OK_DONE);d.getDialogPane().getButtonTypes().addAll(save,ButtonType.CANCEL);GridPane g=new GridPane();g.setHgap(12);g.setVgap(10);g.setPadding(new Insets(14));for(int i=0;i<fields.size();i++){g.add(fieldLabel(labels.get(i).toUpperCase(Locale.ROOT)),0,i);g.add(fields.get(i),1,i);fields.get(i).setPrefWidth(300);}d.getDialogPane().setContent(g);styleDialog(d, "dialog-wallpaper.jpg");return d.showAndWait().filter(save::equals).isPresent();}
    private String required(TextField f){String s=f.getText()==null?"":f.getText().trim();if(s.isEmpty())throw new IllegalArgumentException("All required fields must be filled.");return s;}
    private boolean confirm(String title,String message){Alert a=new Alert(Alert.AlertType.CONFIRMATION,message,ButtonType.YES,ButtonType.NO);a.setTitle(title);a.setHeaderText(null);styleDialog(a, "dialog-wallpaper.jpg");return a.showAndWait().filter(b->b==ButtonType.YES).isPresent();}
    private void info(String message){Alert a=new Alert(Alert.AlertType.INFORMATION,message,ButtonType.OK);a.setTitle("Bermuda Square");a.setHeaderText(null);styleDialog(a, "dialog-wallpaper.jpg");a.showAndWait();}
    private void alert(String title,String message){Alert a=new Alert(Alert.AlertType.ERROR,message==null?"Unknown error":message,ButtonType.OK);a.setTitle(title);a.setHeaderText(null);styleDialog(a, "error-wallpaper.jpg");a.showAndWait();}
    @Override public void stop() {}
    public static void main(String[] args){launch(args);}
}
