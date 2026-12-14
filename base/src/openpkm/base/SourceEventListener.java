/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.awt.Image;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EventListener;
import java.util.List;
import java.util.StringTokenizer;
import javax.swing.Action;
import org.netbeans.api.project.SourceGroup;
import org.openide.util.ImageUtilities;
import org.openide.util.Lookup;
import org.openide.util.Utilities;

/**
 *
 * @author Rok Koren
 */
public interface SourceEventListener extends EventListener
{
    ActionsProvider ACTIONS_PROVIDER_EMPTY = new ActionsProviderEmptyImpl(); 
    
    void sourceChanged();
    
    public static class DisplayNameProviderImpl implements DisplayNameProvider
    {
        private final String displayName;

        public DisplayNameProviderImpl(String displayName) 
        {
            this.displayName = displayName;
        }
        
        public DisplayNameProviderImpl(SourceGroup sourceGroup) 
        {
            this(sourceGroup.getDisplayName());
        }        

        @Override
        public String getDisplayName(TextFormat format) 
        {
            if(format == TextFormat.PLAIN)
            {
                return displayName;
            }
            return null;
        }                
    }  
    
    public static class IconProviderImpl implements IconProvider
    {
        private final IconsProvider.ICON icon;

        public IconProviderImpl(IconsProvider.ICON icon) 
        {
            this.icon = icon;
        }

        @Override
        public Image getIcon(int type) 
        {
            IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
            return provider.getImage(icon);
        }               
    }    
    
    public static class IconProviderSourceGroupImpl implements IconProvider
    {
        private final SourceGroup sourceGroup;

        public IconProviderSourceGroupImpl(SourceGroup sourceGroup) 
        {
            this.sourceGroup = sourceGroup;
        }

        @Override
        public Image getIcon(int type) 
        {
            IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
            return ImageUtilities.icon2Image(sourceGroup.getIcon(false));
        }               
    }     
    
    public static class ActionsProviderImpl implements ActionsProvider
    {
        private final String path;

        public ActionsProviderImpl(String path) 
        {
            this.path = path;
        }                
        
        @Override
        public List<Action> getActions() 
        {
            StringTokenizer st = new StringTokenizer(path, ",");
            List<Action> actions = new ArrayList();
            while(st.hasMoreTokens())
            {
                actions.addAll(Utilities.actionsForPath(st.nextToken()));                         
            }            
            return actions;
        }        
    }    
    
    public static class ActionsProviderEmptyImpl implements ActionsProvider
    {                       
        @Override
        public List<Action> getActions() 
        {          
            return Collections.EMPTY_LIST;
        }        
    }  
}
