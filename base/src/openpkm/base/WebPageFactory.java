/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.util.Arrays;
import java.util.Optional;
import java.util.Properties;

/**
 *
 * @author Rok Koren
 */
public interface WebPageFactory extends SourceFactory<WebPage>
{
    String PROP_TYPE           = "web.page.type"; 
    String PROP_LINK_URL       = "link.url";  
    String PROP_FILE_NAME      = "file.name";     
    String PROP_URI            = "uri";
    String PROP_PUBLISHED_DATE = "published.date";    
    
    WebPage getWebPage(Properties props);     
    
    public enum Type 
    {
        HOME_PAGE("Home Page", IconsProvider.ICON.HOME_PAGE),
        BLOG("Blog", IconsProvider.ICON.BLOG),
        LINK("Link", IconsProvider.ICON.WEB_PAGE),
        RSS("RSS", IconsProvider.ICON.WEB_PAGE),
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
                    .filter(modifier -> modifier.name.equalsIgnoreCase(name))
                    .findFirst();
        }     
    }          
}
