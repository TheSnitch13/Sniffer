module com.javafx.sniffersnitch {

    requires javafx.controls;
    requires javafx.fxml;
    requires org.pcap4j.core;

    opens com.javafx.sniffersnitch.app to javafx.fxml;
    opens com.javafx.sniffersnitch.controllers to javafx.fxml;

    exports com.javafx.sniffersnitch.app;
}