package com.mendonca.search;

import javafx.scene.control.Button;

public class FoundItemSearch extends  FoundItem {

    private Button buttonExplorer;

    private Button buttonRun;


    public FoundItemSearch(String foundDirectory, String foundFile) {
        super(foundDirectory, foundFile);

    }

    public Button getButtonExplorer() {
        return buttonExplorer;
    }



    public Button getButtonRun() {
        return buttonRun;
    }

    public void setButtonExplorer(Button buttonExplorer) {
        this.buttonExplorer = buttonExplorer;
    }

    public void setButtonRun(Button buttonRun) {
        this.buttonRun = buttonRun;
    }
}
