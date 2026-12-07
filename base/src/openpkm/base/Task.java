/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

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
    
    boolean isDone();
    void setDone(boolean done);   
    LocalDate getStartDate();
    void setStartDate(LocalDate date);  
    LocalDate getDueDate();
    void setDueDate(LocalDate date);   
    
    public enum Energy 
    {
        SHORT_TERM("Short Term"),
        MID_TERM("Mid Term"),
        LONG_TERM("Long Term"),
        LIFE("Life");

        private String string;

        Energy(String string) 
        {
            this.string = string;
        }

        @Override
        public String toString() {
            return string;
        }
        
        public static Optional<Energy> get(String string) {
            return Arrays.stream(Energy.values())
                    .filter(level -> level.string.equalsIgnoreCase(string))
                    .findFirst();
        }     
    }      
}
