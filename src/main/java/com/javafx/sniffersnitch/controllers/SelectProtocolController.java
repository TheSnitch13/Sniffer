package com.javafx.sniffersnitch.controllers;

import com.javafx.sniffersnitch.models.network.ArpPacketModel;
import com.javafx.sniffersnitch.models.network.IPv4PacketModel;
import com.javafx.sniffersnitch.models.network.IPv6PacketModel;
import com.javafx.sniffersnitch.services.PacketFilter;
import com.javafx.sniffersnitch.utils.SceneManager;
import javafx.scene.control.Alert;

import java.util.List;

public class SelectProtocolController {

    private void showNoPacketsAlert() {

        Alert alert =
                new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Sin datos");

        alert.setHeaderText(null);

        alert.setContentText(
                "No hay paquetes para este protocolo."
        );

        alert.showAndWait();
    }



    public void handleIPv4() {

        List<IPv4PacketModel> ipv4Packets =
                PacketFilter.getIPv4Packets();

        if (ipv4Packets.isEmpty()) {

            showNoPacketsAlert();

            return;
        }

        SceneManager.switchView(
                "/com/javafx/views/IPv4Filter.fxml"
        );
    }



    public void handleIPv6() {

        List<IPv6PacketModel> ipv6Packets =
                PacketFilter.getIPv6Packets();

        if (ipv6Packets.isEmpty()) {

            showNoPacketsAlert();

            return;
        }

        SceneManager.switchView(
                "/com/javafx/views/IPv6Filter.fxml"
        );
    }



    public void handleARP() {

        List<ArpPacketModel> arpPackets =
                PacketFilter.getArpPackets();

        if (arpPackets.isEmpty()) {

            showNoPacketsAlert();

            return;
        }

        SceneManager.switchView(
                "/com/javafx/views/ArpFilter.fxml"
        );
    }
}