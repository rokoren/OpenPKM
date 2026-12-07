/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.utils;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import openpkm.base.SourceProvider;
import openpkm.base.Task;
import org.openide.filesystems.FileObject;
import openpkm.base.TaskFactory;

/**
 *
 * @author Rok Koren
 */
public abstract class TaskProvider implements SourceProvider<Task>
{
    protected static final String ROOT_FOLDER = "task";       

    protected Map<String, Task> tasks; 
    protected FileObject rootDir; 

    protected final TaskFactory factory;

    public TaskProvider(TaskFactory factory) 
    {
        this.factory = factory;
    }
    
    @Override
    public boolean isLiteratureNoteProvider()
    {
        return false;
    }
    
    @Override
    public TaskFactory getFactory()
    {
        return factory;
    }
    
    public abstract Map<String, Task> getTasksById();
    
    public Collection<Task> getTasks()
    {
        return Collections.unmodifiableCollection(getTasksById().values());
    }

    @Override
    public Task getSource(String sourceID) 
    {
        return getTasksById().get(sourceID);
    }   

    @Override
    public String getName() 
    {
        return ROOT_FOLDER;
    }

    @Override
    public String getDisplayName() 
    {
        return "Task";
    }

    @Override
    public boolean contains(FileObject file) 
    {
        return getTasksById().containsKey(file.getName());
    }      
}
