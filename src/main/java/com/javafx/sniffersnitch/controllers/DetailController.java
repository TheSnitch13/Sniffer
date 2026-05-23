package com.javafx.sniffersnitch.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class DetailController {

    @FXML
    private Label lblProtocol;

    @FXML
    private Label lblFieldName;

    @FXML
    private Label lblFieldValue;

    @FXML
    private TextArea txtDescription;



    public void setDetailData(

            String protocol,

            String fieldName,

            String fieldValue,

            String description
    ) {

        lblProtocol.setText(protocol);

        lblFieldName.setText(fieldName);

        lblFieldValue.setText(fieldValue);

        txtDescription.setText(description);
    }



    @FXML
    private void closeWindow() {

        Stage stage = (Stage) lblProtocol
                .getScene()
                .getWindow();

        stage.close();
    }
}