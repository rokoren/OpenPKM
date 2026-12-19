/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.util.Arrays;
import java.util.Optional;

/**
 *
 * @author Rok Koren
 */
public interface VisibilityProvider
{
    String PROP_VISIBILITY_MODIFIER = "visibility.modifier";  

    Modifier getModifier();
    void setModifier(Modifier modifier);     
    
    public enum Modifier 
    {
        PUBLIC("public", "Public"),
        PROTECTED("protected", "Protected"),
        DEFAULT("default", "Default"),
        PRIVATE("private", "Private");

        private final String visibilityID;
        private final String title;

        Modifier(String visibilityID, String title) 
        {
            this.visibilityID = visibilityID;
            this.title = title;
        }
        
        public String getVisibilityID()
        {
            return visibilityID;
        }

        @Override
        public String toString() 
        {
            return title;
        }
        
        public static Optional<Modifier> get(String visibilityID) {
            return Arrays.stream(Modifier.values())
                    .filter(modifier -> modifier.visibilityID.equalsIgnoreCase(visibilityID))
                    .findFirst();
        }     
    }      
}
