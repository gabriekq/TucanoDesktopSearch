package com.mendonca.gui;

import com.mendonca.Index.Index;
import com.mendonca.Index.IndexHandler;
import com.mendonca.file.FileHandler;
import com.mendonca.search.SearchHandler;
import com.mendonca.utils.GuiUtils;
import com.mendonca.utils.ThreadUtils;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

import static com.mendonca.utils.GuiUtils.blockStopButton;
import static com.mendonca.utils.GuiUtils.unblockFieldsOnStop;


public class IndexSearchFileHandler {

private IndexHandler indexHandler;

private FileHandler fileHandler;

private SearchHandler searchHandler;

private LinkedList<RadioButton> radioButtons;

private Label statusLabel;

private TreeMap<String, ? super Parent> guiElements;

private LinkedList<Thread> threadsList;

private Thread thread;

    public IndexSearchFileHandler() {
        this.indexHandler = new IndexHandler();
        this.fileHandler = new FileHandler();
        this.searchHandler = new SearchHandler();
        this.threadsList= new LinkedList<>();
    }

    public int execute(){

        String radioSelected = Objects.requireNonNull(this.radioButtons)
                               .stream()
                               .filter(radio -> radio.isSelected())
                               .findFirst()
                               .get()
                               .getId();

        switch (radioSelected) {
            case "radioCreateIndex" -> {
                Runnable indexRunnable = this::createIndexOperations;
                this.thread = ThreadUtils.createThread("index", indexRunnable);
                this.threadsList.add(thread);
            }
            case "radioSearch" -> {
                Runnable search = this::searchOperations;
                this.thread = ThreadUtils.createThread("search", search);
                this.threadsList.add(this.thread);
            }

           case "radioRebuildIndex"->{
             Runnable radioRebuildIndex = this::rebuildIndex;
             this.thread = ThreadUtils.createThread("radioRebuildIndex",radioRebuildIndex);
             this.threadsList.add(this.thread);

            }
        }

    ThreadUtils.startThreadsList(this.threadsList);
    return 0;
}


public void stopThreads(){
        this.searchHandler.stopSubThreads();
        ThreadUtils.stopThreadsList(this.threadsList);
}

private void rebuildIndex(){
    ArrayList<String> filesNamesList= this.fileHandler.getIndexFilesNames();
    this.fileHandler.recreateFileTracker();
    this.fileHandler.removeAllIndexFiles();
    blockStopButton(this.guiElements);
    LinkedList<Thread> rebuildThread = new LinkedList<>();

    for (String file : filesNamesList) {

        Runnable rebuildOperation = () -> {
            IndexHandler indexHandlerRebuild = new IndexHandler();
            indexHandlerRebuild.setGuiElements(this.guiElements);
            Index index = indexHandlerRebuild.createIndex(file);
            this.fileHandler.saveIndexFile(index);
        };

        Thread thread = ThreadUtils.createThread(file,rebuildOperation);
        rebuildThread.add(thread);
    }
    ThreadUtils.startThreadsList(rebuildThread);
    ThreadUtils.cleanUpSubThreadsDone(rebuildThread);

    unblockFieldsOnStop(this.guiElements);
}

private void searchOperations(){
    Optional<Index> indexOptional = this.fileHandler.loadIndexFile();
    this.searchHandler.clearSearchResults();
    if (indexOptional.isPresent()) {
        Index indexLoad = indexOptional.get();
        this.searchHandler.search(indexLoad);
    }else{
        Index index = indexHandler.createIndex();
        this.searchHandler.search(index);
    }

    unblockFieldsOnStop(this.guiElements);
    blockStopButton(this.guiElements);

}

private void createIndexOperations(){
    if(!this.fileHandler.isIndexExists()) {
        Index index = indexHandler.createIndex();
        this.fileHandler.saveIndexFile(index);
    }

    unblockFieldsOnStop(this.guiElements);
    blockStopButton(this.guiElements);
}

    public TreeMap<String, ? super Parent> getGuiElements() {
        return guiElements;
    }

    public void setGuiElements(TreeMap<String, ? super Parent> guiElements) {
        this.guiElements = guiElements;
        this.indexHandler.setGuiElements(this.guiElements);
        this.fileHandler.setGuiElements(this.guiElements);
        this.searchHandler.setGuiElements(this.guiElements);
        this.radioButtons = GuiUtils.parseMapValues("groupRadio",guiElements);
        this.statusLabel= GuiUtils.parseMapValues("statusLabel",guiElements);
    }
}
