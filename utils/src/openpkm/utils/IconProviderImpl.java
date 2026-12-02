package openpkm.utils;

import java.awt.Image;
import java.io.IOException;
import java.util.logging.Logger;
import javax.swing.event.ChangeListener;
import openpkm.base.ChangeSupportProvider;
import openpkm.base.CloseSupport;
import openpkm.base.FaviconProvider;
import openpkm.base.IconProvider;
import openpkm.base.IconsProvider;
import openpkm.base.OpenSupport;
import openpkm.base.WebPage;
import org.openide.util.ChangeSupport;
import org.openide.util.Lookup;
import org.openide.util.RequestProcessor;

/**
 *
 * @author Rok Koren
 */
public class IconProviderImpl implements IconProvider, OpenSupport, CloseSupport, ChangeSupportProvider, Runnable
{
    private static final RequestProcessor RP = new RequestProcessor(IconProviderImpl.class);  
    
    private static final Logger LOG = Logger.getLogger(IconProviderImpl.class.getName()); 
    
    private final ChangeSupport changeSupport = new ChangeSupport(this);         
    
    private final WebPage page;
    
    private Image icon;     

    public IconProviderImpl(WebPage page) 
    {
        this.page = page;
    }        

    @Override
    public synchronized Image getIcon(int type)
    {
        if(icon != null)
        {
            return icon;
        }
        IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
        return provider.getImage(page.getType().getIcon());
    }

    @Override
    public void addChangeListener(ChangeListener listener) 
    {
        changeSupport.addChangeListener(listener);
    }

    @Override
    public void removeChangeListener(ChangeListener listener) 
    {
        changeSupport.removeChangeListener(listener);
    }        

    @Override
    public void run() 
    {
        FaviconProvider provider = Lookup.getDefault().lookup(FaviconProvider.class);
        if(provider != null)
        {
            try
            {
                icon = provider.getFavicon(page.getUrl(), 16);  
                changeSupport.fireChange();                
            }
            catch(IOException e)
            {
                LOG.warning(e.getMessage());
            }              
        }
    }  

    @Override
    public void open() 
    {
        RP.post(this);
    }

    @Override
    public void close() 
    {
        icon = null;
        changeSupport.fireChange();
    }  
}
