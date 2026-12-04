module cl.musclecrew {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens cl.musclecrew to javafx.fxml;
    opens cl.musclecrew.controller to javafx.fxml;
    opens cl.musclecrew.model to javafx.base;
    exports cl.musclecrew;
}