package tracker;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.PasswordField;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import tracker.dao.DatabaseConnection;
import tracker.dao.UtilityDao;
import tracker.exception.DatabaseException;
import tracker.exception.InvalidReadingException;
import tracker.model.ElectricityReading;
import tracker.model.ElectricityUtility;
import tracker.model.MeterReading;
import tracker.model.User;
import tracker.model.Utility;
import tracker.model.UtilityBill;
import tracker.model.WaterReading;
import tracker.model.WaterUtility;
import tracker.service.ReportAndAnalysisTask;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Optional;

/**
 * Unit 3: Event Handling (Buttons, MenuItems, Table selection, ComboBox events)
 * Unit 5: JavaFX Desktop GUI (MenuBar, TabPane, TableView, Charts, Controls)
 *
 * Main JavaFX Application for Smart Electricity & Water Usage Tracker.
 */
public class MainApp extends Application {

    private final UtilityDao dao = new UtilityDao();
    private final ReportAndAnalysisTask analysisTask = new ReportAndAnalysisTask(dao);

    // Top bar controls
    private final ComboBox<User> userCombo = new ComboBox<>();
    private final Label dbStatusLabel = new Label("DB: Connecting...");

    // Tab 1: Meter Readings & Bill Calculator controls
    private final ObservableList<MeterReading> readingsList = FXCollections.observableArrayList();
    private final TableView<MeterReading> readingsTable = new TableView<>(readingsList);

    private final ComboBox<String> utilityTypeCombo = new ComboBox<>();
    private final DatePicker readingDatePicker = new DatePicker(LocalDate.now());
    private final TextField billingMonthField = new TextField();
    private final TextField prevReadingField = new TextField();
    private final TextField currReadingField = new TextField();
    private final Label extraFieldLabel = new Label("Connected Load (kW):");
    private final TextField extraField = new TextField("3.5");
    private final ComboBox<String> calcModeCombo = new ComboBox<>();
    private final TextField customRateField = new TextField("5.5");
    private final TextField remarksField = new TextField();
    private final Label liveEstimateLabel = new Label("Estimated Units: 0.0 | Estimated Bill: Rs. 0.00");

    private final ComboBox<String> filterTypeCombo = new ComboBox<>();
    private final TextField filterMonthField = new TextField();
    private MeterReading selectedReading = null;

    // Tab 2: Bills & Tariff Slabs controls
    private final ObservableList<UtilityBill> billsList = FXCollections.observableArrayList();
    private final TableView<UtilityBill> billsTable = new TableView<>(billsList);

    private final TextField elecSlab1Field = new TextField();
    private final TextField elecSlab2Field = new TextField();
    private final TextField elecSlab3Field = new TextField();
    private final TextField elecFixedField = new TextField();

    private final TextField waterSlab1Field = new TextField();
    private final TextField waterSlab2Field = new TextField();
    private final TextField waterSlab3Field = new TextField();
    private final TextField waterFixedField = new TextField();

    // Tab 3: Charts & Monthly Comparison controls
    private final Label summaryElecLabel = new Label("Electricity: 0.0 kWh | Rs. 0.00");
    private final Label summaryWaterLabel = new Label("Water: 0.0 kL | Rs. 0.00");
    private final Label summaryAlertLabel = new Label("Status: Normal");
    private BarChart<String, Number> monthlyBarChart;
    private PieChart costPieChart;

    // Tab 4: Multithreading & File I/O controls
    private final Label threadStatusLabel = new Label("Thread Status: Ready");
    private final Label syncStatsLabel = new Label("Shared Sync Stats -> Total Runs: 0");
    private final TextArea reportTextArea = new TextArea();

    private Stage mainStage;

    @Override
    public void start(Stage primaryStage) {
        this.mainStage = primaryStage;

        try {
            DatabaseConnection.initializeDatabase();
        } catch (DatabaseException e) {
            showError("Database Error", e.getMessage());
        }

        BorderPane root = new BorderPane();
        root.setTop(buildTopSection());
        root.setCenter(buildMainTabs());

        Scene scene = new Scene(root, 1180, 740);
        primaryStage.setTitle("Smart Electricity & Water Usage Tracker");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(980);
        primaryStage.setMinHeight(650);
        primaryStage.show();

        loadUsers();
        loadTariffFields();
        refreshAllData();
    }

    // =========================================================================
    // TOP MENU BAR & HOUSEHOLD TOOLBAR
    // =========================================================================

    private VBox buildTopSection() {
        MenuBar menuBar = new MenuBar();

        Menu fileMenu = new Menu("File");
        MenuItem exportTxtItem = new MenuItem("Export Monthly Report (.txt)");
        exportTxtItem.setOnAction(e -> handleExportReportTxt());
        MenuItem exportCsvItem = new MenuItem("Export Readings (.csv)");
        exportCsvItem.setOnAction(e -> handleExportCsv());
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> mainStage.close());
        fileMenu.getItems().addAll(exportTxtItem, exportCsvItem, new SeparatorMenuItem(), exitItem);

        Menu dbMenu = new Menu("Database");
        MenuItem dbConfigItem = new MenuItem("Configure MySQL / SQLite Connection");
        dbConfigItem.setOnAction(e -> showDatabaseSettingsDialog());
        MenuItem refreshItem = new MenuItem("Refresh All Data");
        refreshItem.setOnAction(e -> refreshAllData());
        dbMenu.getItems().addAll(dbConfigItem, refreshItem);

        Menu helpMenu = new Menu("Help");
        MenuItem vivaItem = new MenuItem("About & Unit 1-5 Viva Guide");
        vivaItem.setOnAction(e -> showVivaGuideDialog());
        helpMenu.getItems().add(vivaItem);

        menuBar.getMenus().addAll(fileMenu, dbMenu, helpMenu);

        // Simple classic toolbar
        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setStyle("-fx-background-color: #e8eef5; -fx-padding: 10; -fx-border-color: #b0c4de; -fx-border-width: 0 0 1 0;");

        Label appTitle = new Label("Smart Electricity & Water Usage Tracker");
        appTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label householdLabel = new Label("Household:");
        householdLabel.setStyle("-fx-font-weight: bold;");

        userCombo.setPrefWidth(220);
        userCombo.setOnAction(e -> refreshAllData());

        Button addHouseholdBtn = new Button("Add Household");
        addHouseholdBtn.setOnAction(e -> showAddHouseholdDialog());

        dbStatusLabel.setStyle("-fx-background-color: #ffffff; -fx-border-color: #99b4d1; -fx-padding: 4 8 4 8;");
        Button dbSettingsBtn = new Button("DB Settings");
        dbSettingsBtn.setOnAction(e -> showDatabaseSettingsDialog());

        toolbar.getChildren().addAll(appTitle, spacer, householdLabel, userCombo, addHouseholdBtn, dbStatusLabel, dbSettingsBtn);

        return new VBox(menuBar, toolbar);
    }

    private TabPane buildMainTabs() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tab1 = new Tab("1. Meter Readings & Calculator (CRUD)", buildReadingsTab());
        Tab tab2 = new Tab("2. Utility Bills & Tariff Rates", buildBillsAndTariffsTab());
        Tab tab3 = new Tab("3. Charts & Monthly Comparison", buildChartsTab());
        Tab tab4 = new Tab("4. Usage Analysis & File Reports", buildAnalysisAndReportsTab());

        tabPane.getTabs().addAll(tab1, tab2, tab3, tab4);
        return tabPane;
    }

    // =========================================================================
    // TAB 1: METER READINGS & BILL CALCULATOR (CRUD)
    // =========================================================================

    private HBox buildReadingsTab() {
        HBox container = new HBox(12);
        container.setPadding(new Insets(12));

        // Left: Input Form
        GridPane formGrid = new GridPane();
        formGrid.setHgap(8);
        formGrid.setVgap(8);
        formGrid.setPadding(new Insets(10));

        utilityTypeCombo.getItems().addAll("Electricity", "Water");
        utilityTypeCombo.setValue("Electricity");
        utilityTypeCombo.setMaxWidth(Double.MAX_VALUE);
        utilityTypeCombo.setOnAction(e -> onUtilityTypeChanged());

        readingDatePicker.setMaxWidth(Double.MAX_VALUE);
        billingMonthField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM")));
        billingMonthField.setPromptText("YYYY-MM");
        readingDatePicker.setOnAction(e -> {
            if (readingDatePicker.getValue() != null) {
                billingMonthField.setText(readingDatePicker.getValue().format(DateTimeFormatter.ofPattern("yyyy-MM")));
            }
        });

        prevReadingField.setPromptText("e.g. 2080");
        currReadingField.setPromptText("e.g. 2430");
        remarksField.setPromptText("Optional notes");

        calcModeCombo.getItems().addAll(
                "Standard Slab (Overriding)",
                "Custom Rate (Overloading 1)",
                "With 10% Subsidy (Overloading 2)"
        );
        calcModeCombo.setValue("Standard Slab (Overriding)");
        calcModeCombo.setMaxWidth(Double.MAX_VALUE);
        customRateField.setDisable(true);
        calcModeCombo.setOnAction(e -> {
            String mode = calcModeCombo.getValue();
            customRateField.setDisable("Standard Slab (Overriding)".equals(mode));
        });

        formGrid.add(new Label("Utility Type:"), 0, 0);
        formGrid.add(utilityTypeCombo, 1, 0);
        formGrid.add(new Label("Reading Date:"), 0, 1);
        formGrid.add(readingDatePicker, 1, 1);
        formGrid.add(new Label("Billing Month:"), 0, 2);
        formGrid.add(billingMonthField, 1, 2);
        formGrid.add(new Label("Previous Reading:"), 0, 3);
        formGrid.add(prevReadingField, 1, 3);
        formGrid.add(new Label("Current Reading:"), 0, 4);
        formGrid.add(currReadingField, 1, 4);
        formGrid.add(extraFieldLabel, 0, 5);
        formGrid.add(extraField, 1, 5);
        formGrid.add(new Label("Calculation Mode:"), 0, 6);
        formGrid.add(calcModeCombo, 1, 6);
        formGrid.add(new Label("Custom Rate (Rs):"), 0, 7);
        formGrid.add(customRateField, 1, 7);
        formGrid.add(new Label("Remarks:"), 0, 8);
        formGrid.add(remarksField, 1, 8);

        liveEstimateLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f; -fx-padding: 6; -fx-background-color: #f0f4f8; -fx-border-color: #c0cddb;");
        liveEstimateLabel.setMaxWidth(Double.MAX_VALUE);

        Button previewBtn = new Button("Calculate Preview");
        previewBtn.setMaxWidth(Double.MAX_VALUE);
        previewBtn.setOnAction(e -> handleCalculatePreview());

        Button addBtn = new Button("Add Reading & Generate Bill");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setStyle("-fx-font-weight: bold;");
        addBtn.setOnAction(e -> handleAddReading());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setOnAction(e -> handleUpdateReading());
        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setOnAction(e -> handleDeleteReading());
        Button clearBtn = new Button("Clear Form");
        clearBtn.setOnAction(e -> clearReadingForm());

        HBox rowButtons = new HBox(8, updateBtn, deleteBtn, clearBtn);

        VBox formContent = new VBox(10, formGrid, liveEstimateLabel, previewBtn, addBtn, rowButtons);
        TitledPane formPane = new TitledPane("Enter / Edit Meter Reading", formContent);
        formPane.setCollapsible(false);
        formPane.setPrefWidth(365);
        formPane.setMinWidth(350);

        // Right: Filter Bar + TableView
        HBox filterBar = new HBox(8);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterTypeCombo.getItems().addAll("All", "Electricity", "Water");
        filterTypeCombo.setValue("All");
        filterMonthField.setPromptText("Month (e.g. 2026-11)");
        filterMonthField.setPrefWidth(140);

        Button searchBtn = new Button("Search / Filter");
        searchBtn.setOnAction(e -> handleSearchReadings());
        Button showAllBtn = new Button("Show All");
        showAllBtn.setOnAction(e -> {
            filterTypeCombo.setValue("All");
            filterMonthField.clear();
            loadReadingsForCurrentUser();
        });

        filterBar.getChildren().addAll(new Label("Filter Type:"), filterTypeCombo,
                new Label("Month:"), filterMonthField, searchBtn, showAllBtn);

        setupReadingsTable();
        VBox.setVgrow(readingsTable, Priority.ALWAYS);

        VBox rightBox = new VBox(10, filterBar, readingsTable);
        HBox.setHgrow(rightBox, Priority.ALWAYS);

        container.getChildren().addAll(formPane, rightBox);
        return container;
    }

    @SuppressWarnings("unchecked")
    private void setupReadingsTable() {
        TableColumn<MeterReading, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("readingId"));
        idCol.setPrefWidth(45);

        TableColumn<MeterReading, String> typeCol = new TableColumn<>("Utility");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("utilityType"));
        typeCol.setPrefWidth(85);

        TableColumn<MeterReading, String> monthCol = new TableColumn<>("Month");
        monthCol.setCellValueFactory(new PropertyValueFactory<>("billingMonth"));
        monthCol.setPrefWidth(80);

        TableColumn<MeterReading, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("readingDate"));
        dateCol.setPrefWidth(95);

        TableColumn<MeterReading, Double> prevCol = new TableColumn<>("Prev");
        prevCol.setCellValueFactory(new PropertyValueFactory<>("previousReading"));
        prevCol.setPrefWidth(75);

        TableColumn<MeterReading, Double> currCol = new TableColumn<>("Current");
        currCol.setCellValueFactory(new PropertyValueFactory<>("currentReading"));
        currCol.setPrefWidth(75);

        TableColumn<MeterReading, Double> unitsCol = new TableColumn<>("Units Used");
        unitsCol.setCellValueFactory(new PropertyValueFactory<>("unitsConsumed"));
        unitsCol.setPrefWidth(85);

        TableColumn<MeterReading, String> extraCol = new TableColumn<>("Details (Polymorphic)");
        extraCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getExtraDetails()));
        extraCol.setPrefWidth(135);

        TableColumn<MeterReading, String> remarksCol = new TableColumn<>("Remarks");
        remarksCol.setCellValueFactory(new PropertyValueFactory<>("remarks"));
        remarksCol.setPrefWidth(170);

        readingsTable.getColumns().addAll(idCol, typeCol, monthCol, dateCol, prevCol, currCol, unitsCol, extraCol, remarksCol);

        readingsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                populateFormFromSelection(newVal);
            }
        });
    }

    private void onUtilityTypeChanged() {
        if ("Electricity".equals(utilityTypeCombo.getValue())) {
            extraFieldLabel.setText("Connected Load (kW):");
            if (selectedReading == null) {
                extraField.setText("3.5");
            }
        } else {
            extraFieldLabel.setText("Family Members:");
            if (selectedReading == null) {
                extraField.setText("4");
            }
        }
    }

    private void populateFormFromSelection(MeterReading r) {
        selectedReading = r;
        utilityTypeCombo.setValue(r.getUtilityType());
        onUtilityTypeChanged();
        readingDatePicker.setValue(r.getReadingDate());
        billingMonthField.setText(r.getBillingMonth());
        prevReadingField.setText(String.valueOf(r.getPreviousReading()));
        currReadingField.setText(String.valueOf(r.getCurrentReading()));
        remarksField.setText(r.getRemarks() != null ? r.getRemarks() : "");

        if (r instanceof ElectricityReading) {
            extraField.setText(String.valueOf(((ElectricityReading) r).getLoadKw()));
        } else if (r instanceof WaterReading) {
            extraField.setText(String.valueOf(((WaterReading) r).getFamilyMembers()));
        }
    }

    private void clearReadingForm() {
        selectedReading = null;
        readingsTable.getSelectionModel().clearSelection();
        prevReadingField.clear();
        currReadingField.clear();
        remarksField.clear();
        readingDatePicker.setValue(LocalDate.now());
        billingMonthField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM")));
        liveEstimateLabel.setText("Estimated Units: 0.0 | Estimated Bill: Rs. 0.00");
        onUtilityTypeChanged();
    }

    private MeterReading buildAndValidateReadingFromForm() throws InvalidReadingException {
        User currentUser = userCombo.getValue();
        if (currentUser == null) {
            throw new InvalidReadingException("Please select or add a household first.");
        }

        String type = utilityTypeCombo.getValue();
        LocalDate date = readingDatePicker.getValue();
        if (date == null) {
            throw new InvalidReadingException("Please select a valid reading date.");
        }

        String month = billingMonthField.getText().trim();
        if (!month.matches("\\d{4}-\\d{2}")) {
            throw new InvalidReadingException("Billing Month must be in YYYY-MM format (example: 2026-11).");
        }

        double prev;
        double curr;
        double extraVal;
        try {
            prev = Double.parseDouble(prevReadingField.getText().trim());
            curr = Double.parseDouble(currReadingField.getText().trim());
            extraVal = Double.parseDouble(extraField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new InvalidReadingException("Previous reading, current reading, and extra field must be valid numbers.");
        }

        if (prev < 0 || curr < 0 || extraVal < 0) {
            throw new InvalidReadingException("Meter readings and load/members cannot be negative.");
        }
        if (curr < prev) {
            throw new InvalidReadingException("Current reading (" + curr + ") cannot be less than previous reading (" + prev + ").");
        }

        double units = Math.round((curr - prev) * 100.0) / 100.0;
        String remarks = remarksField.getText().trim();
        int readingId = (selectedReading != null) ? selectedReading.getReadingId() : 0;

        if ("Electricity".equals(type)) {
            return new ElectricityReading(readingId, currentUser.getUserId(), month, date, prev, curr, units, extraVal, remarks);
        } else {
            return new WaterReading(readingId, currentUser.getUserId(), month, date, prev, curr, units, (int) extraVal, remarks);
        }
    }

    private double computeBillForForm(String utilityType, double units) throws InvalidReadingException, DatabaseException {
        Utility utility = "Electricity".equalsIgnoreCase(utilityType)
                ? dao.getElectricityUtility()
                : dao.getWaterUtility();

        String mode = calcModeCombo.getValue();
        if ("Standard Slab (Overriding)".equals(mode)) {
            // Calls overridden calculateBill(units)
            return utility.calculateBill(units);
        }

        double customRate;
        try {
            customRate = Double.parseDouble(customRateField.getText().trim());
            if (customRate < 0) {
                throw new InvalidReadingException("Custom rate cannot be negative.");
            }
        } catch (NumberFormatException ex) {
            throw new InvalidReadingException("Please enter a valid number for Custom Rate.");
        }

        if ("Custom Rate (Overloading 1)".equals(mode)) {
            // Calls overloaded calculateBill(units, customRate)
            return utility.calculateBill(units, customRate);
        } else {
            // Calls overloaded calculateBill(units, customRate, discountPercent)
            return utility.calculateBill(units, customRate, 10.0);
        }
    }

    private void handleCalculatePreview() {
        try {
            MeterReading r = buildAndValidateReadingFromForm();
            double amount = computeBillForForm(r.getUtilityType(), r.getUnitsConsumed());
            String unitName = "Electricity".equals(r.getUtilityType()) ? "kWh" : "kL";
            liveEstimateLabel.setText(String.format("Estimated Units: %.1f %s | Estimated Bill: Rs. %.2f",
                    r.getUnitsConsumed(), unitName, amount));
        } catch (InvalidReadingException | DatabaseException ex) {
            showError("Validation Error", ex.getMessage());
        }
    }

    private void handleAddReading() {
        try {
            MeterReading reading = buildAndValidateReadingFromForm();
            double billAmount = computeBillForForm(reading.getUtilityType(), reading.getUnitsConsumed());
            dao.addReadingWithBill(reading, billAmount);
            clearReadingForm();
            refreshAllData();
            showInfo("Success", "Meter reading saved and utility bill (Rs. " + String.format("%.2f", billAmount) + ") generated.");
        } catch (InvalidReadingException | DatabaseException ex) {
            showError("Cannot Add Reading", ex.getMessage());
        }
    }

    private void handleUpdateReading() {
        if (selectedReading == null) {
            showError("No Selection", "Please click a row in the table to update.");
            return;
        }
        try {
            MeterReading reading = buildAndValidateReadingFromForm();
            double billAmount = computeBillForForm(reading.getUtilityType(), reading.getUnitsConsumed());
            dao.updateReadingWithBill(reading, billAmount);
            clearReadingForm();
            refreshAllData();
            showInfo("Updated", "Reading #" + reading.getReadingId() + " and its linked bill have been updated.");
        } catch (InvalidReadingException | DatabaseException ex) {
            showError("Cannot Update Reading", ex.getMessage());
        }
    }

    private void handleDeleteReading() {
        if (selectedReading == null) {
            showError("No Selection", "Please click a row in the table to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete Reading #" + selectedReading.getReadingId() + " (" + selectedReading.getUtilityType()
                        + " - " + selectedReading.getBillingMonth() + ") and its bill?",
                ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            try {
                dao.delete(selectedReading.getReadingId());
                clearReadingForm();
                refreshAllData();
            } catch (DatabaseException ex) {
                showError("Delete Error", ex.getMessage());
            }
        }
    }

    private void handleSearchReadings() {
        User currentUser = userCombo.getValue();
        if (currentUser == null) {
            return;
        }
        try {
            ArrayList<MeterReading> results = dao.searchReadings(
                    currentUser.getUserId(),
                    filterTypeCombo.getValue(),
                    filterMonthField.getText()
            );
            readingsList.setAll(results);
        } catch (DatabaseException ex) {
            showError("Search Error", ex.getMessage());
        }
    }

    // =========================================================================
    // TAB 2: UTILITY BILLS & TARIFF RATES
    // =========================================================================

    @SuppressWarnings("unchecked")
    private VBox buildBillsAndTariffsTab() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(12));

        // Bills Table
        TableColumn<UtilityBill, Integer> billIdCol = new TableColumn<>("Bill ID");
        billIdCol.setCellValueFactory(new PropertyValueFactory<>("billId"));
        billIdCol.setPrefWidth(65);

        TableColumn<UtilityBill, Integer> readingIdCol = new TableColumn<>("Reading ID");
        readingIdCol.setCellValueFactory(new PropertyValueFactory<>("readingId"));
        readingIdCol.setPrefWidth(80);

        TableColumn<UtilityBill, String> typeCol = new TableColumn<>("Utility Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("utilityType"));
        typeCol.setPrefWidth(110);

        TableColumn<UtilityBill, String> monthCol = new TableColumn<>("Billing Month");
        monthCol.setCellValueFactory(new PropertyValueFactory<>("billingMonth"));
        monthCol.setPrefWidth(105);

        TableColumn<UtilityBill, Double> unitsCol = new TableColumn<>("Units Consumed");
        unitsCol.setCellValueFactory(new PropertyValueFactory<>("unitsConsumed"));
        unitsCol.setPrefWidth(120);

        TableColumn<UtilityBill, Double> amountCol = new TableColumn<>("Bill Amount (Rs.)");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("billAmount"));
        amountCol.setPrefWidth(130);

        TableColumn<UtilityBill, String> statusCol = new TableColumn<>("Payment Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        statusCol.setPrefWidth(120);

        TableColumn<UtilityBill, LocalDate> dateCol = new TableColumn<>("Generated Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("generatedDate"));
        dateCol.setPrefWidth(120);

        billsTable.getColumns().addAll(billIdCol, readingIdCol, typeCol, monthCol, unitsCol, amountCol, statusCol, dateCol);
        VBox.setVgrow(billsTable, Priority.ALWAYS);

        Button markPaidBtn = new Button("Mark Selected Bill as PAID");
        markPaidBtn.setOnAction(e -> handleChangeBillStatus("PAID"));
        Button markUnpaidBtn = new Button("Mark as UNPAID");
        markUnpaidBtn.setOnAction(e -> handleChangeBillStatus("UNPAID"));
        Button refreshBillsBtn = new Button("Refresh Bills");
        refreshBillsBtn.setOnAction(e -> loadBillsForCurrentUser());

        HBox billActions = new HBox(10, markPaidBtn, markUnpaidBtn, refreshBillsBtn);

        // Tariff Slab Settings
        GridPane tariffGrid = new GridPane();
        tariffGrid.setHgap(12);
        tariffGrid.setVgap(8);
        tariffGrid.setPadding(new Insets(10));

        tariffGrid.add(new Label("Electricity (Rs/kWh):"), 0, 0);
        tariffGrid.add(new Label("Slab 1 (0-100):"), 1, 0);
        tariffGrid.add(elecSlab1Field, 2, 0);
        tariffGrid.add(new Label("Slab 2 (101-300):"), 3, 0);
        tariffGrid.add(elecSlab2Field, 4, 0);
        tariffGrid.add(new Label("Slab 3 (>300):"), 5, 0);
        tariffGrid.add(elecSlab3Field, 6, 0);
        tariffGrid.add(new Label("Fixed Charge:"), 7, 0);
        tariffGrid.add(elecFixedField, 8, 0);

        tariffGrid.add(new Label("Water (Rs/kL):"), 0, 1);
        tariffGrid.add(new Label("Slab 1 (0-15):"), 1, 1);
        tariffGrid.add(waterSlab1Field, 2, 1);
        tariffGrid.add(new Label("Slab 2 (16-30):"), 3, 1);
        tariffGrid.add(waterSlab2Field, 4, 1);
        tariffGrid.add(new Label("Slab 3 (>30):"), 5, 1);
        tariffGrid.add(waterSlab3Field, 6, 1);
        tariffGrid.add(new Label("Fixed Charge:"), 7, 1);
        tariffGrid.add(waterFixedField, 8, 1);

        elecSlab1Field.setPrefWidth(65);
        elecSlab2Field.setPrefWidth(65);
        elecSlab3Field.setPrefWidth(65);
        elecFixedField.setPrefWidth(65);
        waterSlab1Field.setPrefWidth(65);
        waterSlab2Field.setPrefWidth(65);
        waterSlab3Field.setPrefWidth(65);
        waterFixedField.setPrefWidth(65);

        Button saveTariffBtn = new Button("Update Tariff Rates");
        saveTariffBtn.setOnAction(e -> handleSaveTariffRates());

        VBox tariffContent = new VBox(8, tariffGrid, saveTariffBtn);
        TitledPane tariffPane = new TitledPane("Tariff Slab Settings (Database Stored)", tariffContent);
        tariffPane.setCollapsible(false);

        root.getChildren().addAll(billsTable, billActions, tariffPane);
        return root;
    }

    private void handleChangeBillStatus(String newStatus) {
        UtilityBill selected = billsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No Bill Selected", "Please select a bill row from the table.");
            return;
        }
        try {
            dao.updateBillStatus(selected.getBillId(), newStatus);
            loadBillsForCurrentUser();
        } catch (DatabaseException ex) {
            showError("Update Error", ex.getMessage());
        }
    }

    private void handleSaveTariffRates() {
        try {
            double e1 = Double.parseDouble(elecSlab1Field.getText().trim());
            double e2 = Double.parseDouble(elecSlab2Field.getText().trim());
            double e3 = Double.parseDouble(elecSlab3Field.getText().trim());
            double ef = Double.parseDouble(elecFixedField.getText().trim());

            double w1 = Double.parseDouble(waterSlab1Field.getText().trim());
            double w2 = Double.parseDouble(waterSlab2Field.getText().trim());
            double w3 = Double.parseDouble(waterSlab3Field.getText().trim());
            double wf = Double.parseDouble(waterFixedField.getText().trim());

            if (e1 < 0 || e2 < 0 || e3 < 0 || ef < 0 || w1 < 0 || w2 < 0 || w3 < 0 || wf < 0) {
                showError("Invalid Input", "Tariff rates and fixed charges cannot be negative.");
                return;
            }

            dao.updateTariffRate("Electricity", e1, e2, e3, ef);
            dao.updateTariffRate("Water", w1, w2, w3, wf);
            showInfo("Tariffs Updated", "New Electricity and Water tariff slabs saved to database.");
        } catch (NumberFormatException ex) {
            showError("Invalid Number", "All tariff slab fields must be valid numbers.");
        } catch (DatabaseException ex) {
            showError("Database Error", ex.getMessage());
        }
    }

    // =========================================================================
    // TAB 3: CHARTS & MONTHLY COMPARISON DASHBOARD
    // =========================================================================

    private VBox buildChartsTab() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(12));

        // Top Summary Strip
        HBox summaryStrip = new HBox(12);
        summaryElecLabel.setStyle("-fx-border-color: #b0c4de; -fx-background-color: #ffffff; -fx-padding: 10; -fx-font-weight: bold;");
        summaryWaterLabel.setStyle("-fx-border-color: #b0c4de; -fx-background-color: #ffffff; -fx-padding: 10; -fx-font-weight: bold;");
        summaryAlertLabel.setStyle("-fx-border-color: #b0c4de; -fx-background-color: #ffffff; -fx-padding: 10; -fx-font-weight: bold;");

        summaryElecLabel.setMaxWidth(Double.MAX_VALUE);
        summaryWaterLabel.setMaxWidth(Double.MAX_VALUE);
        summaryAlertLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(summaryElecLabel, Priority.ALWAYS);
        HBox.setHgrow(summaryWaterLabel, Priority.ALWAYS);
        HBox.setHgrow(summaryAlertLabel, Priority.ALWAYS);

        summaryStrip.getChildren().addAll(summaryElecLabel, summaryWaterLabel, summaryAlertLabel);

        // BarChart + PieChart
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Billing Month");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Units Consumed (kWh / kL)");

        monthlyBarChart = new BarChart<>(xAxis, yAxis);
        monthlyBarChart.setTitle("Monthly Electricity (kWh) & Water (kL) Consumption");
        monthlyBarChart.setAnimated(false);
        HBox.setHgrow(monthlyBarChart, Priority.ALWAYS);

        costPieChart = new PieChart();
        costPieChart.setTitle("Total Bill Cost Split (Rs.)");
        costPieChart.setAnimated(false);
        costPieChart.setPrefWidth(360);

        HBox chartsBox = new HBox(12, monthlyBarChart, costPieChart);
        VBox.setVgrow(chartsBox, Priority.ALWAYS);

        Button refreshChartsBtn = new Button("Refresh Charts");
        refreshChartsBtn.setOnAction(e -> refreshChartsAndSummary());

        root.getChildren().addAll(summaryStrip, chartsBox, refreshChartsBtn);
        return root;
    }

    // =========================================================================
    // TAB 4: USAGE ANALYSIS & FILE REPORTS (MULTITHREADING & FILE I/O)
    // =========================================================================

    private VBox buildAnalysisAndReportsTab() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(12));

        Button runAnalysisBtn = new Button("Run Background Usage & Anomaly Analysis (Thread)");
        runAnalysisBtn.setOnAction(e -> handleRunBackgroundAnalysis());

        Button saveTxtBtn = new Button("Generate & Save Monthly Report (.txt)");
        saveTxtBtn.setOnAction(e -> handleExportReportTxt());

        Button saveCsvBtn = new Button("Export All Readings (.csv)");
        saveCsvBtn.setOnAction(e -> handleExportCsv());

        Button loadTxtBtn = new Button("Load Saved Report from File (.txt)");
        loadTxtBtn.setOnAction(e -> handleLoadReportTxt());

        HBox buttonsRow = new HBox(10, runAnalysisBtn, saveTxtBtn, saveCsvBtn, loadTxtBtn);

        threadStatusLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        syncStatsLabel.setStyle("-fx-text-fill: #333333;");

        reportTextArea.setEditable(false);
        reportTextArea.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 13px;");
        reportTextArea.setText("Click 'Run Background Usage & Anomaly Analysis (Thread)' to analyze monthly trends and detect high usage.");
        VBox.setVgrow(reportTextArea, Priority.ALWAYS);

        root.getChildren().addAll(buttonsRow, threadStatusLabel, syncStatsLabel, reportTextArea);
        return root;
    }

    private void handleRunBackgroundAnalysis() {
        User currentUser = userCombo.getValue();
        if (currentUser == null) {
            showError("No Household", "Please select a household first.");
            return;
        }
        threadStatusLabel.setText("Thread Status: Running background analysis...");
        analysisTask.runMonthlyAnalysisInBackground(currentUser, reportText -> {
            reportTextArea.setText(reportText);
            threadStatusLabel.setText("Thread Status: Background analysis completed successfully.");
            syncStatsLabel.setText(analysisTask.getSharedStatusLine());
        });
    }

    private void handleExportReportTxt() {
        User currentUser = userCombo.getValue();
        if (currentUser == null) {
            showError("No Household", "Please select a household first.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Monthly Report (.txt)");
        chooser.setInitialDirectory(ensureReportsDir());
        chooser.setInitialFileName("Monthly_Report_" + currentUser.getMeterNumber() + ".txt");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files (*.txt)", "*.txt"));

        File file = chooser.showSaveDialog(mainStage);
        if (file != null) {
            threadStatusLabel.setText("Thread Status: Writing report file in background...");
            analysisTask.exportReportToFile(currentUser, file, msg -> {
                reportTextArea.setText(msg);
                threadStatusLabel.setText("Thread Status: Saved TXT report successfully.");
                syncStatsLabel.setText(analysisTask.getSharedStatusLine());
            });
        }
    }

    private void handleExportCsv() {
        User currentUser = userCombo.getValue();
        if (currentUser == null) {
            showError("No Household", "Please select a household first.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Meter Readings (.csv)");
        chooser.setInitialDirectory(ensureReportsDir());
        chooser.setInitialFileName("Readings_" + currentUser.getMeterNumber() + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));

        File file = chooser.showSaveDialog(mainStage);
        if (file != null) {
            threadStatusLabel.setText("Thread Status: Exporting CSV in background...");
            analysisTask.exportReadingsToCsv(currentUser, file, msg -> {
                reportTextArea.setText(msg);
                threadStatusLabel.setText("Thread Status: Exported CSV successfully.");
            });
        }
    }

    private void handleLoadReportTxt() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open Saved Report (.txt)");
        chooser.setInitialDirectory(ensureReportsDir());
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files (*.txt)", "*.txt"));

        File file = chooser.showOpenDialog(mainStage);
        if (file != null) {
            try {
                String content = analysisTask.readReportFromFile(file);
                reportTextArea.setText(content);
                threadStatusLabel.setText("Thread Status: Loaded report from " + file.getName());
            } catch (IOException ex) {
                showError("File Read Error", ex.getMessage());
            }
        }
    }

    private File ensureReportsDir() {
        File dir = new File("reports");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    // =========================================================================
    // DATA REFRESH & CHARTS UPDATE
    // =========================================================================

    private void loadUsers() {
        try {
            ArrayList<User> users = dao.getAllUsers();
            User previous = userCombo.getValue();
            userCombo.getItems().setAll(users);
            if (!users.isEmpty()) {
                if (previous != null) {
                    boolean found = false;
                    for (User u : users) {
                        if (u.getUserId() == previous.getUserId()) {
                            userCombo.setValue(u);
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        userCombo.setValue(users.get(0));
                    }
                } else {
                    userCombo.setValue(users.get(0));
                }
            }
        } catch (DatabaseException ex) {
            showError("Load Households Error", ex.getMessage());
        }
    }

    private void loadTariffFields() {
        try {
            ElectricityUtility eu = dao.getElectricityUtility();
            elecSlab1Field.setText(String.valueOf(eu.getSlab1Rate()));
            elecSlab2Field.setText(String.valueOf(eu.getSlab2Rate()));
            elecSlab3Field.setText(String.valueOf(eu.getSlab3Rate()));
            elecFixedField.setText(String.valueOf(eu.getFixedCharge()));

            WaterUtility wu = dao.getWaterUtility();
            waterSlab1Field.setText(String.valueOf(wu.getSlab1Rate()));
            waterSlab2Field.setText(String.valueOf(wu.getSlab2Rate()));
            waterSlab3Field.setText(String.valueOf(wu.getSlab3Rate()));
            waterFixedField.setText(String.valueOf(wu.getFixedCharge()));
        } catch (DatabaseException ex) {
            showError("Load Tariffs Error", ex.getMessage());
        }
    }

    private void refreshAllData() {
        dbStatusLabel.setText("DB: " + DatabaseConnection.getActiveDbLabel());
        loadReadingsForCurrentUser();
        loadBillsForCurrentUser();
        refreshChartsAndSummary();
    }

    private void loadReadingsForCurrentUser() {
        User currentUser = userCombo.getValue();
        if (currentUser == null) {
            readingsList.clear();
            return;
        }
        try {
            readingsList.setAll(dao.getReadingsByUser(currentUser.getUserId()));
        } catch (DatabaseException ex) {
            showError("Load Readings Error", ex.getMessage());
        }
    }

    private void loadBillsForCurrentUser() {
        User currentUser = userCombo.getValue();
        if (currentUser == null) {
            billsList.clear();
            return;
        }
        try {
            billsList.setAll(dao.getBillsByUser(currentUser.getUserId()));
        } catch (DatabaseException ex) {
            showError("Load Bills Error", ex.getMessage());
        }
    }

    private void refreshChartsAndSummary() {
        User currentUser = userCombo.getValue();
        if (currentUser == null) {
            return;
        }
        try {
            HashMap<String, Double> elecMap = dao.getMonthlyUsageMap(currentUser.getUserId(), "Electricity");
            HashMap<String, Double> waterMap = dao.getMonthlyUsageMap(currentUser.getUserId(), "Water");
            HashMap<String, Double> costMap = dao.getCategoryCostMap(currentUser.getUserId());

            // Collect and sort all unique months using Collections.sort()
            ArrayList<String> allMonths = new ArrayList<>();
            for (String m : elecMap.keySet()) {
                if (!allMonths.contains(m)) {
                    allMonths.add(m);
                }
            }
            for (String m : waterMap.keySet()) {
                if (!allMonths.contains(m)) {
                    allMonths.add(m);
                }
            }
            Collections.sort(allMonths);

            XYChart.Series<String, Number> elecSeries = new XYChart.Series<>();
            elecSeries.setName("Electricity (kWh)");

            XYChart.Series<String, Number> waterSeries = new XYChart.Series<>();
            waterSeries.setName("Water (kL)");

            double totalElecUnits = 0.0;
            double totalWaterUnits = 0.0;

            for (String month : allMonths) {
                double eUnits = elecMap.getOrDefault(month, 0.0);
                double wUnits = waterMap.getOrDefault(month, 0.0);
                totalElecUnits += eUnits;
                totalWaterUnits += wUnits;
                elecSeries.getData().add(new XYChart.Data<>(month, eUnits));
                waterSeries.getData().add(new XYChart.Data<>(month, wUnits));
            }

            monthlyBarChart.getData().clear();
            monthlyBarChart.getData().add(elecSeries);
            monthlyBarChart.getData().add(waterSeries);

            double elecCost = costMap.getOrDefault("Electricity", 0.0);
            double waterCost = costMap.getOrDefault("Water", 0.0);

            costPieChart.setData(FXCollections.observableArrayList(
                    new PieChart.Data("Electricity (Rs. " + String.format("%.0f", elecCost) + ")", elecCost),
                    new PieChart.Data("Water (Rs. " + String.format("%.0f", waterCost) + ")", waterCost)
            ));

            summaryElecLabel.setText(String.format("Electricity: %.1f kWh | Total Bill: Rs. %.2f", totalElecUnits, elecCost));
            summaryWaterLabel.setText(String.format("Water: %.1f kL | Total Bill: Rs. %.2f", totalWaterUnits, waterCost));

            // Simple comparison between latest 2 months for high usage warning
            String alertMsg = checkLatestMonthSpike(elecMap, waterMap);
            summaryAlertLabel.setText(alertMsg);
            if (alertMsg.contains("HIGH USAGE")) {
                summaryAlertLabel.setStyle("-fx-border-color: #cc0000; -fx-background-color: #fff0f0; -fx-text-fill: #990000; -fx-padding: 10; -fx-font-weight: bold;");
            } else {
                summaryAlertLabel.setStyle("-fx-border-color: #2e8b57; -fx-background-color: #f0fff4; -fx-text-fill: #1b5e20; -fx-padding: 10; -fx-font-weight: bold;");
            }

        } catch (DatabaseException ex) {
            showError("Charts Error", ex.getMessage());
        }
    }

    private String checkLatestMonthSpike(HashMap<String, Double> elecMap, HashMap<String, Double> waterMap) {
        ArrayList<String> eMonths = new ArrayList<>(elecMap.keySet());
        Collections.sort(eMonths);
        if (eMonths.size() >= 2) {
            double latest = elecMap.get(eMonths.get(eMonths.size() - 1));
            double prev = elecMap.get(eMonths.get(eMonths.size() - 2));
            if (prev > 0 && ((latest - prev) / prev) * 100.0 > 25.0) {
                double pct = ((latest - prev) / prev) * 100.0;
                return String.format("HIGH USAGE ALERT: Electricity jumped +%.1f%% in %s!", pct, eMonths.get(eMonths.size() - 1));
            }
        }

        ArrayList<String> wMonths = new ArrayList<>(waterMap.keySet());
        Collections.sort(wMonths);
        if (wMonths.size() >= 2) {
            double latest = waterMap.get(wMonths.get(wMonths.size() - 1));
            double prev = waterMap.get(wMonths.get(wMonths.size() - 2));
            if (prev > 0 && ((latest - prev) / prev) * 100.0 > 25.0) {
                double pct = ((latest - prev) / prev) * 100.0;
                return String.format("HIGH USAGE ALERT: Water jumped +%.1f%% in %s!", pct, wMonths.get(wMonths.size() - 1));
            }
        }

        return "Usage Status: Normal (No unusual spike)";
    }

    // =========================================================================
    // HELPER DIALOGS (ADD HOUSEHOLD, DB SETTINGS, VIVA GUIDE)
    // =========================================================================

    private void showAddHouseholdDialog() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Add New Household");
        dialog.setHeaderText("Enter Household Account Details");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));

        TextField nameField = new TextField();
        TextField meterField = new TextField();
        TextField addressField = new TextField();
        TextField sizeField = new TextField("4");

        grid.add(new Label("Full Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Meter Number:"), 0, 1);
        grid.add(meterField, 1, 1);
        grid.add(new Label("Address:"), 0, 2);
        grid.add(addressField, 1, 2);
        grid.add(new Label("Household Size:"), 0, 3);
        grid.add(sizeField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    String name = nameField.getText().trim();
                    String meter = meterField.getText().trim();
                    String addr = addressField.getText().trim();
                    int size = Integer.parseInt(sizeField.getText().trim());
                    if (name.isEmpty() || meter.isEmpty() || addr.isEmpty() || size <= 0) {
                        showError("Invalid Input", "All fields are required and household size must be > 0.");
                        return null;
                    }
                    return new User(name, meter, addr, size);
                } catch (NumberFormatException ex) {
                    showError("Invalid Number", "Household size must be an integer.");
                }
            }
            return null;
        });

        Optional<User> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                User saved = dao.addUser(result.get());
                loadUsers();
                userCombo.setValue(saved);
                refreshAllData();
            } catch (DatabaseException ex) {
                showError("Save Household Error", ex.getMessage());
            }
        }
    }

    private void showDatabaseSettingsDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Database Connection Settings");
        dialog.setHeaderText("Active Connection: " + DatabaseConnection.getActiveDbLabel());

        ButtonType mysqlBtnType = new ButtonType("Test & Connect MySQL");
        ButtonType sqliteBtnType = new ButtonType("Use SQLite Local DB");
        dialog.getDialogPane().getButtonTypes().addAll(mysqlBtnType, sqliteBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(12));

        TextField hostField = new TextField("localhost");
        TextField portField = new TextField("3306");
        TextField dbField = new TextField("utility_tracker_db");
        TextField userField = new TextField(DatabaseConnection.getMysqlUser());
        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter MySQL root password");

        grid.add(new Label("MySQL Host:"), 0, 0);
        grid.add(hostField, 1, 0);
        grid.add(new Label("Port:"), 0, 1);
        grid.add(portField, 1, 1);
        grid.add(new Label("Database Name:"), 0, 2);
        grid.add(dbField, 1, 2);
        grid.add(new Label("Username:"), 0, 3);
        grid.add(userField, 1, 3);
        grid.add(new Label("Password:"), 0, 4);
        grid.add(passField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> choice = dialog.showAndWait();
        if (choice.isPresent()) {
            if (choice.get() == mysqlBtnType) {
                try {
                    DatabaseConnection.configureMySQL(
                            hostField.getText(), portField.getText(), dbField.getText(),
                            userField.getText(), passField.getText());
                    loadUsers();
                    loadTariffFields();
                    refreshAllData();
                    showInfo("MySQL Connected", "Successfully connected to MySQL and initialized tables!");
                } catch (DatabaseException ex) {
                    showError("MySQL Connection Failed", ex.getMessage());
                }
            } else if (choice.get() == sqliteBtnType) {
                try {
                    DatabaseConnection.switchToSQLite();
                    loadUsers();
                    loadTariffFields();
                    refreshAllData();
                    showInfo("SQLite Active", "Switched to local SQLite database (utility_tracker.db).");
                } catch (DatabaseException ex) {
                    showError("SQLite Error", ex.getMessage());
                }
            }
        }
    }

    private void showVivaGuideDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Advanced Java Units 1-5 Mapping");
        alert.setHeaderText("Smart Electricity & Water Usage Tracker - Viva Quick Reference");

        String guide = ""
                + "UNIT 1 (OOP & Fundamentals):\n"
                + "  - Interface: Billable | Abstract Class: Utility\n"
                + "  - Inheritance: ElectricityUtility, WaterUtility, ElectricityReading, WaterReading\n"
                + "  - Encapsulation: User, MeterReading, UtilityBill\n\n"
                + "UNIT 2 (Polymorphism & Exceptions):\n"
                + "  - Overriding: calculateBill(units) in ElectricityUtility & WaterUtility\n"
                + "  - Overloading: calculateBill(units, rate) & calculateBill(units, rate, discount)\n"
                + "  - Custom Exceptions: InvalidReadingException, DatabaseException\n\n"
                + "UNIT 3 (Multithreading, Sync, Events, File I/O):\n"
                + "  - Threads & Synchronization: ReportAndAnalysisTask (synchronized stats)\n"
                + "  - File I/O: BufferedWriter / FileWriter & BufferedReader / FileReader\n"
                + "  - Event Handling: JavaFX Button, MenuItem, ComboBox, TableView listeners\n\n"
                + "UNIT 4 (JDBC & Collections):\n"
                + "  - JDBC MySQL + SQLite fallback: DatabaseConnection & UtilityDao\n"
                + "  - Collections: ArrayList, HashMap, Collections.sort(), Collections.max()\n\n"
                + "UNIT 5 (Generics & JavaFX GUI):\n"
                + "  - Generic Interface: Repository<T> implemented by UtilityDao\n"
                + "  - JavaFX Controls: TableView, TextField, DatePicker, ComboBox, BarChart, PieChart";

        TextArea area = new TextArea(guide);
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefSize(540, 340);
        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
