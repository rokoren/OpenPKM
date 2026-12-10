/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package openpkm.base;

import java.beans.PropertyVetoException;
import java.io.IOException;
import org.netbeans.api.project.SourceGroup;
import org.openide.filesystems.FileObject;
import org.openide.util.Lookup;

/**
 *
 * @author Rok Koren
 */
public interface SourceProvider<T extends Source> extends SourceGroup 
{      
    T getSource(String sourceID);
    FileObject createData(T source, FileTypeProvider fileTypeProvider) throws IOException, PropertyVetoException;
    SourceFactory<T> getFactory();
    Lookup.Provider getProvider();
    boolean isLiteratureNoteProvider();
}
