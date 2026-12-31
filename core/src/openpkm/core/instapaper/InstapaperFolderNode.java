/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core.instapaper;

import java.awt.Image;
import java.util.logging.Logger;
import openpkm.instapaper.InstapaperAccount;
import openpkm.instapaper.InstapaperFolder;
import openpkm.utils.Utils;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.Children;

/**
 *
 * @author Rok Koren
 */
public class InstapaperFolderNode extends AbstractNode
{    
    private static final Logger LOG = Logger.getLogger(InstapaperFolderNode.class.getName());      
    
    private final InstapaperAccount account;
    private final InstapaperFolder folder;
    
    public InstapaperFolderNode(InstapaperAccount account, InstapaperFolder folder) 
    {
        super(Children.LEAF);
        setName(folder.getFolderID() + "");
        setDisplayName(folder.getTitle());
        this.account = account;
        this.folder = folder;
    }  

    private Image getIcon(boolean opened) 
    {
        return Utils.getTreeFolderIcon(opened);
    }

    @Override
    public Image getIcon(int type) 
    {
        return getIcon(false);
    }

    @Override
    public Image getOpenedIcon(int type) 
    {
        return getIcon(true);
    }     
}
