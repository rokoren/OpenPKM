/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

/**
 *
 * @author Rok Koren
 */
public interface WebPage extends Source, StateSupport, PropertiesProvider, FileNameProvider
{
    String PROP_TITLE     = "web.page.title"; 
    String PROP_URL       = "web.page.url"; 
    String PROP_TYPE      = "web.page.type";     
    
    String getUrl();
    Type getType();
    org.jsoup.nodes.Document getDocument(String userAgent) throws IOException;
    
    public enum Type 
    {
        HOME_PAGE("Home Page", IconsProvider.ICON.HOME_PAGE),
        BLOG("Blog", IconsProvider.ICON.BLOG),
        ARTICLE("Article", IconsProvider.ICON.WEB_PAGE),
        GIT_HUB("GitHub", IconsProvider.ICON.GITHUB),
        FACEBOOK("Facebook", IconsProvider.ICON.FACEBOOK),
        TWITTER("Twitter", IconsProvider.ICON.TWITTER);

        private final String name;
        private final IconsProvider.ICON icon;

        Type(String name, IconsProvider.ICON icon) 
        {
            this.name = name;
            this.icon = icon;
        }
        
        public IconsProvider.ICON getIcon()
        {
            return icon;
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
