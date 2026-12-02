/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package openpkm.core;

import java.util.Arrays;
import javax.swing.DefaultComboBoxModel;
import openpkm.base.FileTypeProvider;
import openpkm.base.ModelProvider;
import openpkm.base.VisibilityProvider;
import org.openide.util.lookup.ServiceProvider;

/**
 *
 * @author Rok Koren
 */
@ServiceProvider(service=ModelProvider.class)
public class ModelProviderImpl implements ModelProvider
{
    private DefaultComboBoxModel<FileTypeProvider> fileTypes;
    private DefaultComboBoxModel<VisibilityProvider.Modifier> visibilityModifiers;      

    @Override
    public DefaultComboBoxModel<FileTypeProvider> getFileTypes() 
    {
        if(fileTypes == null)
        {
            fileTypes = new DefaultComboBoxModel<>();
            fileTypes.addAll(FileTypeProvider.getAll());              
        }
        return fileTypes;
    }

    @Override
    public DefaultComboBoxModel<VisibilityProvider.Modifier> getVisibiltyModifiers() 
    {
        if(visibilityModifiers == null)
        {
            visibilityModifiers = new DefaultComboBoxModel<>();
            visibilityModifiers.addAll(Arrays.asList(VisibilityProvider.Modifier.values()));             
        }
        return visibilityModifiers;
    }   
}
