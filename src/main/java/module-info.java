module com.tabip.valuationtool {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;

    opens com.tabip.valuationtool to javafx.fxml;
    exports com.tabip.valuationtool;
}