/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.awt.Color;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

/**
 *
 * @author Rok Koren
 */
public interface Task extends Source, StateSupport, PropertiesProvider, TitleProviderExt, DescriptionProviderExt
{
    String PROP_TITLE       = "task.title";
    String PROP_DESCRIPTION = "task.description";    
    String PROP_DONE        = "task.done";
    String PROP_START_DATE  = "task.date.start";
    String PROP_DUE_DATE    = "task.date.due";
    String PROP_PRIORITY    = "task.priority";
    
    boolean isDone();
    void setDone(boolean done);   
    LocalDate getStartDate();
    void setStartDate(LocalDate date);  
    LocalDate getDueDate();
    void setDueDate(LocalDate date);  
    Priority getPriority();
    void setPriority(Priority priority);
    
    public enum Priority 
    {
        NOT_REQUIRED("Not Required", new Color(65, 143, 203), 2),
        COULD("Could", new Color(247, 209, 91), 3),
        WOULD("Would", new Color(249, 132, 75), 6 ),
        SHOULD("Should", new Color(208, 82, 95), 5),
        MUST("Must", new Color(157, 91, 159), 4),
        MOST_IMPORTANT("Most Important", new Color(174, 102, 62), 7);

        private String name;
        private Color color;
        private int style;

        Priority(String name, Color color, int style) 
        {
            this.name = name;
            this.color = color;
            this.style = style;
        }

        @Override
        public String toString() 
        {
            return name;
        }
        
        public Color getColor()
        {
            return color;
        }
        
        public int getStyle()
        {
            return style;
        }
        
        public static Optional<Priority> get(String string) {
            return Arrays.stream(Priority.values())
                    .filter(priority -> priority.name.equalsIgnoreCase(string))
                    .findFirst();
        }     
    }      
}
