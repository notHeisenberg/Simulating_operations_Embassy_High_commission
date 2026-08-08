module com.group14.embassysystem {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.group14.embassysystem to javafx.fxml;
    opens com.group14.embassysystem.Finance_Officer to javafx.fxml;
    opens com.group14.embassysystem.Security_supervisor to javafx.fxml;
    exports com.group14.embassysystem;
    exports com.group14.embassysystem.Security_supervisor;
    exports com.group14.embassysystem.Finance_Officer;
}