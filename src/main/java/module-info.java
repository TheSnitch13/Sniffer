module com.javafx.sniffersnitch {

    requires javafx.controls;
    requires javafx.fxml;
    requires org.pcap4j.core;
    requires java.sql;

    opens com.javafx.sniffersnitch.app to javafx.fxml;
    opens com.javafx.sniffersnitch.controllers to javafx.fxml;

    // CAMBIA LA LÍNEA DE .models POR ESTAS DOS ESPECÍFICAS:
    opens com.javafx.sniffersnitch.models.network to javafx.base;
    opens com.javafx.sniffersnitch.models.transport to javafx.base;

    exports com.javafx.sniffersnitch.app;
}