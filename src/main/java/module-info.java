module org.example.fp {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.fp to javafx.fxml;
    exports org.example.fp;
}