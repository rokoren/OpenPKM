package openpkm.utils;

import java.awt.Dimension;
import java.util.logging.Logger;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.event.ChangeListener;
import openpkm.base.IconsProvider;
import openpkm.base.Source;
import openpkm.base.SourceProviderWrapper;
import openpkm.base.WebPage;
import openpkm.jcef.CefClientProvider;
import openpkm.youtube.YouTubeCefClientProvider;
import openpkm.youtube.YouTubeVideo;
import org.cef.browser.CefBrowser;
import org.openide.WizardDescriptor;
import org.openide.util.HelpCtx;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
public class SourceWizardPanel implements WizardDescriptor.FinishablePanel<WizardDescriptor>
{
    private static final Logger LOG = Logger.getLogger(SourceWizardPanel.class.getName());     
        
    /**
     * The visual component that displays this panel. If you need to access the
     * component from this class, just use getComponent().
     */
    private SourceVisualPanel component;
    
    private final SourceProviderWrapper sourceProvider;    
    private CefBrowser browser;    
    private final JCheckBox checkBox;    

    public SourceWizardPanel(SourceProviderWrapper sourceProvider) 
    {
        this.sourceProvider = sourceProvider;         
        checkBox = new JCheckBox("Move to Recycle Bin", true);
        checkBox.setFocusable(false);
    }     
    
    public void finish(boolean isFinish)
    {
        if(isFinish) 
        {
           sourceProvider.archive(checkBox.isSelected());
        }            

        if(browser != null)
        {
            browser.close(true);
        }
    }

    // Get the visual component for the panel. In this template, the component
    // is kept separate. This can be more efficient: if the wizard is created
    // but never displayed, or not all panels are displayed, it is better to
    // create only those which really need to be visible.
    @Override
    public SourceVisualPanel getComponent() 
    {
        if(browser == null)
        {
            Source source = sourceProvider.getSource();
            if(source instanceof WebPage page)
            {
                CefClientProvider provider = Lookup.getDefault().lookup(CefClientProvider.class);
                if(provider != null)
                {
                    try
                    {
                        browser = provider.getCefClient().createBrowser(page.getUrl(), true, false);  
                    }
                    catch(Exception e)
                    {
                        LOG.warning(e.getMessage());
                    }                   
                }                  
            }            
            else if(source instanceof YouTubeVideo video)
            {
                YouTubeCefClientProvider provider = Lookup.getDefault().lookup(YouTubeCefClientProvider.class);
                if(provider != null)
                {
                    try
                    {
                        browser = provider.getBrowser(video);                     
                    }
                    catch(Exception e)
                    {
                        LOG.warning(e.getMessage());
                    }                   
                }                  
            }            
        }        
        if (component == null && browser != null) 
        {
            component = new SourceVisualPanel(sourceProvider.getSource(), browser);   
            if(sourceProvider.getSource() instanceof WebPage)
            {
                component.setPreferredSize(new Dimension(800, 800));
            }              
        }
        return component;
    }

    @Override
    public HelpCtx getHelp() {
        // Show no Help button for this panel:
        return HelpCtx.DEFAULT_HELP;
        // If you have context help:
        // return new HelpCtx("help.key.here");
    }

    @Override
    public boolean isValid() {
        // If it is always OK to press Next or Finish, then:
        return true;
        // If it depends on some condition (form filled out...) and
        // this condition changes (last form field filled in...) then
        // use ChangeSupport to implement add/removeChangeListener below.
        // WizardDescriptor.ERROR/WARNING/INFORMATION_MESSAGE will also be useful.
    }   

    @Override
    public void addChangeListener(ChangeListener l) {
    }

    @Override
    public void removeChangeListener(ChangeListener l) {
    }   

    @Override
    public void readSettings(WizardDescriptor wiz) 
    {
        IconsProvider provider = Lookup.getDefault().lookup(IconsProvider.class);
        JLabel label = new JLabel(provider.getIcon(IconsProvider.ICON.BIN));
        JPanel panel = new JPanel();
        panel.add(new JSeparator());
        panel.add(label);
        panel.add(checkBox);
        Object[] options = {panel};
        wiz.setAdditionalOptions(options);        
    }

    @Override
    public void storeSettings(WizardDescriptor descriptor) {
    }     

    @Override
    public boolean isFinishPanel() 
    {
        return true;
    }  
}
