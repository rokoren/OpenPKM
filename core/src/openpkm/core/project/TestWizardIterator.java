/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/NetBeansModuleDevelopment-files/templateWizardIterator.java to edit this template
 */
package openpkm.core.project;

import java.awt.Component;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.MessageFormat;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.NoSuchElementException;
import java.util.Properties;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.swing.JComponent;
import javax.swing.event.ChangeListener;
import openpkm.core.raindrop.RaindropProject;
import openpkm.core.raindrop.RaindropProjectFactory;
import openpkm.instapaper.InstapaperAccount;
import openpkm.instapaper.InstapaperFolder;
import openpkm.neo4j.Neo4jInstance;
import openpkm.raindrop.RaindropAccount;
import openpkm.raindrop.RaindropCollection;
import openpkm.trello.TrelloAccount;
import openpkm.trello.TrelloBoard;
import org.netbeans.api.project.ProjectManager;
import org.netbeans.api.templates.TemplateRegistration;
import org.netbeans.spi.project.ui.support.ProjectChooser;
import org.openide.WizardDescriptor;
import org.openide.filesystems.FileObject;
import org.openide.filesystems.FileUtil;
import org.openide.util.Exceptions;
import org.openide.util.NbBundle;
import org.openide.util.NbBundle.Messages;
import org.openide.xml.XMLUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

// TODO define position attribute
@TemplateRegistration(folder = "Project/OpenPKM", displayName = "#Test_displayName", description = "TestDescription.html", iconBase = "openpkm/core/resources/raindrop.png", content = "TestProject.zip")
@Messages("Test_displayName=OpenPKM")
public class TestWizardIterator implements WizardDescriptor./*Progress*/InstantiatingIterator {

    private int index;
    private WizardDescriptor.Panel[] panels;
    private WizardDescriptor wiz;

    public TestWizardIterator() {
    }

    public static TestWizardIterator createIterator() {
        return new TestWizardIterator();
    }

    private WizardDescriptor.Panel[] createPanels() {
        return new WizardDescriptor.Panel[]{
            new TestWizardPanel(), new RaindropWizardPanel(), new Neo4jWizardPanel(), new TrelloWizardPanel(), new InstapaperWizardPanel()};
    }

    private String[] createSteps() {
        return new String[]{
            NbBundle.getMessage(TestWizardIterator.class, "LBL_CreateProjectStep"),
            null,
            null,
            null,
            null
        };
    }

    public Set/*<FileObject>*/ instantiate(/*ProgressHandle handle*/) throws IOException
    {
        String title = (String)wiz.getProperty("title"); 
        String description = (String)wiz.getProperty("description"); 
        RaindropAccount raindropAccount = (RaindropAccount)wiz.getProperty(RaindropWizardPanel.PROP_RAINDROP_ACCOUNT);
        RaindropCollection raindropCollection = (RaindropCollection)wiz.getProperty(RaindropWizardPanel.PROP_RAINDROP_COLLECTION);        
        Neo4jInstance neo4jInstance = (Neo4jInstance)wiz.getProperty(Neo4jWizardPanel.PROP_NEO4J_INSTANCE);
        TrelloAccount trelloAccount = (TrelloAccount)wiz.getProperty(TrelloWizardPanel.PROP_TRELLO_ACCOUNT);   
        TrelloBoard trelloBoard = (TrelloBoard)wiz.getProperty(TrelloWizardPanel.PROP_TRELLO_BOARD);    
        InstapaperAccount intapaperAccount = (InstapaperAccount)wiz.getProperty(InstapaperWizardPanel.PROP_INSTAPAPER_ACCOUNT);    
        InstapaperFolder intapaperFolder = (InstapaperFolder)wiz.getProperty(InstapaperWizardPanel.PROP_INSTAPAPER_FOLDER);    

        Properties props = new Properties();
        props.setProperty(RaindropProject.PROP_TITLE, title);     
        props.setProperty(RaindropProject.PROP_NEO4J_INSTANCE_ID, neo4jInstance.getInstanceID()); 
        props.setProperty(RaindropProject.PROP_DESCRIPTION, description);
        props.setProperty(RaindropProject.PROP_RAINDROP_USER_ID, raindropAccount.getUser().getUserID() + "");   
        props.setProperty(RaindropProject.PROP_RAINDROP_COLLECTION_ID, raindropCollection.getCollectionID() + ""); 
        props.setProperty(RaindropProject.PROP_RAINDROP_COLLECTION_ROOT, Boolean.TRUE.toString()); 
        props.setProperty(RaindropProject.PROP_TRELLO_ACCOUNT_USERNAME, trelloAccount.getUsername()); 
        props.setProperty(RaindropProject.PROP_TRELLO_BOARD_ID, trelloBoard.getBoardID());         
        props.setProperty(RaindropProject.PROP_INSTAPAPER_ACCOUNT_ID, intapaperAccount.getAccountID() + ""); 
        props.setProperty(RaindropProject.PROP_INSTAPAPER_FOLDER_ID, intapaperFolder.getFolderID() + ""); 

        Set<FileObject> resultSet = new LinkedHashSet<FileObject>();
           
        File projectDirectory = FileUtil.normalizeFile((File) wiz.getProperty("projdir"));
        projectDirectory.mkdirs();            
        File projectFolder = new File(projectDirectory, RaindropProjectFactory.PROJECT_FOLDER);
        projectFolder.mkdir();
        File projectFile = new File(projectFolder, RaindropProjectFactory.PROJECT_FILE);                       

        OutputStream os = new FileOutputStream(projectFile);
        props.store(os, "OpenPKM Root Project"); 
        os.close();

        FileObject dir = FileUtil.toFileObject(projectDirectory);

        // Always open top dir as a project:
        resultSet.add(dir);
        // Look for nested projects to open as well:
        Enumeration<? extends FileObject> e = dir.getFolders(true);
        while (e.hasMoreElements()) {
            FileObject subfolder = e.nextElement();
            if (ProjectManager.getDefault().isProject(subfolder)) {
                resultSet.add(subfolder);
            }
        }

        File parent = projectDirectory.getParentFile();
        if (parent != null && parent.exists()) {
            ProjectChooser.setProjectsFolder(parent);
        }                        
        /*
        Project project = ProjectManager.getDefault().findProject(FileUtil.toFileObject(projectDirectory));
        if(project != null)
        {
            Project[] projects = {project};
            StatusDisplayer.getDefault().setStatusText("Opening OpenPKM Root Project: " + title);
            OpenProjects.getDefault().open(projects, false);                             
        } 
        */       

        return resultSet;
    }

    public void initialize(WizardDescriptor wiz) {
        this.wiz = wiz;
        index = 0;
        panels = createPanels();
        // Make sure list of steps is accurate.
        String[] steps = createSteps();
        for (int i = 0; i < panels.length; i++) {
            Component c = panels[i].getComponent();
            if (steps[i] == null) {
                // Default step name to component name of panel.
                // Mainly useful for getting the name of the target
                // chooser to appear in the list of steps.
                steps[i] = c.getName();
            }
            if (c instanceof JComponent) { // assume Swing components
                JComponent jc = (JComponent) c;
                // Step #.
                // TODO if using org.openide.dialogs >= 7.8, can use WizardDescriptor.PROP_*:
                jc.putClientProperty("WizardPanel_contentSelectedIndex", i);
                // Step name (actually the whole list for reference).
                jc.putClientProperty("WizardPanel_contentData", steps);
            }
        }
    }

    public void uninitialize(WizardDescriptor wiz) {
        this.wiz.putProperty("projdir", null);
        this.wiz.putProperty("name", null);
        this.wiz = null;
        panels = null;
    }

    public String name() {
        return MessageFormat.format("{0} of {1}",
                new Object[]{index + 1, panels.length});
    }

    public boolean hasNext() {
        return index < panels.length - 1;
    }

    public boolean hasPrevious() {
        return index > 0;
    }

    public void nextPanel() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        index++;
    }

    public void previousPanel() {
        if (!hasPrevious()) {
            throw new NoSuchElementException();
        }
        index--;
    }

    public WizardDescriptor.Panel current() {
        return panels[index];
    }

    // If nothing unusual changes in the middle of the wizard, simply:
    public final void addChangeListener(ChangeListener l) {
    }

    public final void removeChangeListener(ChangeListener l) {
    }

    private static void unZipFile(InputStream source, FileObject projectRoot) throws IOException {
        try {
            ZipInputStream str = new ZipInputStream(source);
            ZipEntry entry;
            while ((entry = str.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    FileUtil.createFolder(projectRoot, entry.getName());
                } else {
                    FileObject fo = FileUtil.createData(projectRoot, entry.getName());
                    if ("nbproject/project.xml".equals(entry.getName())) {
                        // Special handling for setting name of Ant-based projects; customize as needed:
                        filterProjectXML(fo, str, projectRoot.getName());
                    } else {
                        writeFile(str, fo);
                    }
                }
            }
        } finally {
            source.close();
        }
    }

    private static void writeFile(ZipInputStream str, FileObject fo) throws IOException {
        OutputStream out = fo.getOutputStream();
        try {
            FileUtil.copy(str, out);
        } finally {
            out.close();
        }
    }

    private static void filterProjectXML(FileObject fo, ZipInputStream str, String name) throws IOException {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            FileUtil.copy(str, baos);
            Document doc = XMLUtil.parse(new InputSource(new ByteArrayInputStream(baos.toByteArray())), false, false, null, null);
            NodeList nl = doc.getDocumentElement().getElementsByTagName("name");
            if (nl != null) {
                for (int i = 0; i < nl.getLength(); i++) {
                    Element el = (Element) nl.item(i);
                    if (el.getParentNode() != null && "data".equals(el.getParentNode().getNodeName())) {
                        NodeList nl2 = el.getChildNodes();
                        if (nl2.getLength() > 0) {
                            nl2.item(0).setNodeValue(name);
                        }
                        break;
                    }
                }
            }
            OutputStream out = fo.getOutputStream();
            try {
                XMLUtil.write(doc, out, "UTF-8");
            } finally {
                out.close();
            }
        } catch (Exception ex) {
            Exceptions.printStackTrace(ex);
            writeFile(str, fo);
        }

    }

}
