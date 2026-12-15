/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.javafx;

import com.calendarfx.view.DayEntryView;
import impl.com.calendarfx.view.DayEntryViewSkin;

import javafx.geometry.Insets;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;

/**
 *
 * @author Rok Koren
 */
public class CalendarDayEntryViewSkin extends DayEntryViewSkin
{
    private static final double CHECKLIST_LEFT_OFFSET = 10;
    private static final double CHECKLIST_TOP_SPACING = 3;

    private final DayEntryView view;

    private final VBox checklistBox = new VBox(2);

    private final List<CheckBox> checkBoxes = new ArrayList<>();

    private final javafx.event.EventHandler<MouseEvent> mouseClickedHandler = this::handleMouseClicked;

    public CalendarDayEntryViewSkin(DayEntryView view) 
    {
        super(view);        
        this.view = view;

        checklistBox.getStyleClass().add("checklist-box");
        checklistBox.setManaged(false);
        checklistBox.setPadding(new Insets(3, 0, 0, 0));
        
        getChildren().add(checklistBox);
        updateChecklistItems();        
    }

    private void updateChecklistItems() 
    {
        checklistBox.getChildren().clear();
        checkBoxes.clear();
        
        if(view.getEntry() instanceof CalendarEntry entry)
        {
            if(entry.getEntryProvider() instanceof CalendarEntryProviderExt provider)
            {
                for (CalendarEntryItem item : provider.getEntryItems()) 
                {
                    CheckBox checkBox = new CheckBox();
                    checkBox.setSelected(item.isSelected());

                    checkBox.getStyleClass().add("checklist-checkbox");
                    checkBox.setFocusTraversable(false);
                    checkBox.setCursor(Cursor.HAND);
                    
                    Text text = new Text(item.getText());
                    text.getStyleClass().add("checklist-item-text");

                    // Začetno stanje
                    text.setStrikethrough(item.isSelected());
                    text.setOpacity(item.isSelected() ? 0.65 : 1.0);               

                    checkBox.selectedProperty().addListener(
                            (obs, oldValue, newValue) -> {
                                    item.setSelected(newValue);                            
                                    text.setStrikethrough(newValue);
                                    text.setOpacity(newValue ? 0.65 : 1.0);
                            }
                    ); 

                    HBox row = new HBox(6, checkBox, text);
                    row.setAlignment(Pos.CENTER_LEFT);
                    row.getStyleClass().add("checklist-item-row");

                    checkBoxes.add(checkBox);
                    checklistBox.getChildren().add(row);                    
                }                
            }
        }

        getSkinnable().requestLayout();
    }

    private void handleMouseClicked(MouseEvent event) {
        for (CheckBox checkBox : checkBoxes) {

            Bounds bounds = checkBox.localToScene(
                    checkBox.getBoundsInLocal()
            );

            if (bounds.contains(event.getSceneX(), event.getSceneY())) {
                checkBox.setSelected(!checkBox.isSelected());
                event.consume();
                return;
            }
        }
    }

    @Override
    protected void layoutChildren(
            double contentX,
            double contentY,
            double contentWidth,
            double contentHeight) {

        super.layoutChildren(
                contentX,
                contentY,
                contentWidth,
                contentHeight
        );

        if (checklistBox.getChildren().isEmpty()) {
            checklistBox.setVisible(false);
            return;
        }

        checklistBox.setVisible(true);

        /*
         * Determine the bottom edge of the standard header
         * (title and start-time labels).
         */
        double headerBottom = titleLabel.getBoundsInParent().getMaxY();

        if (startTimeLabel.isVisible()) {
            headerBottom = Math.max(
                    headerBottom,
                    startTimeLabel.getBoundsInParent().getMaxY()
            );
        }

        double x = contentX + CHECKLIST_LEFT_OFFSET;
        double y = headerBottom + CHECKLIST_TOP_SPACING;

        double width = Math.max(
                0,
                contentWidth - CHECKLIST_LEFT_OFFSET
        );

        double availableHeight = Math.max(
                0,
                contentY + contentHeight - y
        );

        double preferredHeight = checklistBox.prefHeight(width);
        double height = Math.min(preferredHeight, availableHeight);

        checklistBox.resizeRelocate(x, y, width, height);
    }

    @Override
    public void dispose() {
        //view.getChecklistItems().removeListener(itemsListener);

        view.removeEventHandler(
                MouseEvent.MOUSE_CLICKED,
                mouseClickedHandler
        );

        super.dispose();
    } 
}

