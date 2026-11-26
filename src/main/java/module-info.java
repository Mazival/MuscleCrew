module java.musclecrew {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;

    opens java.musclecrew to javafx.fxml;
    exports java.musclecrew;
}