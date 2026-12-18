/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;

/**
 *
 * @author Rok Koren
 */
public interface Goal
{ 
    String PROP_ACHIEVED = "achieved";
    
    String getGoalID();
    String getProjectID();
    String getName();
    void setName(String name);  
    String getDescription();
    void setDescription(String description);     
    Level getLevel();
    void setLevel(Level level);
    boolean isAchieved();
    void setAchieved(boolean achieved);
    LocalDate getAchievedDate();
    void setAchievedDate(LocalDate date);               
    Priority getPriority();
    void setPriority(Priority priority);
    
    public enum Priority 
    {
        NOT_REQUIRED("Not Required"),
        COULD("Could"),
        WOULD("Would"),
        SHOULD("Should"),
        MUST("Must"),
        MOST_IMPORTANT("Most Important");

        private String name;

        Priority(String name) 
        {
            this.name = name;
        }

        @Override
        public String toString() 
        {
            return name;
        }        
        
        public static Optional<Priority> get(String name) {
            return Arrays.stream(Priority.values())
                    .filter(priority -> priority.name.equalsIgnoreCase(name))
                    .findFirst();
        }     
    }     
    
    public enum Level 
    {
        SHORT_TERM("Short Term"),
        MID_TERM("Mid Term"),
        LONG_TERM("Long Term"),
        LIFE("Life");

        private String name;

        Level(String name) 
        {
            this.name = name;
        }

        @Override
        public String toString() 
        {
            return name;
        }
        
        public static Optional<Level> get(String name) {
            return Arrays.stream(Level.values())
                    .filter(level -> level.name.equalsIgnoreCase(name))
                    .findFirst();
        }     
    } 
    
    public static Comparator<Goal> nameComparator() 
    {
        return new Comparator<Goal>() 
        {
            @Override
            public int compare(Goal goal1, Goal goal2) 
            {
                return goal1.getName().compareTo(goal2.getName());
            }
        };
    }      
}
