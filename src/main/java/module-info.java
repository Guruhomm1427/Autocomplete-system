module com.example.autocomplete {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.autocomplete to javafx.fxml;
    exports com.example.autocomplete;
}