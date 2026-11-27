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
public interface Documentation extends TitleProviderExt, LanguageProviderExt
{
    String PROP_TITLE         = "documentation.title"; 
    String PROP_LANGUAGE      = "documentation.language";  
    String PROP_DOCUMENT_TYPE = "documentation.type"; 
    
    String getOrganization();
    void setOrganization(String organization);
    Type getDocumentationType();
    void setDocumentationType(Type type);
    
    public enum Type 
    {
        TUTORIAL("Tutorial"),
        HOW_TO_GUIDE("How-To Guide"),
        EXPLANATION("Explanation"),
        REFERENCE("Reference");

        private final String name;

        Type(String name) 
        {
            this.name = name;
        }

        @Override
        public String toString() 
        {
            return name;
        }
        
        public static Optional<Type> get(String name) {
            return Arrays.stream(Type.values())
                    .filter(type -> type.name.equalsIgnoreCase(name))
                    .findFirst();
        }     
    }      
}
