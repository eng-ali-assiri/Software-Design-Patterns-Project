
package paint.controller;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.canvas.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.*;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;
import paint.model.*;
import paint.controller.factory.ShapeFactoryRegistry;

public class FXMLDocumentController implements Initializable, DrawingEngine {
  
    /*** FXML VARIABLES ***/
    @FXML private Button DeleteBtn;
    @FXML private ComboBox<String> ShapeBox;
    @FXML private Button UndoBtn;
    @FXML private Button RedoBtn;
    @FXML private ColorPicker ColorBox;
    @FXML private Button SaveBtn;
    @FXML private Button MoveBtn;
    @FXML private Button RecolorBtn;
    @FXML private Button LoadBtn;
    @FXML private GridPane After;
    @FXML private Pane Before;
    @FXML private Pane PathPane;
    @FXML private TextField PathText;
    @FXML private Button StartBtn;
    @FXML private Button ResizeBtn;
    @FXML private Button ImportBtn;
    @FXML private Button PathBtn;
    @FXML private Canvas CanvasBox;
    @FXML private Button CopyBtn;
    @FXML private Label Message;
    @FXML private ListView ShapeList;
    
    /*** CLASS VARIABLES ***/
    private Point2D start;
    private Point2D end;
    
    // SINGLETON PATTERN - Get instance of DrawingEngineManager
    private final DrawingEngineManager engineManager = DrawingEngineManager.getInstance();
    
    private boolean move = false;
    private boolean copy = false;
    private boolean resize = false;
    private boolean save = false;
    private boolean load = false;
    private boolean importt = false;
    
    @FXML
    private void handleButtonAction(ActionEvent event) {
        if(event.getSource() == StartBtn){
            Before.setVisible(false);
            After.setVisible(true);
        }
        
        Message.setText("");
        
        if(event.getSource() == DeleteBtn){
            if(!ShapeList.getSelectionModel().isEmpty()){
                int index = ShapeList.getSelectionModel().getSelectedIndex();
                removeShape(engineManager.getShapeAt(index));
            }else{
                Message.setText("You need to pick a shape first to delete it.");
            }
        }
        
        if(event.getSource() == RecolorBtn){
            if(!ShapeList.getSelectionModel().isEmpty()){
                int index = ShapeList.getSelectionModel().getSelectedIndex();
                engineManager.getShapeAt(index).setFillColor(ColorBox.getValue());
                refresh(CanvasBox);
            }else{
                Message.setText("You need to pick a shape first to recolor it.");
            }
        }
        
        if(event.getSource() == MoveBtn){
            if(!ShapeList.getSelectionModel().isEmpty()){
                move = true;
                Message.setText("Click on the new top-left position below to move the selected shape.");
            }else{
                Message.setText("You need to pick a shape first to move it.");
            }
        }
        
        if(event.getSource() == CopyBtn){
            if(!ShapeList.getSelectionModel().isEmpty()){
                copy = true;
                Message.setText("Click on the new top-left position below to copy the selected shape.");
            }else{
                Message.setText("You need to pick a shape first to copy it.");
            }
        }
        
        if(event.getSource() == ResizeBtn){
            if(!ShapeList.getSelectionModel().isEmpty()){
                resize = true;
                Message.setText("Click on the new right-button position below to resize the selected shape.");
            }else{
                Message.setText("You need to pick a shape first to resize it.");
            }
        }
        
        if(event.getSource() == UndoBtn){
            if(!engineManager.canUndo()){
                Message.setText("Cannot undo - no more history!");
                return;
            }
            undo();
        }
        
        if(event.getSource() == RedoBtn){
            if(!engineManager.canRedo()){
                Message.setText("Cannot redo - no more history!");
                return;
            }
            redo();
        }
        
        if(event.getSource() == SaveBtn){
            showPathPane();
            save = true;
        }
        
        if(event.getSource() == LoadBtn){
            showPathPane();
            load = true;
        }
        
        if(event.getSource() == ImportBtn){
            showPathPane();
            importt = true;
        }
        
        if(event.getSource() == PathBtn){
            if(PathText.getText().isEmpty()){
                Message.setText("You need to set the path of the file.");
                return;
            }
            if(save){
                save = false;
                save(PathText.getText());
            } else if(load){
                load = false;
                load(PathText.getText());
            } else if(importt){
                importt = false;
                installPluginShape(PathText.getText());
            }
            hidePathPane();
        }
    }
    
    public void showPathPane(){
        Message.setVisible(false);
        PathPane.setVisible(true);
    }
    
    public void hidePathPane(){
        PathPane.setVisible(false);
        Message.setVisible(true);
    }
    
    public void startDrag(MouseEvent event){
        start = new Point2D(event.getX(), event.getY());
        Message.setText("");
    }
    
    public void endDrag(MouseEvent event) throws CloneNotSupportedException{
        end = new Point2D(event.getX(), event.getY());
        if(end.equals(start)){
            clickFunction();
        }else{
            dragFunction();
        }
    }
    
    public void clickFunction() throws CloneNotSupportedException{
        if(move){
            move = false;
            moveFunction();
        } else if(copy){
            copy = false;
            copyFunction();
        } else if(resize){
            resize = false;
            resizeFunction();
        }
    }
    
    public void moveFunction(){
        int index = ShapeList.getSelectionModel().getSelectedIndex();
        engineManager.getShapeAt(index).setTopLeft(start);
        refresh(CanvasBox);
    }
    
    public void copyFunction() throws CloneNotSupportedException{
        int index = ShapeList.getSelectionModel().getSelectedIndex();
        Shape temp = engineManager.getShapeAt(index).cloneShape();
        if(temp != null){
            temp.setTopLeft(start);
            addShape(temp);
        }else{
            System.out.println("Error: cloning failed!");
        }
    }
    
    public void resizeFunction(){
        int index = ShapeList.getSelectionModel().getSelectedIndex();
        Shape oldShape = engineManager.getShapeAt(index);
        Color c = oldShape.getFillColor();
        start = oldShape.getTopLeft();
        
        // FACTORY METHOD PATTERN - Use ShapeFactoryRegistry
        try{
            Shape temp = ShapeFactoryRegistry.createShape(
                oldShape.getClass().getSimpleName(),
                start,
                end,
                ColorBox.getValue()
            );
            
            if(temp.getClass().getSimpleName().equals("Line")){
                Message.setText("Line doesn't support this command. Sorry :(");
                return;
            }
            
            temp.setFillColor(c);
            updateShape(oldShape, temp);
            
        }catch(IllegalArgumentException e){
            Message.setText("Error: " + e.getMessage());
        }
    }
    
    public void dragFunction(){
        String type = ShapeBox.getValue();
        Shape sh;
        
        // FACTORY METHOD PATTERN - Use ShapeFactoryRegistry
        try{
            sh = ShapeFactoryRegistry.createShape(type, start, end, ColorBox.getValue());
        }catch(Exception e){
            Message.setText("Don't be in a hurry! Choose a shape first :'D");
            return;
        }
        
        addShape(sh);
        sh.draw(CanvasBox);
    }
    
    public ObservableList getStringList(){
        ObservableList l = FXCollections.observableArrayList();
        try{
            List<Shape> shapes = engineManager.getShapes();
            for(int i = 0; i < shapes.size(); i++){
                Shape shape = shapes.get(i);
                String temp = shape.getClass().getSimpleName() + 
                             "  (" + (int) shape.getTopLeft().getX() + 
                             "," + (int) shape.getTopLeft().getY() + ")";
                l.add(temp);
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return l;
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        ObservableList shapeList = FXCollections.observableArrayList();
        shapeList.add("Circle");
        shapeList.add("Ellipse");
        shapeList.add("Rectangle");
        shapeList.add("Square");
        shapeList.add("Triangle");
        shapeList.add("Line");
        ShapeBox.setItems(shapeList);
        
        ColorBox.setValue(Color.BLACK);
    }

    @Override
    public void refresh(Object canvas) {
        redraw((Canvas) canvas);
        ShapeList.setItems(getStringList());
    }
    
    public void redraw(Canvas canvas){
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, 850, 370);
        
        try{
            for(Shape shape : engineManager.getShapes()){
                shape.draw(canvas);
            }
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void addShape(Shape shape) {
        engineManager.addShape(shape);
        refresh(CanvasBox);
    }

    @Override
    public void removeShape(Shape shape) {
        engineManager.removeShape(shape);
        refresh(CanvasBox);
    }

    @Override
    public void updateShape(Shape oldShape, Shape newShape) {
        engineManager.updateShape(oldShape, newShape);
        refresh(CanvasBox);
    }

    @Override
    public Shape[] getShapes() {
        List<Shape> shapes = engineManager.getShapes();
        return shapes.toArray(new Shape[0]);
    }

    @Override
    public void undo() {
        if(engineManager.undo()){
            redraw(CanvasBox);
            ShapeList.setItems(getStringList());
            Message.setText("Undo successful");
        }else{
            Message.setText("Cannot undo - no more history!");
        }
    }

    @Override
    public void redo() {
        if(engineManager.redo()){
            redraw(CanvasBox);
            ShapeList.setItems(getStringList());
            Message.setText("Redo successful");
        }else{
            Message.setText("Cannot redo - no more history!");
        }
    }

    @Override
    public void save(String path) {
        if(path.substring(path.length()-4).equals(".xml")){
            SaveToXML x = new SaveToXML(path, new java.util.ArrayList<>(engineManager.getShapes()));
            if(x.checkSuccess()){
                Message.setText("File saved successfully");
            }else{
                Message.setText("Error while saving, check path!");
            }
        } else if(path.substring(path.length()-5).equals(".json")){
            Message.setText("Sorry, JSON is not supported :(");
        } else{
            Message.setText("Wrong format - use .xml or .json");
        }
    }

    @Override
    public void load(String path) {
        if(path.substring(path.length()-4).equals(".xml")){
            try {
                LoadFromXML l = new LoadFromXML(path);
                if(l.checkSuccess()){
                    engineManager.setShapeList(l.getList());
                    refresh(CanvasBox);
                    Message.setText("File loaded successfully");
                }else{
                    Message.setText("Error loading file!");
                }
            } catch (Exception ex) {
                Message.setText("Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        } else if(path.substring(path.length()-5).equals(".json")){
            Message.setText("Sorry, JSON is not supported :(");
        } else{
            Message.setText("Wrong format - use .xml or .json");
        }
    }

    @Override
    public List<Class<? extends Shape>> getSupportedShapes() {
        return null; // To be implemented in later stages
    }

    @Override
    public void installPluginShape(String jarPath) {
        Message.setText("Plugin shapes - not implemented yet");
    }
}

